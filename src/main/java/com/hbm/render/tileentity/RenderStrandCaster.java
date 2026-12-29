package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderStrandCaster implements BlockEntityRenderer<TileEntityMachineStrandCaster> {
    public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation.ResLocation("models/block/strand_caster.obj"));
    public static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/block/strand_caster.png");
    public static final ResourceLocation LAVA = ResLocation.ResLocation("textures/block/lava_gray.png");

    public RenderStrandCaster(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityMachineStrandCaster tile, float partial, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch(tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case EAST -> 90;
            case NORTH -> 180;
            case WEST -> 270;
            default -> 0;
        }));
        pose.translate(.5,0,-.5);
        MODEL.renderPart(pose,buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),"caster",light,overlay);
        var mold = tile.getInstalledMold();
        if (tile.amount > 0 && tile.type != null && mold != null && mold.getCost() > 0) {
            float height = 2.3F + (float)tile.amount / tile.getCapacity() * .675F;
            float shift = Math.max(3.4F - (float)tile.amount / mold.getCost() * .375F,0);
            int color = tile.type.moltenColor;
            float r = (color >> 16 & 255)/255F, g = (color >> 8 & 255)/255F, b = (color & 255)/255F;
            renderPlate(pose,buffer,overlay,shift,r,g,b);
            VertexConsumer v = buffer.getBuffer(RenderType.entityCutoutNoCull(LAVA));
            vertex(v,pose,-.9F,height,-.999F,0,0,r,g,b,overlay,0,1,0);
            vertex(v,pose,-.9F,height,.999F,0,1,r,g,b,overlay,0,1,0);
            vertex(v,pose,.9F,height,.999F,1,1,r,g,b,overlay,0,1,0);
            vertex(v,pose,.9F,height,-.999F,1,0,r,g,b,overlay,0,1,0);
        }
        pose.popPose();
    }

    // Original plate spans z=-5.25..-1.5; the old clip plane keeps z<=0.5.
    // Clip each original OBJ triangle, interpolating its UVs at the intersection.
    private record V(float x,float y,float z,float u,float v) {}
    private static final float[][] POS={{-.5F,.9375F,-1.5F},{.5F,.9375F,-1.5F},{-.5F,.9375F,-5.25F},{.5F,.9375F,-5.25F},{-.5F,1.0625F,-5.25F},{-.5F,1.0625F,-1.5F},{.5F,1.0625F,-1.5F},{.5F,1.0625F,-5.25F}};
    private static final float[][] UV={{.890625F,.566667F},{.65625F,.7F},{.65625F,.566667F},{.65625F,.566667F},{.890625F,.7F},{.65625F,.7F},{.664062F,.7F},{.65625F,.566667F},{.664062F,.566667F},{.890625F,.683333F},{.65625F,.7F},{.65625F,.683333F},{.65625F,.583333F},{.890625F,.566667F},{.890625F,.583333F},{.890625F,.7F},{.890625F,.566667F},{.65625F,.7F},{.890625F,.7F},{.65625F,.566667F}};
    private static final int[][] F={{3,1,2,2,1,3,0},{7,4,5,5,6,6,1},{3,7,8,8,4,9,2},{4,10,7,11,2,12,3},{1,13,5,14,3,15,4},{3,1,4,16,2,2,0},{7,4,8,17,5,5,1},{3,7,5,18,8,8,2},{4,10,8,19,7,11,3},{1,13,6,20,5,14,4}};
    private static final float[][] N={{0,-1,0},{0,1,0},{0,0,-1},{1,0,0},{-1,0,0}};
    private static V intersect(V a,V b) {
        float t=(.5F-a.z)/(b.z-a.z);
        return new V(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t,.5F,a.u+(b.u-a.u)*t,a.v+(b.v-a.v)*t);
    }
    private static void renderPlate(PoseStack pose,MultiBufferSource buffer,int overlay,float shift,float r,float g,float b) {
        VertexConsumer out=buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for(int[] f:F) {
            java.util.List<V> input=new java.util.ArrayList<>(3), clipped=new java.util.ArrayList<>(4);
            for(int i=0;i<6;i+=2) {
                float[] p=POS[f[i]-1], uv=UV[f[i+1]-1];
                input.add(new V(p[0],p[1],p[2]+shift,uv[0],1-uv[1]));
            }
            V prev=input.get(2);
            for(V cur:input) {
                if((prev.z<=.5F)!=(cur.z<=.5F)) clipped.add(intersect(prev,cur));
                if(cur.z<=.5F) clipped.add(cur);
                prev=cur;
            }
            float[] n=N[f[6]];
            for(int i=1;i+1<clipped.size();i++) {
                // Entity render type uses quads: duplicate the last triangle vertex.
                for(V v:new V[]{clipped.get(0),clipped.get(i),clipped.get(i+1),clipped.get(i+1)})
                    vertex(out,pose,v.x,v.y,v.z,v.u,v.v,r,g,b,overlay,n[0],n[1],n[2]);
            }
        }
    }
    private static void vertex(VertexConsumer out,PoseStack pose,float x,float y,float z,float u,float v,float r,float g,float b,int overlay,float nx,float ny,float nz) {
        out.vertex(pose.last().pose(),x,y,z).color(r,g,b,1F).uv(u,v).overlayCoords(overlay)
                .uv2(LightTexture.FULL_BRIGHT).normal(pose.last().normal(),nx,ny,nz).endVertex();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityMachineStrandCaster tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
