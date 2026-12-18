package dev.echoesofeverspring.client.voidworld;

/**
 * The Void's colours: one hue family (abyss blue-black to pale spectral teal) plus bone white and black.
 * tools/make_textures.py paints every texture from the same values; keep the two in step.
 */
public final class VoidPalette {
    private VoidPalette() {}

    public static final int ABYSS = 0x020307;
    public static final int DEEP = 0x050A12;
    public static final int DUSK = 0x0A1621;
    /** The horizon, and the fog colour: distant geometry fades into exactly the colour of the waterline. */
    public static final int MIST = 0x13232C;
    public static final int SPECTRAL = 0x7FC4C8;
    public static final int BONE = 0xE4EEEA;

    /** Multipliers on the mirrored sky: what the water reflects, and the void seen through it. */
    public static final float[] REFLECT = {0.80F, 0.88F, 0.93F};
    public static final float[] TRANSMIT = {0.20F, 0.27F, 0.33F};

    public static float red(int rgb) { return ((rgb >> 16) & 0xFF) / 255.0F; }
    public static float green(int rgb) { return ((rgb >> 8) & 0xFF) / 255.0F; }
    public static float blue(int rgb) { return (rgb & 0xFF) / 255.0F; }

    /** How much of the sky the water mirrors, looking down at this many degrees below the horizon (Schlick-like). */
    public static float reflectance(float depressionDegrees) {
        float s = (float) Math.sin(Math.toRadians(Math.max(0.0F, Math.min(90.0F, depressionDegrees))));
        float k = 1.0F - s;
        return 0.25F + 0.75F * k * k * k * k * k;
    }

    /** Colour multiplier, channel 0..2, of anything seen mirrored in the water at this depression. */
    public static float waterTint(int channel, float depressionDegrees) {
        float r = reflectance(depressionDegrees);
        return r * REFLECT[channel] + (1.0F - r) * TRANSMIT[channel];
    }
}
