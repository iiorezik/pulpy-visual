package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class Nimbus {
    private Nimbus() {}

    public static void render(Frame f) {
        if (!Config.on(Module.NIMBUS)) return;
        if (f.mc().options.getPerspective().isFirstPerson()) return;

        ClientPlayerEntity p = f.mc().player;
        Vec3d pos = p.getLerpedPos(f.delta());
        long now = System.currentTimeMillis();
        float x = (float) (pos.x - f.cam().x), z = (float) (pos.z - f.cam().z);
        float y = (float) (pos.y - f.cam().y + ChinaHat.headTop(p)) + 0.3f + 0.03f * (float) Math.sin(now / 600.0);

        int gold = Colors.accent(0f, 0xFFE27A);
        Draw.ring(f.vc(), f.m(), x, y, z, 0.25f, 0.33f, 40, gold, 235);
        Draw.band(f.vc(), f.m(), x, y, z, 0.33f, 0.02f, 40, gold, 235);
        Draw.band(f.vc(), f.m(), x, y, z, 0.25f, 0.02f, 40, gold, 235);
        Draw.ring(f.vc(), f.m(), x, y, z, 0.19f, 0.40f, 40, gold, 55);
    }
}
