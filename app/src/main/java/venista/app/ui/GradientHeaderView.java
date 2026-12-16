package venista.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

/**
 * A slowly drifting gradient, in Venista's own colours, used behind the settings header. The
 * gradient is tiled in mirror mode and its shader is translated a little each frame, so the colours
 * glide back and forth without ever showing a seam. It animates only while it is on screen.
 */
public final class GradientHeaderView extends View {
    private static final int[] COLORS = {0xFF6D28D9, 0xFFDB2777, 0xFFF59E0B, 0xFFDB2777, 0xFF6D28D9};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float phase;
    private long last;

    public GradientHeaderView(Context c) {
        super(c);
    }

    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        long now = android.os.SystemClock.uptimeMillis();
        if (last != 0) phase += (now - last) * 0.000018f; // very slow drift
        last = now;
        if (phase > 1f) phase -= 1f;
        float span = w * 1.6f;
        float dx = (float) Math.sin(phase * 2 * Math.PI) * (w * 0.5f);
        LinearGradient g = new LinearGradient(dx, 0, dx + span, h, COLORS, null, Shader.TileMode.MIRROR);
        paint.setShader(g);
        canvas.drawRect(0, 0, w, h, paint);
        postInvalidateOnAnimation();
    }

    @Override protected void onDetachedFromWindow() {
        last = 0;
        super.onDetachedFromWindow();
    }
}
