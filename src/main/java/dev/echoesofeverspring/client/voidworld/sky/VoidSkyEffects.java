package dev.echoesofeverspring.client.voidworld.sky;

import dev.echoesofeverspring.client.voidworld.VoidPalette;
import dev.echoesofeverspring.client.voidworld.atmosphere.VoidLightmap;
import dev.echoesofeverspring.client.voidworld.floor.FloorContacts;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Everything the Void replaces about a vanilla dimension's look: the sky (drawn by {@link VoidSkyRenderer}), no clouds,
 * no rain or snow, no sunrise glow, no sun or moon, and its own lighting ({@link VoidLightmap}). Registered for the
 * {@code voidworld:the_void} effects id the dimension type names.
 */
public final class VoidSkyEffects extends DimensionSpecialEffects {
    private final VoidSkyRenderer renderer;

    public VoidSkyEffects(FloorContacts contacts) {
        // No cloud layer, no ground darkening, no vanilla sky, normal (not forced-bright) lightmap, directional shading.
        super(Float.NaN, false, SkyType.NONE, false, false);
        this.renderer = new VoidSkyRenderer(contacts);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 biomeFogColor, float brightness) {
        // Fixed: the Void has no day, and vanilla would darken this with the overworld's time.
        return new Vec3(VoidPalette.red(VoidPalette.MIST), VoidPalette.green(VoidPalette.MIST), VoidPalette.blue(VoidPalette.MIST));
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public @Nullable float[] getSunriseColor(float timeOfDay, float partialTicks) {
        return null;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelViewMatrix, Camera camera,
                             Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        // Where vanilla shows no sky (thick fog from a boss bar, inside lava or powder snow, Blindness, Darkness),
        // show none either: the cleared background is then the fog colour those effects chose.
        if (!isFoggy && !skyBlocked(camera)) {
            renderer.render(level, partialTick, modelViewMatrix, camera);
        }
        return true;
    }

    private static boolean skyBlocked(Camera camera) {
        FogType fluid = camera.getFluidInCamera();
        if (fluid == FogType.LAVA || fluid == FogType.POWDER_SNOW) return true;
        return camera.getEntity() instanceof LivingEntity living
                && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS));
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, double camX, double camY,
                                double camZ, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
        return true;
    }

    @Override
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float partialTick, LightTexture lightTexture, double camX,
                                     double camY, double camZ) {
        return true;
    }

    @Override
    public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
        // No rain splashes or rain sounds (the client's rain level mirrors the overworld's weather).
        return true;
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partialTicks, float skyDarken, float blockLightRedFlicker,
                                     float skyLight, int pixelX, int pixelY, Vector3f colors) {
        VoidLightmap.apply(colors, Minecraft.getInstance().gameRenderer.getDarkenWorldAmount(partialTicks));
    }

    public VoidSkyRenderer renderer() {
        return renderer;
    }
}
