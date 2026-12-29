package com.hbm.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import java.util.Set;

/** Процедурная модель RenderFoundryTank из 1.7.10: открытый резервуар со стенками толщиной 1/8 блока. */
public final class FoundryTankModel {
    private static final ResourceLocation TOP=texture("top"),BOTTOM=texture("bottom"),INNER=texture("inner");
    private static final ResourceLocation SIDE=texture("side"),UPPER=texture("upper"),OUTLET=texture("side_outlet"),UPPER_OUTLET=texture("upper_outlet");
    public static final ResourceLocation MOLTEN=ResLocation.ResLocation("textures/block/network/lava_gray.png");
    private static final Direction[] SIDES={Direction.NORTH,Direction.SOUTH,Direction.WEST,Direction.EAST};
    private FoundryTankModel() {}
    private static ResourceLocation texture(String name){return ResLocation.ResLocation("textures/block/network/foundry_tank/"+name+".png");}

    public static void shell(PoseStack pose,MultiBufferSource buffers,int light,int overlay,Set<Direction> connected,Set<Direction> outlets){
        if(!connected.contains(Direction.DOWN)){
            face(pose,buffers,BOTTOM,Direction.UP,0,0,0,1,.125F,1,0xFFFFFF,light,overlay,true);
            face(pose,buffers,BOTTOM,Direction.DOWN,0,0,0,1,.125F,1,0xFFFFFF,light,overlay,true);
        }
        for(Direction side:SIDES){
            if(connected.contains(side))continue;
            float x0=side==Direction.EAST?.875F:0,x1=side==Direction.WEST?.125F:1;
            float z0=side==Direction.SOUTH?.875F:0,z1=side==Direction.NORTH?.125F:1;
            boolean upper=connected.contains(Direction.DOWN),outlet=outlets.contains(side);
            ResourceLocation outer=upper?(outlet?UPPER_OUTLET:UPPER):(outlet?OUTLET:SIDE);
            ResourceLocation inner=connected.contains(Direction.UP)?BOTTOM:INNER;
            face(pose,buffers,outer,side,x0,0,z0,x1,1,z1,0xFFFFFF,light,overlay,true);
            face(pose,buffers,inner,side.getOpposite(),x0,0,z0,x1,1,z1,0xFFFFFF,light,overlay,true);
            face(pose,buffers,TOP,Direction.UP,x0,0,z0,x1,1,z1,0xFFFFFF,light,overlay,true);
            // Торцы стенки видны там, где поперечный сосед убирает свою стенку.
            for(Direction cap:SIDES)if(cap.getAxis()!=side.getAxis()&&connected.contains(cap))
                face(pose,buffers,inner,cap,x0,0,z0,x1,1,z1,0xFFFFFF,light,overlay,true);
        }
    }

    public static void molten(PoseStack pose,MultiBufferSource buffers,float fraction,int color,int overlay,Set<Direction> connected){
        float bottom=connected.contains(Direction.DOWN)?0:.125F;
        float height=.75F+(connected.contains(Direction.DOWN)?.125F:0)+(connected.contains(Direction.UP)?.125F:0);
        float y=bottom+Math.max(0,Math.min(1,fraction))*height;
        float x0=connected.contains(Direction.WEST)?0:.125F,x1=connected.contains(Direction.EAST)?1:.875F;
        float z0=connected.contains(Direction.NORTH)?0:.125F,z1=connected.contains(Direction.SOUTH)?1:.875F;
        int light=net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
        face(pose,buffers,MOLTEN,Direction.UP,x0,bottom,z0,x1,y,z1,color,light,overlay,false);
        for(Direction side:SIDES)if(connected.contains(side))face(pose,buffers,MOLTEN,side,x0,bottom,z0,x1,y,z1,color,light,overlay,false);
    }

    private static void face(PoseStack pose,MultiBufferSource buffers,ResourceLocation texture,Direction side,
                             float x0,float y0,float z0,float x1,float y1,float z1,int color,int light,int overlay,boolean shaded){
        float[][] points=switch(side){
            case UP -> new float[][]{{x0,y1,z0},{x0,y1,z1},{x1,y1,z1},{x1,y1,z0}};
            case DOWN -> new float[][]{{x0,y0,z0},{x1,y0,z0},{x1,y0,z1},{x0,y0,z1}};
            case NORTH -> new float[][]{{x1,y0,z0},{x0,y0,z0},{x0,y1,z0},{x1,y1,z0}};
            case SOUTH -> new float[][]{{x0,y0,z1},{x1,y0,z1},{x1,y1,z1},{x0,y1,z1}};
            case WEST -> new float[][]{{x0,y0,z0},{x0,y0,z1},{x0,y1,z1},{x0,y1,z0}};
            case EAST -> new float[][]{{x1,y0,z1},{x1,y0,z0},{x1,y1,z0},{x1,y1,z1}};
        };
        float shade=shaded?switch(side){case DOWN->.5F;case WEST,EAST->.6F;case NORTH,SOUTH->.8F;default->1;}:1;
        float r=((color>>16)&255)/255F*shade,g=((color>>8)&255)/255F*shade,b=(color&255)/255F*shade;
        var consumer=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));var matrix=pose.last();
        for(float[] p:points){
            float u=switch(side){case UP,DOWN,SOUTH->p[0];case NORTH->1-p[0];case WEST->p[2];case EAST->1-p[2];};
            float v=switch(side){case UP,DOWN->p[2];default->1-p[1];};
            consumer.vertex(matrix.pose(),p[0],p[1],p[2]).color(r,g,b,1).uv(u,v).overlayCoords(overlay).uv2(light)
                    .normal(matrix.normal(),side.getStepX(),side.getStepY(),side.getStepZ()).endVertex();
        }
    }
}
