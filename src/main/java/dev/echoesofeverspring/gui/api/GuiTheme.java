package dev.echoesofeverspring.gui.api;

import java.util.Locale;
import java.util.Optional;

/**
 * The two GUI/HUD skins. The {@link #id()} is a stable identifier: it names the asset folders
 * ({@code textures/gui/themes/<id>/} and {@code textures/gui/sprites/themes/<id>/}) and is what
 * other mods should persist if they store a theme choice. Never rename an existing id.
 */
public enum GuiTheme {
    /** Act I: gold, vines and clear sky. The default for every new session. */
    SPRING("spring"),
    /** Act II: amethyst, void and storm. */
    ABYSS("abyss");

    public static final GuiTheme DEFAULT = SPRING;

    private final String id;

    GuiTheme(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<GuiTheme> byId(String id) {
        if (id == null) return Optional.empty();
        String wanted = id.toLowerCase(Locale.ROOT);
        for (GuiTheme theme : values()) {
            if (theme.id.equals(wanted)) return Optional.of(theme);
        }
        return Optional.empty();
    }
}
