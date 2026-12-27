package com.sam.samaa;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * In-app update check against the public GitHub release.
 *
 * The only thing that decides an offer is the release body's bare `versionCode: N` line.
 * No line, a line we cannot read, or two lines that disagree -> no offer at all.
 * A tag, a file name or a number in prose is never used as a version.
 */
public class Update {

    public static class HashMismatch extends Exception {
        public final String got;
        HashMismatch(String got) { super("sha256 mismatch: " + got); this.got = got; }
    }

    public static final String REPO = "SAMEHGOBA/samaa-weather";
    public static final String API = "https://api.github.com/repos/" + REPO + "/releases/latest";

    public static class Info {
        public int versionCode;
        public String versionName = "";
        public String notes = "";
        public String apkUrl = "";
        public long size;
        public String sha256 = "";
    }

    /** Reads every bare `versionCode: N` line. Null means "cannot tell", which means no offer. */
    public static Integer parseVersionCode(String body) {
        if (body == null) return null;
        List<Integer> found = new ArrayList<>();
        for (String raw : body.split("\n")) {
            String line = raw.trim();
            if (line.endsWith("\r")) line = line.substring(0, line.length() - 1).trim();
            if (!line.startsWith("versionCode:")) continue;
            String rest = line.substring("versionCode:".length()).trim();
            if (rest.isEmpty()) continue;
            for (int i = 0; i < rest.length(); i++) {
                if (!Character.isDigit(rest.charAt(i))) return null; // trailing words: unreadable
            }
            try {
                found.add(Integer.parseInt(rest));
            } catch (Exception e) {
                return null;
            }
        }
        if (found.isEmpty()) return null;
        int first = found.get(0);
        for (int v : found) if (v != first) return null; // body contradicts itself
        return first;
    }

    /** Reads a bare `SHA-256: <64 hex>` line. Null when missing, malformed or contradictory. */
    public static String parseSha256(String body) {
        if (body == null) return null;
        java.util.List<String> found = new java.util.ArrayList<>();
        for (String raw : body.split("\n")) {
            String line = raw.trim();
            if (line.endsWith("\r")) line = line.substring(0, line.length() - 1).trim();
            String lower = line.toLowerCase();
            if (!lower.startsWith("sha-256:") && !lower.startsWith("sha256:")) continue;
            String rest = line.substring(line.indexOf(':') + 1).trim();
            if (!isHex64(rest)) return null;
            found.add(rest.toLowerCase());
        }
        if (found.isEmpty()) return null;
        String first = found.get(0);
        for (String v : found) if (!v.equals(first)) return null;
        return first;
    }

    static boolean isHex64(String s) {
        if (s == null || s.length() != 64) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!hex) return false;
        }
        return true;
    }

    public static String sha256Hex(File f) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        InputStream in = new java.io.FileInputStream(f);
        byte[] buf = new byte[65536];
        int n;
        while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        in.close();
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", "Samaa-Android");
        c.setRequestProperty("Accept", "application/vnd.github+json");
        int code = c.getResponseCode();
        InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
        if (in == null) throw new Exception("HTTP " + code);
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        in.close();
        c.disconnect();
        if (code >= 400) throw new Exception("HTTP " + code);
        return new String(bo.toByteArray(), "UTF-8");
    }

    /** Null when there is nothing safe to offer. */
    public static Info check() {
        try {
            JSONObject o = new JSONObject(get(API));
            Integer code = parseVersionCode(o.optString("body", ""));
            if (code == null) return null;
            String bodyHash = parseSha256(o.optString("body", ""));
            if (bodyHash == null) return null; // no hash line means no offer
            JSONArray assets = o.optJSONArray("assets");
            String url = null;
            long size = 0;
            String assetDigest = null;
            if (assets != null) {
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject a = assets.getJSONObject(i);
                    String name = a.optString("name", "");
                    if (!name.toLowerCase().endsWith(".apk")) continue;
                    url = a.optString("browser_download_url", null);
                    size = a.optLong("size", 0);
                    String dig = a.optString("digest", "");
                    if (dig.toLowerCase().startsWith("sha256:")) assetDigest = dig.substring(7).trim().toLowerCase();
                    if (url != null) break;
                }
            }
            if (url == null || url.isEmpty()) return null;
            // if GitHub publishes its own digest for the asset, it must agree with the body
            if (assetDigest != null && !assetDigest.equals(bodyHash)) return null;
            Info info = new Info();
            info.versionCode = code;
            info.versionName = o.optString("tag_name", "");
            if (info.versionName.startsWith("v")) info.versionName = info.versionName.substring(1);
            info.notes = o.optString("body", "");
            info.apkUrl = url;
            info.size = size;
            info.sha256 = bodyHash;
            return info;
        } catch (Exception e) {
            return null;
        }
    }

    /** Keeps the file only when its hash matches. Anything else deletes it. */
    public static File verifyOrDelete(File f, String expected) throws Exception {
        String got = sha256Hex(f);
        if (expected == null || !expected.equalsIgnoreCase(got)) {
            f.delete();
            throw new HashMismatch(got);
        }
        return f;
    }

    public static File download(android.content.Context c, Info info) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(info.apkUrl).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(60000);
        conn.setRequestProperty("User-Agent", "Samaa-Android");
        conn.setInstanceFollowRedirects(true);
        int code = conn.getResponseCode();
        if (code >= 400) throw new Exception("HTTP " + code);
        File dir = new File(c.getCacheDir(), "updates");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "samaa-" + info.versionCode + ".apk");
        InputStream in = conn.getInputStream();
        FileOutputStream fo = new FileOutputStream(out);
        byte[] buf = new byte[32768];
        int n;
        while ((n = in.read(buf)) > 0) fo.write(buf, 0, n);
        fo.close();
        in.close();
        conn.disconnect();
        return verifyOrDelete(out, info.sha256);
    }
}
