package instafel.app.features;

import java.lang.reflect.Field;

import instafel.app.diag.Diag;

/**
 * Shows the blue verified badge on your own account, only on this phone (the local_badge patch).
 *
 * Instagram keeps each account in one user object whose "is_verified" field every screen reads.
 * The patch calls {@link #forObject} right before any code reads that field; for your own
 * account (matched by its ID) the field is set to true. Your ID comes from Instagram's own
 * logged-in-user data ({@link #self}). Nothing is sent anywhere: other people see nothing.
 *
 * The two field names below are written in by the patch for this Instagram version.
 */
public final class LocalBadge {
    static String ID_FIELD = "__IFL_BADGE_ID_FIELD__";
    static String VERIFIED_FIELD = "__IFL_BADGE_VERIFIED_FIELD__";

    private static volatile String selfId;
    private static volatile Class<?> cls;
    private static Field idField, verifiedField;
    private static boolean broken;

    private LocalBadge() {}

    /** Called by the patch when Instagram reads the logged-in account. Never throws. */
    public static void self(String id) {
        if (id != null && !id.isEmpty() && !id.equals(selfId)) {
            selfId = id;
            Diag.note("badge.self", "own account id known");
        }
    }

    /** Called by the patch right before a user object's is_verified is read. Never throws. */
    public static void forObject(Object user) {
        if (user == null || broken || selfId == null || !Features.localBadge()) return;
        try {
            Class<?> c = user.getClass();
            if (c != cls) {
                synchronized (LocalBadge.class) {
                    idField = c.getDeclaredField(ID_FIELD);
                    verifiedField = c.getDeclaredField(VERIFIED_FIELD);
                    idField.setAccessible(true);
                    verifiedField.setAccessible(true);
                    cls = c;
                }
            }
            if (!selfId.equals(idField.get(user))) return;
            if (!Boolean.TRUE.equals(verifiedField.get(user))) {
                verifiedField.set(user, Boolean.TRUE);
                Diag.hit("badge.applied");
            }
        } catch (Throwable t) {
            broken = true;
            Diag.note("badge.error", String.valueOf(t));
        }
    }
}
