package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class HitColor {
    public static final String[] NAMES = {"Красный", "Белый", "Розовый", "Голубой", "Фиолетовый"};
    private static final int[] RGB = {0xFF3B3B, 0xFFFFFF, 0xFF7AC8, 0x4FC3FF, 0xB070FF};

    private HitColor() {}

    public static int rgb() {
        return Colors.accent(0f, RGB[Math.floorMod(Config.hitColor, RGB.length)]);
    }

    public static void render(Frame f) {
        if (!Config.on(Module.HIT_COLOR)) return;
        int rgb = rgb();
        for (Entity e : f.mc().world.getEntities()) {
            if (!(e instanceof LivingEntity le) || le == f.mc().player) continue;
            if (le.hurtTime <= 0 || le.squaredDistanceTo(f.mc().player) > 4096) continue;

            float k = (float) le.hurtTime / Math.max(1, le.maxHurtTime);
            Vec3d p = le.getLerpedPos(f.delta());
            float w = le.getWidth() / 2f + 0.03f, h = le.getHeight() + 0.03f;
            float x = (float) (p.x - f.cam().x), y = (float) (p.y - f.cam().y), z = (float) (p.z - f.cam().z);
            Draw.box(f.vc(), f.m(), x - w, y - 0.01f, z - w, x + w, y + h, z + w, rgb, (int) (125 * k), false);
        }
    }
}
