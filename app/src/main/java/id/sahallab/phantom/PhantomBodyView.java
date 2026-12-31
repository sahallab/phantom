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
 * Badan shell Phantom digambar code/vector (bukan gambar konsol utuh):
 * gradasi ungu-biru glossy, panel, baut di sudut, lubang speaker,
 * dan merek PHANTOM. Tidak pernah menutupi area game.
 */
public class PhantomBodyView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public PhantomBodyView(Context context) {
        super(context);
    }

    public PhantomBodyView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Badan utama ungu (atas) ke biru (bawah), glossy diagonal
        paint.setShader(new LinearGradient(0, 0, w * 0.7f, h,
                new int[]{0xFF4527A0, 0xFF283593, 0xFF0D1B4C},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        // Kilau glossy lebar di kiri atas badan
        paint.setColor(0x1FFFFFFF);
        canvas.save();
        canvas.rotate(-18f, w * 0.2f, h * 0.1f);
        canvas.drawRect(-w * 0.4f, -h * 0.05f, w * 0.55f, h * 0.16f, paint);
        canvas.restore();

        // Panel deck bawah (sedikit lebih gelap, garis seam)
        float deckTop = h * 0.60f;
        paint.setColor(0x33000000);
        canvas.drawRect(0, deckTop, w, h, paint);
        paint.setColor(0x40FFFFFF);
        canvas.drawRect(0, deckTop, w, deckTop + 2f, paint);
        paint.setColor(0x66000000);
        canvas.drawRect(0, deckTop + 2f, w, deckTop + 4f, paint);

        // Baut empat sudut + dua di seam
        float m = w * 0.045f;
        drawScrew(canvas, m, m, w * 0.022f);
        drawScrew(canvas, w - m, m, w * 0.022f);
        drawScrew(canvas, m, h - m, w * 0.022f);
        drawScrew(canvas, w - m, h - m, w * 0.022f);
        drawScrew(canvas, m, deckTop + h * 0.02f, w * 0.018f);
        drawScrew(canvas, w - m, deckTop + h * 0.02f, w * 0.018f);

        // Lubang speaker bawah tengah
        paint.setColor(0x88000000);
        float spY = h - h * 0.028f;
        for (int i = -3; i <= 3; i++) {
            canvas.drawCircle(w / 2f + i * w * 0.035f, spY, w * 0.008f, paint);
        }

        // Merek
        paint.setColor(0xCCFFFFFF);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(w * 0.038f);
        if (android.os.Build.VERSION.SDK_INT >= 21) paint.setLetterSpacing(0.35f);
        canvas.drawText("PHANTOM", w / 2f, h - h * 0.045f, paint);
        if (android.os.Build.VERSION.SDK_INT >= 21) paint.setLetterSpacing(0f);
    }

    private void drawScrew(Canvas canvas, float cx, float cy, float r) {
        paint.setShader(new LinearGradient(cx - r, cy - r, cx + r, cy + r,
                0xFFB0BEC5, 0xFF37474F, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.22f);
        paint.setColor(0xFF263238);
        canvas.drawCircle(cx, cy, r, paint);
        canvas.drawLine(cx - r * 0.65f, cy, cx + r * 0.65f, cy, paint);
        canvas.drawLine(cx, cy - r * 0.65f, cx, cy + r * 0.65f, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x88FFFFFF);
        canvas.drawCircle(cx - r * 0.35f, cy - r * 0.35f, r * 0.22f, paint);
    }
}
