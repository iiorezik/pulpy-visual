package com.pulpy.visual.gui;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import com.pulpy.visual.PulpyVisual;
import com.pulpy.visual.fx.HitColor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Меню Pulpy Visual. Клики читаются напрямую из GLFW, поэтому меню работает
 * одинаково во всех версиях (в 1.21.9+ у Screen изменились сигнатуры мыши).
 */
public class PulpyScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private final float[] hover = new float[Module.values().length];
    private final float[] active = new float[Module.values().length];
    private boolean wasL, wasR, primed;
    private long lastNs = System.nanoTime();
    private float ease = 0f;

    public PulpyScreen() {
        super(Text.literal("Pulpy Visual"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float d) {
        // свой прозрачный фон рисуется в render()
    }

    @Override
    public void removed() {
        Config.save();
    }

    // ---------- цвета ----------
    private int col(int argb) {
        int a = (int) ((argb >>> 24) * ease);
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Для текста: альфа не должна падать ниже порога, иначе игра рисует его непрозрачным. */
    private int tcol(int argb) {
        int a = Math.max(8, (int) ((argb >>> 24) * ease));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    private static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 24; s >= 0; s -= 8) {
            int ca = (a >>> s) & 255, cb = (b >>> s) & 255;
            r |= ((int) (ca + (cb - ca) * t) & 255) << s;
        }
        return r;
    }

    /** Прямоугольник со скруглёнными (срезанными) углами и рамкой. */
    private static void box(DrawContext c, int x, int y, int w, int h, int bg, int border) {
        c.fill(x + 1, y, x + w - 1, y + h, bg);
        c.fill(x, y + 1, x + w, y + h - 1, bg);
        c.fill(x + 1, y, x + w - 1, y + 1, border);
        c.fill(x + 1, y + h - 1, x + w - 1, y + h, border);
        c.fill(x, y + 1, x + 1, y + h - 1, border);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, border);
    }

    private String trim(String s, int maxW) {
        if (textRenderer.getWidth(s) <= maxW) return s;
        return textRenderer.trimToWidth(s, Math.max(0, maxW - textRenderer.getWidth("…"))) + "…";
    }

    private String desc(Module m) {
        if (Config.broken(m)) return "Недоступно в этой версии";
        return switch (m) {
            case HIT_COLOR -> "Цвет: " + HitColor.NAMES[Math.floorMod(Config.hitColor, 5)] + " (ПКМ)";
            case BLOCK_OVERLAY -> "Режим: " + new String[]{"обводка", "заливка", "оба"}[Math.floorMod(Config.overlayMode, 3)] + " (ПКМ)";
            default -> m.desc;
        };
    }

    // ---------- рендер ----------
    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        try {
            draw(c, mx, my);
        } catch (Throwable t) {
            PulpyVisual.LOG.error("Ошибка в меню — меню закрыто", t);
            if (client != null) client.setScreen(null);
        }
    }

    private void draw(DrawContext c, int mx, int my) {
        long now = System.currentTimeMillis();
        long nn = System.nanoTime();
        float dt = Math.min(0.1f, (nn - lastNs) / 1e9f);
        lastNs = nn;
        float k = 1f - (float) Math.exp(-dt * 16f);

        float o = Math.min(1f, (now - opened) / 240f);
        ease = 1f - (1f - o) * (1f - o) * (1f - o);

        int pw = Math.min(468, width - 16);
        int ph = Math.min(334, height - 12);
        int px = (width - pw) / 2;
        int py = (height - ph) / 2 + Math.round((1f - ease) * 12f);

        // лёгкое затемнение всего экрана
        c.fill(0, 0, width, height, col(0x58000000));

        // сакура позади панели
        Sakura.draw(c, px, py, pw, ph, width, height, ease, now);

        // полупрозрачная панель
        box(c, px, py, pw, ph, col(0xA8000000), col(0x66FFFFFF));

        // заголовок
        String title = "PULPY VISUAL";
        int tw = 0;
        for (char ch : title.toCharArray()) tw += textRenderer.getWidth(String.valueOf(ch)) + 2;
        tw -= 2;
        int tx = px + (pw - tw) / 2;
        for (char ch : title.toCharArray()) {
            String s = String.valueOf(ch);
            c.drawText(textRenderer, s, tx, py + 10, tcol(0xFFFFFFFF), false);
            tx += textRenderer.getWidth(s) + 2;
        }
        Sakura.blossom(c, px + (pw - tw) / 2 - 14, py + 13, 4, ease);
        Sakura.blossom(c, px + (pw + tw) / 2 + 14, py + 13, 4, ease);
        String sub = "визуальный клиент · 1.21.4 – 1.21.11";
        c.drawText(textRenderer, sub, px + (pw - textRenderer.getWidth(sub)) / 2, py + 24, tcol(0xFF8C8C8C), false);
        c.fill(px + 16, py + 38, px + pw - 16, py + 39, col(0x40FFFFFF));

        // мышь
        long win = GLFW.glfwGetCurrentContext();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (!primed) { wasL = l; wasR = r; primed = true; }
        boolean clickL = l && !wasL, clickR = r && !wasR;
        wasL = l;
        wasR = r;

        // карточки
        Module[] mods = Module.values();
        int rows = (mods.length + 1) / 2, gap = 6;
        int top = py + 46, bottom = py + ph - 26;
        int ch = Math.max(18, Math.min(36, (bottom - top - gap * (rows - 1)) / rows));
        int cw = (pw - 24 - 8) / 2;

        for (int i = 0; i < mods.length; i++) {
            Module m = mods[i];
            int x = px + 12 + (i % 2) * (cw + 8);
            int y = top + (i / 2) * (ch + gap);
            boolean h = mx >= x && mx < x + cw && my >= y && my < y + ch;

            hover[i] += ((h ? 1f : 0f) - hover[i]) * k;
            active[i] += ((Config.raw(m) ? 1f : 0f) - active[i]) * k;
            if (h && clickL) Config.toggle(m);
            if (h && clickR) Config.cycle(m);

            float hv = hover[i], ac = active[i];
            int bg = mix(mix(0x1CFFFFFF, 0x30FFFFFF, hv), 0x3CFFFFFF, ac);
            int bd = mix(0x30FFFFFF, 0xC0FFFFFF, ac * 0.8f + hv * 0.2f);
            box(c, x, y, cw, ch, col(bg), col(bd));

            int nameCol = mix(0xFFB4B4B4, 0xFFFFFFFF, Math.max(ac, hv * 0.6f));
            int descCol = mix(0xFF7A7A7A, 0xFFA8A8A8, ac);
            int textMax = cw - 14 - 40;
            if (ch >= 28) {
                c.drawText(textRenderer, m.title, x + 8, y + 7, tcol(nameCol), false);
                c.drawText(textRenderer, trim(desc(m), textMax), x + 8, y + ch - 15, tcol(descCol), false);
            } else {
                c.drawText(textRenderer, trim(m.title, textMax), x + 8, y + (ch - 8) / 2, tcol(nameCol), false);
            }

            // переключатель
            int sx = x + cw - 32, sy = y + (ch - 10) / 2;
            box(c, sx, sy, 22, 10, col(mix(0x40000000, 0xFFFFFFFF, ac)), col(mix(0x70FFFFFF, 0xFFFFFFFF, ac)));
            int kx = sx + 2 + Math.round(ac * 12f);
            c.fill(kx, sy + 2, kx + 6, sy + 8, col(mix(0xFFB0B0B0, 0xFF0B0B0B, ac)));

            // образец цвета для Hit Color
            if (m == Module.HIT_COLOR) {
                c.fill(sx - 13, sy + 1, sx - 3, sy + 9, col(0xAAFFFFFF));
                c.fill(sx - 12, sy + 2, sx - 4, sy + 8, col(0xFF000000 | HitColor.rgb()));
            }
        }

        // подсказка
        String hint = "ЛКМ — вкл/выкл   ·   ПКМ — настройка   ·   Right Shift — закрыть";
        hint = trim(hint, pw - 20);
        c.drawText(textRenderer, hint, px + (pw - textRenderer.getWidth(hint)) / 2, py + ph - 17, tcol(0xFF6F6F6F), false);
    }
}
