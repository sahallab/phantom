package id.sahallab.phantom;

/**
 * Koordinat master konsol Phantom 720x1600 panel adaptif v0.4.1
 * (layout-lebar/assets-lebar/manifest.json, rect terkunci
 * manifest-layout-rapi.json).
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
            {0, 0, 720, 1600},       // body_panel, soket+lubang layar/LCD
            {40, 170, 640, 640},     // screen, lubang game persegi lebar
            {40, 830, 640, 56},      // lcd strip
            {36, 1400, 196, 76},     // softkey_left  (-6, label dinamis)
            {252, 1400, 166, 76},    // softkey_right (-7, label dinamis)
            {140, 960, 110, 110},    // dpad_up    (-1)
            {50, 1050, 110, 110},    // dpad_left  (-3)
            {230, 1050, 110, 110},   // dpad_right (-4)
            {140, 1140, 110, 110},   // dpad_down  (-2)
            {500, 892, 120, 120},    // ok     (-5 fire, di atas LOMPAT)
            {470, 1015, 180, 180},   // lompat (-1 atas, center y=1105)
            {438, 1400, 150, 76},    // menu   (emulator_menu)
            {608, 1400, 76, 76},     // 123    (numpad_toggle)
            {60, 920, 600, 440},     // panel numpad overlay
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
     * Ukuran tampil game {lebar, tinggi} di lubang layar 640x640
     * master, aspek utuh, tidak pernah melebihi lubang. Skala integer
     * bila muat minimal 2x: Bounce 128x128 -> 640x640 persis 5x,
     * 240x320 -> 480x640 (2x), 176x208 -> 528x624 (3x), piksel tajam
     * nearest tanpa shimmer. Di bawah 2x fit biasa supaya game besar
     * tidak menyusut separuh. Sisa lubang latar hitam, game di tengah.
     * Canvas.updateSize menerapkan aturan yang sama pada piksel
     * perangkat (lubang diskala panel), jadi di HP lebih besar Bounce
     * tetap kelipatan integer 128.
     */
    public static int[] gameFitSize(int virtualW, int virtualH) {
        int holeW = width(SCREEN);
        int holeH = height(SCREEN);
        if (virtualW <= 0 || virtualH <= 0) return new int[]{holeW, holeH};
        int k = Math.min(holeW / virtualW, holeH / virtualH);
        if (k >= 2) return new int[]{virtualW * k, virtualH * k};
        float s = Math.min(holeW / (float) virtualW, holeH / (float) virtualH);
        return new int[]{
                Math.max(1, Math.round(virtualW * s)),
                Math.max(1, Math.round(virtualH * s))};
    }

    /** Rect adaptif master: frame memeluk aspek game. Lebar/tinggi game
     *  maks 640 (gameFitSize integer bila bisa), screen di tengah
     *  horizontal, selisih tinggi dibagi dua: screen turun separuh,
     *  LCD+kontrol naik separuh, jadi tidak ada margin hitam gede dan
     *  deck tidak menempel bawah. Bounce 640x640 tidak berubah,
     *  Asphalt 640x360 screen y=310 LCD y=690, 240x320 game 480x640
     *  screen x=120. */
    public static int[] adaptiveRect(int rect, int virtualW, int virtualH) {
        int[] g = gameFitSize(virtualW, virtualH);
        int dy = (height(SCREEN) - g[1]) / 2;
        if (rect == SCREEN) {
            return new int[]{(MASTER_W - g[0]) / 2, y(SCREEN) + dy, g[0], g[1]};
        }
        if (rect == LCD) {
            return new int[]{(MASTER_W - g[0]) / 2, y(LCD) - dy, g[0], height(LCD)};
        }
        if (rect == BODY) return new int[]{0, 0, MASTER_W, MASTER_H};
        return new int[]{x(rect), y(rect) - dy, width(rect), height(rect)};
    }

    public static int[] scaledAdaptiveRect(int rect, int screenW, int screenH,
                                           int virtualW, int virtualH) {
        int[] a = adaptiveRect(rect, virtualW, virtualH);
        float s = scaleFor(screenW, screenH);
        int ox = offsetX(screenW, screenH), oy = offsetY(screenW, screenH);
        return new int[]{ox + Math.round(a[0] * s), oy + Math.round(a[1] * s),
                ox + Math.round((a[0] + a[2]) * s),
                oy + Math.round((a[1] + a[3]) * s)};
    }
}
