package venista.app.ui;

import android.animation.ValueAnimator;
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import venista.app.R;

/**
 * Shared iOS-inspired design tokens, theme preferences, and native widgets (toggle switch,
 * grouped cards, hairline dividers, segmented control) for INSTAVION.
 * Preserves the exact SharedPreferences keys ("ifl_look" / "theme") used previously.
 */
public final class IosUi {
    public static final String PREFS = "ifl_look";
    public static final String THEME = "theme";

    public static final int ACCENT = 0xFF8B5CF6;      // INSTAVION purple brand accent
    public static final int ACCENT_SOFT = 0x268B5CF6;
    public static final int GOLD = 0xFFF5B749;
    public static final int IOS_GREEN = 0xFF34C759;   // Authentic iOS Settings switch tint
    public static final int IOS_RED = 0xFFFF3B30;
    public static final int IOS_BLUE = 0xFF007AFF;

    private IosUi() {}

    public static int chosenTheme(Context ctx) {
        int v = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(THEME, 2);
        return (v < 0 || v > 2) ? 2 : v;
    }

    public static boolean isDark(Context ctx) {
        int chosen = chosenTheme(ctx);
        if (chosen == 0) return true;
        if (chosen == 1) return false;
        int mask = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void applyTheme(Context ctx, int which) {
        int modeIdx = (which < 0 || which > 2) ? 2 : which;
        try {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putInt(THEME, modeIdx).apply();
            if (Build.VERSION.SDK_INT >= 31) {
                UiModeManager ui = (UiModeManager) ctx.getSystemService(Context.UI_MODE_SERVICE);
                if (ui != null) {
                    int mode = modeIdx == 0 ? UiModeManager.MODE_NIGHT_YES
                            : modeIdx == 1 ? UiModeManager.MODE_NIGHT_NO
                            : UiModeManager.MODE_NIGHT_AUTO;
                    ui.setApplicationNightMode(mode);
                }
            }
            Toast.makeText(ctx, Txt.s(R.string.ifl_theme_done), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) { }
    }

    public static final class Palette {
        public final boolean dark;
        public final int bg, card, cardPressed, searchBg, segmentTrack, segmentActive;
        public final int text, sub, divider, chevron, border;

        public Palette(boolean dark) {
            this.dark = dark;
            if (dark) {
                bg = 0xFF000000;
                card = 0xFF1C1C1E;
                cardPressed = 0xFF2C2C2E;
                searchBg = 0xFF1C1C1E;
                segmentTrack = 0xFF2C2C2E;
                segmentActive = 0xFF636366;
                text = 0xFFFFFFFF;
                sub = 0xFF8E8E93;
                divider = 0xFF38383A;
                chevron = 0xFF5A5A5E;
                border = 0x1AFFFFFF;
            } else {
                bg = 0xFFF2F2F7;
                card = 0xFFFFFFFF;
                cardPressed = 0xFFE5E5EA;
                searchBg = 0xFFE3E3E8;
                segmentTrack = 0xFFE5E5EA;
                segmentActive = 0xFFFFFFFF;
                text = 0xFF000000;
                sub = 0xFF6C6C70;
                divider = 0xFFDCDCE0;
                chevron = 0xFFC7C7CC;
                border = 0x10000000;
            }
        }
    }

    public static Palette palette(Context ctx) {
        return new Palette(isDark(ctx));
    }

    public static boolean isArabic(Context ctx) {
        try {
            Locale l = ctx.getResources().getConfiguration().getLocales().get(0);
            if (l != null && "ar".equals(l.getLanguage())) return true;
        } catch (Throwable ignored) { }
        return "ar".equals(Locale.getDefault().getLanguage());
    }

    public static boolean isRtl(View v) {
        return v.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable rounded(int fill, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radiusPx);
        return g;
    }

    public static GradientDrawable rounded(int fill, int stroke, int strokeWidthPx, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        if (strokeWidthPx > 0 && stroke != 0) g.setStroke(strokeWidthPx, stroke);
        g.setCornerRadius(radiusPx);
        return g;
    }

    public static View hairline(Context c, Palette p, int marginStartDp, int marginEndDp) {
        View line = new View(c);
        line.setBackgroundColor(p.divider);
        int h = Math.max(1, Math.round(0.6f * c.getResources().getDisplayMetrics().density));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, h);
        lp.setMarginStart(dp(c, marginStartDp));
        lp.setMarginEnd(dp(c, marginEndDp));
        line.setLayoutParams(lp);
        return line;
    }

    public static TextView chevron(Context c, Palette p) {
        boolean rtl = c.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        TextView tv = new TextView(c);
        tv.setText(rtl ? "‹" : "›");
        tv.setTextSize(22);
        tv.setTextColor(p.chevron);
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    public static TextView sectionHeader(Context c, String title, Palette p) {
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(13);
        t.setTextColor(p.sub);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        t.setPadding(dp(c, 16), dp(c, 18), dp(c, 16), dp(c, 7));
        return t;
    }

    public static LinearLayout groupedCard(Context c, Palette p) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(p.card, p.border, 0, dp(c, 12)));
        card.setClipToOutline(true);
        return card;
    }

    /** iOS-style UISegmentedControl for Dark / Light / System theme selection. */
    public static LinearLayout segmentedTheme(Context c, Palette p, Runnable onChanged) {
        LinearLayout bar = new LinearLayout(c);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(dp(c, 2), dp(c, 2), dp(c, 2), dp(c, 2));
        bar.setBackground(rounded(p.segmentTrack, dp(c, 10)));

        boolean ar = isArabic(c);
        String[] labels = ar ? new String[]{"داكن", "فاتح", "النظام"} : new String[]{"Dark", "Light", "System"};
        final int[] current = {chosenTheme(c)};
        final TextView[] pills = new TextView[3];

        for (int i = 0; i < 3; i++) {
            TextView tv = new TextView(c);
            tv.setText(labels[i]);
            tv.setTextSize(13);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(c, 6), dp(c, 7), dp(c, 6), dp(c, 7));
            tv.setSingleLine(true);
            pills[i] = tv;
            bar.addView(tv, new LinearLayout.LayoutParams(0, -2, 1f));
        }

        Runnable refresh = () -> {
            for (int i = 0; i < 3; i++) {
                boolean active = i == current[0];
                pills[i].setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                pills[i].setTextColor(active ? (p.dark ? Color.WHITE : Color.BLACK) : p.sub);
                GradientDrawable bg = rounded(active ? p.segmentActive : Color.TRANSPARENT, dp(c, 8));
                pills[i].setBackground(bg);
                pills[i].setElevation(active && !p.dark ? dp(c, 1) : 0);
            }
        };
        refresh.run();

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            pills[i].setOnClickListener(v -> {
                if (current[0] == idx) return;
                current[0] = idx;
                refresh.run();
                applyTheme(c, idx);
                if (onChanged != null) onChanged.run();
            });
        }
        return bar;
    }

    /**
     * Authentic iOS capsule toggle switch: smooth sliding white thumb with soft elevation
     * shadow, green active track, subtle gray inactive track, and full RTL support.
     */
    public static final class IosSwitch extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final int offColor;
        private final int onColor;
        private boolean checked;
        private float progress; // 0 = off, 1 = on
        private ValueAnimator anim;

        public IosSwitch(Context c, boolean dark) {
            this(c, dark, IOS_GREEN);
        }

        public IosSwitch(Context c, boolean dark, int activeColor) {
            super(c);
            this.offColor = dark ? 0xFF39393D : 0xFFE9E9EA;
            this.onColor = activeColor;
            setLayerType(LAYER_TYPE_SOFTWARE, null);
            thumbPaint.setColor(Color.WHITE);
            thumbPaint.setShadowLayer(dp(c, 2), 0, dp(c, 1), 0x33000000);
            setClickable(false);
            setFocusable(false);
        }

        public boolean isChecked() {
            return checked;
        }

        public void setChecked(boolean value) {
            setChecked(value, true);
        }

        public void setChecked(boolean value, boolean animate) {
            if (checked == value && anim == null) {
                progress = value ? 1f : 0f;
                invalidate();
                return;
            }
            checked = value;
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            float target = value ? 1f : 0f;
            if (!animate || !isAttachedToWindow()) {
                progress = target;
                invalidate();
                return;
            }
            anim = ValueAnimator.ofFloat(progress, target);
            anim.setDuration(190);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.addUpdateListener(a -> {
                progress = (float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override protected void onMeasure(int wSpec, int hSpec) {
            setMeasuredDimension(dp(getContext(), 50), dp(getContext(), 30));
        }

        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            float r = h / 2f;
            trackRect.set(0, 0, w, h);
            trackPaint.setColor(blend(offColor, onColor, progress));
            canvas.drawRoundRect(trackRect, r, r, trackPaint);

            float pad = dp(getContext(), 2);
            float thumbR = r - pad;
            float minX = pad + thumbR;
            float maxX = w - pad - thumbR;
            boolean rtl = isRtl(this);
            float t = rtl ? (1f - progress) : progress;
            float cx = minX + (maxX - minX) * t;
            canvas.drawCircle(cx, h / 2f, thumbR, thumbPaint);
        }

        private static int blend(int from, int to, float f) {
            int a = Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * f);
            int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * f);
            int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * f);
            int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * f);
            return Color.argb(a, r, g, b);
        }
    }
}
