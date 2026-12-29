package com.hbm.tileentity.machine.oil;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.VacuumRefineryRecipes;
import com.hbm.items.fluid.ItemFluidContainer;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.items.fluid.ItemGasTank;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityMachineVacuumDistill extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardTransceiver, net.minecraft.world.MenuProvider, com.hbm.tileentity.IPersistentNBT {

    public static final long MAX_POWER = 1_000_000;
    public static final int POWER_PER_OP = 10_000;
    public static final int INPUT_PER_OP = 100;

    public final FluidTankHBM[] tanks = new FluidTankHBM[5];
    public long power;
    public boolean isOn;

    private final ItemStackHandler inventory = new ItemStackHandler(12) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            boolean isLiquidContainer = stack.getItem() instanceof ItemFluidContainer && !(stack.getItem() instanceof ItemGasTank);
            if (slot == 0) return stack.getItem() instanceof IBatteryItem;
            if (slot >= 3 && slot <= 8 && slot % 2 != 0) return isLiquidContainer;
            if (slot == 9) return ItemFluidContainer.acceptsGasContainerSlot(stack);
            if (slot == 11) return stack.getItem() instanceof ItemFluidID;
            return false;
        }
    };

    public TileEntityMachineVacuumDistill(BlockPos pos, BlockState state) {
        this(ModTileEntity.MACHINE_VACUUM_DISTILL.get(), pos, state);
    }

    public TileEntityMachineVacuumDistill(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                          BlockPos pos, BlockState state) {
        super(type, pos, state);
        tanks[0] = new FluidTankHBM(Fluids.OIL.get(), 64_000).withPressure(2);
        tanks[1] = new FluidTankHBM(Fluids.HEAVYOIL_VACUUM.get(), 24_000);
        tanks[2] = new FluidTankHBM(Fluids.REFORMATE.get(), 24_000);
        tanks[3] = new FluidTankHBM(Fluids.LIGHTOIL_VACUUM.get(), 24_000);
        tanks[4] = new FluidTankHBM(Fluids.SOURGAS.get(), 24_000);
    }

    public ItemStackHandler getItemHandler() {
        return inventory;
    }

    public void tick() {
        if (level == null || level.isClientSide) return;

        isOn = false;
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        // Идентификатор жидкости в слоте 11 задаёт тип входа, как в эталонном ГУИ.
        var identifier = inventory.getStackInSlot(11);
        if (identifier.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier id && level != null) {
            tanks[0].setType(id.getType(level, worldPosition, identifier));
        }
        refine();

        tanks[1].unloadTank(3, 4, slots(), inventory);
        tanks[2].unloadTank(5, 6, slots(), inventory);
        tanks[3].unloadTank(7, 8, slots(), inventory);
        tanks[4].unloadTank(9, 10, slots(), inventory);

        // The core is surrounded by dummies. Connect to real external
        // neighbours of the eight port faces, not to the core's four sides.
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
            for (int i = 1; i < 5; i++) sendFluid(tanks[i], level, port.pos(), port.dir());
        }
        networkPackNT(150);
    }

    private ItemStack[]  slots() {
        ItemStack[] allSlots = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < allSlots.length; i++) {
            allSlots[i] = inventory.getStackInSlot(i);
        }

        return allSlots;
    }

    private void refine() {
        VacuumRefineryRecipes.VacuumRecipe recipe = VacuumRefineryRecipes.getVacuum(tanks[0].getTankType());
        if (recipe == null) {
            for (int i = 1; i < 5; i++) tanks[i].setType(Fluids.NONE.get());
            return;
        }
        FluidStackHBM[] outputs = recipe.outputs();
        for (int i = 0; i < outputs.length; i++) tanks[i + 1].setType(outputs[i].type);
        if (power < POWER_PER_OP || tanks[0].getFill() < INPUT_PER_OP) return;
        for (int i = 0; i < outputs.length; i++) {
            if (tanks[i + 1].getFill() + outputs[i].fill > tanks[i + 1].getMaxFill()) return;
        }
        isOn = true;
        power -= POWER_PER_OP;
        tanks[0].setFill(tanks[0].getFill() - INPUT_PER_OP);
        for (int i = 0; i < outputs.length; i++) tanks[i + 1].setFill(tanks[i + 1].getFill() + outputs[i].fill);
        setChanged();
    }

    @Override public void serialize(ByteBuf buf) { super.serialize(buf); buf.writeLong(power); buf.writeBoolean(isOn); for (FluidTankHBM t : tanks) t.serialize(buf); }
    @Override public void deserialize(ByteBuf buf) { super.deserialize(buf); power = buf.readLong(); isOn = buf.readBoolean(); for (FluidTankHBM t : tanks) t.deserialize(buf); }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) { super.saveAdditional(tag); tag.putLong("power", power); for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "t" + i); tag.put("inventory", inventory.serializeNBT()); }
    @Override public void load(@NotNull CompoundTag tag) { super.load(tag); power = tag.getLong("power"); for (int i = 0; i < tanks.length; i++) tanks[i].readFromNBT(tag, "t" + i); if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory")); }


    /**
     * Preserve energy and liquids in the broken machine item. Inventory
     * items are dropped separately by the corresponding Block implementation.
     */
    @Override
    public void writeNBT(@NotNull CompoundTag nbt) {
        boolean empty = power == 0;
        for (FluidTankHBM tank : tanks) {
            if (tank.getFill() > 0) empty = false;
        }
        if (empty) return;
        CompoundTag stored = new CompoundTag();
        stored.putLong("power", power);
        for (int i = 0; i < tanks.length; i++) {
            tanks[i].writeToNBT(stored, "t" + i);
        }
        nbt.put(NBT_PERSISTENT_KEY, stored);
    }

    @Override
    public void readNBT(@NotNull CompoundTag nbt) {
        // Item NBT may be malformed or user-edited. Do not trust product
        // types or capacities; only restore types allowed by a real recipe.
        if (!nbt.contains(NBT_PERSISTENT_KEY, net.minecraft.nbt.Tag.TAG_COMPOUND)) return;
        CompoundTag stored = nbt.getCompound(NBT_PERSISTENT_KEY);
        setPower(stored.getLong("power"));

        if (stored.contains("t0_type", net.minecraft.nbt.Tag.TAG_STRING)) {
            FluidTypeHBM candidate = Fluids.fromName(stored.getString("t0_type"));
            if (VacuumRefineryRecipes.getVacuum(candidate) != null) {
                int capacity = tanks[0].getMaxFill();
                tanks[0].readFromNBT(stored, "t0");
                tanks[0].changeTankSize(capacity);
                tanks[0].withPressure(2);
            }
        }

        VacuumRefineryRecipes.VacuumRecipe recipe = VacuumRefineryRecipes.getVacuum(tanks[0].getTankType());
        if (recipe == null) {
            setChanged();
            return;
        }
        for (int i = 1; i < tanks.length; i++) {
            FluidTypeHBM expected = recipe.outputs()[i - 1].type;
            tanks[i].setType(expected);
            String key = "t" + i + "_type";
            if (!stored.contains(key, net.minecraft.nbt.Tag.TAG_STRING)) continue;
            if (Fluids.fromName(stored.getString(key)) != expected) continue;
            int capacity = tanks[i].getMaxFill();
            tanks[i].readFromNBT(stored, "t" + i);
            tanks[i].changeTankSize(capacity);
        }
        setChanged();
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("container.vacuumDistill");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int windowId,
                                                                         @NotNull net.minecraft.world.entity.player.Inventory inv,
                                                                         @NotNull net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerMachineVacuumDistill(windowId, inv, this);
    }

    @Override public long getPower() { return power; }
    @Override public void setPower(long power) { this.power = Math.min(Math.max(0, power), MAX_POWER); }
    @Override public long getMaxPower() { return MAX_POWER; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1], tanks[2], tanks[3], tanks[4]}; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) { if (dir == null) return false; for (FluidTankHBM tank : tanks) if (tank.getTankType() == type) return true; return false; }

}