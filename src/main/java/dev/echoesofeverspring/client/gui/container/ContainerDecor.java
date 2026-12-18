package dev.echoesofeverspring.client.gui.container;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.echoesofeverspring.gui.api.EverspringGuiApi;
import dev.echoesofeverspring.client.gui.skin.GuiSkin;
import dev.echoesofeverspring.client.gui.skin.SkinSurface;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;

/**
 * Inventory/container overhaul layered on top of the re-skinned panels: themed label ink and corner
 * ornaments. Ornaments stay inside the native panel rim (the outer 5 px beyond each corner bloom), so
 * titles, slots, creative tabs and the recipe-book button keep their exact positions and hit boxes.
 */
public final class ContainerDecor {
    private static final int CORNER = 32;

    private ContainerDecor() {}

    /** Re-inks vanilla's container labels while a container screen is open; see {@link LabelInk}. */
    public static int labelColor(int color, boolean shadow) {
        if (!LabelInk.isVanillaLabel(color, shadow)) return color;
        if (!GuiSkin.inScope(SkinSurface.Scope.CONTAINER_SCREEN)) return color;
        return LabelInk.recolor(color, EverspringGuiApi.theme());
    }

    public static void onBackground(ContainerScreenEvent.Render.Background event) {
        var screen = event.getContainerScreen();
        GuiGraphics g = event.getGuiGraphics();
        int x = screen.getGuiLeft(), y = screen.getGuiTop(), w = screen.getXSize(), h = screen.getYSize();
        if (w < CORNER * 2 || h < CORNER * 2) return;
        RenderSystem.enableBlend();
        corner(g, "container_corner_nw", x, y);
        corner(g, "container_corner_ne", x + w - CORNER, y);
        corner(g, "container_corner_sw", x, y + h - CORNER);
        corner(g, "container_corner_se", x + w - CORNER, y + h - CORNER);
        RenderSystem.disableBlend();
    }

    private static void corner(GuiGraphics g, String name, int x, int y) {
        ResourceLocation texture = GuiSkin.decor(name);
        if (texture != null) g.blit(texture, x, y, 0, 0, CORNER, CORNER, CORNER, CORNER);
    }
}
