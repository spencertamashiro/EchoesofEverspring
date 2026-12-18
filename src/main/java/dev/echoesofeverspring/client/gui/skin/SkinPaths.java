package dev.echoesofeverspring.client.gui.skin;

/**
 * Pure path convention shared by the runtime resolver, the asset generator and the tests.
 * A themed file mirrors the vanilla path under a per-theme folder in our namespace:
 *
 * <pre>
 * texture  minecraft:textures/gui/container/furnace.png
 *       -> everspring_gui:textures/gui/themes/&lt;theme&gt;/container/furnace.png
 * sprite   minecraft:hud/hotbar          (file textures/gui/sprites/hud/hotbar.png)
 *       -> everspring_gui:themes/&lt;theme&gt;/hud/hotbar
 *          (file assets/everspring_gui/textures/gui/sprites/themes/&lt;theme&gt;/hud/hotbar.png)
 * </pre>
 */
public final class SkinPaths {
    private static final String GUI_ROOT = "textures/gui/";
    private static final String SPRITE_ROOT = "textures/gui/sprites/";

    private SkinPaths() {}

    public static String themedTexture(String themeId, String vanillaTexturePath) {
        if (!vanillaTexturePath.startsWith(GUI_ROOT)) {
            throw new IllegalArgumentException("Not a GUI texture: " + vanillaTexturePath);
        }
        return GUI_ROOT + "themes/" + themeId + "/" + vanillaTexturePath.substring(GUI_ROOT.length());
    }

    public static String themedSprite(String themeId, String vanillaSpritePath) {
        return "themes/" + themeId + "/" + vanillaSpritePath;
    }

    /** The PNG a sprite id is stitched from (sprites live in the GUI atlas, not as plain textures). */
    public static String spriteFile(String spritePath) {
        return SPRITE_ROOT + spritePath + ".png";
    }

    /** Theme-only decoration art that has no vanilla counterpart, e.g. container corner ornaments. */
    public static String decor(String themeId, String name) {
        return GUI_ROOT + "themes/" + themeId + "/decor/" + name + ".png";
    }
}
