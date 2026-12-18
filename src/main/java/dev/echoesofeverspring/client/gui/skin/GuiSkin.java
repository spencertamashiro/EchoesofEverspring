package dev.echoesofeverspring.client.gui.skin;

import dev.echoesofeverspring.gui.EverspringGui;
import dev.echoesofeverspring.gui.api.EverspringGuiApi;
import dev.echoesofeverspring.gui.api.GuiTheme;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;

/**
 * Runtime resolver used by the {@code GuiGraphics} mixin. Cosmetic only: callers keep their UVs,
 * sizes, slot positions and hit boxes; only the texture/sprite id changes. Any file a theme does not
 * provide falls back to the original, so themes can be filled in one PNG at a time.
 *
 * <p>Render-thread only. Lookups are cached per theme and per original id (no per-frame allocation)
 * and the cache is cleared on every resource reload.
 */
public final class GuiSkin {
    private static final Map<GuiTheme, Map<ResourceLocation, ResourceLocation>> TEXTURES = new EnumMap<>(GuiTheme.class);
    private static final Map<GuiTheme, Map<ResourceLocation, ResourceLocation>> SPRITES = new EnumMap<>(GuiTheme.class);
    private static final Map<ResourceLocation, Boolean> EXISTS = new HashMap<>();

    private GuiSkin() {}

    public static ResourceLocation texture(ResourceLocation original) {
        SkinSurface surface = SkinSurface.match(SkinSurface.Kind.TEXTURE, original.getNamespace(), original.getPath());
        if (surface == null || !inScope(surface.scope())) return original;
        GuiTheme theme = EverspringGuiApi.theme();
        return TEXTURES.computeIfAbsent(theme, t -> new HashMap<>()).computeIfAbsent(original, key -> {
            ResourceLocation themed = EverspringGui.id(SkinPaths.themedTexture(theme.id(), key.getPath()));
            return exists(themed) ? themed : key;
        });
    }

    public static ResourceLocation sprite(ResourceLocation original) {
        SkinSurface surface = SkinSurface.match(SkinSurface.Kind.SPRITE, original.getNamespace(), original.getPath());
        if (surface == null || !inScope(surface.scope())) return original;
        GuiTheme theme = EverspringGuiApi.theme();
        return SPRITES.computeIfAbsent(theme, t -> new HashMap<>()).computeIfAbsent(original, key -> {
            ResourceLocation themed = EverspringGui.id(SkinPaths.themedSprite(theme.id(), key.getPath()));
            return exists(EverspringGui.id(SkinPaths.spriteFile(themed.getPath()))) ? themed : key;
        });
    }

    /** Theme decoration texture, or {@code null} when the active theme has none of that name. */
    public static ResourceLocation decor(String name) {
        ResourceLocation id = EverspringGui.id(SkinPaths.decor(EverspringGuiApi.theme().id(), name));
        return exists(id) ? id : null;
    }

    public static boolean inScope(SkinSurface.Scope scope) {
        Minecraft mc = Minecraft.getInstance();
        return switch (scope) {
            case CONTAINER_SCREEN -> mc.screen instanceof AbstractContainerScreen<?>;
            case IN_WORLD -> mc.level != null;
        };
    }

    public static void clear() {
        TEXTURES.clear();
        SPRITES.clear();
        EXISTS.clear();
    }

    private static boolean exists(ResourceLocation file) {
        return EXISTS.computeIfAbsent(file, f -> Minecraft.getInstance().getResourceManager().getResource(f).isPresent());
    }
}
