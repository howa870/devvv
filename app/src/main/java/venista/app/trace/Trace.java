package venista.app.trace;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.view.View;

/**
 * Tracking has been removed from Venista. This class used to be a flight recorder that logged
 * screens, taps, typing and network requests; all of that is gone. The methods remain only as
 * inert stubs so the many call sites across the app keep compiling — none of them records,
 * stores, exports or uploads anything. Crash reporting lives separately in AppCrashHandler and
 * writes a local file only.
 */
public final class Trace {
    private Trace() {}

    public static void install(Application application) { /* no tracking */ }

    public static boolean enabled() { return false; }

    public static boolean deep() { return false; }

    public static boolean deepFast() { return false; }

    public static void fail(String area, Throwable t) { /* no-op */ }

    public static void step(String area, String message) { /* no-op */ }

    public static void event(String tag, String message) { /* no-op */ }

    public static void note(String text) { /* no-op */ }

    /**
     * Still called from patched Instagram smali for every media request. It records nothing about
     * the user — it only hands the URL to the downloader so the save-media feature keeps working.
     */
    public static void http(String method, String url) {
        try { venista.app.media.ProfileInfo.record(url); } catch (Throwable ignored) { }
    }

    public static void snapshotOnOpen(Context context) { /* no-op */ }

    public static String featuresSnapshot(Context context) { return ""; }

    public static String report(Context context) { return ""; }

    public static String export(Context context) { return null; }

    public static int size() { return 0; }

    public static void clear() { /* no-op */ }

    public static void wrapDialogs(Activity activity) { /* no-op */ }

    public static float lastDownX() { return 0f; }

    public static float lastDownY() { return 0f; }

    public static String idNameOf(View v) {
        return v.getClass().getSimpleName() + "#" + idName(v);
    }

    public static String idName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return "-";
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Throwable t) {
            return "0x" + Integer.toHexString(id);
        }
    }
}
