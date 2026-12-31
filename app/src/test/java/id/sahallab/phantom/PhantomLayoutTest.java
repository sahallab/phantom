package id.sahallab.phantom;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PhantomLayoutTest {
    @Test
    public void manifestRectsMatchMaster720x1600() {
        assertArrayEquals(new int[]{117, 54, 503, 538}, rect(PhantomLayout.SCREEN));
        assertArrayEquals(new int[]{206, 720, 318, 165}, rect(PhantomLayout.LCD));
        assertArrayEquals(new int[]{208, 902, 151, 67}, rect(PhantomLayout.SOFT_LEFT));
        assertArrayEquals(new int[]{383, 902, 137, 67}, rect(PhantomLayout.SOFT_RIGHT));
        assertArrayEquals(new int[]{123, 1079, 78, 83}, rect(PhantomLayout.DPAD_UP));
        assertArrayEquals(new int[]{57, 1158, 74, 84}, rect(PhantomLayout.DPAD_LEFT));
        assertArrayEquals(new int[]{193, 1158, 75, 84}, rect(PhantomLayout.DPAD_RIGHT));
        assertArrayEquals(new int[]{123, 1239, 78, 82}, rect(PhantomLayout.DPAD_DOWN));
        assertArrayEquals(new int[]{439, 1202, 142, 165}, rect(PhantomLayout.OK));
        assertArrayEquals(new int[]{540, 1340, 136, 155}, rect(PhantomLayout.LOMPAT));
        assertArrayEquals(new int[]{170, 1458, 115, 76}, rect(PhantomLayout.MENU));
        assertArrayEquals(new int[]{376, 1458, 110, 77}, rect(PhantomLayout.NUMPAD_123));
    }

    private static int[] rect(int r) {
        return new int[]{PhantomLayout.x(r), PhantomLayout.y(r),
                PhantomLayout.width(r), PhantomLayout.height(r)};
    }

    @Test
    public void exactMasterScreenIsIdentity() {
        assertEquals(1f, PhantomLayout.scaleFor(720, 1600), 0.0001f);
        assertArrayEquals(new int[]{117, 54, 620, 592},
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
        assertArrayEquals(new int[]{439, 1302, 581, 1467},
                PhantomLayout.scaledRect(PhantomLayout.OK, 720, 1800));
    }

    @Test
    public void largerScreenScalesProportionally() {
        assertEquals(1.5f, PhantomLayout.scaleFor(1080, 2400), 0.0001f);
        int[] screen = PhantomLayout.scaledRect(PhantomLayout.SCREEN, 1080, 2400);
        assertEquals(754, screen[2] - screen[0]); // tepi 117*1.5=176, 620*1.5=930
        assertEquals(807, screen[3] - screen[1]); // 538 * 1.5
    }

    @Test
    public void bounce128FillsScreenHoleWidth() {
        // Bounce 128x128 penuh di lubang 503px, tengah, sisa hitam.
        assertArrayEquals(new int[]{503, 503}, PhantomLayout.gameFitSize(128, 128));
    }

    @Test
    public void portraitGameFitsHoleHeight() {
        int[] size = PhantomLayout.gameFitSize(240, 320);
        assertEquals(538, size[1]);
        assertTrue(size[0] <= 503);
        assertEquals(404, size[0]); // 240 * 538/320 = 403.5 -> 404
    }

    @Test
    public void gameNeverExceedsHole() {
        int[][] games = {{128, 128}, {128, 160}, {176, 208}, {240, 320},
                {320, 240}, {360, 640}};
        for (int[] g : games) {
            int[] size = PhantomLayout.gameFitSize(g[0], g[1]);
            assertTrue(size[0] <= 503 && size[1] <= 538);
            assertTrue(size[0] == 503 || size[1] == 538);
        }
    }
}
