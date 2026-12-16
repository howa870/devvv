package instafel.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import instafel.app.R;

/** The settings screen: a header, a search box and one rounded card per section. */
public final class MenuView extends ScrollView {
    public interface Toggle {
        boolean get();
        void set(boolean on);
    }

    private final boolean dark;
    private final int textColor, subColor, cardColor;
    private final LinearLayout column;
    private final List<Section> sections = new ArrayList<>();
    private final TextView empty;

    public MenuView(Context c, boolean dark, String version) {
        super(c);
        this.dark = dark;
        textColor = Color.parseColor(dark ? "#F4F5F7" : "#14161A");
        subColor = Color.parseColor(dark ? "#9AA3AF" : "#6B7280");
        cardColor = Color.parseColor(dark ? "#1A1D23" : "#FFFFFF");
        setBackgroundColor(Color.parseColor(dark ? "#0E1013" : "#F1F3F7"));
        setFitsSystemWindows(true);
        setFillViewport(true);

        column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(14), dp(14), dp(14), dp(28));
        addView(column, new LayoutParams(-1, -2));

        column.addView(header(version));
        column.addView(searchBox());

        empty = text(Txt.s(R.string.ifl_ui_no_results), 14, subColor);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, dp(32), 0, 0);
        empty.setVisibility(GONE);
        column.addView(empty);
    }

    private View header(String version) {
        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(24), dp(22), dp(22));
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#6D28D9"), Color.parseColor("#DB2777"), Color.parseColor("#F59E0B")});
        bg.setCornerRadius(dp(26));
        box.setBackground(bg);
        // tapping the name opens the Telegram channel
        TextView title = text("TechCsl", 30, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setOnClickListener(v -> {
            try {
                getContext().startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://t.me/TechCsl")).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Throwable ignored) { }
        });
        box.addView(title);
        // the salawat, centred, drawn with the app's own font (FontManager swaps it at the source)
        TextView salawat = text("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّد", 15, Color.WHITE);
        salawat.setGravity(Gravity.CENTER);
        salawat.setTextDirection(View.TEXT_DIRECTION_RTL);
        salawat.setPadding(0, dp(8), 0, 0);
        try {
            Typeface mapped = instafel.app.font.FontManager.map(salawat.getTypeface());
            if (mapped != null) salawat.setTypeface(mapped);
        } catch (Throwable ignored) { }
        box.addView(salawat);
        return box;
    }

    private View searchBox() {
        EditText search = new EditText(getContext());
        search.setSingleLine(true);
        search.setHint(Txt.s(R.string.ifl_ui_search));
        search.setHintTextColor(subColor);
        search.setTextColor(textColor);
        search.setTextSize(15);
        search.setPadding(dp(18), dp(13), dp(18), dp(13));
        search.setBackground(rounded(cardColor, 18));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        search.setLayoutParams(lp);
        return search;
    }

    public Section section(int titleRes) {
        Section s = new Section(Txt.s(titleRes));
        sections.add(s);
        return s;
    }

    private void filter(String query) {
        String q = query.trim().toLowerCase(Locale.getDefault());
        int shown = 0;
        for (Section s : sections) shown += s.filter(q);
        empty.setVisibility(shown == 0 ? VISIBLE : GONE);
    }

    public final class Section {
        private final TextView label;
        private final LinearLayout card;
        private final List<Row> rows = new ArrayList<>();

        private Section(String title) {
            label = text(title, 13, subColor);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setPadding(dp(10), dp(22), dp(10), dp(8));
            card = new LinearLayout(getContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(rounded(cardColor, 20));
            card.setClipToOutline(true);
            column.addView(label);
            column.addView(card);
        }

        /** A row that opens a screen or runs an action. */
        public Row action(Drawable icon, int titleRes, int descRes, Runnable run) {
            Row row = new Row(icon, titleRes, descRes);
            row.view.setOnClickListener(v -> {
                Icons.pop(row.icon);
                run.run();
            });
            TextView arrow = text("\u203A", 22, subColor);
            if (getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) arrow.setText("\u2039");
            row.view.addView(arrow);
            return add(row);
        }

        /** A row with an on/off switch. */
        public Row toggle(Drawable icon, int titleRes, int descRes, Toggle toggle) {
            Row row = new Row(icon, titleRes, descRes);
            Switch sw = new Switch(getContext());
            sw.setChecked(toggle.get());
            sw.setClickable(false);
            sw.setFocusable(false);
            int[][] states = {{android.R.attr.state_checked}, {}};
            sw.setThumbTintList(new ColorStateList(states, new int[]{Color.parseColor("#8B5CF6"), Color.parseColor("#C9CDD4")}));
            sw.setTrackTintList(new ColorStateList(states, new int[]{Color.parseColor("#808B5CF6"), Color.parseColor("#806B7280")}));
            row.view.addView(sw);
            row.view.setOnClickListener(v -> {
                toggle.set(!toggle.get());
                sw.setChecked(toggle.get());
                Icons.pop(row.icon);
            });
            return add(row);
        }

        private Row add(Row row) {
            rows.add(row);
            card.addView(row.view);
            return row;
        }

        private int filter(String q) {
            int shown = 0;
            for (Row r : rows) {
                boolean match = q.isEmpty() || r.haystack().contains(q);
                r.view.setVisibility(match ? VISIBLE : GONE);
                if (match) shown++;
            }
            int visibility = shown == 0 ? GONE : VISIBLE;
            label.setVisibility(visibility);
            card.setVisibility(visibility);
            return shown;
        }
    }

    public final class Row {
        public final LinearLayout view;
        private final ImageView icon;
        private final TextView title, desc;

        private Row(Drawable drawable, int titleRes, int descRes) {
            view = new LinearLayout(getContext());
            view.setOrientation(LinearLayout.HORIZONTAL);
            view.setGravity(Gravity.CENTER_VERTICAL);
            view.setPadding(dp(14), dp(12), dp(14), dp(12));
            view.setMinimumHeight(dp(64));
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#338B5CF6")),
                    null, new ColorDrawable(Color.WHITE)));

            icon = new ImageView(getContext());
            icon.setImageDrawable(drawable);
            view.addView(icon, new LinearLayout.LayoutParams(dp(38), dp(38)));

            LinearLayout texts = new LinearLayout(getContext());
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(dp(14), 0, dp(10), 0);
            title = text(Txt.s(titleRes), 15, textColor);
            texts.addView(title);
            desc = text(descRes == 0 ? "" : Txt.s(descRes), 12, subColor);
            if (descRes == 0) desc.setVisibility(GONE);
            texts.addView(desc);
            view.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        }

        public void setDescription(String value) {
            desc.setText(Txt.s(value));
            desc.setVisibility(View.VISIBLE);
        }

        public void setTitle(int res) {
            title.setText(Txt.s(res));
        }

        private String haystack() {
            return (title.getText() + " " + desc.getText()).toLowerCase(Locale.getDefault());
        }
    }

    /** Tints a monochrome drawable so it fits the current theme. */
    public Drawable plain(int res) {
        Drawable d = getContext().getDrawable(res).mutate();
        d.setTint(Color.parseColor(dark ? "#C4B5FD" : "#6D28D9"));
        return d;
    }

    private TextView text(String value, int sp, int color) {
        TextView t = new TextView(getContext());
        t.setText(Txt.s(value));
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
