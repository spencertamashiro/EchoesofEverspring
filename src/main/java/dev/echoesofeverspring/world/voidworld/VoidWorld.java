package dev.echoesofeverspring.world.voidworld;

import com.mojang.logging.LogUtils;
import dev.echoesofeverspring.commands.VoidCommand;
import dev.echoesofeverspring.registry.VoidRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

/**
 * The Void: a dimension of still, mirror-like water under a dead sky, built as a clean stage for boss fights.
 * Common wiring (both sides), called from the Echoes of Everspring entry point. Client rendering lives in
 * {@code dev.echoesofeverspring.client.voidworld}, loaded only on clients.
 */
public final class VoidWorld {
    /**
     * Content namespace of the block, dimension, tags and assets. It is the standalone Void World mod's id, kept so
     * its ids ({@code voidworld:the_void}, {@code voidworld:void_floor}) stay stable. The owning mod is Echoes of Everspring.
     */
    public static final String NAMESPACE = "voidworld";
    public static final Logger LOGGER = LogUtils.getLogger();

    private VoidWorld() {}

    public static void register(IEventBus modBus) {
        VoidRegistry.register(modBus);
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> VoidCommand.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, VoidWorld::checkDimension);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }

    /** A misplaced or broken data file is skipped silently by the game, so say plainly whether the Void loaded. */
    private static void checkDimension(ServerStartedEvent event) {
        ServerLevel level = event.getServer().getLevel(VoidDimension.LEVEL);
        if (level == null) {
            LOGGER.error("The Void ({}) is not loaded: data/voidworld/dimension/the_void.json was not applied to this world", VoidDimension.ID);
        } else {
            LOGGER.info("The Void ({}) is loaded: dimension type {}, floor at y={}, sky light {}", VoidDimension.ID,
                    level.dimensionTypeRegistration().unwrapKey().map(Object::toString).orElse("?"),
                    VoidDimension.FLOOR_LAYER_Y, level.dimensionType().hasSkyLight());
        }
    }
}
