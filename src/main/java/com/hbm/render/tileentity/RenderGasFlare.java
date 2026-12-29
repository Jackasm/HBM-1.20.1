package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class RenderGasFlare implements BlockEntityRenderer<TileEntityMachineGasFlare> {
    public RenderGasFlare(BlockEntityRendererProvider.Context context) {}

    @Override public void render(@NotNull TileEntityMachineGasFlare tile, float partialTicks,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        if (tile.tilted) {
            pose.translate(0, -0.25, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(10));
            pose.mulPose(Axis.YP.rotationDegrees(5));
        }
        HBMResourceManager.flare_stack.renderAll(pose,
                buffer.getBuffer(RenderType.entityCutoutNoCull(HBMResourceManager.flare_stack_tex)), light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineGasFlare tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
