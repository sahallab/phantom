package id.sahallab.phantom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/**
 * Bezel layar game digambar code: panel glossy ungu-biru + rim +
 * baut kecil. Game berada di dalam padding frame ini; tidak ada
 * lapisan apa pun di atas piksel game.
 */
public class PhantomFrameView extends FrameLayout {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public PhantomFrameView(Context context) {
        super(context);
        setWillNotDraw(false);
    }

    public PhantomFrameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWillNotDraw(false);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        rect.set(1f, 1f, w - 1f, h - 1f);
        float r = Math.min(w, h) * 0.045f;
        paint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{0xFF311B92, 0xFF1A237E, 0xFF0A0F2E},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, r, r, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f);
        paint.setColor(0x6682B1FF);
        canvas.drawRoundRect(rect, r, r, paint);
        // Rim dalam gelap di tepi area game
        RectF inner = new RectF(getPaddingLeft() - 3f, getPaddingTop() - 3f,
                w - getPaddingRight() + 3f, h - getPaddingBottom() + 3f);
        paint.setColor(0xFF000000);
        paint.setStrokeWidth(6f);
        canvas.drawRoundRect(inner, r * 0.6f, r * 0.6f, paint);
        paint.setStyle(Paint.Style.FILL);
        super.onDraw(canvas);
    }
}
