package instafel.app.media;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import instafel.app.diag.Diag;

/**
 * Instagram's own description of each video as it is read (media objects, through the
 * story_mentions patch): the DASH streams the player uses (picture and sound apart) and the
 * ready-made MP4 versions that carry picture and sound together. Saving a reel can then take the
 * ready-made file, which always has its sound, for the stream that is playing.
 */
public final class MediaIndex {
    private static final Map<Class<?>, Field[]> FIELDS = new ConcurrentHashMap<>();
    private static final Pattern BASE_URL = Pattern.compile("<BaseURL[^>]*>([^<]+)</BaseURL>");
    private static final int KEEP = 600;
    /** DASH file name -> ready-made MP4 address (with sound). */
    private static final Map<String, String> FULL = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> e) { return size() > KEEP; }
    };

    private MediaIndex() {}

    /** Called for every finished media object. Cheap when it is not a video. Never throws. */
    static void onMedia(Object media) {
        try {
            String manifest = null;
            List<String> mp4 = new ArrayList<>();
            for (Field f : fields(media.getClass())) {
                Object v = f.get(media);
                if (v instanceof String) {
                    String s = (String) v;
                    if (manifest == null && s.length() > 200 && s.contains("<MPD")) manifest = s;
                } else if (v instanceof Collection && !((Collection<?>) v).isEmpty()) {
                    Object first = ((Collection<?>) v).iterator().next();
                    if (first != null && first.getClass().getName().startsWith("X.")) {
                        for (Object item : (Collection<?>) v) {
                            String u = mp4Of(item);
                            if (u != null) mp4.add(u);
                            if (mp4.size() > 6) break;
                        }
                    }
                }
            }
            if (manifest == null || mp4.isEmpty()) return;
            Matcher m = BASE_URL.matcher(manifest);
            int n = 0;
            synchronized (FULL) {
                while (m.find()) {
                    String file = StoryMentions.fileOf(m.group(1).replace("&amp;", "&"));
                    if (file != null) { FULL.put(file, mp4.get(0)); n++; }
                }
            }
            if (n > 0) Diag.hit("media.index_videos");
        } catch (Throwable t) {
            Diag.note("media.index_error", String.valueOf(t));
        }
    }

    /** The ready-made MP4 (picture and sound) of this DASH stream, or null. */
    public static String fullFor(String dashUrl) {
        String f = StoryMentions.fileOf(dashUrl);
        if (f == null) return null;
        synchronized (FULL) { return FULL.get(f); }
    }

    private static String mp4Of(Object item) throws IllegalAccessException {
        for (Field f : fields(item.getClass())) {
            Object v = f.get(item);
            if (v instanceof String) {
                String s = (String) v;
                if (s.startsWith("http") && s.contains(".mp4")) return s;
            }
        }
        return null;
    }

    private static Field[] fields(Class<?> c) {
        Field[] fs = FIELDS.get(c);
        if (fs != null) return fs;
        List<Field> out = new ArrayList<>();
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try { f.setAccessible(true); out.add(f); } catch (Throwable ignored) { }
            }
        }
        fs = out.toArray(new Field[0]);
        FIELDS.put(c, fs);
        return fs;
    }
}
