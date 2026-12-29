package com.hbm.render.tileentity;

import com.hbm.blocks.network.FoundryOutlet;
import com.hbm.blocks.network.FoundryTank;
import com.hbm.render.model.FoundryTankModel;
import com.hbm.tileentity.network.TileEntityFoundryTank;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import java.util.EnumSet;

/** Соседние резервуары объединяют стенки и объём, выпуск меняет внешнюю грань. */
public final class RenderFoundryTank implements BlockEntityRenderer<TileEntityFoundryTank> {
    public RenderFoundryTank(BlockEntityRendererProvider.Context ignored) {}
    @Override public void render(TileEntityFoundryTank tank,float partialTick,@NotNull PoseStack pose,
                                 @NotNull MultiBufferSource buffers,int light,int overlay){
        var level=tank.getLevel();if(level==null)return;
        var connected=EnumSet.noneOf(Direction.class);var outlets=EnumSet.noneOf(Direction.class);
        for(Direction side:Direction.values()){
            var neighbor=level.getBlockState(tank.getBlockPos().relative(side));
            if(neighbor.getBlock() instanceof FoundryTank)connected.add(side);
            if(side.getAxis().isHorizontal()&&neighbor.getBlock() instanceof FoundryOutlet
                    &&neighbor.getValue(FoundryOutlet.FACING)==side)outlets.add(side);
        }
        FoundryTankModel.shell(pose,buffers,light,overlay,connected,outlets);
        if(tank.type!=null&&tank.amount>0){
            var bright=new java.awt.Color(tank.type.moltenColor).brighter();
            int r=(int)(255-(255-bright.getRed())*.7),g=(int)(255-(255-bright.getGreen())*.7),b=(int)(255-(255-bright.getBlue())*.7);
            FoundryTankModel.molten(pose,buffers,(float)tank.amount/tank.getCapacity(),r<<16|g<<8|b,overlay,connected);
        }
    }
}
