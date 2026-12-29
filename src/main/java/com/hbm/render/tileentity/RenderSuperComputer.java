package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineSuperComputer;
import com.hbm.blocks.BlockDummyable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class RenderSuperComputer implements BlockEntityRenderer<TileEntityMachineSuperComputer> {
    public RenderSuperComputer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(@NotNull TileEntityMachineSuperComputer tile, float partialTicks,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        switch (tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case SOUTH -> pose.mulPose(Axis.YP.rotationDegrees(180));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(270));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(90));
            default -> {}
        }
        var model = HBMResourceManager.supercomputer;
        model.renderPart(pose, buffer, "Computer", HBMResourceManager.supercomputer_tex, light, overlay);
        float offset = tile.getLevel() == null ? 0 : -((tile.getLevel().getGameTime() % 20) + partialTicks) / 20F;
        float tint = tile.didProcess ? 1F : 0F;
        model.renderPartFluid(pose, buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.supercomputer_scan_tex)),
                "Lights", LightTexture.FULL_BRIGHT, overlay, tint, tint, tint, 1F, offset, 0F);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineSuperComputer tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
