package exportkit;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Map;

/**
 * The one Android-side piece: puts the app's own APK into the bundle.
 *
 * Sam's rule for these exports is one ZIP that holds the app itself, a file of settings and a file
 * of the data the person created. The kit is Android-free on purpose, so this single step lives
 * here: give it a Context and the entries map, and it adds app/<package>.apk from the installed
 * package. Everything else stays pure.
 *
 * Call it last, right before BundleZip.write:
 *
 *     Map<String, byte[]> entries = new LinkedHashMap<>();
 *     entries.put("words.txt", words);
 *     ApkInBundle.add(ctx, entries);            // app/<package>.apk
 *     BundleZip.write(target, readme, settings, entries);
 */
public final class ApkInBundle {

    /** Reads the installed APK and adds it to the entries. Returns its size in bytes. */
    public static long add(android.content.Context c, Map<String, byte[]> entries) throws Exception {
        String path = c.getApplicationInfo().sourceDir;
        File apk = new File(path);
        long size = apk.length();
        if (size <= 0) throw new IllegalStateException("cannot read the installed APK");
        if (size > BundleZip.MAX_ENTRY_BYTES) throw new IllegalStateException("APK too big for a bundle");
        entries.put("app/" + c.getPackageName() + ".apk", read(apk));
        return size;
    }

    private static byte[] read(File f) throws Exception {
        InputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream((int) Math.min(f.length(), 64L * 1024 * 1024));
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }

    private ApkInBundle() { }
}
