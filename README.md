# Roam — travel plans, places and memories

Native Android app (Kotlin + Jetpack Compose + Material 3). University project.

## Run
1. Open the `Roam` folder in Android Studio (File → Open).
2. Wait for Gradle sync (JDK 17, Android SDK 34).
3. Pick an emulator or phone (Android 8.0+, API 26) and press Run.

Command line: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`
Unit tests: `./gradlew testDebugUnitTest`

## Structure
```
app/src/main/java/com/roam/app/
  MainActivity.kt          starts the app, loads saved data
  navigation/RoamApp.kt    bottom bar + all routes
  data/Models.kt           data classes (Trip, Expense, JournalEntry...)
  data/RoamData.kt         in-memory state + SharedPreferences (JSON via Gson)
  data/DemoData.kt         10 destinations + demo trips on first launch
  components/Components.kt reusable UI pieces (image, labels, dialogs, date field)
  screens/                 Home, Explore, Trips, Trip details + tabs, Journal, Profile...
  theme/Theme.kt           colours and fonts
  utils/Format.kt          date / money helpers
```

Photos are loaded from Unsplash with Coil; without internet a paper-coloured placeholder is shown.
