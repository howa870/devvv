package venista.app.ui;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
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
 * 1) Hides Instagram's `title_logo` and dropdown chevron (`title_logo_chevron_container`),
 *    disabling tapping so the old Following/Favorites/Picker menu never opens.
 * 2) Draws a crisp static "INSTAVION" wordmark paired with the INSTAVION V settings button
 *    centered in the top home bar — using fresh frame coordinates in place() so neither can
 *    drift off-screen or go white-on-white in Light mode, with a safe home action-bar fallback
 *    when a build hides or renames `title_logo`.
 */
public final class HomeButton extends Overlay {
    private static final HomeButton INSTANCE = new HomeButton();
    private static final WeakHashMap<Activity, TextView> WORDMARKS = new WeakHashMap<>();

    private HomeButton() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected int sizeDp() {
        return 26;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        // Permanently hide and disable the old dropdown chevron.
        View chevron = screen.first("title_logo_chevron_container");
        if (chevron != null) {
            chevron.setVisibility(View.GONE);
            stripClicks(chevron);
        }

        // Only show the INSTAVION header + V button on the Home Feed screen.
        if (!isHomeScreen(screen)) {
            hideWordmark(screen.activity);
            return;
        }

        View logo = screen.first("title_logo");
        if (logo != null) {
            // Hide the original Instagram logo and prevent tapping its dropdown menu.
            logo.setAlpha(0f);
            stripClicks(logo);
            if (logo.getParent() instanceof ViewGroup) {
                stripClicks((View) logo.getParent());
            }
            if (logo.isShown() && logo.getHeight() > 0) {
                out.add(logo);
                return;
            }
        }

        // Fallback: if Instagram 459.1.0.56.68 hides or renames title_logo on Home,
        // anchor to the top Home action bar container (or the top-bar icon row).
        View fallback = findHeaderFallback(screen);
        if (fallback != null) {
            out.add(fallback);
            return;
        }

        hideWordmark(screen.activity);
    }

    private static void stripClicks(View v) {
        v.setClickable(false);
        v.setLongClickable(false);
        v.setOnClickListener(null);
        v.setOnLongClickListener(null);
    }

    private static boolean isHomeScreen(Screen screen) {
        // Never draw over Stories, Reels, DMs, Profiles, Search, or Comment sheets.
        if (shownAny(screen,
                "reel_viewer_root",
                "clips_video_container",
                "clips_viewer_view_pager",
                "message_composer_bar",
                "direct_inbox_action_bar",
                "profile_action_bar",
                "action_bar_search_edit_text",
                "comment_composer_edit_text",
                "layout_comment_thread_edittext",
                "comment_list_view")) {
            return false;
        }
        // Positive Home signal: either title_logo is visible, or feed_tab is selected.
        View logo = screen.first("title_logo");
        if (logo != null && logo.isShown()) return true;
        int feedTabId = screen.id("feed_tab");
        if (feedTabId != 0) {
            View feedTab = screen.decor.findViewById(feedTabId);
            if (feedTab != null && feedTab.isShown() && feedTab.isSelected()) return true;
        }
        return false;
    }

    private static boolean shownAny(Screen screen, String... names) {
        for (String name : names) {
            int id = screen.id(name);
            if (id == 0) continue;
            View v = screen.decor.findViewById(id);
            if (v != null && v.isShown()) return true;
        }
        return false;
    }

    private static View findHeaderFallback(Screen screen) {
        int maxTop = screen.dp(140);
        String[] candidates = {
                "action_bar_container",
                "main_feed_action_bar",
                "action_bar",
                "action_bar_wrapper",
                "notification_button",
                "creation_button"
        };
        Rect r = new Rect();
        for (String name : candidates) {
            int id = screen.id(name);
            if (id == 0) continue;
            View v = screen.decor.findViewById(id);
            if (v != null && v.isShown() && v.getHeight() > 0
                    && v.getGlobalVisibleRect(r) && r.top < maxTop && r.bottom > r.top) {
                return v;
            }
        }
        return null;
    }

    private static void hideWordmark(Activity a) {
        TextView w = WORDMARKS.get(a);
        if (w != null) w.setVisibility(View.GONE);
    }

    private static TextView ensureWordmark(Screen screen) {
        TextView w = WORDMARKS.get(screen.activity);
        if (w == null || w.getParent() != screen.layer) {
            w = new TextView(screen.activity);
            w.setText("INSTAVION");
            w.setTextSize(19.5f);
            w.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
            w.setLetterSpacing(0.06f);
            w.setSingleLine(true);
            w.setIncludeFontPadding(false);
            w.setGravity(Gravity.CENTER_VERTICAL);
            // Strictly static and non-interactive: never opens any dropdown menu.
            w.setClickable(false);
            w.setFocusable(false);
            w.setLongClickable(false);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.START;
            screen.layer.addView(w, lp);
            WORDMARKS.put(screen.activity, w);
        }
        return w;
    }

    /**
     * Detects whether Instagram's actual header background is dark (NOT INSTAVION's own settings
     * theme), preventing white-on-white invisible wordmark when themes differ.
     */
    public static boolean isInstagramDark(Screen screen, View anchor) {
        View cur = anchor;
        for (int i = 0; i < 8 && cur != null; i++) {
            Drawable bg = cur.getBackground();
            if (bg instanceof ColorDrawable) {
                int c = ((ColorDrawable) bg).getColor();
                if (Color.alpha(c) >= 200) {
                    int lum = (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000;
                    return lum < 128;
                }
            }
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        int mask = screen.activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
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
        Rect visible = new Rect();
        if (!anchor.isShown() || anchor.getHeight() <= 0
                || !anchor.getGlobalVisibleRect(visible) || visible.height() <= 0) {
            hideWordmark(screen.activity);
            return false;
        }

        int layerW = screen.layer.getWidth();
        if (layerW <= 0) {
            hideWordmark(screen.activity);
            return false;
        }

        int[] at = new int[2];
        screen.locate(anchor, at);
        int anchorH = anchor.getHeight();
        // Guard against misplaced/scrolled-off anchors far down the screen.
        if (at[1] > screen.dp(180) || at[1] + anchorH <= 0) {
            hideWordmark(screen.activity);
            return false;
        }

        // If anchored to a tall action_bar_container wrapper, aim at its vertical center band.
        int centerY = at[1] + Math.min(anchorH, screen.dp(60)) / 2;

        // Render and measure the static INSTAVION wordmark using freshly updated coordinates.
        TextView w = ensureWordmark(screen);
        boolean dark = isInstagramDark(screen, anchor);
        w.setTextColor(dark ? 0xFFFFFFFF : 0xFF1C1C1E);
        w.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int titleW = w.getMeasuredWidth();
        int titleH = w.getMeasuredHeight();

        int gap = screen.dp(7);
        int pairW = titleW + gap + size;
        boolean rtl = screen.decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;

        // Center the [INSTAVION + V] pair cleanly between the top bar's left and right icons.
        int pairStart = (layerW - pairW) / 2;
        int minSafe = screen.dp(54);
        int maxSafe = layerW - pairW - screen.dp(54);
        if (maxSafe >= minSafe) {
            pairStart = Math.max(minSafe, Math.min(pairStart, maxSafe));
        }

        int wordX, btnX;
        if (rtl) {
            // In RTL: V sits immediately to the left of INSTAVION so it reads naturally right-to-left.
            btnX = pairStart;
            wordX = pairStart + size + gap;
        } else {
            wordX = pairStart;
            btnX = pairStart + titleW + gap;
        }

        w.setTranslationX(wordX);
        w.setTranslationY(centerY - titleH / 2f);
        w.setVisibility(View.VISIBLE);

        out[0] = btnX;
        out[1] = centerY - size / 2;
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
                    AppInit.startVenista(a);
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

    private static View menuRow(Activity a, IosUi.Palette p, Drawable icon,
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
