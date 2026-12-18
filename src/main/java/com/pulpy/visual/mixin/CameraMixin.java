package com.pulpy.visual.mixin;

import com.pulpy.visual.fx.Animations;
import com.pulpy.visual.fx.Freelook;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Unique private boolean pulpy$swapped;
    @Unique private Entity pulpy$entity;
    @Unique private float pulpy$yaw, pulpy$pitch, pulpy$prevYaw, pulpy$prevPitch;

    @Inject(method = "update", at = @At("HEAD"))
    private void pulpy$head(BlockView area, Entity focused, boolean thirdPerson, boolean inverse, float tickDelta, CallbackInfo ci) {
        pulpy$swapped = false;
        try {
            if (!(focused instanceof ClientPlayerEntity)) return;
            Animations.applySmooth(focused);
            if (Freelook.active()) {
                pulpy$entity = focused;
                pulpy$yaw = focused.getYaw();
                pulpy$pitch = focused.getPitch();
                pulpy$prevYaw = focused.prevYaw;
                pulpy$prevPitch = focused.prevPitch;
                focused.setYaw(Freelook.yaw());
                focused.setPitch(Freelook.pitch());
                focused.prevYaw = Freelook.yaw();
                focused.prevPitch = Freelook.pitch();
                pulpy$swapped = true;
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void pulpy$tail(BlockView area, Entity focused, boolean thirdPerson, boolean inverse, float tickDelta, CallbackInfo ci) {
        try {
            if (pulpy$swapped && pulpy$entity != null) {
                pulpy$entity.setYaw(pulpy$yaw);
                pulpy$entity.setPitch(pulpy$pitch);
                pulpy$entity.prevYaw = pulpy$prevYaw;
                pulpy$entity.prevPitch = pulpy$prevPitch;
            }
        } catch (Throwable ignored) {
        } finally {
            pulpy$swapped = false;
            pulpy$entity = null;
        }
    }
}
