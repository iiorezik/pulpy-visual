package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class TargetEsp {
    private static LivingEntity target;
    private static long lastHit;

    private TargetEsp() {}

    public static void setTarget(Entity e) {
        if (e instanceof LivingEntity le) {
            target = le;
            lastHit = System.currentTimeMillis();
        }
    }

    public static void tick(MinecraftClient mc) {
        if (target != null && (!target.isAlive() || target.isRemoved()
                || System.currentTimeMillis() - lastHit > 5000L)) {
            target = null;
        }
    }

    public static void render(Frame f) {
        if (!Config.on(Module.TARGET_ESP) || target == null) return;

        long now = System.currentTimeMillis();
        Vec3d p = target.getLerpedPos(f.delta());
        float x = (float) (p.x - f.cam().x), y = (float) (p.y - f.cam().y), z = (float) (p.z - f.cam().z);
        float h = target.getHeight();
        float radius = target.getWidth() * 0.75f + 0.2f;

        double t = (now % 1800L) / 1800.0;
        for (int i = 0; i < 6; i++) {
            double tt = t - i * 0.035;
            float phase = (float) (0.5 + 0.5 * Math.sin(tt * Math.PI * 2));
            int a = (int) (215 * (1 - i / 6.0));
            int rgb = Colors.accent(i * 0.03f, 0xFFFFFF);
            Draw.band(f.vc(), f.m(), x, y + phase * h, z, radius, 0.03f, 48, rgb, a);
        }

        for (int k = 0; k < 3; k++) {
            double ang = now / 500.0 + k * Math.PI * 2 / 3;
            float ox = (float) Math.cos(ang) * radius, oz = (float) Math.sin(ang) * radius;
            float oy = h * (0.5f + 0.4f * (float) Math.sin(now / 700.0 + k * 2));
            int rgb = Colors.accent(k * 0.15f, 0xFFFFFF);
            Draw.box(f.vc(), f.m(), x + ox - 0.05f, y + oy - 0.05f, z + oz - 0.05f,
                    x + ox + 0.05f, y + oy + 0.05f, z + oz + 0.05f, rgb, 235, false);
        }
    }
}
