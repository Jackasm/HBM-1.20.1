package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineWoodBurner;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;

public class RenderWoodBurner implements BlockEntityRenderer<TileEntityMachineWoodBurner> {
    public RenderWoodBurner(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityMachineWoodBurner tile, float partial, PoseStack pose,
            MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch(tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> 180; case WEST -> 270; case EAST -> 90; default -> 0;
        }));
        pose.translate(-.5,0,-.5);
        HBMResourceManager.wood_burner.renderAll(pose,buffer,HBMResourceManager.wood_burner_tex,light,overlay);
        pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineWoodBurner tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
