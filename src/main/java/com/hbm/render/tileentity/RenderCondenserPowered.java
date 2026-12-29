package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityCondenserPowered;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Original powered condenser groups: Condenser, Fan1, Fan2. */
public class RenderCondenserPowered implements BlockEntityRenderer<TileEntityCondenserPowered> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/machines/machine_condenser_powered.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/machines/machine_condenser_powered.png");

    public RenderCondenserPowered(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityCondenserPowered tile, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        Direction facing = tile.getBlockState().getValue(BlockDummyable.FACING);
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case NORTH -> 270F;
            case EAST -> 180F;
            case WEST -> 0F;
            default -> 90F;
        }));

        MODEL.renderPart(pose, buffer, "Condenser", TEXTURE, light, overlay);
        float angle = tile.lastSpin + (tile.spin - tile.lastSpin) * partialTick;
        pose.pushPose();
        pose.translate(0D, 1.5D, 0D);
        pose.mulPose(Axis.XP.rotationDegrees(angle));
        pose.translate(0D, -1.5D, 0D);
        MODEL.renderPart(pose, buffer, "Fan1", TEXTURE, light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(0D, 1.5D, 0D);
        pose.mulPose(Axis.XN.rotationDegrees(angle));
        pose.translate(0D, -1.5D, 0D);
        MODEL.renderPart(pose, buffer, "Fan2", TEXTURE, light, overlay);
        pose.popPose();
        pose.popPose();
    }
}
