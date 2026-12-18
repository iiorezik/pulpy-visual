package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;

public final class BlockOverlay {
    private BlockOverlay() {}

    public static boolean cancelsVanilla() {
        return Config.on(Module.BLOCK_OVERLAY);
    }

    public static void render(Frame f) {
        if (!Config.on(Module.BLOCK_OVERLAY)) return;
        HitResult hr = f.mc().crosshairTarget;
        if (!(hr instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = bhr.getBlockPos();
        BlockState st = f.mc().world.getBlockState(pos);
        VoxelShape shape = st.getOutlineShape(f.mc().world, pos);
        if (shape.isEmpty()) return;

        Box b = shape.getBoundingBox();
        float e = 0.002f;
        float x1 = (float) (pos.getX() + b.minX - f.cam().x) - e, x2 = (float) (pos.getX() + b.maxX - f.cam().x) + e;
        float y1 = (float) (pos.getY() + b.minY - f.cam().y) - e, y2 = (float) (pos.getY() + b.maxY - f.cam().y) + e;
        float z1 = (float) (pos.getZ() + b.minZ - f.cam().z) - e, z2 = (float) (pos.getZ() + b.maxZ - f.cam().z) + e;

        float pulse = 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 350.0);
        int rgb = Colors.accent(0f, 0xFFFFFF);
        int mode = Config.overlayMode;

        if (mode == 1 || mode == 2) Draw.box(f.vc(), f.m(), x1, y1, z1, x2, y2, z2, rgb, (int) (70 * pulse), false);
        if (mode == 0 || mode == 2) Draw.edges(f.vc(), f.m(), x1, y1, z1, x2, y2, z2, rgb, 235, 0.0125f);
    }
}
