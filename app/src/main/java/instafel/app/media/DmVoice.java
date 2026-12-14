package instafel.app.media;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import instafel.app.diag.Diag;

/** Finds voice message links in Instagram's own chat database on this phone (read only). */
final class DmVoice {
    static final class Voice {
        String url;
        long durationMs;
        long time;
    }

    private DmVoice() {}

    /** Newest first. */
    static List<Voice> recent(Context context) {
        List<Voice> out = new ArrayList<>();
        SQLiteDatabase db = null;
        int rows = 0;
        try {
            File src = context.getDatabasePath("direct.db");
            db = SQLiteDatabase.openDatabase(src.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS);
            try (Cursor c = db.rawQuery("SELECT timestamp, message FROM messages ORDER BY timestamp DESC LIMIT 600", null)) {
                while (c.moveToNext() && out.size() < 60) {
                    rows++;
                    String json = c.getType(1) == Cursor.FIELD_TYPE_BLOB ? new String(c.getBlob(1), StandardCharsets.UTF_8) : c.getString(1);
                    if (json == null || !json.startsWith("{")) continue;
                    try {
                        find(new JSONObject(json), 0, c.getLong(0), out);
                    } catch (Throwable ignored) { }
                }
            }
        } catch (Throwable t) {
            Diag.note("dm.voice", "failed: " + t);
        } finally {
            if (db != null) try { db.close(); } catch (Throwable ignored) { }
        }
        Diag.note("dm.voice", "rows=" + rows + " voices=" + out.size());
        return out;
    }

    private static void find(Object node, long inherited, long time, List<Voice> out) throws Exception {
        if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) find(a.get(i), inherited, time, out);
            return;
        }
        if (!(node instanceof JSONObject)) return;
        JSONObject o = (JSONObject) node;
        String url = null;
        long duration = inherited;
        for (Iterator<String> it = o.keys(); it.hasNext(); ) {
            String key = it.next();
            String k = key.replace("_", "").toLowerCase(Locale.US);
            if (k.equals("audiosrc")) url = o.optString(key);
            else if (k.equals("duration") || k.equals("durationms")) duration = o.optLong(key, duration);
        }
        if (url != null && url.startsWith("http")) {
            Voice v = new Voice();
            v.url = url;
            v.durationMs = duration;
            v.time = time;
            out.add(v);
        }
        for (Iterator<String> it = o.keys(); it.hasNext(); ) find(o.get(it.next()), duration, time, out);
    }
}
