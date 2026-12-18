package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class ChinaHat {
    private ChinaHat() {}

    public static double headTop(ClientPlayerEntity p) {
        if (Config.on(Module.PLAYER_MODEL)) return p.isSneaking() ? 1.3 : 1.42;
        return p.getHeight();
    }

    public static void render(Frame f) {
        if (!Config.on(Module.CHINA_HAT)) return;
        if (f.mc().options.getPerspective().isFirstPerson()) return;

        ClientPlayerEntity p = f.mc().player;
        Vec3d pos = p.getLerpedPos(f.delta());
        float x = (float) (pos.x - f.cam().x), z = (float) (pos.z - f.cam().z);
        float y = (float) (pos.y - f.cam().y + headTop(p)) - 0.04f;

        int rgb = Colors.accent(0f, 0xF2F2F2);
        Draw.cone(f.vc(), f.m(), x, y, z, 0.62f, 0.3f, 36, rgb, 150);
        Draw.ring(f.vc(), f.m(), x, y, z, 0.58f, 0.64f, 36, Colors.accent(0.2f, 0xFFFFFF), 235);
        Draw.ring(f.vc(), f.m(), x, y + 0.1f, z, 0.35f, 0.37f, 30, Colors.accent(0.1f, 0xBEBEBE), 200);
    }
}
