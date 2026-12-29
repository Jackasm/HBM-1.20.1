package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemSilexMaterial;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import java.util.Arrays;

public class TileEntityMachineRadGen extends TileEntityMachineBase implements IEnergyProvider, IRORValueProvider, net.minecraft.world.MenuProvider {
    public final int[] progress=new int[12], maxProgress=new int[12], production=new int[12];
    public final ItemStack[] processing=new ItemStack[12];
    public static final long maxPower=1_000_000;
    public long power;
    public int output;
    public boolean isOn;
    public record Fuel(int power,int duration,ItemStack result) {}
    public static Fuel fuel(ItemStack stack) {
        if(stack.isEmpty()) return null;
        int variant=ItemSilexMaterial.variant(stack);
        if(stack.is(ModItems.SCRAP_NUCLEAR.get())) return new Fuel(50,6000,ItemStack.EMPTY);
        if(stack.is(ModItems.GEM_RAD.get())) return new Fuel(25000,36000,new ItemStack(Items.DIAMOND));
        if(variant<0) return null;
        if(variant<8 && stack.is(ModItems.NUCLEAR_WASTE_SHORT.get())) return new Fuel(1500,36000,ItemSilexMaterial.stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(),1,variant));
        if(variant<8 && stack.is(ModItems.NUCLEAR_WASTE_SHORT_TINY.get())) return new Fuel(150,3600,ItemSilexMaterial.stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED_TINY.get(),1,variant));
        if(variant<5 && stack.is(ModItems.NUCLEAR_WASTE_LONG.get())) return new Fuel(500,144000,ItemSilexMaterial.stack(ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get(),1,variant));
        if(variant<5 && stack.is(ModItems.NUCLEAR_WASTE_LONG_TINY.get())) return new Fuel(50,14400,ItemSilexMaterial.stack(ModItems.NUCLEAR_WASTE_LONG_DEPLETED_TINY.get(),1,variant));
        return null;
    }
    private final ItemStackHandler inventory=new ItemStackHandler(24) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot,@NotNull ItemStack stack) { return slot<12 && fuel(stack)!=null; }
    };
    public ItemStackHandler getItemHandler() { return inventory; }
    private final LazyOptional<IItemHandler> automation=LazyOptional.of(()->new IItemHandler() {
        public int getSlots(){return 24;}
        public @NotNull ItemStack getStackInSlot(int slot){return inventory.getStackInSlot(slot);}
        public int getSlotLimit(int slot){return inventory.getSlotLimit(slot);}
        public boolean isItemValid(int slot,@NotNull ItemStack stack){
            if(!inventory.isItemValid(slot,stack)) return false;
            ItemStack current=inventory.getStackInSlot(slot);
            if(current.isEmpty()) return true;
            for(int j=0;j<12;j++){
                ItemStack other=inventory.getStackInSlot(j);
                if(other.isEmpty() || ItemStack.isSameItemSameTags(other,stack) && other.getCount()<current.getCount()) return false;
            }
            return true;
        }
        public @NotNull ItemStack insertItem(int slot,@NotNull ItemStack stack,boolean simulate){
            return isItemValid(slot,stack)?inventory.insertItem(slot,stack,simulate):stack;
        }
        public @NotNull ItemStack extractItem(int slot,int amount,boolean simulate){
            return slot>=12?inventory.extractItem(slot,amount,simulate):ItemStack.EMPTY;
        }
    });
    public TileEntityMachineRadGen(BlockPos pos,BlockState state){
        super(ModTileEntity.MACHINE_RADGEN.get(),pos,state);
        Arrays.fill(processing,ItemStack.EMPTY);
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap,Direction side){
        if(cap==ForgeCapabilities.ITEM_HANDLER)return automation.cast();
        return super.getCapability(cap,side);
    }
    @Override public void invalidateCaps(){super.invalidateCaps();automation.invalidate();}
    private boolean fits(int i,ItemStack result){
        ItemStack out=inventory.getStackInSlot(i+12);
        return result.isEmpty() || out.isEmpty() || ItemStack.isSameItemSameTags(out,result) && out.getCount()+result.getCount()<=out.getMaxStackSize();
    }
    public void tick(){
        if(level==null || level.isClientSide)return;
        // Original generator provides power at its rear port only.
        var ports=getPortConnections();
        if(!ports.isEmpty()){
            var port=ports.get(0);
            if(level.hasChunkAt(port.pos()))tryProvide(level,port.pos(),port.dir());
        }
        output=0;
        for(int i=0;i<12;i++){
            if(!processing[i].isEmpty())continue;
            ItemStack input=inventory.getStackInSlot(i);
            Fuel f=fuel(input);
            if(f==null || !fits(i,f.result()))continue;
            progress[i]=0;maxProgress[i]=f.duration();production[i]=f.power();
            processing[i]=inventory.extractItem(i,1,false);
        }
        isOn=false;
        for(int i=0;i<12;i++){
            if(processing[i].isEmpty())continue;
            Fuel f=fuel(processing[i]);
            if(f==null){processing[i]=ItemStack.EMPTY;continue;}
            if(progress[i]>=maxProgress[i] && !fits(i,f.result()))continue;
            if(progress[i]<maxProgress[i]){
                isOn=true;power+=production[i];output+=production[i];progress[i]++;
            }
            if(progress[i]>=maxProgress[i] && fits(i,f.result())){
                ItemStack result=f.result();
                if(!result.isEmpty()){
                    ItemStack out=inventory.getStackInSlot(i+12);
                    if(out.isEmpty())inventory.setStackInSlot(i+12,result.copy());
                    else {ItemStack merged=out.copy();merged.grow(result.getCount());inventory.setStackInSlot(i+12,merged);}
                }
                progress[i]=0;processing[i]=ItemStack.EMPTY;
            }
        }
        power=Math.min(power,maxPower);
        networkPackNT(50);setChanged();
    }
    public boolean isEnergyPort(BlockPos pos,Direction side){
        var ports=getPortConnections();
        if(ports.isEmpty() || side==null)return false;
        var port=ports.get(0);
        return port.dir()==side && port.pos().relative(side.getOpposite()).equals(pos);
    }
    @Override public long getPower(){return power;}
    @Override public long getMaxPower(){return maxPower;}
    @Override public void setPower(long value){power=Math.max(0,Math.min(value,maxPower));setChanged();}
    @Override public net.minecraft.network.chat.Component getDisplayName(){return net.minecraft.network.chat.Component.translatable("block.hbm.machines.machine_radgen");}
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,net.minecraft.world.entity.player.Inventory inv,net.minecraft.world.entity.player.Player player){
        return new com.hbm.inventory.container.ContainerMachineRadGen(id,inv,worldPosition);
    }
    @Override protected void saveAdditional(@NotNull CompoundTag tag){
        super.saveAdditional(tag);tag.put("inventory",inventory.serializeNBT());
        tag.putIntArray("progress",progress);tag.putIntArray("maxProgress",maxProgress);tag.putIntArray("production",production);
        tag.putLong("power",power);tag.putBoolean("isOn",isOn);
        ListTag list=new ListTag();
        for(int i=0;i<12;i++)if(!processing[i].isEmpty()){CompoundTag entry=processing[i].save(new CompoundTag());entry.putByte("slot",(byte)i);list.add(entry);}
        tag.put("progressing",list);
    }
    private static void readArray(CompoundTag tag,String key,int[] target){
        Arrays.fill(target,0);int[] data=tag.getIntArray(key);if(data.length==12)System.arraycopy(data,0,target,0,12);
    }
    @Override public void load(@NotNull CompoundTag tag){
        super.load(tag);if(tag.contains("inventory"))inventory.deserializeNBT(tag.getCompound("inventory"));
        readArray(tag,"progress",progress);readArray(tag,"maxProgress",maxProgress);readArray(tag,"production",production);
        power=tag.getLong("power");isOn=tag.getBoolean("isOn");Arrays.fill(processing,ItemStack.EMPTY);
        ListTag list=tag.getList("progressing",10);
        for(int i=0;i<list.size();i++){CompoundTag entry=list.getCompound(i);int slot=entry.getByte("slot");if(slot>=0 && slot<12)processing[slot]=ItemStack.of(entry);}
    }
    @Override public void serialize(ByteBuf buf){
        super.serialize(buf);for(int[] a:new int[][]{progress,maxProgress,production})for(int v:a)buf.writeInt(v);
        buf.writeLong(power);buf.writeBoolean(isOn);buf.writeInt(output);
    }
    @Override public void deserialize(ByteBuf buf){
        super.deserialize(buf);for(int[] a:new int[][]{progress,maxProgress,production})for(int i=0;i<12;i++)a[i]=buf.readInt();
        power=buf.readLong();isOn=buf.readBoolean();output=buf.readInt();
    }
    @Override public String[] getFunctionInfo(){
        String[] result=new String[27];result[0]="VAL:state";result[1]="VAL:power";result[2]="VAL:output";
        for(int i=0;i<12;i++){result[3+i]="VAL:output"+(i+1);result[15+i]="VAL:progress"+(i+1);}return result;
    }
    @Override public String provideRORValue(String name){
        if(name.equals("VAL:state"))return isOn?"1":"0";
        if(name.equals("VAL:power"))return Long.toString(power);
        if(name.equals("VAL:output"))return Integer.toString(output);
        for(int i=0;i<12;i++){
            if(name.equals("VAL:output"+(i+1)))return Integer.toString(production[i]);
            if(name.equals("VAL:progress"+(i+1)))return Integer.toString(progress[i]*100/Math.max(1,maxProgress[i]));
        }return null;
    }
}
