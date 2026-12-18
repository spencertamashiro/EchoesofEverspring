package dev.echoesofeverspring.gui.api;

import dev.echoesofeverspring.client.gui.theme.ClientThemeController;
import java.util.Objects;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Public API for the Everspring GUI/HUD theme. <b>Only other mods change the theme.</b>
 * This mod deliberately ships no config entry, keybind, options button or command for it.
 *
 * <p>The theme is client-side display state. It resets to {@link GuiTheme#DEFAULT} whenever the
 * client leaves a world or server, so the mod that owns story progression must apply it again after
 * every login (typically from its own server-to-client sync packet handler).
 *
 * <pre>{@code
 * // e.g. inside your client-side packet handler for "Act II started":
 * EverspringGuiApi.setTheme(GuiTheme.ABYSS);
 * }</pre>
 */
public final class EverspringGuiApi {
    private EverspringGuiApi() {}

    /** The active theme. Always {@link GuiTheme#DEFAULT} on a dedicated server. */
    public static GuiTheme theme() {
        return FMLEnvironment.dist.isClient() ? ClientThemeController.current() : GuiTheme.DEFAULT;
    }

    /**
     * Switches every themed GUI and HUD surface. Safe to call from any client thread; the change is
     * applied on the client main thread and announced with {@link GuiThemeChangedEvent}.
     *
     * @throws IllegalStateException on a dedicated server, where there is no GUI to theme. Send your
     *         own packet to the client and call this from its handler instead.
     */
    public static void setTheme(GuiTheme theme) {
        Objects.requireNonNull(theme, "theme");
        if (!FMLEnvironment.dist.isClient()) {
            throw new IllegalStateException("Everspring GUI themes are client-side; call setTheme from client code");
        }
        ClientThemeController.request(theme);
    }
}
