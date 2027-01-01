package venista.app.ui;

import android.app.UiModeManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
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
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import venista.app.R;
import venista.app.activity.ifl_a_look;

/**
 * The INSTAVION settings screen: luxury obsidian/violet header with Islamic identity lines,
 * search bar, quick theme selector, and neatly grouped RTL-aware rounded cards with smooth
 * fade/slide transitions between categories.
 */
public final class MenuView extends ScrollView {
    public interface Toggle {
        boolean get();
        void set(boolean on);
    }

    private final boolean dark;
    private final String version;
    private final int textColor, subColor, cardColor, borderColor, dividerColor, accentColor, goldColor;
    private final LinearLayout column;
    private final List<Section> sections = new ArrayList<>();
    private final TextView empty;
    private EditText search;
    private LinearLayout landing;
    private View themeBar;
    private View backRow;
    private boolean paginated;

    public MenuView(Context c, boolean dark, String version) {
        super(c);
        this.dark = dark;
        this.version = version == null ? "" : version;
        textColor = Color.parseColor(dark ? "#F4F5F8" : "#14161D");
        subColor = Color.parseColor(dark ? "#9AA3B2" : "#64748B");
        cardColor = Color.parseColor(dark ? "#151821" : "#FFFFFF");
        borderColor = Color.parseColor(dark ? "#222736" : "#E5E7EB");
        dividerColor = Color.parseColor(dark ? "#1F2430" : "#ECEFF4");
        accentColor = Color.parseColor("#8B5CF6");
        goldColor = Color.parseColor("#F5B749");

        setBackgroundColor(Color.parseColor(dark ? "#0B0D12" : "#F5F6FA"));
        setFitsSystemWindows(true);
        setFillViewport(true);
        setVerticalScrollBarEnabled(false);

        column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(14), dp(14), dp(14), dp(30));
        addView(column, new LayoutParams(-1, -2));

        column.addView(header());
        column.addView(searchBox());
        themeBar = buildThemeBar();
        column.addView(themeBar);

        empty = text(Txt.s(R.string.ifl_ui_no_results), 14, subColor);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, dp(36), 0, 0);
        empty.setVisibility(GONE);
        column.addView(empty);
    }

    private View header() {
        LinearLayout content = new LinearLayout(getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(22), dp(26), dp(22), dp(22));
        content.setBackground(new GradientHeaderDrawable(dp(26)));
        content.setClipToOutline(true);

        ImageView logo = new ImageView(getContext());
        try {
            logo.setImageDrawable(getContext().getDrawable(R.mipmap.ifl_ic_launcher_round));
        } catch (Throwable ignored) {
            logo.setImageDrawable(Icons.instavionV());
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(64), dp(64));
        lp.bottomMargin = dp(10);
        content.addView(logo, lp);

        TextView title = text("INSTAVION", 28, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.12f);
        title.setGravity(Gravity.CENTER);
        title.setOnClickListener(v -> openUrl(venista.app.sec.Vt.g(0)));
        content.addView(title);

        if (!version.isEmpty()) {
            TextView badge = text(version, 11, 0xFFE9D5FF);
            badge.setGravity(Gravity.CENTER);
            badge.setPadding(dp(12), dp(4), dp(12), dp(4));
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(0x33000000);
            pill.setStroke(Math.max(1, dp(1)), 0x44FFFFFF);
            pill.setCornerRadius(dp(99));
            badge.setBackground(pill);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
            blp.topMargin = dp(6);
            content.addView(badge, blp);
        }

        View line = new View(getContext());
        line.setBackgroundColor(0x38F5B749);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(96), Math.max(1, dp(1)));
        slp.topMargin = dp(12);
        slp.bottomMargin = dp(10);
        content.addView(line, slp);

        TextView salawat = text("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّد", 14, Color.WHITE);
        salawat.setGravity(Gravity.CENTER);
        salawat.setTextDirection(View.TEXT_DIRECTION_RTL);
        applyFont(salawat);
        content.addView(salawat);

        TextView motto = text("هَٰذَا مِن فَضْلِ رَبِّي", 12, goldColor);
        motto.setGravity(Gravity.CENTER);
        motto.setTextDirection(View.TEXT_DIRECTION_RTL);
        motto.setPadding(0, dp(4), 0, 0);
        applyFont(motto);
        content.addView(motto);

        return content;
    }

    private void applyFont(TextView tv) {
        try {
            Typeface mapped = venista.app.font.FontManager.map(tv.getTypeface());
            if (mapped != null) tv.setTypeface(mapped);
        } catch (Throwable ignored) { }
    }

    private void openUrl(String url) {
        try {
            getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable ignored) { }
    }

    private View searchBox() {
        search = new EditText(getContext());
        search.setSingleLine(true);
        search.setHint(Txt.s(R.string.ifl_ui_search));
        search.setHintTextColor(subColor);
        search.setTextColor(textColor);
        search.setTextSize(15);
        search.setPadding(dp(18), dp(13), dp(18), dp(13));
        search.setBackground(card(cardColor, borderColor, 18));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { onSearch(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        search.setLayoutParams(lp);
        return search;
    }

    private View buildThemeBar() {
        LinearLayout bar = new LinearLayout(getContext());
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        bar.setBackground(card(cardColor, borderColor, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(10);
        bar.setLayoutParams(lp);

        int chosen = getContext().getSharedPreferences(ifl_a_look.PREFS, Context.MODE_PRIVATE)
                .getInt(ifl_a_look.THEME, 2);
        if (chosen < 0 || chosen > 2) chosen = 2;

        boolean arabic = "ar".equals(Locale.getDefault().getLanguage());
        String[] labels = arabic
                ? new String[]{"الداكن", "الفاتح", "النظام"}
                : new String[]{"Dark", "Light", "System"};

        final TextView[] buttons = new TextView[3];
        for (int i = 0; i < 3; i++) {
            final int modeIdx = i;
            TextView pill = new TextView(getContext());
            pill.setText(labels[i]);
            pill.setGravity(Gravity.CENTER);
            pill.setTextSize(12);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(8), dp(9), dp(8), dp(9));
            buttons[i] = pill;
            bar.addView(pill, new LinearLayout.LayoutParams(0, -2, 1f));
        }

        final Runnable[] refresh = new Runnable[1];
        final int[] current = {chosen};
        refresh[0] = () -> {
            for (int i = 0; i < 3; i++) {
                boolean active = i == current[0];
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(12));
                bg.setColor(active ? accentColor : Color.TRANSPARENT);
                buttons[i].setBackground(bg);
                buttons[i].setTextColor(active ? Color.WHITE : subColor);
            }
        };
        refresh[0].run();

        for (int i = 0; i < 3; i++) {
            final int modeIdx = i;
            buttons[i].setOnClickListener(v -> {
                current[0] = modeIdx;
                refresh[0].run();
                applyThemeChoice(getContext(), modeIdx);
            });
        }
        return bar;
    }

    static void applyThemeChoice(Context ctx, int which) {
        try {
            ctx.getSharedPreferences(ifl_a_look.PREFS, Context.MODE_PRIVATE)
                    .edit().putInt(ifl_a_look.THEME, which).apply();
            if (Build.VERSION.SDK_INT >= 31) {
                UiModeManager ui = (UiModeManager) ctx.getSystemService(Context.UI_MODE_SERVICE);
                if (ui != null) {
                    int mode = which == 0 ? UiModeManager.MODE_NIGHT_YES
                            : which == 1 ? UiModeManager.MODE_NIGHT_NO
                            : UiModeManager.MODE_NIGHT_AUTO;
                    ui.setApplicationNightMode(mode);
                }
            }
            Toast.makeText(ctx, Txt.s(R.string.ifl_theme_done), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) { }
    }

    public Section section(int titleRes) {
        return section(titleRes, null);
    }

    public Section section(int titleRes, Drawable icon) {
        Section s = new Section(Txt.s(titleRes), icon);
        sections.add(s);
        return s;
    }

    /** Turns the screen into a category list with smooth transitions. */
    public void paginate() {
        if (paginated) return;
        paginated = true;

        backRow = buildBackRow();
        backRow.setVisibility(GONE);
        column.addView(backRow, column.indexOfChild(themeBar) + 1);

        landing = new LinearLayout(getContext());
        landing.setOrientation(LinearLayout.VERTICAL);
        landing.setBackground(card(cardColor, borderColor, 20));
        landing.setClipToOutline(true);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, -2);
        llp.topMargin = dp(12);
        column.addView(landing, column.indexOfChild(backRow) + 1, llp);

        for (int i = 0; i < sections.size(); i++) {
            final Section s = sections.get(i);
            landing.addView(buildLandingEntry(s));
            if (i < sections.size() - 1) landing.addView(hairline(dp(60)));
            s.show(false);
        }
        showLanding();
    }

    private View buildLandingEntry(final Section s) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(14), dp(14), dp(14));
        row.setMinimumHeight(dp(62));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x338B5CF6), null, new ColorDrawable(Color.WHITE)));

        ImageView icon = new ImageView(getContext());
        icon.setImageDrawable(s.icon != null ? s.icon : Icons.defaultTile());
        row.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));

        TextView t = text(s.title, 15, textColor);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.setMarginStart(dp(14));
        tlp.setMarginEnd(dp(10));
        row.addView(t, tlp);

        TextView count = text(String.valueOf(s.rows.size()), 12, subColor);
        count.setPadding(dp(8), dp(2), dp(8), dp(2));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(dark ? 0xFF222736 : 0xFFEDE9FE);
        pill.setCornerRadius(dp(99));
        count.setBackground(pill);
        row.addView(count);

        boolean rtl = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        TextView arrow = text(rtl ? "  ‹" : "  ›", 22, subColor);
        row.addView(arrow);

        row.setOnClickListener(v -> { Icons.pop(icon); showSection(s); });
        return row;
    }

    private View buildBackRow() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(card(cardColor, borderColor, 14));
        boolean rtl = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        TextView t = text((rtl ? "›  " : "‹  ") + Txt.s(R.string.ifl_back), 15, accentColor);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(t);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(10);
        row.setLayoutParams(lp);
        row.setOnClickListener(v -> { search.setText(""); showLanding(); });
        return row;
    }

    public boolean onBack() {
        if (paginated && backRow != null && backRow.getVisibility() == VISIBLE) {
            search.setText("");
            showLanding();
            return true;
        }
        return false;
    }

    private void showLanding() {
        if (!paginated) return;
        themeBar.setVisibility(VISIBLE);
        landing.setVisibility(VISIBLE);
        backRow.setVisibility(GONE);
        empty.setVisibility(GONE);
        for (Section s : sections) s.show(false);
        animateIn(landing);
        scrollTo(0, 0);
    }

    private void showSection(Section target) {
        if (!paginated) return;
        themeBar.setVisibility(GONE);
        landing.setVisibility(GONE);
        backRow.setVisibility(VISIBLE);
        empty.setVisibility(GONE);
        for (Section s : sections) {
            boolean show = s == target;
            s.show(show);
            if (show) animateIn(s.card);
        }
        scrollTo(0, 0);
    }

    private void animateIn(View v) {
        v.setAlpha(0f);
        v.setTranslationY(dp(10));
        v.animate().alpha(1f).translationY(0f).setDuration(190).start();
    }

    private void onSearch(String query) {
        String q = query.trim().toLowerCase(Locale.getDefault());
        if (paginated && q.isEmpty()) { showLanding(); return; }
        if (paginated) {
            themeBar.setVisibility(GONE);
            landing.setVisibility(GONE);
            backRow.setVisibility(VISIBLE);
        }
        int shown = 0;
        for (Section s : sections) shown += s.filter(q);
        empty.setVisibility(shown == 0 ? VISIBLE : GONE);
    }

    private View hairline(int marginStartPx) {
        View line = new View(getContext());
        line.setBackgroundColor(dividerColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
        lp.setMarginStart(marginStartPx);
        lp.setMarginEnd(dp(14));
        line.setLayoutParams(lp);
        return line;
    }

    public final class Section {
        private final String title;
        private final Drawable icon;
        private final TextView label;
        private final LinearLayout card;
        private final List<Row> rows = new ArrayList<>();

        private Section(String title, Drawable icon) {
            this.title = title;
            this.icon = icon;
            label = text(title, 13, accentColor);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setPadding(dp(10), dp(18), dp(10), dp(8));
            card = new LinearLayout(getContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(MenuView.this.card(cardColor, borderColor, 20));
            card.setClipToOutline(true);
            column.addView(label);
            column.addView(card);
        }

        private void show(boolean visible) {
            label.setVisibility(visible ? VISIBLE : GONE);
            card.setVisibility(visible ? VISIBLE : GONE);
        }

        public Row action(Drawable icon, int titleRes, int descRes, Runnable run) {
            Row row = new Row(icon, titleRes, descRes);
            row.view.setOnClickListener(v -> {
                Icons.pop(row.icon);
                run.run();
            });
            boolean rtl = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            TextView arrow = text(rtl ? "‹" : "›", 22, subColor);
            row.view.addView(arrow);
            return add(row);
        }

        public Row toggle(Drawable icon, int titleRes, int descRes, Toggle toggle) {
            Row row = new Row(icon, titleRes, descRes);
            Switch sw = new Switch(getContext());
            sw.setChecked(toggle.get());
            sw.setClickable(false);
            sw.setFocusable(false);
            int[][] states = {{android.R.attr.state_checked}, {}};
            sw.setThumbTintList(new ColorStateList(states, new int[]{accentColor, Color.parseColor("#CBD5E1")}));
            sw.setTrackTintList(new ColorStateList(states, new int[]{0x808B5CF6, 0x6064748B}));
            row.view.addView(sw);
            row.view.setOnClickListener(v -> {
                toggle.set(!toggle.get());
                sw.setChecked(toggle.get());
                Icons.pop(row.icon);
            });
            return add(row);
        }

        private Row add(Row row) {
            if (!rows.isEmpty()) card.addView(hairline(dp(64)));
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
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x338B5CF6),
                    null, new ColorDrawable(Color.WHITE)));

            icon = new ImageView(getContext());
            icon.setImageDrawable(drawable != null ? drawable : Icons.defaultTile());
            view.addView(icon, new LinearLayout.LayoutParams(dp(38), dp(38)));

            LinearLayout texts = new LinearLayout(getContext());
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(dp(14), 0, dp(10), 0);
            title = text(Txt.s(titleRes), 15, textColor);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            texts.addView(title);
            desc = text(descRes == 0 ? "" : Txt.s(descRes), 12, subColor);
            if (descRes == 0) desc.setVisibility(GONE);
            texts.addView(desc);
            view.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        }

        public void setDescription(String value) {
            desc.setText(value);
            desc.setVisibility(View.VISIBLE);
        }

        public void setTitle(int res) {
            title.setText(Txt.s(res));
        }

        private String haystack() {
            return (title.getText() + " " + desc.getText()).toLowerCase(Locale.getDefault());
        }
    }

    public Drawable plain(int res) {
        Drawable d = getContext().getDrawable(res).mutate();
        d.setTint(Color.parseColor(dark ? "#C4B5FD" : "#6D28D9"));
        return d;
    }

    private TextView text(String value, int sp, int color) {
        TextView t = new TextView(getContext());
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private GradientDrawable card(int fill, int stroke, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radius));
        g.setStroke(Math.max(1, dp(1)), stroke);
        return g;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
