package com.pulpy.visual.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Всё, что нужно для рисования в мире за один кадр. Вершины задаются относительно камеры. */
public record Frame(MinecraftClient mc, MatrixStack ms, Matrix4f m, VertexConsumer vc, Vec3d cam, float delta) {}
