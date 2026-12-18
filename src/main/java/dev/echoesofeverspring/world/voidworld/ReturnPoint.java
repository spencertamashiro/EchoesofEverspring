package dev.echoesofeverspring.world.voidworld;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Where a player stood before {@link VoidTravel#enter} took them into the Void. Saved with the player. */
public record ReturnPoint(ResourceKey<Level> dimension, Vec3 position, float yRot, float xRot) {
    public static final Codec<ReturnPoint> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(ReturnPoint::dimension),
            Vec3.CODEC.fieldOf("position").forGetter(ReturnPoint::position),
            Codec.FLOAT.fieldOf("y_rot").forGetter(ReturnPoint::yRot),
            Codec.FLOAT.fieldOf("x_rot").forGetter(ReturnPoint::xRot)
    ).apply(i, ReturnPoint::new));
}
