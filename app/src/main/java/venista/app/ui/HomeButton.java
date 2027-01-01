package venista.app.ui;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.WeakHashMap;

import venista.app.R;
import venista.app.features.Features;
import venista.app.ghost.GhostMode;
import venista.app.utils.AppInit;

/**
 * Manages the INSTAVION home header:
 * 1) Replaces the Instagram logo (`title_logo`) with a sleek static "INSTAVION" wordmark,
 *    hides the dropdown chevron (`title_logo_chevron_container`), and disables tapping on
 *    the title so the old Following/Favorites/Picker menu never opens.
 * 2) Places the dedicated INSTAVION V badge button cleanly at the opposite side of the title
 *    opening an iOS-styled quick sheet with Settings, "👻 وضع الشبح", and Dark/Light/System.
 */
public final class HomeButton extends Overlay {
    private static final HomeButton INSTANCE = new HomeButton();
    private static final WeakHashMap<Activity, TextView> WORDMARKS = new WeakHashMap<>();

    private HomeButton() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected int sizeDp() {
        return 28;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        // Hide the dropdown chevron next to the old Instagram logo permanently.
        View chevron = screen.first("title_logo_chevron_container");
        if (chevron != null) {
            chevron.setVisibility(View.GONE);
            chevron.setClickable(false);
            chevron.setLongClickable(false);
            chevron.setOnClickListener(null);
            chevron.setOnLongClickListener(null);
        }

        View logo = screen.first("title_logo");
        if (logo != null) {
            // Make the old logo invisible and completely non-interactive (no dropdown menu).
            logo.setAlpha(0f);
            logo.setClickable(false);
            logo.setLongClickable(false);
            logo.setOnClickListener(null);
            logo.setOnLongClickListener(null);
            if (logo.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) logo.getParent();
                parent.setClickable(false);
                parent.setLongClickable(false);
                parent.setOnClickListener(null);
                parent.setOnLongClickListener(null);
            }
            if (logo.isShown()) {
                syncWordmark(screen, logo);
                out.add(logo);
            } else {
                hideWordmark(screen.activity);
            }
        } else {
            hideWordmark(screen.activity);
        }
    }

    private static void hideWordmark(Activity a) {
        TextView w = WORDMARKS.get(a);
        if (w != null) w.setVisibility(View.GONE);
    }

    private static void syncWordmark(Screen screen, View logo) {
        Rect visible = new Rect();
        if (!logo.getGlobalVisibleRect(visible) || visible.height() < logo.getHeight() / 2) {
            hideWordmark(screen.activity);
            return;
        }
        TextView w = WORDMARKS.get(screen.activity);
        if (w == null || w.getParent() != screen.layer) {
            w = new TextView(screen.activity);
            w.setText("INSTAVION");
            w.setTextSize(21);
            w.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
            w.setLetterSpacing(0.08f);
            w.setSingleLine(true);
            w.setGravity(Gravity.CENTER_VERTICAL);
            // Strictly static and non-interactive: never opens any dropdown menu.
            w.setClickable(false);
            w.setFocusable(false);
            w.setLongClickable(false);
            screen.layer.addView(w, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            WORDMARKS.put(screen.activity, w);
        }
        boolean dark = IosUi.isDark(screen.activity);
        w.setTextColor(dark ? 0xFFFFFFFF : 0xFF1C1C1E);
        w.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);

        int[] at = new int[2];
        screen.locate(logo, at);
        boolean rtl = screen.decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int ww = w.getMeasuredWidth();
        int wh = w.getMeasuredHeight();
        int x = rtl ? at[0] + logo.getWidth() - ww : at[0];
        int y = at[1] + (logo.getHeight() - wh) / 2;
        w.setTranslationX(x);
        w.setTranslationY(y);
        w.setVisibility(View.VISIBLE);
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
        TextView w = WORDMARKS.get(screen.activity);
        int titleW = (w != null && w.getVisibility() == View.VISIBLE && w.getMeasuredWidth() > 0)
                ? w.getMeasuredWidth() : anchor.getWidth();
        boolean rtl = screen.decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int x = rtl ? (out[0] + anchor.getWidth() - titleW - size - screen.dp(8))
                : (out[0] + titleW + screen.dp(8));
        out[0] = Math.max(screen.dp(6), Math.min(x, screen.layer.getWidth() - size - screen.dp(6)));
        out[1] += (anchor.getHeight() - size) / 2;
        return true;
    }

    private static void showQuickMenu(Activity a) {
        IosUi.Palette p = IosUi.palette(a);
        boolean ar = IosUi.isArabic(a);

        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(true);

        LinearLayout sheet = new LinearLayout(a);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(a, 16), dp(a, 16), dp(a, 16), dp(a, 24));
        sheet.setBackground(IosUi.rounded(p.bg, dp(a, 22)));

        // Subtle iOS grabber handle
        View grab = new View(a);
        grab.setBackground(IosUi.rounded(p.dark ? 0xFF48484A : 0xFFC7C7CC, dp(a, 99)));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(a, 36), dp(a, 5));
        glp.gravity = Gravity.CENTER_HORIZONTAL;
        glp.bottomMargin = dp(a, 14);
        sheet.addView(grab, glp);

        // Header identity
        LinearLayout header = new LinearLayout(a);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(a, 4), 0, dp(a, 4), dp(a, 14));
        ImageView badge = new ImageView(a);
        badge.setImageDrawable(Icons.instavionV());
        header.addView(badge, new LinearLayout.LayoutParams(dp(a, 36), dp(a, 36)));

        LinearLayout hTexts = new LinearLayout(a);
        hTexts.setOrientation(LinearLayout.VERTICAL);
        hTexts.setPadding(dp(a, 12), 0, dp(a, 12), 0);
        TextView title = tv(a, "INSTAVION", 19, p.text, true);
        title.setLetterSpacing(0.06f);
        hTexts.addView(title);
        hTexts.addView(tv(a, ar ? "هَٰذَا مِن فَضْلِ رَبِّي" : "Quick Control", 11.5f, IosUi.GOLD, false));
        header.addView(hTexts, new LinearLayout.LayoutParams(0, -2, 1f));
        sheet.addView(header);

        // Grouped options card (iOS style)
        LinearLayout group = IosUi.groupedCard(a, p);
        group.addView(menuRow(a, p, Icons.instavionV(),
                ar ? "إعدادات INSTAVION" : "INSTAVION Settings",
                ar ? "التحكم الكامل والميزات والتخصيص" : "Full settings & customization",
                () -> {
                    d.dismiss();
                    AppInit.startVenista();
                }));
        group.addView(IosUi.hairline(a, p, 56, 0));
        group.addView(menuRow(a, p, Icons.of(a, R.string.ifl_section_privacy),
                ar ? "👻 وضع الشبح" : "👻 Ghost Mode",
                ar ? "تبديل سريع لإعدادات الخصوصية" : "Quick toggles for your privacy",
                () -> {
                    d.dismiss();
                    showGhostSheet(a);
                }));
        sheet.addView(group);

        // Segmented theme selector
        sheet.addView(IosUi.sectionHeader(a, ar ? "المظهر" : "Theme", p));
        sheet.addView(IosUi.segmentedTheme(a, p, d::dismiss));

        d.setContentView(sheet);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        try { d.show(); } catch (Throwable ignored) { }
    }

    private static void showGhostSheet(Activity a) {
        IosUi.Palette p = IosUi.palette(a);
        boolean ar = IosUi.isArabic(a);

        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(true);

        LinearLayout sheet = new LinearLayout(a);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(a, 16), dp(a, 16), dp(a, 16), dp(a, 24));
        sheet.setBackground(IosUi.rounded(p.bg, dp(a, 22)));

        TextView head = tv(a, ar ? "👻 وضع الشبح" : "👻 Ghost Mode", 19, p.text, true);
        head.setPadding(dp(a, 6), dp(a, 4), dp(a, 6), dp(a, 12));
        sheet.addView(head);

        LinearLayout card = IosUi.groupedCard(a, p);
        card.addView(switchRow(a, p, ar ? "وضع الشبح للقصص" : "Story ghost mode",
                GhostMode.isStoryGhost(), on -> GhostMode.setStoryGhost(a, on)));
        card.addView(IosUi.hairline(a, p, 16, 0));
        card.addView(switchRow(a, p, ar ? "إخفاء قراءة الرسائل" : "Hide seen status",
                Features.get(a, Features.HIDE_SEEN), on -> Features.set(a, Features.HIDE_SEEN, on)));
        card.addView(IosUi.hairline(a, p, 16, 0));
        card.addView(switchRow(a, p, ar ? "إخفاء جاري الكتابة" : "Hide typing indicator",
                Features.get(a, Features.HIDE_TYPING), on -> Features.set(a, Features.HIDE_TYPING, on)));
        card.addView(IosUi.hairline(a, p, 16, 0));
        card.addView(switchRow(a, p, ar ? "حماية لقطة الشاشة" : "Screenshot shield",
                Features.get(a, Features.SCREENSHOT_SHIELD), on -> Features.set(a, Features.SCREENSHOT_SHIELD, on)));
        sheet.addView(card);

        TextView close = tv(a, ar ? "تم" : "Done", 16, Color.WHITE, true);
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 12));
        close.setBackground(IosUi.rounded(IosUi.ACCENT, dp(a, 12)));
        close.setOnClickListener(v -> d.dismiss());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = dp(a, 14);
        sheet.addView(close, clp);

        d.setContentView(sheet);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        try { d.show(); } catch (Throwable ignored) { }
    }

    private static View menuRow(Activity a, IosUi.Palette p, android.graphics.drawable.Drawable icon,
                                String title, String subtitle, Runnable onClick) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(a, 14), dp(a, 11), dp(a, 14), dp(a, 11));
        ImageView iv = new ImageView(a);
        iv.setImageDrawable(icon != null ? icon : Icons.defaultTile());
        row.addView(iv, new LinearLayout.LayoutParams(dp(a, 30), dp(a, 30)));

        LinearLayout texts = new LinearLayout(a);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(a, 12), 0, dp(a, 10), 0);
        texts.addView(tv(a, title, 15.5f, p.text, true));
        texts.addView(tv(a, subtitle, 12, p.sub, false));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(IosUi.chevron(a, p));
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private interface BoolSetter { void set(boolean on); }

    private static View switchRow(Activity a, IosUi.Palette p, String label,
                                  boolean initial, BoolSetter setter) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(a, 16), dp(a, 10), dp(a, 14), dp(a, 10));
        row.addView(tv(a, label, 15, p.text, false), new LinearLayout.LayoutParams(0, -2, 1f));
        IosUi.IosSwitch sw = new IosUi.IosSwitch(a, p.dark);
        sw.setChecked(initial, false);
        row.addView(sw);
        row.setOnClickListener(v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next, true);
            setter.set(next);
        });
        return row;
    }

    private static TextView tv(Activity a, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private static int dp(Activity a, int v) {
        return IosUi.dp(a, v);
    }
}
