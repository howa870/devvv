package venista.app.trace;

import android.app.Activity;
import android.content.Context;

/** Tracking removed. The code-lock that used to gate activity logging is inert. */
public final class TraceLock {
    private TraceLock() {}
    public static boolean isUnlocked(Context c) { return false; }
    public static void prompt(final Activity a, final Runnable onUnlocked) { /* no-op */ }
    public static void lock(Context c) { /* no-op */ }
}
