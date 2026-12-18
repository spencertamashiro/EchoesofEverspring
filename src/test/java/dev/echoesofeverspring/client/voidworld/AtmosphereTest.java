package dev.echoesofeverspring.client.voidworld;

import dev.echoesofeverspring.client.voidworld.atmosphere.FogProfile;
import dev.echoesofeverspring.client.voidworld.atmosphere.VoidLightmap;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AtmosphereTest {
    @Test
    void fogNeverStartsInsideTheArenaUnlessTheRenderDistanceForcesIt() {
        for (int chunks = 2; chunks <= 32; chunks++) {
            float renderDistance = chunks * 16;
            FogProfile fog = FogProfile.forRenderDistance(renderDistance);
            assertTrue(fog.start() >= 0 && fog.start() < fog.end(), () -> "bad fog range " + fog);
            assertTrue(fog.end() - fog.start() >= FogProfile.MIN_FADE - 1e-4, () -> "fade too narrow " + fog);
            assertEquals(Math.max(renderDistance, 32), fog.end(), 1e-4);
            if (renderDistance >= FogProfile.CLEAR_RADIUS + FogProfile.MIN_FADE) {
                assertTrue(fog.start() >= FogProfile.CLEAR_RADIUS, () -> "fog inside the clear radius " + fog);
            }
        }
    }

    @Test
    void lightmapLiftsDarknessButNeverTouchesFullBright() {
        assertEquals(VoidLightmap.AMBIENT, VoidLightmap.screen(0, VoidLightmap.ambient(0)), 1e-6);
        assertEquals(1.0F, VoidLightmap.screen(1, VoidLightmap.ambient(0)), 1e-6);
        float previous = -1;
        for (int i = 0; i <= 100; i++) {
            float v = i / 100F;
            float out = VoidLightmap.screen(v, VoidLightmap.ambient(0));
            assertTrue(out >= v - 1e-6 && out <= 1 + 1e-6);
            assertTrue(out > previous);
            previous = out;
        }
    }

    @Test
    void lightmapIsNeutralSoColoursStayTrue() {
        Vector3f c = new Vector3f(0.2F, 0.2F, 0.2F);
        VoidLightmap.apply(c, 0);
        assertEquals(c.x, c.y, 1e-6);
        assertEquals(c.y, c.z, 1e-6);
    }

    @Test
    void bossDarkeningDimsTheAmbient() {
        assertTrue(VoidLightmap.ambient(1) < VoidLightmap.ambient(0));
        assertTrue(VoidLightmap.ambient(1) > 0);
        assertEquals(VoidLightmap.ambient(1), VoidLightmap.ambient(5), 1e-6);
    }

    @Test
    void waterMirrorsMoreAtGlancingAngles() {
        assertEquals(1.0F, VoidPalette.reflectance(0), 1e-6);
        assertEquals(0.25F, VoidPalette.reflectance(90), 1e-6);
        float previous = 2;
        for (int d = 0; d <= 90; d++) {
            float r = VoidPalette.reflectance(d);
            assertTrue(r <= previous);
            previous = r;
        }
    }
}
