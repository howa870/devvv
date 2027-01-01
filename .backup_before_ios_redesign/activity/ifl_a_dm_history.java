package venista.app.activity;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import venista.app.R;
import venista.app.dm.DmHistory;
import venista.app.ui.Txt;

/**
 * Local-only message log for INSTAVION: displays events recorded locally on this device with
 * timestamps and before/after diffs. Does not retrieve other users' deleted data from servers.
 */
public class ifl_a_dm_history extends Activity {

    private static final int BG = 0xFF0B0D12, CARD = 0xFF151821, BORDER = 0xFF222736,
            TEXT = 0xFFF4F5F8, SUB = 0xFF9AA3B2, ACCENT = 0xFF8B5CF6;

    private final List<DmHistory.Entry> items = new ArrayList<>();
    private BaseAdapter adapter;
    private int filter = 0;
    private TextView empty;
    private final TextView[] chips = new TextView[3];

    private boolean ar() {
        return "ar".equals(Locale.getDefault().getLanguage());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(36), dp(16), dp(16));

        TextView title = new TextView(this);
        title.setText(Txt.s(R.string.ifl_dmh_title));
        title.setTextColor(TEXT);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText(ar()
                ? "سجل محلي على هذا الجهاز فقط — لا يستعيد رسائل محذوفة من الخوادم."
                : "Local log on this device only — does not recover server-deleted messages.");
        note.setTextColor(SUB);
        note.setTextSize(12);
        note.setPadding(0, dp(4), 0, dp(12));
        root.addView(note);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        chips[0] = chip(R.string.ifl_dmh_all, 0);
        chips[1] = chip(R.string.ifl_dmh_deleted, 1);
        chips[2] = chip(R.string.ifl_dmh_edited, 2);
        for (TextView c : chips) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.setMarginEnd(dp(6));
            bar.addView(c, lp);
        }
        TextView clear = new TextView(this);
        clear.setText(Txt.s(R.string.ifl_dmh_clear));
        clear.setTextColor(0xFFEF4444);
        clear.setTextSize(12);
        clear.setTypeface(Typeface.DEFAULT_BOLD);
        clear.setGravity(Gravity.CENTER);
        clear.setPadding(dp(12), dp(8), dp(12), dp(8));
        clear.setBackground(rounded(CARD, BORDER, 12));
        clear.setOnClickListener(v -> {
            DmHistory.clear(getApplicationContext());
            Toast.makeText(this, Txt.s(R.string.ifl_dmh_cleared), Toast.LENGTH_SHORT).show();
            reload();
        });
        bar.addView(clear);
        root.addView(bar);

        empty = new TextView(this);
        empty.setText(Txt.s(R.string.ifl_dmh_empty));
        empty.setTextColor(SUB);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, dp(36), 0, 0);
        root.addView(empty);

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(dp(8));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, 0, 1f);
        llp.topMargin = dp(12);

        adapter = new BaseAdapter() {
            @Override public int getCount() { return items.size(); }
            @Override public Object getItem(int i) { return items.get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override public View getView(int i, View convert, ViewGroup parent) {
                TextView t = convert instanceof TextView ? (TextView) convert : new TextView(ifl_a_dm_history.this);
                t.setTextColor(TEXT);
                t.setTextSize(14);
                t.setLineSpacing(0, 1.2f);
                t.setPadding(dp(14), dp(12), dp(14), dp(12));
                t.setBackground(rounded(CARD, BORDER, 14));
                t.setTextIsSelectable(false);
                t.setText(Txt.s(describe(items.get(i))));
                return t;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, v, pos, id) -> {
            DmHistory.Entry e = items.get(pos);
            if (e.thread == null) return;
            android.content.Intent it = new android.content.Intent(this, ifl_a_dm_thread.class);
            it.putExtra(ifl_a_dm_thread.EXTRA_THREAD, e.thread);
            startActivity(it);
        });
        root.addView(list, llp);
        setContentView(root);
        styleChips();
        reload();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) reload();
    }

    private TextView chip(int res, final int f) {
        TextView b = new TextView(this);
        b.setText(Txt.s(res));
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(8), dp(8), dp(8), dp(8));
        b.setOnClickListener(v -> {
            filter = f;
            styleChips();
            reload();
        });
        return b;
    }

    private void styleChips() {
        for (int i = 0; i < chips.length; i++) {
            boolean active = i == filter;
            chips[i].setTextColor(active ? Color.WHITE : SUB);
            chips[i].setBackground(rounded(active ? ACCENT : CARD, active ? ACCENT : BORDER, 12));
        }
    }

    private void reload() {
        new Thread(() -> {
            final List<DmHistory.Entry> data = DmHistory.load(getApplicationContext(), filter);
            runOnUiThread(() -> {
                items.clear();
                items.addAll(data);
                adapter.notifyDataSetChanged();
                empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }, "IflDmLoad").start();
    }

    private String describe(DmHistory.Entry e) {
        StringBuilder sb = new StringBuilder();
        String when = DateFormat.format("yyyy-MM-dd HH:mm", new Date(e.at)).toString();
        sb.append(e.status == DmHistory.DELETED ? Txt.s(R.string.ifl_dmh_tag_deleted) : Txt.s(R.string.ifl_dmh_tag_edited))
                .append("  ·  ").append(when);
        String sent = DateFormat.format("yyyy-MM-dd HH:mm", new Date(e.ts)).toString();
        sb.append("\n").append(Txt.s(R.string.ifl_dmh_sent)).append(' ').append(sent);
        if (e.sender != null) sb.append("  ·  ").append(e.sender);
        sb.append("  ·  ").append(shorten(e.thread, 8));
        sb.append("\n");
        if (e.status == DmHistory.EDITED) {
            sb.append(Txt.s(R.string.ifl_dmh_before)).append(": ").append(e.oldText == null ? "-" : e.oldText).append('\n');
            sb.append(Txt.s(R.string.ifl_dmh_after)).append(": ").append(e.text == null ? "-" : e.text);
        } else {
            sb.append(e.text == null || e.text.isEmpty() ? "[" + (e.type == null ? "?" : e.type) + "]" : e.text);
        }
        return sb.toString();
    }

    private GradientDrawable rounded(int fill, int stroke, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setStroke(Math.max(1, dp(1)), stroke);
        g.setCornerRadius(dp(r));
        return g;
    }

    private static String shorten(String s, int n) {
        if (s == null) return "?";
        return s.length() <= n ? s : s.substring(0, n);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
