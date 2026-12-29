package com.hbm.render.util;

import net.minecraft.client.gui.GuiGraphics;

/** Reusable analog dial needle; progress ranges from zero to one. */
public final class Needle {
    private Needle() {}

    public static double ratio(double value,double max) {
        return max>0 && Double.isFinite(value) ? Math.max(0D,Math.min(1D,value/max)) : 0D;
    }

    public static void draw(GuiGraphics graphics,int x,int y,double progress) {
        draw(graphics,x,y,progress,5,2,1,0xA00000,0x000000);
    }

    public static void draw(GuiGraphics graphics,int x,int y,double progress,
                            double tipLength,double backLength,double halfWidth,int color,int outline) {
        double angle=Math.toRadians(225-270*ratio(progress,1D));
        double dx=Math.cos(angle),dy=-Math.sin(angle);
        triangle(graphics,x,y,dx,dy,tipLength,backLength,halfWidth,1.5,outline);
        triangle(graphics,x,y,dx,dy,tipLength,backLength,halfWidth,1.0,color);
    }

    private static void triangle(GuiGraphics g,int x,int y,double dx,double dy,
                                 double tip,double back,double width,double scale,int color) {
        double ax=x+dx*tip*scale, ay=y+dy*tip*scale;
        double bx=x-dx*back*scale-dy*width*scale, by=y-dy*back*scale+dx*width*scale;
        double cx=x-dx*back*scale+dy*width*scale, cy=y-dy*back*scale-dx*width*scale;
        int minX=(int)Math.floor(Math.min(ax,Math.min(bx,cx)));
        int maxX=(int)Math.ceil(Math.max(ax,Math.max(bx,cx)));
        int minY=(int)Math.floor(Math.min(ay,Math.min(by,cy)));
        int maxY=(int)Math.ceil(Math.max(ay,Math.max(by,cy)));
        int argb=0xFF000000|(color&0xFFFFFF);
        for(int py=minY;py<maxY;py++){
            int run=Integer.MIN_VALUE;
            for(int px=minX;px<=maxX;px++){
                boolean inside=px<maxX&&inside(px+.5,py+.5,ax,ay,bx,by,cx,cy);
                if(inside&&run==Integer.MIN_VALUE)run=px;
                if(!inside&&run!=Integer.MIN_VALUE){
                    g.fill(run,py,px,py+1,argb);
                    run=Integer.MIN_VALUE;
                }
            }
        }
        g.fill(x,y,x+1,y+1,argb);
    }

    private static boolean inside(double x,double y,double ax,double ay,double bx,double by,double cx,double cy){
        double a=edge(ax,ay,bx,by,x,y),b=edge(bx,by,cx,cy,x,y),c=edge(cx,cy,ax,ay,x,y);
        return (a>=0&&b>=0&&c>=0)||(a<=0&&b<=0&&c<=0);
    }
    private static double edge(double ax,double ay,double bx,double by,double x,double y){
        return (bx-ax)*(y-ay)-(by-ay)*(x-ax);
    }
}
