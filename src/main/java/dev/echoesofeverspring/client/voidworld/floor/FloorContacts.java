package dev.echoesofeverspring.client.voidworld.floor;

import dev.echoesofeverspring.world.voidworld.VoidDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Once per client tick, finds what is standing on or hovering just above the water near the camera: the floor pass
 * draws their contact shadows, and {@link RippleField} turns their steps and landings into rings. Purely visual and
 * client-side; nothing here is sent to the server.
 */
public final class FloorContacts {
    /** Horizontal range, in blocks, around the camera. */
    public static final double RANGE = 64.0;
    /** Things higher than this above the water cast no shadow on it. */
    public static final double SHADOW_HEIGHT = 6.0;

    private final RippleField ripples = new RippleField();
    private final List<Entity> nearby = new ArrayList<>();
    private @Nullable ClientLevel lastLevel;

    public void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        if (level != lastLevel) {
            ripples.clear();
            nearby.clear();
            lastLevel = level;
        }
        Entity camera = minecraft.getCameraEntity();
        if (level == null || camera == null || !VoidDimension.is(level)) {
            nearby.clear();
            return;
        }
        if (minecraft.isPaused()) return;

        nearby.clear();
        List<RippleField.Contact> contacts = new ArrayList<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (!leavesMarks(entity)) continue;
            double height = entity.getY() - VoidDimension.FLOOR_TOP;
            if (height < -1.0 || height > SHADOW_HEIGHT) continue;
            double dx = entity.getX() - camera.getX(), dz = entity.getZ() - camera.getZ();
            if (dx * dx + dz * dz > RANGE * RANGE) continue;
            nearby.add(entity);
            contacts.add(new RippleField.Contact(entity.getId(), entity.getX(), entity.getZ(), height, entity.getBbWidth()));
        }
        ripples.tick(level.getGameTime(), contacts);
    }

    /** Invisible things, spectators and anything tagged voidworld:no_floor_marks leave no trace on the water. */
    static boolean leavesMarks(Entity entity) {
        return !entity.isRemoved() && !entity.isInvisible() && !entity.isSpectator()
                && !entity.getType().is(VoidDimension.NO_FLOOR_MARKS);
    }

    /** Entities found last tick; some may have been removed since, so check before use. */
    public List<Entity> nearby() {
        return Collections.unmodifiableList(nearby);
    }

    public RippleField ripples() {
        return ripples;
    }
}
