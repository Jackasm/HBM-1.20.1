package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineCombustionEngine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.util.Mth;

public class RenderCombustionEngine implements BlockEntityRenderer<TileEntityMachineCombustionEngine> {
    public RenderCombustionEngine(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityMachineCombustionEngine tile, float partial, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch (tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case SOUTH -> 270;
            case NORTH -> 90;
            case WEST -> 180;
            default -> 0;
        }));
        pose.translate(-.5,0,3);
        var model = HBMResourceManager.combustion_engine;
        var texture = HBMResourceManager.combustion_engine_tex;
        model.renderPart(pose,buffer,"Engine",texture,light,overlay);
        int color = tile.tank.getTankType().getColor();
        model.renderPartColored(pose,buffer,"Canister",texture,light,overlay,
                ((color >> 16)&255)/256F, ((color >> 8)&255)/256F, (color&255)/256F,1F);
        pose.translate(1,0,-2.6875);
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(partial,tile.prevDoorAngle,tile.doorAngle)));
        pose.translate(-1,0,2.6875);
        model.renderPart(pose,buffer,"Hatch",texture,light,overlay);
        pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineCombustionEngine tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
