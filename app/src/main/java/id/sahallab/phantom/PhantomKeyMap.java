package id.sahallab.phantom;

/**
 * Satu sistem tombol MIDP untuk shell Phantom v0.3.0. Murni (tanpa
 * Android) supaya bisa di-unit-test di JVM.
 *
 * D-pad = KEY_UP/DOWN/LEFT/RIGHT (-1/-2/-3/-4), OK dan LOMPAT sama-sama
 * fire (-5, beda peran UI: OK konfirmasi, LOMPAT aksi), softkey
 * kiri/kanan = -6/-7 berlabel perintah game, numpad 0-9 * #.
 * MENU emulator dan buka-tutup numpad (123) adalah aksi shell, bukan
 * keycode game. Tidak ada Y/X/A/B, START, atau SELECT duplikat.
 */
public final class PhantomKeyMap {
    public static final int UP = 0;
    public static final int LEFT = 1;
    public static final int RIGHT = 2;
    public static final int DOWN = 3;
    public static final int OK_FIRE = 4;
    /** Tombol LOMPAT: keycode sama dengan OK (-5 fire). */
    public static final int LOMPAT_FIRE = 5;
    public static final int SOFT_LEFT = 6;
    public static final int SOFT_RIGHT = 7;
    public static final int NUM_0 = 8;
    public static final int NUM_1 = 9;
    public static final int NUM_2 = 10;
    public static final int NUM_3 = 11;
    public static final int NUM_4 = 12;
    public static final int NUM_5 = 13;
    public static final int NUM_6 = 14;
    public static final int NUM_7 = 15;
    public static final int NUM_8 = 16;
    public static final int NUM_9 = 17;
    public static final int STAR = 18;
    public static final int POUND = 19;
    public static final int MENU_EMULATOR = 20;
    public static final int NUMPAD_TOGGLE = 21;
    public static final int ACTION_COUNT = 22;

    /** Aksi shell tidak mengirim keycode ke game. */
    public static final int NO_KEY = Integer.MIN_VALUE;

    // Keycode MIDP (javax.microedition.lcdui.Canvas KEY_*).
    private static final int[] MIDP_KEY = new int[ACTION_COUNT];
    // Keycode Android untuk layar non-Canvas (List/Form), nilai KeyEvent.
    private static final int[] ANDROID_KEY = new int[ACTION_COUNT];
    private static final String[] LABEL = new String[ACTION_COUNT];

    static {
        set(UP, -1, 19, "");           // KEY_UP,    KEYCODE_DPAD_UP
        set(DOWN, -2, 20, "");         // KEY_DOWN,  KEYCODE_DPAD_DOWN
        set(LEFT, -3, 21, "");         // KEY_LEFT,  KEYCODE_DPAD_LEFT
        set(RIGHT, -4, 22, "");        // KEY_RIGHT, KEYCODE_DPAD_RIGHT
        set(OK_FIRE, -5, 23, "");      // KEY_FIRE,  KEYCODE_DPAD_CENTER
        set(LOMPAT_FIRE, -5, 23, "");  // KEY_FIRE juga
        set(SOFT_LEFT, -6, NO_KEY, "CONTINUE");
        set(SOFT_RIGHT, -7, NO_KEY, "BACK");
        for (int d = 0; d <= 9; d++) {
            int action = d == 0 ? NUM_0 : NUM_1 + d - 1;
            set(action, '0' + d, 7 + d, Integer.toString(d)); // KEYCODE_0..9 = 7..16
        }
        set(STAR, '*', 17, "*");       // KEYCODE_STAR
        set(POUND, '#', 18, "#");      // KEYCODE_POUND
        set(MENU_EMULATOR, NO_KEY, NO_KEY, "MENU");
        set(NUMPAD_TOGGLE, NO_KEY, NO_KEY, "123");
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
        return action == MENU_EMULATOR || action == NUMPAD_TOGGLE;
    }

    public static boolean isSoftKey(int action) {
        return action == SOFT_LEFT || action == SOFT_RIGHT;
    }

    /**
     * Label softkey yang tampil di aset kosong: perintah game yang
     * aktif menang; bila game tidak memberi label, bawaan konsol
     * CONTINUE (kiri) / BACK (kanan).
     */
    public static String softLabel(int action, String gameLabel) {
        if (gameLabel != null && !gameLabel.trim().isEmpty()) {
            return gameLabel.trim();
        }
        return LABEL[action];
    }
}
