package com.yugentech.ryori.api.model.domain

import android.net.Uri

enum class RecipeType { MEAL, DRINK }

data class RecipeSummary(
    val id: String,
    val type: RecipeType,
    val name: String,
    val image: String?
)

data class RecipeIngredient(
    val name: String,
    val measure: String,
    val image: String
)

data class Recipe(
    val id: String,
    val type: RecipeType,
    val name: String,
    val image: String?,
    val category: String?,
    val area: String?,
    val drinkStyle: String?,
    val glass: String?,
    val tags: List<String>,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
    val videoUrl: String?,
    val sourceUrl: String?
)

enum class RecipeFilter {
    CATEGORY,
    AREA,
    INGREDIENT,
    LETTER,
    DRINK_CATEGORY,
    DRINKS
}

data class IngredientInfo(
    val name: String,
    val image: String
)

object RecipeImages {
    fun mealIngredient(name: String): String =
        "https://www.themealdb.com/images/ingredients/${Uri.encode(name)}-Small.png"

    fun drinkIngredient(name: String): String =
        "https://www.thecocktaildb.com/images/ingredients/${Uri.encode(name)}-Small.png"
}
