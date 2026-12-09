# Your Coffee Shop ☕

A local-first, branded coffee loyalty and engagement app built with Kotlin, Jetpack Compose and Material 3. The project is structured so the UI can be connected to a Room/Retrofit/Firestore implementation later; the included repository persists member progress locally and ships with realistic sample content.

## Project tree

```text
YourCoffeeShop/
├── settings.gradle.kts
├── build.gradle.kts                    # Android/Kotlin/Compose plugin versions
├── gradle.properties
└── app/
    ├── build.gradle.kts                # SDK 35, min SDK 24 and app dependencies
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/values/styles.xml
        └── java/com/yourcoffeeshop/loyalty/
            ├── MainActivity.kt          # Activity, navigation graph and bottom navigation
            ├── model/LoyaltyModels.kt   # UI/domain models and backend-ready DTO
            ├── data/CoffeeRepository.kt # Repository contract + SharedPreferences local source
            ├── di/CoffeeApplication.kt  # Small manual dependency container
            ├── viewmodel/CoffeeViewModel.kt
            └── ui/
                ├── theme/Theme.kt       # Warm light/dark Material 3 color schemes
                └── screens/
                    ├── Components.kt
                    ├── HomeScreen.kt
                    ├── PlayScreens.kt   # Canvas spin wheel and drag-to-scratch card
                    ├── CommunityScreens.kt
                    └── ShopScreens.kt
```

## Features

- Loyalty hub with balance, current tier, progress, mock member pass and test visit action.
- Automatic Bronze / Silver / Gold progression with visit multipliers and perks.
- Daily reward wheel (animated, six reward slices) and once-per-day local cooldown.
- Touch-drag scratch card, prize reveal and claim-once-per-day behavior.
- Referral code and native Android share sheet; sample referral statuses.
- Monthly leaderboard with podium ranks and prize message.
- Shop message feed with owner campaign audience preview toggle.
- Coffee and pastry menu, point redemption, category filters and running point balance.
- SharedPreferences saves points, monthly points and game cooldowns between launches. A clean `CoffeeRepository` interface and `LoyaltySnapshotDto` provide a replaceable local/backend seam.

## Run in Android Studio

1. Install Android Studio (Ladybug or newer) and a JDK 17 runtime.
2. Open this project folder (`YourCoffeeShop`) in Android Studio and allow Gradle sync. Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile/target SDK 35 and minimum SDK 24 are configured.
3. Install an API 24+ emulator or connect an Android device, then press **Run** for the `app` configuration.
4. On first launch, sample balance is 185 points. Tap **Log coffee visit** to test tier progression; menu redemptions, daily spin, scratch prize and cooldowns are persisted locally.

For a command-line build with Android SDK installed: `./gradlew assembleDebug` (generate the Gradle wrapper from Android Studio if one is not present).

## Project dependencies

Compose UI + Material 3, extended Material icons, Activity Compose, Navigation Compose, Lifecycle ViewModel/StateFlow, and AndroidX Core are declared in `app/build.gradle.kts`. Persistence is intentionally behind the repository interface; swap `LocalCoffeeRepository` for a Room DAO / Retrofit or Firestore data source when adding a production service and authentication.
