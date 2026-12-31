package id.sahallab.phantom;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PhantomUpdaterTest {
    @Test
    public void comparesSemver() {
        assertTrue(PhantomUpdater.compareVersions("v0.3.0", "0.2.0") > 0);
        assertTrue(PhantomUpdater.compareVersions("v0.1.0", "0.1.0") == 0);
        assertTrue(PhantomUpdater.compareVersions("v0.1.0", "0.2.0") < 0);
        assertEquals(0, PhantomUpdater.compareVersions("1.0.0", "v1.0.0"));
    }
}
