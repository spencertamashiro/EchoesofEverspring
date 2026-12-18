package dev.tentativerpg.client.gui;

import dev.tentativerpg.TentativeRpg;
import dev.tentativerpg.client.gui.container.ContainerDecor;
import dev.tentativerpg.client.gui.skin.GuiSkin;
import dev.tentativerpg.client.gui.theme.ClientThemeController;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client wiring for the inventory/container overhaul and HUD skin. Tooltip cards are wired by
 * {@code dev.tentativerpg.client.tooltip.RpgClient}.
 */
@Mod(value = TentativeRpg.ID, dist = Dist.CLIENT)
public final class EverspringGuiClient {
    public EverspringGuiClient(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(ContainerDecor::onBackground);
        NeoForge.EVENT_BUS.addListener(ClientThemeController::onLoggingOut);
        modBus.addListener(EverspringGuiClient::reloadListeners);
    }

    private static void reloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> GuiSkin.clear());
    }
}
