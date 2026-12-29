package com.hbm.tileentity.machine.fusion;

import com.hbm.api.fluid.*;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileEntityFusionFluidConsumer extends TileEntityFusionConsumer implements IFluidReceiver, IFluidStandardSender {
    public final FluidTankHBM[] tanks;
    public long plasmaEnergy;
    protected long pendingPlasma;

    protected TileEntityFusionFluidConsumer(BlockEntityType<?> type, BlockPos pos, BlockState state,
            FluidTypeHBM input, FluidTypeHBM output, int capacity) {
        super(type,pos,state);
        tanks = new FluidTankHBM[]{new FluidTankHBM(input,capacity), new FluidTankHBM(output,capacity)};
    }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1]}; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) { return type == tanks[0].getTankType() || type == tanks[1].getTankType(); }
    @Override public long getDemand(FluidTypeHBM type,int pressure) {
        return type==tanks[0].getTankType() && pressure==0 ? Math.max(0,tanks[0].getMaxFill()-tanks[0].getFill()) : 0;
    }
    @Override public long transferFluid(FluidTypeHBM type,int pressure,long amount) {
        if (amount<=0) return amount;
        int n=(int)Math.min(amount,getDemand(type,pressure));
        if(n>0){tanks[0].setFill(tanks[0].getFill()+n);setChanged();}
        return amount-n;
    }
    @Override public void useUpFluid(FluidTypeHBM type,int pressure,long amount) {
        if(amount<=0)return;
        IFluidStandardSender.super.useUpFluid(type,pressure,amount);setChanged();
    }
    @Override public boolean receivesFusionPower(){return true;}
    @Override public void receiveFusionPower(long power,double flux,float r,float g,float b) {
        if(serverActive() && power>0)pendingPlasma+=Math.min(power,Long.MAX_VALUE-pendingPlasma);
    }
    protected void updatePorts() {
        for(var port:getPortConnections()){
            if(!level.hasChunkAt(port.pos()))continue;
            trySubscribe(tanks[0].getTankType(),level,port.pos(),port.dir());
            if(tanks[1].getFill()>0)tryProvide(tanks[1],level,port.pos(),port.dir());
        }
    }
    protected void consumePlasma(){plasmaEnergy=pendingPlasma;pendingPlasma=0;}
    @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);for(int i=0;i<2;i++)tanks[i].writeToNBT(tag,"t"+i);}
    @Override public void load(CompoundTag tag){super.load(tag);for(int i=0;i<2;i++)if(tag.contains("t"+i+"_type"))tanks[i].readFromNBT(tag,"t"+i);}
    @Override public void serialize(ByteBuf buf){super.serialize(buf);buf.writeLong(plasmaEnergy);for(var tank:tanks)tank.serialize(buf);}
    @Override public void deserialize(ByteBuf buf){super.deserialize(buf);plasmaEnergy=buf.readLong();for(var tank:tanks)tank.deserialize(buf);}
}
