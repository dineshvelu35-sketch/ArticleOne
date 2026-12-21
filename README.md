# ArticleOne

**One Day. One Article.** Learn the Indian Constitution, one article a day, in
plain language. All content works offline.

## What it is

A native Android app (Kotlin + Jetpack Compose + Material 3) that surfaces one
article per calendar day. Everyone sees the same article on the same date
(counted from 21 Dec 2026), so friends and family can talk about and share
"today's article". It includes:

- Official article text (English, Government of India source), plus a
  simple-language explanation and a real-life example, each authored directly
  in **English, Hindi and Tamil**. Article titles, part and category names are
  shown in all three languages too.
- A Daily Quiz on today's article (counts towards score and streak); quizzes
  of other articles are practice and never use up the daily one.
- A searchable, filterable article library (search works in English, Hindi
  and Tamil, by number or words); bookmarks; a learning streak and
  completion percentage.
- Sharing: straight to WhatsApp as a picture card, as a card to any app, or as
  text, each with a link to get the app. Refer a Friend and Explore More Apps
  in Settings.
- A home-screen widget with today's article (refreshes after midnight).
- A daily reminder at a time the user picks on a 12-hour AM/PM clock, in the
  app's language; tapping it opens the article even if the app is open.
- Light / Dark / System themes, five reading text sizes (Small to Largest),
  and full in-app language switching.
- One AdMob native ad card at the bottom of Home: never in the first two days
  after install, and 10 shares earn 30 ad-free days. Ads are the only thing
  that uses the internet; content, progress and settings stay on the device.
  AdMob ids live in `gradle.properties`; while they are Google's test ids,
  release builds switch ads off.

## Content & sourcing

Official article text is sourced from the Government of India's own
publications - India Code (indiacode.nic.in) for English, and the
Legislative Department's official Hindi and Tamil translations
(legislative.gov.in) where a verified, high-confidence transcription was
obtainable. Where an official Hindi or Tamil transcription could not be
independently verified, the app shows the official **English** text instead,
with a clear in-app notice - it never machine-translates legal text and
labels it "official." Explanations, examples and quiz questions are original
educational content written for this app, not official text, and are
authored directly in all three languages.

The article library is a curated set of **119 entries** covering the
Constitution's most-studied provisions - the Preamble, the complete
Fundamental Rights (Part III), complete Directive Principles (Part IV), all
eleven Fundamental Duties (Article 51A, one per clause), and landmark
articles from the rest of the Constitution (the Union Executive, Parliament,
Judiciary, States, Panchayats, Finance, Elections, Emergency Provisions,
Amendment, and more) - rather than a mechanically "complete" list padded with
empty entries. All 119 have full, verified English official text; a
high-confidence verbatim Hindi or Tamil official transcription could not be
independently obtained for any of them in this pass (source PDFs were either
unreachable, size-limited, or used legacy non-Unicode fonts that garble on
extraction) - so the app falls back to the English official text with an
in-app notice in those two languages, exactly as the no-fabrication policy
requires. The explanation, example and quiz for every article are authored
natively in all three languages regardless. See
`docs/content_report_part_*.md` for exactly which articles were sourced and
from where, and the exact sources attempted for Hindi/Tamil.

A full disclaimer is shown in-app (Settings → About): this is an educational
app, not an official government publication or a substitute for legal advice.

## Project layout

```
app/src/main/kotlin/com/articleone/app/
  data/            content loading, SharedPreferences-backed state, daily-article scheduling
  notifications/   offline WorkManager-based daily reminder
  navigation/      Compose Navigation graph + bottom nav
  ui/              one screen package per feature (home, library, bookmarks, settings, articledetail, quiz, onboarding)
  share/           share card renderer, share/refer intents, app links
  widget/          home-screen widget (RemoteViews) and pin request
  ads/             AdMob native card
  util/            locale switching, permission state helpers
app/src/main/assets/content/   bundled articles.json + meta.json (content never needs the network)
docs/titles_i18n.json          Hindi and Tamil article titles, merged in by docs/merge_content.py
app/src/test/                  JVM + Robolectric unit tests
app/src/androidTest/           instrumented smoke test
keystore/debug.keystore        fixed debug signing key, committed so every CI build can upgrade in place
.github/workflows/android.yml  CI: lint, unit tests, emulator smoke test, debug APK + release AAB, GitHub Release
```

## Building

This repo has no Android SDK / emulator available in some environments
(e.g. a locked-down CI sandbox) - it is built and tested on GitHub Actions,
which has the SDK preinstalled. To build locally with Android Studio or the
command line, you need the Android SDK installed and `ANDROID_HOME` set;
then:

```
./gradlew assembleDebug      # installable debug APK, signed with keystore/debug.keystore
./gradlew bundleRelease      # unsigned release AAB - see docs/RELEASE.md before publishing
./gradlew testDebugUnitTest  # unit tests (DailyArticleScheduler, UserPrefsRepository, bundled-content validation)
./gradlew connectedDebugAndroidTest  # instrumented smoke test, needs a device/emulator
```

## CI / latest build

Every push to `main` runs `.github/workflows/android.yml`, which lints,
unit-tests, builds the debug APK and release AAB, attempts an emulator
smoke test, and publishes a GitHub Release with the APK/AAB attached - see
the repo's Releases page for the latest downloadable build and actual test
results.
