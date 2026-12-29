package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystronCreative;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Shared static rendering stage; machine-specific animations are layered separately. */
public final class RenderFusionMachine<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private final ResourceLocation modelPath, texture;
    private ResourceManager loadedManager;
    private HFRWavefrontObject model;
    public RenderFusionMachine(String modelName, String textureName) {
        modelPath = ResLocation.ResLocation("models/fusion/"+modelName+".obj");
        texture = ResLocation.ResLocation("textures/models/fusion/"+textureName+".png");
    }
    private HFRWavefrontObject model() {
        var resources = Minecraft.getInstance().getResourceManager();
        if (resources != loadedManager) {
            loadedManager = resources;
            model = null;
            if (resources.getResource(modelPath).isPresent() && resources.getResource(texture).isPresent()) {
                try { model = new HFRWavefrontObject(modelPath); }
                catch (RuntimeException ex) {
                    com.mojang.logging.LogUtils.getLogger().warn("Cannot load fusion model {}", modelPath, ex);
                }
            }
        }
        return model;
    }
    @Override public void render(T tile,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        var obj = model();
        if (obj == null) return;
        pose.pushPose();
        try {
            pose.translate(.5,0,.5);
            pose.mulPose(Axis.YP.rotationDegrees(switch(tile.getBlockState().getValue(BlockDummyable.FACING)) {
                case EAST -> 0;
                case NORTH -> 90;
                case WEST -> 180;
                default -> 270;
            }));
            if (tile instanceof TileEntityFusionKlystron || tile instanceof TileEntityFusionKlystronCreative)
            {
                pose.translate(-1,0,0);
            }
            if(tile instanceof com.hbm.tileentity.machine.fusion.TileEntityFusionTorus torus) {
                renderTorus(torus,obj,partial,pose,buffers,light,overlay);
            } else if(tile instanceof com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge forge){
                pose.mulPose(Axis.YP.rotationDegrees(90));
                renderForge(forge,obj,partial,pose,buffers,light,overlay);
            } else if(tile instanceof com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder) {
                obj.renderPart(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(texture)),"Breeder",light,overlay);
            } else obj.renderAll(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(texture)),light,overlay);
        } finally { pose.popPose(); }
    }
    private void renderForge(com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge forge,
            HFRWavefrontObject obj,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var v=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        obj.renderPart(pose,v,"Body",light,overlay);
        pose.pushPose();
        try{
            pose.mulPose(Axis.YP.rotationDegrees((float)(forge.prevRing+(forge.ring-forge.prevRing)*partial)));
            pose.pushPose();
            try{
                var a=forge.striker;
                obj.renderPart(pose,v,"SliderStriker",light,overlay);
                pivot(pose,-2.75,2.5,0,Axis.ZP,-a.angle(0,partial));
                obj.renderPart(pose,v,"ArmLowerStriker",light,overlay);
                pivot(pose,-2.75,3.75,0,Axis.ZP,-a.angle(1,partial));
                obj.renderPart(pose,v,"ArmUpperStriker",light,overlay);
                pivot(pose,-1.5,3.75,0,Axis.ZP,-a.angle(2,partial));
                obj.renderPart(pose,v,"StrikerMount",light,overlay);
                for(int i=0;i<2;i++){
                    pose.pushPose();
                    try{
                        String side=i==0?"Right":"Left";int sign=i==0?1:-1;
                        pivot(pose,0,3.375,sign*.5,Axis.XP,sign*a.angle(3,partial));
                        obj.renderPart(pose,v,"Striker"+side,light,overlay);
                        pose.translate(0,-a.angle(4+i,partial),0);
                        obj.renderPart(pose,v,"Piston"+side,light,overlay);
                    }finally{pose.popPose();}
                }
            }finally{pose.popPose();}
            pose.pushPose();
            try{
                var a=forge.jet;
                obj.renderPart(pose,v,"SliderJet",light,overlay);
                pivot(pose,2.75,2.5,0,Axis.ZP,a.angle(0,partial));
                obj.renderPart(pose,v,"ArmLowerJet",light,overlay);
                pivot(pose,2.75,3.75,0,Axis.ZP,a.angle(1,partial));
                obj.renderPart(pose,v,"ArmUpperJet",light,overlay);
                pivot(pose,1.5,3.75,0,Axis.ZP,a.angle(2,partial));
                obj.renderPart(pose,v,"Jet",light,overlay);
            }finally{pose.popPose();}
        }finally{pose.popPose();}
        if(forge.plasmaEnergy>0){
            var tex=ResLocation.ResLocation("textures/models/fusion/plasma.png");
            if(Minecraft.getInstance().getResourceManager().getResource(tex).isPresent())
                obj.renderPartColored(pose,buffers.getBuffer(RenderType.entityTranslucent(tex)),"Plasma",
                    net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,overlay,forge.plasmaRed,forge.plasmaGreen,forge.plasmaBlue,.65F);
        }
    }
    private static void pivot(PoseStack pose,double x,double y,double z,Axis axis,double angle){
        pose.translate(x,y,z);pose.mulPose(axis.rotationDegrees((float)angle));pose.translate(-x,-y,-z);
    }
    private void renderTorus(com.hbm.tileentity.machine.fusion.TileEntityFusionTorus torus,
            HFRWavefrontObject obj,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        var base=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        obj.renderPart(pose,base,"Torus",light,overlay);
        double time=torus.getLevel()==null?0:torus.getLevel().getGameTime()+partial;
        pose.pushPose();
        try {
            pose.mulPose(Axis.YP.rotationDegrees(torus.prevMagnet + (torus.magnet - torus.prevMagnet) * partial));
            obj.renderPart(pose,base,"Magnet",light,overlay);
        } finally {pose.popPose();}
        String[] bolts={"Bolts2","Bolts4","Bolts3","Bolts1"};
        for(int i=0;i<bolts.length;i++)if(torus.connections[i])obj.renderPart(pose,base,bolts[i],light,overlay);
        if(torus.plasmaEnergy<=0)return;
        float alpha=.35F+(float)Math.sin(time/20D)*.25F;
        renderPlasma(obj,pose,buffers,"plasma",torus,alpha,overlay);
        var player=Minecraft.getInstance().player;
        if(player!=null&&player.distanceToSqr(torus.getBlockPos().getX()+.5,torus.getBlockPos().getY()+2.5,torus.getBlockPos().getZ()+.5)<10000){
            renderPlasma(obj,pose,buffers,"plasma_glow",torus,alpha*2,overlay);
            renderPlasma(obj,pose,buffers,"plasma_sparkle",torus,.75F,overlay);
        }
    }
    private void renderPlasma(HFRWavefrontObject obj,PoseStack pose,MultiBufferSource buffers,String name,
            com.hbm.tileentity.machine.fusion.TileEntityFusionTorus torus,float alpha,int overlay){
        var tex=ResLocation.ResLocation("textures/models/fusion/"+name+".png");
        if(!Minecraft.getInstance().getResourceManager().getResource(tex).isPresent())return;
        obj.renderPartColored(pose,buffers.getBuffer(RenderType.entityTranslucent(tex)),"Plasma",
                net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,overlay,
                torus.plasmaRed,torus.plasmaGreen,torus.plasmaBlue,alpha);
    }
    @Override public boolean shouldRenderOffScreen(T tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
