package com.hbm.render.block;

import com.hbm.blocks.bomb.BlockNukeSolinium;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.bomb.TileEntityNukeSolinium;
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
public class RenderNukeSolinium implements BlockEntityRenderer<TileEntityNukeSolinium> {

    public RenderNukeSolinium(BlockEntityRendererProvider.Context ignored) {}

    @Override
    public void render(@NotNull TileEntityNukeSolinium te, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

        Direction facing = te.getBlockState().getValue(BlockNukeSolinium.FACING);

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        switch (facing) {
            case EAST  -> poseStack.mulPose(Axis.YP.rotationDegrees(270));
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            case WEST  -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
            default    -> { /* NORTH — 0 */ }
        }

        ResourceLocation tex = HBMResourceManager.solinium_tex;
        HBMResourceManager.solinium.renderAll(poseStack, buffer, tex, packedLight, packedOverlay);

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityNukeSolinium te) { return true; }

    @Override
    public int getViewDistance() { return 256; }
}