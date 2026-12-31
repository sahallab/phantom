package id.sahallab.phantom;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PhantomLayoutTest {
    @Test
    public void manifestRectsMatchMaster720x1600() {
        // Layout layar lebar v0.4.0 terkunci manifest-layout-rapi.json.
        assertArrayEquals(new int[]{40, 170, 640, 640}, rect(PhantomLayout.SCREEN));
        assertArrayEquals(new int[]{40, 830, 640, 56}, rect(PhantomLayout.LCD));
        assertArrayEquals(new int[]{36, 1400, 196, 76}, rect(PhantomLayout.SOFT_LEFT));
        assertArrayEquals(new int[]{252, 1400, 166, 76}, rect(PhantomLayout.SOFT_RIGHT));
        assertArrayEquals(new int[]{140, 960, 110, 110}, rect(PhantomLayout.DPAD_UP));
        assertArrayEquals(new int[]{50, 1050, 110, 110}, rect(PhantomLayout.DPAD_LEFT));
        assertArrayEquals(new int[]{230, 1050, 110, 110}, rect(PhantomLayout.DPAD_RIGHT));
        assertArrayEquals(new int[]{140, 1140, 110, 110}, rect(PhantomLayout.DPAD_DOWN));
        assertArrayEquals(new int[]{500, 892, 120, 120}, rect(PhantomLayout.OK));
        assertArrayEquals(new int[]{470, 1015, 180, 180}, rect(PhantomLayout.LOMPAT));
        assertArrayEquals(new int[]{438, 1400, 150, 76}, rect(PhantomLayout.MENU));
        assertArrayEquals(new int[]{608, 1400, 76, 76}, rect(PhantomLayout.NUMPAD_123));
    }

    @Test
    public void dpadCenterAlignsWithLompatCenterY1105() {
        int dpadCenterY = PhantomLayout.y(PhantomLayout.DPAD_LEFT)
                + PhantomLayout.height(PhantomLayout.DPAD_LEFT) / 2;
        int lompatCenterY = PhantomLayout.y(PhantomLayout.LOMPAT)
                + PhantomLayout.height(PhantomLayout.LOMPAT) / 2;
        assertEquals(1105, dpadCenterY);
        assertEquals(1105, lompatCenterY);
        // OK di atas LOMPAT, sejajar sumbu x yang sama.
        assertTrue(PhantomLayout.y(PhantomLayout.OK)
                + PhantomLayout.height(PhantomLayout.OK)
                <= PhantomLayout.y(PhantomLayout.LOMPAT) + 15);
        assertEquals(560, PhantomLayout.x(PhantomLayout.OK)
                + PhantomLayout.width(PhantomLayout.OK) / 2);
        assertEquals(560, PhantomLayout.x(PhantomLayout.LOMPAT)
                + PhantomLayout.width(PhantomLayout.LOMPAT) / 2);
        // Baris bawah satu garis: CONTINUE/BACK/MENU/123.
        for (int r : new int[]{PhantomLayout.SOFT_LEFT,
                PhantomLayout.SOFT_RIGHT, PhantomLayout.MENU,
                PhantomLayout.NUMPAD_123}) {
            assertEquals(1400, PhantomLayout.y(r));
            assertEquals(76, PhantomLayout.height(r));
        }
    }

    private static int[] rect(int r) {
        return new int[]{PhantomLayout.x(r), PhantomLayout.y(r),
                PhantomLayout.width(r), PhantomLayout.height(r)};
    }

    @Test
    public void exactMasterScreenIsIdentity() {
        assertEquals(1f, PhantomLayout.scaleFor(720, 1600), 0.0001f);
        assertArrayEquals(new int[]{40, 170, 680, 810},
                PhantomLayout.scaledRect(PhantomLayout.SCREEN, 720, 1600));
        assertArrayEquals(new int[]{0, 0, 720, 1600},
                PhantomLayout.scaledRect(PhantomLayout.BODY, 720, 1600));
    }

    @Test
    public void tallerScreenCentersPanelWithBlackBars() {
        // 720x1800: skala tetap 1 (lebar), panel di tengah vertikal.
        assertEquals(1f, PhantomLayout.scaleFor(720, 1800), 0.0001f);
        assertEquals(100, PhantomLayout.offsetY(720, 1800));
        assertEquals(0, PhantomLayout.offsetX(720, 1800));
        assertArrayEquals(new int[]{500, 992, 620, 1112},
                PhantomLayout.scaledRect(PhantomLayout.OK, 720, 1800));
    }

    @Test
    public void largerScreenScalesProportionally() {
        assertEquals(1.5f, PhantomLayout.scaleFor(1080, 2400), 0.0001f);
        int[] screen = PhantomLayout.scaledRect(PhantomLayout.SCREEN, 1080, 2400);
        assertEquals(960, screen[2] - screen[0]); // 640 * 1.5
        assertEquals(960, screen[3] - screen[1]);
    }

    @Test
    public void bounce128IntegerScale5xFillsHole() {
        // Bounce 128x128 x5 = 640x640 persis lubang layar lebar.
        assertArrayEquals(new int[]{640, 640}, PhantomLayout.gameFitSize(128, 128));
    }

    @Test
    public void portraitGamesIntegerScale() {
        assertArrayEquals(new int[]{480, 640},
                PhantomLayout.gameFitSize(240, 320)); // 2x
        assertArrayEquals(new int[]{528, 624},
                PhantomLayout.gameFitSize(176, 208)); // 3x
        assertArrayEquals(new int[]{512, 640},
                PhantomLayout.gameFitSize(128, 160)); // 4x
    }

    @Test
    public void largeGameBelow2xFitsWithoutShrinkingHalf() {
        int[] size = PhantomLayout.gameFitSize(400, 300);
        assertEquals(640, size[0]); // fit 1.6x, bukan integer 1x
        assertEquals(480, size[1]);
    }

    @Test
    public void gameNeverExceedsHole() {
        int[][] games = {{128, 128}, {128, 160}, {176, 208}, {240, 320},
                {320, 240}, {360, 640}, {640, 640}, {800, 600}};
        for (int[] g : games) {
            int[] size = PhantomLayout.gameFitSize(g[0], g[1]);
            assertTrue(size[0] <= 640 && size[1] <= 640);
            assertTrue(size[0] >= 1 && size[1] >= 1);
        }
    }

    @Test
    public void adaptivePanelHugsGameAspect() {
        // Bounce persegi tidak berubah.
        assertArrayEquals(new int[]{40, 170, 640, 640},
                PhantomLayout.adaptiveRect(PhantomLayout.SCREEN, 128, 128));
        assertArrayEquals(new int[]{40, 830, 640, 56},
                PhantomLayout.adaptiveRect(PhantomLayout.LCD, 128, 128));
        // Asphalt landscape 640x360: screen turun 140, LCD/kontrol naik 140.
        assertArrayEquals(new int[]{40, 310, 640, 360},
                PhantomLayout.adaptiveRect(PhantomLayout.SCREEN, 640, 360));
        assertArrayEquals(new int[]{40, 690, 640, 56},
                PhantomLayout.adaptiveRect(PhantomLayout.LCD, 640, 360));
        int[] lompat = PhantomLayout.adaptiveRect(PhantomLayout.LOMPAT, 640, 360);
        int[] dleft = PhantomLayout.adaptiveRect(PhantomLayout.DPAD_LEFT, 640, 360);
        assertEquals(dleft[1] + 55, lompat[1] + 90); // tetap sejajar
        // Portrait 240x320 -> 480x640 di tengah, LCD ikut lebar game.
        assertArrayEquals(new int[]{120, 170, 480, 640},
                PhantomLayout.adaptiveRect(PhantomLayout.SCREEN, 240, 320));
        assertArrayEquals(new int[]{120, 830, 480, 56},
                PhantomLayout.adaptiveRect(PhantomLayout.LCD, 240, 320));
        // Gap screen->LCD selalu 20, tanpa margin hitam gede.
        for (int[] g : new int[][]{{128,128},{640,360},{240,320},{320,240}}) {
            int[] sc = PhantomLayout.adaptiveRect(PhantomLayout.SCREEN, g[0], g[1]);
            int[] lcd = PhantomLayout.adaptiveRect(PhantomLayout.LCD, g[0], g[1]);
            assertEquals(20, lcd[1] - (sc[1] + sc[3]));
        }
    }
}
