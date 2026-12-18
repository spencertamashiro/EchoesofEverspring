package dev.echoesofeverspring.client.mixin;

import dev.echoesofeverspring.client.gui.container.ContainerDecor;
import dev.echoesofeverspring.client.gui.skin.GuiSkin;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Swaps the texture/sprite id at the two lowest GuiGraphics entry points that every container panel
 * and HUD sprite draw funnels through. Coordinates, UVs and sizes are untouched. Targets are vanilla
 * (Minecraft 1.21.1) methods only; no third-party internals are mixed into.
 */
@Mixin(GuiGraphics.class)
abstract class GuiGraphicsSkinMixin {
    @ModifyVariable(method = {
        "innerBlit(Lnet/minecraft/resources/ResourceLocation;IIIIIFFFF)V",
        "innerBlit(Lnet/minecraft/resources/ResourceLocation;IIIIIFFFFFFFF)V"
    }, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ResourceLocation everspring_gui$texture(ResourceLocation texture) {
        return GuiSkin.texture(texture);
    }

    @ModifyVariable(method = {
        "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIII)V",
        "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIIII)V"
    }, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ResourceLocation everspring_gui$sprite(ResourceLocation sprite) {
        return GuiSkin.sprite(sprite);
    }

    @ModifyVariable(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;FFIZ)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int everspring_gui$formattedLabel(int color, Font font, FormattedCharSequence text, float x, float y, int original, boolean shadow) {
        return ContainerDecor.labelColor(color, shadow);
    }

    @ModifyVariable(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int everspring_gui$stringLabel(int color, Font font, String text, float x, float y, int original, boolean shadow) {
        return ContainerDecor.labelColor(color, shadow);
    }
}
