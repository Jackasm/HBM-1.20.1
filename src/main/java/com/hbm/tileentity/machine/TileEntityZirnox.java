package com.hbm.tileentity.machine;

import com.hbm.saveddata.satellites.SatelliteRayScan;

import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Persistent cartridge inventory for the ZIRNOX core. */
public final class TileEntityZirnox extends com.hbm.tileentity.TileEntityMachineBase implements net.minecraft.world.MenuProvider, com.hbm.api.fluid.IFluidStandardTransceiver {
    // Original staggered 24-cartridge layout.
    public static final int ROD_SLOTS = 24;
    public static final int CONTAINER_INPUT = 24;
    public static final int CONTAINER_OUTPUT = 25;
    public static final int INVENTORY_SIZE = 26;
    // Вместимость игровых резервуаров по оригиналу.
    public static final int STEAM_CAPACITY = 8000;
    public static final int WATER_CAPACITY = 32000;
    public static final int GAS_CAPACITY = 16000;
    private final com.hbm.inventory.fluid.tank.FluidTankHBM[] tanks = {
        new com.hbm.inventory.fluid.tank.FluidTankHBM(com.hbm.inventory.fluid.Fluids.SUPERHOTSTEAM.get(), STEAM_CAPACITY),
        new com.hbm.inventory.fluid.tank.FluidTankHBM(com.hbm.inventory.fluid.Fluids.WATER.get(), WATER_CAPACITY),
        new com.hbm.inventory.fluid.tank.FluidTankHBM(com.hbm.inventory.fluid.Fluids.CARBONDIOXIDE.get(), GAS_CAPACITY)
    };

    public com.hbm.inventory.fluid.tank.FluidTankHBM getTank(int index) { return tanks[index]; }

    private int heat;
    private int pressure;
    public static final int MAX_HEAT = 100_000;
    public static final int MAX_PRESSURE = 100_000;

    public int getHeat() { return heat; }
    public int getPressure() { return pressure; }

    private boolean enabled;
    private boolean redstonePowered;
    public boolean isRedstonePowered() { return redstonePowered; }
    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean enabled) {
        if (level == null || level.isClientSide || redstonePowered) return;
        this.enabled = enabled;
        setChanged();
    }

    public void ventGas() {
        if (level == null || level.isClientSide) return;
        tanks[2].setFill(Math.max(0, tanks[2].getFill() - 1000));
        setChanged();
    }

    public static boolean isGasContainer(ItemStack stack) {
        if (stack.isEmpty()) return false;
        var gas = com.hbm.inventory.fluid.Fluids.CARBONDIOXIDE.get();
        if (com.hbm.inventory.FluidContainerRegistry.getFluidContent(stack, gas) > 0) return true;
        if (stack.getItem() instanceof com.hbm.items.machine.ItemInfiniteFluid infinite)
            return infinite.getType() == null || infinite.getType() == gas;
        return stack.getItem() instanceof com.hbm.api.fluid.IFillableItem fillable
                && fillable.providesFluid(gas, stack);
    }

    private final ItemStackHandler rods = new ItemStackHandler(INVENTORY_SIZE) {
        @Override public int getSlotLimit(int slot) { return slot < ROD_SLOTS ? 1 : 64; }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot < ROD_SLOTS ? stack.getItem() instanceof ItemZirnoxRod
                    : slot == CONTAINER_INPUT && isGasContainer(stack);
        }
        @Override protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private LazyOptional<IItemHandler> automationCapability = LazyOptional.of(this::createAutomationHandler);

    private IItemHandler createAutomationHandler() {
        return new IItemHandler() {
            @Override public int getSlots() { return ROD_SLOTS; }
            @Override public @NotNull ItemStack getStackInSlot(int slot) { return rods.getStackInSlot(slot); }
            @Override public int getSlotLimit(int slot) { return 1; }
            @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) { return rods.isItemValid(slot, stack); }
            @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                return rods.insertItem(slot, stack, simulate);
            }
            @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                return rods.getStackInSlot(slot).getItem() instanceof ItemZirnoxRod
                        ? ItemStack.EMPTY : rods.extractItem(slot, amount, simulate);
            }
        };
    }

    public TileEntityZirnox(BlockPos pos, BlockState state) {
        super(ModTileEntity.REACTOR_ZIRNOX.get(), pos, state);
    }

    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatableWithFallback("container.zirnox", "ZIRNOX");
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            net.minecraft.world.entity.player.Inventory inventory, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerZirnox(id, inventory, this);
    }

    public ItemStackHandler getRods() { return rods; }

    @Override public com.hbm.inventory.fluid.tank.FluidTankHBM[] getAllTanks() { return tanks.clone(); }
    @Override public com.hbm.inventory.fluid.tank.FluidTankHBM[] getReceivingTanks() {
        return new com.hbm.inventory.fluid.tank.FluidTankHBM[]{tanks[1], tanks[2]};
    }
    @Override public com.hbm.inventory.fluid.tank.FluidTankHBM[] getSendingTanks() {
        return new com.hbm.inventory.fluid.tank.FluidTankHBM[]{tanks[0]};
    }
    @Override public boolean canConnect(com.hbm.inventory.fluid.FluidTypeHBM type, Direction direction) {
        return !tilted && direction != null && (type == tanks[0].getTankType()
                || type == tanks[1].getTankType() || type == tanks[2].getTankType());
    }

    public enum GameStatus { OFF, NO_ITEMS, NO_WATER, NO_GAS, OUTPUT_FULL, RUNNING }

    public GameStatus getGameStatus() {
        if (!enabled) return GameStatus.OFF;
        boolean hasGameIngredient = false;
        for (int slot = 0; slot < ROD_SLOTS; slot++) {
            if (!ItemZirnoxRod.getGameResult(rods.getStackInSlot(slot)).isEmpty()) {
                hasGameIngredient = true;
                break;
            }
        }
        if (!hasGameIngredient) return GameStatus.NO_ITEMS;
        if (tanks[1].getFill() <= 0) return GameStatus.NO_WATER;
        if (tanks[2].getFill() <= 0) return GameStatus.NO_GAS;
        if (tanks[0].getFill() >= tanks[0].getMaxFill()) return GameStatus.OUTPUT_FULL;
        return GameStatus.RUNNING;
    }

    // Игровой цикл обработки предметов. Наработка хранится в каждом стаке.
    private void advanceGameItems() {
        if (!enabled) return;

        boolean[] active = new boolean[ROD_SLOTS];
        boolean hasActiveRod = false;
        for (int slot = 0; slot < ROD_SLOTS; slot++) {
            var type = ItemZirnoxRod.getRodType(rods.getStackInSlot(slot));
            active[slot] = type != null && !type.breeding;
            hasActiveRod |= active[slot];
        }
        if (!hasActiveRod) return;
        if (level != null && level.getGameTime() % 100 == 0) {
            SatelliteRayScan.reportEmission(level, worldPosition, SatelliteRayScan.Emission.NEUTRON_EMISSION, 200);
        }

        for (int slot = 0; slot < ROD_SLOTS; slot++) {
            ItemStack stack = rods.getStackInSlot(slot);
            var type = ItemZirnoxRod.getRodType(stack);
            if (type == null) continue;
            // Игровое соседство определяется раскладкой слотов GUI.
            int steps = active[slot] ? 1 : 0;
            for (int neighbor = 0; neighbor < ROD_SLOTS; neighbor++) {
                if (active[neighbor] && areGameSlotsAdjacent(slot, neighbor)) steps++;
            }
            if (steps == 0) continue;
            // Нагрев идёт за каждый шаг выгорания, как в 1.7.10.
            heat = Math.min(MAX_HEAT + 1, heat + steps * type.heat);
            ItemStack updated = stack.copy();
            ItemZirnoxRod.setLifeTime(updated, ItemZirnoxRod.getLifeTime(updated) + steps);
            ItemStack result = ItemZirnoxRod.getCompletedStack(updated);
            rods.setStackInSlot(slot, result.isEmpty() ? updated : result);
        }

    }

    private int output;
    private boolean meltedDown;

    private void processFluidRecipe() {
        if (level == null || level.isClientSide || meltedDown) return;
        // Формула давления и генерации пара повторяет TileEntityReactorZirnox 1.7.10.
        pressure = tanks[2].getFill() * 2
                + (int) ((float) heat * ((float) tanks[2].getFill() / (float) GAS_CAPACITY));

        if (heat > 0 && heat < MAX_HEAT) {
            if (tanks[1].getFill() > 0 && tanks[2].getFill() > 0
                    && tanks[0].getFill() < tanks[0].getMaxFill()) {
                generateSteam();
                heat -= (int) ((float) heat * (float) pressure / 1_000_000F);
            } else {
                heat -= 10;
            }
            if (heat < 0) heat = 0;
        }
        checkMeltdown();
    }

    private void generateSteam() {
        if (heat <= 10_256) return;
        float mult = 7.5F;
        int cycle = (int) ((((float) heat - 10_256F) / (float) MAX_HEAT)
                * Math.min(((float) tanks[2].getFill() / 14_000F), 1F) * 25F * mult);
        output = cycle;
        tanks[1].setFill(Math.max(0, tanks[1].getFill() - cycle));
        tanks[0].setFill(Math.min(tanks[0].getMaxFill(), tanks[0].getFill() + cycle));
        setChanged();
    }

    private void checkMeltdown() {
        if (pressure > MAX_PRESSURE || heat > MAX_HEAT) meltdown();
    }

    /** Авария: корпус заменяется на ZIRNOX_DESTROYED, без повторного срабатывания. */
    private void meltdown() {
        if (level == null || level.isClientSide || meltedDown) return;
        meltedDown = true;
        for (int slot = 0; slot < ROD_SLOTS; slot++) rods.setStackInSlot(slot, ItemStack.EMPTY);

        var destroyed = (com.hbm.blocks.machine.ZirnoxDestroyed) com.hbm.blocks.ModBlocks.ZIRNOX_DESTROYED.get();
        Direction facing = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
        BlockPos core = worldPosition;
        var reactor = (com.hbm.blocks.machine.ReactorZirnox) com.hbm.blocks.ModBlocks.REACTOR_ZIRNOX.get();
        var filled = reactor.getFilledPositions(core, facing);
        // Взрыв сначала, затем замена: иначе взрыв 12F уничтожает только что поставленный корпус.
        level.playSound(null, core, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                net.minecraft.sounds.SoundSource.BLOCKS, 10F, 1F);
        level.explode(null, core.getX() + 0.5, core.getY() + 3, core.getZ() + 0.5,
                12F, Level.ExplosionInteraction.BLOCK);
        level.setBlock(core, destroyed.getCoreState(facing), Block.UPDATE_ALL);
        for (BlockPos pos : filled) {
            level.setBlock(pos, destroyed.getDummyState(facing), Block.UPDATE_ALL);
        }
        setChanged();
    }

    private static final int[][] ROD_NEIGHBORS = {
        {1, 7}, {0, 2, 8}, {1, 9}, {4, 10},
        {3, 5, 11}, {4, 6, 12}, {5, 13}, {0, 8, 14},
        {1, 7, 9, 15}, {2, 8, 16}, {3, 11, 17}, {4, 10, 12, 18},
        {5, 11, 13, 19}, {6, 12, 20}, {7, 15, 21}, {8, 14, 16, 22},
        {9, 15, 23}, {10, 18}, {11, 17, 19}, {12, 18, 20},
        {13, 19}, {14, 22}, {15, 21, 23}, {16, 22}
    };

    static boolean areGameSlotsAdjacent(int first, int second) {
        if (first < 0 || first >= ROD_SLOTS) return false;
        for (int neighbor : ROD_NEIGHBORS[first]) {
            if (neighbor == second) return true;
        }
        return false;
    }

    private boolean canReadRedstone(BlockPos pos) {
        if (!level.hasChunkAt(pos)) return false;
        for (Direction direction : Direction.values()) {
            if (!level.hasChunkAt(pos.relative(direction))) return false;
        }
        return true;
    }

    private void refreshRedstone() {
        boolean complete = canReadRedstone(worldPosition);
        boolean powered = complete && level.hasNeighborSignal(worldPosition);
        if (!powered && getBlockState().getBlock() instanceof com.hbm.blocks.machine.ReactorZirnox block) {
            var facing = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
            for (BlockPos pos : block.getFilledPositions(worldPosition, facing)) {
                if (!canReadRedstone(pos)) {
                    complete = false;
                    continue;
                }
                if (level.hasNeighborSignal(pos)) {
                    powered = true;
                    break;
                }
            }
        }
        // An unavailable neighbor is not evidence that power was switched off.
        if (!powered && !complete) return;
        if (powered != redstonePowered) {
            redstonePowered = powered;
            enabled = powered;
            setChanged();
        } else if (powered) {
            enabled = true;
        }
    }

    @Override public int getFloorCount() { return 9; }
    @Override public BlockPos getFloorPosFromIndex(int index) { return standardFloor5x5(index); }

    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(worldPosition.offset(-2, -2, -2), worldPosition.offset(3, 5, 3));
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        checkTilt(TiltType.CONFIG, true);
        if (level.getGameTime() % 10 == 0) refreshRedstone();
        if (!tilted) for (var port : getPortConnections()) {
            if (!level.hasChunkAt(port.pos())) continue;
            trySubscribe(tanks[1].getTankType(), level, port.pos(), port.dir());
            trySubscribe(tanks[2].getTankType(), level, port.pos(), port.dir());
            if (tanks[0].getFill() > 0) sendFluid(tanks[0], level, port.pos(), port.dir());
        }
        advanceGameItems();
        processFluidRecipe();
        setChanged();
        if (!rods.getStackInSlot(CONTAINER_INPUT).isEmpty()) {
            ItemStack[] contents = new ItemStack[INVENTORY_SIZE];
            for (int i = 0; i < contents.length; i++) contents[i] = rods.getStackInSlot(i);
            if (tanks[2].loadTank(CONTAINER_INPUT, CONTAINER_OUTPUT, contents, rods)) {
                setChanged();
            }
        }
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("heat", heat);
        tag.putInt("pressure", pressure);
        tag.put("rods", rods.serializeNBT());
        tag.putBoolean("enabled", enabled);
        tag.putBoolean("redstonePowered", redstonePowered);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "tank" + i);
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        heat = Math.max(0, tag.getInt("heat"));
        pressure = Math.max(0, tag.getInt("pressure"));
        enabled = tag.getBoolean("enabled");
        redstonePowered = tag.getBoolean("redstonePowered");
        for (int i = 0; i < tanks.length; i++) {
            var type = tanks[i].getTankType();
            int capacity = switch (i) { case 0 -> STEAM_CAPACITY; case 1 -> WATER_CAPACITY; default -> GAS_CAPACITY; };
            if (tag.contains("tank" + i + "_type")) tanks[i].readFromNBT(tag, "tank" + i);
            else tanks[i].setFill(0);
            tanks[i].setType(type);
            tanks[i].changeTankSize(capacity);
            tanks[i].setFill(Math.max(0, Math.min(capacity, tanks[i].getFill())));
        }
        for (int i = 0; i < INVENTORY_SIZE; i++) rods.setStackInSlot(i, ItemStack.EMPTY);
        if (tag.contains("rods", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            CompoundTag inventory = tag.getCompound("rods").copy();
            inventory.putInt("Size", INVENTORY_SIZE);
            rods.deserializeNBT(inventory);
        }
    }

    @Override public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER)
            return automationCapability.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        automationCapability.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        automationCapability = LazyOptional.of(this::createAutomationHandler);
    }
}
