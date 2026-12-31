package id.sahallab.phantom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * LCD strip Phantom v0.4.1: aset lcd.png 640x56 gelap tenang di
 * soketnya + teks dinamis satu baris (titik status + nama game di
 * kiri, ukuran virtual + status di kanan). Asetnya kosong tanpa
 * tulisan bawaan. Tap = jeda/lanjut, tahan = menu (MicroActivity).
 */
public class PhantomLcdView extends ImageView {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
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
        // Tekstur tenang: garis horizontal sangat redup + bingkai dalam.
        paint.setColor(0x14FFFFFF);
        paint.setStrokeWidth(1f);
        for (float y = 4; y < getHeight(); y += 5)
            canvas.drawLine(6, y, getWidth() - 6, y, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0x553A2E6E);
        canvas.drawRoundRect(1.5f, 1.5f, getWidth() - 1.5f,
                getHeight() - 1.5f, getHeight() * 0.28f,
                getHeight() * 0.28f, paint);
        paint.setStyle(Paint.Style.FILL);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cy = h / 2f;
        // Titik status ungu redup di kiri.
        paint.setColor(0xFF967EFF);
        canvas.drawCircle(h * 0.55f, cy, h * 0.09f, paint);
        // Nama game kiri, ukuran+status kanan, menyusut bila sempit.
        float leftX = h * 0.85f;
        float rightMax = w - h * 0.45f;
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setColor(0xFFE2DCFF);
        float leftW = drawFitted(canvas, line1, leftX, cy,
                (rightMax - leftX) * 0.52f, h * 0.40f);
        paint.setTextAlign(Paint.Align.RIGHT);
        paint.setColor(0xFFA49AD6);
        drawFitted(canvas, line2, rightMax, cy,
                Math.max(0, rightMax - leftX - leftW - h * 0.3f), h * 0.36f);
    }

    /** Lukis teks sesuai align paint, kembalikan lebar terukurnya. */
    private float drawFitted(Canvas canvas, String text, float x, float cy,
                             float maxW, float textSize) {
        if (text == null || text.isEmpty() || maxW <= 0) return 0;
        paint.setTextSize(textSize);
        float measured = paint.measureText(text);
        if (measured > maxW && measured > 0) {
            paint.setTextSize(textSize * maxW / measured);
            measured = paint.measureText(text);
        }
        Paint.FontMetrics fm = paint.getFontMetrics();
        canvas.drawText(text, x, cy - (fm.ascent + fm.descent) / 2f, paint);
        return measured;
    }
}
