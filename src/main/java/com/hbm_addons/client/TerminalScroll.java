package com.hbm_addons.client;

/** Привязка к концу чата отключается ручной прокруткой и включается только у нижнего края. */
public final class TerminalScroll {
    private int offset,max;private boolean follow=true;
    public int offset(){return offset;}public int max(){return max;}public boolean follows(){return follow;}
    public void layout(int content,int viewport){max=Math.max(0,content-viewport);offset=follow?max:Math.min(offset,max);}
    public void move(int pixels){offset=Math.max(0,Math.min(max,offset+pixels));follow=offset==max;}
    public void bottom(){follow=true;offset=max;}
}
