package id.sahallab.phantom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.widget.ImageView;

/**
 * Tombol konsol Phantom: aset gambar tombol itu sendiri yang ditekan.
 * View ini ImageView berisi aset tombol (dpad/OK/LOMPAT/softkey/MENU/
 * 123/numpad), sentuhan diterima asetnya, dan animasi tekan menggerakkan
 * asetnya (scale mengecil + turun sedikit + lebih terang). Bukan Android
 * Button, bukan kotak transparan di atas gambar utuh.
 *
 * Label dinamis (softkey CONTINUE/BACK, angka numpad) dilukis di atas
 * aset kosong di view yang sama, jadi ikut bergerak saat ditekan.
 * Multi-touch: tiap aset view sendiri dan root splitMotionEvents,
 * jadi D-pad + LOMPAT bisa ditekan bersamaan.
 */
public class PhantomAssetButton extends ImageView {
    public interface Listener {
        void onPhantomPress(int action);
        void onPhantomRelease(int action);
    }

    private static final ColorMatrixColorFilter PRESSED_FILTER;
    static {
        ColorMatrix m = new ColorMatrix();
        m.setScale(1.35f, 1.35f, 1.45f, 1f);
        PRESSED_FILTER = new ColorMatrixColorFilter(m);
    }

    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int action = -1;
    private String label = "";
    private boolean pressed;
    private Listener listener;

    public PhantomAssetButton(Context context) {
        super(context);
        init();
    }

    public PhantomAssetButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setScaleType(ScaleType.FIT_XY);
        setClickable(true);
        setFocusable(false);
        labelPaint.setColor(Color.WHITE);
        labelPaint.setFakeBoldText(true);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setShadowLayer(4f, 0f, 2f, 0xCC000000);
        labelPaint.setLetterSpacing(0.06f);
    }

    public void setup(int action, String label, String contentDescription,
                      Listener listener) {
        this.action = action;
        this.label = label == null ? "" : label;
        this.listener = listener;
        setContentDescription(contentDescription);
        invalidate();
    }

    public void setLabel(String label) {
        this.label = label == null ? "" : label;
        invalidate();
    }

    public int getAction() {
        return action;
    }

    public boolean isAssetPressed() {
        return pressed;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (!pressed) {
                    pressed = true;
                    showPressed(true);
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    if (listener != null && action >= 0) {
                        listener.onPhantomPress(action);
                    }
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (pressed && (event.getX() < -getWidth() * 0.25f
                        || event.getX() > getWidth() * 1.25f
                        || event.getY() < -getHeight() * 0.25f
                        || event.getY() > getHeight() * 1.25f)) {
                    release();
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                release();
                performClick();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void release() {
        if (!pressed) return;
        pressed = false;
        showPressed(false);
        if (listener != null && action >= 0) {
            listener.onPhantomRelease(action);
        }
    }

    /** Animasi tekan pada asetnya sendiri. */
    private void showPressed(boolean down) {
        setColorFilter(down ? PRESSED_FILTER : null);
        animate().cancel();
        animate()
                .scaleX(down ? 0.93f : 1f)
                .scaleY(down ? 0.93f : 1f)
                .translationY(down ? getHeight() * 0.045f : 0f)
                .setDuration(down ? 55 : 90)
                .start();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (pressed) {
            pressed = false;
            if (listener != null && action >= 0) {
                listener.onPhantomRelease(action);
            }
        }
        animate().cancel();
        setScaleX(1f);
        setScaleY(1f);
        setTranslationY(0f);
        setColorFilter(null);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (label.isEmpty()) return;
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float textSize = h * 0.34f;
        labelPaint.setTextSize(textSize);
        float maxW = w * 0.86f;
        float measured = labelPaint.measureText(label);
        if (measured > maxW && measured > 0) {
            labelPaint.setTextSize(textSize * maxW / measured);
        }
        Paint.FontMetrics fm = labelPaint.getFontMetrics();
        canvas.drawText(label, w / 2f,
                h / 2f - (fm.ascent + fm.descent) / 2f, labelPaint);
    }
}
