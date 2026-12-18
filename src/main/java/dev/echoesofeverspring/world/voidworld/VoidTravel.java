package dev.echoesofeverspring.world.voidworld;

import dev.echoesofeverspring.registry.VoidRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Moves players in and out of the Void. Server side only. Entering remembers where the player came from; leaving
 * sends them back there, or to the overworld spawn if that place is gone.
 */
public final class VoidTravel {
    private VoidTravel() {}

    public enum Result { ENTERED, ALREADY_INSIDE, LEFT, NOT_INSIDE, MISSING_DIMENSION }

    public static Result enter(ServerPlayer player) {
        ServerLevel voidLevel = player.server.getLevel(VoidDimension.LEVEL);
        if (voidLevel == null) return Result.MISSING_DIMENSION;
        if (VoidDimension.is(player.level())) return Result.ALREADY_INSIDE;
        player.setData(VoidRegistry.RETURN_POINT, new ReturnPoint(player.level().dimension(), player.position(), player.getYRot(), player.getXRot()));
        Vec3 at = VoidDimension.ARRIVAL;
        player.teleportTo(voidLevel, at.x, at.y, at.z, player.getYRot(), 0.0F);
        player.fallDistance = 0;
        return Result.ENTERED;
    }

    public static Result leave(ServerPlayer player) {
        if (!VoidDimension.is(player.level())) return Result.NOT_INSIDE;
        MinecraftServer server = player.server;
        Optional<ReturnPoint> saved = player.getExistingData(VoidRegistry.RETURN_POINT);
        player.removeData(VoidRegistry.RETURN_POINT);
        ServerLevel target = saved.map(p -> server.getLevel(p.dimension())).orElse(null);
        if (target != null && target.dimension() != VoidDimension.LEVEL) {
            ReturnPoint p = saved.get();
            player.teleportTo(target, p.position().x, p.position().y, p.position().z, p.yRot(), p.xRot());
        } else {
            ServerLevel overworld = server.overworld();
            BlockPos spawn = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, overworld.getSharedSpawnPos());
            player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, player.getYRot(), 0.0F);
        }
        player.fallDistance = 0;
        return Result.LEFT;
    }
}
