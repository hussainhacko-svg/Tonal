# Releasing Tonal

## Decisions for the owner

1. **Name.** "Tonal" is also a fitness brand, and nobody has checked whether it is free to use. The app ID contains it and can never change after the first release.
2. **Signing key.** The beta is signed with a key kept outside this repository. Keep a backup, and never commit it. Without it, no update can ever be published for people who installed the beta. Recommended: use the same key for every GitHub release, and ask F-Droid to publish the same signed APK through [reproducible builds](https://f-droid.org/en/docs/Reproducible_Builds/) (`Binaries` and `AllowedAPKSigningKeys`). Then people can update from either source. Whether Tonal builds reproducibly has not been tested.
3. **Developer verification.** Checked in [Google's documentation](https://developer.android.com/developer-verification) on 2026-12-24:
   - Since 2026-09-30, Brazil, Indonesia, Singapore and Thailand block unregistered apps, but only from participating stores. F-Droid is not one of them, and downloads from GitHub are not affected yet.
   - Google plans to extend this worldwide in 2027 and later. Registering then needs a verified identity and proof of the signing key, and costs $25. The free account for hobbyists allows only 50 devices, which is too few for a public app.
   - People can still install unregistered apps after turning on Android's "advanced flow", which takes a day.
4. **Testers.** At least one real phone, and a fluent speaker to review the Arabic, including the store texts in `fastlane`.

## Steps

1. Work through "Before a release" in [RULES.md](RULES.md).
2. Set `versionCode` and `versionName` in `app/build.gradle.kts`, and add `fastlane/metadata/android/*/changelogs/<versionCode>.txt`.
3. Build with `./gradlew clean testDebugUnitTest lintDebug assembleRelease --no-build-cache`. Without the last option, Gradle can reuse saved results from earlier work, and the APK may differ from one built from scratch. The APK in `app/build/outputs/apk/release` is unsigned.
4. Sign it with `apksigner sign --ks <key file> --out Tonal.apk app-release-unsigned.apk`, install it and try every widget.
5. Tag the commit, publish the APK on GitHub, then submit the app to F-Droid. The store texts are in `fastlane`; screenshots are still missing.
