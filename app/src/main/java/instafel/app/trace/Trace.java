package instafel.app.trace;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import instafel.app.diag.Diag;
import instafel.app.ota.IflEnvironment;
import instafel.app.utils.CrashExporter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A flight recorder for building new patches. It keeps the last few thousand events in memory
 * (screens opened, network requests, taps with the id names of the views that were touched) and
 * writes them to Downloads/Instafel on request.
 *
 * Privacy: it records metadata only. Network lines keep the host, path and the NAMES of query
 * parameters, never their values, bodies or headers. Tap lines keep view id names and classes,
 * never the text on screen.
 */
public final class Trace {
    public static final String PREFS = "ifl_features";
    public static final String KEY_TRACE = "trace";
    public static final String KEY_TAPS = "trace_taps";
    private static final int MAX = 6000;
    private static final String BUILD = "recorder-3";

    private static final ArrayDeque<String> BUFFER = new ArrayDeque<>();
    private static final Map<Window, Boolean> WRAPPED = new WeakHashMap<>();
    private static volatile Application app;
    private static final ThreadLocal<SimpleDateFormat> TIME = new ThreadLocal<SimpleDateFormat>() {
        @Override protected SimpleDateFormat initialValue() { return new SimpleDateFormat("HH:mm:ss.SSS", Locale.US); }
    };

    private Trace() {}

    // ---- switches ---------------------------------------------------------------------------------

    public static boolean enabled() {
        return flag(KEY_TRACE, true);
    }

    private static boolean tapsOn() {
        return flag(KEY_TAPS, true);
    }

    private static boolean flag(String key, boolean def) {
        try {
            Application a = app;
            if (a == null) return false;
            return a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(key, def);
        } catch (Throwable t) {
            return false;
        }
    }

    // ---- recording --------------------------------------------------------------------------------

    private static String lastKey = "";
    private static long lastKeyAt;

    public static void event(String tag, String message) {
        try {
            if (!enabled()) return;
            // Instagram builds the same request object several times in a row: log it once.
            synchronized (BUFFER) {
                String key = tag + message;
                long now = System.currentTimeMillis();
                if (key.equals(lastKey) && now - lastKeyAt < 1500) return;
                lastKey = key;
                lastKeyAt = now;
            }
            String line = TIME.get().format(new Date()) + " " + tag + " " + message;
            synchronized (BUFFER) {
                if (BUFFER.size() >= MAX) BUFFER.removeFirst();
                BUFFER.addLast(line);
            }
            Journal.write(app, line);
        } catch (Throwable ignored) { }
    }

    /** Called from patched smali for every network request. Must never throw. */
    public static void http(String method, String url) {
        instafel.app.media.ProfileInfo.record(url);
        try {
            if (!enabled() || url == null) return;
            String clean = url;
            int q = clean.indexOf('?');
            String names = "";
            if (q >= 0) {
                StringBuilder sb = new StringBuilder();
                for (String part : clean.substring(q + 1).split("&")) {
                    int eq = part.indexOf('=');
                    if (sb.length() > 0) sb.append(',');
                    sb.append(eq < 0 ? part : part.substring(0, eq));
                    if (sb.length() > 160) { sb.append("..."); break; }
                }
                names = " ?" + sb;
                clean = clean.substring(0, q);
            }
            if (clean.length() > 200) clean = clean.substring(0, 200) + "...";
            event("HTTP", (method == null ? "?" : method) + " " + Redact.path(clean) + names);
        } catch (Throwable ignored) { }
    }

    // ---- screens and taps -------------------------------------------------------------------------

    public static void install(Application application) {
        try {
            app = application;
            Journal.open(application);
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { event("ACT", "created " + a.getClass().getName()); wrap(a); }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityResumed(Activity a) { event("ACT", "resumed " + a.getClass().getName()); wrap(a); RecorderButton.attach(a); Screens.later(a, 1500);
                        if (!a.getClass().getName().startsWith("instafel.")) instafel.app.diag.Perf.attach(a); }
                @Override public void onActivityPaused(Activity a) { event("ACT", "paused " + a.getClass().getSimpleName()); if (!a.getClass().getName().startsWith("instafel.")) instafel.app.diag.Perf.detach(a); }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { event("ACT", "destroyed " + a.getClass().getSimpleName()); }
            });
            event("APP", "trace started, Android " + Build.VERSION.RELEASE + " SDK " + Build.VERSION.SDK_INT);
        } catch (Throwable ignored) { }
    }

    /** Wraps the window callback so taps can be named. Only when "trace taps" is switched on. */
    private static void wrap(final Activity activity) {
        try {
            final Window w = activity.getWindow();
            if (w == null) return;
            synchronized (WRAPPED) {
                if (WRAPPED.containsKey(w)) return;
            }
            final Window.Callback orig = w.getCallback();
            if (orig == null || Proxy.isProxyClass(orig.getClass())) return;
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object p, Method m, Object[] args) throws Throwable {
                            if ("dispatchTouchEvent".equals(m.getName()) && args != null && args.length == 1
                                    && args[0] instanceof MotionEvent) {
                                try {
                                    MotionEvent e = (MotionEvent) args[0];
                                    if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                                        downX = e.getRawX();
                                        downY = e.getRawY();
                                        downAt = e.getEventTime();
                                    } else if (e.getActionMasked() == MotionEvent.ACTION_UP && enabled() && tapsOn()) {
                                        float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                                        String kind = Math.hypot(dx, dy) > 40 ? "SWIPE " + (int) dx + "," + (int) dy
                                                : e.getEventTime() - downAt > 450 ? "LONGPRESS" : "TAP";
                                        tap(activity, kind, downX, downY);
                                        Screens.later(activity, 900);
                                    }
                                } catch (Throwable ignored) { }
                            }
                            try {
                                return m.invoke(orig, args);
                            } catch (InvocationTargetException ex) {
                                throw ex.getCause() != null ? ex.getCause() : ex;
                            }
                        }
                    });
            w.setCallback(proxy);
            synchronized (WRAPPED) { WRAPPED.put(w, Boolean.TRUE); }
        } catch (Throwable ignored) { }
    }

    private static float downX, downY;

    public static float lastDownX() { return downX; }
    public static float lastDownY() { return downY; }
    private static long downAt;

    private static void tap(Activity activity, String kind, float x, float y) {
        View root = activity.getWindow().getDecorView();
        View hit = deepest(root, (int) x, (int) y, 0);
        if (hit == null) { event(kind, "no view at " + (int) x + "," + (int) y); return; }
        StringBuilder chain = new StringBuilder();
        View v = hit;
        int depth = 0;
        while (v != null && depth < 9) {
            if (chain.length() > 0) chain.append(" < ");
            chain.append(Screens.describe(v));
            if (!(v.getParent() instanceof View)) break;
            v = (View) v.getParent();
            depth++;
        }
        event(kind, activity.getClass().getSimpleName() + " at " + (int) x + "," + (int) y + ": " + chain);
    }

    private static View deepest(View v, int x, int y, int level) {
        if (v == null || v.getVisibility() != View.VISIBLE || level > 60 || "ifl_layer".equals(v.getTag()) || "ifl_rec".equals(v.getTag())) return null;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        Rect r = new Rect(loc[0], loc[1], loc[0] + v.getWidth(), loc[1] + v.getHeight());
        if (!r.contains(x, y)) return null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) {
                View hit = deepest(g.getChildAt(i), x, y, level + 1);
                if (hit != null) return hit;
            }
        }
        return v;
    }

    static String idName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return "-";
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Throwable t) {
            return "0x" + Integer.toHexString(id);
        }
    }

    // ---- saving -----------------------------------------------------------------------------------

    public static int size() {
        synchronized (BUFFER) { return BUFFER.size(); }
    }

    public static void clear() {
        synchronized (BUFFER) { BUFFER.clear(); }
    }

    static void note(String text) {
        event("NOTE", text);
    }

    /** The whole report as text. */
    static String report(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("Instafel activity report\n");
        sb.append("Recorder build: ").append(BUILD).append('\n');
        sb.append("Time: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(new Date())).append('\n');
        try { sb.append("Instafel version: ").append(IflEnvironment.getIflVersion(context)).append('\n'); } catch (Throwable ignored) { }
        try { sb.append("Instagram version: ").append(IflEnvironment.getIgVersion(context)).append('\n'); } catch (Throwable ignored) { }
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Device: ").append(Build.BRAND).append(' ').append(Build.MODEL).append('\n');
        sb.append("Layout direction: ").append(context.getResources().getConfiguration().getLayoutDirection()).append('\n');

        sb.append("\n== FEATURES ==\n");
        for (Map.Entry<String, String> e : instafel.app.ui.Overlay.status().entrySet()) sb.append(e.getKey()).append(": ").append(e.getValue()).append('\n');
        sb.append("voice sender ready: ").append(instafel.app.voice.VoiceBridge.isReady()).append('\n');
        sb.append("media links captured: ").append(instafel.app.media.UrlCatalog.snapshot(null).size()).append('\n');
        try {
            Map<String, ?> switches = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getAll();
            sb.append("switches: ").append(switches).append('\n');
        } catch (Throwable ignored) { }

        sb.append("\n== DIAGNOSTICS ==\n");
        for (Map.Entry<String, Long> e : Diag.counters().entrySet()) sb.append(e.getKey()).append(" = ").append(e.getValue()).append('\n');
        for (Map.Entry<String, String> e : Diag.notes().entrySet()) sb.append(e.getKey()).append(": ").append(e.getValue()).append('\n');

        sb.append("\n== PREVIOUS RUN (tail) ==\n").append(Journal.previous(context));
        sb.append("\n== EVENTS (oldest first) ==\n");
        synchronized (BUFFER) {
            for (String line : BUFFER) sb.append(line).append('\n');
        }
        sb.append("\n== APP LOG (warnings and errors) ==\n").append(logTail());
        return sb.toString();
    }

    /** @return where the report was written, or null. */
    public static String export(Context context) {
        try {
            return CrashExporter.exportText(context, "instafel_trace_", report(context));
        } catch (Throwable t) {
            return null;
        }
    }

    /** This app's own warnings, errors and Instafel lines, with secrets cut out. */
    private static String logTail() {
        StringBuilder sb = new StringBuilder();
        Process p = null;
        try {
            p = Runtime.getRuntime().exec(new String[]{"logcat", "-d", "-t", "2500", "-v", "time"});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = r.readLine()) != null) {
                if (line.contains(" W/") || line.contains(" E/") || line.contains(" F/") || line.toLowerCase(Locale.US).contains("instafel")) {
                    sb.append(Redact.line(line)).append('\n');
                }
            }
        } catch (Throwable t) {
            sb.append("(log unavailable: ").append(t.getClass().getSimpleName()).append(")\n");
        } finally {
            if (p != null) try { p.destroy(); } catch (Throwable ignored) { }
        }
        return sb.toString();
    }
}
