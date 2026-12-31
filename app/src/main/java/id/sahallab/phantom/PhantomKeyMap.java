package id.sahallab.phantom;

/**
 * Satu sistem tombol MIDP untuk shell Phantom. Murni (tanpa Android)
 * supaya bisa di-unit-test di JVM.
 *
 * D-pad = 2/4/6/8, OK/fire = 5, softkey kiri/kanan = -6/-7,
 * numpad 0-9 * #. MENU emulator dan buka-tutup numpad adalah aksi
 * shell, bukan keycode game. Tidak ada duplikat: setiap keycode game
 * hanya dikirim dari satu tombol fisik shell.
 */
public final class PhantomKeyMap {
    public static final int UP = 0;
    public static final int LEFT = 1;
    public static final int RIGHT = 2;
    public static final int DOWN = 3;
    public static final int OK_FIRE = 4;
    public static final int SOFT_LEFT = 5;
    public static final int SOFT_RIGHT = 6;
    public static final int NUM_0 = 7;
    public static final int NUM_1 = 8;
    public static final int NUM_2 = 9;
    public static final int NUM_3 = 10;
    public static final int NUM_4 = 11;
    public static final int NUM_5 = 12;
    public static final int NUM_6 = 13;
    public static final int NUM_7 = 14;
    public static final int NUM_8 = 15;
    public static final int NUM_9 = 16;
    public static final int STAR = 17;
    public static final int POUND = 18;
    public static final int MENU_EMULATOR = 19;
    public static final int NUMPAD_TOGGLE = 20;
    // Tombol gambar referensi: START = jeda/lanjut, SELECT bawah =
    // tangkapan layar. Y/X/A/B mengirim diagonal 1/3/7/9.
    public static final int PAUSE = 21;
    public static final int SCREENSHOT = 22;
    public static final int ACTION_COUNT = 23;

    /** Aksi shell tidak mengirim keycode ke game. */
    public static final int NO_KEY = Integer.MIN_VALUE;

    // Keycode MIDP (javax.microedition.lcdui.Canvas).
    private static final int[] MIDP_KEY = new int[ACTION_COUNT];
    // Keycode Android untuk layar non-Canvas (List/Form), nilai KeyEvent.
    private static final int[] ANDROID_KEY = new int[ACTION_COUNT];
    private static final String[] LABEL = new String[ACTION_COUNT];

    static {
        // D-pad mengirim angka keypad, bukan KEY_UP/-1 dsb, supaya game
        // yang membaca keyPressed('2') dan getGameAction sama-sama jalan
        // (KeyMapper memetakan '2'->UP, '4'->LEFT, '5'->FIRE, '6'->RIGHT, '8'->DOWN).
        set(UP, '2', 19, "▲");        // KEYCODE_DPAD_UP
        set(LEFT, '4', 21, "◀");      // KEYCODE_DPAD_LEFT
        set(RIGHT, '6', 22, "▶");     // KEYCODE_DPAD_RIGHT
        set(DOWN, '8', 20, "▼");      // KEYCODE_DPAD_DOWN
        set(OK_FIRE, '5', 23, "OK");  // KEYCODE_DPAD_CENTER
        set(SOFT_LEFT, -6, NO_KEY, "");
        set(SOFT_RIGHT, -7, NO_KEY, "");
        for (int d = 0; d <= 9; d++) {
            int action = d == 0 ? NUM_0 : NUM_1 + d - 1;
            set(action, '0' + d, 7 + d, Integer.toString(d)); // KEYCODE_0..9 = 7..16
        }
        set(STAR, '*', 17, "*");      // KEYCODE_STAR
        set(POUND, '#', 18, "#");     // KEYCODE_POUND
        set(MENU_EMULATOR, NO_KEY, NO_KEY, "MENU");
        set(NUMPAD_TOGGLE, NO_KEY, NO_KEY, "123");
        set(PAUSE, NO_KEY, NO_KEY, "START");
        set(SCREENSHOT, NO_KEY, NO_KEY, "SELECT");
    }

    private static void set(int action, int midpKey, int androidKey, String label) {
        MIDP_KEY[action] = midpKey;
        ANDROID_KEY[action] = androidKey;
        LABEL[action] = label;
    }

    private PhantomKeyMap() {
    }

    public static int midpKeyCode(int action) {
        return MIDP_KEY[action];
    }

    public static int androidKeyCode(int action) {
        return ANDROID_KEY[action];
    }

    public static String label(int action) {
        return LABEL[action];
    }

    public static boolean isShellAction(int action) {
        return action == MENU_EMULATOR || action == NUMPAD_TOGGLE
                || action == PAUSE || action == SCREENSHOT;
    }

    public static boolean isSoftKey(int action) {
        return action == SOFT_LEFT || action == SOFT_RIGHT;
    }

    /** Lebar game 600px pada layar 720px = 83%. */
    public static int gameWidthPx(int screenWidthPx) {
        return Math.round(screenWidthPx * 600f / 720f);
    }

    /** Tinggi game fit-width: 240x320 di lebar 600 = 800px. */
    public static int gameHeightPx(int gameWidthPx, int virtualW, int virtualH) {
        return gameWidthPx * virtualH / virtualW;
    }
}
