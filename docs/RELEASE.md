# Releasing ArticleOne

## Debug APK (already signed, installable as-is)

Every CI build produces `app-debug.apk`, signed with the committed
`keystore/debug.keystore` (alias `articleone-debug`). Because that keystore
is fixed and versioned in the repo, every build — today or a year from now —
signs with the same key, so installing a newer debug APK over an older one
upgrades the app in place instead of requiring an uninstall.

Install it directly on an Android 10+ device: copy the APK over, open it, and
allow "install unknown apps" for whichever app you used to open it (Files,
Chrome, etc.) when prompted.

## Release AAB (ships unsigned on purpose)

CI also produces `app-release.aab`. It is **intentionally unsigned** — only
you should hold the key used to publish to Google Play. To sign it:

1. Generate a release keystore (once), if you don't already have one:
   ```
   keytool -genkeypair -v -keystore release.keystore -storetype PKCS12 \
     -alias articleone-release -keyalg RSA -keysize 2048 -validity 10000
   ```
   Keep `release.keystore` and its passwords somewhere safe and **never**
   commit them to the repo — losing this key means you can never publish an
   update to the same Play Store listing again.
2. Sign the AAB with `jarsigner` or Android's `apksigner`/Play App Signing:
   - Easiest: upload the unsigned AAB and let **Google Play App Signing**
     manage the release key for you (Play Console handles signing on
     upload after you opt in once).
   - Or sign locally:
     ```
     jarsigner -keystore release.keystore -signedjar app-release-signed.aab \
       app-release.aab articleone-release
     ```
3. Upload the (now signed, or Play-App-Signing-enrolled) AAB in Play Console
   under Production/Testing tracks as usual.

## Version bumps

Bump `versionCode` and `versionName` in `app/build.gradle.kts` before each
release build; `applicationId` (`com.articleone.app`) must never change, or
it will be treated as a different app by the Play Store and by users'
devices.
