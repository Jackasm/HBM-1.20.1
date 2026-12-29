package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineSatLink;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderSatLink implements BlockEntityRenderer<TileEntityMachineSatLink> {
    public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation.ResLocation("models/block/satlink.obj"));
    public static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/block/satlink.png");
    public RenderSatLink(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityMachineSatLink tile,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
        pose.pushPose();
        pose.translate(.5,0,.5);
        var dir=tile.getBlockState().getValue(BlockDummyable.FACING);
        var side=dir.getCounterClockWise();
        pose.translate((side.getStepX()-dir.getStepX())*.5,0,(side.getStepZ()-dir.getStepZ())*.5);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        renderModel(pose,buffer,light,overlay,tile.prevRot+(tile.rot-tile.prevRot)*partial,tile.prevLift+(tile.lift-tile.prevLift)*partial);
        pose.popPose();
    }
    public static void renderModel(PoseStack pose,MultiBufferSource buffer,int light,int overlay,float rot,float lift){
        pose.pushPose();
        var vertices=buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        MODEL.renderPart(pose,vertices,"Base",light,overlay);
        pose.mulPose(Axis.YP.rotationDegrees(rot));
        MODEL.renderPart(pose,vertices,"Rotor",light,overlay);
        pose.translate(0,7.375,0);
        pose.mulPose(Axis.ZP.rotationDegrees(lift));
        pose.translate(0,-7.375,0);
        MODEL.renderPart(pose,vertices,"Dish",light,overlay);
        pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineSatLink tile){return true;}
    @Override public int getViewDistance(){return 256;}
}
