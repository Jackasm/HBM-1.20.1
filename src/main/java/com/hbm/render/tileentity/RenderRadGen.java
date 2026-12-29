package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineRadGen;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderRadGen implements BlockEntityRenderer<TileEntityMachineRadGen> {
    public static final HFRWavefrontObject MODEL=new HFRWavefrontObject(ResLocation.ResLocation("models/block/radgen.obj"));
    public static final ResourceLocation TEXTURE=ResLocation.ResLocation("textures/block/radgen.png");
    private static final ResourceLocation WHITE=ResLocation.ResLocation("minecraft","textures/misc/white.png");
    public RenderRadGen(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityMachineRadGen tile,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch(tile.getBlockState().getValue(BlockDummyable.FACING)){
            case NORTH -> 90;
            case WEST -> 180;
            case SOUTH -> 270;
            default -> 0;
        }));
        renderModel(pose,buffer,light,overlay,tile.isOn);
        pose.popPose();
    }
    public static void renderModel(PoseStack pose,MultiBufferSource buffer,int light,int overlay,boolean active){
        var solid=buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        MODEL.renderPart(pose,solid,"Base",light,overlay);
        pose.pushPose();
        if(active){
            pose.translate(0,1.5,0);
            pose.mulPose(Axis.XP.rotationDegrees((System.currentTimeMillis()%3600)*-.1F));
            pose.translate(0,-1.5,0);
        }
        MODEL.renderPart(pose,solid,"Rotor",light,overlay);
        pose.popPose();
        MODEL.renderPart(pose,solid,"Glass",light,overlay);
        MODEL.renderPartColored(pose,buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE)),"Light",LightTexture.FULL_BRIGHT,overlay,0,active?1F:.1F,0,1);
        MODEL.renderPartColored(pose,buffer.getBuffer(RenderType.entityTranslucent(WHITE)),"Glass",light,overlay,.5F,.75F,1F,.3F);
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineRadGen tile){return true;}
    @Override public int getViewDistance(){return 256;}
}
