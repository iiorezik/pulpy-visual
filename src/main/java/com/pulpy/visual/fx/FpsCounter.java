package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class FpsCounter {
    private FpsCounter() {}

    public static void render(DrawContext c, MinecraftClient mc) {
        if (!Config.on(Module.FPS_COUNTER) || mc.options.hudHidden) return;
        String s = mc.getCurrentFps() + " FPS";
        int w = mc.textRenderer.getWidth(s);
        int x = 4, y = 4;
        c.fill(x, y, x + w + 10, y + 14, 0x88000000);
        c.fill(x, y, x + w + 10, y + 1, 0x55FFFFFF);
        c.fill(x, y + 13, x + w + 10, y + 14, 0x55FFFFFF);
        c.fill(x, y, x + 1, y + 14, 0x55FFFFFF);
        c.fill(x + w + 9, y, x + w + 10, y + 14, 0x55FFFFFF);
        c.drawText(mc.textRenderer, s, x + 5, y + 3, 0xFFFFFFFF, false);
    }
}
