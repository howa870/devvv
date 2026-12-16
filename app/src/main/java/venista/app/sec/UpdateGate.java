package venista.app.sec;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Forced update. On start this quietly asks a manifest on the project's GitHub repo for the lowest
 * build still allowed; if this build is older it blocks the whole app behind a screen that can only
 * be left by updating through Telegram. Once it has seen that the build is out of date it remembers
 * that (fail-closed), so going offline does not lift the block.
 *
 * Hardening: the manifest URL and the Telegram link are never present as text — they are AES-GCM
 * blobs in {@link Vt}, whose key is rebuilt in memory from a scrambled table. The stored "blocked"
 * state and the required build are kept under non-descriptive, lightly scrambled preference keys.
 * The build number itself ({@link #CODE}) is the one value that moves each release.
 */
public final class UpdateGate {
    /** This build's number. Raise it every release; the repo manifest's min_code gates older ones. */
    public static final int CODE = 1;

    // scrambled preference names (no telling words in the dump)
    private static final String BOX = "ifl_core_state";
    private static final String K_REQ = "s_rq";   // required min build (obfuscated)
    private static final String K_HIT = "s_fl";   // have we ever seen "outdated"

    private static volatile boolean blocked;
    private static volatile Application app;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private UpdateGate() {}

    public static void start(Application a) {
        app = a;
        // 1) decide from what we already persisted (works even with no network)
        try {
            SharedPreferences p = a.getSharedPreferences(BOX, Context.MODE_PRIVATE);
            if (p.getBoolean(K_HIT, false)) {
                int req = unmask(p.getInt(K_REQ, 0));
                if (CODE < req) blocked = true;
            }
        } catch (Throwable ignored) { }

        // 2) enforce on every Instagram screen
        a.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity act) { enforce(act); }
            @Override public void onActivityCreated(Activity act, Bundle b) { enforce(act); }
            @Override public void onActivityStarted(Activity act) { }
            @Override public void onActivityPaused(Activity act) { }
            @Override public void onActivityStopped(Activity act) { }
            @Override public void onActivitySaveInstanceState(Activity act, Bundle b) { }
            @Override public void onActivityDestroyed(Activity act) { }
        });

        // 3) check the repo in the background
        new Thread(UpdateGate::check, "vn-gate").start();
    }

    public static boolean isBlocked() { return blocked; }

    /** The Telegram link to update through. */
    public static String telegram() { return Vt.g(0); }

    private static void enforce(final Activity act) {
        if (!blocked || act == null) return;
        String n = act.getClass().getName();
        if (n.startsWith("venista.app.activity.update")) return; // the gate screen itself
        // allow the gate's own package screens through, block everything else (Instagram)
        try {
            Intent i = new Intent();
            i.setClassName(act, "venista.app.activity.update.ifl_a_update");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            act.startActivity(i);
        } catch (Throwable ignored) { }
    }

    private static void check() {
        HttpURLConnection c = null;
        try {
            String url = Vt.g(2); // the version manifest on the repo
            if (url == null || url.isEmpty()) return;
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(7000);
            c.setReadTimeout(7000);
            c.setRequestProperty("Accept", "application/json");
            int code = c.getResponseCode();
            if (code != 200) return;
            String body;
            try (InputStream in = c.getInputStream()) {
                java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[4096]; int r;
                while ((r = in.read(buf)) != -1) b.write(buf, 0, r);
                body = new String(b.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
            }
            int min = new org.json.JSONObject(body).optInt("min_code", 0);
            if (min <= 0) return;
            if (CODE < min) {
                try {
                    app.getSharedPreferences(BOX, Context.MODE_PRIVATE).edit()
                            .putBoolean(K_HIT, true).putInt(K_REQ, mask(min)).apply();
                } catch (Throwable ignored) { }
                blocked = true;
                MAIN.post(UpdateGate::kick);
            }
        } catch (Throwable ignored) {
            // network failure: do not brick; the persisted state (if any) already decided
        } finally {
            if (c != null) try { c.disconnect(); } catch (Throwable ignored) { }
        }
    }

    /** Launch the gate immediately onto whatever is on screen. */
    private static void kick() {
        try {
            Intent i = new Intent();
            i.setClassName(app, "venista.app.activity.update.ifl_a_update");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            app.startActivity(i);
        } catch (Throwable ignored) { }
    }

    // a light reversible scramble so the stored number is not plainly readable
    private static int mask(int v) { return (v ^ 0x5A5A) + 777; }
    private static int unmask(int v) { return (v - 777) ^ 0x5A5A; }
}
