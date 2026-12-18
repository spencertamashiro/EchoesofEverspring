package dev.echoesofeverspring.client.voidworld.floor;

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
import dev.echoesofeverspring.client.voidworld.sky.BlackHole;
import dev.echoesofeverspring.client.voidworld.sky.VoidSkyRenderer;
import dev.echoesofeverspring.world.voidworld.VoidDimension;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * The water surface. The floor block itself is invisible (it only collides), so the surface is drawn here, inside the
 * sky pass: the dome already shows the reflected sky below the horizon, and this adds what sits on the water near the
 * camera. Being in the sky pass, all of it is behind every entity, block and particle by construction, and none of it
 * writes depth.
 */
public final class VoidFloorRenderer {
    private static final ResourceLocation GLINTS = VoidWorld.id("textures/environment/floor_glints.png");
    private static final ResourceLocation RIPPLE = VoidWorld.id("textures/environment/ripple.png");
    private static final ResourceLocation SHADOW = VoidWorld.id("textures/environment/contact_shadow.png");

    /** Glint texture tile, in blocks (64 texels: the usual 16 texels a block). */
    public static final int TILE = 4;
    /** floor_glints.png holds GLINT_FRAMES frames in a GLINT_GRID x GLINT_GRID atlas; each shows for 3 ticks. */
    public static final int GLINT_FRAMES = 16, GLINT_GRID = 4, GLINT_TICKS = 3;
    /** Glints fade out by this distance; past it the painted reflection carries the surface alone. */
    public static final float GLINT_RADIUS = 48.0F;
    public static final float GLINT_STRENGTH = 0.55F;
    /**
     * Glints on the water between the camera and the black hole are this much brighter (at most 1 + this): the disk's
     * light glittering on the swell, the way moonlight lays a path on the sea. Full within {@link #PATH_CORE_DEGREES}
     * of the hole's azimuth, gone past {@link #PATH_EDGE_DEGREES}.
     */
    public static final float PATH_STRENGTH = 1.4F;
    public static final float PATH_CORE_DEGREES = 4.0F, PATH_EDGE_DEGREES = 24.0F;
    private static final float PATH_X = (float) Math.cos(Math.toRadians(BlackHole.AZIMUTH));
    private static final float PATH_Z = (float) Math.sin(Math.toRadians(BlackHole.AZIMUTH));
    private static final float PATH_CORE_COS = (float) Math.cos(Math.toRadians(PATH_CORE_DEGREES));
    private static final float PATH_EDGE_COS = (float) Math.cos(Math.toRadians(PATH_EDGE_DEGREES));
    public static final float RIPPLE_STRENGTH = 0.9F;
    /** ripple.png's rings are 48 texels, three blocks, wide at scale 1. */
    public static final float RIPPLE_SIZE = 3.0F;

    private final FloorContacts contacts;

    public VoidFloorRenderer(FloorContacts contacts) {
        this.contacts = contacts;
    }

    /** @param view the camera's rotation only (sky-pass matrix); positions here are relative to the camera */
    public void render(ClientLevel level, Matrix4f view, Camera camera, float partialTick) {
        Vec3 cam = camera.getPosition();
        float y = (float) (VoidDimension.FLOOR_TOP - cam.y);
        if (y >= 0) return; // at or under the surface: there is no top of the water to see
        long gameTime = level.getGameTime();

        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        drawGlints(view, cam, y, gameTime);
        drawShadows(view, cam, y, camera, partialTick);
        drawRipples(view, cam, y, gameTime, partialTick);
    }

    private static void drawGlints(Matrix4f m, Vec3 cam, float y, long gameTime) {
        RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
        RenderSystem.setShaderTexture(0, GLINTS);
        long step = Math.floorDiv(gameTime, GLINT_TICKS);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        int tx0 = Math.floorDiv((int) Math.floor(cam.x - GLINT_RADIUS), TILE), tx1 = Math.floorDiv((int) Math.floor(cam.x + GLINT_RADIUS), TILE);
        int tz0 = Math.floorDiv((int) Math.floor(cam.z - GLINT_RADIUS), TILE), tz1 = Math.floorDiv((int) Math.floor(cam.z + GLINT_RADIUS), TILE);
        for (int tx = tx0; tx <= tx1; tx++) {
            for (int tz = tz0; tz <= tz1; tz++) {
                float x0 = (float) (tx * TILE - cam.x), x1 = x0 + TILE;
                float z0 = (float) (tz * TILE - cam.z), z1 = z0 + TILE;
                float g00 = glint(x0, z0, y), g01 = glint(x0, z1, y), g11 = glint(x1, z1, y), g10 = glint(x1, z0, y);
                if (g00 + g01 + g11 + g10 <= 0) continue;
                // Each tile runs its own frame offset and one of 8 flips/turns, so the 4-block repeat never lines up.
                int h = tileHash(tx, tz);
                int frame = (int) Math.floorMod(step + (h & 15), GLINT_FRAMES);
                float fu = (frame % GLINT_GRID) / (float) GLINT_GRID, fv = (frame / GLINT_GRID) / (float) GLINT_GRID;
                int turn = (h >>> 4) & 7;
                glintVertex(b, m, x0, y, z0, 0, 0, turn, fu, fv, g00);
                glintVertex(b, m, x0, y, z1, 0, 1, turn, fu, fv, g01);
                glintVertex(b, m, x1, y, z1, 1, 1, turn, fu, fv, g11);
                glintVertex(b, m, x1, y, z0, 1, 0, turn, fu, fv, g10);
            }
        }
        draw(b);
    }

    private static void glintVertex(BufferBuilder b, Matrix4f m, float x, float y, float z, int u, int v, int turn,
                                    float frameU, float frameV, float glow) {
        if ((turn & 4) != 0) {
            int swap = u;
            u = v;
            v = swap;
        }
        if ((turn & 1) != 0) u = 1 - u;
        if ((turn & 2) != 0) v = 1 - v;
        glow = VoidSkyRenderer.clamp(glow);
        b.addVertex(m, x, y, z).setUv(frameU + u / (float) GLINT_GRID, frameV + v / (float) GLINT_GRID).setColor(glow, glow, glow, 1);
    }

    static int tileHash(int tx, int tz) {
        int h = tx * 0x27D4EB2D ^ tz * 0x165667B1;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return h;
    }

    /**
     * Glint brightness at a point of the surface (relative to the camera, {@code y} below it): strongest where the
     * water mirrors most (glancing views) and on the path towards the black hole, gone by {@link #GLINT_RADIUS}.
     * May exceed 1 near the path; vertex colours are clamped.
     */
    public static float glint(float x, float z, float y) {
        float distance = (float) Math.sqrt(x * x + z * z);
        float fade = 1 - distance / GLINT_RADIUS;
        if (fade <= 0) return 0;
        float depression = (float) Math.toDegrees(Math.atan2(-y, distance));
        float mirror = (VoidPalette.reflectance(depression) - 0.25F) / 0.75F;
        float toward = distance > 1e-3F ? (x * PATH_X + z * PATH_Z) / distance : 0;
        float t = Math.max(0, Math.min(1, (toward - PATH_EDGE_COS) / (PATH_CORE_COS - PATH_EDGE_COS)));
        float path = t * t * (3 - 2 * t);
        return GLINT_STRENGTH * fade * fade * (0.35F + 0.65F * mirror) * (1 + PATH_STRENGTH * path);
    }

    private void drawShadows(Matrix4f m, Vec3 cam, float y, Camera camera, float partialTick) {
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, SHADOW);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (Entity entity : contacts.nearby()) {
            if (entity.isRemoved() || entity instanceof Projectile) continue;
            if (entity == camera.getEntity() && !camera.isDetached()) continue; // your own body is not drawn either
            Vec3 p = entity.getPosition(partialTick);
            double height = Math.max(0, p.y - VoidDimension.FLOOR_TOP);
            if (height > FloorContacts.SHADOW_HEIGHT) continue;
            float alpha = (float) (1 - height / FloorContacts.SHADOW_HEIGHT);
            float half = (float) (Math.max(0.5, entity.getBbWidth()) * 0.68 * (1 + height * 0.08));
            float cx = (float) (p.x - cam.x), cz = (float) (p.z - cam.z);
            flat(b, m, cx, cz, y, half, 0, 1, 1, 1, 1, alpha);
        }
        draw(b);
    }

    private void drawRipples(Matrix4f m, Vec3 cam, float y, long gameTime, float partialTick) {
        RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
        RenderSystem.setShaderTexture(0, RIPPLE);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (RippleField.Ring ring : contacts.ripples().rings()) {
            int frame = ring.frame(gameTime, partialTick);
            if (frame < 0) continue;
            float cx = (float) (ring.x() - cam.x), cz = (float) (ring.z() - cam.z);
            float fade = 1 - (float) Math.sqrt(cx * cx + cz * cz) / (float) FloorContacts.RANGE;
            if (fade <= 0) continue;
            float glow = RIPPLE_STRENGTH * fade;
            float u0 = frame / (float) RippleField.FRAMES, u1 = (frame + 1) / (float) RippleField.FRAMES;
            flat(b, m, cx, cz, y, RIPPLE_SIZE * 0.5F * ring.scale(), u0, u1, glow, glow, glow, 1);
        }
        draw(b);
    }

    private static void flat(BufferBuilder b, Matrix4f m, float cx, float cz, float y, float half, float u0, float u1,
                             float red, float green, float blue, float alpha) {
        red = VoidSkyRenderer.clamp(red);
        green = VoidSkyRenderer.clamp(green);
        blue = VoidSkyRenderer.clamp(blue);
        alpha = VoidSkyRenderer.clamp(alpha);
        b.addVertex(m, cx - half, y, cz - half).setUv(u0, 0).setColor(red, green, blue, alpha);
        b.addVertex(m, cx - half, y, cz + half).setUv(u0, 1).setColor(red, green, blue, alpha);
        b.addVertex(m, cx + half, y, cz + half).setUv(u1, 1).setColor(red, green, blue, alpha);
        b.addVertex(m, cx + half, y, cz - half).setUv(u1, 0).setColor(red, green, blue, alpha);
    }

    private static void draw(BufferBuilder b) {
        MeshData mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
    }
}
