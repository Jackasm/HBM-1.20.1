package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.render.util.BeamPronter.EnumBeamType;
import com.hbm.render.util.BeamPronter.EnumWaveType;
import com.hbm.tileentity.machine.TileEntityMachineExposureChamber;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import java.util.Random;

public class RenderExposureChamber implements BlockEntityRenderer<TileEntityMachineExposureChamber> {
    public RenderExposureChamber(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityMachineExposureChamber tile,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay) {
        var model = HBMResourceManager.exposure_chamber;
        var texture = HBMResourceManager.exposure_chamber_tex;
        pose.pushPose();
        pose.translate(.5,0,.5);
        float angle = switch(tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case WEST -> 180;
            case SOUTH -> 270;
            case NORTH -> 90;
            default -> 0;
        };
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        model.renderPart(pose,buffer,"Chamber",texture,light,overlay);
        float rotation = tile.prevRotation + (tile.rotation-tile.prevRotation)*partial;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        model.renderPart(pose,buffer,"Magnets",texture,light,overlay);
        pose.popPose();
        if(tile.isOn && tile.getLevel()!=null) {
            long time=tile.getLevel().getGameTime();
            long millis=System.currentTimeMillis();
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(rotation/2));
            pose.translate(0,Math.sin((time%(Math.PI*16)+partial)*.125)*.0625,0);
            model.renderPart(pose,buffer,"Core",texture,LightTexture.FULL_BRIGHT,overlay);
            pose.popPose();
            Random rand=new Random(time/8);
            int color=time%8>=4?0x80d0ff:0xffffff;
            rand.nextInt(2);
            for(double[] pos:new double[][]{{0,3.675,-7.5},{1.1875,2.5,-7.5},{-1.1875,2.5,-7.5}}) {
                if(rand.nextInt(2)==0) {
                    pose.pushPose();
                    pose.translate(pos[0],pos[1],pos[2]);
                    beam(pose,buffer,new Vec3(0,0,5),EnumWaveType.RANDOM,color,(int)(millis%1000)/50,15);
                    pose.popPose();
                }
            }
            pose.pushPose();
            pose.translate(0,1.75,0);
            beam(pose,buffer,new Vec3(0,1.5,0),EnumWaveType.RANDOM,0x80d0ff,(int)(millis%1000)/50,10);
            beam(pose,buffer,new Vec3(0,1.5,0),EnumWaveType.RANDOM,0x8080ff,(int)(millis+5)/50,10);
            pose.popPose();
            pose.pushPose();
            pose.translate(0,2.5,0);
            beam(pose,buffer,new Vec3(0,0,-1),EnumWaveType.SPIRAL,0xffff80,(int)(millis%360),15);
            beam(pose,buffer,new Vec3(0,0,-1),EnumWaveType.SPIRAL,0xff8080,(int)(millis%360)+180,15);
            pose.popPose();
        }
        pose.popPose();
    }
    private static void beam(PoseStack pose,MultiBufferSource buffer,Vec3 vec,EnumWaveType wave,int color,int seed,int segments) {
        BeamPronter.prontBeam(pose,buffer,vec,wave,EnumBeamType.LINE,color,0xffffff,seed,segments,.125F,1,0);
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineExposureChamber tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
