package dev.echoesofeverspring.client.gui.skin;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SkinPathsTest {
    @Test
    void textureMirrorsVanillaPathUnderThemeFolder() {
        assertEquals("textures/gui/themes/abyss/container/furnace.png",
            SkinPaths.themedTexture("abyss", "textures/gui/container/furnace.png"));
        assertEquals("textures/gui/themes/spring/container/creative_inventory/tab_items.png",
            SkinPaths.themedTexture("spring", "textures/gui/container/creative_inventory/tab_items.png"));
    }

    @Test
    void nonGuiTextureIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> SkinPaths.themedTexture("spring", "textures/block/stone.png"));
    }

    @Test
    void spriteIdAndItsAtlasFile() {
        assertEquals("themes/spring/hud/hotbar", SkinPaths.themedSprite("spring", "hud/hotbar"));
        assertEquals("textures/gui/sprites/themes/spring/hud/hotbar.png", SkinPaths.spriteFile(SkinPaths.themedSprite("spring", "hud/hotbar")));
    }

    @Test
    void decorLivesBesideThemeTextures() {
        assertEquals("textures/gui/themes/abyss/decor/container_corner_nw.png", SkinPaths.decor("abyss", "container_corner_nw"));
    }

    @Test
    void surfacesMatchOnlyMinecraftPaths() {
        assertEquals(SkinSurface.CONTAINER_PANELS, SkinSurface.match(SkinSurface.Kind.TEXTURE, "minecraft", "textures/gui/container/generic_54.png"));
        assertEquals(SkinSurface.HUD_SPRITES, SkinSurface.match(SkinSurface.Kind.SPRITE, "minecraft", "hud/hotbar_selection"));
        assertEquals(SkinSurface.CONTAINER_SPRITES, SkinSurface.match(SkinSurface.Kind.SPRITE, "minecraft", "container/furnace/lit_progress"));
        assertEquals(SkinSurface.RECIPE_BOOK_SPRITES, SkinSurface.match(SkinSurface.Kind.SPRITE, "minecraft", "recipe_book/button"));
        // A sprite path is not a texture path and vice versa.
        assertNull(SkinSurface.match(SkinSurface.Kind.TEXTURE, "minecraft", "hud/hotbar"));
        assertNull(SkinSurface.match(SkinSurface.Kind.SPRITE, "minecraft", "textures/gui/container/generic_54.png"));
        // Other namespaces (our own themed ids, other mods) are never re-themed: no loops, no surprises.
        assertNull(SkinSurface.match(SkinSurface.Kind.SPRITE, "everspring_gui", "themes/spring/hud/hotbar"));
        assertNull(SkinSurface.match(SkinSurface.Kind.SPRITE, "othermod", "hud/hotbar"));
        // Screens outside the overhaul stay vanilla.
        assertNull(SkinSurface.match(SkinSurface.Kind.SPRITE, "minecraft", "widget/button"));
        assertNull(SkinSurface.match(SkinSurface.Kind.TEXTURE, "minecraft", "textures/gui/title/minecraft.png"));
    }

    @Test
    void hudIsInWorldAndContainersAreScreenScoped() {
        assertEquals(SkinSurface.Scope.IN_WORLD, SkinSurface.HUD_SPRITES.scope());
        assertEquals(SkinSurface.Scope.CONTAINER_SCREEN, SkinSurface.CONTAINER_PANELS.scope());
        assertEquals(SkinSurface.Scope.CONTAINER_SCREEN, SkinSurface.CONTAINER_SPRITES.scope());
        assertEquals(SkinSurface.Scope.CONTAINER_SCREEN, SkinSurface.RECIPE_BOOK_SPRITES.scope());
    }
}
