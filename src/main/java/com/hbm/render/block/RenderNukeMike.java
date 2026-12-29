package com.hbm.render.block;

import com.hbm.blocks.bomb.BlockNukeMike;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.bomb.TileEntityNukeMike;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class RenderNukeMike implements BlockEntityRenderer<TileEntityNukeMike> {

    public RenderNukeMike(BlockEntityRendererProvider.Context ignored) {}

    @Override
    public void render(@NotNull TileEntityNukeMike te, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

        Direction facing = te.getBlockState().getValue(BlockNukeMike.FACING);

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        switch (facing) {
            case NORTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
            case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(270));
            default -> { }
        }

        ResourceLocation tex = HBMResourceManager.mike_tex;
        HBMResourceManager.mike.renderAll(poseStack, buffer, tex, packedLight, packedOverlay);

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityNukeMike te) { return true; }

    @Override
    public int getViewDistance() { return 256; }
}