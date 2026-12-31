package id.sahallab.phantom;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class PhantomKeyMapTest {
    @Test
    public void dpadSendsKeypadDigits() {
        assertEquals('2', PhantomKeyMap.midpKeyCode(PhantomKeyMap.UP));
        assertEquals('4', PhantomKeyMap.midpKeyCode(PhantomKeyMap.LEFT));
        assertEquals('6', PhantomKeyMap.midpKeyCode(PhantomKeyMap.RIGHT));
        assertEquals('8', PhantomKeyMap.midpKeyCode(PhantomKeyMap.DOWN));
    }

    @Test
    public void okIsFire5() {
        assertEquals('5', PhantomKeyMap.midpKeyCode(PhantomKeyMap.OK_FIRE));
    }

    @Test
    public void softKeysAreMidpSoftKeys() {
        assertEquals(-6, PhantomKeyMap.midpKeyCode(PhantomKeyMap.SOFT_LEFT));
        assertEquals(-7, PhantomKeyMap.midpKeyCode(PhantomKeyMap.SOFT_RIGHT));
    }

    @Test
    public void numpadComplete() {
        assertEquals('0', PhantomKeyMap.midpKeyCode(PhantomKeyMap.NUM_0));
        for (int d = 1; d <= 9; d++) {
            assertEquals('0' + d,
                    PhantomKeyMap.midpKeyCode(PhantomKeyMap.NUM_1 + d - 1));
        }
        assertEquals('*', PhantomKeyMap.midpKeyCode(PhantomKeyMap.STAR));
        assertEquals('#', PhantomKeyMap.midpKeyCode(PhantomKeyMap.POUND));
    }

    @Test
    public void noDuplicateGameKeyCodes() {
        Set<Integer> seen = new HashSet<>();
        for (int a = 0; a < PhantomKeyMap.ACTION_COUNT; a++) {
            if (PhantomKeyMap.isShellAction(a)) continue;
            int key = PhantomKeyMap.midpKeyCode(a);
            // D-pad/OK memang berbagi digit dengan numpad (2/4/5/6/8):
            // itu satu keycode MIDP yang sama, bukan fungsi duplikat.
            // Yang dilarang: dua aksi berbeda fungsi mengirim key sama
            // di luar pasangan dpad-numpad itu.
            if (a >= PhantomKeyMap.NUM_0 && a <= PhantomKeyMap.NUM_9) continue;
            assertTrue("duplikat keycode " + key, seen.add(key));
        }
    }

    @Test
    public void menuAndNumpadToggleAreShellOnly() {
        assertTrue(PhantomKeyMap.isShellAction(PhantomKeyMap.MENU_EMULATOR));
        assertTrue(PhantomKeyMap.isShellAction(PhantomKeyMap.NUMPAD_TOGGLE));
        assertEquals(PhantomKeyMap.NO_KEY,
                PhantomKeyMap.midpKeyCode(PhantomKeyMap.MENU_EMULATOR));
        assertFalse(PhantomKeyMap.isShellAction(PhantomKeyMap.OK_FIRE));
    }

    @Test
    public void gameWidthIs600On720() {
        assertEquals(600, PhantomKeyMap.gameWidthPx(720));
        assertEquals(900, PhantomKeyMap.gameWidthPx(1080));
        // Bounce 240x320 fit-width 640 -> tinggi 853, aspek utuh.
        assertEquals(800, PhantomKeyMap.gameHeightPx(600, 240, 320));
        assertEquals(600, PhantomKeyMap.gameHeightPx(600, 128, 128));
    }

    @Test
    public void androidKeysForListScreens() {
        assertEquals(19, PhantomKeyMap.androidKeyCode(PhantomKeyMap.UP));
        assertEquals(20, PhantomKeyMap.androidKeyCode(PhantomKeyMap.DOWN));
        assertEquals(23, PhantomKeyMap.androidKeyCode(PhantomKeyMap.OK_FIRE));
    }
}
