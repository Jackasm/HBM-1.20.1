package com.hbm.tileentity.machine.rbmk;

import com.hbm.api.fluid.FluidNet;
import com.hbm.api.fluid.IFluidConnector;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.uninos.UniNodespace;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class TileEntityRBMKFluidColumn extends TileEntityRBMKColumn implements IFluidStandardTransceiver {
    private static final FluidTankHBM[] NO_TANKS = new FluidTankHBM[0];
    private static final int REASIM_PORT_CAPACITY = 32_000;
    private static final int COOLANT_CAPACITY = 4_000;
    public static final int COOLANT_PER_TICK = 50;
    private static final int COOLANT_RADIUS = 2;
    private static final double COOLING_PER_TICK = 200;

    @Nullable protected final FluidTankHBM input;
    @Nullable protected final FluidTankHBM output;
    private int ventDelay;

    TileEntityRBMKFluidColumn(BlockPos pos, BlockState state) {
        super(pos, state);
        input = switch (kind()) {
            case BOILER -> new FluidTankHBM(Fluids.WATER.get(), 10_000);
            case HEATER -> new FluidTankHBM(Fluids.COOLANT.get(), 16_000);
            case COOLER -> new FluidTankHBM(Fluids.PERFLUOROMETHYL_COLD.get(), COOLANT_CAPACITY);
            case REASIM_INLET -> new FluidTankHBM(Fluids.WATER.get(), REASIM_PORT_CAPACITY);
            default -> null;
        };
        output = switch (kind()) {
            case BOILER -> new FluidTankHBM(Fluids.STEAM.get(), 1_000_000);
            case HEATER -> new FluidTankHBM(Fluids.COOLANT_HOT.get(), 16_000);
            case OUTGASSER -> new FluidTankHBM(Fluids.TRITIUM.get(), 64_000);
            case COOLER -> new FluidTankHBM(Fluids.PERFLUOROMETHYL.get(), COOLANT_CAPACITY);
            case REASIM_OUTLET -> new FluidTankHBM(Fluids.SUPERHOTSTEAM.get(), REASIM_PORT_CAPACITY);
            default -> null;
        };
    }

    @Override
    protected void tickChannel(Level level, BlockPos pos, RBMKColumn.Kind kind) {
        boolean reasim = reasimEnabled(level);
        switch (kind) {
            case BOILER -> boil((ServerLevel) level);
            case COOLER -> cool(level, pos);
            case HEATER -> heatFluid();
            case OUTGASSER -> { }
            case REASIM_INLET, REASIM_OUTLET -> {
                if (reasim) {
                    exchangeReasim(level, pos);
                }
            }
            default -> throw new IllegalStateException("Unexpected RBMK fluid block: " + kind);
        }
        forEachFluidPort(level, (target, side) -> updateConnection(level, target, side));
    }

    private void forEachFluidPort(Level level, BiConsumer<BlockPos, Direction> visitor) {
        BlockPos pos = worldPosition;
        if (kind().isReasimPort()) {
            for (Direction side : Direction.values()) {
                visitor.accept(pos.relative(side), side);
            }
        } else {
            BlockPos connector = RBMKColumn.lowerConnector(level, pos);
            if (connector != null) {
                for (Direction side : Direction.values()) {
                    if (side != Direction.UP) {
                        visitor.accept(connector.relative(side), side);
                    }
                }
            }
            if (connector == null || !connector.equals(pos.below())) {
                visitor.accept(pos.below(), Direction.DOWN);
            }
            visitor.accept(pos.above(columnHeight() + 1), Direction.UP);
        }
    }

    void forEachSteamNetwork(ServerLevel level, Consumer<FluidNet> visitor) {
        if (kind() != RBMKColumn.Kind.BOILER || output == null) return;
        FluidTypeHBM steam = output.getTankType();
        forEachFluidPort(level, (target, side) -> {
            if (level.hasChunkAt(target) && level.getBlockEntity(target) instanceof IFluidConnector connector
                    && connector.canConnect(steam, side.getOpposite())) {
                var node = UniNodespace.getNode(level, target, steam.getNetworkProvider());
                if (node != null && node.hasValidNet() && node.getNet() instanceof FluidNet net) visitor.accept(net);
            }
        });
    }

    private void updateConnection(Level level, BlockPos target, Direction side) {
        if (!level.hasChunkAt(target) || level.isOutsideBuildHeight(target)) {
            return;
        }
        if (input != null && input.getFill() < input.getMaxFill()) {
            trySubscribe(input.getTankType(), level, target, side);
        }
        if (output != null && output.getFill() > 0) {
            sendFluid(output, level, target, side);
        }
    }

    private void boil(ServerLevel level) {
        if (ventDelay > 0) {
            ventDelay--;
        }
        SteamGrade grade = SteamGrade.of(output.getTankType());
        double heatCost = RBMKDials.milli(level, RBMKDials.BOILER_COST, 100_000);
        if (temperature() < grade.minimumHeat) return;
        int waterAvailable = heatCost == 0 ? input.getFill()
                : Math.min(input.getFill(), (int) Math.floor((temperature() - grade.minimumHeat) / heatCost));
        int cycles = waterAvailable / grade.waterPerCycle;
        if (cycles <= 0) {
            return;
        }
        int consumed = cycles * grade.waterPerCycle;
        int produced = cycles * grade.steamPerCycle;
        int free = output.getMaxFill() - output.getFill();
        input.setFill(input.getFill() - consumed);
        output.setFill(output.getFill() + Math.min(free, produced));
        setHeat(temperature() - consumed * heatCost);
        setChanged();
        if (produced > free && ventDelay == 0) {
            BlockPos top = worldPosition.above(columnHeight());
            level.sendParticles(ParticleTypes.CLOUD, top.getX() + 0.5, top.getY() + 1.0, top.getZ() + 0.5,
                    8, 0.15, 0.15, 0.15, 0.04);
            level.playSound(null, top, ModSounds.STEAM_ENGINE_OPERATE.get(), SoundSource.BLOCKS, 2, 1);
            ventDelay = 20 + level.random.nextInt(10);
        }
    }

    public static boolean canHeat(FluidTypeHBM type) {
        return type.hasTrait(FT_Heatable.class)
                && type.getTrait(FT_Heatable.class).getEfficiency(FT_Heatable.HeatingType.HEATEXCHANGER) > 0;
    }

    private void heatFluid() {
        FluidTypeHBM type = input.getTankType();
        if (input.getFill() <= 0 || !canHeat(type)) {
            return;
        }
        FT_Heatable trait = type.getTrait(FT_Heatable.class);
        FT_Heatable.HeatingStep step = trait.getFirstStep();
        double excessHeat = temperature() - output.getTankType().getTemperature();
        if (excessHeat <= 0 || step.amountReq <= 0 || step.amountProduced <= 0 || step.heatReq <= 0) {
            return;
        }

        double efficiency = trait.getEfficiency(FT_Heatable.HeatingType.HEATEXCHANGER);
        double heatBudget = Math.min(excessHeat * 2_000 * efficiency, excessHeat * 2_000);
        int operations = Math.min(input.getFill() / step.amountReq, (output.getMaxFill() - output.getFill()) / step.amountProduced);
        operations = Math.min(operations, (int) (heatBudget / step.heatReq));
        if (operations > 0) {
            input.setFill(input.getFill() - operations * step.amountReq);
            output.setFill(output.getFill() + operations * step.amountProduced);
            setHeat(temperature() - operations * (step.heatReq / 2_000.0));
            setChanged();
        }
    }

    protected void selectHeaterFluid(FluidTypeHBM requested) {
        if (input.getTankType() == requested || input.getFill() > 0 || output.getFill() > 0 || !canHeat(requested)) return;
        input.setType(requested);
        output.setType(requested.getTrait(FT_Heatable.class).getFirstStep().typeProduced);
        setChanged();
    }

    private InteractionResult configureHeater(Player player, FluidTypeHBM requested) {
        if (!canHeat(requested)) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide) {
            if (input.getTankType() != requested) {
                if (input.getFill() > 0 || output.getFill() > 0) {
                    player.displayClientMessage(Component.translatable("message.hbm.rbmk.drain_heater"), true);
                    return InteractionResult.CONSUME;
                }
                selectHeaterFluid(requested);
            }
            showTanks(player);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    private void cool(Level level, BlockPos pos) {
        if (input.getFill() < COOLANT_PER_TICK || output.getMaxFill() - output.getFill() < COOLANT_PER_TICK) {
            return;
        }
        input.setFill(input.getFill() - COOLANT_PER_TICK);
        output.setFill(output.getFill() + COOLANT_PER_TICK);
        for (BlockPos cell : BlockPos.betweenClosed(pos.offset(-COOLANT_RADIUS, 0, -COOLANT_RADIUS),
                pos.offset(COOLANT_RADIUS, 0, COOLANT_RADIUS))) {
            if (level.hasChunkAt(cell) && level.getBlockEntity(cell) instanceof TileEntityRBMKColumn column
                    && !column.kind().isStandalone()) {
                column.setHeat(column.temperature() - COOLING_PER_TICK);
            }
        }
        setChanged();
    }

    private void exchangeReasim(Level level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos adjacent = pos.relative(side);
            if (!level.hasChunkAt(adjacent) || !(level.getBlockState(adjacent).getBlock() instanceof RBMKColumn block)
                    || block.kind().isStandalone()) {
                continue;
            }
            BlockPos core = block.findCore(level, adjacent);
            if (core == null || !(level.getBlockEntity(core) instanceof TileEntityRBMKColumn column)) {
                continue;
            }
            if (input != null && input.getFill() > 0) {
                int moved = column.acceptReasimWater(input.getFill());
                if (moved > 0) {
                    input.setFill(input.getFill() - moved);
                    setChanged();
                }
            }
            if (output != null && output.getFill() < output.getMaxFill()) {
                int moved = column.takeReasimSteam(output.getMaxFill() - output.getFill());
                if (moved > 0) {
                    output.setFill(output.getFill() + moved);
                    setChanged();
                }
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (kind() == RBMKColumn.Kind.HEATER && held.getItem() instanceof IItemFluidIdentifier identifier) {
            return configureHeater(player, identifier.getType(player.level(), worldPosition, held));
        }
        if (kind() == RBMKColumn.Kind.BOILER && held.getItem() instanceof IItemFluidIdentifier identifier) {
            FluidTypeHBM requested = identifier.getType(player.level(), worldPosition, held);
            if (!SteamGrade.valid(requested)) {
                return InteractionResult.PASS;
            }
            if (!player.level().isClientSide) {
                if (output.getFill() == 0) {
                    output.setType(requested);
                    setChanged();
                } else if (output.getTankType() != requested) {
                    player.displayClientMessage(Component.translatable("message.hbm.rbmk.drain_steam"), true);
                    return InteractionResult.CONSUME;
                }
                showTanks(player);
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        if (hand == InteractionHand.MAIN_HAND && held.isEmpty() && !player.isShiftKeyDown()) {
            if (!player.level().isClientSide) {
                showTanks(player);
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void showTanks(Player player) {
        Component info = Component.empty();
        if (input != null) {
            info = tankInfo(input);
        }
        if (output != null) {
            info = input == null ? tankInfo(output) : info.copy().append(" / ").append(tankInfo(output));
        }
        player.displayClientMessage(info, true);
    }

    private static Component tankInfo(FluidTankHBM tank) {
        return Component.translatable("message.hbm.rbmk.tank_status",
                tank.getTankType().getDescription(), tank.getFill(), tank.getMaxFill());
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return direction != null && (kind().isReasimPort() || direction.getAxis().isVertical())
                && ((input != null && input.getTankType() == type) || (output != null && output.getTankType() == type));
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return input == null ? NO_TANKS : new FluidTankHBM[] {input};
    }

    @Override
    public FluidTankHBM[] getSendingTanks() {
        return output == null ? NO_TANKS : new FluidTankHBM[] {output};
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        if (input == null) {
            return getSendingTanks();
        }
        return output == null ? getReceivingTanks() : new FluidTankHBM[] {input, output};
    }

    @Override
    public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        long remaining = IFluidStandardTransceiver.super.transferFluid(type, pressure, amount);
        if (remaining != amount) {
            setChanged();
        }
        return remaining;
    }

    @Override
    public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        int before = output == null ? 0 : output.getFill();
        IFluidStandardTransceiver.super.useUpFluid(type, pressure, amount);
        if (output != null && before != output.getFill()) {
            setChanged();
        }
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (kind() == RBMKColumn.Kind.HEATER && tag.contains("feed_type")) {
            FluidTypeHBM requested = Fluids.fromName(tag.getString("feed_type"));
            if (canHeat(requested)) {
                input.setType(requested);
                output.setType(requested.getTrait(FT_Heatable.class).getFirstStep().typeProduced);
            }
        }
        if (kind() == RBMKColumn.Kind.OUTGASSER && tag.contains("product_type")) {
            FluidTypeHBM requested = Fluids.fromName(tag.getString("product_type"));
            if (requested != Fluids.NONE.get()) {
                output.setType(requested);
            }
        }
        if (input != null) {
            loadTank(tag, "feed", input);
        }
        if (output != null) {
            if (kind() == RBMKColumn.Kind.BOILER && tag.contains("product_type")) {
                FluidTypeHBM type = Fluids.fromName(tag.getString("product_type"));
                output.setType(SteamGrade.valid(type) ? type : Fluids.STEAM.get());
            }
            loadTank(tag, "product", output);
        }
    }

    private static void loadTank(CompoundTag tag, String prefix, FluidTankHBM tank) {
        if (tank.getTankType().getName().equals(tag.getString(prefix + "_type"))) {
            tank.setFill(Math.max(0, tag.getInt(prefix + "_fill")));
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        if (input != null) {
            input.writeToNBT(tag, "feed");
        }
        if (output != null) {
            output.writeToNBT(tag, "product");
        }
    }

    public record BoilerProcess(FluidTypeHBM steam, int waterAmount, int steamAmount, double minimumHeat) {}

    public static java.util.List<BoilerProcess> boilerProcesses() {
        return java.util.stream.Stream.of(Fluids.STEAM.get(), Fluids.HOTSTEAM.get(),
                Fluids.SUPERHOTSTEAM.get(), Fluids.ULTRAHOTSTEAM.get()).map(fluid -> {
            SteamGrade grade = SteamGrade.of(fluid);
            return new BoilerProcess(fluid, grade.waterPerCycle, grade.steamPerCycle, grade.minimumHeat);
        }).toList();
    }

    private enum SteamGrade {
        STEAM(100, 1, 100),
        HOT(300, 1, 10),
        SUPERHOT(450, 1, 1),
        ULTRAHOT(600, 10, 1);

        private final double minimumHeat;
        private final int waterPerCycle;
        private final int steamPerCycle;

        SteamGrade(double minimumHeat, int waterPerCycle, int steamPerCycle) {
            this.minimumHeat = minimumHeat;
            this.waterPerCycle = waterPerCycle;
            this.steamPerCycle = steamPerCycle;
        }

        static boolean valid(FluidTypeHBM fluid) {
            return fluid == Fluids.STEAM.get() || fluid == Fluids.HOTSTEAM.get()
                    || fluid == Fluids.SUPERHOTSTEAM.get() || fluid == Fluids.ULTRAHOTSTEAM.get();
        }

        static SteamGrade of(FluidTypeHBM fluid) {
            if (fluid == Fluids.HOTSTEAM.get()) return HOT;
            if (fluid == Fluids.SUPERHOTSTEAM.get()) return SUPERHOT;
            if (fluid == Fluids.ULTRAHOTSTEAM.get()) return ULTRAHOT;
            return STEAM;
        }
    }
}
