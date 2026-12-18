package dev.echoesofeverspring.registry;

import dev.echoesofeverspring.world.voidworld.VoidWorld;
import dev.echoesofeverspring.world.voidworld.ReturnPoint;
import dev.echoesofeverspring.world.voidworld.VoidFloorBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything this mod registers. */
public final class VoidRegistry {
    private VoidRegistry() {}

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(VoidWorld.NAMESPACE);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VoidWorld.NAMESPACE);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, VoidWorld.NAMESPACE);

    public static final DeferredBlock<VoidFloorBlock> VOID_FLOOR = BLOCKS.register("void_floor", () -> new VoidFloorBlock(VoidFloorBlock.defaultProperties()));
    public static final DeferredItem<BlockItem> VOID_FLOOR_ITEM = ITEMS.registerSimpleBlockItem(VOID_FLOOR, new Item.Properties());

    /** Read only with getExistingData: a player without one has nowhere saved, and there is no sensible default. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ReturnPoint>> RETURN_POINT = ATTACHMENTS.register("return_point",
            () -> AttachmentType.<ReturnPoint>builder(() -> {
                throw new IllegalStateException("voidworld:return_point has no default; read it with getExistingData");
            }).serialize(ReturnPoint.CODEC).build());

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ATTACHMENTS.register(modBus);
        // An unbreakable block belongs with the other operator blocks (barrier, command block), not in survival tabs.
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey() == CreativeModeTabs.OP_BLOCKS && event.hasPermissions()) event.accept(VOID_FLOOR_ITEM);
        });
    }
}
