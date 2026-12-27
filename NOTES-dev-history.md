# Development notes

Working notes from the build, kept for context. Paths that named the release key
have been removed; the key is held outside this tree and read from the environment.

# Material 3 rebuild — state notes (Dec 25, 07:11 EET)

## Proven so far
- SDK repaired: /workspace/sdk/platforms/android-34/android.jar, /workspace/sdk/build-tools/34.0.0 (symlink -> android-14) with aapt2/d8/apksigner/zipalign. Symlinks /workspace/sdk/android-14 and /workspace/sdk/android-34 keep the old the old build directory/build.sh working.
- AARs in /workspace/aar/*.aar (30), extracted to /workspace/aar/x/<name>/ (classes.jar + res).
- `aapt2 compile --dir <lib res> -o build/libres/<name>.zip` per library, then
  `aapt2 link -o build/base.apk -I android.jar --manifest ... --java build/gen -R build/res.zip -R build/libres/*.zip --auto-add-overlay`
  WORKS with Material 1.12.0 + appcompat 1.7.0 + recyclerview etc. base.apk 2.1 MB, Material resources resolved.
- Test project: /workspace/m3test (trivial MaterialCardView + MaterialButton + MaterialSwitch layout, Theme.Material3.DayNight.NoActionBar).

## Open issues to fix next
1. `androidx.lifecycle.LifecycleOwner` missing at compile: lifecycle-common.jar from Google Maven is a Kotlin-MPP metadata jar (8 KB, no classes).
   Fix: fetch androidx/lifecycle/lifecycle-common-jvm/2.8.0/lifecycle-common-jvm-2.8.0.jar (and lifecycle-runtime-android already fetched).
2. d8 8.2 NPE: `java.lang.NullPointerException ... appcompat/classes.jar:ActionBarDrawerToggle$1.class` when dexing all libs + app classes at once.
   Try in order: (a) d8 with an existing empty output dir and jars as separate inputs; (b) `--no-desugaring`; (c) newer d8 (build-tools 35 / R8 jar from Maven `com.android.tools:r8`); (d) strip duplicate classes across jars first.
3. Test-code bug: R class is com.test.m3.R (manifest package), not com.test.R.
4. Emulator: /dev/kvm absent; 1 vCPU, ~1 GB RAM. One honest attempt only, after the Material build works.
5. Font: subset the old build directory/assets/fonts/Cairo.ttf (variable, 600 KB) to 400/700 with fontTools; verify Arabic coverage using Sam's own sentence before/after (e.g. «الجو النهاردة عامل إيه في القاهرة»).

## Rule from main
Sam's apps ship on Material 3 Expressive. Data layer (Api, Snapshot, Climate, SeaCatalog, Store, Alerts, Fmt) must not change. Nothing ships unseen.

## Export kit (for the build AFTER Sam's verdict on 1.0)
Kit stored at /workspace/export-kit/export-kit (README.md, WARNING-AR.txt, src/exportkit/*.java, test/ExportKitTest.java).
Kit tests pass off-device: javac -encoding UTF-8 -d /tmp/ekout src/exportkit/*.java test/ExportKitTest.java && java -cp /tmp/ekout ExportKitTest  ->  ALL PASS.

Samaa allow-list plan (SharedPreferences file "samaa"):
  allowed: cities, theme, mode, seaMode, seaId, alerts, units
    (keys are already independent in Store: "mode" = display light/dark, "seaMode" = auto/manual,
     "seaId" = which sea. Automatic location and a hand-picked sea can both be true at once and
     both survive a restore because they are three separate keys.)
  blocked: idx? (no - it is the current city pointer; allowed is fine, it is not private), clim_*, al_* (caches), any key holding a path
  never travels: clim_* cache, al_* alert-seen timestamps, snap_*.json files in filesDir
  data he made: cities JSON (his saved cities) -> an entry in the ZIP as cities.json
  APK step: copy from PackageManager.getApplicationInfo(...).sourceDir into the ZIP (kit does not do it)
  destination: ACTION_CREATE_DOCUMENT, never a fixed path
  Arabic: kit's WARNING-AR is keyboard-specific (clipboard/words). Adapt to Samaa's content, keep the shape:
    title -> warning before export -> after save "الملف غير مشفّر. احفظه في مكان آمن." -> refused count.
  On-screen line about alerts (main's request): the alert-seen timestamps are not exported, so after a
  restore he may get one alert he already had. Say it in one line on the export screen rather than
  letting him think the restore broke.

## Launch crash, 1.0 (Dec 25, 13:26) — cause and fix
Cause: WeatherIconView had only a (Context) constructor but is inflated from XML in activity_main.xml,
item_hour.xml and item_day.xml -> InflateException / NoSuchMethodException in setContentView -> instant close.
Fix: added (Context, AttributeSet) and (Context, AttributeSet, int).

Build is now Gradle + AGP 8.5.2 (real com.google.android.material:material:1.12.0), project at
this project (namespace com.sam.samaa, minSdk 24, compile/target 34, versionCode 2 / 1.0.1,

Launch verification without a device: Robolectric 4.13 launch tests in app/src/test/java/com/sam/samaa/LaunchTest.java
(MainActivity, SettingsActivity, CitiesActivity) — 3 tests, 0 failures, on both debug and release variants.
Negative control: removing the AttributeSet constructors makes mainActivityLaunches FAIL with
android.view.InflateException -> NoSuchMethodException, i.e. the test reproduces Sam's crash.
Emulator: not possible here — no /dev/kvm, 1 vCPU, ~1 GB RAM.
Extra verification added (same APK, no app-code change): RenderTest.java (2 tests) renders a cached snapshot through
MainActivity.render() and asserts the actual strings — 16°, «غيوم متفرقة», 4 day rows, 24 hourly cells,
sea title/tide/climate, plus the no-sea/no-climate fallback. Suite is now 5 tests, all green on debug and release.
Binary proof from the shipped APK: dexdump of app-release.apk/classes.dex lists WeatherIconView <init>
(Context), (Context, AttributeSet) and (Context, AttributeSet, int).
Note: a test that asserted values straight after launch was flaky because MainActivity's live refresh overwrote
them — the render test now sets a.snap and calls a.render() directly.

## Standing rule from Sam (Dec 25, 13:50): GitHub release + in-app updater
Every app goes up on GitHub and updates from inside the app. Not before 1.0.1 is confirmed opening.
- package: com.sam.samaa ; repo requested: samaa-weather (owner to be given by main/release agent)
- release asset: samaa-<versionName>.apk ; tag v<versionName> ; body must carry a line `versionCode: N`
- repo: SAMEHGOBA/samaa-weather (public) -> api.github.com/repos/SAMEHGOBA/samaa-weather/releases/latest
- updater: GitHub releases/latest (public repo, no token in the app), strict regex ^versionCode:\s*(\d+)$ on the body,
  offer only if N > BuildConfig.VERSION_CODE, else no offer at all; pick the .apk asset, download to cache,
  hand off with FileProvider + ACTION_VIEW + REQUEST_INSTALL_PACKAGES, unknown-sources prompt handled.
- needs: <provider> FileProvider in manifest, res/xml/file_paths.xml, permission REQUEST_INSTALL_PACKAGES, card in MainActivity.

Updater parse rule (decided, to be tested): read the body line by line, collect every bare `versionCode: N` line.
- none found -> no offer
- one found -> that N
- two or more, all identical -> that N
- two or more with different values (an edited release) -> NO offer (ambiguous, fail closed, never guess)
- offer only if N > BuildConfig.VERSION_CODE
Tests: higher / equal / lower / missing line / line with trailing words / number in prose / duplicate identical / duplicate conflicting.

## Updater SHA-256 verification (added after 1.1 was published, for the next version)
- Update.parseSha256(body): reads a bare `SHA-256: <64 hex>` or `sha256: <64 hex>` line; missing, malformed,
  wrong length, non-hex, or two lines that disagree -> null -> no offer.
- Update.check(): also reads GitHub's asset `digest` field ("sha256:...") and refuses when it disagrees with the body line.
- Update.verifyOrDelete(file, expected): hashes the downloaded file; mismatch or null expected -> deletes the file and
  throws HashMismatch. MainActivity shows «الملف اللي نزل مش مطابق للبصمة... فاتمسح» and re-enables the button.
- Tests: UpdateHashTest (8) + UpdateLiveTest (real release: versionCode 3, versionName 1.1, hash matches, 4.6 MB download verified).
- Suite total 26 tests. Published 1.1 (versionCode 3) intentionally left as-is; this ships with the next bump (1.2 / versionCode 4).

## Export kit integrated (1.2 / versionCode 4, staged Dec 26)
Kit: /workspace/export-kit2/export-kit (sha256 4834405a06dae0aa41b885086b0254846153554a08803cd5e6d599fed46d7cea, 9 files).
Sources copied unchanged to app/src/main/java/exportkit/.
Samaa side: com.sam.samaa.Export (allow-list + settings map + cities.json + ApkInBundle) and ExportActivity
(res/ layout activity_export.xml), reached from Settings -> «نسخة كاملة» -> exportRow.
Allow-list: cities, theme, mode, seaMode, seaId, alerts, units. Blocked: clim, alerts_seen. No prefixes.
Destination: ACTION_CREATE_DOCUMENT only; zip built in cacheDir then copied to the picked Uri.
Tests: ExportTest (3) — bundle has README.txt, settings.json, data/cities.json, app/com.sam.samaa.apk (PK magic, >10KB);
cache and alert keys absent; refusal counted; path value refused; unknown key refused.
Screen renders: ScreenRenderTest writes /workspace/screen-export.png and /workspace/screen-settings.png.
Suite: 30 tests green. Staged APK: /downloads/samaa-weather-1.2-staged.apk
  md5 d13f5d311c503eab588b990d8f3b87a1  sha256 26fdfe160912e2a4617e5e1d4bb4c4887012819aef9f3bcff3f39c46da97f0a4
OPEN: no import screen yet — SettingsBundle.read is available and shares the policy but nothing calls it.

## Note for anyone compiling the export kit off-device
The kit README's javac line fails as written because exportkit/ApkInBundle.java imports android.content.Context.
Off-device, compile every kit file EXCEPT ApkInBundle:
  javac -encoding UTF-8 -d /tmp/ek src/exportkit/BundleZip.java src/exportkit/Counts.java \
        src/exportkit/ExportPolicy.java src/exportkit/Json.java src/exportkit/SecretFilter.java \
        src/exportkit/SettingsBundle.java test/ExportKitTest.java && java -cp /tmp/ek ExportKitTest
ApkInBundle compiles only inside the Android build (it is the one Android-side file, by design).

## Import half (added Dec 26, same build as 1.2)
ExportActivity now has «استرجع من ملف» -> ACTION_OPEN_DOCUMENT, copies the picked Uri to cache, BundleZip.read,
SettingsBundle.read(json, packageName, map, Export.policy()) -> applied to SharedPreferences by type,
data/cities.json -> Store.saveCities. Foreign app id or a newer file version throws and is reported as
«الملف ده مش ملف سماء». Result line: «تم: N إعداد، M مدينة» + «اتجاهل K حقل مش بيتنقل (X محجوب، Y مش معروف، Z قيم مش بتنفع)».
Tests: ImportTest (4) — old file with clim_*/al_* refused by reason (unknown=2, value=1) and the two named keys land;
foreign file refused; newer version refused; export->import round trip lands theme/seaId/seaMode/units.
