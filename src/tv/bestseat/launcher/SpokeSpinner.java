package tv.bestseat.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

/** Eight-spoke activity indicator (tvOS): rounded spokes, the leading one bright, the tail fading, turning in steps. */
final class SpokeSpinner extends View {

    private static final int SPOKES = 8;
    private static final long STEP_MS = 100;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int step;
    private boolean wanted;
    private final Runnable tick = this::onTick;

    private void onTick() {
        step = (step + 1) % SPOKES;
        invalidate();
        handler.postDelayed(tick, STEP_MS);
    }

    SpokeSpinner(Context context) {
        super(context);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    /** Turn (or stand still with reduced motion). */
    void setTurning(boolean on) {
        wanted = on;
        restart();
    }

    private void restart() {
        handler.removeCallbacks(tick);
        if (wanted && isAttachedToWindow()) handler.postDelayed(tick, STEP_MS);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        restart();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(tick);
    }

    @Override
    protected void onDraw(Canvas c) {
        float size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float outer = size / 2f, inner = outer * 0.5f;
        paint.setStrokeWidth(outer * 0.2f);
        for (int i = 0; i < SPOKES; i++) {
            // Spoke i is the head when step == i; the ones behind it fade out.
            int behind = (step - i + SPOKES) % SPOKES;
            int alpha = Math.round(255 * (1f - 0.8f * behind / (SPOKES - 1)));
            paint.setColor(Color.argb(alpha, 255, 255, 255));
            double a = Math.toRadians(i * 360.0 / SPOKES - 90);
            float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
            c.drawLine(cx + dx * inner, cy + dy * inner, cx + dx * outer, cy + dy * outer, paint);
        }
    }
}
