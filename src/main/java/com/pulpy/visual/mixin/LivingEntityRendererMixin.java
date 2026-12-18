package com.pulpy.visual.mixin;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Убирает ванильную красную вспышку, чтобы вместо неё работал Hit Color. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "getOverlay", at = @At("HEAD"), cancellable = true)
    private static void pulpy$overlay(LivingEntityRenderState state, float whiteProgress, CallbackInfoReturnable<Integer> cir) {
        try {
            if (Config.on(Module.HIT_COLOR)) {
                cir.setReturnValue(OverlayTexture.packUv(OverlayTexture.getU(whiteProgress), OverlayTexture.getV(false)));
            }
        } catch (Throwable ignored) {
        }
    }
}
