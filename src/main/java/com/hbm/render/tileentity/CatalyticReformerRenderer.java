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

/** Каталитический риформинг: OBJ-модель catalytic_reformer. */
@OnlyIn(Dist.CLIENT)
public class CatalyticReformerRenderer implements BlockEntityRenderer<BlockEntity> {

    public CatalyticReformerRenderer(BlockEntityRendererProvider.Context context) {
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
                case EAST -> stack.mulPose(Axis.YP.rotationDegrees(90));
                case NORTH -> stack.mulPose(Axis.YP.rotationDegrees(180));
                case WEST -> stack.mulPose(Axis.YP.rotationDegrees(270));
                default -> {}
            }
            // Разворот фасада к игроку; верхние регионы формы повёрнуты вместе с OBJ.
            stack.mulPose(Axis.YP.rotationDegrees(90));
        }
        HBMResourceManager.catalytic_reformer.renderAll(stack, buffer,
                HBMResourceManager.catalytic_reformer_tex, light, overlay);
        stack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull BlockEntity tileEntity) {
        return false;
    }
}
