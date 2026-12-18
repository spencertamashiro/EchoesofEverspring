package dev.echoesofeverspring.client.voidworld.sky;

import dev.echoesofeverspring.world.voidworld.VoidWorld;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

/**
 * Geometry shared by every sky layer. The sky is drawn in "sky pixels": a cube face is 512 texels across 90 degrees,
 * and stars, the black hole and the horizon band use the same angular texel size, so the whole backdrop sits on one
 * pixel grid.
 */
public final class SkyDome {
    private SkyDome() {}

    public static final int FACE_TEXELS = 512;
    public static final double SKY_PIXEL_RADIANS = Math.PI / 2 / FACE_TEXELS;

    /**
     * Distances of each layer from the camera. Everything stays inside the smallest far plane the game uses
     * (render distance 2 = 32 blocks, far plane 4 x 32 = 128), so no layer is ever clipped. A cube of half-size 50 has
     * its corners at 86.6.
     */
    public static final float DOME_HALF = 50.0F;
    public static final float STAR_DISTANCE = 70.0F;
    public static final float BAND_RADIUS = 60.0F;

    /** One cube face: the direction it faces, and its right and up axes. Texel row 0 is at +up. */
    public record Face(String name, Vector3f forward, Vector3f right, Vector3f up) {
        public ResourceLocation texture() {
            return VoidWorld.id("textures/environment/sky_" + name + ".png");
        }

        /** Unit direction through face coordinates a (right) and b (down), each in [-1, 1]. */
        public Vector3f direction(float a, float b) {
            return new Vector3f(forward).add(new Vector3f(right).mul(a)).sub(new Vector3f(up).mul(b)).normalize();
        }
    }

    /** Same table as FACES in tools/make_textures.py. */
    public static final Face[] FACES = {
            new Face("north", new Vector3f(0, 0, -1), new Vector3f(1, 0, 0), new Vector3f(0, 1, 0)),
            new Face("south", new Vector3f(0, 0, 1), new Vector3f(-1, 0, 0), new Vector3f(0, 1, 0)),
            new Face("east", new Vector3f(1, 0, 0), new Vector3f(0, 0, 1), new Vector3f(0, 1, 0)),
            new Face("west", new Vector3f(-1, 0, 0), new Vector3f(0, 0, -1), new Vector3f(0, 1, 0)),
            new Face("up", new Vector3f(0, 1, 0), new Vector3f(1, 0, 0), new Vector3f(0, 0, 1)),
            new Face("down", new Vector3f(0, -1, 0), new Vector3f(1, 0, 0), new Vector3f(0, 0, -1)),
    };

    /** Half-height of the horizon band cylinder: the band covers 11.25 degrees either side of the horizon. */
    public static final double BAND_HALF_DEGREES = 11.25;

    /** Unit direction for an azimuth (degrees, from +x towards +z) and elevation (degrees above the horizon). */
    public static Vector3f direction(double azimuthDegrees, double elevationDegrees) {
        double az = Math.toRadians(azimuthDegrees), el = Math.toRadians(elevationDegrees);
        return new Vector3f((float) (Math.cos(el) * Math.cos(az)), (float) Math.sin(el), (float) (Math.cos(el) * Math.sin(az)));
    }

    /** Half the side of a square that covers {@code texels} sky pixels, seen at {@code distance}. */
    public static float halfSize(double texels, float distance) {
        return (float) (distance * Math.tan(texels * SKY_PIXEL_RADIANS / 2));
    }
}
