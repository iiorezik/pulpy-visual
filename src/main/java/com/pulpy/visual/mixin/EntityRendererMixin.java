package com.pulpy.visual.mixin;

import com.pulpy.visual.fx.AmongUsModel;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Прячет ванильную модель игрока, когда включён Player Model (Among Us). */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void pulpy$hide(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        try {
            if (AmongUsModel.hidesVanilla(entity)) cir.setReturnValue(false);
        } catch (Throwable ignored) {
        }
    }
}
