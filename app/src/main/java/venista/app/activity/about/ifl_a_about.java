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
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import venista.app.AppEnv;
import venista.app.R;
import venista.app.ui.GradientHeaderDrawable;
import venista.app.ui.IosUi;
import venista.app.ui.Txt;

/** INSTAVION About page redesigned in iOS Inset Grouped Settings style (Light/Dark/System). */
public class ifl_a_about extends Activity {
    private IosUi.Palette p;

    @Override protected void onCreate(Bundle b) {
        p = IosUi.palette(this);
        setTheme(p.dark ? android.R.style.Theme_DeviceDefault_NoActionBar : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        super.onCreate(b);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(p.bg);
        sv.setFitsSystemWindows(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(16), dp(16), dp(32));
        sv.addView(col);
        setContentView(sv);

        col.addView(navHeader());
        col.addView(hero());

        col.addView(IosUi.sectionHeader(this, Txt.s(R.string.ifl_about_find), p));
        LinearLayout links = IosUi.groupedCard(this, p);
        links.addView(linkRow(telegramIcon(), "Telegram", "@llllllz0", v -> openExternal(venista.app.sec.Vt.g(0))));
        links.addView(IosUi.hairline(this, p, 64, 0));
        links.addView(linkRow(instaIcon(), "Instagram", "@_eufx", v -> openInstagram()));
        col.addView(links);

        col.addView(IosUi.sectionHeader(this, IosUi.isArabic(this) ? "معلومات الإصدار" : "Version Info", p));
        LinearLayout info = IosUi.groupedCard(this, p);
        info.addView(infoRow(IosUi.isArabic(this) ? "التطبيق" : "App", "INSTAVION"));
        info.addView(IosUi.hairline(this, p, 16, 0));
        info.addView(infoRow(IosUi.isArabic(this) ? "إصدار INSTAVION" : "INSTAVION Version", cleanVer(AppEnv.IFL_VERSION, "v1.0")));
        info.addView(IosUi.hairline(this, p, 16, 0));
        info.addView(infoRow(IosUi.isArabic(this) ? "إصدار Instagram الأساسي" : "Base Instagram", cleanVer(AppEnv.IG_VERSION, IosUi.isArabic(this) ? "غير مدمج" : "Standalone")));
        info.addView(IosUi.hairline(this, p, 16, 0));
        info.addView(infoRow(IosUi.isArabic(this) ? "المعرّف" : "Package", getPackageName()));
        col.addView(info);

        TextView salawat = text("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّد", 16, p.dark ? 0xFFC4B5FD : 0xFF6D28D9, true);
        salawat.setGravity(Gravity.CENTER);
        salawat.setPadding(0, dp(26), 0, dp(4));
        try {
            Typeface mapped = venista.app.font.FontManager.map(salawat.getTypeface());
            if (mapped != null) salawat.setTypeface(mapped);
        } catch (Throwable ignored) { }
        col.addView(salawat);

        TextView motto = text("هَٰذَا مِن فَضْلِ رَبِّي", 14, IosUi.GOLD, true);
        motto.setGravity(Gravity.CENTER);
        motto.setPadding(0, 0, 0, dp(12));
        try {
            Typeface mapped = venista.app.font.FontManager.map(motto.getTypeface());
            if (mapped != null) motto.setTypeface(mapped);
        } catch (Throwable ignored) { }
        col.addView(motto);
    }

    private View navHeader() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(0, dp(4), 0, dp(12));
        boolean rtl = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        TextView back = text((rtl ? "› " : "‹ ") + Txt.s(R.string.ifl_back), 16, IosUi.ACCENT, true);
        back.setOnClickListener(v -> finish());
        bar.addView(back);
        return bar;
    }

    private View hero() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(22), dp(30), dp(22), dp(26));
        content.setBackground(new GradientHeaderDrawable(dp(18)));
        content.setClipToOutline(true);

        ImageView logo = new ImageView(this);
        try { logo.setImageDrawable(getDrawable(R.mipmap.ifl_ic_launcher_round)); } catch (Throwable ignored) { }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(78), dp(78));
        lp.bottomMargin = dp(10);
        content.addView(logo, lp);

        TextView name = text("INSTAVION", 28, Color.WHITE, true);
        name.setLetterSpacing(0.10f);
        name.setGravity(Gravity.CENTER);
        content.addView(name);

        TextView tag = text(Txt.s(R.string.ifl_about_tagline), 13.5f, 0xEEFFFFFF, false);
        tag.setGravity(Gravity.CENTER);
        tag.setPadding(0, dp(4), 0, 0);
        content.addView(tag);

        return content;
    }

    private String cleanVer(String raw, String fallback) {
        if (raw == null || raw.isEmpty() || (raw.startsWith("_") && raw.endsWith("_"))) {
            try {
                String vn = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                if (vn != null && !vn.isEmpty()) return vn;
            } catch (Throwable ignored) { }
            return fallback;
        }
        return raw;
    }

    private View infoRow(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView k = text(label, 15, p.text, false);
        row.addView(k, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView v = text(value, 14.5f, p.sub, false);
        v.setGravity(Gravity.END);
        row.addView(v);
        return row;
    }

    private interface Tap { void run(View v); }

    private View linkRow(Drawable icon, String title, String sub, Tap tap) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(11), dp(14), dp(11));
        row.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(IosUi.ACCENT_SOFT), null, null));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(icon);
        row.addView(iv, new LinearLayout.LayoutParams(dp(36), dp(36)));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(12), 0, dp(10), 0);
        t.addView(text(title, 15.5f, p.text, true));
        t.addView(text(sub, 12.5f, p.sub, false));
        row.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(IosUi.chevron(this, p));
        row.setOnClickListener(v -> tap.run(v));
        return row;
    }

    private void openExternal(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { }
    }

    private void openInstagram() {
        String url = venista.app.sec.Vt.g(1);
        String pkg = getPackageName();
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            return;
        } catch (Throwable ignored) { }
        try {
            String user = url.substring(url.lastIndexOf('/') + 1);
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://user?username=" + user)).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            return;
        } catch (Throwable ignored) { }
        openExternal(url);
    }

    private Drawable telegramIcon() {
        return new Drawable() {
            final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG), fg = new Paint(Paint.ANTI_ALIAS_FLAG);
            { fg.setColor(Color.WHITE); }
            @Override public void draw(Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                float s = Math.min(w, h), cx = w / 2f, cy = h / 2f, r = s / 2f;
                bg.setShader(new android.graphics.LinearGradient(0, 0, 0, h,
                        0xFF37BBFE, 0xFF007DBB, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(cx, cy, r, bg);
                Path p = new Path();
                float T = s * 0.34f, R = s * 0.78f;
                p.moveTo(R, T);
                p.lineTo(s * 0.40f, s * 0.60f);
                p.lineTo(s * 0.40f, s * 0.74f);
                p.lineTo(s * 0.50f, s * 0.66f);
                p.lineTo(s * 0.64f, s * 0.74f);
                p.lineTo(R, T);
                p.close();
                c.drawPath(p, fg);
            }
            @Override public void setAlpha(int a) { }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private Drawable instaIcon() {
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            { stroke.setStyle(Paint.Style.STROKE); stroke.setColor(Color.WHITE); }
            @Override public void draw(Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                float s = Math.min(w, h);
                p.setShader(new android.graphics.RadialGradient(
                        w * 0.3f, h * 0.82f, s * 0.95f,
                        new int[]{0xFFFEDA77, 0xFFF58529, 0xFFDD2A7B, 0xFF8134AF, 0xFF515BD4},
                        new float[]{0f, 0.25f, 0.5f, 0.75f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(new RectF(w * 0.08f, h * 0.08f, w * 0.92f, h * 0.92f), s * 0.25f, s * 0.25f, p);
                stroke.setStrokeWidth(s * 0.075f);
                c.drawRoundRect(new RectF(w * 0.26f, h * 0.26f, w * 0.74f, h * 0.74f), s * 0.16f, s * 0.16f, stroke);
                c.drawCircle(w / 2f, h / 2f, s * 0.145f, stroke);
                Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG); dot.setColor(Color.WHITE);
                c.drawCircle(w * 0.70f, h * 0.30f, s * 0.045f, dot);
            }
            @Override public void setAlpha(int a) { }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.15f);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private int dp(float v) { return IosUi.dp(this, v); }
}
