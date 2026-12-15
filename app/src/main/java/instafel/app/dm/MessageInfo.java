package instafel.app.dm;

import android.app.Activity;
import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import instafel.app.R;
import instafel.app.trace.Trace;
import instafel.app.ui.InfoSheet;
import instafel.app.ui.Txt;

/**
 * Everything Instagram stores about one chat message, read from its own chat database (direct.db)
 * and laid out in an account-card style sheet: type, exact time, sender, ids, the reply it
 * answers, reactions, and every other field of the message, also the ones the chat never shows.
 */
public final class MessageInfo {
    private MessageInfo() {}

    static final class Msg {
        String id, clientId, thread, type, text, sender, json;
        long ts;
    }

    /**
     * @param words   the long-pressed text, or null
     * @param length  the long-pressed voice's m:ss label, or null
     * @param newer   voices of the same length below it
     */
    public static void show(Activity a, String words, String length, int newer) {
        new Thread(() -> {
            List<Msg> recent = load(a);
            Msg pick = null;
            if (words != null) {
                String w = words.trim();
                for (Msg m : recent) if (m.text != null && m.text.trim().equals(w)) { pick = m; break; }
                if (pick == null) for (Msg m : recent) if (m.text != null && !w.isEmpty() && (m.text.contains(w) || w.contains(m.text.trim()) && m.text.trim().length() > 3)) { pick = m; break; }
            } else if (length != null) {
                Matcher mm = Pattern.compile("(\\d{1,2}):(\\d{2})").matcher(length);
                long sec = mm.find() ? Long.parseLong(mm.group(1)) * 60 + Long.parseLong(mm.group(2)) : -1;
                List<Msg> same = new ArrayList<>();
                long best = Long.MAX_VALUE;
                for (Msg m : recent) {
                    if (m.type == null || !m.type.contains("voice")) continue;
                    long d = Math.abs(Math.round(duration(m.json) / 1000.0) - sec);
                    if (d < best) { best = d; same.clear(); }
                    if (d == best) same.add(m);
                }
                if (!same.isEmpty()) pick = same.get(Math.min(newer, same.size() - 1));
            }
            Trace.step("message.info", "words=" + (words != null) + " voice=" + (length != null) + " rows=" + recent.size() + " found=" + (pick != null));
            final Msg found = pick;
            a.runOnUiThread(() -> {
                if (found != null) sheet(a, found);
                else choose(a, recent);
            });
        }, "IflMessageInfo").start();
    }

    /** The newest messages, newest first, from the open chat when its thread is known. */
    private static List<Msg> load(Activity a) {
        List<Msg> out = new ArrayList<>();
        SQLiteDatabase db = null;
        try {
            File src = a.getDatabasePath("direct.db");
            db = SQLiteDatabase.openDatabase(src.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS);
            try (Cursor c = db.rawQuery("SELECT server_item_id, client_item_id, thread_id, timestamp, message_type, text, message, user_id FROM messages ORDER BY timestamp DESC LIMIT 400", null)) {
                while (c.moveToNext()) out.add(row(c, true));
            } catch (Throwable noUserColumn) {
                try (Cursor c = db.rawQuery("SELECT server_item_id, client_item_id, thread_id, timestamp, message_type, text, message FROM messages ORDER BY timestamp DESC LIMIT 400", null)) {
                    while (c.moveToNext()) out.add(row(c, false));
                }
            }
        } catch (Throwable t) {
            Trace.step("message.info", "read failed: " + t);
        } finally {
            if (db != null) try { db.close(); } catch (Throwable ignored) { }
        }
        return out;
    }

    private static Msg row(Cursor c, boolean user) {
        Msg m = new Msg();
        m.id = c.getString(0);
        m.clientId = c.getString(1);
        m.thread = c.getString(2);
        m.ts = c.getLong(3);
        m.type = c.getString(4);
        m.text = c.getString(5);
        m.json = c.getType(6) == Cursor.FIELD_TYPE_BLOB ? new String(c.getBlob(6), StandardCharsets.UTF_8) : c.getString(6);
        if (user) m.sender = c.getString(7);
        return m;
    }

    private static long duration(String json) {
        if (json == null) return 0;
        Matcher m = Pattern.compile("\"duration(?:_ms)?\"\\s*:\\s*(\\d+)").matcher(json);
        long best = 0;
        while (m.find()) best = Math.max(best, Long.parseLong(m.group(1)));
        return best;
    }

    private static String when(long ts) {
        long ms = ts > 100_000_000_000_000L ? ts / 1000 : ts > 100_000_000_000L ? ts : ts * 1000;
        return new SimpleDateFormat("yyyy/MM/dd  HH:mm:ss.SSS", Locale.US).format(new Date(ms));
    }

    private static void choose(Activity a, List<Msg> recent) {
        List<Msg> list = recent.subList(0, Math.min(25, recent.size()));
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Msg m = list.get(i);
            String what = m.text != null && !m.text.isEmpty() ? m.text : "[" + m.type + "]";
            if (what.length() > 50) what = what.substring(0, 48) + "…";
            labels[i] = when(m.ts).substring(11, 19) + "  " + what;
        }
        new AlertDialog.Builder(a)
                .setTitle(Txt.s(R.string.ifl_msg_info_pick))
                .setItems(labels, (d, i) -> sheet(a, list.get(i)))
                .setNegativeButton(Txt.s(android.R.string.cancel), null)
                .show();
    }

    private static void sheet(Activity a, Msg m) {
        List<InfoSheet.Row> rows = new ArrayList<>();
        rows.add(new InfoSheet.Row(Txt.s(R.string.ifl_msg_info_type), String.valueOf(m.type), false));
        rows.add(new InfoSheet.Row(Txt.s(R.string.ifl_msg_info_time), when(m.ts), false));
        if (m.text != null && !m.text.isEmpty()) rows.add(new InfoSheet.Row(Txt.s(R.string.ifl_msg_info_text), m.text, true));
        if (m.sender != null) rows.add(new InfoSheet.Row(Txt.s(R.string.ifl_msg_info_sender), m.sender, false));
        rows.add(new InfoSheet.Row("message id", String.valueOf(m.id), false));
        if (m.clientId != null) rows.add(new InfoSheet.Row("client id", m.clientId, false));
        rows.add(new InfoSheet.Row("thread id", String.valueOf(m.thread), false));
        StringBuilder all = new StringBuilder();
        try {
            if (m.json != null && m.json.startsWith("{")) flatten(new JSONObject(m.json), "", rows, 0);
        } catch (Throwable t) {
            rows.add(new InfoSheet.Row("json", m.json == null ? "-" : m.json, true));
        }
        for (InfoSheet.Row r : rows) all.append(r.label).append(": ").append(r.copy).append('\n');
        Trace.step("message.info", "shown " + rows.size() + " rows for " + m.type);
        InfoSheet.show(a, null, Txt.s(R.string.ifl_msg_info), null, rows, all.toString().trim());
    }

    /** Every field of the message, nested ones as a.b.c, long values cut (a tap copies them whole). */
    private static void flatten(Object node, String path, List<InfoSheet.Row> rows, int depth) throws Exception {
        if (rows.size() > 160 || depth > 5) return;
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                flatten(o.get(k), path.isEmpty() ? k : path + "." + k, rows, depth + 1);
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            if (arr.length() == 0) return;
            for (int i = 0; i < Math.min(arr.length(), 10); i++) flatten(arr.get(i), path + "[" + i + "]", rows, depth + 1);
        } else if (node != null && node != JSONObject.NULL) {
            String v = String.valueOf(node);
            if (v.isEmpty() || "false".equals(v) && path.startsWith("is_")) return;
            String shown = v.length() > 120 ? v.substring(0, 70) + "…" + v.substring(v.length() - 30) : v;
            if (v.matches("\\d{10,16}") && (path.endsWith("timestamp") || path.endsWith("_at") || path.endsWith("time"))) shown = when(Long.parseLong(v)) + "  (" + v + ")";
            rows.add(new InfoSheet.Row(path, shown, v.length() > 60, v));
        }
    }
}
