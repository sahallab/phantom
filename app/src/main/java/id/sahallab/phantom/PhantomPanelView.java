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
 * Badan panel Phantom v0.4.1 digambar mengikuti rect adaptif:
 * bingkai memeluk aspek game, soket bayangan di bawah tiap tombol
 * aset, bayangan dalam lubang layar, aksen ungu hierarki (terang
 * hanya garis frame + LOMPAT), detail kecil baut/speaker/header.
 * Koordinat master 720x1600 diskala fit-center sama seperti aset.
 */
public class PhantomPanelView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public PhantomPanelView(Context c) { super(c); }
    public PhantomPanelView(Context c, AttributeSet a) { super(c, a); }

    @Override
    protected void onDraw(Canvas c) {
        int vw = 0, vh = 0;
        if (getParent() instanceof PhantomConsoleLayout) {
            PhantomConsoleLayout parent = (PhantomConsoleLayout) getParent();
            vw = parent.getVirtualW(); vh = parent.getVirtualH();
        }
        float s = PhantomLayout.scaleFor(getWidth(), getHeight());
        if (s <= 0) return;
        c.save();
        c.translate(PhantomLayout.offsetX(getWidth(), getHeight()),
                PhantomLayout.offsetY(getWidth(), getHeight()));
        c.scale(s, s);

        // Badan: gradasi charcoal, tepi terang tipis, sudut membulat.
        p.setShader(new LinearGradient(0, 0, 0, 1600,
                0xFF17141F, 0xFF07060B, Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(new RectF(14, 14, 706, 1586), 42, 42, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2);
        p.setColor(0xFF37304D);
        c.drawRoundRect(new RectF(14, 14, 706, 1586), 42, 42, p);
        p.setColor(0xFF211C31);
        c.drawRoundRect(new RectF(26, 26, 694, 1574), 34, 34, p);

        // Header rapi: titik logo, PHANTOM, chip JAVA.
        p.setStyle(Paint.Style.FILL); p.setColor(0xFF7C5CFF);
        c.drawCircle(72, 92, 17, p);
        p.setColor(0xFF0B0912);
        c.drawCircle(66, 92, 3.5f, p); c.drawCircle(78, 92, 3.5f, p);
        p.setColor(0xFFF2EFFF); p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.LEFT); p.setTextSize(44);
        p.setLetterSpacing(0.12f);
        c.drawText("PHANTOM", 108, 104, p);
        p.setLetterSpacing(0.32f); p.setTextSize(17); p.setColor(0xFF8E86AD);
        c.drawText("JAVA CONSOLE", 110, 134, p);
        p.setLetterSpacing(0.08f);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2);
        p.setColor(0xFF4A3E73);
        c.drawRoundRect(new RectF(566, 66, 668, 116), 25, 25, p);
        p.setStyle(Paint.Style.FILL); p.setColor(0xFFB9A8FF);
        p.setTextAlign(Paint.Align.CENTER); p.setTextSize(24);
        c.drawText("JAVA", 617, 100, p);
        p.setLetterSpacing(0f);

        // Bingkai layar memeluk game: kontur luar, garis aksen redup,
        // lubang hitam + bayangan dalam tepi atas/kiri.
        int[] sc = PhantomLayout.adaptiveRect(PhantomLayout.SCREEN, vw, vh);
        RectF frame = new RectF(sc[0] - 18, sc[1] - 18,
                sc[0] + sc[2] + 18, sc[1] + sc[3] + 18);
        p.setShader(new LinearGradient(0, frame.top, 0, frame.bottom,
                0xFF1D1930, 0xFF0A0812, Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(frame, 30, 30, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5f);
        p.setColor(0xFF5B46B8);
        c.drawRoundRect(frame, 30, 30, p);
        p.setColor(0xFF2A2444); p.setStrokeWidth(1.5f);
        c.drawRoundRect(new RectF(frame.left + 7, frame.top + 7,
                frame.right - 7, frame.bottom - 7), 24, 24, p);
        p.setStyle(Paint.Style.FILL); p.setColor(0xFF000000);
        c.drawRect(sc[0], sc[1], sc[0] + sc[2], sc[1] + sc[3], p);
        // Bayangan dalam: gradasi gelap di tepi dalam lubang.
        p.setShader(new LinearGradient(0, sc[1], 0, sc[1] + 26,
                0xCC000000, 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(sc[0], sc[1], sc[0] + sc[2], sc[1] + 26, p);
        p.setShader(new LinearGradient(sc[0], 0, sc[0] + 22, 0,
                0x99000000, 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(sc[0], sc[1], sc[0] + 22, sc[1] + sc[3], p);
        p.setShader(null);

        // Soket + bayangan jatuh di bawah tiap tombol aset.
        int[] buttons = {PhantomLayout.SOFT_LEFT, PhantomLayout.SOFT_RIGHT,
                PhantomLayout.DPAD_UP, PhantomLayout.DPAD_LEFT,
                PhantomLayout.DPAD_RIGHT, PhantomLayout.DPAD_DOWN,
                PhantomLayout.OK, PhantomLayout.LOMPAT,
                PhantomLayout.MENU, PhantomLayout.NUMPAD_123};
        for (int r : buttons) {
            int[] a = PhantomLayout.adaptiveRect(r, vw, vh);
            boolean round = r == PhantomLayout.OK || r == PhantomLayout.LOMPAT;
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF050408);
            p.setShadowLayer(16, 0, 9, 0xB3000000);
            RectF sock = new RectF(a[0] - 7, a[1] - 5,
                    a[0] + a[2] + 7, a[1] + a[3] + 9);
            if (round) c.drawOval(sock, p);
            else c.drawRoundRect(sock, 26, 26, p);
            p.clearShadowLayer();
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.5f);
            p.setColor(r == PhantomLayout.LOMPAT ? 0xFF6E52D6 : 0xFF2C2645);
            if (round) c.drawOval(sock, p);
            else c.drawRoundRect(sock, 26, 26, p);
        }

        // Lingkaran dudukan D-pad mengikuti posisi adaptif.
        int[] dl = PhantomLayout.adaptiveRect(PhantomLayout.DPAD_LEFT, vw, vh);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2);
        p.setColor(0xFF2A2444);
        c.drawCircle(195, dl[1] + 55, 178, p);
        p.setColor(0xFF1B172C);
        c.drawCircle(195, dl[1] + 55, 166, p);

        // Detail kecil: baut sudut, speaker titik, kaki teks.
        screw(c, 52, 52); screw(c, 668, 52);
        screw(c, 52, 1548); screw(c, 668, 1548);
        int[] menu = PhantomLayout.adaptiveRect(PhantomLayout.MENU, vw, vh);
        p.setStyle(Paint.Style.FILL); p.setColor(0xFF3A3358);
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 2; j++)
                c.drawCircle(318 + i * 17, menu[1] - 52 + j * 16, 3, p);
        p.setColor(0xFF6F6794); p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(17); p.setLetterSpacing(0.3f); p.setFakeBoldText(false);
        c.drawText("PHANTOM JAVA CONSOLE", 360, 1546, p);
        p.setLetterSpacing(0f);
        c.restore();
    }

    private void screw(Canvas c, float x, float y) {
        p.setStyle(Paint.Style.FILL); p.setColor(0xFF241F38);
        c.drawCircle(x, y, 13, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2);
        p.setColor(0xFF453C66); c.drawCircle(x, y, 13, p);
        p.setColor(0xFF120F1E); p.setStrokeWidth(3);
        c.drawLine(x - 7, y + 4, x + 7, y - 4, p);
    }
}
