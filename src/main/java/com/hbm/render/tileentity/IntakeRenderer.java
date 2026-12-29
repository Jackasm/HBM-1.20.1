package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineIntake;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class IntakeRenderer implements BlockEntityRenderer<TileEntityMachineIntake> {
    public IntakeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityMachineIntake intake, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        float rotation = switch (intake.getBlockState().getValue(BlockDummyable.FACING)) {
            case EAST -> 90;
            case NORTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        pose.translate(0.5, 0, -0.5);

        var vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(HBMResourceManager.intake_tex));
        HBMResourceManager.intake.renderPart(pose, vertices, "Base", light, overlay);
        pose.mulPose(Axis.YP.rotationDegrees(-intake.getFanAngle(partialTicks)));
        HBMResourceManager.intake.renderPart(pose, vertices, "Fan", light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityMachineIntake intake) { return true; }
    @Override public int getViewDistance() { return 256; }
}
