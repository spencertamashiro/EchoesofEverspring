package dev.echoesofeverspring.client.gui.container;

import static org.junit.jupiter.api.Assertions.*;

import dev.echoesofeverspring.gui.api.GuiTheme;
import org.junit.jupiter.api.Test;

class LabelInkTest {
    @Test
    void onlyVanillaLabelInkWithoutShadowIsRecoloured() {
        assertTrue(LabelInk.isVanillaLabel(0x404040, false));
        assertTrue(LabelInk.isVanillaLabel(0xFF404040, false));
        assertFalse(LabelInk.isVanillaLabel(0x404040, true));
    }

    @Test
    void hudGreysAndBlackOutlinesKeepTheirColour() {
        assertFalse(LabelInk.isVanillaLabel(0x000000, false), "XP level outline is drawn in black");
        assertFalse(LabelInk.isVanillaLabel(0xFF000000, false));
        assertFalse(LabelInk.isVanillaLabel(0x808080, false));
        assertFalse(LabelInk.isVanillaLabel(0x3F3F3F, false));
        assertFalse(LabelInk.isVanillaLabel(0x80FF20, false), "XP level fill");
        assertFalse(LabelInk.isVanillaLabel(0xFFFFFF, false));
    }

    @Test
    void recolourKeepsAlphaAndUsesThemeInk() {
        assertEquals(0xFF3D4A22, LabelInk.recolor(0xFF404040, GuiTheme.SPRING));
        assertEquals(0x00E2D4F2, LabelInk.recolor(0x00404040, GuiTheme.ABYSS));
        assertNotEquals(LabelInk.ink(GuiTheme.SPRING), LabelInk.ink(GuiTheme.ABYSS));
    }
}
