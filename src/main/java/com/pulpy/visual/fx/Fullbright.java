package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Клиентский эффект ночного зрения (на сервер ничего не отправляется). */
public final class Fullbright {
    private static boolean applied;

    private Fullbright() {}

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (Config.on(Module.FULLBRIGHT)) {
            StatusEffectInstance cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 400) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1600, 0, false, false, false));
                applied = true;
            }
        } else if (applied) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            applied = false;
        }
    }
}
