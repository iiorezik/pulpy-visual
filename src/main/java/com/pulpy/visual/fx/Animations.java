package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Плавный хотбар (скользящая рамка) и плавная камера (сглаживание мыши). */
public final class Animations {
    private static float slot = -1f;
    private static long lastHud = System.nanoTime();
    private static long lastCam = System.nanoTime();
    private static double pendYaw, pendPitch;

    private Animations() {}

    // ---------- камера ----------
    public static boolean consumeLook(double dx, double dy) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.on(Module.ANIMATIONS) || mc.currentScreen != null) return false;
        pendYaw += dx * 0.15;
        pendPitch += dy * 0.15;
        return true;
    }

    public static void applySmooth(Entity e) {
        long n = System.nanoTime();
        double dt = Math.min(0.1, (n - lastCam) / 1e9);
        lastCam = n;
        if (pendYaw == 0 && pendPitch == 0) return;

        double k = Config.on(Module.ANIMATIONS) ? 1 - Math.exp(-dt * 20) : 1.0;
        double sy = pendYaw * k, sp = pendPitch * k;
        pendYaw -= sy;
        pendPitch -= sp;
        if (Math.abs(pendYaw) < 0.01) { sy += pendYaw; pendYaw = 0; }
        if (Math.abs(pendPitch) < 0.01) { sp += pendPitch; pendPitch = 0; }

        e.setYaw(e.getYaw() + (float) sy);
        e.prevYaw += (float) sy;
        float np = MathHelper.clamp(e.getPitch() + (float) sp, -90f, 90f);
        float applied = np - e.getPitch();
        e.setPitch(np);
        e.prevPitch += applied;
    }

    // ---------- хотбар ----------
    public static void hud(DrawContext c, MinecraftClient mc) {
        if (!Config.on(Module.ANIMATIONS) || mc.options.hudHidden || mc.player == null) return;

        long n = System.nanoTime();
        float dt = Math.min(0.1f, (n - lastHud) / 1e9f);
        lastHud = n;

        float target = mc.player.getInventory().selectedSlot;
        if (slot < 0) slot = target;
        slot += (target - slot) * (1f - (float) Math.exp(-dt * 18f));

        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        int x = w / 2 - 91 - 1 + Math.round(slot * 20f);
        int y = h - 22 - 1;
        c.fill(x + 1, y + 1, x + 23, y + 23, 0x22FFFFFF);
        c.fill(x, y, x + 24, y + 1, 0xFFFFFFFF);
        c.fill(x, y + 23, x + 24, y + 24, 0xFFFFFFFF);
        c.fill(x, y, x + 1, y + 24, 0xFFFFFFFF);
        c.fill(x + 23, y, x + 24, y + 24, 0xFFFFFFFF);
    }
}
