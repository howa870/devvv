package venista.app.ui;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

import venista.app.R;
import venista.app.activity.ifl_a_look;
import venista.app.features.Features;
import venista.app.ghost.GhostMode;
import venista.app.utils.AppInit;

/**
 * Dedicated INSTAVION V button anchored strictly beside the Instagram logo in the home header.
 * Never attaches to usernames, messages, or chat titles. Opens a sleek quick menu with:
 * (1) INSTAVION settings, (2) personal privacy toggles, and (3) Dark/Light/System theme toggle.
 */
public final class HomeButton extends Overlay {
    private static final HomeButton INSTANCE = new HomeButton();

    private HomeButton() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected int sizeDp() {
        return 30;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        View logo = screen.first("title_logo", "title_logo_chevron_container");
        if (logo != null && logo.isShown()) {
            out.add(logo);
        }
    }

    @Override protected ImageView create(Screen screen, View anchor) {
        ImageView b = new ImageView(screen.activity);
        b.setImageDrawable(Icons.instavionV());
        b.setContentDescription(Txt.s(R.string.ifl_home_button));
        b.setOnClickListener(v -> {
            Icons.pop(v);
            showQuickMenu(screen.activity);
        });
        return b;
    }

    @Override protected boolean place(Screen screen, View anchor, int size, int[] out) {
        screen.locate(anchor, out);
        Rect visible = new Rect();
        if (!anchor.getGlobalVisibleRect(visible) || visible.height() < anchor.getHeight() * 3 / 4) return false;
        boolean rtl = screen.decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        out[0] = rtl ? out[0] - size - screen.dp(8) : out[0] + anchor.getWidth() + screen.dp(8);
        out[1] += (anchor.getHeight() - size) / 2;
        return true;
    }

    private static void showQuickMenu(Activity a) {
        boolean ar = "ar".equals(Locale.getDefault().getLanguage());
        boolean dark = (a.getResources().getConfiguration().uiMode & 0x30) == 0x20;
        int bg = dark ? 0xFF151821 : 0xFFFFFFFF;
        int border = dark ? 0xFF282E40 : 0xFFE5E7EB;
        int text = dark ? 0xFFF4F5F8 : 0xFF14161D;
        int sub = dark ? 0xFF9AA3B2 : 0xFF64748B;
        int accent = 0xFF8B5CF6;

        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(true);

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(a, 18), dp(a, 18), dp(a, 18), dp(a, 18));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bg);
        shape.setStroke(Math.max(1, dp(a, 1)), border);
        shape.setCornerRadius(dp(a, 24));
        card.setBackground(shape);

        // Header
        LinearLayout header = new LinearLayout(a);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView badge = new ImageView(a);
        badge.setImageDrawable(Icons.instavionV());
        header.addView(badge, new LinearLayout.LayoutParams(dp(a, 38), dp(a, 38)));

        LinearLayout hTexts = new LinearLayout(a);
        hTexts.setOrientation(LinearLayout.VERTICAL);
        hTexts.setPadding(dp(a, 12), 0, dp(a, 12), 0);
        TextView title = tv(a, "INSTAVION", 18, text, true);
        title.setLetterSpacing(0.08f);
        hTexts.addView(title);
        hTexts.addView(tv(a, ar ? "هَٰذَا مِن فَضْلِ رَبِّي" : "Quick Control", 11, 0xFFF5B749, false));
        header.addView(hTexts, new LinearLayout.LayoutParams(0, -2, 1f));
        card.addView(header);

        card.addView(divider(a, border, 14));

        // 1. INSTAVION Settings
        card.addView(menuRow(a, Icons.instavionV(),
                ar ? "إعدادات INSTAVION" : "INSTAVION Settings",
                ar ? "التحكم الكامل والميزات والتخصيص" : "Full settings & customization",
                text, sub, () -> {
                    d.dismiss();
                    AppInit.startVenista();
                }));

        // 2. Personal Privacy Toggles
        card.addView(menuRow(a, Icons.of(a, R.string.ifl_section_privacy),
                ar ? "الخصوصية الشخصية" : "Personal Privacy",
                ar ? "تبديل سريع لإعدادات خصوصيتك" : "Quick toggles for your privacy",
                text, sub, () -> {
                    d.dismiss();
                    showPrivacySheet(a, ar, dark);
                }));

        // 3. Theme Toggle (Dark / Light / System)
        card.addView(divider(a, border, 8));
        TextView themeLabel = tv(a, ar ? "المظهر" : "Theme", 12, accent, true);
        themeLabel.setPadding(dp(a, 4), dp(a, 4), dp(a, 4), dp(a, 8));
        card.addView(themeLabel);

        LinearLayout themeRow = new LinearLayout(a);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);
        int chosen = a.getSharedPreferences(ifl_a_look.PREFS, Context.MODE_PRIVATE)
                .getInt(ifl_a_look.THEME, 2);
        String[] labels = ar ? new String[]{"داكن", "فاتح", "النظام"} : new String[]{"Dark", "Light", "System"};
        for (int i = 0; i < 3; i++) {
            final int modeIdx = i;
            boolean active = modeIdx == chosen;
            TextView pill = tv(a, labels[i], 13, active ? Color.WHITE : text, true);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(a, 8), dp(a, 10), dp(a, 8), dp(a, 10));
            GradientDrawable pg = new GradientDrawable();
            pg.setCornerRadius(dp(a, 14));
            pg.setColor(active ? accent : (dark ? 0xFF202534 : 0xFFF1F5F9));
            pill.setBackground(pg);
            pill.setOnClickListener(v -> {
                applyTheme(a, modeIdx);
                d.dismiss();
            });
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, -2, 1f);
            if (i > 0) plp.setMarginStart(dp(a, 8));
            themeRow.addView(pill, plp);
        }
        card.addView(themeRow);

        d.setContentView(card);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        try { d.show(); } catch (Throwable ignored) { }
    }

    private static void showPrivacySheet(Activity a, boolean ar, boolean dark) {
        int bg = dark ? 0xFF151821 : 0xFFFFFFFF;
        int border = dark ? 0xFF282E40 : 0xFFE5E7EB;
        int text = dark ? 0xFFF4F5F8 : 0xFF14161D;
        int sub = dark ? 0xFF9AA3B2 : 0xFF64748B;
        int accent = 0xFF8B5CF6;

        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(true);

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(a, 18), dp(a, 18), dp(a, 18), dp(a, 18));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bg);
        shape.setStroke(Math.max(1, dp(a, 1)), border);
        shape.setCornerRadius(dp(a, 24));
        card.setBackground(shape);

        card.addView(tv(a, ar ? "الخصوصية الشخصية" : "Personal Privacy", 17, text, true));
        card.addView(divider(a, border, 10));

        card.addView(switchRow(a, ar ? "وضع الشبح للقصص" : "Story ghost mode", text, sub, accent,
                GhostMode.isStoryGhost(), on -> GhostMode.setStoryGhost(a, on)));
        card.addView(switchRow(a, ar ? "إخفاء قراءة الرسائل" : "Hide seen status", text, sub, accent,
                Features.get(a, Features.HIDE_SEEN), on -> Features.set(a, Features.HIDE_SEEN, on)));
        card.addView(switchRow(a, ar ? "إخفاء جاري الكتابة" : "Hide typing indicator", text, sub, accent,
                Features.get(a, Features.HIDE_TYPING), on -> Features.set(a, Features.HIDE_TYPING, on)));
        card.addView(switchRow(a, ar ? "حماية لقطة الشاشة" : "Screenshot shield", text, sub, accent,
                Features.get(a, Features.SCREENSHOT_SHIELD), on -> Features.set(a, Features.SCREENSHOT_SHIELD, on)));

        TextView close = tv(a, ar ? "تم" : "Done", 14, Color.WHITE, true);
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(a, 14), dp(a, 11), dp(a, 14), dp(a, 11));
        GradientDrawable cg = new GradientDrawable();
        cg.setColor(accent);
        cg.setCornerRadius(dp(a, 14));
        close.setBackground(cg);
        close.setOnClickListener(v -> d.dismiss());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = dp(a, 14);
        card.addView(close, clp);

        d.setContentView(card);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        try { d.show(); } catch (Throwable ignored) { }
    }

    private static void applyTheme(Activity a, int which) {
        try {
            a.getSharedPreferences(ifl_a_look.PREFS, Context.MODE_PRIVATE)
                    .edit().putInt(ifl_a_look.THEME, which).apply();
            if (Build.VERSION.SDK_INT >= 31) {
                UiModeManager ui = (UiModeManager) a.getSystemService(Context.UI_MODE_SERVICE);
                if (ui != null) {
                    int mode = which == 0 ? UiModeManager.MODE_NIGHT_YES
                            : which == 1 ? UiModeManager.MODE_NIGHT_NO
                            : UiModeManager.MODE_NIGHT_AUTO;
                    ui.setApplicationNightMode(mode);
                }
            }
            Toast.makeText(a, Txt.s(R.string.ifl_theme_done), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) { }
    }

    private static View menuRow(Activity a, android.graphics.drawable.Drawable icon,
                                String title, String subtitle, int text, int sub, Runnable onClick) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(a, 6), dp(a, 12), dp(a, 6), dp(a, 12));
        ImageView iv = new ImageView(a);
        iv.setImageDrawable(icon != null ? icon : Icons.defaultTile());
        row.addView(iv, new LinearLayout.LayoutParams(dp(a, 34), dp(a, 34)));

        LinearLayout texts = new LinearLayout(a);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(a, 12), 0, dp(a, 12), 0);
        texts.addView(tv(a, title, 15, text, true));
        texts.addView(tv(a, subtitle, 12, sub, false));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private interface BoolSetter { void set(boolean on); }

    private static View switchRow(Activity a, String label, int text, int sub, int accent,
                                  boolean initial, BoolSetter setter) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(a, 4), dp(a, 10), dp(a, 4), dp(a, 10));
        row.addView(tv(a, label, 14, text, false), new LinearLayout.LayoutParams(0, -2, 1f));

        Switch sw = new Switch(a);
        sw.setChecked(initial);
        sw.setClickable(false);
        sw.setFocusable(false);
        int[][] states = {{android.R.attr.state_checked}, {}};
        sw.setThumbTintList(new ColorStateList(states, new int[]{accent, Color.parseColor("#CBD5E1")}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{0x808B5CF6, 0x6064748B}));
        row.addView(sw);

        row.setOnClickListener(v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next);
            setter.set(next);
        });
        return row;
    }

    private static View divider(Activity a, int color, int marginV) {
        View v = new View(a);
        v.setBackgroundColor(color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(a, 1)));
        lp.topMargin = dp(a, marginV);
        lp.bottomMargin = dp(a, marginV);
        v.setLayoutParams(lp);
        return v;
    }

    private static TextView tv(Activity a, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private static int dp(Activity a, int v) {
        return Math.round(v * a.getResources().getDisplayMetrics().density);
    }
}
