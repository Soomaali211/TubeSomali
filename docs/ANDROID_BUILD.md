# Android build

The native Android module lives in `app/` and uses Kotlin, Jetpack Compose and Media3.

GitHub Actions workflow: [Android](../.github/workflows/android.yml). It runs JVM unit tests and assembles a debug APK on pushes and pull requests to `android-native`.

Local build prerequisites: JDK 17, Android SDK platform 35, Android Build Tools 35.0.0, and Gradle 8.9.

Commands:

```sh
gradle testDebugUnitTest
gradle assembleDebug
```

Debug output: `app/build/outputs/apk/debug/app-debug.apk`.

This is a development build, not a signed production release. Device playback, subtitle timing, model inference, audio mixing and YouTube policy behavior still require their own tests. No production-ready or offline-translation claim is made.

CI installs the SDK platform and build tools directly with `sdkmanager`; it does not use the legacy `tools` package.

Parser tests run in the Android CI workflow.
