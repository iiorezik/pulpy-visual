package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public final class Freelook {
    private static boolean active;
    private static float yaw, pitch;

    private Freelook() {}

    public static boolean active() {
        return active && Config.on(Module.FREELOOK);
    }

    public static float yaw() { return yaw; }
    public static float pitch() { return pitch; }

    public static void tick(MinecraftClient mc) {
        boolean want = Config.on(Module.FREELOOK)
                && mc.player != null
                && mc.currentScreen == null
                && GLFW.glfwGetKey(GLFW.glfwGetCurrentContext(), GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS;
        if (want && !active) {
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
        }
        active = want;
    }

    /** Поглощает движение мыши, пока Alt зажат. */
    public static boolean consume(double dx, double dy) {
        if (!active()) return false;
        yaw += (float) (dx * 0.15);
        pitch = MathHelper.clamp(pitch + (float) (dy * 0.15), -90f, 90f);
        return true;
    }
}
