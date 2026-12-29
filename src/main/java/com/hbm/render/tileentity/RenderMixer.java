package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class RenderMixer implements BlockEntityRenderer<TileEntityMachineMixer> {
    private static final ResourceLocation WHITE = ResLocation.ResLocation("textures/misc/white.png");
    public RenderMixer(BlockEntityRendererProvider.Context ignored) {}
    public static void renderModel(PoseStack pose, MultiBufferSource buffer,int light,int overlay,float rotation,float fill,int color) {
        var model=HBMResourceManager.mixer;
        var vertices=buffer.getBuffer(RenderType.entityCutoutNoCull(HBMResourceManager.mixer_tex));
        model.renderPart(pose,vertices,"Main",light,overlay);
        pose.pushPose(); pose.mulPose(Axis.YN.rotationDegrees(rotation));
        model.renderPart(pose,vertices,"Mixer",light,overlay); pose.popPose();
        if(fill>0) {
            pose.pushPose(); pose.translate(0,1,0); pose.scale(1,fill*0.99F,1); pose.translate(0,-1,0);
            model.renderPartColored(pose,buffer.getBuffer(RenderType.entityTranslucent(WHITE)),"Fluid",light,overlay,
                ((color>>16)&255)/255F,((color>>8)&255)/255F,(color&255)/255F,0.75F);
            pose.popPose();
        }
    }
    @Override public void render(@NotNull TileEntityMachineMixer tile,float partial,@NotNull PoseStack pose,@NotNull MultiBufferSource buffer,int light,int overlay) {
        int fill=0,max=0;
        for(var tank:tile.tanks) if(tank.getTankType()!=Fluids.NONE.get()) {fill+=tank.getFill();max+=tank.getMaxFill();}
        pose.pushPose(); pose.translate(0.5,0,0.5);
        renderModel(pose,buffer,light,overlay,tile.prevRotation+(tile.rotation-tile.prevRotation)*partial,max==0?0:(float)fill/max,tile.tanks[2].getTankType().getColor());
        pose.popPose();
    }
    @Override public int getViewDistance(){return 256;}
    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineMixer tile){return true;}
}
