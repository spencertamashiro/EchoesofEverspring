package dev.echoesofeverspring.world.voidworld;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The surface of the Void: a full collision box with nothing drawn and nothing to target.
 *
 * <p>The water you see is painted in the sky pass by the client ({@code VoidFloorRenderer}), behind everything, so
 * this block must never draw: a chunk-mesh floor would sit between entity and particle rendering and be cut by
 * translucent boss parts and effects. It is unbreakable, explosion-proof, immune to the Wither and the Dragon, cannot be
 * pushed, spawns nothing, and makes no landing, sprinting, hit or break particles, nor any block particle that other
 * code spawns from it.
 *
 * <p>The outline shape is empty, so the block cannot be selected: no outline wireframe on the water, and no way to
 * mine or click it in any game mode. Build on it with /setblock, /fill or a structure tool.
 */
public final class VoidFloorBlock extends Block {
    public VoidFloorBlock(Properties properties) {
        super(properties);
    }

    public static Properties defaultProperties() {
        return Properties.of()
                .strength(-1.0F, 3_600_000.0F)
                .noLootTable()
                .noOcclusion()
                // Every block/dust_pillar particle of this block is refused client-side (TerrainParticle checks it), so a
                // mace smash or another mod's ground-slam effect cannot paste the floor's texture into a fight.
                .noTerrainParticles()
                .isValidSpawn((state, level, pos, type) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .pushReaction(PushReaction.BLOCK);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState entityState, LivingEntity entity, int particles) {
        return true; // no dust puff when landing
    }

    @Override
    public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
        return true; // no sprint particles
    }
}
