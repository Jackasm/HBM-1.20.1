package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

/** Кинематика рук и кольца с шарнирами и интерполяцией эталона. */
public class RenderAssemblyMachine implements BlockEntityRenderer<TileEntityMachineAssemblyMachine> {
    public RenderAssemblyMachine(BlockEntityRendererProvider.Context context) { }
    @Override public void render(@NotNull TileEntityMachineAssemblyMachine machine, float partialTick,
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
        var buffer = buffers.getBuffer(RenderType.entityCutout(HBMResourceManager.assembly_machine_tex));
        HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Base", light, overlay);
        pose.pushPose();
        var animation = machine.animation;
        pose.mulPose(Axis.YP.rotationDegrees((float)(animation.prevRing + (animation.ring - animation.prevRing) * partialTick)));
        HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Ring", light, overlay);
        for (int i = 0; i < 2; i++) {
            double[] angles = animation.arms[i].getPositions(partialTick);
            int sign = i == 0 ? 1 : -1;
            String suffix = Integer.toString(i + 1);
            pose.pushPose();
            pivot(pose, 1.625, 0.9375 * sign, angles[0] * sign);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "ArmLower" + suffix, light, overlay);
            pivot(pose, 2.375, 0.9375 * sign, angles[1] * sign);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "ArmUpper" + suffix, light, overlay);
            pivot(pose, 2.375, 0.4375 * sign, angles[2] * sign);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Head" + suffix, light, overlay);
            pose.translate(0, angles[3], 0);
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Spike" + suffix, light, overlay);
            pose.popPose();
        }
        pose.popPose();
        if (machine.getLevel() != null && !machine.getLevel().isEmptyBlock(machine.getBlockPos().above(3)))
            HBMResourceManager.assembly_machine.renderPart(pose, buffer, "Frame", light, overlay);
        AssemblyRecipePreview.render(machine, machine.getRecipe(), pose, buffers, light, overlay);
        pose.popPose();
    }
    private static void pivot(PoseStack pose, double y, double z, double angle) {
        pose.translate(0, y, z);
        pose.mulPose(Axis.XP.rotationDegrees((float)angle));
        pose.translate(0, -y, -z);
    }
}
