package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.pollution.PollutionType;
import com.hbm.inventory.fluid.*;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.items.ModItems;
import com.hbm.util.HBMEnums;
import com.hbm.items.ItemEnumMulti;
import com.hbm.tileentity.*;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;

/** Дровяной генератор: твёрдое топливо или горючая жидкость, без расхода при полном буфере. */
public class TileEntityMachineWoodBurner extends TileEntityMachineBase implements net.minecraft.world.MenuProvider,
        IEnergyProvider, IFluidStandardTransceiver {
    public static final long maxPower = 100_000;
    public long power;
    public int burnTime, maxBurnTime, powerGen;
    public boolean isOn, liquidBurn;
    private final long[] ash = new long[3];
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.WOODOIL.get(),16_000);
    private final ItemStackHandler inventory = new ItemStackHandler(6) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (!isSlotActive(slot)) return false;
            return switch(slot) {
                case 0 -> getFuelTime(stack) > 0;
                case 2 -> stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
                case 3 -> com.hbm.inventory.FluidContainerRegistry.getFluidContent(stack,tank.getTankType()) > 0;
                case 5 -> stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
                default -> false;
            };
        }
    };
    // Внешняя автоматизация видит только топливо и золу, как в оригинале.
    private final IItemHandler automation = new IItemHandler() {
        private int mapped(int slot) { if(slot < 0 || slot > 1) throw new IndexOutOfBoundsException(slot); return slot; }
        public int getSlots() { return 2; }
        public @NotNull ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(mapped(slot)); }
        public @NotNull ItemStack insertItem(int slot,@NotNull ItemStack stack,boolean simulate) {
            return mapped(slot) == 0 ? inventory.insertItem(0,stack,simulate) : stack;
        }
        public @NotNull ItemStack extractItem(int slot,int amount,boolean simulate) {
            return mapped(slot) == 1 ? inventory.extractItem(1,amount,simulate) : ItemStack.EMPTY;
        }
        public int getSlotLimit(int slot) { return inventory.getSlotLimit(mapped(slot)); }
        public boolean isItemValid(int slot,@NotNull ItemStack stack) { return mapped(slot) == 0 && inventory.isItemValid(0,stack); }
    };
    private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> automation);
    public TileEntityMachineWoodBurner(BlockPos pos,BlockState state) { super(ModTileEntity.MACHINE_WOOD_BURNER.get(),pos,state); }
    public ItemStackHandler getItemHandler() { return inventory; }
    public boolean isSlotActive(int slot) {
        return slot == 5 || (liquidBurn ? slot >= 2 && slot <= 4 : slot == 0 || slot == 1);
    }
    public static final int TICKS_PER_ASH = 2000;

    public static HBMEnums.EnumAshType getAshType(ItemStack fuel) {
        return fuel.is(ItemTags.LOGS) || fuel.is(ItemTags.PLANKS)
                ? HBMEnums.EnumAshType.WOOD : TileEntityFireboxBase.getAshFromFuel(fuel);
    }

    public static int getFuelTime(ItemStack stack) {
        int base = net.minecraftforge.common.ForgeHooks.getBurnTime(stack,net.minecraft.world.item.crafting.RecipeType.SMELTING);
        // Современные теги заменяют OreDictionary logWood/plankWood.
        int multiplier = stack.is(ItemTags.LOGS) ? 4 : stack.is(ItemTags.PLANKS) ? 2 : 1;
        return (int)Math.min(Integer.MAX_VALUE,(long)base * multiplier);
    }
    public void tick() {
        if(level == null) return;
        if(level.isClientSide) {
            if(powerGen > 0) {
                Direction dir = getBlockState().getValue(BlockDummyable.FACING);
                BlockPos chimney = worldPosition.relative(dir.getOpposite()).relative(dir.getClockWise());
                level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,chimney.getX()+.5,chimney.getY()+4,chimney.getZ()+.5,0,.05,0);
            }
            return;
        }
        for(Library.PosDir port : getPortConnections()) {
            tryProvide(level,port.pos(),port.dir());
            if (liquidBurn) trySubscribe(tank.getTankType(),level,port.pos(),port.dir());
        }
        if (liquidBurn) {
            ItemStack[] slots = new ItemStack[6];
            for(int i=0;i<6;i++) slots[i]=inventory.getStackInSlot(i);
            tank.setType(2,2,slots,inventory);
            tank.loadTank(3,4,slots,inventory);
        }
        power=Library.chargeItemsFromTE(inventory,5,power,power);
        powerGen=0;
        if(!liquidBurn) {
            if(burnTime <= 0) {
                ItemStack fuel=inventory.getStackInSlot(0);
                int time=getFuelTime(fuel);
                if(time > 0) {
                    HBMEnums.EnumAshType type = fuel.is(ItemTags.LOGS) || fuel.is(ItemTags.PLANKS)
                            ? HBMEnums.EnumAshType.WOOD : TileEntityFireboxBase.getAshFromFuel(fuel);
                    int index = type == HBMEnums.EnumAshType.WOOD ? 0 : type == HBMEnums.EnumAshType.COAL ? 1 : 2;
                    ash[index]+=time;
                    for(int i=0;i<3;i++) while(ash[i]>=TICKS_PER_ASH && outputAsh(i)) ash[i]-=TICKS_PER_ASH;
                    burnTime=maxBurnTime=time;
                    ItemStack remainder=fuel.getCraftingRemainingItem();
                    fuel.shrink(1);
                    if(fuel.isEmpty()) inventory.setStackInSlot(0,remainder);
                    else inventory.setStackInSlot(0,fuel);
                }
            } else if(isOn && power<maxPower) { burnTime--; powerGen=100; }
        } else if(isOn && power<maxPower && tank.getFill()>0) {
            var trait=tank.getTankType().getTrait(FT_Flammable.class);
            if(trait!=null) {
                int used=Math.min(2,tank.getFill());
                powerGen=(int)Math.min(Integer.MAX_VALUE,trait.getHeatEnergy()*used/2000L);
                tank.setFill(tank.getFill()-used);
                if(level.getGameTime()%20==0) PollutionHandler.incrementPollution(level,worldPosition,PollutionType.SOOT,PollutionHandler.SOOT_PER_SECOND*used/2F);
            }
        }
        if(!liquidBurn && powerGen>0 && level.getGameTime()%20==0)
            PollutionHandler.incrementPollution(level,worldPosition,PollutionType.SOOT,PollutionHandler.SOOT_PER_SECOND);
        power=Math.min(maxPower,power+powerGen);
        setChanged();
        networkPackNT(25);
    }
    private boolean outputAsh(int index) {
        var type = index==0 ? HBMEnums.EnumAshType.WOOD : index==1 ? HBMEnums.EnumAshType.COAL : HBMEnums.EnumAshType.MISC;
        ItemStack next=ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(),type), current=inventory.getStackInSlot(1);
        if(current.isEmpty()) { inventory.setStackInSlot(1,next); return true; }
        if(ItemStack.isSameItemSameTags(current,next) && current.getCount()<current.getMaxStackSize()) {
            current.grow(1); inventory.setStackInSlot(1,current); return true;
        }
        return false;
    }
    @Override public net.minecraft.network.chat.Component getDisplayName() { return net.minecraft.network.chat.Component.translatable("container.machineWoodBurner"); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,net.minecraft.world.entity.player.Inventory inv,net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerWoodBurner(id,inv,this);
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull net.minecraftforge.common.capabilities.Capability<T> cap,Direction side) {
        if(cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        return super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); inventoryCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); inventoryCap=LazyOptional.of(() -> automation); }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long value) { power=Math.max(0,Math.min(maxPower,value)); setChanged(); }
    @Override public boolean canConnect(Direction dir) { return dir==getBlockState().getValue(BlockDummyable.FACING).getOpposite(); }
    @Override public boolean canConnect(FluidTypeHBM type,Direction dir) { return canConnect(dir); }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[0]; }
    @Override public FluidTankHBM[] getReceivingTanks() { return liquidBurn ? new FluidTankHBM[]{tank} : new FluidTankHBM[0]; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank}; }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition.offset(-1,0,-1),worldPosition.offset(2,6,2)); }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag); tag.putLong("power",power); tag.putInt("burnTime",burnTime); tag.putInt("maxBurnTime",maxBurnTime);
        tag.putBoolean("isOn",isOn); tag.putBoolean("liquidBurn",liquidBurn); tag.putLongArray("ash",ash);
        tag.put("inventory",inventory.serializeNBT()); tank.writeToNBT(tag,"tank");
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag); setPower(tag.getLong("power")); burnTime=Math.max(0,tag.getInt("burnTime")); maxBurnTime=Math.max(burnTime,tag.getInt("maxBurnTime"));
        isOn=tag.getBoolean("isOn"); liquidBurn=tag.getBoolean("liquidBurn");
        long[] saved=tag.getLongArray("ash"); for(int i=0;i<3;i++) ash[i]=i<saved.length?Math.max(0,saved[i]):0;
        if(tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory")); tank.readFromNBT(tag,"tank");
    }
    @Override public void serialize(ByteBuf buf) { super.serialize(buf); buf.writeLong(power); buf.writeInt(burnTime); buf.writeInt(maxBurnTime); buf.writeInt(powerGen); buf.writeBoolean(isOn); buf.writeBoolean(liquidBurn); tank.serialize(buf); }
    @Override public void deserialize(ByteBuf buf) { super.deserialize(buf); power=buf.readLong(); burnTime=buf.readInt(); maxBurnTime=buf.readInt(); powerGen=buf.readInt(); isOn=buf.readBoolean(); liquidBurn=buf.readBoolean(); tank.deserialize(buf); }
}
