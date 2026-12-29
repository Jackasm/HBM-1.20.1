package com.hbm.tileentity;

import com.hbm.api.energy.IEnergyHandler;
import com.hbm.api.block.ICrucibleAcceptor;
import com.hbm.inventory.material.Mats.MaterialStack;
import net.minecraft.world.level.Level;
import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidConnector;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.util.CompatHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


public class TileEntityProxyCombo extends TileEntityProxyBase implements WorldlyContainer, IFluidHandler, IFluidReceiver, IEnergyProvider, IEnergyReceiver, ICrucibleAcceptor,
        com.hbm.api.redstoneoverradio.IRORValueProvider, com.hbm.api.redstoneoverradio.IRORInteractive {

    public long power;
    // Флаги возможностей
    private boolean hasInventory = false;
    private boolean hasPower = false;
    private boolean hasFluid = false;
    private boolean hasHeat = false;
    public boolean hasMoltenMetal = false;
    public static final FluidTankHBM[] EMPTY_TANKS = new FluidTankHBM[0];

    // Кэш основного TileEntity
    private BlockEntity cachedCore = null;

    // Для OpenComputers

    private String componentName = CompatHelper.nullComponent;

    // Конструкторы
    public TileEntityProxyCombo(BlockPos pos, BlockState state) {
        super(ModTileEntity.PROXY_COMBO.get(), pos, state);
    }

    public TileEntityProxyCombo setInventory() {
        this.hasInventory = true;
        return this;
    }


    public TileEntityProxyCombo setPower() {
        this.hasPower = true;
        return this;
    }

    public TileEntityProxyCombo setFluid() {
        this.hasFluid = true;
        return this;
    }

    public TileEntityProxyCombo heatSource() {
        this.hasHeat = true;
        return this;
    }

    public TileEntityProxyCombo setMoltenMetal() {
        this.hasMoltenMetal = true;
        return this;
    }

    /**
     * Получает основной TileEntity (ядро мультиблока)
     */
    private BlockEntity getCore() {
        if (getBlockState().is(com.hbm.blocks.ModBlocks.RBMK_LOADER.get())) {
            return getTE();
        }
        if (cachedCore == null || cachedCore.isRemoved()) {
            cachedCore = this.getTE();
        }
        return cachedCore;
    }

    /**
     * Получает основной объект с проверкой типа
     */
    private <T> T getCoreAs(Class<T> type) {
        BlockEntity core = getCore();
        if (core != null && type.isAssignableFrom(core.getClass())) {
            return type.cast(core);
        }
        return null;
    }

    // Molten metal ports retain the hit position so the multiblock can validate its inlet.
    private ICrucibleAcceptor moltenAcceptor() {
        if (!hasMoltenMetal) return null;
        if (getBlockState().getBlock() instanceof ICrucibleAcceptor acceptor) return acceptor;
        return getCoreAs(ICrucibleAcceptor.class);
    }

    @Override
    public boolean canAcceptPartialPour(Level level, BlockPos pos, double x, double y, double z, Direction side, MaterialStack stack) {
        ICrucibleAcceptor acceptor = moltenAcceptor();
        return acceptor != null && acceptor.canAcceptPartialPour(level, pos, x, y, z, side, stack);
    }

    @Override
    public MaterialStack pour(Level level, BlockPos pos, double x, double y, double z, Direction side, MaterialStack stack) {
        ICrucibleAcceptor acceptor = moltenAcceptor();
        return acceptor != null && acceptor.canAcceptPartialPour(level, pos, x, y, z, side, stack)
                ? acceptor.pour(level, pos, x, y, z, side, stack) : stack;
    }

    @Override
    public boolean canAcceptPartialFlow(Level level, BlockPos pos, Direction side, MaterialStack stack) {
        ICrucibleAcceptor acceptor = moltenAcceptor();
        return acceptor != null && acceptor.canAcceptPartialFlow(level, pos, side, stack);
    }

    @Override
    public MaterialStack flow(Level level, BlockPos pos, Direction side, MaterialStack stack) {
        ICrucibleAcceptor acceptor = moltenAcceptor();
        return acceptor != null && acceptor.canAcceptPartialFlow(level, pos, side, stack)
                ? acceptor.flow(level, pos, side, stack) : stack;
    }

    // ========== IItemHandler / WorldlyContainer ==========

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        if (!hasInventory) return new int[0];

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            if (inv instanceof com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory factory) {
                if (factory.portIndex(worldPosition) == -2) return new int[0];
                return java.util.Arrays.stream(inv.getSlotsForFace(side))
                        .filter(slot -> (slot - 4) % 14 == 13 || factory.allowsInputAt(worldPosition, slot)).toArray();
            }
            if (inv instanceof com.hbm.tileentity.machine.TileEntityMachineChemicalFactory factory)
                return java.util.Arrays.stream(inv.getSlotsForFace(side))
                        .filter(slot -> (slot - 4) % 7 >= 4 || factory.allowsInputAt(worldPosition, slot)).toArray();
            return inv.getSlotsForFace(side);
        }
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @NotNull ItemStack stack, @Nullable Direction direction) {
        if (!hasInventory) return false;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            if (inv instanceof com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory factory && !factory.allowsInputAt(worldPosition, index)) return false;
            if (inv instanceof com.hbm.tileentity.machine.TileEntityMachineChemicalFactory factory && !factory.allowsInputAt(worldPosition, index)) return false;
            return inv.canPlaceItemThroughFace(index, stack, direction);
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @NotNull ItemStack stack, @NotNull Direction direction) {
        if (!hasInventory) return false;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            if (inv instanceof com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory factory && (factory.portIndex(worldPosition) == -2 || ((index - 4) % 14 != 13 && !factory.allowsInputAt(worldPosition, index)))) return false;
            if (inv instanceof com.hbm.tileentity.machine.TileEntityMachineChemicalFactory factory && (index - 4) % 7 < 4 && !factory.allowsInputAt(worldPosition, index)) return false;
            return inv.canTakeItemThroughFace(index, stack, direction);
        }
        return false;
    }

    @Override
    public int getContainerSize() {
        if (!hasInventory) return 0;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            return inv.getContainerSize();
        }
        return 0;
    }

    @Override
    public boolean isEmpty() {
        if (!hasInventory) return true;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            return inv.isEmpty();
        }
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        if (!hasInventory) return ItemStack.EMPTY;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            return inv.getItem(slot);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        if (!hasInventory) return ItemStack.EMPTY;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            return inv.removeItem(slot, amount);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        if (!hasInventory) return ItemStack.EMPTY;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            return inv.removeItemNoUpdate(slot);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        if (!hasInventory) return;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            inv.setItem(slot, stack);
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (!hasInventory) return false;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            return inv.stillValid(player);
        }
        return false;
    }

    @Override
    public void clearContent() {
        if (!hasInventory) return;

        WorldlyContainer inv = getCoreAs(WorldlyContainer.class);
        if (inv != null) {
            inv.clearContent();
        }
    }

    /** Forge fluid capabilities may be exposed by a tank rather than by the core class. */
    @Nullable
    private IFluidHandler getCoreFluidHandler() {
        BlockEntity core = getCoreObject();
        if (core == null) return null;
        if (core instanceof com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory factory) return factory.fluidHandlerAt(worldPosition);
        if (core instanceof com.hbm.tileentity.machine.TileEntityMachineChemicalFactory factory) return factory.fluidHandlerAt(worldPosition);
        IFluidHandler direct = getCoreAs(IFluidHandler.class);
        if (direct != null) return direct;
        return core.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
    }

    // ========== IFluidHandler ==========

    @Override
    public int getTanks() {
        if (!hasFluid) return 0;

        IFluidHandler fluidHandler = getCoreFluidHandler();
        if (fluidHandler != null) {
            return fluidHandler.getTanks();
        }
        return 0;
    }

    @Override
    public @NotNull FluidStack getFluidInTank(int tank) {
        if (!hasFluid) return FluidStack.EMPTY;

        IFluidHandler fluidHandler = getCoreFluidHandler();
        if (fluidHandler != null) {
            return fluidHandler.getFluidInTank(tank);
        }
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        if (!hasFluid) return 0;

        IFluidHandler fluidHandler = getCoreFluidHandler();
        if (fluidHandler != null) {
            return fluidHandler.getTankCapacity(tank);
        }
        return 0;
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        if (!hasFluid) return false;

        IFluidHandler fluidHandler = getCoreFluidHandler();
        if (fluidHandler != null) {
            return fluidHandler.isFluidValid(tank, stack);
        }
        return false;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!hasFluid) return 0;

        IFluidHandler fluidHandler = getCoreFluidHandler();
        if (fluidHandler != null) {
            return fluidHandler.fill(resource, action);
        }
        return 0;
    }

    @Override
    public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
        if (!hasFluid) return FluidStack.EMPTY;

        IFluidHandler fluidHandler = getCoreFluidHandler();
        if (fluidHandler != null) {
            return fluidHandler.drain(resource, action);
        }
        return FluidStack.EMPTY;
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
        if (!hasFluid) return FluidStack.EMPTY;

        IFluidHandler fluidHandler = getCoreFluidHandler();
        if (fluidHandler != null) {
            return fluidHandler.drain(maxDrain, action);
        }
        return FluidStack.EMPTY;
    }

    // ========== Capabilities ==========

    private final LazyOptional<IItemHandler> inventoryHandler = LazyOptional.of(() -> new SidedInvWrapper(this, null));
    private final LazyOptional<IFluidHandler> fluidHandler = LazyOptional.of(() -> this);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (!this.isRemoved()) {
            if (hasInventory && cap == ForgeCapabilities.ITEM_HANDLER) {
                // Машины на capability-инвентаре не реализуют WorldlyContainer, и
                // SidedInvWrapper вокруг прокси отдавал им пустой инвентарь (#341).
                BlockEntity core = getCore();
                if (core instanceof com.hbm.tileentity.machine.albion.TileEntityPASource source)
                    return LazyOptional.of(() -> source.itemHandlerAt(worldPosition)).cast();
                if (core instanceof com.hbm.tileentity.machine.albion.TileEntityPADetector detector)
                    return LazyOptional.of(() -> detector.itemHandlerAt(worldPosition)).cast();
                if (core != null && !(core instanceof WorldlyContainer)) {
                    Direction querySide = core instanceof com.hbm.tileentity.machine.TileEntityWatz && side == null ? Direction.UP : side;
                    LazyOptional<IItemHandler> delegate = core.getCapability(ForgeCapabilities.ITEM_HANDLER, querySide);
                    if (delegate.isPresent()) return delegate.cast();
                }
                return inventoryHandler.cast();
            }
            if (hasFluid && cap == ForgeCapabilities.FLUID_HANDLER && permitsTankPort(side)) {
                return fluidHandler.cast();
            }
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryHandler.invalidate();
        fluidHandler.invalidate();
    }

    // ========== NBT ==========

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("inventory", hasInventory);
        tag.putBoolean("power", hasPower);
        tag.putBoolean("fluid", hasFluid);
        tag.putBoolean("heat", hasHeat);
        tag.putBoolean("moltenMetal", hasMoltenMetal);
        tag.putString("ocname", componentName);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        hasInventory = tag.getBoolean("inventory");
        hasPower = tag.getBoolean("power");
        hasFluid = tag.getBoolean("fluid");
        hasHeat = tag.getBoolean("heat");
        hasMoltenMetal = tag.getBoolean("moltenMetal");
        componentName = tag.getString("ocname");
    }

    @Override
    public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (!hasFluid || !permitsTankPort(null)) return amount;
        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineStrandCaster && !isStrandCasterFluidPort()) return amount;

        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory factory) {
            if (amount <= 0) return amount;
            long remaining = amount;
            for (FluidTankHBM tank : factory.receivingAt(worldPosition)) {
                if (tank.getTankType() != type || tank.getPressure() != pressure) continue;
                int accepted = (int) Math.min(remaining, Math.max(0, tank.getMaxFill() - tank.getFill()));
                tank.setFill(tank.getFill() + accepted);
                remaining -= accepted;
                if (remaining == 0) break;
            }
            if (remaining != amount) factory.setChanged();
            return remaining;
        }
        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineChemicalFactory factory) {
            if (amount <= 0) return amount;
            long remaining = amount;
            for (FluidTankHBM tank : factory.receivingAt(worldPosition)) {
                if (tank.getTankType() != type || tank.getPressure() != pressure) continue;
                int accepted = (int) Math.min(remaining, Math.max(0, tank.getMaxFill() - tank.getFill()));
                tank.setFill(tank.getFill() + accepted);
                remaining -= accepted;
                if (remaining == 0) break;
            }
            if (remaining != amount) factory.setChanged();
            return remaining;
        }
        if(getCoreObject() instanceof IFluidReceiver) {
            return ((IFluidReceiver)getCoreObject()).transferFluid(type, pressure, amount);
        }

        return amount;
    }

    private boolean permitsTankPort(@Nullable Direction side) {
        if (!(getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineFluidTank block)) return true;
        if (!(getCoreObject() instanceof com.hbm.tileentity.storage.TileEntityMachineFluidTank tank)) return false;
        Direction facing = tank.getBlockState().getValue(com.hbm.blocks.machine.MachineFluidTank.FACING);
        return block.getPortConnections(tank.getBlockPos(), facing).stream().anyMatch(port ->
                (side == null || port.dir() == side) && port.pos().relative(port.dir().getOpposite()).equals(worldPosition));
    }

    private boolean isStrandCasterFluidPort() {
        return getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineStrandCaster caster
                && caster.getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineStrandCaster block
                && block.getPortPositions(caster.getBlockPos(),caster.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING)).contains(worldPosition);
    }

    protected BlockEntity getCoreObject() {
        return getTE();
    }

    @Override
    public long getDemand(FluidTypeHBM type, int pressure) {
        if (!hasFluid || !permitsTankPort(null)) return 0;
        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineStrandCaster && !isStrandCasterFluidPort()) return 0;

        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory factory) {
            long demand = 0;
            for (FluidTankHBM tank : factory.receivingAt(worldPosition))
                if (tank.getTankType() == type && tank.getPressure() == pressure)
                    demand += Math.max(0, tank.getMaxFill() - tank.getFill());
            return demand;
        }
        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineChemicalFactory factory) {
            long demand = 0;
            for (FluidTankHBM tank : factory.receivingAt(worldPosition))
                if (tank.getTankType() == type && tank.getPressure() == pressure)
                    demand += Math.max(0, tank.getMaxFill() - tank.getFill());
            return demand;
        }
        if(getCoreObject() instanceof IFluidReceiver) {
            return ((IFluidReceiver)getCoreObject()).getDemand(type, pressure);
        }

        return 0;
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        if(!hasFluid) return EMPTY_TANKS;

        if(getCoreObject() instanceof IFluidReceiver) {
            return ((IFluidReceiver)getCoreObject()).getAllTanks();
        }

        return EMPTY_TANKS;
    }

    @Override
    public boolean setFluidType(FluidTypeHBM type) {
        return false;
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineMixer && dir != Direction.UP) return false;
        if (!hasFluid || !permitsTankPort(dir)) return false;
        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityZirnox zirnox
                && zirnox.getBlockState().getBlock() instanceof com.hbm.blocks.machine.ReactorZirnox block) {
            var facing = zirnox.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
            return zirnox.canConnect(type, dir) && block.getPortConnections(zirnox.getBlockPos(), facing).stream()
                    .anyMatch(port -> port.dir() == dir && port.pos().relative(dir.getOpposite()).equals(worldPosition));
        }
        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityWatz watz
                && watz.getBlockState().getBlock() instanceof com.hbm.blocks.machine.Watz block) {
            var facing = watz.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
            return watz.canConnect(type, dir) && block.getPortConnections(watz.getBlockPos(), facing).stream()
                    .anyMatch(port -> port.dir() == dir && port.pos().relative(dir.getOpposite()).equals(worldPosition));
        }
        if (getCoreObject() instanceof com.hbm.tileentity.machine.TileEntityMachineStrandCaster caster
                && caster.getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineStrandCaster block) {
            var facing=caster.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
            return caster.canConnect(type,dir) && block.getPortConnections(caster.getBlockPos(),facing).stream()
                    .anyMatch(port -> port.dir()==dir && port.pos().relative(dir.getOpposite()).equals(worldPosition));
        }

        if (getBlockState().is(com.hbm.blocks.ModBlocks.RBMK_LOADER.get())) {
            IFluidConnector rbmk = getCoreAs(IFluidConnector.class);
            return rbmk != null && dir != null && dir != Direction.UP && rbmk.canConnect(type, Direction.DOWN);
        }

        IFluidConnector connector = getCoreAs(IFluidConnector.class);
        if (connector != null) {
            return connector.canConnect(type, dir);
        }

        return false;
    }

    @Override
    public boolean canConnect(Direction dir) {
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineMixer) return hasPower && dir == Direction.UP;
        // Intake имеет восемь боковых портов; верх и низ не подключены к сети.
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineIntake block) {
            if (!hasPower || dir == null || !dir.getAxis().isHorizontal()) return false;
            if (!(getCore() instanceof com.hbm.tileentity.machine.TileEntityMachineIntake intake)) return false;
            var facing = intake.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
            return block.getPortConnections(intake.getBlockPos(), facing).stream()
                    .anyMatch(port -> port.dir() == dir
                            && port.pos().relative(dir.getOpposite()).equals(worldPosition));
        }
        if (getCore() instanceof com.hbm.tileentity.machine.TileEntityMachineRadGen generator)
            return hasPower && generator.isEnergyPort(worldPosition,dir);
        return dir != null;
    }

    @Override
    public long getPower() {
        if (!hasPower) return 0;

        IEnergyHandler handler = getCoreAs(IEnergyHandler.class);
        if (handler != null) {
            return handler.getPower();
        }
        return power; // fallback
    }

    @Override
    public void setPower(long power) {
        if (!hasPower) return;

        IEnergyHandler handler = getCoreAs(IEnergyHandler.class);
        if (handler != null) {
            handler.setPower(power);
        } else {
            this.power = power;
        }
    }

    @Override
    public long getMaxPower() {
        if (!hasPower) return 0;

        IEnergyHandler handler = getCoreAs(IEnergyHandler.class);
        if (handler != null) {
            return handler.getMaxPower();
        }
        return 0;
    }

    @Override
    public long getProviderSpeed() {
        if (!hasPower) return 0;

        IEnergyProvider provider = getCoreAs(IEnergyProvider.class);
        if (provider != null) {
            return provider.getProviderSpeed();
        }
        return 0;
    }

    @Override
    public void usePower(long power) {
        if (!hasPower) return;

        IEnergyProvider provider = getCoreAs(IEnergyProvider.class);
        if (provider != null) {
            provider.usePower(power);
        } else {
            this.power -= power;
        }
    }

    // === Redstone-over-Radio ===

    /**
     * Заглушка мультиблока пробрасывает ROR-запросы к ядру — как в эталоне
     * ({@code ref:tileentity/TileEntityProxyCombo.java}): без этого читатель и
     * контроллер не могут стоять на мультиблочных машинах, потому что ядро
     * окружено заглушками и свободной грани у него нет.
     */
    @Override
    public String provideRORValue(String name) {
        return getCore() instanceof com.hbm.api.redstoneoverradio.IRORValueProvider provider
                ? provider.provideRORValue(name) : null;
    }

    @Override
    public String[] getFunctionInfo() {
        return getCore() instanceof com.hbm.api.redstoneoverradio.IRORInfo info
                ? info.getFunctionInfo() : new String[0];
    }

    @Override
    public String runRORFunction(String name, String[] params) {
        return getCore() instanceof com.hbm.api.redstoneoverradio.IRORInteractive interactive
                ? interactive.runRORFunction(name, params) : null;
    }

}