package instafel.app.archive;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Instafel's own archive on the phone (ifl_archive.db): every download with all its steps, and
 * the accounts whose full data was read (visible and hidden fields, first and last seen).
 * Deleted and edited messages stay in DmHistory's store; the archive page shows all three.
 */
public final class Archive extends SQLiteOpenHelper {
    private static Archive instance;

    public static final class Download {
        public long at;
        public String title, kind, url, saved, details, result;
        public long size;
    }

    public static final class Person {
        public String username, json;
        public long first, last;
    }

    private Archive(Context c) {
        super(c.getApplicationContext(), "ifl_archive.db", null, 1);
    }

    public static synchronized Archive get(Context c) {
        if (instance == null) instance = new Archive(c);
        return instance;
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE downloads (id INTEGER PRIMARY KEY AUTOINCREMENT, at INTEGER, title TEXT, kind TEXT, url TEXT, saved TEXT, size INTEGER, details TEXT, result TEXT)");
        db.execSQL("CREATE TABLE people (username TEXT PRIMARY KEY, first_seen INTEGER, last_seen INTEGER, json TEXT)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int o, int n) { }

    public void addDownload(Download d) {
        try {
            ContentValues v = new ContentValues();
            v.put("at", d.at);
            v.put("title", d.title);
            v.put("kind", d.kind);
            v.put("url", d.url);
            v.put("saved", d.saved);
            v.put("size", d.size);
            v.put("details", d.details);
            v.put("result", d.result);
            getWritableDatabase().insert("downloads", null, v);
        } catch (Throwable ignored) { }
    }

    public List<Download> downloads() {
        List<Download> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT at, title, kind, url, saved, size, details, result FROM downloads ORDER BY at DESC LIMIT 1000", null)) {
            while (c.moveToNext()) {
                Download d = new Download();
                d.at = c.getLong(0); d.title = c.getString(1); d.kind = c.getString(2); d.url = c.getString(3);
                d.saved = c.getString(4); d.size = c.getLong(5); d.details = c.getString(6); d.result = c.getString(7);
                out.add(d);
            }
        } catch (Throwable ignored) { }
        return out;
    }

    public void savePerson(String username, String json) {
        if (username == null || json == null) return;
        try {
            long now = System.currentTimeMillis();
            SQLiteDatabase db = getWritableDatabase();
            ContentValues v = new ContentValues();
            v.put("last_seen", now);
            v.put("json", json);
            if (db.update("people", v, "username=?", new String[]{username}) == 0) {
                v.put("username", username);
                v.put("first_seen", now);
                db.insert("people", null, v);
            }
        } catch (Throwable ignored) { }
    }

    public List<Person> people() {
        List<Person> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT username, first_seen, last_seen, json FROM people ORDER BY last_seen DESC LIMIT 2000", null)) {
            while (c.moveToNext()) {
                Person p = new Person();
                p.username = c.getString(0); p.first = c.getLong(1); p.last = c.getLong(2); p.json = c.getString(3);
                out.add(p);
            }
        } catch (Throwable ignored) { }
        return out;
    }

    public void clear(String table) {
        try { getWritableDatabase().delete(table, null, null); } catch (Throwable ignored) { }
    }
}
