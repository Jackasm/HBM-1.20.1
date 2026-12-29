package com.hbm.render.tileentity;

import com.hbm.blocks.machine.MachineEPress;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineEPress;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class EPressRenderer implements BlockEntityRenderer<TileEntityMachineEPress> {
    private static final com.hbm.render.loader.HFRWavefrontObject EPRESS_MODEL = new com.hbm.render.loader.HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/machine_epress.obj"));
    private static final com.hbm.render.loader.HFRWavefrontObject EPRESS_HEAD = new com.hbm.render.loader.HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/machine_epress_head.obj"));

    public EPressRenderer(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override
    public void render(@NotNull TileEntityMachineEPress tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        Direction facing = tile.getBlockState().getValue(MachineEPress.FACING);

        switch (facing) {
            case NORTH -> poseStack.mulPose(Axis.YN.rotationDegrees(90));
            case EAST -> poseStack.mulPose(Axis.YN.rotationDegrees(180));
            case SOUTH -> poseStack.mulPose(Axis.YN.rotationDegrees(270));
            case WEST -> poseStack.mulPose(Axis.YN.rotationDegrees(0));
        }

        ResourceLocation texture = ResLocation.ResLocation("textures/block/machines/machine_epress.png");
        EPRESS_MODEL.renderAll(poseStack, buffer, texture, combinedLight, combinedOverlay);

        renderPressHead(tile, partialTicks, poseStack, buffer, combinedLight, combinedOverlay);

        poseStack.popPose();

        poseStack.pushPose();

        switch (facing) {
            case NORTH -> poseStack.translate(0, 0, 0.2);
            case EAST -> poseStack.translate(-0.2, 0, 0);
            case SOUTH -> poseStack.translate(0, 0, -0.2);
            case WEST -> poseStack.translate(0.2, 0, 0);
        }

        ItemStack processingItem = tile.getInventory().getStackInSlot(2);
        if (!processingItem.isEmpty()) {
            renderItem(tile, poseStack, buffer, combinedLight, combinedOverlay, processingItem, facing);
        } else {
            processingItem = tile.getInventory().getStackInSlot(3);
            if (!processingItem.isEmpty()) renderItem(tile, poseStack, buffer, combinedLight, combinedOverlay, processingItem, facing);
        }

        poseStack.popPose();
    }

    private void renderPressHead(TileEntityMachineEPress tile, float partialTicks, PoseStack poseStack,
                                 MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

        double interpolatedPress = tile.getInterpolatedPress(partialTicks);

        double p = interpolatedPress / (double) TileEntityMachineEPress.maxPress;
        double offset = Math.max(0, Math.min(1, 1 - p)) * 0.875D;

        poseStack.pushPose();

        poseStack.translate(0, offset + 1, 0);
        poseStack.scale(0.99f, 1.0f, 0.99f);

        ResourceLocation texture = ResLocation.ResLocation("textures/block/machines/machine_epress_head.png");
        EPRESS_HEAD.renderAll(poseStack, buffer, texture, combinedLight, combinedOverlay);

        poseStack.popPose();
    }

    private void renderItem(TileEntityMachineEPress tile, PoseStack poseStack,
                            MultiBufferSource buffer, int combinedLight, int combinedOverlay, ItemStack processingItem, Direction facing) {
        poseStack.pushPose();

        poseStack.translate(0.5, 1.0, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(90));

        float itemRotation = getRotationFromFacing(facing);
        poseStack.mulPose(Axis.ZP.rotationDegrees(itemRotation));

        poseStack.scale(0.5f, 0.5f, 0.5f);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                processingItem,
                ItemDisplayContext.FIXED,
                combinedLight,
                combinedOverlay,
                poseStack,
                buffer,
                tile.getLevel(),
                0
        );

        poseStack.popPose();
    }

    private float getRotationFromFacing(Direction facing) {
        return switch (facing) {
            case SOUTH -> 180.0f;
            case WEST -> -90.0f;
            case EAST -> 90.0f;
            default -> 0.0f;
        };
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityMachineEPress tile) {
        return true;
    }

}