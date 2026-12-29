package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineMiningLaser;
import com.hbm.render.util.BeamPronter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;

public class RenderLaserMiner implements BlockEntityRenderer<TileEntityMachineMiningLaser> {
    public RenderLaserMiner(BlockEntityRendererProvider.Context context) {}
    @Override public void render(TileEntityMachineMiningLaser tile, float partial, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        var model = HBMResourceManager.mining_laser;
        Vec3 aim = Vec3.atLowerCornerOf(tile.lastTarget).lerp(Vec3.atLowerCornerOf(tile.target), partial)
                .subtract(Vec3.atLowerCornerOf(tile.getBlockPos())).add(0,3,0);
        Vec3 offset = aim.normalize().scale(1.5);
        Vec3 beam = aim.subtract(offset);
        float yaw = (float)Math.toDegrees(Math.atan2(beam.x, beam.z));
        float pitch = (float)Math.toDegrees(Math.atan2(beam.y, Math.hypot(beam.x,beam.z)));
        pose.pushPose();
        pose.translate(.5,-1,.5);
        model.renderPart(pose, buffer, "Base", HBMResourceManager.mining_laser_base_tex,light,overlay);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        model.renderPart(pose, buffer, "Pivot", HBMResourceManager.mining_laser_pivot_tex,light,overlay);
        pose.translate(0,-1,0);
        pose.mulPose(Axis.XN.rotationDegrees(pitch+90));
        pose.translate(0,1,0);
        model.renderPart(pose, buffer, "Laser", HBMResourceManager.mining_laser_laser_tex,light,overlay);
        pose.popPose();
        if(tile.beam && tile.getLevel()!=null && beam.length()>0) {
            pose.translate(offset.x,offset.y-1,offset.z);
            int phase=(int)(tile.getLevel().getGameTime()*-25%360);
            int range=(int)Math.ceil(beam.length()*.5);
            for(int i=0;i<3;i++) BeamPronter.prontBeamwithDepth(pose,buffer,beam,
                    BeamPronter.EnumWaveType.SPIRAL,BeamPronter.EnumBeamType.SOLID,
                    0xa00000,0xa00000,phase+i*120,range*2,.075F,3,.025F);
        }
        pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineMiningLaser tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
