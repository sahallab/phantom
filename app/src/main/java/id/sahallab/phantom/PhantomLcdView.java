package id.sahallab.phantom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * LCD info Phantom: aset lcd.png di lubang panel + teks dinamis
 * (nama game, ukuran virtual, status jeda) dilukis di area dalam
 * aset, menutupi tulisan bawaan aset. Bingkai dan cahaya tepi aset
 * tetap terlihat.
 */
public class PhantomLcdView extends ImageView {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF inner = new RectF();
    private String line1 = "PHANTOM";
    private String line2 = "";

    public PhantomLcdView(Context context) {
        super(context);
        init();
    }

    public PhantomLcdView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setScaleType(ScaleType.FIT_XY);
        paint.setTypeface(Typeface.MONOSPACE);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
    }

    public void setLines(String line1, String line2) {
        this.line1 = line1 == null ? "" : line1;
        this.line2 = line2 == null ? "" : line2;
        invalidate();
    }

    /** Kompatibilitas pemanggil lama: satu baris teks. */
    public void setText(String text) {
        setLines(text, "");
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        // Area dalam aset: menutupi tulisan bawaan, menyisakan bingkai.
        inner.set(w * 0.055f, h * 0.09f, w * 0.945f, h * 0.91f);
        float r = h * 0.10f;
        paint.setShader(new LinearGradient(0, inner.top, 0, inner.bottom,
                0xFF8B7CFF, 0xFF6A5CFF, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(inner, r, r, paint);
        paint.setShader(null);

        paint.setColor(0xFF14082E);
        boolean two = !line2.isEmpty();
        drawFitted(canvas, line1, w / 2f,
                h * (two ? 0.40f : 0.52f), inner.width() * 0.92f, h * 0.30f);
        if (two) {
            drawFitted(canvas, line2, w / 2f, h * 0.72f,
                    inner.width() * 0.92f, h * 0.24f);
        }
    }

    private void drawFitted(Canvas canvas, String text, float cx, float cy,
                            float maxW, float textSize) {
        if (text == null || text.isEmpty()) return;
        paint.setTextSize(textSize);
        float measured = paint.measureText(text);
        if (measured > maxW && measured > 0) {
            paint.setTextSize(textSize * maxW / measured);
        }
        Paint.FontMetrics fm = paint.getFontMetrics();
        canvas.drawText(text, cx, cy - (fm.ascent + fm.descent) / 2f, paint);
    }
}
