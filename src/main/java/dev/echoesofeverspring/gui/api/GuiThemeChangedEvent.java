package dev.echoesofeverspring.gui.api;

import net.neoforged.bus.api.Event;

/**
 * Posted on {@code NeoForge.EVENT_BUS}, on the client main thread, after the active theme changed.
 * Lets add-on HUD/GUI code swap its own textures or caches. Not cancellable: the theme is owned by
 * whichever mod called {@link EverspringGuiApi#setTheme(GuiTheme)}.
 */
public final class GuiThemeChangedEvent extends Event {
    private final GuiTheme previous;
    private final GuiTheme current;

    public GuiThemeChangedEvent(GuiTheme previous, GuiTheme current) {
        this.previous = previous;
        this.current = current;
    }

    public GuiTheme previous() {
        return previous;
    }

    public GuiTheme current() {
        return current;
    }
}
