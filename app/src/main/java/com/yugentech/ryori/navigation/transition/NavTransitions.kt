package com.yugentech.ryori.navigation.transition

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import com.yugentech.ryori.navigation.screen.AppScreen

private const val DURATION_MS = 300

private const val AUTH_DURATION_MS = 750

private const val ONBOARDING_DONE_MS = 600

private const val AUTH_ONBOARDING_MS = 500

private const val FADE_OUT_SHARE = 0.3f

private val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

@Composable
fun rememberNavTransitions(): NavTransitions {
    val slideDistancePx = with(LocalDensity.current) { 30.dp.roundToPx() }
    return remember(slideDistancePx) { NavTransitions(slideDistancePx) }
}

class NavTransitions(private val slideDistancePx: Int) {
    fun tabSwitch(forward: Boolean): ContentTransform =
        sharedAxisIn(forward, DURATION_MS) togetherWith sharedAxisOut(forward, DURATION_MS)

    fun fadeThrough(): ContentTransform =
        fadeThroughIn(DURATION_MS) togetherWith fadeThroughOut(DURATION_MS)

    fun enter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition =
        scope.authOnboardingDirection()?.let { sharedAxisYIn(it) }
            ?: if (scope.switchesSection() && !scope.replayHop()) fadeThroughIn(scope.duration())
            else sharedAxisIn(forward = true, scope.duration())

    fun exit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        scope.authOnboardingDirection()?.let { sharedAxisYOut(it) }
            ?: if (scope.switchesSection() && !scope.replayHop()) fadeThroughOut(scope.duration())
            else sharedAxisOut(forward = true, scope.duration())

    fun popEnter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition =
        scope.authOnboardingDirection()?.let { sharedAxisYIn(it) }
            ?: if (scope.switchesSection() && !scope.replayHop()) fadeThroughIn(scope.duration())
            else sharedAxisIn(forward = scope.replayHop(), scope.duration())

    fun popExit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        scope.authOnboardingDirection()?.let { sharedAxisYOut(it) }
            ?: if (scope.switchesSection() && !scope.replayHop()) fadeThroughOut(scope.duration())
            else sharedAxisOut(forward = scope.replayHop(), scope.duration())

    private fun sharedAxisYIn(direction: Int): EnterTransition =
        slideInVertically(tween(AUTH_ONBOARDING_MS, easing = EmphasizedEasing)) {
            direction * slideDistancePx
        } + fadeIn(fadeInSpec(AUTH_ONBOARDING_MS))

    private fun sharedAxisYOut(direction: Int): ExitTransition =
        slideOutVertically(tween(AUTH_ONBOARDING_MS, easing = EmphasizedEasing)) {
            -direction * slideDistancePx
        } + fadeOut(fadeOutSpec(AUTH_ONBOARDING_MS))

    private fun sharedAxisIn(forward: Boolean, durationMs: Int): EnterTransition =
        slideInHorizontally(tween(durationMs, easing = EmphasizedEasing)) {
            if (forward) slideDistancePx else -slideDistancePx
        } + fadeIn(fadeInSpec(durationMs))

    private fun sharedAxisOut(forward: Boolean, durationMs: Int): ExitTransition =
        slideOutHorizontally(tween(durationMs, easing = EmphasizedEasing)) {
            if (forward) -slideDistancePx else slideDistancePx
        } + fadeOut(fadeOutSpec(durationMs))

    private fun fadeThroughIn(durationMs: Int): EnterTransition =
        fadeIn(fadeInSpec(durationMs)) + scaleIn(
            tween(
                durationMs - fadeOutMs(durationMs),
                delayMillis = fadeOutMs(durationMs),
                easing = EmphasizedEasing
            ),
            initialScale = 0.92f
        )

    private fun fadeThroughOut(durationMs: Int): ExitTransition = fadeOut(fadeOutSpec(durationMs))
}

private fun fadeOutMs(durationMs: Int) = (durationMs * FADE_OUT_SHARE).toInt()

private fun fadeInSpec(durationMs: Int) = tween<Float>(
    durationMs - fadeOutMs(durationMs),
    delayMillis = fadeOutMs(durationMs),
    easing = LinearOutSlowInEasing
)

private fun fadeOutSpec(durationMs: Int) = tween<Float>(fadeOutMs(durationMs), easing = FastOutLinearInEasing)

private fun AnimatedContentTransitionScope<NavBackStackEntry>.duration(): Int {
    val from = section(initialState)
    val to = section(targetState)
    return when {
        replayHop() -> DURATION_MS
        from == Section.AUTH && to == Section.AUTH -> AUTH_DURATION_MS
        from == Section.ONBOARDING && to == Section.APP -> ONBOARDING_DONE_MS
        else -> DURATION_MS
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.authOnboardingDirection(): Int? {
    val from = section(initialState)
    val to = section(targetState)
    return when {
        from == Section.ONBOARDING && to == Section.AUTH -> 1
        from == Section.AUTH && to == Section.ONBOARDING -> -1
        else -> null
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.replayHop(): Boolean {
    val replay = AppScreen.OnboardingReplay.route
    return (initialState.destination.route == replay && section(targetState) == Section.APP) ||
        (targetState.destination.route == replay && section(initialState) == Section.APP)
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.switchesSection(): Boolean =
    section(initialState) != section(targetState)

private enum class Section { AUTH, ONBOARDING, APP }

private fun section(entry: NavBackStackEntry): Section = when (entry.destination.route) {
    AppScreen.Onboarding.route, AppScreen.OnboardingReplay.route -> Section.ONBOARDING
    else -> Section.APP
}
