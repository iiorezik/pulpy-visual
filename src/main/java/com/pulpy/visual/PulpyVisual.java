package com.pulpy.visual;

import com.pulpy.visual.fx.*;
import com.pulpy.visual.gui.PulpyScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PulpyVisual implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("PulpyVisual");
    private boolean wasMenuKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        register("tick", () -> ClientTickEvents.END_CLIENT_TICK.register(this::tick));
        register("hud", () -> HudRenderCallback.EVENT.register((ctx, tc) -> hud(ctx)));
        register("world", () -> WorldRenderEvents.AFTER_TRANSLUCENT.register(this::world));
        register("outline", () -> WorldRenderEvents.BLOCK_OUTLINE.register((c, o) -> !BlockOverlay.cancelsVanilla()));
        register("attack", () -> AttackEntityCallback.EVENT.register((p, w, h, e, hit) -> {
            if (w.isClient()) TargetEsp.setTarget(e);
            return ActionResult.PASS;
        }));
        LOG.info("Pulpy Visual загружен. Меню: Right Shift");
    }

    private static void register(String tag, Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            LOG.error("Не удалось подключить '{}' — эта часть отключена", tag, t);
        }
    }

    // ---------- тик ----------
    private void tick(MinecraftClient mc) {
        Safe.run("menu-key", () -> menuKey(mc));
        Safe.run(Module.FREELOOK, () -> Freelook.tick(mc));
        if (mc.player == null || mc.world == null) return;
        Safe.run(Module.FULLBRIGHT, () -> Fullbright.tick(mc));
        Safe.run(Module.JUMP_CIRCLES, () -> JumpCircles.tick(mc));
        Safe.run(Module.TARGET_ESP, () -> TargetEsp.tick(mc));
    }

    private void menuKey(MinecraftClient mc) {
        long win = GLFW.glfwGetCurrentContext();
        boolean down = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !wasMenuKey) {
            if (mc.currentScreen == null) mc.setScreen(new PulpyScreen());
            else if (mc.currentScreen instanceof PulpyScreen) mc.setScreen(null);
        }
        wasMenuKey = down;
    }

    // ---------- HUD ----------
    private void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        Safe.run(Module.FPS_COUNTER, () -> FpsCounter.render(ctx, mc));
        Safe.run(Module.ANIMATIONS, () -> Animations.hud(ctx, mc));
    }

    // ---------- мир ----------
    private void world(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        MatrixStack ms = ctx.matrixStack();
        VertexConsumerProvider vcp = ctx.consumers();
        if (ms == null || vcp == null) return;

        Safe.run("world", () -> {
            Frame f = new Frame(mc, ms, ms.peek().getPositionMatrix(),
                    vcp.getBuffer(RenderLayer.getDebugQuads()),
                    ctx.camera().getPos(),
                    ctx.tickCounter().getTickDelta(false));

            Safe.run(Module.BLOCK_OVERLAY, () -> BlockOverlay.render(f));
            Safe.run(Module.HIT_COLOR, () -> HitColor.render(f));
            Safe.run(Module.TARGET_ESP, () -> TargetEsp.render(f));
            Safe.run(Module.JUMP_CIRCLES, () -> JumpCircles.render(f));
            Safe.run(Module.PLAYER_MODEL, () -> AmongUsModel.render(f));
            Safe.run(Module.CHINA_HAT, () -> ChinaHat.render(f));
            Safe.run(Module.NIMBUS, () -> Nimbus.render(f));

            if (vcp instanceof VertexConsumerProvider.Immediate imm) {
                imm.draw(RenderLayer.getDebugQuads());
            }
        });
    }
}
