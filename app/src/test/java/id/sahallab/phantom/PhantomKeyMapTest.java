package id.sahallab.phantom;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class PhantomKeyMapTest {
    @Test
    public void dpadSendsMidpDirectionKeys() {
        assertEquals(-1, PhantomKeyMap.midpKeyCode(PhantomKeyMap.UP));
        assertEquals(-2, PhantomKeyMap.midpKeyCode(PhantomKeyMap.DOWN));
        assertEquals(-3, PhantomKeyMap.midpKeyCode(PhantomKeyMap.LEFT));
        assertEquals(-4, PhantomKeyMap.midpKeyCode(PhantomKeyMap.RIGHT));
    }

    @Test
    public void okAndLompatAreBothFire() {
        assertEquals(-5, PhantomKeyMap.midpKeyCode(PhantomKeyMap.OK_FIRE));
        assertEquals(-5, PhantomKeyMap.midpKeyCode(PhantomKeyMap.LOMPAT_FIRE));
    }

    @Test
    public void softKeysAreMidpSoftKeys() {
        assertEquals(-6, PhantomKeyMap.midpKeyCode(PhantomKeyMap.SOFT_LEFT));
        assertEquals(-7, PhantomKeyMap.midpKeyCode(PhantomKeyMap.SOFT_RIGHT));
    }

    @Test
    public void softLabelsFollowGameWithConsoleDefaults() {
        assertEquals("CONTINUE",
                PhantomKeyMap.softLabel(PhantomKeyMap.SOFT_LEFT, null));
        assertEquals("BACK",
                PhantomKeyMap.softLabel(PhantomKeyMap.SOFT_RIGHT, ""));
        assertEquals("Play",
                PhantomKeyMap.softLabel(PhantomKeyMap.SOFT_LEFT, "Play"));
        assertEquals("Exit",
                PhantomKeyMap.softLabel(PhantomKeyMap.SOFT_RIGHT, " Exit "));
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
    public void noDuplicateGameKeyCodesExceptOkLompatFire() {
        Set<Integer> seen = new HashSet<>();
        for (int a = 0; a < PhantomKeyMap.ACTION_COUNT; a++) {
            if (PhantomKeyMap.isShellAction(a)) continue;
            if (a == PhantomKeyMap.LOMPAT_FIRE) continue; // pasangan OK -5
            int key = PhantomKeyMap.midpKeyCode(a);
            assertTrue("duplikat keycode " + key, seen.add(key));
        }
    }

    @Test
    public void menuAndNumpadToggleAreShellOnly() {
        assertTrue(PhantomKeyMap.isShellAction(PhantomKeyMap.MENU_EMULATOR));
        assertTrue(PhantomKeyMap.isShellAction(PhantomKeyMap.NUMPAD_TOGGLE));
        assertEquals(PhantomKeyMap.NO_KEY,
                PhantomKeyMap.midpKeyCode(PhantomKeyMap.MENU_EMULATOR));
        assertEquals(PhantomKeyMap.NO_KEY,
                PhantomKeyMap.midpKeyCode(PhantomKeyMap.NUMPAD_TOGGLE));
        assertFalse(PhantomKeyMap.isShellAction(PhantomKeyMap.OK_FIRE));
        assertFalse(PhantomKeyMap.isShellAction(PhantomKeyMap.LOMPAT_FIRE));
    }

    @Test
    public void androidKeysForListScreens() {
        assertEquals(19, PhantomKeyMap.androidKeyCode(PhantomKeyMap.UP));
        assertEquals(20, PhantomKeyMap.androidKeyCode(PhantomKeyMap.DOWN));
        assertEquals(21, PhantomKeyMap.androidKeyCode(PhantomKeyMap.LEFT));
        assertEquals(22, PhantomKeyMap.androidKeyCode(PhantomKeyMap.RIGHT));
        assertEquals(23, PhantomKeyMap.androidKeyCode(PhantomKeyMap.OK_FIRE));
    }
}
