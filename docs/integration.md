# Integrate Ant Design Mobile

## Configure Gradle

The project builds with Kotlin 2.4.21, Compose Multiplatform 1.12.2, and Android Gradle Plugin 9.4.1. These are the tested versions. The Android target uses compile SDK 37 and supports API 24 and newer.

Publish from a checkout of this repository.

```sh
./gradlew :antd-mobile:publishToMavenLocal
```

In the consuming app's `settings.gradle.kts`, add the repositories inside the existing `dependencyResolutionManagement` block.

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        mavenLocal {
            content { includeGroup("com.antdm") }
        }
    }
}
```

In a Compose Multiplatform module, declare the root artifact in `commonMain` so Gradle can select the platform variant.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.antdm:antd-mobile:0.1.0")
        }
    }
}
```

In an Android-only Compose app, add the same dependency to the module's regular `dependencies` block. For Android API 24–25 support, enable core library desugaring in the Android application module. The date pickers use Kotlinx Datetime, which uses Java time APIs on Android.

```kotlin
android {
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }
}

dependencies {
    implementation("com.antdm:antd-mobile:0.1.0")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}
```

Android apps that use remote images must declare `android.permission.INTERNET`. For team builds, publish the same multiplatform artifacts to your Maven repository and configure that repository in the consuming app.

## Render your first component

Place `AntProvider` at the root of your Compose content. The provider makes theme tokens and locale available and creates the host used by overlay components such as `Toast` and `Modal`.

```kotlin
import androidx.compose.runtime.Composable
import com.antdm.compose.AntProvider
import com.antdm.compose.Button
import com.antdm.compose.ButtonType
import com.antdm.compose.Toast
import com.antdm.compose.locale.enUS

@Composable
fun App() {
    AntProvider(locale = enUS) {
        Button(
            text = "Save",
            type = ButtonType.Primary,
            onPress = { Toast.success("Saved") },
        )
    }
}
```

The default locale is Simplified Chinese. Pass a locale to change built-in labels and validation messages. Your app supplies its own screen text.

## Theme a screen or the app

Pass an `AntTheme` to `AntProvider`, and read the active tokens through `AntTheme.current` inside composables. A nested provider can override the theme or locale for one screen. Component-specific tokens such as `primaryButtonFill` are initialized independently, so override them along with the brand color when changing the palette.

```kotlin
val accent = Color(0xFF165DFF)
val theme = AntTheme(
    brandPrimary = accent,
    colorLink = accent,
    primaryButtonFill = accent,
    primaryButtonFillTap = Color(0xFF0E42D2),
)

AntProvider(theme = theme, locale = enUS) {
    AppContent()
}
```

The theme snippet uses `androidx.compose.ui.graphics.Color` and `com.antdm.compose.theme.AntTheme`. `AppContent()` is your screen content.

See the [Compose Multiplatform publication guide](https://kotlinlang.org/docs/multiplatform/multiplatform-publish-lib-setup.html) and the [Android desugaring guide](https://developer.android.com/studio/write/java8-support) for the underlying Gradle configuration.
