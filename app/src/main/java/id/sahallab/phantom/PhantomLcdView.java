package id.sahallab.phantom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/**
 * LCD info kecil di atas layar game: nama game + ukuran virtual +
 * status. Strip teks saja, bukan panel kedua yang memakan ruang game.
 */
public class PhantomLcdView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private String text = "PHANTOM";

    public PhantomLcdView(Context context) {
        super(context);
    }

    public PhantomLcdView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setText(String text) {
        this.text = text == null ? "" : text;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        rect.set(2f, 2f, w - 2f, h - 2f);
        float r = h * 0.28f;
        // Bezel gelap
        paint.setShader(null);
        paint.setColor(0xFF12082E);
        canvas.drawRoundRect(rect, r, r, paint);
        // Layar LCD biru-ungu gelap
        RectF inner = new RectF(rect.left + h * 0.12f, rect.top + h * 0.12f,
                rect.right - h * 0.12f, rect.bottom - h * 0.12f);
        paint.setShader(new LinearGradient(0, inner.top, 0, inner.bottom,
                0xFF8B7CFF, 0xFF6A5CFF, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(inner, r * 0.7f, r * 0.7f, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f);
        paint.setColor(0x5582B1FF);
        canvas.drawRoundRect(inner, r * 0.7f, r * 0.7f, paint);
        paint.setStyle(Paint.Style.FILL);
        // Titik status
        paint.setColor(0xFF1A0B3D);
        canvas.drawCircle(inner.left + h * 0.32f, inner.centerY(), h * 0.09f, paint);
        // Teks
        paint.setColor(0xFF14082E);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.LEFT);
        float ts = h * 0.38f;
        paint.setTextSize(ts);
        float maxW = inner.width() - h * 0.8f;
        float measured = paint.measureText(text);
        if (measured > maxW && measured > 0) paint.setTextSize(ts * maxW / measured);
        Paint.FontMetrics fm = paint.getFontMetrics();
        canvas.drawText(text, inner.left + h * 0.58f,
                inner.centerY() - (fm.ascent + fm.descent) / 2f, paint);
    }
}
