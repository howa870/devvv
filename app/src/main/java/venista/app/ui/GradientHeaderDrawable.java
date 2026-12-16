package venista.app.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/**
 * A slowly drifting rounded-gradient, in Venista's own colours, used as the background of the
 * settings and About headers. Implemented as a Drawable so it sizes itself to whatever view it
 * backs (no stray MATCH_PARENT view stretching to fill the screen), and it animates through the
 * Drawable callback — invalidateSelf + scheduleSelf — which keeps redrawing reliably while the
 * view that owns it is attached, and stops on its own when it is not.
 */
public final class GradientHeaderDrawable extends Drawable implements Runnable {
    private static final int[] COLORS = {0xFF6D28D9, 0xFFDB2777, 0xFFF59E0B, 0xFFDB2777, 0xFF6D28D9};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radius;
    private float phase;
    private long last;
    private boolean scheduled;

    public GradientHeaderDrawable(float radiusPx) {
        this.radius = radiusPx;
    }

    @Override public void draw(Canvas canvas) {
        RectF b = new RectF(getBounds());
        if (b.width() <= 0 || b.height() <= 0) return;

        long now = SystemClock.uptimeMillis();
        if (last != 0) phase += (now - last) / 7000f; // ~7s per full cycle: gentle but visible
        last = now;
        if (phase > 1f) phase -= 1f;

        float w = b.width();
        float dx = (float) Math.sin(phase * 2 * Math.PI) * (w * 0.6f);
        float span = w * 1.7f;
        paint.setShader(new LinearGradient(b.left + dx, b.top, b.left + dx + span, b.bottom,
                COLORS, null, Shader.TileMode.MIRROR));
        canvas.drawRoundRect(b, radius, radius, paint);

        if (!scheduled) { scheduled = true; scheduleSelf(this, now + 16); }
    }

    @Override public void run() {
        scheduled = false;
        invalidateSelf(); // redraw advances the phase; draw() reschedules the next frame
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
