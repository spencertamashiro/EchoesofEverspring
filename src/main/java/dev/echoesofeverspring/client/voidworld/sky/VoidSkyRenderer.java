package dev.echoesofeverspring.client.voidworld.sky;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.echoesofeverspring.world.voidworld.VoidWorld;
import dev.echoesofeverspring.client.voidworld.VoidPalette;
import dev.echoesofeverspring.client.voidworld.floor.FloorContacts;
import dev.echoesofeverspring.client.voidworld.floor.VoidFloorRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

/**
 * Draws the whole backdrop of the Void in the sky pass, before any terrain, entity or particle, and without writing
 * depth. Whatever a boss fight draws afterwards lands on top of it and is never hidden, clipped or fogged by it.
 *
 * <p>Back to front: the painted dome (sky above, its reflection below), live stars and their reflections, the black
 * hole and its reflection, the horizon band (mist, distant monoliths, waterline), then the floor pass (light glinting
 * on the water, contact shadows, ripples). Everything is nearest-filtered texels on one angular pixel grid.
 *
 * <p>GL state on exit matches what vanilla's own sky leaves: blend off with the default function, depth test and
 * writes on, back-face culling on, shader colour white.
 */
public final class VoidSkyRenderer {
    private static final ResourceLocation BAND = VoidWorld.id("textures/environment/horizon_band.png");
    private static final ResourceLocation HOLE_SHADOW = VoidWorld.id("textures/environment/black_hole_shadow.png");
    private static final ResourceLocation HOLE_GLOW = VoidWorld.id("textures/environment/black_hole_glow.png");

    /** One turn of the sky takes a Minecraft day (20 minutes): slow enough to feel rather than see. */
    public static final long ROTATION_PERIOD = 24000;
    private static final int BAND_SEGMENTS = 64;
    private static final Vector3f UP = new Vector3f(0, 1, 0);

    private final List<StarField.Star> stars;
    /** Per star: water tint of its reflection, per channel, and its elevation in degrees. */
    private final float[][] starReflection;
    private final VoidFloorRenderer floor;

    public VoidSkyRenderer(FloorContacts contacts) {
        this.stars = StarField.generate(StarField.SEED, StarField.COUNT);
        this.starReflection = new float[stars.size()][];
        for (int i = 0; i < stars.size(); i++) {
            float elevation = (float) Math.toDegrees(Math.asin(stars.get(i).direction().y));
            starReflection[i] = new float[]{VoidPalette.waterTint(0, elevation), VoidPalette.waterTint(1, elevation),
                    VoidPalette.waterTint(2, elevation)};
        }
        this.floor = new VoidFloorRenderer(contacts);
    }

    /** Angle, in radians, the sky has turned about the vertical axis at this moment. */
    public static float rotation(long gameTime, float partialTick) {
        return (float) ((Math.floorMod(gameTime, ROTATION_PERIOD) + partialTick) / ROTATION_PERIOD * Math.PI * 2);
    }

    public void render(ClientLevel level, float partialTick, Matrix4f view, Camera camera) {
        long gameTime = level.getGameTime();
        float time = Math.floorMod(gameTime, 240_000L) + partialTick;

        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);

        Matrix4f sky = new Matrix4f(view).rotateY(rotation(gameTime, partialTick));
        drawDome(sky);
        drawStars(sky, time);
        drawBlackHole(view, time);
        drawBand(view);
        floor.render(level, view, camera, partialTick);

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
    }

    private static void drawDome(Matrix4f m) {
        RenderSystem.disableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        float s = SkyDome.DOME_HALF;
        for (SkyDome.Face face : SkyDome.FACES) {
            RenderSystem.setShaderTexture(0, face.texture());
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            domeCorner(b, m, face, -1, -1, s);
            domeCorner(b, m, face, -1, 1, s);
            domeCorner(b, m, face, 1, 1, s);
            domeCorner(b, m, face, 1, -1, s);
            BufferUploader.drawWithShader(b.buildOrThrow());
        }
        RenderSystem.enableBlend();
    }

    private static void domeCorner(BufferBuilder b, Matrix4f m, SkyDome.Face face, int a, int bb, float s) {
        Vector3f p = new Vector3f(face.forward()).add(new Vector3f(face.right()).mul(a)).sub(new Vector3f(face.up()).mul(bb)).mul(s);
        b.addVertex(m, p.x, p.y, p.z).setUv((a + 1) * 0.5F, (bb + 1) * 0.5F);
    }

    private void drawStars(Matrix4f m, float time) {
        RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float pixel = SkyDome.halfSize(1, SkyDome.STAR_DISTANCE) * 2;
        Vector3f r = new Vector3f(), u = new Vector3f(), c = new Vector3f();
        for (int i = 0; i < stars.size(); i++) {
            StarField.Star star = stars.get(i);
            float glow = star.brightness() * star.twinkle(time);
            billboardBasis(star.direction(), r, u);
            float half = pixel * star.pixels() * 0.5F;

            star.direction().mul(SkyDome.STAR_DISTANCE, c);
            square(b, m, c, r, u, half, half, star.red() * glow, star.green() * glow, star.blue() * glow);
            if (star.cross() && glow > 0.72F) {
                float arm = (glow - 0.72F) / 0.28F * 0.6F;
                float off = half + pixel * 0.5F;
                float h = pixel * 0.5F;
                for (int k = 0; k < 4; k++) {
                    float dx = k == 0 ? off : k == 1 ? -off : 0, dy = k == 2 ? off : k == 3 ? -off : 0;
                    Vector3f at = new Vector3f(c).add(new Vector3f(r).mul(dx)).add(new Vector3f(u).mul(dy));
                    square(b, m, at, r, u, h, h, star.red() * arm, star.green() * arm, star.blue() * arm);
                }
            }

            // Its reflection: mirrored, dimmed by the water, stretched a little and shivering.
            float[] tint = starReflection[i];
            float shiver = 0.55F + 0.45F * (float) Math.sin(star.phase() * 1.7F + time * 0.21F);
            float rg = glow * shiver;
            Vector3f mc = new Vector3f(c.x, -c.y, c.z);
            Vector3f mu = new Vector3f(u.x, -u.y, u.z);
            square(b, m, mc, r, mu, half, half * 2, star.red() * rg * tint[0], star.green() * rg * tint[1], star.blue() * rg * tint[2]);
        }
        draw(b);
    }

    /**
     * The black hole, fixed in the world (drawn with the unturned view). First its shadow, opaque black, hiding the
     * dome and stars behind it; then the glowing disk added on top, two frames cross-faded. Below the horizon the same
     * picture is drawn mirrored, in strips that shift sideways as the water moves, tinted like the dome's reflection.
     */
    private static void drawBlackHole(Matrix4f m, float time) {
        float phase = BlackHole.reflectionPhase(time);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);

        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, HOLE_SHADOW);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        holePicture(b, m, 0, 0, 1, 1, phase, 1, false);
        draw(b);

        RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
        RenderSystem.setShaderTexture(0, HOLE_GLOW);
        int frame = BlackHole.frame(time);
        float blend = BlackHole.blend(time);
        float su = 1.0F / BlackHole.ATLAS_COLUMNS, sv = 1.0F / BlackHole.ATLAS_ROWS;
        for (int k = 0; k < 2; k++) {
            int f = (frame + k) % BlackHole.FRAMES;
            float weight = k == 0 ? 1 - blend : blend;
            if (weight <= 0) continue;
            b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            holePicture(b, m, (f % BlackHole.ATLAS_COLUMNS) * su, (f / BlackHole.ATLAS_COLUMNS) * sv, su, sv, phase, weight, true);
            draw(b);
        }
    }

    /**
     * Quads for the hole's picture, upright and mirrored, sampling the texture rectangle at (u0, v0) of size (su, sv).
     * The colour is {@code weight}; with {@code tinted}, the reflection is also coloured by the water.
     */
    private static void holePicture(BufferBuilder b, Matrix4f m, float u0, float v0, float su, float sv, float phase,
                                    float weight, boolean tinted) {
        float w = clamp(weight);
        holeRows(b, m, 0, BlackHole.ROWS, 0, false, u0, v0, su, sv, w, w, w);
        for (int strip = 0; strip * BlackHole.REFLECTION_STRIP < BlackHole.ROWS; strip++) {
            int depth = strip * BlackHole.REFLECTION_STRIP;
            int rowBottom = BlackHole.ROWS - depth, rowTop = Math.max(0, rowBottom - BlackHole.REFLECTION_STRIP);
            float red = w, green = w, blue = w;
            if (tinted) {
                float depression = (float) Math.toDegrees(Math.atan((depth + BlackHole.REFLECTION_STRIP * 0.5) * BlackHole.ROW_TAN));
                float dim = w * BlackHole.reflectionDim(strip);
                red = clamp(dim * VoidPalette.waterTint(0, depression));
                green = clamp(dim * VoidPalette.waterTint(1, depression));
                blue = clamp(dim * VoidPalette.waterTint(2, depression));
            }
            holeRows(b, m, rowTop, rowBottom, BlackHole.reflectionShift(strip, phase), true, u0, v0, su, sv, red, green, blue);
        }
    }

    /**
     * Texel rows [rowTop, rowBottom) of the picture across the whole segment, mirrored below the horizon if asked and
     * turned {@code shift} texels towards increasing azimuth.
     */
    private static void holeRows(BufferBuilder b, Matrix4f m, int rowTop, int rowBottom, int shift, boolean mirrored,
                                 float u0, float v0, float su, float sv, float red, float green, float blue) {
        float radius = BlackHole.RADIUS, sign = mirrored ? -1 : 1;
        float yTop = sign * (float) (radius * (BlackHole.ROWS - rowTop) * BlackHole.ROW_TAN);
        float yBottom = sign * (float) (radius * (BlackHole.ROWS - rowBottom) * BlackHole.ROW_TAN);
        float vTop = v0 + sv * rowTop / BlackHole.ROWS, vBottom = v0 + sv * rowBottom / BlackHole.ROWS;
        for (int c0 = 0; c0 < BlackHole.COLUMNS; c0 += BlackHole.SEGMENT_COLUMNS) {
            int c1 = c0 + BlackHole.SEGMENT_COLUMNS;
            double a0 = Math.toRadians(BlackHole.azimuth(c0 + shift)), a1 = Math.toRadians(BlackHole.azimuth(c1 + shift));
            float x0 = (float) (Math.cos(a0) * radius), z0 = (float) (Math.sin(a0) * radius);
            float x1 = (float) (Math.cos(a1) * radius), z1 = (float) (Math.sin(a1) * radius);
            float ua = u0 + su * c0 / BlackHole.COLUMNS, ub = u0 + su * c1 / BlackHole.COLUMNS;
            b.addVertex(m, x0, yTop, z0).setUv(ua, vTop).setColor(red, green, blue, 1);
            b.addVertex(m, x0, yBottom, z0).setUv(ua, vBottom).setColor(red, green, blue, 1);
            b.addVertex(m, x1, yBottom, z1).setUv(ub, vBottom).setColor(red, green, blue, 1);
            b.addVertex(m, x1, yTop, z1).setUv(ub, vTop).setColor(red, green, blue, 1);
        }
    }

    private static void drawBand(Matrix4f m) {
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, BAND);
        float radius = SkyDome.BAND_RADIUS;
        float top = (float) (radius * Math.tan(Math.toRadians(SkyDome.BAND_HALF_DEGREES)));
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int i = 0; i < BAND_SEGMENTS; i++) {
            double a0 = Math.PI * 2 * i / BAND_SEGMENTS, a1 = Math.PI * 2 * (i + 1) / BAND_SEGMENTS;
            float x0 = (float) (Math.cos(a0) * radius), z0 = (float) (Math.sin(a0) * radius);
            float x1 = (float) (Math.cos(a1) * radius), z1 = (float) (Math.sin(a1) * radius);
            float u0 = i / (float) BAND_SEGMENTS, u1 = (i + 1) / (float) BAND_SEGMENTS;
            b.addVertex(m, x0, top, z0).setUv(u0, 0);
            b.addVertex(m, x0, -top, z0).setUv(u0, 1);
            b.addVertex(m, x1, -top, z1).setUv(u1, 1);
            b.addVertex(m, x1, top, z1).setUv(u1, 0);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Right and up axes of a square facing back along {@code dir}, kept upright (its up leans towards the zenith). */
    static void billboardBasis(Vector3f dir, Vector3f right, Vector3f up) {
        dir.cross(UP, right);
        if (right.lengthSquared() < 1e-8F) right.set(1, 0, 0);
        right.normalize();
        right.cross(dir, up).normalize();
    }

    /**
     * Vertex colours are packed into bytes without clamping, so a component above 1 wraps round to a dark value.
     * Every colour this renderer and the floor pass send goes through here.
     */
    public static float clamp(float component) {
        return component < 0 ? 0 : Math.min(component, 1);
    }

    private static void square(BufferBuilder b, Matrix4f m, Vector3f c, Vector3f r, Vector3f u, float hw, float hh,
                               float red, float green, float blue) {
        red = clamp(red);
        green = clamp(green);
        blue = clamp(blue);
        vertex(b, m, c, r, u, -hw, hh).setColor(red, green, blue, 1);
        vertex(b, m, c, r, u, -hw, -hh).setColor(red, green, blue, 1);
        vertex(b, m, c, r, u, hw, -hh).setColor(red, green, blue, 1);
        vertex(b, m, c, r, u, hw, hh).setColor(red, green, blue, 1);
    }

    private static com.mojang.blaze3d.vertex.VertexConsumer vertex(BufferBuilder b, Matrix4f m, Vector3f c, Vector3f r, Vector3f u,
                                                                   float x, float y) {
        return b.addVertex(m, c.x + r.x * x + u.x * y, c.y + r.y * x + u.y * y, c.z + r.z * x + u.z * y);
    }

    static void draw(BufferBuilder b) {
        MeshData mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
    }
}
