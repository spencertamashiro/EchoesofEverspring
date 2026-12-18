package dev.echoesofeverspring.client.voidworld;

import dev.echoesofeverspring.EchoesOfEverspring;
import dev.echoesofeverspring.client.voidworld.atmosphere.VoidAtmosphere;
import dev.echoesofeverspring.client.voidworld.floor.FloorContacts;
import dev.echoesofeverspring.client.voidworld.sky.VoidSkyEffects;
import dev.echoesofeverspring.registry.VoidRegistry;
import dev.echoesofeverspring.world.voidworld.VoidDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client entry point, loaded only on the physical client: a dedicated server never sees this package.
 */
@Mod(value = EchoesOfEverspring.ID, dist = Dist.CLIENT)
public final class VoidWorldClient {
    private static final FloorContacts CONTACTS = new FloorContacts();

    /** Punching or breaking the water throws no block-crack particles (there is no block to show). */
    private static final IClientBlockExtensions QUIET_FLOOR = new IClientBlockExtensions() {
        @Override
        public boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
            return true;
        }

        @Override
        public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
            return true;
        }
    };

    public VoidWorldClient(IEventBus modBus) {
        modBus.addListener(RegisterDimensionSpecialEffectsEvent.class,
                event -> event.register(VoidDimension.EFFECTS, new VoidSkyEffects(CONTACTS)));
        modBus.addListener(RegisterClientExtensionsEvent.class,
                event -> event.registerBlock(QUIET_FLOOR, VoidRegistry.VOID_FLOOR.get()));

        NeoForge.EVENT_BUS.addListener(ViewportEvent.ComputeFogColor.class, VoidAtmosphere::fogColor);
        NeoForge.EVENT_BUS.addListener(ViewportEvent.RenderFog.class, VoidAtmosphere::fogDistance);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, SelectMusicEvent.class, VoidAtmosphere::music);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> CONTACTS.tick(Minecraft.getInstance()));
    }
}
