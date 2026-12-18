package dev.echoesofeverspring.client.voidworld.atmosphere;

import dev.echoesofeverspring.client.voidworld.VoidPalette;
import dev.echoesofeverspring.world.voidworld.VoidDimension;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

/**
 * Fog and music in the Void. Each handler acts only while the client is in the Void, and steps aside whenever vanilla
 * has a reason to take over: a fluid round the camera, Blindness or Darkness, or a boss bar asking for world fog.
 */
public final class VoidAtmosphere {
    private VoidAtmosphere() {}

    /** Background and fog colour: the mist at the horizon, so distant geometry melts exactly into the waterline. */
    public static void fogColor(ViewportEvent.ComputeFogColor event) {
        if (!inOpenVoid(event.getCamera())) return;
        // A boss bar's "darken screen" darkens the fog the way vanilla would (red 0.7, green and blue 0.6).
        float darken = event.getRenderer().getDarkenWorldAmount((float) event.getPartialTick());
        event.setRed(VoidPalette.red(VoidPalette.MIST) * (1 - 0.3F * darken));
        event.setGreen(VoidPalette.green(VoidPalette.MIST) * (1 - 0.4F * darken));
        event.setBlue(VoidPalette.blue(VoidPalette.MIST) * (1 - 0.4F * darken));
    }

    /** Terrain fog: nothing inside {@link FogProfile#CLEAR_RADIUS}; only the last stretch fades into the mist. */
    public static void fogDistance(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || event.getType() != FogType.NONE) return;
        if (!inOpenVoid(event.getCamera())) return;
        if (Minecraft.getInstance().gui.getBossOverlay().shouldCreateWorldFog()) return;
        FogProfile fog = FogProfile.forRenderDistance(event.getFarPlaneDistance());
        event.setNearPlaneDistance(fog.start());
        event.setFarPlaneDistance(fog.end());
        event.setCanceled(true); // the event's distances apply only when it is cancelled
    }

    /**
     * Silence instead of the creative or survival soundtrack. Runs first (highest priority), so anything else, such
     * as a boss fight's own music, can still choose a track afterwards.
     */
    public static void music(SelectMusicEvent event) {
        if (VoidDimension.is(Minecraft.getInstance().level)) event.setMusic(null);
    }

    private static boolean inOpenVoid(Camera camera) {
        if (!VoidDimension.is(Minecraft.getInstance().level)) return false;
        if (camera.getFluidInCamera() != FogType.NONE) return false;
        return !(camera.getEntity() instanceof LivingEntity living)
                || !(living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS));
    }
}
