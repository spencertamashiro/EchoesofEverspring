package dev.echoesofeverspring.client.voidworld.atmosphere;

import org.joml.Vector3f;

/**
 * Lighting in the Void. The dimension has no sky light, so the world sits in the lightmap's sky-0 row, which vanilla
 * fills from block light only. This adds a neutral, untinted ambient by screen-blending a grey over vanilla's colour:
 * dark cells rise to the ambient, full-bright cells stay full bright (emissive boss effects keep their exact colours),
 * and nothing depends on the overworld's time or weather. The player's gamma, Night Vision and Darkness still apply
 * after this, as everywhere.
 */
public final class VoidLightmap {
    private VoidLightmap() {}

    /** Brightness of an unlit spot: a dark place where entities still read. Neutral grey, so colours stay true. */
    public static final float AMBIENT = 0.30F;
    /** How much a boss bar's "darken screen" flag pulls the ambient down (vanilla darkens its own colour too). */
    public static final float DARKEN_PULL = 0.45F;

    public static float ambient(float darkenWorldAmount) {
        return AMBIENT * (1.0F - DARKEN_PULL * Math.max(0.0F, Math.min(1.0F, darkenWorldAmount)));
    }

    /** Screen blend: never darker than the input, never above 1, and 1 stays 1. */
    public static float screen(float value, float ambient) {
        float v = Math.max(0.0F, Math.min(1.0F, value));
        return 1.0F - (1.0F - v) * (1.0F - ambient);
    }

    public static void apply(Vector3f colour, float darkenWorldAmount) {
        float a = ambient(darkenWorldAmount);
        colour.set(screen(colour.x, a), screen(colour.y, a), screen(colour.z, a));
    }
}
