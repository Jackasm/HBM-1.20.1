package com.hbm.render.tileentity;

import com.hbm.blocks.machine.MachineBlastFurnace;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityBlastFurnace;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class RenderBlastFurnace implements BlockEntityRenderer<TileEntityBlastFurnace> {

    public RenderBlastFurnace(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(@NotNull TileEntityBlastFurnace furnace, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

        BlockState state = furnace.getBlockState();
        if (!(state.getBlock() instanceof MachineBlastFurnace)) return;

        Direction facing = state.getValue(MachineBlastFurnace.FACING);
        float rotation = switch (facing) {
            case NORTH -> 90f;
            case WEST -> 180f;
            case SOUTH -> 270f;
            default -> 0f;
        };


        ResourceLocation furnaceTex = HBMResourceManager.machine_blast_furnace_tex;

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(rotation));

        if (furnace.tilted) {
            poseStack.translate(0, -0.25, 0);
            poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(10));
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(5));
        }

        HFRWavefrontObject furnaceModel = HBMResourceManager.blast_furnace;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(furnaceTex));
        furnaceModel.renderAll(poseStack, consumer, packedLight, packedOverlay);
        poseStack.popPose();

    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityBlastFurnace blockEntity) {
        return true;
    }
}
