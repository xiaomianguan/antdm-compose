# Repository layout and verification

| Module | Purpose |
| --- | --- |
| `:antd-mobile` | Publishable Compose Multiplatform library |
| `:showcase:shared` | Shared Compose sample UI and component demos |
| `:showcase:sample` | Android sample with catalog, icons, colors, typography, and settings |
| `:showcase:android` | Android component showcase |
| `:showcase:desktop` | Desktop component showcase |

## Build

```sh
./gradlew :showcase:sample:assembleDebug :showcase:android:assembleDebug :showcase:desktop:compileKotlinJvm
```

The Android APKs are under each application module's `build/outputs/apk/debug` directory.

## Android smoke tests

With an unlocked Android device connected and visible to ADB, install the applications and instrumentation APKs.

```sh
./gradlew :showcase:android:installDebug :showcase:android:installDebugAndroidTest \
  :showcase:sample:installDebug :showcase:sample:installDebugAndroidTest

adb shell am instrument -w \
  com.antdm.showcase.compose.test/com.antdm.showcase.ShowcaseSmokeInstrumentation

adb shell am instrument -w com.antdm.sample.test/com.antdm.sample.SampleSmokeTest
```

The component runner opens each demo and exercises representative interactions. The sample runner verifies tab switching, pinned navigation, and opening and closing a demo. Add `-e interactionsOnly true` after `-w` in the component command to run only its interaction checks.
