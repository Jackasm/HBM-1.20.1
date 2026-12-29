package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.fluid.*;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.*;
import com.hbm.items.machine.ItemPistons;
import com.hbm.tileentity.*;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityMachineCombustionEngine extends TileEntityMachinePolluting implements com.hbm.api.redstoneoverradio.IRORInteractive, com.hbm.api.redstoneoverradio.IRORValueProvider, net.minecraft.world.MenuProvider, IEnergyProvider, IFluidStandardTransceiver, com.hbm.interfaces.IControlReceiver, com.hbm.api.fluid.IFluidCopiable {
    public static final long maxPower = 2_500_000;
    public long power;
    public boolean isOn, wasOn;
    public int setting, tenth, playersUsing;
    public float doorAngle, prevDoorAngle;
    private com.hbm.sound.AudioWrapper audio;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.DIESEL.get(), 24_000);
    private final ItemStackHandler inventory = new ItemStackHandler(5) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case 0 -> com.hbm.inventory.FluidContainerRegistry.getFluidContent(stack, tank.getTankType()) > 0;
                case 2 -> stack.getItem() instanceof ItemPistons;
                case 3 -> stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
                case 4 -> stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
                default -> false;
            };
        }
    };
    private final net.minecraftforge.common.util.LazyOptional<net.minecraftforge.items.IItemHandler> inventoryCap =
            net.minecraftforge.common.util.LazyOptional.of(() -> inventory);
    public TileEntityMachineCombustionEngine(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_COMBUSTION_ENGINE.get(), pos, state, 50);
    }
    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("container.combustionEngine");
    }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerCombustionEngine(id, inv, this);
    }
    public ItemStackHandler getItemHandler() { return inventory; }
    @Override public <T> net.minecraftforge.common.util.@NotNull LazyOptional<T> getCapability(@NotNull net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); inventoryCap.invalidate(); stopAudio(); }
    @Override public void setRemoved() { super.setRemoved(); stopAudio(); }
    @Override public void onChunkUnloaded() { super.onChunkUnloaded(); stopAudio(); }
    private void stopAudio() {
        if (audio != null) { audio.stopSound(); audio = null; }
    }
    private void tickAudio() {
        if (!wasOn) { stopAudio(); return; }
        if (audio == null || !audio.isPlaying()) {
            stopAudio();
            audio = com.hbm.sound.SoundHelper.createLoopedSound(com.hbm.sound.ModSounds.COMBUSTION_ENGINE.get(),
                    worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 1F, 10F, 1F, 20);
            audio.startSound();
        }
        audio.updateVolume(getVolume(1F));
        audio.keepAlive();
    }

    public double getEfficiency() {
        var trait = tank.getTankType().getTrait(FT_Combustible.class);
        return trait != null && inventory.getStackInSlot(2).getItem() instanceof ItemPistons piston
                ? piston.efficiency(trait.getGrade()) : 0;
    }
    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            tickAudio();
            prevDoorAngle = doorAngle;
            float speed = doorAngle / 10F + 3;
            doorAngle = net.minecraft.util.Mth.clamp(doorAngle + (playersUsing > 0 ? speed : -speed), 0F, 135F);
            return;
        }
        for (Library.PosDir port : getPortConnections()) {
            tryProvide(level, port.pos(), port.dir());
            trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
            sendSmoke(port.pos(), port.dir());
        }
        ItemStack[] slots = new ItemStack[5];
        for (int i = 0; i < slots.length; i++) slots[i] = inventory.getStackInSlot(i);
        tank.loadTank(0, 1, slots, inventory);
        var previousType = tank.getTankType();
        tank.setType(4, 4, slots, inventory);
        if (previousType != tank.getTankType()) tenth = 0;
        wasOn = false;
        int fill = tank.getFill() * 10 + tenth;
        double efficiency = getEfficiency();
        if (isOn && setting > 0 && fill > 0 && efficiency > 0) {
            int burn = Math.min(fill, setting * 2);
            var trait = tank.getTankType().getTrait(FT_Combustible.class);
            power += burn * (trait.getCombustionEnergy() / 10_000D) * efficiency;
            fill -= burn;
            if (level.getGameTime() % 5 == 0 && burn > 0)
                pollute(tank.getTankType(), FluidTrait.FluidReleaseType.BURN, burn * 0.5F);
            wasOn = burn > 0;
            tank.setFill(fill / 10);
            tenth = fill % 10;
        }
        power = Library.chargeItemsFromTE(inventory, 3, power, power);
        power = Math.min(power, maxPower);
        networkPackNT(50);
        setChanged();
    }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long value) { power = value; setChanged(); }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank}; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) { return dir != Direction.DOWN; }
    @Override public boolean canConnect(Direction dir) { return dir != Direction.DOWN; }
    @Override public String[] getFunctionInfo() {
        return new String[]{"VAL:state", "VAL:throttle", "VAL:power", "VAL:fuel", "VAL:efficiency", "FUN:setstate!state", "FUN:setthrottle!throttle"};
    }
    @Override public String provideRORValue(String name) {
        return switch (name) {
            case "VAL:state" -> isOn ? "1" : "0";
            case "VAL:throttle" -> Integer.toString(setting);
            case "VAL:power" -> Long.toString(power);
            case "VAL:fuel" -> Integer.toString(tank.getFill());
            case "VAL:efficiency" -> Double.toString(getEfficiency() * 100);
            default -> null;
        };
    }
    @Override public String runRORFunction(String name, String[] params) {
        if (params.length != 1) return null;
        switch (name) {
            case "FUN:setstate" -> isOn = com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[0],0,1) == 1;
            case "FUN:setthrottle" -> setting = com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[0],0,30);
            default -> { return null; }
        }
        setChanged();
        return null;
    }
    @Override public CompoundTag getSettings(net.minecraft.world.level.Level world, BlockPos pos) {
        CompoundTag tag = com.hbm.api.fluid.IFluidCopiable.super.getSettings(world,pos);
        tag.putBoolean("isOn",isOn);
        tag.putInt("burnRate",setting);
        return tag;
    }
    @Override public void pasteSettings(CompoundTag tag, int index, net.minecraft.world.level.Level world, net.minecraft.world.entity.player.Player player, BlockPos pos) {
        var oldType = tank.getTankType();
        com.hbm.api.fluid.IFluidCopiable.super.pasteSettings(tag,index,world,player,pos);
        if (oldType != tank.getTankType()) tenth = 0;
        if (tag.contains("isOn")) isOn = tag.getBoolean("isOn");
        if (tag.contains("burnRate")) setting = net.minecraft.util.Mth.clamp(tag.getInt("burnRate"),0,30);
        setChanged();
    }
    @Override public FluidTankHBM getTankToPaste() { return tank; }
    @Override public boolean hasPermission(net.minecraft.world.entity.player.Player player) {
        return player.distanceToSqr(worldPosition.getX()+.5, worldPosition.getY()+.5, worldPosition.getZ()+.5) < 625;
    }
    @Override public void receiveControl(CompoundTag data) {
        if (data.contains("turnOn")) isOn = !isOn;
        if (data.contains("setting")) setting = net.minecraft.util.Mth.clamp(data.getInt("setting"), 0, 30);
        setChanged();
    }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("setting", setting);
        tag.putInt("tenth", tenth);
        tag.putBoolean("isOn", isOn);
        tank.writeToNBT(tag, "tank");
        tag.put("inventory", inventory.serializeNBT());
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        setting = tag.getInt("setting");
        tenth = tag.getInt("tenth");
        isOn = tag.getBoolean("isOn");
        tank.readFromNBT(tag, "tank");
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeInt(playersUsing);
        buf.writeInt(setting);
        buf.writeLong(power);
        buf.writeBoolean(isOn);
        buf.writeBoolean(wasOn);
        tank.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        playersUsing = buf.readInt();
        setting = buf.readInt();
        power = buf.readLong();
        isOn = buf.readBoolean();
        wasOn = buf.readBoolean();
        tank.deserialize(buf);
    }
}
