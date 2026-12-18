package dev.echoesofeverspring.client.gui.theme;

import dev.echoesofeverspring.gui.EverspringGui;
import dev.echoesofeverspring.gui.api.GuiTheme;
import dev.echoesofeverspring.gui.api.GuiThemeChangedEvent;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only owner of the active theme. Reached only through {@code EverspringGuiApi}. */
public final class ClientThemeController {
    private static volatile GuiTheme current = GuiTheme.DEFAULT;

    private ClientThemeController() {}

    public static GuiTheme current() {
        return current;
    }

    public static void request(GuiTheme theme) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread()) apply(theme);
        else mc.execute(() -> apply(theme));
    }

    /** Display state belongs to one session: leaving a world/server returns to the default skin. */
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        apply(GuiTheme.DEFAULT);
    }

    private static void apply(GuiTheme next) {
        GuiTheme previous = current;
        if (previous == next) return;
        current = next;
        EverspringGui.LOG.info("Everspring GUI theme {} -> {}", previous.id(), next.id());
        NeoForge.EVENT_BUS.post(new GuiThemeChangedEvent(previous, next));
    }
}
