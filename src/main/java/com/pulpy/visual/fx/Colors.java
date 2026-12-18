package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.util.math.MathHelper;

public final class Colors {
    private Colors() {}

    /** Радуга, если включён Rainbow, иначе исходный цвет. */
    public static int accent(float phase, int fallback) {
        if (Config.on(Module.RAINBOW)) {
            float h = ((System.currentTimeMillis() % 5000L) / 5000f + phase) % 1f;
            return MathHelper.hsvToRgb(h, 0.55f, 1f);
        }
        return fallback;
    }
}
