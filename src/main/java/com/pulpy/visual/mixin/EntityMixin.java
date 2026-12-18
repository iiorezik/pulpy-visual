package com.pulpy.visual.mixin;

import com.pulpy.visual.fx.Animations;
import com.pulpy.visual.fx.Freelook;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void pulpy$look(double dx, double dy, CallbackInfo ci) {
        try {
            if ((Object) this instanceof ClientPlayerEntity) {
                if (Freelook.consume(dx, dy) || Animations.consumeLook(dx, dy)) ci.cancel();
            }
        } catch (Throwable ignored) {
        }
    }
}
