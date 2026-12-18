package dev.echoesofeverspring.client.voidworld.atmosphere;

/**
 * Where world fog starts and ends in the Void. Fog is one global shader setting, so it also fades entities and
 * particles: it never starts within {@link #CLEAR_RADIUS} of the camera unless the render distance is too short to
 * allow it, and it only exists to melt the last stretch of geometry into the horizon.
 */
public record FogProfile(float start, float end) {
    /** Boss fights happen inside this radius; nothing in it is fogged. */
    public static final float CLEAR_RADIUS = 64.0F;
    /** Narrowest fade allowed, so geometry never pops at the render distance. */
    public static final float MIN_FADE = 8.0F;

    /** @param renderDistance the far fog distance vanilla computed, in blocks (the render distance, at least 32) */
    public static FogProfile forRenderDistance(float renderDistance) {
        float end = Math.max(renderDistance, 32.0F);
        float start = Math.max(CLEAR_RADIUS, end * 0.7F);
        start = Math.min(start, end - MIN_FADE);
        return new FogProfile(start, end);
    }
}
