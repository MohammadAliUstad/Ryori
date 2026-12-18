<div align="center">

<img src="graphics/Banner.svg" width="100%" alt="Ryori: Your Personal Food Companion"/>

<a href="https://play.google.com/store/apps/details?id=com.yugentech.ryori"><img src="graphics/Play.svg" width="100%" alt="Get Ryori on Google Play: 10 languages, 8 themes, 0 ads"/></a>

</div>

---

## Overview

Ryori turns the question of *"what should I cook?"* into something to look forward to. Every day it serves up fresh inspiration: a featured carousel, a cuisine and a category of the day, and a **Surprise me** button for when you can't decide. From there you can browse hundreds of recipes by category, cuisine, ingredient or letter, or search for a dish or drink by name.

Recipes are powered by **TheMealDB**, with non-alcoholic drinks from **TheCocktailDB** sitting right alongside the meals. Everything you open is saved on your device, so your favourites load instantly, even without a connection. No account needed.

---

## ✨ Key Features

### A Home That Inspires

- **Featured today:** a carousel of hand-picked recipes over a blurred parallax backdrop. Shuffle for a fresh set at any time.
- **Cuisine and category of the day:** a new spotlight every visit, like *Taste of 🇯🇵 Japanese* or *Pasta favourites*.
- **Something to sip:** a row of mocktails and non-alcoholic drinks.
- **Quick picks:** one tap to **Surprise me**, **Vegetarian** or **Desserts**.
- **Smooth loading:** skeletons the exact size of the content fade into place, so nothing jumps around.

### Explore Every Kitchen

- **Browse by category, cuisine or ingredient**, with a flag for every cuisine and a *Cook With* row of staple ingredients.
- **Drinks & Mocktails:** browse non-alcoholic drinks by type.
- **Browse A–Z:** every recipe, letter by letter.
- **Search:** find dishes and drinks by name as you type, with quick suggestions to get you started.
- **Surprise me:** a random meal or drink, one tap away.

### Cook Along

- **Step-by-step instructions,** cleaned up and split into clear, readable steps.
- **Ingredient checklist:** tick off ingredients as you go, each with its own picture.
- **Watch the video** or open the original source, when a recipe has one.
- **Share** any recipe with a friend.
- **More like this:** related dishes and drinks at the end of every recipe.
- **Keep screen on:** no dimming while you follow a recipe with floury fingers.

### Your Kitchen

- **Chef profile:** set your name and watch your kitchen stats grow: recipes viewed, ingredients ticked and your favourite cuisine.
- **Recently viewed:** every recipe you open is kept, so last night's dinner is always a tap away.
- **Vegetarian mode:** one switch hides meat and seafood across Home, Explore, search and suggestions.

### Works Offline

- **Smart response cache:** recipes, lists and categories are stored on your device and served instantly, refreshing in the background when they go stale.
- **Offline fallback:** when there's no connection, Ryori shows the last saved copy instead of an error.
- **Friendly errors:** clear messages for being offline, slow connections or server trouble, always with a way to try again.
- **Storage control:** see how much is cached and clear it whenever you like.

### Make It Yours

- **8 color themes:** Dynamic (Material You), Ryori, Lagoon, Grove, Harvest, Sakura, Alpine and Twilight.
- **Light, dark and system modes,** plus **AMOLED black**.
- **6 fonts:** Google Sans, Outfit, Manrope, Urbanist, Figtree and Garamond.
- **10 languages:** English, Spanish, Portuguese (Brazil), French, German, Hindi, Japanese, Korean, Simplified Chinese and Russian. Follow your phone's language or choose one in the app.
- **Gentle haptics** on taps and toggles, which you can switch off.

---

## 📱 Screenshots

<p align="center">
  <img src="screenshots/Home.png" alt="Home: Dinner, decided" width="32.6%"/>
  <img src="screenshots/Recipe.png" alt="Recipe: Watch it, then cook it" width="32.6%"/>
  <img src="screenshots/Explore.png" alt="Explore: Cook around the world" width="32.6%"/>
</p>

<p align="center">
  <img src="screenshots/Vegetarian.png" alt="Vegetarian: Go vegetarian with one switch" width="32.6%"/>
  <img src="screenshots/Appearance.png" alt="Appearance: Make Ryori your own" width="32.6%"/>
</p>

---

## Technical Architecture

Ryori follows MVVM with a repository layer, and every network call goes through a local cache.

```text
Language:             Kotlin
UI Framework:         Jetpack Compose (Material 3 Expressive)
Architecture:         MVVM + Repository pattern
Dependency Injection: Koin
Networking:           Ktor (OkHttp engine) + Kotlinx Serialization
Local Database:       Room
Preferences:          DataStore
Concurrency:          Kotlin Coroutines & Flow
APIs:                 TheMealDB, TheCocktailDB
Min / Target SDK:     33 (Android 13) / 37
```

### Project Layout

```text
app/src/main/java/com/yugentech/ryori/
├── api/          Networking: TheMealDB & TheCocktailDB services, response cache,
│                 repositories, error mapping, view models
├── data/         Room database, DataStore settings, kitchen stats & recently viewed
├── di/           Koin modules and the Application class
├── navigation/   Nav host, graphs, bottom bar destinations, transitions
├── theme/        Color schemes, fonts, typography, design tokens, haptics
├── ui/           Compose screens: Home, Explore, recipe lists, recipe details,
│                 More, Appearance, Recently viewed, About, What's There
└── utils/        Shared constants
```

### How the Cache Works

Every request goes through `CachedApi`, backed by Room:

| Data | Kept fresh for |
|---|---|
| Categories, cuisines, ingredients, recipe details | 7 days |
| Filtered lists (by category, cuisine, ingredient, letter) | 1 day |
| Search results | 1 hour |
| Random picks | Always fresh |

A fresh copy is served without touching the network. A stale or missing one is fetched and cached only once it decodes correctly. If the network fails, the last saved copy is served instead, however old.

### Tech Stack

* **Kotlin** - Modern, concise, and safe programming language.
* **Jetpack Compose** - Declarative UI toolkit for building native Android interfaces.
* **Material 3 Expressive** - The newest Material Design system for beautiful, accessible UIs.
* **MVVM Architecture** - Separation of concerns, with a repository layer in front of the APIs.
* **Ktor** - Calls to TheMealDB and TheCocktailDB, with Kotlinx Serialization.
* **Room Database** - The response cache, kitchen stats and recently viewed recipes.
* **DataStore** - Settings and preferences, stored on the device.
* **Koin** - Lightweight dependency injection.
* **Coil** - Recipe photos.
* **Haze** - Glass blur effects.
* **Coroutines & Flow** - Asynchronous programming made simple.
* **Lottie** - Animated icons throughout the app.

---

## Setup & Installation

### Prerequisites

* Android Studio (latest version recommended)
* JDK 17 or higher
* Android SDK API 33+

### Steps

1. **Clone the Repository**
```bash
git clone https://github.com/MohammadAliUstad/Ryori.git
cd Ryori
```

2. **Build & Run**
* Open the project in Android Studio
* Sync Gradle files
* Select your target device/emulator
* Click Run ▶️

No API keys are needed: Ryori uses the free public tiers of TheMealDB and TheCocktailDB.

---

## 🤝 Contributing

Pull requests are welcome: fork the repo, make your change on a branch, and open a pull request against `main`.

---

## 📄 License

Ryori is free and open source software, licensed under the **GNU General Public License v3.0 or later** (`GPL-3.0-or-later`). See [`LICENSE`](LICENSE) for the full text.

In short, you may use, study, modify and share the code. If you distribute a modified version, you must release its full source code under the same license and keep the copyright notices.

### Name and branding

The license covers the code, not the brand. The **Ryori** name, the **Yugen Tech** name, the logo, the app icon and the artwork in `graphics/`, `badges/` and `screenshots/` are **not** licensed under the GPL and remain all rights reserved.

If you publish a fork, give it a different name, icon and application ID, and don't present it as an official Ryori release. You're welcome to describe it as "based on Ryori" and link back here.

### Contributing and licensing

By submitting a pull request, you agree that your contribution is licensed under GPL-3.0-or-later.

---

## 🙏 Credits

- Recipes from [TheMealDB](https://www.themealdb.com/) and drinks from [TheCocktailDB](https://www.thecocktaildb.com/)
- Illustrations and doodles by Pablo Stanley
- Animated navigation icons by [Lordicon](https://lordicon.com/)

---

## Contact

Found a bug or have an idea? Open an issue below, or [send an email](mailto:mohammadaliustad@gmail.com).

<p align="center">
  <a href="https://github.com/MohammadAliUstad/Ryori/issues"><img src="graphics/Report.svg" width="49%" alt="Report a bug"/></a>
  <a href="https://github.com/MohammadAliUstad/Ryori/issues"><img src="graphics/Request.svg" width="49%" alt="Request a feature"/></a>
</p>

Ryori is made by [Mohammad Ali Ustad](https://github.com/MohammadAliUstad) under [Yugen Tech](https://play.google.com/store/apps/developer?id=Yugen+Tech).
