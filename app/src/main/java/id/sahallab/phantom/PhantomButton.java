package id.sahallab.phantom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

/**
 * Tombol shell Phantom digambar code: badan ungu-biru glossy, rim,
 * highlight atas, label teks terpisah (bisa berubah untuk softkey).
 * Bentuk: 0 = pill, 1 = lingkaran, 2 = rounded-rect.
 */
public class PhantomButton extends View {
    public interface Listener {
        void onPhantomPress(int action);
        void onPhantomRelease(int action);
    }

    public static final int SHAPE_PILL = 0;
    public static final int SHAPE_CIRCLE = 1;
    public static final int SHAPE_RECT = 2;
    /** Area tap transparan di atas tombol gambar referensi. */
    public static final int SHAPE_TAP = 3;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private int action = -1;
    private int shape = SHAPE_PILL;
    private String label = "";
    private String subLabel = "";
    private boolean pressed;
    private boolean accent;
    private Listener listener;
    private static Bitmap bmpRound, bmpPill, bmpDpad;

    public PhantomButton(Context context) {
        super(context);
        init();
    }

    public PhantomButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(false);
    }

    public void setup(int action, int shape, String label, String subLabel,
                      boolean accent, Listener listener) {
        this.action = action;
        this.shape = shape;
        this.label = label == null ? "" : label;
        this.subLabel = subLabel == null ? "" : subLabel;
        this.accent = accent;
        this.listener = listener;
        setContentDescription(label);
        invalidate();
    }

    public void setLabel(String label) {
        this.label = label == null ? "" : label;
        setContentDescription(this.label);
        invalidate();
    }

    public int getAction() {
        return action;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pressed = true;
                invalidate();
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (listener != null) listener.onPhantomPress(action);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (pressed) {
                    pressed = false;
                    invalidate();
                    if (listener != null) listener.onPhantomRelease(action);
                }
                return true;
            default:
                return true;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float inset = Math.min(w, h) * 0.04f;
        float dy = pressed ? h * 0.03f : 0f;
        rect.set(inset, inset + dy, w - inset, h - inset + dy);
        float radius = shape == SHAPE_CIRCLE ? Math.min(w, h) / 2f
                : shape == SHAPE_PILL ? rect.height() / 2f
                : Math.min(w, h) * 0.22f;

        // Badan tombol realistis dari aset gambar (tanpa label di gambar).
        if (shape == SHAPE_TAP) {
            // Tombol gambar yang terlihat; tekan = highlight + ring ungu.
            if (pressed) {
                paint.setShader(null);
                paint.setColor(0x44FFFFFF);
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(2f, h * 0.03f));
                paint.setColor(0xFF8B7CFF);
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            return;
        }
        Bitmap bmp = shape == SHAPE_CIRCLE ? bmpRound
                : shape == SHAPE_PILL ? bmpPill : bmpDpad;
        if (bmp == null) {
            int res = shape == SHAPE_CIRCLE ? R.drawable.phantom_button_round
                    : shape == SHAPE_PILL ? R.drawable.phantom_button_pill
                    : R.drawable.phantom_button_dpad;
            bmp = BitmapFactory.decodeResource(getResources(), res);
            if (shape == SHAPE_CIRCLE) bmpRound = bmp;
            else if (shape == SHAPE_PILL) bmpPill = bmp;
            else bmpDpad = bmp;
        }
        paint.setShader(null);
        paint.setColor(Color.WHITE);
        if (bmp != null) {
            canvas.drawBitmap(bmp, null, rect, paint);
        }
        if (pressed) {
            paint.setColor(0x55000000);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }

        // Label
        if (!label.isEmpty()) {
            float textSize = Math.min(h * (subLabel.isEmpty() ? 0.36f : 0.34f),
                    w * 0.5f);
            paint.setColor(Color.WHITE);
            paint.setFakeBoldText(true);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(textSize);
            // Kecilkan bila label panjang (softkey dinamis)
            float maxW = rect.width() * 0.88f;
            float measured = paint.measureText(label);
            if (measured > maxW && measured > 0) {
                paint.setTextSize(textSize * maxW / measured);
            }
            Paint.FontMetrics fm = paint.getFontMetrics();
            float cy = rect.centerY() - (subLabel.isEmpty() ? 0 : h * 0.08f);
            canvas.drawText(label, rect.centerX(),
                    cy - (fm.ascent + fm.descent) / 2f, paint);
            if (!subLabel.isEmpty()) {
                paint.setFakeBoldText(false);
                paint.setColor(0xCCBBDEFB);
                paint.setTextSize(h * 0.2f);
                Paint.FontMetrics fm2 = paint.getFontMetrics();
                canvas.drawText(subLabel, rect.centerX(),
                        rect.centerY() + h * 0.22f - (fm2.ascent + fm2.descent) / 2f,
                        paint);
            }
        }
    }

    private static int darken(int color) {
        int r = (int) (Color.red(color) * 0.72f);
        int g = (int) (Color.green(color) * 0.72f);
        int b = (int) (Color.blue(color) * 0.72f);
        return Color.rgb(r, g, b);
    }
}
