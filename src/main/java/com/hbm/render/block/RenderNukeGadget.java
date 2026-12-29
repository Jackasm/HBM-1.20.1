package com.hbm.render.block;

import com.hbm.blocks.bomb.BlockNukeGadget;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.bomb.TileEntityNukeGadget;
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
public class RenderNukeGadget implements BlockEntityRenderer<TileEntityNukeGadget> {

    public RenderNukeGadget(BlockEntityRendererProvider.Context ignored) {}

    @Override
    public void render(@NotNull TileEntityNukeGadget te, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

        Direction facing = te.getBlockState().getValue(BlockNukeGadget.FACING);

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        switch (facing) {
            case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(270));
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
            default -> { }
        }

        renderModel(poseStack, buffer, packedLight, packedOverlay);
        poseStack.popPose();
    }

    public static void renderModel(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        var model = HBMResourceManager.gadget;
        var texture = HBMResourceManager.gadget_tex;
        model.renderPartNoCull(poseStack, buffer, "Body", texture, packedLight, packedOverlay);
        if (net.minecraft.client.Minecraft.getInstance().options.graphicsMode().get().getId() > 0) {
            model.renderPartNoCull(poseStack, buffer, "Wires", texture, packedLight, packedOverlay);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityNukeGadget te) { return true; }

    @Override
    public int getViewDistance() { return 256; }
}