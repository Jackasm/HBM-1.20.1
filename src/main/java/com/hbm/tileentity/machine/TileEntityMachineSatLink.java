package com.hbm.tileentity.machine;

import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteScience;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public class TileEntityMachineSatLink extends TileEntityMachineBase implements com.hbm.api.redstoneoverradio.IRORValueProvider, com.hbm.api.redstoneoverradio.IRORInteractive {
    public boolean connected;
    public net.minecraft.network.chat.Component[] info = new net.minecraft.network.chat.Component[0];
    public int freq;
    public static final float SPEED=.25F, ACTIVE_ROT=-15F, ACTIVE_LIFT=-45F, INACTIVE_ROT=0F, INACTIVE_LIFT=-85F;
    public float rot=INACTIVE_ROT,prevRot=INACTIVE_ROT,lift=INACTIVE_LIFT,prevLift=INACTIVE_LIFT;
    public TileEntityMachineSatLink(BlockPos pos,BlockState state){super(ModTileEntity.MACHINE_SATLINK.get(),pos,state);}
    public void tick(){
        if(level==null)return;
        if(!level.isClientSide){
            var sat = hasClearSignal() ? satellite() : null;
            connected = sat != null;
            info=sat==null?new net.minecraft.network.chat.Component[0]:sat.getInfo(level);
            networkPackNT(150);
        }else{
            prevRot=rot;prevLift=lift;
            rot=approach(rot,connected?ACTIVE_ROT:INACTIVE_ROT);
            lift=approach(lift,connected?ACTIVE_LIFT:INACTIVE_LIFT);
        }
    }
    private boolean hasClearSignal() {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, worldPosition.getX(), worldPosition.getZ())
                <= worldPosition.getY() + 7;
    }

    public ItemStack recordFlightData(ItemStack blankDisk) {
        if (level instanceof ServerLevel serverLevel && hasClearSignal() && satellite() instanceof SatelliteScience science) {
            return science.recordFlightData(serverLevel, blankDisk);
        }
        return ItemStack.EMPTY;
    }

    public ItemStack takeOrbitalAssembly() {
        if (level instanceof ServerLevel serverLevel && hasClearSignal() && satellite() instanceof SatelliteScience science) {
            return science.takeAssemblyResult(serverLevel);
        }
        return ItemStack.EMPTY;
    }

    @Override public String[] getFunctionInfo(){
        return new String[]{PREFIX_VALUE+"connected",PREFIX_VALUE+"freq",PREFIX_VALUE+"rx",PREFIX_VALUE+"type",
            PREFIX_FUNCTION+"setfreq"+NAME_SEPARATOR+"freq",
            PREFIX_FUNCTION+"tx"+NAME_SEPARATOR+"payload",
            PREFIX_FUNCTION+"txrx"+NAME_SEPARATOR+"return freq"+PARAM_SEPARATOR+"payload"};
    }
    private com.hbm.saveddata.satellites.Satellite satellite(){
        return level==null || level.isClientSide?null:SatelliteSavedData.getData(level).getSatFromFreq(freq);
    }
    @Override public String provideRORValue(String name){
        var sat=satellite();
        return switch(name){
            case PREFIX_VALUE+"connected" -> connected?"TRUE":"FALSE";
            case PREFIX_VALUE+"freq" -> Integer.toString(freq);
            case PREFIX_VALUE+"type" -> sat==null?"":sat.getType();
            case PREFIX_VALUE+"rx" -> sat==null?"":sat.tx;
            default -> null;
        };
    }
    @Override public String runRORFunction(String name,String[] params){
        if(level==null || level.isClientSide)return null;
        if(name.equals(PREFIX_FUNCTION+"setfreq") && params.length==1){
            freq=com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[0],0,100000);
            setChanged();
        }
        boolean reply=name.equals(PREFIX_FUNCTION+"txrx");
        if((reply && params.length>1) || (name.equals(PREFIX_FUNCTION+"tx") && params.length>0)){
            var sat=satellite();
            if(sat!=null){
                String[] args=reply?java.util.Arrays.copyOfRange(params,1,params.length):params;
                try {
                    sat.onCommand(level,String.join(PARAM_SEPARATOR,args).split(" "));
                    com.hbm.saveddata.satellites.SatelliteRayScan.reportEmission(level, worldPosition,
                            com.hbm.saveddata.satellites.SatelliteRayScan.Emission.RADIO_WAVES, 300);
                } finally {
                    SatelliteSavedData.getData(level).markDirty();
                }
                if(reply)com.hbm.tileentity.network.RTTYSystem.broadcast(level,params[0],sat.tx);
            }
            setChanged();
        }
        return null;
    }
    private static float approach(float value,float target){
        return Math.abs(value-target)<=SPEED?target:value+Math.copySign(SPEED,target-value);
    }
    @Override public void serialize(ByteBuf buf){super.serialize(buf);buf.writeBoolean(connected);buf.writeInt(freq);buf.writeInt(info.length);for(var line:info)new net.minecraft.network.FriendlyByteBuf(buf).writeComponent(line);}
    @Override public void deserialize(ByteBuf buf){super.deserialize(buf);connected=buf.readBoolean();freq=buf.readInt();int count=buf.readInt();if(count<0 || count>1024)throw new IllegalArgumentException("Invalid satellite info count");info=new net.minecraft.network.chat.Component[count];var packet=new net.minecraft.network.FriendlyByteBuf(buf);for(int i=0;i<count;i++)info[i]=packet.readComponent();}
    @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);tag.putInt("freq",freq);}
    @Override public void load(CompoundTag tag){super.load(tag);freq=tag.getInt("freq");}
    @Override public AABB getRenderBoundingBox(){return new AABB(worldPosition.offset(-2,0,-2),worldPosition.offset(3,10,3));}
}
