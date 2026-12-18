package dev.echoesofeverspring.client.voidworld;

import dev.echoesofeverspring.client.voidworld.floor.RippleField;
import dev.echoesofeverspring.client.voidworld.floor.RippleField.Contact;
import dev.echoesofeverspring.client.voidworld.floor.VoidFloorRenderer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RippleFieldTest {
    @Test
    void walkingLeavesARingEveryStride() {
        RippleField field = new RippleField();
        // Four blocks at 0.2 blocks a tick, all within one ring lifetime: rings at 1.2, 2.4 and 3.6.
        for (int i = 0; i <= 20; i++) field.tick(i, List.of(new Contact(1, i * 0.2, 0, 0, 0.6)));
        assertEquals(3, field.rings().size());
    }

    @Test
    void walkingRingsAreSpacedByStride() {
        RippleField field = new RippleField();
        for (int i = 0; i <= 20; i++) field.tick(i, List.of(new Contact(1, i * 0.2, 0, 0, 0.6)));
        List<RippleField.Ring> rings = field.rings();
        assertTrue(rings.size() >= 2);
        for (int i = 1; i < rings.size(); i++) {
            double gap = rings.get(i).x() - rings.get(i - 1).x();
            assertTrue(gap >= RippleField.STRIDE - 1e-9 && gap < RippleField.STRIDE + 0.2 + 1e-9, "gap " + gap);
        }
    }

    @Test
    void landingSendsOutTwoRings() {
        RippleField field = new RippleField();
        field.tick(0, List.of(new Contact(7, 3, 3, 2.0, 0.6)));
        field.tick(1, List.of(new Contact(7, 3, 3, 1.0, 0.6)));
        field.tick(2, List.of(new Contact(7, 3, 3, 0.0, 0.6)));
        assertEquals(2, field.rings().size());
        RippleField.Ring second = field.rings().get(1);
        assertEquals(-1, second.frame(2, 0), "the echo ring starts a little later");
        assertTrue(second.frame(6, 0) >= 0);
    }

    @Test
    void standingStillPulsesSlowly() {
        RippleField field = new RippleField();
        for (int t = 0; t < 3 * RippleField.IDLE_INTERVAL; t++) field.tick(t, List.of(new Contact(2, 0, 0, 0, 0.6)));
        assertTrue(field.rings().size() <= 1, "idle rings are rare and short-lived");
    }

    @Test
    void ringsExpireAndAreCapped() {
        RippleField field = new RippleField();
        // Many entities landing at once.
        java.util.List<Contact> high = new java.util.ArrayList<>(), down = new java.util.ArrayList<>();
        for (int i = 0; i < 400; i++) {
            high.add(new Contact(i, i, 0, 3.0, 1));
            down.add(new Contact(i, i, 0, 0.0, 1));
        }
        field.tick(0, high);
        field.tick(1, high);
        field.tick(2, down);
        assertEquals(RippleField.MAX_RINGS, field.rings().size());
        field.tick(2 + 4 + RippleField.LIFETIME, List.of());
        assertEquals(0, field.rings().size());
    }

    @Test
    void entitiesThatLeaveAreForgotten() {
        RippleField field = new RippleField();
        field.tick(0, List.of(new Contact(1, 0, 0, 0, 1), new Contact(2, 5, 5, 0, 1)));
        assertEquals(2, field.trackedEntities());
        field.tick(1, List.of(new Contact(2, 5, 5, 0, 1)));
        assertEquals(1, field.trackedEntities());
        field.clear();
        assertEquals(0, field.trackedEntities());
        assertEquals(0, field.rings().size());
    }

    @Test
    void vertexColoursAreClampedBeforePacking() {
        assertEquals(1.0F, dev.echoesofeverspring.client.voidworld.sky.VoidSkyRenderer.clamp(1.24F));
        assertEquals(0.0F, dev.echoesofeverspring.client.voidworld.sky.VoidSkyRenderer.clamp(-0.1F));
        assertEquals(0.5F, dev.echoesofeverspring.client.voidworld.sky.VoidSkyRenderer.clamp(0.5F));
    }

    @Test
    void ringFramesRunOverTheLifetime() {
        RippleField.Ring ring = new RippleField.Ring(0, 0, 1, 100);
        assertEquals(0, ring.frame(100, 0));
        assertEquals(RippleField.FRAMES - 1, ring.frame(100 + RippleField.LIFETIME - 1, 0.99F));
        assertEquals(-1, ring.frame(100 + RippleField.LIFETIME, 0));
        assertEquals(-1, ring.frame(99, 0));
    }

    /** Glints are brighter on the water towards the black hole (north, -z) than anywhere else, and stop at the radius. */
    @Test
    void glintsLayAPathTowardsTheBlackHole() {
        float y = -1.6F, d = 20;
        float north = VoidFloorRenderer.glint(0, -d, y), south = VoidFloorRenderer.glint(0, d, y);
        float east = VoidFloorRenderer.glint(d, 0, y);
        float offPath = VoidFloorRenderer.glint(d * 0.5F, -d * (float) Math.sqrt(0.75), y); // 30 degrees off the hole
        assertEquals(1 + VoidFloorRenderer.PATH_STRENGTH, north / south, 1e-4);
        assertEquals(south, east, 1e-6);
        assertEquals(south, offPath, south * 1e-4); // past the path's edge (24 degrees)
        assertEquals(0, VoidFloorRenderer.glint(0, -VoidFloorRenderer.GLINT_RADIUS, y));
        assertTrue(VoidFloorRenderer.glint(0, 0, y) >= 0);
    }
}
