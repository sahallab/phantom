package id.sahallab.phantom;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

/**
 * Panel konsol Phantom: menempatkan tiap aset/view di rect master
 * 720x1600 (PhantomLayout, dari manifest.json) diskala fit-center ke
 * layar. Body panel di bawah, surface game tepat di lubang layar,
 * LCD di lubangnya, dan tiap tombol aset di posisinya sendiri.
 * Sisa ruang di tepi layar adalah latar hitam root.
 */
public class PhantomConsoleLayout extends FrameLayout {
    private int virtualW, virtualH;
    public void setVirtualSize(int w, int h) {
        if (w == virtualW && h == virtualH) return;
        virtualW = w; virtualH = h; requestLayout(); invalidate();
    }
    public int getVirtualW() { return virtualW; }
    public int getVirtualH() { return virtualH; }
    public PhantomConsoleLayout(Context context) {
        super(context);
        init();
    }

    public PhantomConsoleLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setBackgroundColor(0xFF000000);
        setMotionEventSplittingEnabled(true);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        setMeasuredDimension(w, h);
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            int rect = rectFor(child.getId());
            if (rect < 0) {
                child.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                continue;
            }
            int[] r = PhantomLayout.scaledAdaptiveRect(rect, w, h, virtualW, virtualH);
            child.measure(
                    MeasureSpec.makeMeasureSpec(Math.max(0, r[2] - r[0]),
                            MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0, r[3] - r[1]),
                            MeasureSpec.EXACTLY));
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l;
        int h = b - t;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int rect = rectFor(child.getId());
            if (rect < 0) {
                // Toolbar tersembunyi dan sejenisnya: nol di pojok.
                child.layout(0, 0, 0, 0);
                continue;
            }
            int[] s = PhantomLayout.scaledAdaptiveRect(rect, w, h, virtualW, virtualH);
            child.layout(s[0], s[1], s[2], s[3]);
        }
    }

    private static int rectFor(int id) {
        if (id == R.id.phantom_body_panel) return PhantomLayout.BODY;
        if (id == R.id.displayable_container) return PhantomLayout.SCREEN;
        if (id == R.id.overlay_view) return PhantomLayout.SCREEN;
        if (id == R.id.phantom_screen_frame) return PhantomLayout.SCREEN;
        if (id == R.id.phantom_lcd) return PhantomLayout.LCD;
        if (id == R.id.btn_soft_left) return PhantomLayout.SOFT_LEFT;
        if (id == R.id.btn_soft_right) return PhantomLayout.SOFT_RIGHT;
        if (id == R.id.btn_dpad_up) return PhantomLayout.DPAD_UP;
        if (id == R.id.btn_dpad_left) return PhantomLayout.DPAD_LEFT;
        if (id == R.id.btn_dpad_right) return PhantomLayout.DPAD_RIGHT;
        if (id == R.id.btn_dpad_down) return PhantomLayout.DPAD_DOWN;
        if (id == R.id.btn_ok) return PhantomLayout.OK;
        if (id == R.id.btn_lompat) return PhantomLayout.LOMPAT;
        if (id == R.id.btn_menu) return PhantomLayout.MENU;
        if (id == R.id.btn_numpad_toggle) return PhantomLayout.NUMPAD_123;
        if (id == R.id.numpad_panel) return PhantomLayout.NUMPAD_PANEL;
        return -1;
    }
}
