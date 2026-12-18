package dev.echoesofeverspring.client.voidworld;

import dev.echoesofeverspring.client.voidworld.sky.BlackHole;
import dev.echoesofeverspring.client.voidworld.sky.SkyDome;
import dev.echoesofeverspring.client.voidworld.sky.StarField;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkyTest {
    @Test
    void starsAreDeterministicAndAboveTheMist() {
        List<StarField.Star> a = StarField.generate(StarField.SEED, StarField.COUNT);
        List<StarField.Star> b = StarField.generate(StarField.SEED, StarField.COUNT);
        assertEquals(StarField.COUNT, a.size());
        assertEquals(a, b);
        double minY = Math.sin(Math.toRadians(StarField.MIN_ELEVATION));
        for (StarField.Star s : a) {
            assertEquals(1.0, s.direction().length(), 1e-5);
            assertTrue(s.direction().y >= minY);
            for (float t = 0; t < 2000; t += 37) {
                float tw = s.twinkle(t);
                assertTrue(tw >= 0 && tw <= 1);
            }
        }
    }

    /** The disk's loop and the reflection's ripple both come round exactly where the renderer's clock wraps. */
    @Test
    void blackHoleAnimationLoopsSeamlessly() {
        float wrap = 240_000;
        assertEquals(0, wrap % BlackHole.LOOP_TICKS);
        assertEquals(0, wrap % BlackHole.REFLECTION_PERIOD);
        assertEquals(0, BlackHole.frame(0));
        assertEquals(0, BlackHole.frame(wrap));
        assertEquals(BlackHole.FRAMES - 1, BlackHole.frame(BlackHole.LOOP_TICKS - 0.5F));
        assertEquals(BlackHole.reflectionPhase(0), BlackHole.reflectionPhase(wrap), 1e-6);
        int previous = BlackHole.frame(0);
        for (int t = 1; t <= 2 * BlackHole.LOOP_TICKS; t++) {
            int f = BlackHole.frame(t);
            int step = Math.floorMod(f - previous, BlackHole.FRAMES);
            assertTrue(step == 0 || step == 1, () -> "frame jumped to " + f);
            float blend = BlackHole.blend(t + 0.37F);
            assertTrue(blend >= 0 && blend < 1);
            previous = f;
        }
        assertEquals(BlackHole.FRAMES, BlackHole.ATLAS_COLUMNS * BlackHole.ATLAS_ROWS);
    }

    /** The hole's segment uses the band's column grid and segment edges, so both curve the same way. */
    @Test
    void blackHoleSitsOnTheBandGrid() {
        double bandSegment = 360.0 / 64;
        assertEquals(0, BlackHole.COLUMNS % BlackHole.SEGMENT_COLUMNS);
        assertEquals(bandSegment, BlackHole.SEGMENT_COLUMNS * BlackHole.DEGREES_PER_COLUMN, 1e-9);
        double edge = BlackHole.azimuth(0) / bandSegment;
        assertEquals(Math.rint(edge), edge, 1e-9);
        assertEquals(90.0 / SkyDome.FACE_TEXELS, BlackHole.DEGREES_PER_COLUMN, 1e-12);
        assertEquals(0, BlackHole.direction().x, 1e-6); // due north
        assertTrue(BlackHole.direction().z < 0);
        for (int strip = 0; strip < 200; strip++) {
            for (float phase = 0; phase < 7; phase += 0.3F) {
                assertTrue(Math.abs(BlackHole.reflectionShift(strip, phase)) <= 2);
            }
        }
    }

    @Test
    void cubeFacesAreAProperBasis() {
        for (SkyDome.Face f : SkyDome.FACES) {
            assertEquals(0, f.forward().dot(f.right()), 1e-6);
            assertEquals(0, f.forward().dot(f.up()), 1e-6);
            assertEquals(0, f.right().dot(f.up()), 1e-6);
            assertEquals(f.forward(), f.direction(0, 0));
        }
    }

    @Test
    void everyLayerIsInsideTheNearestFarPlane() {
        float nearestFarPlane = 4 * 32; // render distance 2 chunks
        float domeCorner = (float) (SkyDome.DOME_HALF * Math.sqrt(3));
        float bandCorner = (float) Math.hypot(SkyDome.BAND_RADIUS, SkyDome.BAND_RADIUS * Math.tan(Math.toRadians(SkyDome.BAND_HALF_DEGREES)));
        float holeCorner = (float) Math.hypot(BlackHole.RADIUS, BlackHole.RADIUS * BlackHole.topTan());
        for (float d : new float[]{domeCorner, bandCorner, SkyDome.STAR_DISTANCE, holeCorner}) {
            assertTrue(d < nearestFarPlane, () -> d + " would be clipped");
        }
    }
}
