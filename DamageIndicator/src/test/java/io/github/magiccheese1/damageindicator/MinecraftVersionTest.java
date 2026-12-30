package io.github.magiccheese1.damageindicator;

import org.junit.Test;

import static io.github.magiccheese1.damageindicator.DamageIndicatorImpl.minecraftVersion;
import static org.junit.Assert.assertEquals;

public class MinecraftVersionTest {
    @Test
    public void stripsPaperBuildNumbers() {
        assertEquals("26.1.2", minecraftVersion("26.1.2.build.63-stable"));
        assertEquals("26.2", minecraftVersion("26.2.build.12-beta"));
        assertEquals("26.4.1", minecraftVersion("26.4.1.build.1-alpha"));
    }

    @Test
    public void preservesSpigotAndPlainVersions() {
        assertEquals("1.21.11", minecraftVersion("1.21.11-R0.1-SNAPSHOT"));
        assertEquals("26.4.1", minecraftVersion("26.4.1-R0.1-SNAPSHOT"));
        assertEquals("26.1", minecraftVersion("26.1"));
    }
}
