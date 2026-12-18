package dev.echoesofeverspring;

import dev.echoesofeverspring.fx.MinecraftFx;
import dev.echoesofeverspring.npc.NpcDialogue;
import dev.echoesofeverspring.world.voidworld.VoidWorld;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(EchoesOfEverspring.ID)
public final class EchoesOfEverspring {
    public static final String ID = "echoesofeverspring";

    public EchoesOfEverspring(IEventBus modBus, ModContainer container) {
        NpcDialogue.register(modBus, container);
        VoidWorld.register(modBus);
        MinecraftFx.register(modBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
