package com.hbm.tileentity.machine.rbmk;

import com.hbm.saveddata.satellites.SatelliteRayScan;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.handler.radiation.RadiationEvents;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemRBMKFuel;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class TileEntityRBMKColumn extends TileEntityLoadedBase implements IEnergyReceiver {
    private static final double AMBIENT_HEAT = 20.0;
    private static final double MAX_COLUMN_HEAT = 1500;
    private static final double CONTROL_SPEED = 0.00277;
    private static final double MANUAL_REMOVAL_LIMIT = 200;

    private static final int REASIM_CAPACITY = 16_000;
    public static final double REASIM_BOILING_POINT = 100;

    private double heat = AMBIENT_HEAT;
    private int builtHeight = RBMKColumn.COLUMN_HEIGHT;
    private int reasimWater;
    private int reasimSteam;
    private ItemStack fuel = ItemStack.EMPTY;
    private double controlPosition;
    private static final long CONTROL_ENERGY_PER_TICK = 5_000;
    private static final long CONTROL_ENERGY_CAPACITY = 50_000;
    private long controlEnergy;
    private double controlTarget;
    private double controlStart;
    private int controlGroup = -1;
    private long fluxTick = Long.MIN_VALUE;
    private double fastFlux;
    private double slowFlux;
    private double incomingFastFlux;
    private double incomingSlowFlux;

    public TileEntityRBMKColumn(BlockPos pos, BlockState state) {
        super(ModTileEntity.RBMK_COLUMN.get(), pos, state);
    }

    public static TileEntityRBMKColumn create(BlockPos pos, BlockState state) {
        RBMKColumn block = (RBMKColumn) state.getBlock();
        if (block.kind().isAutomaticControl()) {
            return new TileEntityRBMKAutomaticControl(pos, state);
        }
        if (block.kind() == RBMKColumn.Kind.OUTGASSER) {
            return new TileEntityRBMKOutgasser(pos, state);
        }
        if (block.kind() == RBMKColumn.Kind.HEATER) {
            return new TileEntityRBMKHeater(pos, state);
        }
        if (block.kind().hasFluidPorts()) {
            return new TileEntityRBMKFluidColumn(pos, state);
        }
        return block.kind().hasInventory() ? new TileEntityRBMKFuelInventory(pos, state) : new TileEntityRBMKColumn(pos, state);
    }

    protected static boolean reasimEnabled(Level level) {
        return level.getGameRules().getBoolean(MainRegistry.RBMK_REASIM_BOILERS);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityRBMKColumn column) {
        RBMKColumn.Kind kind = column.kind();
        if (column.craneIndicator > 0) column.craneIndicator--;
        column.tickChannel(level, pos, kind);
        if (column.isRemoved() || kind.isStandalone()) {
            return;
        }
        List<TileEntityRBMKColumn> neighbors = new ArrayList<>(4);
        double totalHeat = column.heat;
        boolean reasim = reasimEnabled(level);
        int water = column.reasimWater;
        int steam = column.reasimSteam;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.hasChunkAt(neighborPos)
                    && level.getBlockEntity(neighborPos) instanceof TileEntityRBMKColumn neighbor
                    && !neighbor.kind().isStandalone()) {
                neighbors.add(neighbor);
                totalHeat += neighbor.heat;
                if (reasim) {
                    water += neighbor.reasimWater;
                    steam += neighbor.reasimSteam;
                }
            }
        }

        int members = neighbors.size() + 1;
        double average = totalHeat / members;
        double flow = RBMKDials.milli(level, RBMKDials.COLUMN_FLOW, 1000);
        int waterShare = water / members;
        int steamShare = steam / members;
        int localWater = Math.min(REASIM_CAPACITY, waterShare + water % members);
        int localSteam = Math.min(REASIM_CAPACITY, steamShare + steam % members);
        int extraWater = waterShare + water % members - localWater;
        int extraSteam = steamShare + steam % members - localSteam;
        for (int i = 0; i < neighbors.size(); i++) {
            TileEntityRBMKColumn neighbor = neighbors.get(i);
            if (reasim) {
                neighbor.setReasimContents(waterShare + (i < extraWater ? 1 : 0),
                        steamShare + (i < extraSteam ? 1 : 0));
            }
            neighbor.setHeat(neighbor.heat + (average - neighbor.heat) * flow);
        }
        double inner = RBMKDials.milli(level, RBMKDials.INNER_COOLING, 100_000);
        double exposed = RBMKDials.milli(level, RBMKDials.PASSIVE_COOLING, 100_000);
        double cooling = inner + (exposed - inner) * (4 - neighbors.size()) / 4.0;
        double exchangedHeat = column.heat + (average - column.heat) * flow;
        if (reasim) {
            column.setReasimContents(localWater, localSteam);
            column.setHeat(exchangedHeat);
            column.boilReasimWater(level);
            exchangedHeat = column.heat;
        }
        column.setHeat(exchangedHeat - cooling);
    }

    public final int columnHeight() {
        return kind() == RBMKColumn.Kind.AUTOLOADER ? RBMKColumn.AUTOLOADER_HEIGHT : kind().isStandalone() ? 0 : builtHeight;
    }

    public final void setColumnHeight(int height) {
        builtHeight = Mth.clamp(height, 1, RBMKColumn.MAX_COLUMN_HEIGHT);
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        BlockPos top = worldPosition.above(columnHeight());
        return new net.minecraft.world.phys.AABB(worldPosition, top.offset(1, 1, 1));
    }

    protected final RBMKColumn.Kind kind() {
        return ((RBMKColumn) getBlockState().getBlock()).kind();
    }

    protected void tickChannel(Level level, BlockPos pos, RBMKColumn.Kind kind) {
        if (kind.isControlChannel()) {
            boolean powered = kind.needsControlPower();
            if (powered && !level.isOutsideBuildHeight(pos.below())) {
                trySubscribe(level, pos.below(), Direction.DOWN);
            }
            double speed = CONTROL_SPEED * RBMKDials.milli(level, RBMKDials.CONTROL_SPEED, 100_000);
            double movement = Mth.clamp(controlTarget - controlPosition, -speed, speed);
            if (movement != 0 && (!powered || controlEnergy >= CONTROL_ENERGY_PER_TICK)) {
                controlPosition += movement;
                if (powered) {
                    setPower(controlEnergy - CONTROL_ENERGY_PER_TICK);
                }
                setChanged();
            }
            return;
        }

        if (!(fuel.getItem() instanceof ItemRBMKFuel rod)) {
            return;
        }

        advanceFlux(level.getGameTime());
        double output = rod.burn(level, fuel, fastFlux, slowFlux);
        if (fastFlux + slowFlux > 0 && level.getGameTime() % 200 == 0) {
            SatelliteRayScan.reportEmission(level, pos, SatelliteRayScan.Emission.NEUTRON_EMISSION, 300);
        }
        setHeat(heat + rod.transferHeat(level, fuel, heat));
        if (fastFlux + slowFlux > 0 && !hasLid(level, pos)) {
            RadiationEvents.incrementRadiation(level, pos, (float) ((fastFlux + slowFlux) * 0.05));
        }
        fastFlux = 0;
        slowFlux = 0;
        if (heat > MAX_COLUMN_HEAT) {
            incomingFastFlux = 0;
            incomingSlowFlux = 0;
            if (level instanceof ServerLevel server && !server.getGameRules().getBoolean(MainRegistry.RBMK_DISABLE_MELTDOWNS)) {
                RBMKMeltdown.run(server, this);
            }
            return;
        }
        if (output > 0) {
            double fastShare = rod.emitsSlowNeutrons() ? 0 : 1;
            if (kind.isModerated()) fastShare *= moderationFactor(level);
            if (kind.isReasimFuel()) {
                double rayFlux = output * RBMKDials.milli(level, RBMKDials.REASIM_OUTPUT, Integer.MAX_VALUE);
                int range = Mth.clamp(level.getGameRules().getInt(RBMKDials.REASIM_RANGE), 1, 100);
                int rayCount = Mth.clamp(level.getGameRules().getInt(RBMKDials.REASIM_COUNT), 1, 24);
                for (int ray = 0; ray < rayCount && rayFlux > 0; ray++) {
                    double angle = level.random.nextDouble() * 2 * Math.PI;
                    propagateFlux(level, pos, Math.cos(angle), Math.sin(angle), range, rayFlux, fastShare);
                }
            } else {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    propagateFlux(level, pos, direction.getStepX(), direction.getStepZ(), RBMKDials.range(level, RBMKDials.FLUX_RANGE), output, fastShare);
                }
            }
        }
        setChanged();
    }

    private void propagateFlux(Level level, BlockPos origin, double dx, double dz, int range, double flux, double fastShare) {
        if (range == 0) return;
        int moderated = 0;
        double moderation = moderationFactor(level);
        BlockPos target = origin;
        int x = origin.getX();
        int z = origin.getZ();
        double stepX = Math.abs(dx) < 1E-10 ? Double.POSITIVE_INFINITY : 1 / Math.abs(dx);
        double stepZ = Math.abs(dz) < 1E-10 ? Double.POSITIVE_INFINITY : 1 / Math.abs(dz);
        double boundaryX = stepX / 2;
        double boundaryZ = stepZ / 2;
        while (Math.min(boundaryX, boundaryZ) < range) {
            double next = Math.min(boundaryX, boundaryZ);
            if (boundaryX - next < 1E-10) {
                x += (int) Math.signum(dx);
                boundaryX += stepX;
            }
            if (boundaryZ - next < 1E-10) {
                z += (int) Math.signum(dz);
                boundaryZ += stepZ;
            }
            target = new BlockPos(x, origin.getY(), z);
            if (!level.hasChunkAt(target) || level.isOutsideBuildHeight(target)) {
                return;
            }

            BlockState state = level.getBlockState(target);
            if (level.getBlockEntity(target) instanceof TileEntityRBMKColumn column && !column.kind().isStandalone()) {
                RBMKColumn.Kind kind = column.kind();
                if (!column.hasLid(level, target)) {
                    RadiationEvents.incrementRadiation(level, target, (float) (flux * 0.05));
                }
                if (kind.isModerated() || state.is(ModBlocks.RBMK_MODERATOR.get())) {
                    moderated++;
                    fastShare *= moderation;
                }
                if (state.is(ModBlocks.RBMK_ABSORBER.get())) {
                    column.setHeat(column.heat + flux * RBMKDials.milli(level, RBMKDials.ABSORBER_HEAT, 1000));
                    double efficiency = RBMKDials.milli(level, RBMKDials.ABSORBER_EFFICIENCY, 1000);
                    // В оригинале единица означает полное поглощение. Иначе поток проходит с заданным множителем.
                    if (efficiency == 1) return;
                    flux *= efficiency;
                }
                if (state.is(ModBlocks.RBMK_REFLECTOR.get())) {
                    double efficiency = RBMKDials.milli(level, RBMKDials.REFLECTOR_EFFICIENCY, 1000);
                    fastShare *= Math.pow(moderation, moderated + (kind().isModerated() ? 1 : 0));
                    if (efficiency == 1) {
                        receiveFlux(level.getGameTime(), flux, fastShare);
                        return;
                    }
                    flux *= efficiency;
                }
                if (kind.isControlChannel()) flux *= column.controlFluxMultiplier(level);
                if (flux <= 0) return;
                if (column instanceof TileEntityRBMKOutgasser outgasser && outgasser.irradiateMixed(flux, fastShare)) {
                    return;
                }
                if (kind.isFuelChannel() && !column.fuel.isEmpty()) {
                    column.receiveFlux(level.getGameTime(), flux, fastShare);
                    return;
                }
            } else {
                int blocking = 0;
                for (int height = 0; height <= columnHeight(); height++) {
                    BlockPos cell = target.above(height);
                    if (level.getBlockState(cell).isSolidRender(level, cell)) {
                        blocking++;
                    }
                }
                flux *= 1 - blocking / (columnHeight() + 1.0);
                if (flux <= 0) {
                    return;
                }
            }
        }
        if (!(level.getBlockEntity(target) instanceof TileEntityRBMKColumn column) || column.kind().isStandalone()) {
            RadiationEvents.incrementRadiation(level, target, (float) (flux * 0.05));
        }
    }

    private boolean hasLid(Level level, BlockPos pos) {
        return ((RBMKColumn) getBlockState().getBlock()).hasLid(level, pos);
    }

    private void advanceFlux(long tick) {
        if (fluxTick != tick) {
            // Поток, принятый в текущем тике, становится входом следующего.
            boolean nextTick = fluxTick == tick - 1;
            fastFlux = nextTick ? incomingFastFlux : 0;
            slowFlux = nextTick ? incomingSlowFlux : 0;
            incomingFastFlux = 0;
            incomingSlowFlux = 0;
            fluxTick = tick;
        }
    }

    private static double moderationFactor(Level level) {
        return 1 - RBMKDials.milli(level, RBMKDials.MODERATOR_EFFICIENCY, 1000);
    }

    private void receiveFlux(long tick, double flux, double fastShare) {
        advanceFlux(tick);
        incomingFastFlux += flux * fastShare;
        incomingSlowFlux += flux * (1 - fastShare);
    }

    private double controlFluxMultiplier(Level level) {
        if (controlPosition <= 0 || !kind().isManualControl()
                || controlTarget >= controlStart || controlPosition - controlTarget <= 0.01) return controlPosition;
        double surge = Math.sin(Math.pow(1 - controlPosition, 15) * Math.PI) * (controlStart - controlTarget)
                * RBMKDials.milli(level, RBMKDials.CONTROL_SURGE, 100_000);
        return controlPosition + surge;
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean insert = held.getItem() instanceof ItemRBMKFuel;
        boolean emptyHand = hand == InteractionHand.MAIN_HAND && held.isEmpty();
        if (kind().isManualControl() && emptyHand) {
            if (!player.level().isClientSide) {
                setControlGoal(controlTarget == 0 ? 1 : 0);
                player.displayClientMessage(Component.translatable("message.hbm.rbmk.control_target",
                        (int) (controlTarget * 100)), true);
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }

        if (!kind().isFuelChannel() || (!insert && !(emptyHand && player.isShiftKeyDown()))) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (insert && fuel.isEmpty()) {
            fuel = held.copyWithCount(1);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            setChanged();
        } else if (!insert && ItemRBMKFuel.hullHeat(fuel) <= MANUAL_REMOVAL_LIMIT) {
            ItemStack removed = removeFuel();
            if (!removed.isEmpty()) {
                player.getInventory().placeItemBackInInventory(removed);
            }
        } else if (!insert) {
            player.displayClientMessage(Component.translatable("message.hbm.rbmk.fuel_too_hot"), true);
        }
        return InteractionResult.CONSUME;
    }

    public boolean isDismantlingOverheat(Level level) {
        return !level.getGameRules().getBoolean(MainRegistry.RBMK_DISABLE_MELTDOWNS)
                && hasInstalledFuel() && ItemRBMKFuel.hullHeat(fuel) >= MAX_COLUMN_HEAT;
    }

    public void meltWhileDismantling(ServerLevel level, Block block, BlockPos removedPart) {
        RBMKMeltdown.run(level, this, block, removedPart);
    }

    private int craneIndicator;

    boolean isCraneTarget() { return craneIndicator > 0; }
    void markCraneTarget() { craneIndicator = 10; }

    boolean hasInstalledFuel() { return !fuel.isEmpty(); }

    ItemStack takeCraneFuel() {
        return kind().isFuelChannel() ? removeFuel() : ItemStack.EMPTY;
    }

    boolean insertCraneFuel(ItemStack rod) {
        if (!kind().isFuelChannel() || !fuel.isEmpty() || !(rod.getItem() instanceof ItemRBMKFuel)) return false;
        replaceFuel(rod);
        return true;
    }

    double fuelEnrichment() {
        return fuel.getItem() instanceof ItemRBMKFuel rod ? rod.enrichment(fuel) : 0;
    }

    double fuelCoreHeat() {
        var tag = fuel.getTag();
        return tag == null || !tag.contains("core", Tag.TAG_ANY_NUMERIC) ? 20 : tag.getDouble("core");
    }

    double fuelPoison() {
        var tag = fuel.getTag();
        return tag == null ? 0 : tag.getDouble("xenon");
    }

    boolean hasDigammaFuel() {
        return fuel.is(ModItems.RBMK_FUEL_DRX.get());
    }

    boolean canReplaceFuel(int minimumEnrichment) {
        return kind().isFuelChannel() && (fuel.isEmpty() || (fuel.getItem() instanceof ItemRBMKFuel rod
                && ItemRBMKFuel.hullHeat(fuel) <= 1_000 && rod.enrichment(fuel) * 100 < minimumEnrichment));
    }

    ItemStack replaceFuel(ItemStack replacement) {
        ItemStack previous = removeFuel();
        fuel = replacement.copyWithCount(1);
        setChanged();
        return previous;
    }

    public ItemStack removeFuel() {
        ItemStack removed = fuel;
        fuel = ItemStack.EMPTY;
        fastFlux = 0;
        slowFlux = 0;
        incomingFastFlux = 0;
        incomingSlowFlux = 0;
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    private void boilReasimWater(Level level) {
        if (heat <= REASIM_BOILING_POINT) return;
        double heatCost = RBMKDials.milli(level, RBMKDials.BOILER_COST, 100_000);
        double availableHeat = heatCost == 0 ? reasimWater : (heat - REASIM_BOILING_POINT) / heatCost;
        int capacity = Math.min(reasimWater, REASIM_CAPACITY - reasimSteam);
        int boiled = (int) Math.floor(Math.min(availableHeat, capacity) * RBMKDials.milli(level, RBMKDials.REASIM_BOILING_SPEED, 1000));
        if (boiled > 0) {
            setReasimContents(reasimWater - boiled, reasimSteam + boiled);
            setHeat(heat - boiled * heatCost);
        }
    }

    final int acceptReasimWater(int amount) {
        int accepted = Math.min(amount, REASIM_CAPACITY - reasimWater);
        setReasimContents(reasimWater + accepted, reasimSteam);
        return accepted;
    }

    final int takeReasimSteam(int amount) {
        int taken = Math.min(amount, reasimSteam);
        setReasimContents(reasimWater, reasimSteam - taken);
        return taken;
    }

    private void setReasimContents(int water, int steam) {
        if (reasimWater != water || reasimSteam != steam) {
            reasimWater = water;
            reasimSteam = steam;
            setChanged();
        }
    }

    @Override public boolean canConnect(Direction side) { return kind().needsControlPower() && side == Direction.DOWN; }

    @Override public long getPower() { return controlEnergy; }

    @Override public long getMaxPower() { return kind().needsControlPower() ? CONTROL_ENERGY_CAPACITY : 0; }

    @Override
    public void setPower(long power) {
        long accepted = Math.max(0, Math.min(power, getMaxPower()));
        if (accepted != controlEnergy) {
            controlEnergy = accepted;
            setChanged();
        }
    }

    public double controlOpening() {
        return controlPosition;
    }

    protected final void setControlGoal(double opening) {
        if (Double.isFinite(opening) && opening >= 0 && opening <= 1 && controlTarget != opening) {
            controlStart = controlPosition;
            controlTarget = opening;
            setChanged();
        }
    }

    void commandManualControl(int percentage) {
        if (kind().isManualControl()) {
            setControlGoal(percentage / 100.0);
        }
    }

    int controlGroup() {
        return controlGroup;
    }

    void assignControlGroup(int group) {
        if (kind().isManualControl() && group >= -1 && group < TileEntityRBMKConsole.GROUP_COUNT) {
            controlGroup = group;
            setChanged();
        }
    }

    protected final double temperature() {
        return heat;
    }

    public void setHeat(double amount) {
        double updated = Math.max(AMBIENT_HEAT, amount);
        if (Double.isFinite(updated) && heat != updated) {
            heat = updated;
            setChanged();
        }
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        readBuiltHeight(tag);
        double stored = tag.getDouble("heat");
        heat = Double.isFinite(stored) ? Math.max(AMBIENT_HEAT, stored) : AMBIENT_HEAT;
        ItemStack storedFuel = ItemStack.of(tag.getCompound("fuel"));
        fuel = storedFuel.getItem() instanceof ItemRBMKFuel && kind().isFuelChannel()
                ? storedFuel.copyWithCount(1) : ItemStack.EMPTY;
        reasimWater = Mth.clamp(tag.getInt("reasimWater"), 0, REASIM_CAPACITY);
        reasimSteam = Mth.clamp(tag.getInt("reasimSteam"), 0, REASIM_CAPACITY);
        controlPosition = readControl(tag, "controlPosition");
        controlTarget = readControl(tag, "controlTarget");
        controlStart = tag.contains("controlStart", Tag.TAG_ANY_NUMERIC)
                ? readControl(tag, "controlStart") : controlPosition;
        controlEnergy = Math.max(0, Math.min(tag.getLong("controlEnergy"), getMaxPower()));
        controlGroup = tag.contains("controlGroup") ? Mth.clamp(tag.getInt("controlGroup"), -1, 4) : -1;
    }

    protected final void readBuiltHeight(CompoundTag tag) {
        builtHeight = tag.contains("builtHeight", Tag.TAG_INT)
                ? Mth.clamp(tag.getInt("builtHeight"), 1, RBMKColumn.MAX_COLUMN_HEIGHT)
                : RBMKColumn.COLUMN_HEIGHT;
    }

    protected final void writeBuiltHeight(CompoundTag tag) {
        if (!kind().isStandalone()) tag.putInt("builtHeight", builtHeight);
    }

    private static double readControl(CompoundTag tag, String key) {
        double value = tag.getDouble(key);
        return Double.isFinite(value) ? Mth.clamp(value, 0, 1) : 0;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putDouble("heat", heat);
        writeBuiltHeight(tag);
        if (reasimWater != 0 || reasimSteam != 0) {
            tag.putInt("reasimWater", reasimWater);
            tag.putInt("reasimSteam", reasimSteam);
        }
        if (!fuel.isEmpty()) {
            tag.put("fuel", fuel.save(new CompoundTag()));
        }
        if (kind().needsControlPower()) {
            tag.putLong("controlEnergy", controlEnergy);
        }
        if (kind().isControlChannel()) {
            tag.putDouble("controlPosition", controlPosition);
            tag.putDouble("controlTarget", controlTarget);
            tag.putDouble("controlStart", controlStart);
            if (kind().isManualControl() && controlGroup >= 0) {
                tag.putInt("controlGroup", controlGroup);
            }
        }
    }
}
