package dev.echoesofeverspring.client.gui.container;

import dev.echoesofeverspring.gui.api.GuiTheme;

/** Pure colour rule for container labels; {@link ContainerDecor} adds the "is a container open" check. */
public final class LabelInk {
    /** Vanilla's container label ink (4210752). Only this exact colour is re-inked. */
    public static final int VANILLA = 0x404040;

    private LabelInk() {}

    /**
     * True only for vanilla's container-label ink drawn without shadow. Other greys keep their colour on
     * purpose: the HUD keeps rendering under an open screen, and vanilla outlines the XP level by drawing
     * the number in black (0) four times.
     */
    public static boolean isVanillaLabel(int argb, boolean shadow) {
        return !shadow && (argb & 0xFFFFFF) == VANILLA;
    }

    public static int ink(GuiTheme theme) {
        return switch (theme) {
            case SPRING -> 0x3D4A22; // vine green on parchment
            case ABYSS -> 0xE2D4F2;  // pale amethyst on void
        };
    }

    /** Swaps the RGB of {@code argb} for the theme ink, keeping its alpha byte. */
    public static int recolor(int argb, GuiTheme theme) {
        return (argb & 0xFF000000) | ink(theme);
    }
}
