# Ant Design Mobile for Compose Multiplatform

A Kotlin and Compose Multiplatform port of [Ant Design Mobile](https://ant-design-mobile.antgroup.com). The `antd-mobile` library targets Android, iOS, and desktop JVM. Use the sample app to see how the components work together, or open the component showcase to try individual APIs.

## Try the samples

Install JDK 17 and Android SDK Platform 37. Set `ANDROID_HOME` or supply `sdk.dir` in a local `local.properties` file. Use the Gradle wrapper included in the repository.

| What to run | Command |
| --- | --- |
| Android sample app | `./gradlew :showcase:sample:installDebug` |
| Android component showcase | `./gradlew :showcase:android:installDebug` |
| Desktop component showcase | `./gradlew :showcase:desktop:run` |

The Android apps install independently as **Ant Design Sample** and **AntD Compose**. For an APK without a connected device, run the corresponding `assembleDebug` task.

## Add the library to an app

From this checkout, publish the library to your local Maven repository.

```sh
./gradlew :antd-mobile:publishToMavenLocal
```

Add `mavenLocal()` to the consuming Gradle build and declare `implementation("com.antdm:antd-mobile:0.1.0")` in your Compose module. See the [integration guide](docs/integration.md) for complete examples and Android setup.

- [Web component parity and migration status](docs/web-parity.md)
- [Components and usage](docs/components.md)
- [Repository layout and verification](docs/development.md)

## License

[MIT](LICENSE). See [third-party notices](THIRD_PARTY_NOTICES) for upstream attributions and licenses.
