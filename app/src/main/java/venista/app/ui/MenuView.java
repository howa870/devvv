package venista.app.ui;

import android.app.Activity;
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
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import venista.app.R;

/**
 * INSTAVION Settings styled after native iPhone / iOS Inset Grouped Settings:
 * - Light gray (#F2F2F7) canvas with crisp white rounded cards in Light mode
 * - Pure black (#000000) canvas with dark slate (#1C1C1E) cards in Dark mode
 * - INSTAVION purple identity header card with Islamic motto lines
 * - Capsule search bar, segmented Dark/Light/System control, colorful squircle icons,
 *   thin inset hairline dividers, animated iOS capsule switches, and smooth push/pop transitions.
 */
public final class MenuView extends ScrollView {
    public interface Toggle {
        boolean get();
        void set(boolean on);
    }

    private final IosUi.Palette p;
    private final String version;
    private final LinearLayout column;
    private final List<Section> sections = new ArrayList<>();
    private final TextView empty;
    private EditText search;
    private TextView clearBtn;
    private View headerCard;
    private LinearLayout landing;
    private View themeBar;
    private View backRow;
    private TextView backTitle;
    private boolean paginated;

    public MenuView(Context c, boolean darkIgnored, String version) {
        super(c);
        this.p = IosUi.palette(c);
        this.version = version == null ? "" : version;

        setBackgroundColor(p.bg);
        setFitsSystemWindows(true);
        setFillViewport(true);
        setVerticalScrollBarEnabled(false);

        column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(16), dp(12), dp(16), dp(36));
        addView(column, new LayoutParams(-1, -2));

        headerCard = header();
        column.addView(headerCard);
        column.addView(searchBox());

        themeBar = buildThemeBar();
        column.addView(themeBar);

        empty = text(Txt.s(R.string.ifl_ui_no_results), 15, p.sub);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, dp(42), 0, 0);
        empty.setVisibility(GONE);
        column.addView(empty);
    }

    private View header() {
        LinearLayout content = new LinearLayout(getContext());
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(dp(18), dp(18), dp(18), dp(18));
        content.setBackground(new GradientHeaderDrawable(dp(16)));
        content.setClipToOutline(true);

        ImageView logo = new ImageView(getContext());
        try {
            logo.setImageDrawable(getContext().getDrawable(R.mipmap.ifl_ic_launcher_round));
        } catch (Throwable ignored) {
            logo.setImageDrawable(Icons.instavionV());
        }
        content.addView(logo, new LinearLayout.LayoutParams(dp(58), dp(58)));

        LinearLayout info = new LinearLayout(getContext());
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2, 1f);
        ilp.setMarginStart(dp(14));
        ilp.setMarginEnd(dp(8));

        TextView title = text("INSTAVION", 22, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.06f);
        title.setOnClickListener(v -> openUrl(venista.app.sec.Vt.g(0)));
        info.addView(title);

        if (!version.isEmpty()) {
            TextView ver = text(version, 11.5f, 0xFFE9D5FF);
            ver.setPadding(0, dp(2), 0, 0);
            info.addView(ver);
        }

        TextView salawat = text("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّد", 11.5f, 0xFFFFFFFF);
        salawat.setTextDirection(View.TEXT_DIRECTION_RTL);
        salawat.setPadding(0, dp(5), 0, 0);
        applyFont(salawat);
        info.addView(salawat);

        TextView motto = text("هَٰذَا مِن فَضْلِ رَبِّي", 10.5f, IosUi.GOLD);
        motto.setTextDirection(View.TEXT_DIRECTION_RTL);
        motto.setPadding(0, dp(1), 0, 0);
        applyFont(motto);
        info.addView(motto);

        content.addView(info, ilp);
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
        LinearLayout wrap = new LinearLayout(getContext());
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.CENTER_VERTICAL);
        wrap.setPadding(dp(12), dp(0), dp(10), dp(0));
        wrap.setBackground(IosUi.rounded(p.searchBg, dp(11)));
        wrap.setMinimumHeight(dp(40));

        TextView glass = text("⌕", 18, p.sub);
        glass.setPadding(0, 0, dp(6), 0);
        wrap.addView(glass);

        search = new EditText(getContext());
        search.setSingleLine(true);
        search.setHint(Txt.s(R.string.ifl_ui_search));
        search.setHintTextColor(p.sub);
        search.setTextColor(p.text);
        search.setTextSize(15);
        search.setBackground(null);
        search.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        search.setPadding(dp(4), dp(8), dp(4), dp(8));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                String str = s.toString();
                if (clearBtn != null) clearBtn.setVisibility(str.isEmpty() ? GONE : VISIBLE);
                onSearch(str);
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        wrap.addView(search, new LinearLayout.LayoutParams(0, -2, 1f));

        clearBtn = text("✕", 13, p.sub);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setPadding(dp(8), dp(4), dp(6), dp(4));
        clearBtn.setVisibility(GONE);
        clearBtn.setOnClickListener(v -> search.setText(""));
        wrap.addView(clearBtn);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        wrap.setLayoutParams(lp);
        return wrap;
    }

    private View buildThemeBar() {
        LinearLayout bar = IosUi.segmentedTheme(getContext(), p, () -> {
            if (getContext() instanceof Activity) {
                ((Activity) getContext()).recreate();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        bar.setLayoutParams(lp);
        return bar;
    }

    public Section section(int titleRes) {
        return section(titleRes, null);
    }

    public Section section(int titleRes, Drawable icon) {
        Section s = new Section(Txt.s(titleRes), icon);
        sections.add(s);
        return s;
    }

    /** Turns the screen into an iOS-style grouped settings list with smooth page navigation. */
    public void paginate() {
        if (paginated) return;
        paginated = true;

        backRow = buildBackRow();
        backRow.setVisibility(GONE);
        column.addView(backRow, column.indexOfChild(themeBar) + 1);

        landing = IosUi.groupedCard(getContext(), p);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, -2);
        llp.topMargin = dp(14);
        column.addView(landing, column.indexOfChild(backRow) + 1, llp);

        for (int i = 0; i < sections.size(); i++) {
            final Section s = sections.get(i);
            landing.addView(buildLandingEntry(s));
            if (i < sections.size() - 1) landing.addView(IosUi.hairline(getContext(), p, 58, 0));
            s.show(false);
        }
        showLanding();
    }

    private View buildLandingEntry(final Section s) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(14), dp(10));
        row.setMinimumHeight(dp(50));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(IosUi.ACCENT_SOFT), null, new ColorDrawable(Color.WHITE)));

        ImageView icon = new ImageView(getContext());
        icon.setImageDrawable(s.icon != null ? s.icon : Icons.defaultTile());
        row.addView(icon, new LinearLayout.LayoutParams(dp(30), dp(30)));

        TextView t = text(s.title, 16, p.text);
        t.setTypeface(Typeface.DEFAULT);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.setMarginStart(dp(12));
        tlp.setMarginEnd(dp(8));
        row.addView(t, tlp);

        TextView count = text(String.valueOf(s.rows.size()), 14, p.sub);
        count.setPadding(0, 0, dp(6), 0);
        row.addView(count);

        row.addView(IosUi.chevron(getContext(), p));
        row.setOnClickListener(v -> {
            Icons.pop(icon);
            showSection(s);
        });
        return row;
    }

    private View buildBackRow() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(10), dp(4), dp(6));

        boolean rtl = IosUi.isRtl(this);
        TextView back = text((rtl ? "› " : "‹ ") + Txt.s(R.string.ifl_back), 16, IosUi.ACCENT);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setPadding(dp(6), dp(4), dp(10), dp(4));
        row.addView(back);

        backTitle = text("", 17, p.text);
        backTitle.setTypeface(Typeface.DEFAULT_BOLD);
        backTitle.setGravity(Gravity.CENTER);
        row.addView(backTitle, new LinearLayout.LayoutParams(0, -2, 1f));

        View spacer = new View(getContext());
        row.addView(spacer, new LinearLayout.LayoutParams(dp(44), 1));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        row.setLayoutParams(lp);
        back.setOnClickListener(v -> {
            search.setText("");
            showLanding();
        });
        row.setOnClickListener(v -> {
            search.setText("");
            showLanding();
        });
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
        headerCard.setVisibility(VISIBLE);
        themeBar.setVisibility(VISIBLE);
        landing.setVisibility(VISIBLE);
        backRow.setVisibility(GONE);
        empty.setVisibility(GONE);
        for (Section s : sections) s.show(false);
        animateSlide(landing, false);
        scrollTo(0, 0);
    }

    private void showSection(Section target) {
        if (!paginated) return;
        headerCard.setVisibility(GONE);
        themeBar.setVisibility(GONE);
        landing.setVisibility(GONE);
        backRow.setVisibility(VISIBLE);
        if (backTitle != null) backTitle.setText(target.title);
        empty.setVisibility(GONE);
        for (Section s : sections) {
            boolean show = s == target;
            s.show(show);
            if (show) {
                s.label.setVisibility(GONE); // title already shown in iOS nav header
                animateSlide(s.card, true);
            }
        }
        scrollTo(0, 0);
    }

    private void animateSlide(View v, boolean forward) {
        boolean rtl = IosUi.isRtl(this);
        float offset = dp(forward ? 22 : -18) * (rtl ? -1f : 1f);
        v.setAlpha(0f);
        v.setTranslationX(offset);
        v.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start();
    }

    private void onSearch(String query) {
        String q = query.trim().toLowerCase(Locale.getDefault());
        if (paginated && q.isEmpty()) {
            showLanding();
            return;
        }
        if (paginated) {
            headerCard.setVisibility(GONE);
            themeBar.setVisibility(GONE);
            landing.setVisibility(GONE);
            backRow.setVisibility(VISIBLE);
            if (backTitle != null) backTitle.setText(Txt.s(R.string.ifl_ui_search));
        }
        int shown = 0;
        for (Section s : sections) shown += s.filter(q);
        empty.setVisibility(shown == 0 ? VISIBLE : GONE);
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
            label = IosUi.sectionHeader(getContext(), title, p);
            card = IosUi.groupedCard(getContext(), p);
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
            row.view.addView(IosUi.chevron(getContext(), p));
            return add(row);
        }

        public Row toggle(Drawable icon, int titleRes, int descRes, Toggle toggle) {
            Row row = new Row(icon, titleRes, descRes);
            IosUi.IosSwitch sw = new IosUi.IosSwitch(getContext(), p.dark);
            sw.setChecked(toggle.get(), false);
            row.view.addView(sw);
            row.view.setOnClickListener(v -> {
                boolean next = !toggle.get();
                toggle.set(next);
                sw.setChecked(toggle.get(), true);
                Icons.pop(row.icon);
            });
            return add(row);
        }

        private Row add(Row row) {
            if (!rows.isEmpty()) card.addView(IosUi.hairline(getContext(), p, 58, 0));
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
            view.setPadding(dp(16), dp(11), dp(14), dp(11));
            view.setMinimumHeight(dp(52));
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(IosUi.ACCENT_SOFT),
                    null, new ColorDrawable(Color.WHITE)));

            icon = new ImageView(getContext());
            icon.setImageDrawable(drawable != null ? drawable : Icons.defaultTile());
            view.addView(icon, new LinearLayout.LayoutParams(dp(30), dp(30)));

            LinearLayout texts = new LinearLayout(getContext());
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
            tlp.setMarginStart(dp(12));
            tlp.setMarginEnd(dp(10));

            title = text(Txt.s(titleRes), 15.5f, p.text);
            title.setTypeface(Typeface.DEFAULT);
            title.setLineSpacing(0, 1.1f);
            texts.addView(title);

            desc = text(descRes == 0 ? "" : Txt.s(descRes), 12.5f, p.sub);
            desc.setLineSpacing(0, 1.15f);
            desc.setPadding(0, dp(2), 0, 0);
            if (descRes == 0) desc.setVisibility(GONE);
            texts.addView(desc);

            view.addView(texts, tlp);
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
        Drawable raw = getContext().getDrawable(res);
        if (raw == null) return Icons.defaultTile();
        Drawable d = raw.mutate();
        d.setTint(p.dark ? 0xFFC4B5FD : 0xFF6D28D9);
        return d;
    }

    private TextView text(String value, float sp, int color) {
        TextView t = new TextView(getContext());
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private int dp(float v) {
        return IosUi.dp(getContext(), v);
    }
}
