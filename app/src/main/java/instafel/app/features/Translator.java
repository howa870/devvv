package instafel.app.features;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/**
 * Translates with Google Translate's public web endpoint into the language chosen in the settings.
 * The text is sent to Google, and only when the user taps Translate.
 */
public final class Translator {
    private static final String PREFS = "ifl_translate";
    public static final String[] CODES = {"ar", "en", "fa", "tr", "ku", "ur", "fr", "de", "es", "ru", "hi", "zh-CN", "ja", "ko"};
    public static final String[] NAMES = {"العربية", "English", "فارسی", "Türkçe", "Kurdî", "اردو", "Français", "Deutsch", "Español", "Русский", "हिन्दी", "中文", "日本語", "한국어"};

    public interface Result {
        void done(String text);
    }

    private Translator() {}

    public static int selected(Context c) {
        String code = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("to", "ar");
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(code)) return i;
        return 0;
    }

    public static void select(Context c, int index) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("to", CODES[index]).apply();
    }

    /** Calls back on the main thread; null means it failed. */
    public static void translate(Context c, String text, Result result) {
        final String to = CODES[selected(c)];
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            String out = null;
            try {
                out = request(text, to);
            } catch (Throwable ignored) { }
            final String shown = out;
            main.post(() -> result.done(shown));
        }, "IflTranslate").start();
    }

    private static String request(String text, String to) throws Exception {
        String body = "q=" + URLEncoder.encode(text, "UTF-8");
        HttpURLConnection c = (HttpURLConnection) new URL(
                "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&dt=t&tl=" + to).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        try {
            c.getOutputStream().write(body.getBytes("UTF-8"));
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = c.getInputStream()) {
                byte[] buffer = new byte[4096];
                int n;
                while ((n = in.read(buffer)) > 0) bytes.write(buffer, 0, n);
            }
            JSONArray parts = new JSONArray(bytes.toString("UTF-8")).getJSONArray(0);
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) out.append(parts.getJSONArray(i).getString(0));
            return out.toString();
        } finally {
            c.disconnect();
        }
    }
}
