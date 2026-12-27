# Export / import in Samaa

Uses the shared export kit (package `exportkit`, copied unchanged into `app/src/main/java/exportkit/`).
Samaa's own side is `com.sam.samaa.Export` (allow-list) and `ExportActivity` (the screen).

Compiling the kit off-device: the kit README's javac line fails, because `ApkInBundle` imports
`android.content.Context`. Compile every kit file except that one:

    javac -encoding UTF-8 -d /tmp/ek src/exportkit/BundleZip.java src/exportkit/Counts.java \
          src/exportkit/ExportPolicy.java src/exportkit/Json.java src/exportkit/SecretFilter.java \
          src/exportkit/SettingsBundle.java test/ExportKitTest.java
    java -cp /tmp/ek ExportKitTest     # ALL PASS

Allow-list (the only keys that travel): cities, theme, mode, seaMode, seaId, alerts, units.
Nothing else is written and nothing else is applied on import — including the climate cache
(`clim_*`) and the alert-seen stamps (`al_*`), which nobody names.
