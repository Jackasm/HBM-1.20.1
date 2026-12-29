package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachinePrecAss;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

/** Precision assembler: shared OBJ, separate texture, independently animated ring. */
public class RenderPrecAss implements BlockEntityRenderer<TileEntityMachinePrecAss> {
    public RenderPrecAss(BlockEntityRendererProvider.Context context) {}

    @Override public void render(@NotNull TileEntityMachinePrecAss machine, float partialTick,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        float rotation = switch (machine.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> 90;
            case SOUTH -> 270;
            case WEST -> 180;
            default -> 0;
        };
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        var buffer = buffers.getBuffer(RenderType.entityCutout(HBMResourceManager.precass_tex));
        HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Base", light, overlay);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees((float)(machine.prevRing + (machine.ring - machine.prevRing) * partialTick)));
        HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Ring", light, overlay);
        HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Ring2", light, overlay);
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-90F * i));
            pose.translate(0, 1.625, 0.9375);
            pose.mulPose(Axis.XP.rotationDegrees(interpolate(machine.prevArmAngles[0], machine.armAngles[0], partialTick)));
            pose.translate(0, -1.625, -0.9375);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "ArmLower1", light, overlay);
            pose.translate(0, 2.375, 0.9375);
            pose.mulPose(Axis.XP.rotationDegrees(interpolate(machine.prevArmAngles[1], machine.armAngles[1], partialTick)));
            pose.translate(0, -2.375, -0.9375);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "ArmUpper1", light, overlay);
            pose.translate(0, 2.375, 0.4375);
            pose.mulPose(Axis.XP.rotationDegrees(interpolate(machine.prevArmAngles[2], machine.armAngles[2], partialTick)));
            pose.translate(0, -2.375, -0.4375);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Head1", light, overlay);
            pose.translate(0, machine.prevStrikers[i] + (machine.strikers[i] - machine.prevStrikers[i]) * partialTick, 0);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Spike1", light, overlay);
            pose.popPose();
        }
        pose.popPose();
        if (machine.frame) HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Frame", light, overlay);
        AssemblyRecipePreview.render(machine, machine.getRecipe(), pose, buffers, light, overlay);
        pose.popPose();
    }
    private static float interpolate(double previous, double current, float partialTick) {
        return (float)(previous + (current - previous) * partialTick);
    }
}
