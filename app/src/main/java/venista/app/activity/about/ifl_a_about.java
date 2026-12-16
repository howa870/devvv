package venista.app.activity.about;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.graphics.Outline;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import venista.app.R;
import venista.app.ui.GradientHeaderView;
import venista.app.ui.Txt;

/** Venista's About page: who made it, where to find it, and a thank-you — built to look good. */
public class ifl_a_about extends Activity {
    private static final int BG = 0xFF0C1014, CARD = 0xFF1A1F24, LABEL = 0xFFA8B0B8;
    private static final String TELEGRAM = "https://t.me/Venista";
    private static final String INSTAGRAM = "https://instagram.com/ni_7u";
    private static final String UPDATES = "https://venista.mamii.dev/about_updater";

    @Override protected void onCreate(Bundle b) {
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
        super.onCreate(b);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(20), dp(16), dp(28));
        sv.addView(col);
        setContentView(sv);

        col.addView(hero());

        // links card
        LinearLayout links = card(col, Txt.s(R.string.ifl_about_find));
        links.addView(linkRow(brandIcon(0xFF29A9EA, 'T'), "Telegram", "@Venista", TELEGRAM));
        links.addView(divider());
        links.addView(linkRow(instaIcon(), "Instagram", "@ni_7u", INSTAGRAM));
        links.addView(divider());
        links.addView(linkRow(brandIcon(0xFF8B5CF6, '↑'), Txt.s(R.string.ifl_about_updates), "venista.mamii.dev", UPDATES));

        // about card
        LinearLayout about = card(col, Txt.s(R.string.ifl_about_what));
        about.addView(text(Txt.s(R.string.ifl_about_body), 14, 0xFFD7DDE3, false));

        // credits + version
        LinearLayout credit = card(col, Txt.s(R.string.ifl_about_credit));
        String ig = "459.0.0.0.41";
        credit.addView(text(Txt.s(R.string.ifl_about_built), 14, 0xFFD7DDE3, false));
        credit.addView(text("Instagram " + ig + " · Android " + android.os.Build.VERSION.RELEASE, 12.5f, LABEL, false));

        TextView salawat = text("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّد", 16, 0xFFC4B5FD, true);
        salawat.setGravity(Gravity.CENTER);
        salawat.setPadding(0, dp(22), 0, dp(6));
        try {
            Typeface mapped = venista.app.font.FontManager.map(salawat.getTypeface());
            if (mapped != null) salawat.setTypeface(mapped);
        } catch (Throwable ignored) { }
        col.addView(salawat);

        TextView heart = text("❤", 20, 0xFFE1306C, false);
        heart.setGravity(Gravity.CENTER);
        heart.setPadding(0, 0, 0, dp(10));
        col.addView(heart);
    }

    /** Animated-gradient banner with the logo and the name. */
    private View hero() {
        FrameLayout frame = new FrameLayout(this);
        frame.setClipToOutline(true);
        final int radius = dp(28);
        frame.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) { o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius); }
        });
        frame.addView(new GradientHeaderView(this), new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(22), dp(34), dp(22), dp(30));
        ImageView logo = new ImageView(this);
        try { logo.setImageDrawable(getDrawable(R.drawable.ifl_venista)); } catch (Throwable ignored) { }
        logo.setColorFilter(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(72), dp(72));
        lp.bottomMargin = dp(10);
        content.addView(logo, lp);
        TextView name = text("Venista", 34, Color.WHITE, true);
        name.setGravity(Gravity.CENTER);
        content.addView(name);
        TextView tag = text(Txt.s(R.string.ifl_about_tagline), 14, 0xEEFFFFFF, false);
        tag.setGravity(Gravity.CENTER);
        tag.setPadding(0, dp(4), 0, 0);
        content.addView(tag);

        frame.addView(content, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        return frame;
    }

    private View linkRow(Drawable icon, String title, String sub, String url) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(6), dp(12), dp(6), dp(12));
        row.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x338B5CF6), null, null));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(icon);
        row.addView(iv, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(14), 0, dp(10), 0);
        t.addView(text(title, 15.5f, Color.WHITE, true));
        t.addView(text(sub, 12.5f, LABEL, false));
        row.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = text("›", 22, LABEL, false);
        if (getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) arrow.setText("‹");
        row.addView(arrow);
        row.setOnClickListener(v -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { }
        });
        return row;
    }

    // ---- little drawn icons ----

    private Drawable brandIcon(int color, char glyph) {
        return new Drawable() {
            final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG), tx = new Paint(Paint.ANTI_ALIAS_FLAG);
            { bg.setColor(color); tx.setColor(Color.WHITE); tx.setTextAlign(Paint.Align.CENTER); tx.setFakeBoldText(true); }
            @Override public void draw(Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                float r = Math.min(w, h) / 2f;
                c.drawCircle(w / 2f, h / 2f, r, bg);
                tx.setTextSize(r * 1.1f);
                c.drawText(String.valueOf(glyph), w / 2f, h / 2f + tx.getTextSize() * 0.36f, tx);
            }
            @Override public void setAlpha(int a) { }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    /** Instagram's rounded-square camera mark in its gradient. */
    private Drawable instaIcon() {
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            { stroke.setStyle(Paint.Style.STROKE); stroke.setColor(Color.WHITE); }
            @Override public void draw(Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                float s = Math.min(w, h);
                android.graphics.LinearGradient g = new android.graphics.LinearGradient(0, h, w, 0,
                        new int[]{0xFFFEDA77, 0xFFF58529, 0xFFDD2A7B, 0xFF8134AF, 0xFF515BD4}, null, android.graphics.Shader.TileMode.CLAMP);
                p.setShader(g);
                RectF box = new RectF(w * 0.08f, h * 0.08f, w * 0.92f, h * 0.92f);
                c.drawRoundRect(box, s * 0.28f, s * 0.28f, p);
                stroke.setStrokeWidth(s * 0.07f);
                c.drawCircle(w / 2f, h / 2f, s * 0.22f, stroke);
                c.drawCircle(w * 0.72f, h * 0.28f, s * 0.045f, stroke);
            }
            @Override public void setAlpha(int a) { }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    // ---- helpers ----

    private LinearLayout card(LinearLayout parent, String title) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(CARD);
        g.setCornerRadius(dp(18));
        c.setBackground(g);
        TextView t = text(title, 12.5f, 0xFF8B5CF6, true);
        t.setPadding(0, 0, 0, dp(6));
        c.addView(t);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(14);
        parent.addView(c, lp);
        return c;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(0x14FFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1) / 2));
        v.setLayoutParams(lp);
        return v;
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.15f);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.START);
        return t;
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @SuppressWarnings("unused")
    private ViewGroup unused() { return null; }
}
