# سماء (samaa) — source

An Arabic Android weather app with home-screen widgets. Single Gradle module, `:app`,
package `com.sam.samaa`. Everything the app shows comes from Open-Meteo (forecast, air
quality, marine, geocoding, and the ERA5 archive for the 1991-2020 climate averages).
The twelve sky photographs and the Cairo font are bundled in the APK, so the widgets
render correctly with no network and nothing is downloaded at runtime.

## Toolchain

- Gradle 8.7, Android Gradle Plugin 8.5.2. The Gradle wrapper is not in the tree; use any
  Gradle 8.7 installation.
- JDK 17 for Gradle, Java 8 source/target for the app code.
- Android SDK Platform 34 and Build-Tools 34.0.0. `compileSdk` and `targetSdk` are 34,
  `minSdk` is 24.

## First build

1. Create `local.properties` in the repository root with one line:
   `sdk.dir=/path/to/Android/sdk` (this file is deliberately not in the tree).
2. Export `JAVA_HOME` for a JDK 17 and `ANDROID_HOME` for the SDK.
3. Run the tests, then build:

```
gradle :app:testDebugUnitTest
gradle :app:assembleRelease
```

The signed APK lands in `app/build/outputs/apk/release/app-release.apk`.

## Signing

The release key is held outside this tree. Nothing in the source names where the keystore
or its password live; both are read from the environment at build time:

```
export KEYSTORE=/path/to/release.jks
export KEYSTORE_PASSWORD=...
export KEY_ALIAS=samaa
export KEY_PASSWORD=...
```

With `KEYSTORE` unset the build still runs and produces an unsigned APK, which is enough
for tests and for checking the UI. Releases to the user must be signed with the same key
as the installed app, or Android refuses the update.

## Tests

`gradle :app:testDebugUnitTest` runs 41 tests under Robolectric. They are the substitute
for a device: there is no emulator in this environment.

- `LaunchTest` — every activity launches with real layout inflation.
- `RenderTest`, `ScreenRenderTest` — the main screen renders a cached snapshot and the
  expected Arabic strings are on it.
- `SkyRenderTest` — each sky decodes and draws.
- `WidgetLayoutTest`, `WidgetRenderTest` — the widget layouts measure at a real 4x3 cell
  and are rendered to PNG for visual checking.
- `WidgetInflateTest` — **every shipped widget is inflated through `RemoteViews.apply`**,
  the same path the launcher uses. A layout that a launcher cannot inflate fails here.
- `ParcelTest` — the serialised `RemoteViews` for each widget is measured and must stay
  under 600 KB. The binder caps one widget update at about 1 MB; going over it makes the
  launcher show "Can't load widget" with an empty card. This was a real shipped bug in 1.6.
- `UpdateParseTest`, `UpdateHashTest`, `UpdateLiveTest` — the in-app updater's version and
  hash parsing, including the refusal paths.
- `ExportTest`, `ImportTest` — the export/import kit and its allow-list.

## Widget rules that must not be broken

- Only classes on the RemoteViews allowlist may appear in a widget layout (FrameLayout,
  LinearLayout, TextView, ImageView, TextClock, ...). A plain `View`, a ConstraintLayout or
  any custom view inflates fine in a normal layout and fails in a widget.
- Anything set with `setImageViewBitmap` is billed to the 1 MB binder budget. The sky is
  therefore sent as a drawable resource id (`setImageViewResource`), not as a bitmap, and
  the gauge bitmap is capped. Keep `ParcelTest` green.
- The card's rounded corners come from `clipToOutline` on the widget root with a rounded
  background, because a bitmap is no longer drawn with baked-in corners.

## Release and the in-app updater

The app checks
`https://api.github.com/repos/SAMEHGOBA/samaa-weather/releases/latest` and offers an update
when the release body carries a higher `versionCode`. The release body must contain, as
bare lines:

```
versionCode: 9
SHA-256: <sha256 of the attached APK>

## 1.7
- changelog in Egyptian Arabic
```

The updater verifies the downloaded file against that SHA-256 and deletes it if it does not
match. A release without those two lines is invisible to the app.

## Version bump

`app/build.gradle`: raise `versionCode` by one for every build handed to the user, and set
`versionName` to match the release name.

## Files worth knowing

- `app/src/main/java/com/sam/samaa/Widgets.java` — builds the RemoteViews for all four widgets.
- `SkyPhoto.java` — picks the bundled sky for a condition and time of day.
- `Api.java`, `Climate.java` — Open-Meteo requests and the 1991-2020 climate records.
- `Update.java` — the GitHub updater.
- `Export.java`, `Import.java` — the export kit.
- `CREDITS-skies.md` — where each sky photograph came from and its licence.
- `README-export.md` — what the export kit writes and reads.
