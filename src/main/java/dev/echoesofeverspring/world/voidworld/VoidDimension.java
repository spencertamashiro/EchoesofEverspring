package dev.echoesofeverspring.world.voidworld;

import dev.echoesofeverspring.world.voidworld.VoidWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;

/**
 * Ids and fixed geometry of the Void. The dimension itself is data: data/voidworld/dimension/the_void.json (a flat
 * generator: 64 air layers, then one layer of {@link VoidFloorBlock}) and data/voidworld/dimension_type/the_void.json.
 */
public final class VoidDimension {
    private VoidDimension() {}

    public static final ResourceLocation ID = VoidWorld.id("the_void");
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, ID);
    public static final ResourceKey<DimensionType> TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, ID);
    /** The dimension type's {@code effects} id; the client registers its sky, fog and lightmap under it. */
    public static final ResourceLocation EFFECTS = ID;

    /** Y of the single block layer the flat generator lays (min_y 0 + 64 air layers). */
    public static final int FLOOR_LAYER_Y = 64;
    /** Y of the surface everything stands on, and of the drawn water plane. */
    public static final double FLOOR_TOP = FLOOR_LAYER_Y + 1;

    /** Where {@link VoidTravel#enter} puts a player: the centre of the block at the world origin, on the water. */
    public static final Vec3 ARRIVAL = new Vec3(0.5, FLOOR_TOP, 0.5);

    /**
     * Entities that leave no shadow or ripple on the water: display entities, markers and other invisible helpers that
     * boss fights use for visuals. data/voidworld/tags/entity_type/no_floor_marks.json.
     */
    public static final TagKey<EntityType<?>> NO_FLOOR_MARKS = TagKey.create(Registries.ENTITY_TYPE, VoidWorld.id("no_floor_marks"));

    public static boolean is(Level level) {
        return level != null && level.dimension() == LEVEL;
    }
}
