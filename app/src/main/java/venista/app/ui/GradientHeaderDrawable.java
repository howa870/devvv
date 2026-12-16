package venista.app.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/**
 * A soft, slowly swimming gradient in Venista's colours, used behind the headers. A sweep of
 * colours rotates gently while its centre drifts along an ellipse, so the colours glide and fade
 * into one another — no hard edges, no visible seam. Drawn as a Drawable so it sizes itself to the
 * view it backs and animates through the Drawable callback while that view is attached.
 */
public final class GradientHeaderDrawable extends Drawable implements Runnable {
    // soft, blended brand colours (repeat first at the end so the sweep closes seamlessly)
    private static final int[] SWEEP = {
        0xFF7C3AED, 0xFFA855F7, 0xFFEC4899, 0xFFF59E0B, 0xFFEC4899, 0xFF8B5CF6, 0xFF7C3AED
    };
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radius;
    private float phase;
    private long last;
    private boolean scheduled;

    public GradientHeaderDrawable(float radiusPx) {
        this.radius = radiusPx;
    }

    @Override public void draw(Canvas canvas) {
        RectF b = new RectF(getBounds());
        float w = b.width(), h = b.height();
        if (w <= 0 || h <= 0) return;

        long now = SystemClock.uptimeMillis();
        if (last != 0) phase += (now - last) / 14000f; // ~14s per full turn: calm
        last = now;
        if (phase > 1f) phase -= 1f;

        double a = phase * 2 * Math.PI;
        // centre swims along a gentle ellipse
        float cx = b.left + w * (0.5f + 0.18f * (float) Math.cos(a));
        float cy = b.top + h * (0.5f + 0.22f * (float) Math.sin(a * 1.3));

        // rotating sweep of colours => they drift and fade into each other
        SweepGradient sweep = new SweepGradient(cx, cy, SWEEP, null);
        Matrix m = new Matrix();
        m.setRotate(phase * 360f, cx, cy);
        sweep.setLocalMatrix(m);
        paint.setShader(sweep);
        canvas.drawRoundRect(b, radius, radius, paint);

        // a soft light bloom that breathes, to melt the colours together
        float bloom = 0.5f + 0.5f * (float) Math.sin(a);
        glow.setShader(new RadialGradient(cx, cy, Math.max(w, h) * (0.45f + 0.15f * bloom),
                new int[]{0x33FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(b, radius, radius, glow);

        if (!scheduled) { scheduled = true; scheduleSelf(this, now + 16); }
    }

    @Override public void run() {
        scheduled = false;
        invalidateSelf();
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
