package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

/** Обычный компрессор: корпус, поршень и вентилятор. */
@OnlyIn(Dist.CLIENT)
public class CompressorRenderer implements BlockEntityRenderer<BlockEntity> {

    public CompressorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull BlockEntity tileEntity, float partialTicks, PoseStack stack,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        stack.pushPose();
        stack.translate(0.5D, 0, 0.5D);

        BlockState state = tileEntity.getBlockState();
        if (state.hasProperty(BlockDummyable.FACING)) {
            Direction facing = state.getValue(BlockDummyable.FACING);

            switch (facing) {
                case SOUTH -> {
                    // Исходная ориентация модели.
                }
                case EAST ->
                        stack.mulPose(Axis.YP.rotationDegrees(90));
                case NORTH ->
                        stack.mulPose(Axis.YP.rotationDegrees(180));
                case WEST ->
                        stack.mulPose(Axis.YP.rotationDegrees(270));
                default -> {}
            }
            stack.mulPose(Axis.YN.rotationDegrees(90));
        }

        if (tileEntity instanceof com.hbm.tileentity.machine.TileEntityMachineCompressor machine) {
            var model = HBMResourceManager.compressor;
            var texture = HBMResourceManager.compressor_tex;
            var vertex = buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(texture));
            model.renderPart(stack, vertex, "Compressor", light, overlay);
            float lift = net.minecraft.util.Mth.lerp(partialTicks, machine.prevPiston, machine.piston);
            float fan = net.minecraft.util.Mth.lerp(partialTicks, machine.prevFanSpin, machine.fanSpin);
            stack.pushPose();
            stack.translate(0, lift * 3F - 3F, 0);
            model.renderPart(stack, vertex, "Pump", light, overlay);
            stack.popPose();
            stack.pushPose();
            stack.translate(0, 1.5, 0);
            stack.mulPose(Axis.XP.rotationDegrees(fan));
            stack.translate(0, -1.5, 0);
            model.renderPart(stack, vertex, "Fan", light, overlay);
            stack.popPose();
        }
        stack.popPose();
    }

    @Override
    public int getViewDistance() { return 256; }

    @Override
    public boolean shouldRenderOffScreen(@NotNull BlockEntity tileEntity) {
        return true;
    }
}
