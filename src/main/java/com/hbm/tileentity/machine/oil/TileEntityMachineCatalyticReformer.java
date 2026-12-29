package com.hbm.tileentity.machine.oil;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.ReformingRecipes;
import com.hbm.items.ModItems;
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

/**
 * Каталитический риформинг Oil 5: нафта и другие фракции → три выхода.
 *
 * <p>Операция: 100 мБ входа, 20 000 HE, обязательный каталитический конвертер.
 * Эталон: 1.7.10 {@code TileEntityMachineCatalyticReformer}.</p>
 */
public class TileEntityMachineCatalyticReformer extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardTransceiver, net.minecraft.world.MenuProvider, com.hbm.tileentity.IPersistentNBT {

    public static final long MAX_POWER = 1_000_000;
    public static final int POWER_PER_OP = 20_000;
    public static final int INPUT_PER_OP = 100;

    /** 0 — вход, 1..3 — выходы. */
    public final FluidTankHBM[] tanks = new FluidTankHBM[4];
    public long power;

    /** 0 — батарея, 1..8 — канистры, 9 — идентификатор, 10 — катализатор. */
    private final ItemStackHandler inventory = new ItemStackHandler(11) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            boolean isLiquidContainer = stack.getItem() instanceof ItemFluidContainer && !(stack.getItem() instanceof ItemGasTank);
            if (slot == 0) return stack.getItem() instanceof IBatteryItem;
            if (slot == 1 || slot == 3) return isLiquidContainer;
            if (slot == 5 || slot == 7) return ItemFluidContainer.acceptsGasContainerSlot(stack);
            if (slot == 9) return stack.getItem() instanceof ItemFluidID;
            if (slot == 10) return stack.is(ModItems.CATALYTIC_CONVERTER.get());
            return false;
        }
    };

    public TileEntityMachineCatalyticReformer(BlockPos pos, BlockState state) {
        this(ModTileEntity.MACHINE_CATALYTIC_REFORMER.get(), pos, state);
    }

    public TileEntityMachineCatalyticReformer(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                              BlockPos pos, BlockState state) {
        super(type, pos, state);
        tanks[0] = new FluidTankHBM(Fluids.NAPHTHA.get(), 64_000);
        tanks[1] = new FluidTankHBM(Fluids.REFORMATE.get(), 24_000);
        tanks[2] = new FluidTankHBM(Fluids.PETROLEUM.get(), 24_000);
        tanks[3] = new FluidTankHBM(Fluids.HYDROGEN.get(), 24_000);
    }

    public ItemStackHandler getItemHandler() {
        return inventory;
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        var identifier = inventory.getStackInSlot(9);
        if (identifier.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier id) {
            tanks[0].setType(id.getType(level, worldPosition, identifier));
        }
        tanks[0].loadTank(1, 2, slots(), inventory);

        reform();

        tanks[1].unloadTank(3, 4, slots(), inventory);
        tanks[2].unloadTank(5, 6, slots(), inventory);
        tanks[3].unloadTank(7, 8, slots(), inventory);

        // The 5x3 base is solid: pipes/cables must touch exterior port
        // faces, not the four dummy blocks adjacent to the core.
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
            for (int i = 1; i < 4; i++) sendFluid(tanks[i], level, port.pos(), port.dir());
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

    private void reform() {
        ReformingRecipes.ReformRecipe recipe = ReformingRecipes.getOutput(tanks[0].getTankType());
        if (recipe == null) {
            for (int i = 1; i < 4; i++) tanks[i].setType(Fluids.NONE.get());
            return;
        }

        FluidStackHBM[] outputs = recipe.outputs();
        for (int i = 0; i < outputs.length; i++) tanks[i + 1].setType(outputs[i].type);

        if (power < POWER_PER_OP) return;
        if (tanks[0].getFill() < INPUT_PER_OP) return;
        if (!inventory.getStackInSlot(10).is(ModItems.CATALYTIC_CONVERTER.get())) return;
        for (int i = 0; i < outputs.length; i++) {
            if (tanks[i + 1].getFill() + outputs[i].fill > tanks[i + 1].getMaxFill()) return;
        }

        tanks[0].setFill(tanks[0].getFill() - INPUT_PER_OP);
        for (int i = 0; i < outputs.length; i++) tanks[i + 1].setFill(tanks[i + 1].getFill() + outputs[i].fill);
        power -= POWER_PER_OP;
        setChanged();
    }

    @Override public void serialize(ByteBuf buf) { super.serialize(buf); buf.writeLong(power); for (FluidTankHBM t : tanks) t.serialize(buf); }
    @Override public void deserialize(ByteBuf buf) { super.deserialize(buf); power = buf.readLong(); for (FluidTankHBM t : tanks) t.deserialize(buf); }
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
            if (ReformingRecipes.getOutput(candidate) != null) {
                int capacity = tanks[0].getMaxFill();
                tanks[0].readFromNBT(stored, "t0");
                tanks[0].changeTankSize(capacity);
                
            }
        }

        ReformingRecipes.ReformRecipe recipe = ReformingRecipes.getOutput(tanks[0].getTankType());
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

    @Override public long getPower() { return power; }
    @Override public void setPower(long power) { this.power = Math.min(Math.max(0, power), MAX_POWER); }
    @Override public long getMaxPower() { return MAX_POWER; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1], tanks[2], tanks[3]}; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) { if (dir == null) return false; for (FluidTankHBM t : tanks) if (t.getTankType() == type) return true; return false; }

    @Override public net.minecraft.network.chat.Component getDisplayName() { return net.minecraft.network.chat.Component.translatable("container.catalyticReformer"); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int windowId, @NotNull net.minecraft.world.entity.player.Inventory inv, @NotNull net.minecraft.world.entity.player.Player player) { return new com.hbm.inventory.container.ContainerMachineCatalyticReformer(windowId, inv, this); }
}