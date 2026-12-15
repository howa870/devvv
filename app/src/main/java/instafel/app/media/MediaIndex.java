package instafel.app.media;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import instafel.app.diag.Diag;
import instafel.app.trace.Trace;

/**
 * Instagram's own description of recent videos. Media objects are remembered as they are made
 * (story_mentions patch) and read only when needed, once Instagram has filled them in: the DASH
 * manifest names the picture and sound streams of a video, and the ready-made MP4 versions carry
 * both together. So a reel can be saved with its sound even when the sound was never played.
 */
public final class MediaIndex {
    private static final Map<Class<?>, Field[]> FIELDS = new ConcurrentHashMap<>();
    private static final Pattern BASE_URL = Pattern.compile("<BaseURL[^>]*>([^<]+)</BaseURL>");
    private static final int KEEP = 400;
    private static final ArrayDeque<Object> RECENT = new ArrayDeque<>();

    private MediaIndex() {}

    /** Called for every new media object: only remembered. */
    static void onMedia(Object media) {
        synchronized (RECENT) {
            RECENT.addFirst(media);
            while (RECENT.size() > KEEP) RECENT.removeLast();
        }
    }

    public static int count() {
        synchronized (RECENT) { return RECENT.size(); }
    }

    public static final class Video {
        public String manifest, sound, full;
    }

    /** What Instagram knows about the video this DASH stream belongs to, or null. */
    public static Video forStream(String dashUrl) {
        String file = StoryMentions.fileOf(dashUrl);
        if (file == null) return null;
        List<Object> list;
        synchronized (RECENT) { list = new ArrayList<>(RECENT); }
        int manifests = 0;
        for (Object media : list) {
            try {
                String manifest = manifestOf(media);
                if (manifest == null) continue;
                manifests++;
                if (!manifest.contains(file)) continue;
                Video v = new Video();
                v.manifest = manifest;
                v.sound = soundOf(manifest);
                v.full = fullOf(media);
                Trace.step("media.index", "found the video among " + list.size() + " (" + manifests + " with manifests): sound "
                        + (v.sound != null) + ", ready-made " + (v.full != null));
                return v;
            } catch (Throwable t) {
                Diag.note("media.index_error", String.valueOf(t));
            }
        }
        Trace.step("media.index", "video not found among " + list.size() + " media (" + manifests + " with manifests)");
        return null;
    }

    private static String manifestOf(Object media) throws IllegalAccessException {
        for (Object v : values(media)) {
            if (v instanceof String) {
                String s = (String) v;
                if (s.length() > 200 && s.contains("<MPD")) return s;
            } else if (v != null && v.getClass().getName().startsWith("X.") && !(v instanceof Collection)) {
                for (Object w : values(v)) {
                    if (w instanceof String && ((String) w).length() > 200 && ((String) w).contains("<MPD")) return (String) w;
                }
            }
        }
        return null;
    }

    /** The first stream of the manifest's sound part. */
    private static String soundOf(String manifest) {
        String[] sets = manifest.split("<AdaptationSet");
        for (int i = 1; i < sets.length; i++) {
            String head = sets[i].substring(0, Math.min(sets[i].length(), 400));
            if (!head.contains("audio")) continue;
            Matcher m = BASE_URL.matcher(sets[i]);
            if (m.find()) return m.group(1).replace("&amp;", "&");
        }
        return null;
    }

    /** The first ready-made MP4 (picture and sound) among the media's lists. */
    private static String fullOf(Object media) throws IllegalAccessException {
        for (Object v : values(media)) {
            if (!(v instanceof Collection) || ((Collection<?>) v).isEmpty()) continue;
            Iterator<?> it = ((Collection<?>) v).iterator();
            for (int k = 0; k < 8 && it.hasNext(); k++) {
                Object item = it.next();
                if (item == null || !item.getClass().getName().startsWith("X.")) break;
                for (Object w : values(item)) {
                    if (w instanceof String && ((String) w).startsWith("http") && ((String) w).contains(".mp4")) return (String) w;
                }
            }
        }
        return null;
    }

    /**
     * The values an object holds: its fields, and the items of an Object[] field (Instagram's
     * big media model keeps its hundreds of values in one array).
     */
    static List<Object> values(Object o) throws IllegalAccessException {
        List<Object> out = new ArrayList<>();
        for (Field f : fields(o.getClass())) {
            if (f.getType().isPrimitive()) { out.add(f.get(o)); continue; }
            Object v = f.get(o);
            if (v instanceof Object[]) { for (Object e : (Object[]) v) out.add(e); }
            else out.add(v);
        }
        return out;
    }

    static Field[] fields(Class<?> c) {
        Field[] fs = FIELDS.get(c);
        if (fs != null) return fs;
        List<Field> out = new ArrayList<>();
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                try { f.setAccessible(true); out.add(f); } catch (Throwable ignored) { }
            }
        }
        fs = out.toArray(new Field[0]);
        FIELDS.put(c, fs);
        return fs;
    }
}
