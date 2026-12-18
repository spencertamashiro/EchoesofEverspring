package dev.echoesofeverspring.gui;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * Shared constants of the Spring/Abyss GUI skin. Everything visual lives in {@code dev.echoesofeverspring.client.gui};
 * a dedicated server loads none of it.
 */
public final class EverspringGui {
    /**
     * Content namespace of the theme textures, sprites and title-screen lang keys. It is the standalone GUI mod's
     * id, kept because the FancyMenu layout and the theme folders name it. The owning mod is Echoes of Everspring.
     */
    public static final String NAMESPACE = "everspring_gui";
    public static final Logger LOG = LogUtils.getLogger();

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }

    private EverspringGui() {}
}
