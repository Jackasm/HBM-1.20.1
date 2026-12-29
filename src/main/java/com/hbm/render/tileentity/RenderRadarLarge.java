package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineRadarLarge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderRadarLarge implements BlockEntityRenderer<TileEntityMachineRadarLarge> {
    public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation.ResLocation("models/block/radar_large.obj"));
    public static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/block/radar_large.png");
    public RenderRadarLarge(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityMachineRadarLarge tile,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
        pose.pushPose();
        pose.translate(.5,0,.5);
        renderModel(pose,buffer,light,overlay,tile.prevRotation+(tile.rotation-tile.prevRotation)*partial);
        pose.popPose();
    }
    public static void renderModel(PoseStack pose,MultiBufferSource buffer,int light,int overlay,float rotation){
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180));
        var vertices=buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        MODEL.renderPart(pose,vertices,"Radar",light,overlay);
        pose.mulPose(Axis.YP.rotationDegrees(-rotation));
        MODEL.renderPart(pose,vertices,"Dish",light,overlay);
        pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineRadarLarge tile){return true;}
    @Override public int getViewDistance(){return 256;}
}
