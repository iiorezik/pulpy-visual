package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public final class JumpCircles {
    private record Circle(double x, double y, double z, long t) {}

    private static final List<Circle> LIST = new ArrayList<>();
    private static boolean wasGround = true;

    private JumpCircles() {}

    public static void tick(MinecraftClient mc) {
        if (!Config.on(Module.JUMP_CIRCLES)) {
            LIST.clear();
            return;
        }
        ClientPlayerEntity p = mc.player;
        boolean g = p.isOnGround();
        if (wasGround && !g && p.getVelocity().y > 0.1) {
            LIST.add(new Circle(p.getX(), p.getY(), p.getZ(), System.currentTimeMillis()));
        }
        wasGround = g;
    }

    public static void render(Frame f) {
        if (!Config.on(Module.JUMP_CIRCLES)) return;
        long now = System.currentTimeMillis();
        LIST.removeIf(c -> now - c.t() > 1000L);
        for (Circle c : LIST) {
            float prog = (now - c.t()) / 1000f;
            float ease = 1f - (1f - prog) * (1f - prog);
            float r = 0.25f + 1.6f * ease;
            int a = (int) (210 * (1f - prog));
            int rgb = Colors.accent(prog * 0.3f, 0xFFFFFF);
            float x = (float) (c.x() - f.cam().x), y = (float) (c.y() - f.cam().y) + 0.02f, z = (float) (c.z() - f.cam().z);
            Draw.ring(f.vc(), f.m(), x, y, z, Math.max(0f, r - 0.09f), r, 40, rgb, a);
            Draw.ring(f.vc(), f.m(), x, y, z, Math.max(0f, r - 0.22f), Math.max(0f, r - 0.16f), 40, rgb, a / 3);
        }
    }
}
