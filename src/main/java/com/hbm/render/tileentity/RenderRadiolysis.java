package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineRadiolysis;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class RenderRadiolysis implements BlockEntityRenderer<TileEntityMachineRadiolysis> {
    public RenderRadiolysis(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(@NotNull TileEntityMachineRadiolysis tile, float partialTicks,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        switch (tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> pose.mulPose(Axis.YP.rotationDegrees(180));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(90));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(270));
            default -> {}
        }
        HBMResourceManager.radiolysis.renderAll(pose, buffer, HBMResourceManager.radiolysis_tex, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityMachineRadiolysis tile) { return true; }

    @Override
    public int getViewDistance() { return 256; }
}
