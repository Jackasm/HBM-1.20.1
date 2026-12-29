package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

/** Ядро мультиблока сборочной фабрики. */
public class TileEntityMachineAssemblyFactory extends TileEntityMachineBase
        implements net.minecraft.world.MenuProvider, com.hbm.interfaces.IControlReceiver, IEnergyReceiver, IFluidStandardTransceiver, WorldlyContainer, com.hbm.tileentity.IUpgradeInfoProvider, com.hbm.api.redstoneoverradio.IRORValueProvider {
    public final AssemblyFactoryCore core = new AssemblyFactoryCore(this::setChanged);
    // Отдельный постоянный участник сети для контура охлаждения.
    private final IFluidStandardTransceiver coolantCircuit = new IFluidStandardTransceiver() {
        @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{core.water}; }
        @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{core.lps}; }
        @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{core.water, core.lps}; }
        @Override public boolean isLoaded() { return TileEntityMachineAssemblyFactory.this.isLoaded(); }
        @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
            return type == core.water.getTankType() || type == core.lps.getTankType();
        }
        @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
            long remaining = IFluidStandardTransceiver.super.transferFluid(type, pressure, amount);
            if (remaining != amount) setChanged();
            return remaining;
        }
        @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
            if (amount <= 0) return;
            IFluidStandardTransceiver.super.useUpFluid(type, pressure, amount);
            setChanged();
        }
    };
    public boolean frame;
    private com.hbm.sound.AudioWrapper audio;
    public final AssemblyFactoryAnimation[] animations = {new AssemblyFactoryAnimation(0), new AssemblyFactoryAnimation(1)};

    public TileEntityMachineAssemblyFactory(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_ASSEMBLY_FACTORY.get(), pos, state);
    }

    @Override public String[] getFunctionInfo() {
        String[] values = new String[13];
        for (int i = 0; i < 4; i++) {
            values[i] = PREFIX_VALUE + "progress" + (i + 1);
            values[4 + i] = PREFIX_VALUE + "recipe" + (i + 1);
            values[9 + i] = PREFIX_VALUE + "active" + (i + 1);
        }
        values[8] = PREFIX_VALUE + "anyactive";
        return values;
    }
    @Override public String provideRORValue(String name) {
        if ((PREFIX_VALUE + "anyactive").equals(name)) return core.isActive() ? "1" : "0";
        for (int i = 0; i < 4; i++) {
            var line = core.lines[i];
            if ((PREFIX_VALUE + "progress" + (i + 1)).equals(name)) {
                var recipe = line.getRecipe();
                return recipe == null || recipe.duration <= 0 ? "0" : Long.toString(Math.round(line.progress * 100D / recipe.duration));
            }
            if ((PREFIX_VALUE + "recipe" + (i + 1)).equals(name)) return line.selectedRecipe.isEmpty() ? "null" : line.selectedRecipe;
            if ((PREFIX_VALUE + "active" + (i + 1)).equals(name)) return line.didProcess ? "1" : "0";
        }
        return null;
    }

    @Override public Component getDisplayName() { return Component.translatable("container.machineAssemblyFactory"); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inventory, Player player) {
        return new com.hbm.inventory.container.ContainerMachineAssemblyFactory(id, inventory, this);
    }
    @Override public boolean hasPermission(Player player) {
        return isUsableByPlayer(player) && player.containerMenu instanceof com.hbm.inventory.container.ContainerMachineAssemblyFactory menu
                && menu.getMachine() == this;
    }
    @Override public void receiveControl(CompoundTag data) {
        if (!data.contains("index", 3) || !data.contains("selection", 8)) return;
        int index = data.getInt("index");
        if (index < 0 || index >= 4) return;
        core.lines[index].selectRecipe(data.getString("selection"));
        setChanged();
    }
    public ItemStackHandler getItemHandler() { return core.inventory; }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            boolean[] active = new boolean[4];
            for (int i = 0; i < 4; i++) active[i] = core.lines[i].didProcess;
            for (var animation : animations) animation.update(active);
            tickAudio();
            return;
        }
        core.upgrades.checkSlots(this, core.inventory, 1, 3);
        core.prepare();
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            BlockPos proxyPos = port.pos().relative(port.dir().getOpposite());
            if (!(level.getBlockEntity(proxyPos) instanceof com.hbm.tileentity.TileEntityProxyCombo)) continue;
            IFluidStandardTransceiver circuit = portIndex(proxyPos) == -2 ? coolantCircuit : this;
            for (FluidTankHBM tank : circuit.getReceivingTanks())
                if (tank.getTankType() != Fluids.NONE.get())
                    circuit.trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
            for (FluidTankHBM tank : circuit.getSendingTanks())
                if (tank.getFill() > 0) circuit.tryProvide(tank, level, port.pos(), port.dir());
        }
        core.process();
        if (level.getGameTime() % 20 == 0) {
            boolean next = !level.isEmptyBlock(worldPosition.above(3));
            if (next != frame) { frame = next; setChanged(); }
        }
        if (level.getGameTime() % 10 == 0) networkPackNT(25);
    }

    private void tickAudio() {
        if (core.isActive()) {
            if (audio == null) {
                audio = com.hbm.sound.SoundHelper.createLoopedSound(com.hbm.sound.ModSounds.ASSEMBLY_MOTOR.get(),
                        worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                        0.5F, 15F, 0.75F, 20);
                audio.startSound();
            }
            audio.keepAlive();
        } else stopAudio();
        for (var animation : animations) {
            if (animation.slideStarted) playAssemblySound(com.hbm.sound.ModSounds.ASSEMBLY_START.get(), 0.25F, 1.25F + level.random.nextFloat() * 0.25F);
            if (animation.cut) playAssemblySound(com.hbm.sound.ModSounds.ASSEMBLY_CUT.get(), 0.5F, 1F + level.random.nextFloat() * 0.25F);
            if (animation.strike) playAssemblySound(com.hbm.sound.ModSounds.ASSEMBLY_STRIKE.get(), 0.5F, 1F);
        }
    }
    private void playAssemblySound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                sound, net.minecraft.sounds.SoundSource.BLOCKS, volume, pitch, false);
    }
    private void stopAudio() { if (audio != null) { audio.stopSound(); audio = null; } }
    @Override public void setRemoved() { stopAudio(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { stopAudio(); super.onChunkUnloaded(); }

    @Override public java.util.HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
        var allowed = new java.util.HashMap<ItemMachineUpgrade.UpgradeType, Integer>();
        allowed.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
        allowed.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
        allowed.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
        return allowed;
    }
    @Override public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int tier, boolean extended) {
        return getValidUpgrades().containsKey(type);
    }
    @Override public void provideInfo(ItemMachineUpgrade.UpgradeType type, int tier, java.util.List<Component> info, boolean extended) {
        info.add(com.hbm.tileentity.IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_ASSEMBLY_FACTORY.get()));
    }
    @Override public long getPower() { return core.power; }
    @Override public long getMaxPower() { return core.maxPower; }
    @Override public void setPower(long amount) { core.power = Math.max(0, Math.min(core.maxPower, amount)); setChanged(); }
    @Override public long transferPower(long offered) {
        if (offered <= 0) return offered;
        long accepted = Math.min(offered, core.maxPower - core.power);
        if (accepted > 0) setPower(core.power + accepted);
        return offered - accepted;
    }
    /** Индекс порта относительно направления ядра: -2 охлаждение, -1 общий. */
    public int portIndex(BlockPos pos) {
        Direction facing = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
        Direction lateral = facing.getCounterClockWise();
        int dx = pos.getX() - worldPosition.getX(), dz = pos.getZ() - worldPosition.getZ();
        int forward = dx * facing.getStepX() + dz * facing.getStepZ();
        int side = dx * lateral.getStepX() + dz * lateral.getStepZ();
        if (Math.abs(forward) == 2 && Math.abs(side) == 1) return -2;
        if (Math.abs(side) == 2 && Math.abs(forward) == 1)
            return (side > 0 ? 0 : 2) + (forward > 0 ? 0 : 1);
        return -1;
    }
    public FluidTankHBM[] receivingAt(BlockPos pos) {
        int index = portIndex(pos);
        if (index == -2) return new FluidTankHBM[]{core.water};
        return new FluidTankHBM[]{core.lines[0].inputTank, core.lines[1].inputTank,
                core.lines[2].inputTank, core.lines[3].inputTank};
    }
    public FluidTankHBM[] sendingAt(BlockPos pos) {
        if (portIndex(pos) == -2) return new FluidTankHBM[]{core.lps};
        return new FluidTankHBM[]{core.lines[0].outputTank, core.lines[1].outputTank,
                core.lines[2].outputTank, core.lines[3].outputTank};
    }
    public boolean allowsInputAt(BlockPos pos, int slot) {
        int index = portIndex(pos);
        return index == -1 || index >= 0 && slot >= core.lines[index].inputSlot
                && slot < core.lines[index].outputSlot;
    }
    public net.minecraftforge.fluids.capability.IFluidHandler fluidHandlerAt(BlockPos pos) {
        return new net.minecraftforge.fluids.capability.IFluidHandler() {
            private FluidTankHBM[] inputs() { return receivingAt(pos); }
            private FluidTankHBM[] outputs() { return sendingAt(pos); }
            private FluidTankHBM tank(int index) {
                var in = inputs();
                return index < in.length ? in[index] : outputs()[index - in.length];
            }
            @Override public int getTanks() { return inputs().length + outputs().length; }
            @Override public net.minecraftforge.fluids.FluidStack getFluidInTank(int index) { return tank(index).getFluid(); }
            @Override public int getTankCapacity(int index) { return tank(index).getCapacity(); }
            @Override public boolean isFluidValid(int index, net.minecraftforge.fluids.FluidStack stack) {
                return index >= 0 && index < inputs().length && tank(index).getPressure() == 0 && tank(index).isFluidValid(stack);
            }
            @Override public int fill(net.minecraftforge.fluids.FluidStack stack, FluidAction action) {
                if (stack.isEmpty()) return 0;
                int filled = 0;
                for (var tank : inputs()) {
                    if (tank.getPressure() != 0) continue;
                    var remaining = stack.copy();
                    remaining.setAmount(stack.getAmount() - filled);
                    filled += tank.fill(remaining, action);
                    if (filled >= stack.getAmount()) break;
                }
                if (filled > 0 && action.execute()) setChanged();
                return filled;
            }
            @Override public net.minecraftforge.fluids.FluidStack drain(net.minecraftforge.fluids.FluidStack stack, FluidAction action) {
                if (stack.isEmpty()) return net.minecraftforge.fluids.FluidStack.EMPTY;
                for (var tank : outputs()) {
                    if (tank.getPressure() != 0) continue;
                    var result = tank.drain(stack, action);
                    if (!result.isEmpty()) {
                        if (action.execute()) setChanged();
                        return result;
                    }
                }
                return net.minecraftforge.fluids.FluidStack.EMPTY;
            }
            @Override public net.minecraftforge.fluids.FluidStack drain(int amount, FluidAction action) {
                if (amount <= 0) return net.minecraftforge.fluids.FluidStack.EMPTY;
                for (var tank : outputs()) {
                    if (tank.getPressure() != 0) continue;
                    var result = tank.drain(amount, action);
                    if (!result.isEmpty()) {
                        if (action.execute()) setChanged();
                        return result;
                    }
                }
                return net.minecraftforge.fluids.FluidStack.EMPTY;
            }
        };
    }
    @Override public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{core.lines[0].inputTank, core.lines[1].inputTank,
                core.lines[2].inputTank, core.lines[3].inputTank};
    }
    @Override public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{core.lines[0].outputTank, core.lines[1].outputTank,
                core.lines[2].outputTank, core.lines[3].outputTank};
    }
    @Override public FluidTankHBM[] getAllTanks() {
        FluidTankHBM[] tanks = new FluidTankHBM[10];
        System.arraycopy(getReceivingTanks(), 0, tanks, 0, 4);
        System.arraycopy(getSendingTanks(), 0, tanks, 4, 4);
        tanks[8] = core.water;
        tanks[9] = core.lps;
        return tanks;
    }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) { return true; }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return amount;
        long remaining = IFluidStandardTransceiver.super.transferFluid(type, pressure, amount);
        if (remaining != amount) setChanged();
        return remaining;
    }
    @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return;
        IFluidStandardTransceiver.super.useUpFluid(type, pressure, amount);
        setChanged();
    }

    @Override public int getContainerSize() { return 60; }
    @Override public boolean isEmpty() {
        for (int i = 0; i < 60; i++) if (!getItem(i).isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return core.inventory.getStackInSlot(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { return core.inventory.extractItem(slot, amount, false); }
    @Override public ItemStack removeItemNoUpdate(int slot) { return removeItem(slot, Integer.MAX_VALUE); }
    @Override public void setItem(int slot, ItemStack stack) { core.inventory.setStackInSlot(slot, stack); }
    @Override public boolean stillValid(Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { for (int i = 0; i < 60; i++) setItem(i, ItemStack.EMPTY); }
    @Override public int[] getSlotsForFace(Direction side) {
        return java.util.stream.IntStream.range(4, 60).filter(i -> (i - 4) % 14 != 0).toArray();
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return core.inventory.isItemValid(slot, stack); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 4 && slot < 60 && (slot - 4) % 14 > 0 && (slot - 4) % 14 < 13
                && canPlaceItem(slot, stack) && core.lines[(slot - 4) / 14].acceptsIngredient(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (slot < 4 || slot >= 60) return false;
        int local = (slot - 4) % 14;
        if (local == 13) return true;
        if (local == 0) return false;
        return !core.lines[(slot - 4) / 14].acceptsIngredient(slot, stack);
    }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("factory", core.save());
        tag.putBoolean("frame", frame);
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("factory")) core.load(tag.getCompound("factory"));
        frame = tag.getBoolean("frame");
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        new FriendlyByteBuf(buf).writeNbt(saveWithoutMetadata());
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        CompoundTag tag = new FriendlyByteBuf(buf).readNbt();
        if (tag != null) load(tag);
    }
}
