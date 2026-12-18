package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Рисует члена экипажа Among Us вместо модели игрока (только вид от третьего лица). */
public final class AmongUsModel {
    private static final int BODY = 0xC51111;
    private static final int DARK = 0x7A0838;
    private static final int VISOR = 0x95CADC;

    private AmongUsModel() {}

    public static boolean hidesVanilla(Entity e) {
        return Config.on(Module.PLAYER_MODEL) && e == MinecraftClient.getInstance().player;
    }

    public static void render(Frame f) {
        if (!Config.on(Module.PLAYER_MODEL)) return;
        if (f.mc().options.getPerspective().isFirstPerson()) return;

        ClientPlayerEntity p = f.mc().player;
        float d = f.delta();
        Vec3d pos = p.getLerpedPos(d);
        float yaw = MathHelper.lerpAngleDegrees(d, p.prevBodyYaw, p.bodyYaw);

        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y, pos.z - f.cam().z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        Matrix4f m = ms.peek().getPositionMatrix();

        float sneak = p.isSneaking() ? -0.1f : 0f;
        // тело + купол
        Draw.box(f.vc(), m, -0.30f, 0.30f + sneak, -0.22f, 0.30f, 1.25f + sneak, 0.22f, BODY, 255, true);
        Draw.box(f.vc(), m, -0.26f, 1.25f + sneak, -0.18f, 0.26f, 1.40f + sneak, 0.18f, BODY, 255, true);
        // рюкзак
        Draw.box(f.vc(), m, -0.20f, 0.50f + sneak, -0.36f, 0.20f, 1.05f + sneak, -0.22f, DARK, 255, true);
        // визор
        Draw.box(f.vc(), m, -0.24f, 0.85f + sneak, 0.22f, 0.24f, 1.18f + sneak, 0.30f, VISOR, 255, true);
        Draw.box(f.vc(), m, 0.05f, 1.05f + sneak, 0.30f, 0.20f, 1.14f + sneak, 0.31f, 0xFFFFFF, 255, false);

        // ноги
        float swing = p.limbAnimator.getPos(d);
        float speed = Math.min(1f, p.limbAnimator.getSpeed(d));
        float ang = (float) Math.sin(swing * 0.6662f) * speed;
        for (int s = -1; s <= 1; s += 2) {
            ms.push();
            ms.translate(s * 0.15f, 0.36f + sneak, 0f);
            ms.multiply(RotationAxis.POSITIVE_X.rotation(ang * s));
            Matrix4f lm = ms.peek().getPositionMatrix();
            Draw.box(f.vc(), lm, -0.12f, -0.36f, -0.15f, 0.12f, 0f, 0.15f, BODY, 255, true);
            ms.pop();
        }
        ms.pop();
    }
}
