package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/** Визуализация корпуса электролизёра: одна OBJ-модель, повёрнутая по {@code FACING}. */
public class RenderElectrolyser implements BlockEntityRenderer<TileEntityElectrolyser> {

    public RenderElectrolyser(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull TileEntityElectrolyser tile, float partialTicks, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (HBMResourceManager.electrolyser == null) return;

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        BlockState state = tile.getBlockState();
        Direction facing = state.hasProperty(BlockDummyable.FACING)
                ? state.getValue(BlockDummyable.FACING) : Direction.NORTH;
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case SOUTH -> 180F;
            case WEST -> 90F;
            case EAST -> 270F;
            default -> 0F;
        }));
        // Оригинал дополнительно разворачивал модель на 180 градусов.
        pose.mulPose(Axis.YP.rotationDegrees(180F));
        HBMResourceManager.electrolyser.renderAll(pose, buffer, HBMResourceManager.electrolyser_tex, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityElectrolyser tile) {
        return true;
    }
}
