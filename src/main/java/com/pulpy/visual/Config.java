package com.pulpy.visual;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<Module, Boolean> STATE = new EnumMap<>(Module.class);
    private static final Set<Module> BROKEN = EnumSet.noneOf(Module.class);

    public static int hitColor = 0;
    public static int overlayMode = 2; // 0 обводка, 1 заливка, 2 оба

    private Config() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pulpy_visual.json");
    }

    /** Включён ли переключатель в меню (даже если модуль сломан). */
    public static boolean raw(Module m) {
        return STATE.getOrDefault(m, false);
    }

    /** Включён и работает. */
    public static boolean on(Module m) {
        return raw(m) && !BROKEN.contains(m);
    }

    public static boolean broken(Module m) {
        return BROKEN.contains(m);
    }

    public static void markBroken(Module m) {
        if (m != null) BROKEN.add(m);
    }

    public static void toggle(Module m) {
        STATE.put(m, !raw(m));
        save();
    }

    public static void cycle(Module m) {
        if (m == Module.HIT_COLOR) hitColor = (hitColor + 1) % 5;
        else if (m == Module.BLOCK_OVERLAY) overlayMode = (overlayMode + 1) % 3;
        else return;
        save();
    }

    public static void load() {
        try {
            Path p = path();
            if (!Files.exists(p)) return;
            JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Module m : Module.values()) {
                if (o.has(m.name())) STATE.put(m, o.get(m.name()).getAsBoolean());
            }
            if (o.has("hitColor")) hitColor = Math.floorMod(o.get("hitColor").getAsInt(), 5);
            if (o.has("overlayMode")) overlayMode = Math.floorMod(o.get("overlayMode").getAsInt(), 3);
        } catch (Throwable t) {
            PulpyVisual.LOG.warn("Не удалось прочитать конфиг, используются значения по умолчанию", t);
        }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            for (Module m : Module.values()) o.addProperty(m.name(), raw(m));
            o.addProperty("hitColor", hitColor);
            o.addProperty("overlayMode", overlayMode);
            Files.writeString(path(), GSON.toJson(o));
        } catch (Throwable t) {
            PulpyVisual.LOG.warn("Не удалось сохранить конфиг", t);
        }
    }
}
