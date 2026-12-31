package id.sahallab.phantom;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.core.content.FileProvider;
import androidx.preference.PreferenceManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;


/**
 * Pembaruan dalam aplikasi dari GitHub Releases sahallab/phantom.
 * Repo bersifat privat: tanpa token, API GitHub menjawab 404, jadi
 * token opsional dibaca dari preferensi "phantom_github_token"
 * (diisi pengguna sendiri, tidak pernah ditanam di APK).
 */
public final class PhantomUpdater {
    private static final String API_LATEST =
            "https://api.github.com/repos/sahallab/phantom/releases/latest";
    public static final String PREF_TOKEN = "phantom_github_token";

    private PhantomUpdater() {
    }

    /** Bandingkan versi semver "v0.2.0" vs "0.1.0": >0 bila a lebih baru. */
    public static int compareVersions(String a, String b) {
        int[] pa = parse(a), pb = parse(b);
        for (int i = 0; i < 3; i++) {
            if (pa[i] != pb[i]) return pa[i] - pb[i];
        }
        return 0;
    }

    private static int[] parse(String v) {
        int[] out = new int[3];
        if (v == null) return out;
        String s = v.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        int dash = s.indexOf('-');
        if (dash >= 0) s = s.substring(0, dash);
        String[] parts = s.split("\\.");
        for (int i = 0; i < Math.min(3, parts.length); i++) {
            try {
                out[i] = Integer.parseInt(parts[i].replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
                out[i] = 0;
            }
        }
        return out;
    }

    public static void checkForUpdate(Activity activity, boolean manual) {
        Handler ui = new Handler(Looper.getMainLooper());
        if (manual) {
            Toast.makeText(activity, "Memeriksa pembaruan Phantom...",
                    Toast.LENGTH_SHORT).show();
        }
        new Thread(() -> {
            try {
                SharedPreferences sp =
                        PreferenceManager.getDefaultSharedPreferences(activity);
                String token = sp.getString(PREF_TOKEN, "");
                JSONObject rel = getJson(API_LATEST, token);
                String tag = rel.optString("tag_name", "");
                String current = activity.getPackageManager()
                        .getPackageInfo(activity.getPackageName(), 0).versionName;
                if (compareVersions(tag, current) <= 0) {
                    if (manual) {
                        ui.post(() -> Toast.makeText(activity,
                                "Phantom " + current + " sudah versi terbaru",
                                Toast.LENGTH_LONG).show());
                    }
                    return;
                }
                JSONArray assets = rel.optJSONArray("assets");
                String assetUrl = null, assetName = null;
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        if (a.optString("name", "").endsWith(".apk")) {
                            assetUrl = a.optString("url");
                            assetName = a.optString("name");
                            break;
                        }
                    }
                }
                if (assetUrl == null) {
                    if (manual) {
                        ui.post(() -> Toast.makeText(activity,
                                "Rilis " + tag + " tidak berisi APK",
                                Toast.LENGTH_LONG).show());
                    }
                    return;
                }
                String url = assetUrl, name = assetName;
                ui.post(() -> new AlertDialog.Builder(activity)
                        .setTitle("Pembaruan Phantom " + tag)
                        .setMessage("Versi sekarang " + current
                                + ". Unduh dan pasang " + name + "?")
                        .setPositiveButton("Unduh", (d, w) ->
                                downloadAndInstall(activity, url, name, token, ui))
                        .setNegativeButton("Nanti", null)
                        .show());
            } catch (Exception e) {
                if (manual) {
                    ui.post(() -> Toast.makeText(activity,
                            "Gagal memeriksa pembaruan: " + e.getMessage()
                                    + " (repo privat butuh token di pengaturan)",
                            Toast.LENGTH_LONG).show());
                }
            }
        }, "phantom-updater").start();
    }

    private static JSONObject getJson(String url, String token) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("Accept", "application/vnd.github+json");
        if (token != null && !token.isEmpty()) {
            c.setRequestProperty("Authorization", "Bearer " + token);
        }
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        int code = c.getResponseCode();
        if (code != 200) throw new Exception("HTTP " + code);
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                c.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
        }
        return new JSONObject(sb.toString());
    }

    private static void downloadAndInstall(Activity activity, String assetUrl,
                                           String name, String token, Handler ui) {
        Toast.makeText(activity, "Mengunduh " + name + "...",
                Toast.LENGTH_LONG).show();
        new Thread(() -> {
            try {
                HttpURLConnection c =
                        (HttpURLConnection) new URL(assetUrl).openConnection();
                c.setRequestProperty("Accept", "application/octet-stream");
                if (token != null && !token.isEmpty()) {
                    c.setRequestProperty("Authorization", "Bearer " + token);
                }
                c.setConnectTimeout(20000);
                c.setReadTimeout(60000);
                File dir = new File(activity.getCacheDir(), "updates");
                if (!dir.exists() && !dir.mkdirs()) throw new Exception("cache");
                File apk = new File(dir, name);
                File part = new File(dir, name + ".part");
                try (InputStream in = c.getInputStream();
                     FileOutputStream out = new FileOutputStream(part)) {
                    byte[] buf = new byte[65536];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
                if (!part.renameTo(apk)) throw new Exception("rename");
                Uri uri = FileProvider.getUriForFile(activity,
                        activity.getPackageName() + ".provider", apk);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri,
                        "application/vnd.android.package-archive");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_ACTIVITY_NEW_TASK);
                ui.post(() -> activity.startActivity(intent));
            } catch (Exception e) {
                ui.post(() -> Toast.makeText(activity,
                        "Unduhan gagal: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }, "phantom-download").start();
    }
}
