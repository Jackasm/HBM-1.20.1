package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityForceField;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class RenderMachineForceField implements BlockEntityRenderer<TileEntityForceField> {
    public static final HFRWavefrontObject BASE=new HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/machine_forcefield_base.obj"),false);
    public static final HFRWavefrontObject TOP=new HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/machine_forcefield_top.obj"));
    public static final ResourceLocation BASE_TEXTURE=ResLocation.ResLocation("textures/block/machines/machine_forcefield_base.png");
    public static final ResourceLocation TOP_TEXTURE=ResLocation.ResLocation("textures/block/machines/machine_forcefield_top.png");
    public RenderMachineForceField(BlockEntityRendererProvider.Context context){}
    @Override public void render(TileEntityForceField tile,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        BASE.renderAll(pose,buffer.getBuffer(RenderType.entityCutoutNoCull(BASE_TEXTURE)),light,overlay);
        boolean active=tile.isOn && tile.health>0 && tile.power>0 && tile.cooldown==0;
        pose.translate(0,.5,0);
        if(active){
            sphere(pose,buffer.getBuffer(RenderType.lines()),tile.radius,tile.color);
            pose.mulPose(Axis.YP.rotationDegrees(-(System.currentTimeMillis()%3600)/10F));
        }
        pose.translate(0,.5,0);
        TOP.renderAll(pose,buffer.getBuffer(RenderType.entityCutoutNoCull(TOP_TEXTURE)),light,overlay);
        pose.popPose();
    }
    private static Vec3 point(double radius,double theta,double phi){
        return new Vec3(radius*Math.sin(theta)*Math.cos(phi),radius*Math.cos(theta),radius*Math.sin(theta)*Math.sin(phi));
    }
    private static void sphere(PoseStack pose,VertexConsumer out,float radius,int color){
        int l=(int)(16+radius*.125),s=l*2;
        for(int k=0;k<s;k++){
            double phi=2*Math.PI*k/s;
            for(int i=0;i<l;i++)
                line(pose,out,point(radius,Math.PI*i/l,phi),point(radius,Math.PI*(i+1)/l,phi),color);
        }
        for(int i=1;i<l;i++){
            double theta=Math.PI*i/l;
            for(int k=0;k<s;k++)
                line(pose,out,point(radius,theta,2*Math.PI*k/s),point(radius,theta,2*Math.PI*(k+1)/s),color);
        }
    }
    private static void line(PoseStack pose,VertexConsumer out,Vec3 a,Vec3 b,int color){
        Vec3 n=b.subtract(a).normalize();
        int r=(color>>16)&255,g=(color>>8)&255,blue=color&255;
        var p=pose.last();
        out.vertex(p.pose(),(float)a.x,(float)a.y,(float)a.z).color(r,g,blue,255).normal(p.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
        out.vertex(p.pose(),(float)b.x,(float)b.y,(float)b.z).color(r,g,blue,255).normal(p.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityForceField tile){return true;}
    @Override public int getViewDistance(){return 256;}
}
