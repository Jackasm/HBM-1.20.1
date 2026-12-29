package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineCompressorCompact;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class RenderCompressorCompact implements BlockEntityRenderer<TileEntityMachineCompressorCompact> {
    public RenderCompressorCompact(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(@NotNull TileEntityMachineCompressorCompact tile, float partialTicks,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        switch (tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case SOUTH -> pose.mulPose(Axis.YP.rotationDegrees(90));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(180));
            case NORTH -> pose.mulPose(Axis.YP.rotationDegrees(270));
            default -> {}
        }
        HBMResourceManager.compressor_compact.renderAll(pose, buffer, HBMResourceManager.compressor_compact_tex, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityMachineCompressorCompact tile) { return true; }

    @Override
    public int getViewDistance() { return 256; }
}
