package com.pulpy.visual;

import java.util.HashSet;
import java.util.Set;

/**
 * Защита от вылетов: если код модуля падает (например, в этой версии игры изменился API),
 * модуль один раз логируется и отключается, а игра продолжает работать.
 */
public final class Safe {
    private static final Set<String> DEAD = new HashSet<>();

    private Safe() {}

    public static void run(Module m, Runnable r) {
        String tag = m.name();
        if (DEAD.contains(tag)) return;
        try {
            r.run();
        } catch (Throwable t) {
            DEAD.add(tag);
            Config.markBroken(m);
            PulpyVisual.LOG.error("Модуль {} отключён из-за ошибки (возможно, несовместимая версия игры)", m.title, t);
        }
    }

    public static void run(String tag, Runnable r) {
        if (DEAD.contains(tag)) return;
        try {
            r.run();
        } catch (Throwable t) {
            DEAD.add(tag);
            PulpyVisual.LOG.error("Часть '{}' отключена из-за ошибки", tag, t);
        }
    }
}
