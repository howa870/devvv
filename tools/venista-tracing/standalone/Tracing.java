package tracing;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Environment;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/**
 * Standalone, zero-dependency "flight recorder" for Android apps (Instagram mods in particular).
 *
 * Drop this ONE file into any package and wire it up with two calls:
 *   1) Tracing.install(application)                         // in Application.onCreate
 *   2) Tracing.http(method, url)                            // in the request builder (see README)
 * Then sprinkle Tracing.step("feature", "...") / Tracing.event("TAG", "...") anywhere.
 * Call Tracing.export(context) to write the log to Downloads/<APP>/.
 *
 * Nothing here throws into the host app; every entry point swallows its own errors.
 * Free to use (0BSD-style), no attribution required.
 */
public final class Tracing {
    private Tracing() {}

    // ---- configuration ----------------------------------------------------------------------
    /** Folder name under Downloads where reports are written. */
    public static String FOLDER = "Tracing";
    /** SharedPreferences file + keys that gate recording (wire these to your settings UI). */
    public static String PREFS = "tracing_prefs";
    public static String KEY_ON = "trace";       // master switch
    public static String KEY_TAPS = "trace_taps"; // also record taps
    /** When on, full request URLs (query values included) are logged; otherwise just the path. */
    public static volatile boolean FULL_NET = false;

    private static final int MAX = 4000;          // ring-buffer size
    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX);
    private static final SimpleDateFormat TS = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);
    private static Application app;
    private static float downX, downY;

    // ---- gating -----------------------------------------------------------------------------
    public static boolean enabled() {
        try {
            SharedPreferences p = prefs();
            return p != null && p.getBoolean(KEY_ON, false);
        } catch (Throwable t) { return false; }
    }

    private static boolean tapsOn() {
        try { SharedPreferences p = prefs(); return p != null && p.getBoolean(KEY_TAPS, false); }
        catch (Throwable t) { return false; }
    }

    private static SharedPreferences prefs() {
        return app == null ? null : app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---- recording API ----------------------------------------------------------------------
    /** A cheap breadcrumb for a feature outcome; only kept while tracing is on. */
    public static void step(String area, String message) {
        if (!enabled()) return;
        add("STEP " + area + ": " + message);
    }

    /** An always-recorded (while on) event with a short tag. */
    public static void event(String tag, String message) {
        if (!enabled()) return;
        add(tag + " " + message);
    }

    /** Record a caught exception. */
    public static void fail(String area, Throwable t) {
        if (!enabled() || t == null) return;
        add("ERROR " + area + ": " + t);
    }

    /** Call for every network request the app builds. */
    public static void http(String method, String url) {
        if (!enabled() || url == null) return;
        try {
            String shown = url;
            if (!FULL_NET) {
                int q = url.indexOf('?');
                shown = q >= 0 ? url.substring(0, q) : url; // drop query (may hold tokens)
            }
            add("NET " + (method == null ? "?" : method) + " " + shown);
        } catch (Throwable ignored) { }
    }

    private static synchronized void add(String line) {
        try {
            if (RING.size() >= MAX) RING.pollFirst();
            RING.addLast(TS.format(new Date()) + " " + line);
        } catch (Throwable ignored) { }
    }

    // ---- install ----------------------------------------------------------------------------
    public static void install(Application application) {
        if (app != null || application == null) return;
        app = application;
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity a) {
                    event("SCREEN", a.getClass().getName());
                    hookTaps(a);
                }
                @Override public void onActivityCreated(Activity a, Bundle b) { }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityPaused(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { }
            });
        } catch (Throwable ignored) { }
    }

    // ---- taps: wrap the window callback so we can name the view under each touch -------------
    private static void hookTaps(Activity a) {
        try {
            if (!tapsOn()) return;
            final Window w = a.getWindow();
            if (w == null) return;
            final Window.Callback orig = w.getCallback();
            if (orig == null || Proxy.isProxyClass(orig.getClass())) return;
            Window.Callback wrapped = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class[]{Window.Callback.class},
                    (proxy, method, args) -> {
                        try {
                            if ("dispatchTouchEvent".equals(method.getName()) && args != null
                                    && args.length == 1 && args[0] instanceof MotionEvent) {
                                MotionEvent e = (MotionEvent) args[0];
                                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                                    downX = e.getRawX(); downY = e.getRawY();
                                } else if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                                    String name = idNameUnder(a, downX, downY);
                                    if (name != null) event("TAP", name);
                                }
                            }
                        } catch (Throwable ignored) { }
                        return method.invoke(orig, args);
                    });
            w.setCallback(wrapped);
        } catch (Throwable ignored) { }
    }

    /** Resource-entry name of the deepest visible view under a screen point, or null. */
    private static String idNameUnder(Activity a, float x, float y) {
        try {
            View root = a.getWindow().getDecorView();
            View hit = deepest(root, x, y);
            return hit == null ? null : idNameOf(hit);
        } catch (Throwable t) { return null; }
    }

    private static View deepest(View v, float x, float y) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        if (x < loc[0] || y < loc[1] || x > loc[0] + v.getWidth() || y > loc[1] + v.getHeight()) return null;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) {
                View hit = deepest(g.getChildAt(i), x, y);
                if (hit != null) return hit;
            }
        }
        return v;
    }

    /** "@+id/name"-style resource entry name of a view, or its class name. */
    public static String idNameOf(View v) {
        try {
            int id = v.getId();
            if (id != View.NO_ID && id != 0) {
                return v.getResources().getResourceEntryName(id) + " (" + v.getClass().getSimpleName() + ")";
            }
        } catch (Throwable ignored) { }
        return v.getClass().getSimpleName();
    }

    // ---- export -----------------------------------------------------------------------------
    /** Write the current log to Downloads/<FOLDER>/report_<time>.txt and return its path (or null). */
    public static synchronized String export(Context context) {
        try {
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), FOLDER);
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File out = new File(dir, "report_" + System.currentTimeMillis() + ".txt");
            try (OutputStreamWriter wr = new OutputStreamWriter(new FileOutputStream(out))) {
                wr.write("Tracing report\n");
                wr.write("Time: " + new Date() + "\n\n");
                for (String line : RING) { wr.write(line); wr.write('\n'); }
            }
            return out.getAbsolutePath();
        } catch (Throwable t) { return null; }
    }

    public static int size() { synchronized (Tracing.class) { return RING.size(); } }
    public static synchronized void clear() { RING.clear(); }
}
