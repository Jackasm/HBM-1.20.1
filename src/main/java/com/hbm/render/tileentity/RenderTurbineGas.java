package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Внешний корпус газовой турбины из оригинального OBJ (одна группа). */
public class RenderTurbineGas implements BlockEntityRenderer<TileEntityMachineTurbineGas> {
    private static final HFRWavefrontObject MODEL =
            new HFRWavefrontObject(ResLocation.ResLocation("models/block/turbinegas.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/turbinegas.png");

    public RenderTurbineGas(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityMachineTurbineGas tile, float partialTicks,
                       PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        Direction facing = tile.getBlockState().getValue(BlockDummyable.FACING);
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case NORTH -> 90;
            case EAST -> 0;
            case WEST -> 180;
            default -> 270;
        }));
        MODEL.renderPart(pose, buffer, "turbineShit_withCOVER", TEXTURE, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityMachineTurbineGas tile) {
        return false;
    }
}
