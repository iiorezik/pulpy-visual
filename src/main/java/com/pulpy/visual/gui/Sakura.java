package com.pulpy.visual.gui;

import net.minecraft.client.gui.DrawContext;

/** Чёрно-белая пиксельная сакура по бокам меню + падающие лепестки. */
public final class Sakura {
    // x1, y1, x2, y2, толщина (x — вправо от края панели наружу, y — вниз)
    private static final int[][] LINES = {
            {-10, 0, 22, -4, 2}, {22, -4, 40, 4, 2}, {40, 4, 58, -2, 2}, {58, -2, 78, 6, 2}, {78, 6, 98, 2, 1},
            {22, -4, 30, -16, 1}, {30, -16, 40, -24, 1}, {58, -2, 66, -14, 1}, {66, -14, 72, -26, 1},
            {78, 6, 88, 18, 1}, {40, 4, 44, 16, 1}
    };
    // x, y, радиус цветка
    private static final int[][] FLOWERS = {
            {22, -4, 5}, {40, -24, 5}, {40, 4, 6}, {72, -26, 4}, {58, -2, 5},
            {88, 18, 4}, {98, 2, 5}, {44, 16, 4}, {66, -14, 4}, {78, 6, 5}
    };

    private Sakura() {}

    private static int A(int argb, float k) {
        int a = Math.max(0, Math.min(255, (int) ((argb >>> 24) * k)));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    public static void draw(DrawContext c, int px, int py, int pw, int ph, int sw, int sh, float a, long now) {
        for (int side = -1; side <= 1; side += 2) {
            int ax = side < 0 ? px + 2 : px + pw - 2;
            branch(c, ax, py + 34, side, 1, a);
            branch(c, ax, py + ph - 34, side, -1, a);
        }
        petals(c, px, pw, sw, sh, a, now);
    }

    private static void branch(DrawContext c, int ax, int ay, int side, int flip, float a) {
        int branchCol = A(0xFF7C7C7C, a);
        for (int[] l : LINES) {
            line(c, ax + side * l[0], ay + flip * l[1], ax + side * l[2], ay + flip * l[3], l[4], branchCol);
        }
        for (int[] f : FLOWERS) {
            blossom(c, ax + side * f[0], ay + flip * f[1], f[2], a);
        }
    }

    private static void line(DrawContext c, int x1, int y1, int x2, int y2, int w, int col) {
        int dx = x2 - x1, dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) steps = 1;
        for (int i = 0; i <= steps; i++) {
            int x = x1 + dx * i / steps, y = y1 + dy * i / steps;
            c.fill(x, y, x + w, y + w, col);
        }
    }

    private static void disc(DrawContext c, int cx, int cy, int rad, int col) {
        for (int dy = -rad; dy <= rad; dy++) {
            int dx = (int) Math.floor(Math.sqrt(rad * rad - dy * dy) + 0.5);
            c.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, col);
        }
    }

    /** Цветок сакуры из пяти лепестков. */
    public static void blossom(DrawContext c, int cx, int cy, int r, float a) {
        int pr = Math.max(2, Math.round(r * 0.55f));
        double dist = r * 0.65;
        int[] px = new int[5], py = new int[5];
        for (int i = 0; i < 5; i++) {
            double ang = Math.toRadians(-90 + i * 72);
            px[i] = cx + (int) Math.round(Math.cos(ang) * dist);
            py[i] = cy + (int) Math.round(Math.sin(ang) * dist);
        }
        for (int i = 0; i < 5; i++) disc(c, px[i], py[i], pr + 1, A(0xFF8E8E8E, a));
        for (int i = 0; i < 5; i++) disc(c, px[i], py[i], pr, A(0xFFF2F2F2, a));
        disc(c, cx, cy, 1, A(0xFF2A2A2A, a));
        c.fill(cx, cy - 2, cx + 1, cy - 1, A(0xFFBDBDBD, a));
        c.fill(cx + 2, cy, cx + 3, cy + 1, A(0xFFBDBDBD, a));
        c.fill(cx - 2, cy, cx - 1, cy + 1, A(0xFFBDBDBD, a));
    }

    private static void petals(DrawContext c, int px, int pw, int sw, int sh, float a, long now) {
        double t = now / 1000.0;
        for (int i = 0; i < 28; i++) {
            boolean left = i % 2 == 0;
            int zone = (i * 53) % 92;
            double speed = 16 + (i % 5) * 5;
            double y = ((t * speed + i * 131) % (sh + 24)) - 12;
            double x = (left ? px - 6 - zone : px + pw + 6 + zone) + Math.sin(t * 0.8 + i) * 12;
            int xi = (int) x, yi = (int) y;
            if (xi < 0 || xi > sw - 3) continue;
            int col = A(0xFFF4F4F4, a * 0.85f);
            if (Math.sin(t * 2 + i) > 0) c.fill(xi, yi, xi + 3, yi + 2, col);
            else c.fill(xi, yi, xi + 2, yi + 3, col);
            c.fill(xi + 1, yi + 1, xi + 2, yi + 2, A(0xFFB0B0B0, a * 0.8f));
        }
    }
}
