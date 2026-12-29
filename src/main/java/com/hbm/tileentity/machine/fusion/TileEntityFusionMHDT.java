package com.hbm.tileentity.machine.fusion;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.inventory.fluid.Fluids;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityFusionMHDT extends TileEntityFusionFluidConsumer implements IEnergyProvider {
    private final FusionLoopSound loopSound=new FusionLoopSound();
    public static final double PLASMA_EFFICIENCY=1.35D;
    public static final int COOLANT_USE=50;
    public static long MINIMUM_PLASMA=5_000_000L;
    private long power;
    public TileEntityFusionMHDT(BlockEntityType<?> type,BlockPos pos,BlockState state){
        super(type,pos,state,Fluids.PERFLUOROMETHYL_COLD.get(),Fluids.PERFLUOROMETHYL.get(),4000);
    }
    @Override protected int plasmaDistance(){return 6;}
    public boolean isCool(){return tanks[0].getFill()>=COOLANT_USE && tanks[1].getMaxFill()-tanks[1].getFill()>=COOLANT_USE;}
    public boolean hasMinimumPlasma(){return plasmaEnergy>=MINIMUM_PLASMA;}
    @Override public long getPower(){return power;}
    @Override public long getMaxPower(){return power;}
    @Override public void setPower(long amount){power=Math.max(0,amount);}
    @Override public void tick(){
        if(level!=null&&level.isClientSide){loopSound.tick(this,com.hbm.sound.ModSounds.LARGE_TURBINE.get(),plasmaEnergy>0&&isCool()?(hasMinimumPlasma()?1F:2F/3F):0F,.02F,1.5F,20F,30F);return;}
        if(!serverActive())return;
        connectPlasma();updatePorts();consumePlasma();power=0;
        if(plasmaEnergy>0 && isCool()){
            power=(long)Math.floor(plasmaEnergy*PLASMA_EFFICIENCY);
            if(!hasMinimumPlasma())power/=2;
            tanks[0].setFill(tanks[0].getFill()-COOLANT_USE);
            tanks[1].setFill(tanks[1].getFill()+COOLANT_USE);setChanged();
        }
        for(var port:getPortConnections())if(level.hasChunkAt(port.pos()))tryProvide(level,port.pos(),port.dir());
        networkPackNT(150);
    }
    @Override public void onChunkUnloaded(){loopSound.stop();super.onChunkUnloaded();}
    @Override public void setRemoved(){loopSound.stop();super.setRemoved();}
    @Override public void serialize(ByteBuf buf){super.serialize(buf);buf.writeLong(power);}
    @Override public void deserialize(ByteBuf buf){super.deserialize(buf);power=buf.readLong();}
}
