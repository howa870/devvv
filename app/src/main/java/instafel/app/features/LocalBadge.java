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

    private static final java.util.Map<Class<?>, java.lang.reflect.Method> STRING_GETTER = new java.util.HashMap<>();
    // String.hashCode of the keys a user's ID is stored under in Instagram's GraphQL ("Pando") trees
    private static final int[] ID_KEYS = {"id".hashCode(), "pk".hashCode(), "strong_id__".hashCode(), "pk_id".hashCode()};

    /**
     * Called by the patch where a GraphQL ("Pando") user tree answers "is verified": true for your
     * own account. Comment authors, reel authors and most lists use these trees. Never throws.
     */
    public static Boolean pando(Object tree, Boolean value) {
        if (tree == null || broken || selfId == null || !Features.localBadge()) return value;
        try {
            java.lang.reflect.Method m;
            Class<?> c = tree.getClass();
            synchronized (STRING_GETTER) {
                if (!STRING_GETTER.containsKey(c)) {
                    java.lang.reflect.Method found = null;
                    for (String name : new String[]{"getOptionalStringValueByHashCode", "getStringValueByHashCode"}) {
                        try {
                            found = c.getMethod(name, int.class);
                            break;
                        } catch (NoSuchMethodException ignored) { }
                    }
                    STRING_GETTER.put(c, found);
                }
                m = STRING_GETTER.get(c);
            }
            if (m == null) return value;
            for (int key : ID_KEYS) {
                Object id;
                try {
                    id = m.invoke(tree, key);
                } catch (Throwable t) {
                    continue;
                }
                if (selfId.equals(id)) {
                    Diag.hit("badge.pando");
                    return Boolean.TRUE;
                }
            }
        } catch (Throwable t) {
            Diag.note("badge.pando_error", String.valueOf(t));
        }
        return value;
    }

    private static final int IS_VERIFIED = "is_verified".hashCode(); // 1565553213

    /**
     * Called by the patch at the end of every GraphQL tree's boolean lookup (TreeJNI / LiveTreeJNI).
     * Costs one int comparison for every other key; for "is_verified" on your own account: true.
     */
    public static Boolean tree(Object tree, int hash, Boolean value) {
        if (hash != IS_VERIFIED) return value;
        Diag.hit("badge.tree_asks");
        Boolean out = pando(tree, value);
        if (asks++ < 6) Diag.note("badge.tree", "asked, ids=" + idsOf(tree) + " self=" + (selfId != null) + " -> " + out);
        return out;
    }

    /** Primitive version for the trees' non-optional boolean lookups. */
    public static boolean treeZ(Object tree, int hash, boolean value) {
        if (hash != IS_VERIFIED) return value;
        Boolean b = tree(tree, hash, value);
        return b != null && b;
    }

    private static int asks;

    private static String idsOf(Object tree) {
        StringBuilder sb = new StringBuilder();
        try {
            java.lang.reflect.Method m = STRING_GETTER.get(tree.getClass());
            if (m == null) return "no-getter";
            for (int key : ID_KEYS) {
                Object v;
                try { v = m.invoke(tree, key); } catch (Throwable t) { v = "!" + t.getClass().getSimpleName(); }
                if (v != null) sb.append(v.toString().length() > 4 ? "…" + v.toString().substring(v.toString().length() - 4) : v).append(',');
            }
        } catch (Throwable ignored) { }
        return sb.toString();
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
