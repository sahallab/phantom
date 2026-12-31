package id.sahallab.phantom;

/**
 * Koordinat master konsol Phantom 720x1600 (assets-clean/manifest.json).
 * Murni tanpa Android supaya bisa di-unit-test di JVM.
 *
 * Seluruh panel diskala fit-center ke layar perangkat: skala =
 * min(lebarLayar/720, tinggiLayar/1600), sisa ruang jadi latar hitam
 * di tepi. Setiap aset tombol adalah view-nya sendiri di rect ini;
 * tidak ada gambar konsol utuh dengan area tap transparan di atasnya.
 */
public final class PhantomLayout {
    public static final int MASTER_W = 720;
    public static final int MASTER_H = 1600;

    // Indeks rect, urutan sama dengan manifest.json.
    public static final int BODY = 0;
    public static final int SCREEN = 1;
    public static final int LCD = 2;
    public static final int SOFT_LEFT = 3;
    public static final int SOFT_RIGHT = 4;
    public static final int DPAD_UP = 5;
    public static final int DPAD_LEFT = 6;
    public static final int DPAD_RIGHT = 7;
    public static final int DPAD_DOWN = 8;
    public static final int OK = 9;
    public static final int LOMPAT = 10;
    public static final int MENU = 11;
    public static final int NUMPAD_123 = 12;
    /** Panel numpad overlay (bukan aset manifest): di atas deck bawah,
     *  MENU/123 di bawahnya tetap terlihat untuk menutup. */
    public static final int NUMPAD_PANEL = 13;
    public static final int RECT_COUNT = 14;

    // {x, y, width, height} dalam piksel master 720x1600.
    private static final int[][] RECT = {
            {0, 0, 720, 1600},       // body_panel, lubang layar+LCD
            {117, 54, 503, 538},     // screen, lubang game
            {206, 720, 318, 165},    // lcd
            {208, 902, 151, 67},     // softkey_left  (-6, label dinamis)
            {383, 902, 137, 67},     // softkey_right (-7, label dinamis)
            {123, 1079, 78, 83},     // dpad_up    (-1)
            {57, 1158, 74, 84},      // dpad_left  (-3)
            {193, 1158, 75, 84},     // dpad_right (-4)
            {123, 1239, 78, 82},     // dpad_down  (-2)
            {439, 1202, 142, 165},   // ok     (-5 fire/confirm)
            {540, 1340, 136, 155},   // lompat (-5 fire)
            {170, 1458, 115, 76},    // menu   (emulator_menu)
            {376, 1458, 110, 77},    // 123    (numpad_toggle)
            {72, 1012, 576, 424},    // panel numpad overlay
    };

    private PhantomLayout() {
    }

    public static int x(int rect) {
        return RECT[rect][0];
    }

    public static int y(int rect) {
        return RECT[rect][1];
    }

    public static int width(int rect) {
        return RECT[rect][2];
    }

    public static int height(int rect) {
        return RECT[rect][3];
    }

    /** Skala fit-center panel master ke layar perangkat. */
    public static float scaleFor(int screenW, int screenH) {
        if (screenW <= 0 || screenH <= 0) return 0f;
        return Math.min(screenW / (float) MASTER_W,
                screenH / (float) MASTER_H);
    }

    public static int offsetX(int screenW, int screenH) {
        return Math.round((screenW - MASTER_W * scaleFor(screenW, screenH)) / 2f);
    }

    public static int offsetY(int screenW, int screenH) {
        return Math.round((screenH - MASTER_H * scaleFor(screenW, screenH)) / 2f);
    }

    /**
     * Rect aset dalam piksel perangkat: {left, top, right, bottom}.
     * Tepi dihitung dari koordinat master yang diskala (bukan lebar
     * dibulatkan terpisah) supaya aset tetangga tidak bergeser.
     */
    public static int[] scaledRect(int rect, int screenW, int screenH) {
        float s = scaleFor(screenW, screenH);
        int ox = offsetX(screenW, screenH);
        int oy = offsetY(screenW, screenH);
        int left = ox + Math.round(x(rect) * s);
        int top = oy + Math.round(y(rect) * s);
        int right = ox + Math.round((x(rect) + width(rect)) * s);
        int bottom = oy + Math.round((y(rect) + height(rect)) * s);
        return new int[]{left, top, right, bottom};
    }

    /**
     * Ukuran tampil game {lebar, tinggi} fit di lubang layar
     * (503x538 master), aspek utuh, tidak pernah melebihi lubang.
     * Bounce 128x128 -> 503x503 penuh selebar lubang; game portrait
     * 240x320 -> 403x538 setinggi lubang. Sisa lubang latar hitam,
     * game di tengah (Canvas gravity center di dalam surface lubang).
     */
    public static int[] gameFitSize(int virtualW, int virtualH) {
        int holeW = width(SCREEN);
        int holeH = height(SCREEN);
        if (virtualW <= 0 || virtualH <= 0) return new int[]{holeW, holeH};
        float s = Math.min(holeW / (float) virtualW, holeH / (float) virtualH);
        return new int[]{
                Math.max(1, Math.round(virtualW * s)),
                Math.max(1, Math.round(virtualH * s))};
    }
}
