package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Корпус турбины плюс вращающийся ротор (Blades) из OBJ 1.7.10. */
public class RenderLargeTurbine implements BlockEntityRenderer<TileEntityMachineLargeTurbine> {

    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/turbine.obj"));
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/block/turbine.png");
    private static final ResourceLocation BLADES = ResLocation.ResLocation("textures/block/turbofan_blades.png");

    public RenderLargeTurbine(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityMachineLargeTurbine tile, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        Direction facing = tile.getBlockState().getValue(BlockDummyable.FACING);
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case NORTH -> 180;
            case EAST -> 90;
            case WEST -> 270;
            default -> 0;
        }));
        // OBJ ориентирован поперёк локальной оси мультиблока.
        pose.mulPose(Axis.YP.rotationDegrees(90));

        MODEL.renderPart(pose, buffer, "Body", TEXTURE, light, overlay);

        float angle = tile.lastRotor + (tile.rotor - tile.lastRotor) * partialTicks;
        pose.pushPose();
        pose.translate(0, 1, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(0, -1, 0);

        MODEL.renderPart(pose, buffer, "Blades", BLADES, light, overlay);
        pose.popPose();
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityMachineLargeTurbine tile) { return false; }
}
