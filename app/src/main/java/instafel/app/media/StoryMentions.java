package instafel.app.media;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import instafel.app.diag.Diag;
import instafel.app.features.LocalBadge;

/**
 * Which stories mention which accounts, taken from Instagram's own data as it is read from the
 * network (the story_mentions patch):
 *  - every parsed "reel_mentions" entry calls {@link #mention}; its user's @username is kept aside;
 *  - when the media (story) that holds them is finished, {@link #media} stores those usernames
 *    with the story's owner, its posting time and the file names of its pictures and videos.
 * The story screen then looks the open story up by the video playing, or by owner and age.
 */
public final class StoryMentions {
    public static final class Story {
        public final String owner;
        public final long takenAt; // seconds
        public final List<String> names;
        public final LinkedHashSet<String> files;
        Story(String owner, long takenAt, List<String> names, LinkedHashSet<String> files) {
            this.owner = owner; this.takenAt = takenAt; this.names = names; this.files = files;
        }
    }

    private static final ThreadLocal<ArrayList<String>> PENDING = ThreadLocal.withInitial(ArrayList::new);
    private static final List<Story> STORIES = new ArrayList<>();
    private static final int KEEP = 400;

    private StoryMentions() {}

    /** Called by the patch for every parsed mention. Never throws. */
    public static void mention(Object m) {
        try {
            String u = findUsername(m, 0, new IdentityHashMap<>());
            if (u != null) PENDING.get().add(u);
        } catch (Throwable t) {
            Diag.note("mentions.error", "mention: " + t);
        }
    }

    /** Called by the patch when a media object is complete. Never throws. */
    public static void media(Object media) {
        if (media != null) MediaIndex.onMedia(media);
        ArrayList<String> p = PENDING.get();
        if (p.isEmpty() || media == null) return;
        List<String> names = new ArrayList<>(new LinkedHashSet<>(p));
        p.clear();
        try {
            String owner = null;
            long taken = 0;
            long now = System.currentTimeMillis() / 1000;
            for (Class<?> c = media.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object v = f.get(media);
                    if (owner == null && LocalBadge.isUser(v)) owner = LocalBadge.usernameOf(v);
                    if (v instanceof Long) {
                        long l = (Long) v;
                        // posting time: the earliest plausible epoch-seconds value (expiry is a day later)
                        if (l > 1_400_000_000L && l < now + 100_000 && (taken == 0 || l < taken)) taken = l;
                    }
                }
            }
            LinkedHashSet<String> files = new LinkedHashSet<>();
            collectFiles(media, files, 0, new IdentityHashMap<>());
            synchronized (STORIES) {
                STORIES.add(new Story(owner, taken, names, files));
                while (STORIES.size() > KEEP) STORIES.remove(0);
            }
            Diag.hit("mentions.stories");
            Diag.note("mentions.last", "owner=" + (owner != null) + " names=" + names.size() + " files=" + files.size() + " time=" + (taken > 0));
        } catch (Throwable t) {
            Diag.note("mentions.error", "media: " + t);
        }
    }

    public static int count() {
        synchronized (STORIES) { return STORIES.size(); }
    }

    /** The stored story of this owner that best fits: the playing video, else the closest age. */
    public static Story find(String owner, String playingUrl, long ageSeconds) {
        String file = fileOf(playingUrl);
        synchronized (STORIES) {
            if (file != null) {
                for (int i = STORIES.size() - 1; i >= 0; i--) if (STORIES.get(i).files.contains(file)) return STORIES.get(i);
            }
            if (owner == null) return null;
            Story best = null;
            long bestGap = Long.MAX_VALUE;
            long now = System.currentTimeMillis() / 1000;
            for (int i = STORIES.size() - 1; i >= 0; i--) {
                Story s = STORIES.get(i);
                if (s.owner == null || !s.owner.equalsIgnoreCase(owner)) continue;
                if (ageSeconds < 0) return s; // no age shown: the newest of this owner
                long gap = Math.abs((now - s.takenAt) - ageSeconds);
                if (gap < bestGap) { best = s; bestGap = gap; }
            }
            // ages are rounded ("5h"): accept within the rounding of that unit
            long slack = ageSeconds < 3600 ? 120 : ageSeconds < 86400 ? 3600 : 86400;
            return best != null && bestGap <= slack ? best : null;
        }
    }

    // ---- reflection helpers -----------------------------------------------------------------

    private static String findUsername(Object o, int depth, IdentityHashMap<Object, Boolean> seen) throws IllegalAccessException {
        if (o == null || depth > 3 || seen.put(o, Boolean.TRUE) != null) return null;
        if (LocalBadge.isUser(o)) return LocalBadge.usernameOf(o);
        String cn = o.getClass().getName();
        if (o instanceof String) return null;
        if (cn.startsWith("com.facebook.pando") || cn.contains("TreeJNI")) return fromTree(o);
        if (!cn.startsWith("X.")) return null;
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                f.setAccessible(true);
                String u = findUsername(f.get(o), depth + 1, seen);
                if (u != null) return u;
            }
        }
        return null;
    }

    private static String fromTree(Object tree) {
        try {
            java.lang.reflect.Method m = tree.getClass().getMethod("getOptionalTreeValueByHashCode", int.class, Class.class, int.class);
            Object user = m.invoke(tree, "user".hashCode(), tree.getClass(), 0);
            Object target = user != null ? user : tree;
            java.lang.reflect.Method s = target.getClass().getMethod("getOptionalStringValueByHashCode", int.class);
            Object u = s.invoke(target, "username".hashCode());
            return u instanceof String ? (String) u : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void collectFiles(Object o, LinkedHashSet<String> out, int depth, IdentityHashMap<Object, Boolean> seen) throws IllegalAccessException {
        if (o == null || depth > 5 || out.size() > 40) return;
        if (o instanceof String) {
            String s = (String) o;
            if (s.startsWith("http")) { String f = fileOf(s); if (f != null) out.add(f); }
            return;
        }
        if (seen.put(o, Boolean.TRUE) != null) return;
        if (o instanceof Collection) { for (Object e : (Collection<?>) o) collectFiles(e, out, depth + 1, seen); return; }
        if (o instanceof Map) { for (Object e : ((Map<?, ?>) o).values()) collectFiles(e, out, depth + 1, seen); return; }
        if (!o.getClass().getName().startsWith("X.") || LocalBadge.isUser(o)) return;
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                f.setAccessible(true);
                collectFiles(f.get(o), out, depth + 1, seen);
            }
        }
    }

    /** The file name of a CDN address (what stays the same between sizes and signatures). */
    static String fileOf(String url) {
        if (url == null) return null;
        int q = url.indexOf('?');
        String path = q >= 0 ? url.substring(0, q) : url;
        int slash = path.lastIndexOf('/');
        String f = slash >= 0 ? path.substring(slash + 1) : path;
        return f.length() > 12 && (f.endsWith(".mp4") || f.endsWith(".jpg") || f.endsWith(".webp") || f.endsWith(".heic")) ? f : null;
    }
}
