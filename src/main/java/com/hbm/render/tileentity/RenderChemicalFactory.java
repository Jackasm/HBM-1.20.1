package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineChemicalFactory;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

/** Вращение двух вентиляторов по кинематике оригинала. */
public class RenderChemicalFactory implements BlockEntityRenderer<TileEntityMachineChemicalFactory> {
    public RenderChemicalFactory(BlockEntityRendererProvider.Context context) {}

    @Override public void render(@NotNull TileEntityMachineChemicalFactory machine, float partialTick,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch (machine.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> 90;
            case SOUTH -> 270;
            case WEST -> 180;
            default -> 0;
        }));
        var buffer = buffers.getBuffer(RenderType.entityCutout(HBMResourceManager.chemical_factory_tex));
        var model = HBMResourceManager.chemical_factory;
        model.renderPart(pose, buffer, "Base", light, overlay);
        if (machine.frame) model.renderPart(pose, buffer, "Frame", light, overlay);
        float angle = -((machine.prevAnim + (machine.anim - machine.prevAnim) * partialTick) * 45F % 360F);
        for (int i = 0; i < 2; i++) {
            int x = i == 0 ? 1 : -1;
            pose.pushPose();
            pose.translate(x, 0, 0);
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            pose.translate(-x, 0, 0);
            model.renderPart(pose, buffer, "Fan" + (i + 1), light, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    @Override public int getViewDistance() { return 256; }
}
