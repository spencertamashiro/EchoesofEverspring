package dev.echoesofeverspring.client.voidworld.sky;

import org.joml.Vector3f;

/**
 * The supermassive black hole sitting on the northern horizon like a rising moon: its shadow, a thin accretion disk
 * seen almost edge-on and lying along the horizon, and the far side of that disk bent up over the shadow by its
 * gravity. Whatever lies below the horizon is sunk behind the water, which shows the reflection instead.
 * tools/make_textures.py traces the picture through the Schwarzschild metric and paints it in the palette.
 *
 * <p>It is fixed in the world, not in the slowly turning dome, so it is a landmark: north is always where the hole
 * is, and the stars wheel behind it. Its textures lie on a cylinder segment like the horizon band: columns one sky
 * pixel of azimuth apart, rows linear in tan(elevation) at the band's row height, the bottom edge on the horizon.
 * The renderer draws that segment, and the same segment mirrored below the horizon for its reflection. The disk turns
 * in a seamless loop of {@link #FRAMES} frames, cross-faded, on the shared game time.
 *
 * <p>Every constant here must match tools/make_textures.py.
 */
public final class BlackHole {
    private BlackHole() {}

    /** Due north (-z). Azimuth runs from +x towards +z, as in {@link SkyDome#direction}. */
    public static final double AZIMUTH = 270.0;
    /**
     * Elevation of the centre of the shadow, in degrees: just enough to put the disk's near edge on the horizon. The
     * horizon cuts the shadow below that.
     */
    public static final double ELEVATION = 3.0;

    public static final int COLUMNS = 576, ROWS = 216;
    public static final int FRAMES = 32, ATLAS_COLUMNS = 4, ATLAS_ROWS = 8;
    public static final int TICKS_PER_FRAME = 4;
    /** 6.4 seconds. Divides 240 000, where the renderer's clock wraps, so the wrap is seamless too. */
    public static final int LOOP_TICKS = FRAMES * TICKS_PER_FRAME;

    public static final double DEGREES_PER_COLUMN = 360.0 / (SkyDome.FACE_TEXELS * 4);
    /** Height of one texel row, in tan(elevation): the horizon band's row height. */
    public static final double ROW_TAN = 2 * Math.tan(Math.toRadians(SkyDome.BAND_HALF_DEGREES)) / 128;
    /** Columns per cylinder segment: 5.625 degrees, the band's own segment, so both bend the same way. */
    public static final int SEGMENT_COLUMNS = 32;
    public static final float RADIUS = SkyDome.BAND_RADIUS;

    /** The reflection is drawn in strips of this many texel rows, each shifted sideways by a whole texel or two. */
    public static final int REFLECTION_STRIP = 2;
    /** Ticks for the reflection's ripple to come round; divides 240 000. */
    public static final int REFLECTION_PERIOD = 150;

    /** World direction of the centre of the shadow. */
    public static Vector3f direction() {
        return SkyDome.direction(AZIMUTH, ELEVATION);
    }

    /** tan of the elevation of the texture's top edge. */
    public static double topTan() {
        return ROWS * ROW_TAN;
    }

    /** Azimuth, in degrees, of a column boundary (0 = the texture's left edge, {@link #COLUMNS} its right). */
    public static double azimuth(double column) {
        return AZIMUTH + (column - COLUMNS / 2.0) * DEGREES_PER_COLUMN;
    }

    /** Frame showing at {@code time} ticks. */
    public static int frame(float time) {
        return Math.floorMod((long) Math.floor(time / TICKS_PER_FRAME), FRAMES);
    }

    /** How far, 0..1, the picture has moved from {@link #frame} towards the next frame. */
    public static float blend(float time) {
        float f = time / TICKS_PER_FRAME;
        return f - (float) Math.floor(f);
    }

    public static float reflectionPhase(float time) {
        double t = time - Math.floor(time / REFLECTION_PERIOD) * REFLECTION_PERIOD;
        return (float) (t / REFLECTION_PERIOD * Math.PI * 2);
    }

    /** Sideways shift, in texels, of reflection strip {@code strip} (0 at the horizon). */
    public static int reflectionShift(int strip, float phase) {
        return Math.round(1.6F * (float) Math.sin(strip * 1.9 + 0.7 + phase));
    }

    /** Every third strip is dimmer: the water's broken lines. */
    public static float reflectionDim(int strip) {
        return strip % 3 == 2 ? 0.6F : 1.0F;
    }
}
