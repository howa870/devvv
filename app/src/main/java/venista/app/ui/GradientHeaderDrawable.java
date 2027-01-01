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
 * INSTAVION luxury header gradient: deep obsidian-indigo blended with royal violet and a subtle
 * warm gold sheen in a mirrored linear band that drifts smoothly side to side.
 */
public final class GradientHeaderDrawable extends Drawable implements Runnable {
    private static final int[] COLORS = {0xFF140E29, 0xFF3B1F7A, 0xFF6D28D9, 0xFF9F6722, 0xFF4C1D95, 0xFF140E29};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radius;
    private float phase;
    private long last;
    private boolean scheduled;

    public GradientHeaderDrawable(float radiusPx) {
        this.radius = radiusPx;
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(Math.max(1.5f, radiusPx * 0.045f));
        border.setColor(0x38F5B749);
    }

    @Override public void draw(Canvas canvas) {
        RectF b = new RectF(getBounds());
        float w = b.width(), h = b.height();
        if (w <= 0 || h <= 0) return;

        long now = SystemClock.uptimeMillis();
        if (last != 0) phase += (now - last) / 9000f;
        last = now;
        if (phase > 1f) phase -= 1f;

        float dx = (float) Math.sin(phase * 2 * Math.PI) * (w * 0.45f);
        float span = w * 1.8f;
        paint.setShader(new LinearGradient(b.left + dx, b.top, b.left + dx + span, b.bottom,
                COLORS, null, Shader.TileMode.MIRROR));
        canvas.drawRoundRect(b, radius, radius, paint);

        float inset = border.getStrokeWidth() * 0.5f;
        RectF strokeRect = new RectF(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
        canvas.drawRoundRect(strokeRect, Math.max(0, radius - inset), Math.max(0, radius - inset), border);

        if (!scheduled) { scheduled = true; scheduleSelf(this, now + 20); }
    }

    @Override public void run() {
        scheduled = false;
        invalidateSelf();
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
