package id.sahallab.phantom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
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

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private int action = -1;
    private int shape = SHAPE_PILL;
    private String label = "";
    private String subLabel = "";
    private boolean pressed;
    private boolean accent;
    private Listener listener;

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

        // Bayangan bawah
        paint.setShader(null);
        paint.setColor(0x55000000);
        canvas.drawRoundRect(rect.left, rect.top + h * 0.05f, rect.right,
                rect.bottom + h * 0.05f, radius, radius, paint);

        // Badan glossy ungu-biru
        int top = accent ? 0xFF7C4DFF : 0xFF5E35B1;
        int mid = accent ? 0xFF536DFE : 0xFF3949AB;
        int bottom = accent ? 0xFF2979FF : 0xFF1A237E;
        if (pressed) {
            top = darken(top); mid = darken(mid); bottom = darken(bottom);
        }
        paint.setShader(new LinearGradient(0, rect.top, 0, rect.bottom,
                new int[]{top, mid, bottom}, new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(null);

        // Rim terang
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.5f, h * 0.02f));
        paint.setColor(0x66FFFFFF);
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);

        // Highlight glossy atas (hanya di tombol, bukan di atas game)
        paint.setColor(0x38FFFFFF);
        RectF hi = new RectF(rect.left + rect.width() * 0.08f,
                rect.top + rect.height() * 0.06f,
                rect.right - rect.width() * 0.08f,
                rect.top + rect.height() * 0.42f);
        canvas.drawRoundRect(hi, radius * 0.8f, radius * 0.8f, paint);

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
