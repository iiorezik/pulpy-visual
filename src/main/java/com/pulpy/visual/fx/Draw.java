package com.pulpy.visual.fx;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

public final class Draw {
    private Draw() {}

    public static int r(int c) { return (c >> 16) & 255; }
    public static int g(int c) { return (c >> 8) & 255; }
    public static int b(int c) { return c & 255; }

    public static void quad(VertexConsumer v, Matrix4f m,
                            float ax, float ay, float az, float bx, float by, float bz,
                            float cx, float cy, float cz, float dx, float dy, float dz,
                            int r, int g, int b, int a) {
        v.vertex(m, ax, ay, az).color(r, g, b, a);
        v.vertex(m, bx, by, bz).color(r, g, b, a);
        v.vertex(m, cx, cy, cz).color(r, g, b, a);
        v.vertex(m, dx, dy, dz).color(r, g, b, a);
    }

    private static void face(VertexConsumer v, Matrix4f m, float s, int rgb, int a,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        quad(v, m, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz,
                (int) (r(rgb) * s), (int) (g(rgb) * s), (int) (b(rgb) * s), a);
    }

    public static void box(VertexConsumer v, Matrix4f m, float x1, float y1, float z1,
                           float x2, float y2, float z2, int rgb, int a, boolean shade) {
        float top = 1f, bot = shade ? .55f : 1f, ns = shade ? .8f : 1f, ew = shade ? .7f : 1f;
        face(v, m, bot, rgb, a, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        face(v, m, top, rgb, a, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        face(v, m, ns, rgb, a, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        face(v, m, ns, rgb, a, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        face(v, m, ew, rgb, a, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        face(v, m, ew, rgb, a, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
    }

    /** Каркас куба из тонких параллелепипедов. */
    public static void edges(VertexConsumer v, Matrix4f m, float x1, float y1, float z1,
                             float x2, float y2, float z2, int rgb, int a, float t) {
        float[] ys = {y1, y2}, zs = {z1, z2}, xs = {x1, x2};
        for (float y : ys) for (float z : zs) box(v, m, x1 - t, y - t, z - t, x2 + t, y + t, z + t, rgb, a, false);
        for (float x : xs) for (float z : zs) box(v, m, x - t, y1 - t, z - t, x + t, y2 + t, z + t, rgb, a, false);
        for (float x : xs) for (float y : ys) box(v, m, x - t, y - t, z1 - t, x + t, y + t, z2 + t, rgb, a, false);
    }

    /** Плоское кольцо. */
    public static void ring(VertexConsumer v, Matrix4f m, float cx, float cy, float cz,
                            float rin, float rout, int segs, int rgb, int a) {
        for (int i = 0; i < segs; i++) {
            double a0 = Math.PI * 2 * i / segs, a1 = Math.PI * 2 * (i + 1) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            quad(v, m, cx + c0 * rin, cy, cz + s0 * rin, cx + c0 * rout, cy, cz + s0 * rout,
                    cx + c1 * rout, cy, cz + s1 * rout, cx + c1 * rin, cy, cz + s1 * rin,
                    r(rgb), g(rgb), b(rgb), a);
        }
    }

    /** Вертикальная лента (цилиндр без крышек). */
    public static void band(VertexConsumer v, Matrix4f m, float cx, float cy, float cz,
                            float radius, float half, int segs, int rgb, int a) {
        for (int i = 0; i < segs; i++) {
            double a0 = Math.PI * 2 * i / segs, a1 = Math.PI * 2 * (i + 1) / segs;
            float x0 = cx + (float) Math.cos(a0) * radius, z0 = cz + (float) Math.sin(a0) * radius;
            float x1 = cx + (float) Math.cos(a1) * radius, z1 = cz + (float) Math.sin(a1) * radius;
            quad(v, m, x0, cy - half, z0, x0, cy + half, z0, x1, cy + half, z1, x1, cy - half, z1,
                    r(rgb), g(rgb), b(rgb), a);
        }
    }

    /** Конус: основание на высоте cy, вершина на cy + height. */
    public static void cone(VertexConsumer v, Matrix4f m, float cx, float cy, float cz,
                            float radius, float height, int segs, int rgb, int a) {
        for (int i = 0; i < segs; i++) {
            double a0 = Math.PI * 2 * i / segs, a1 = Math.PI * 2 * (i + 1) / segs;
            float x0 = cx + (float) Math.cos(a0) * radius, z0 = cz + (float) Math.sin(a0) * radius;
            float x1 = cx + (float) Math.cos(a1) * radius, z1 = cz + (float) Math.sin(a1) * radius;
            quad(v, m, x0, cy, z0, x1, cy, z1, cx, cy + height, cz, cx, cy + height, cz,
                    r(rgb), g(rgb), b(rgb), a);
        }
    }
}
