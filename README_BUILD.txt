MOSTAQBALAK — ANDROID PROJECT BUILD GUIDE
=========================================

This archive contains the complete Mostaqbalak Android (Kotlin + Jetpack Compose) project:
- Kotlin & Jetpack Compose source files (SplashScreen, LessonScreen, HolographicOrb, QuizEngine, SoundEffectsEngine, LocalRuleAssistant, Room DAO, AssetCurriculumLoader)
- All 5,000 original English sentences in app/src/main/assets/data/sentences.json
- All 10 native language translation packs (en, ar, es, fr, de, pt, ru, zh, ja, hi) + localized volume titles
- Separate high-resolution splash assets (res/drawable/splash_london_bg.jpg & res/drawable/splash_mostaqbalak_logo.png) + launcher icon (res/drawable/ic_mostaqbalak_logo.jpg)
- AndroidManifest.xml (offline-first, zero RECORD_AUDIO permission), Gradle configs, and ProGuard rules

HOW TO GENERATE APK & AAB IN ANDROID STUDIO / GRADLE:
1. Open the `android/` folder in Android Studio (JDK 17+ & Android SDK API 35 installed).
2. Let Gradle Sync download dependencies (or run `gradle wrapper` once if gradlew script is needed).
3. Debug/Release APK:
   ./gradlew assembleRelease
   Output: app/build/outputs/apk/release/app-release.apk
4. Google Play App Bundle (AAB):
   ./gradlew bundleRelease
   Output: app/build/outputs/bundle/release/app-release.aab
