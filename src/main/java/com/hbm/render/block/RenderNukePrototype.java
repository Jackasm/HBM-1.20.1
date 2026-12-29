package com.hbm.render.block;

import com.hbm.blocks.bomb.BlockNukePrototype;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.bomb.TileEntityNukePrototype;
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
public class RenderNukePrototype implements BlockEntityRenderer<TileEntityNukePrototype> {

    public RenderNukePrototype(BlockEntityRendererProvider.Context ignored) {}

    @Override
    public void render(@NotNull TileEntityNukePrototype te, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

        Direction facing = te.getBlockState().getValue(BlockNukePrototype.FACING);

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        switch (facing) {
            case EAST  -> poseStack.mulPose(Axis.YP.rotationDegrees(270));
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            case WEST  -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
            default    -> { /* NORTH — 0 */ }
        }

        ResourceLocation tex = HBMResourceManager.prototype_tex;
        HBMResourceManager.prototype.renderAll(poseStack, buffer, tex, packedLight, packedOverlay);

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityNukePrototype te) { return true; }

    @Override
    public int getViewDistance() { return 256; }
}