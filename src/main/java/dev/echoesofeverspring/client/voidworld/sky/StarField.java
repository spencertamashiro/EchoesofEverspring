package dev.echoesofeverspring.client.voidworld.sky;

import dev.echoesofeverspring.client.voidworld.VoidPalette;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The bright stars drawn live over the painted dome (which carries thousands of faint ones). Each is a square of
 * one or two sky pixels; the brightest grow a pixel cross when they flare. They twinkle slowly, and a few fade almost
 * out and back, as if something passed in front of them.
 */
public final class StarField {
    private StarField() {}

    public static final long SEED = 0x5EED5EEDL;
    public static final int COUNT = 380;
    /** Stars keep above the mist at the horizon. */
    public static final double MIN_ELEVATION = 3.0;

    public record Star(Vector3f direction, int pixels, boolean cross, float red, float green, float blue,
                       float brightness, float phase, float rate, float depth) {
        /** 0..1 brightness multiplier at {@code time} ticks. */
        public float twinkle(float time) {
            float s = (float) Math.sin(phase + time * rate);
            return 1.0F - depth * (0.5F + 0.5F * s);
        }
    }

    public static List<Star> generate(long seed, int count) {
        Random random = new Random(seed);
        double minY = Math.sin(Math.toRadians(MIN_ELEVATION));
        List<Star> stars = new ArrayList<>(count);
        while (stars.size() < count) {
            Vector3f d = new Vector3f((float) random.nextGaussian(), (float) random.nextGaussian(), (float) random.nextGaussian());
            if (d.lengthSquared() < 1e-6F) continue;
            d.normalize();
            if (d.y < minY) continue;
            boolean big = random.nextFloat() < 0.18F;
            boolean cross = big && random.nextFloat() < 0.35F;
            int colour = random.nextFloat() < 0.75F ? VoidPalette.BONE : VoidPalette.SPECTRAL;
            float brightness = 0.35F + 0.65F * random.nextFloat() * random.nextFloat();
            boolean fader = random.nextFloat() < 0.04F;
            stars.add(new Star(d, big ? 2 : 1, cross, VoidPalette.red(colour), VoidPalette.green(colour), VoidPalette.blue(colour),
                    cross ? Math.max(brightness, 0.8F) : brightness,
                    random.nextFloat() * (float) (Math.PI * 2),
                    fader ? 0.004F + 0.004F * random.nextFloat() : 0.02F + 0.06F * random.nextFloat(),
                    fader ? 0.92F : 0.15F + 0.25F * random.nextFloat()));
        }
        return List.copyOf(stars);
    }
}
