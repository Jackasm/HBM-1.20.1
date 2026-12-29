package com.hbm_addons.test;

import com.hbm.api.fluid.IFluidProvider;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.tileentity.storage.TileEntityMachineFluidTank;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

public final class RBMKFluidsTestRunner extends TestRunner {
    private static final BlockPos BOILER = new BlockPos(4, 200, 4);
    private static final BlockPos COOLER = BOILER.east(8);
    private static final BlockPos COOLED = COOLER.east();
    private static final BlockPos INLET = BOILER.south(9);
    private static final BlockPos FIRST = INLET.east();
    private static final BlockPos SECOND = FIRST.east();
    private static final BlockPos OUTLET = SECOND.east();
    private static final int REASIM_FEED = 1_000;

    private final FakePlayer player;
    private TileEntityRBMKColumn boiler;
    private TileEntityRBMKColumn cooler;
    private TileEntityRBMKColumn cooled;
    private TileEntityRBMKColumn inlet;
    private TileEntityRBMKColumn first;
    private TileEntityRBMKColumn second;
    private TileEntityRBMKColumn outlet;
    private TileEntityMachineFluidTank steamTank;
    private TileEntityMachineFluidTank waterSupply;
    private TileEntityMachineFluidTank steamReceiver;
    private boolean previousReasim;

    public RBMKFluidsTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "rbmk_fluids"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            clearArea(BOILER, 16, 8, 16);
            boiler = place(ModBlocks.RBMK_BOILER.get(), BOILER);
            cooler = place(ModBlocks.RBMK_COOLER.get(), COOLER);
            cooled = place(ModBlocks.RBMK_BLANK.get(), COOLED);
            inlet = place(ModBlocks.RBMK_STEAM_INLET.get(), INLET);
            first = place(ModBlocks.RBMK_BLANK.get(), FIRST);
            second = place(ModBlocks.RBMK_BLANK.get(), SECOND);
            outlet = place(ModBlocks.RBMK_STEAM_OUTLET.get(), OUTLET);

            BlockPos top = BOILER.above(RBMKColumn.COLUMN_HEIGHT);
            BlockDummyable tank = (BlockDummyable) ModBlocks.MACHINE_FLUIDTANK.get();
            placeCore(top.above(), tank.getCoreState(Direction.NORTH));
            boolean formed = boiler != null && cooler != null && cooled != null
                    && inlet != null && first != null && second != null && outlet != null
                    && level.getBlockEntity(top.above()) instanceof TileEntityMachineFluidTank;
            check("fluid_blocks_formed", formed);
            if (!formed) {
                finish(false);
                return true;
            }

            steamTank = (TileEntityMachineFluidTank) level.getBlockEntity(top.above());
            steamTank.setFluidType(Fluids.HOTSTEAM.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemFluidID.createForFluid(Fluids.HOTSTEAM.get()));
            check("steam_grade_selected", boiler.interact(player, InteractionHand.MAIN_HAND).consumesAction());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

            boolean topAccepted = level.getBlockEntity(top) instanceof IFluidReceiver proxy
                    && proxy.canConnect(Fluids.WATER.get(), Direction.UP)
                    && proxy.transferFluid(Fluids.WATER.get(), 0, 100) == 0;
            check("upper_port_fills_core", topAccepted);
            IFluidReceiver boilerReceiver = (IFluidReceiver) boiler;
            check("lower_port_rejects_lateral_connection",
                    boilerReceiver.canConnect(Fluids.WATER.get(), Direction.DOWN)
                            && !boilerReceiver.canConnect(Fluids.WATER.get(), Direction.EAST));
            ((IFluidReceiver) cooler).transferFluid(Fluids.PERFLUOROMETHYL_COLD.get(), 0, 50);
            ((IFluidReceiver) inlet).transferFluid(Fluids.WATER.get(), 0, REASIM_FEED);
            boiler.setHeat(350);
            cooled.setHeat(500);
            first.setHeat(550);
            second.setHeat(550);
            var rule = level.getGameRules().getRule(MainRegistry.RBMK_REASIM_BOILERS);
            previousReasim = rule.get();
            rule.set(false, server);
        }
        if (tickCount == 5) {
            check("hot_steam_reaches_connected_tank", steamTank.tank.getFill() == 1_000);
            check("boiler_consumes_feed_water", boiler.saveWithoutMetadata().getInt("feed_fill") == 0);
            check("cooler_warms_coolant",
                    ((IFluidProvider) cooler).getFluidAvailable(Fluids.PERFLUOROMETHYL.get(), 0) == 50);
            check("cooler_removes_neighbor_heat", cooled.saveWithoutMetadata().getDouble("heat") < 300);
            check("reasim_disabled_is_idle", inlet.saveWithoutMetadata().getInt("feed_fill") == REASIM_FEED);
            level.getGameRules().getRule(MainRegistry.RBMK_REASIM_BOILERS).set(true, server);
        }
        if (tickCount == 45) {
            int drained = outlet.saveWithoutMetadata().getInt("product_fill");
            CompoundTag firstState = first.saveWithoutMetadata();
            CompoundTag secondState = second.saveWithoutMetadata();
            int contained = firstState.getInt("reasimWater") + firstState.getInt("reasimSteam")
                    + secondState.getInt("reasimWater") + secondState.getInt("reasimSteam");
            check("reasim_outlet_collects_steam", drained > 0);
            check("reasim_water_and_steam_conserved",
                    drained + contained + inlet.saveWithoutMetadata().getInt("feed_fill") == REASIM_FEED);
            CompoundTag before = boiler.saveWithoutMetadata();
            TileEntityRBMKColumn restored = TileEntityRBMKColumn.create(BOILER, boiler.getBlockState());
            restored.load(before);
            check("boiler_tanks_and_steam_grade_round_trip", before.equals(restored.saveWithoutMetadata()));
            verifyReasimLimits(server);
            if (setupExternalReasimLoop()) return false;
            return finishFluids(server);
        }
        if (tickCount == 145) {
            int delivered = steamReceiver.tank.getFill();
            int supplied = waterSupply.tank.getFill();
            int buffered = inlet.saveWithoutMetadata().getInt("feed_fill") + outlet.saveWithoutMetadata().getInt("product_fill");
            for (TileEntityRBMKColumn column : new TileEntityRBMKColumn[] {first, second}) {
                CompoundTag state = column.saveWithoutMetadata();
                buffered += state.getInt("reasimWater") + state.getInt("reasimSteam");
            }
            check("reasim_supply_tank_delivers_water_through_duct", supplied < REASIM_FEED);
            check("reasim_superheated_steam_reaches_receiver_through_duct",
                    steamReceiver.tank.getTankType() == Fluids.SUPERHOTSTEAM.get() && delivered > 0);
            check("reasim_external_loop_conserves_fluid", supplied + delivered + buffered == REASIM_FEED);
            return finishFluids(server);
        }
        return false;
    }

    private boolean finishFluids(MinecraftServer server) {
        level.getGameRules().getRule(MainRegistry.RBMK_REASIM_BOILERS).set(previousReasim, server);
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private boolean setupExternalReasimLoop() {
        setContents(first, 0, 0, 550);
        setContents(second, 0, 0, 550);
        CompoundTag inletState = inlet.saveWithoutMetadata();
        inletState.putInt("feed_fill", 0);
        inlet.load(inletState);
        CompoundTag outletState = outlet.saveWithoutMetadata();
        outletState.putInt("product_fill", 0);
        outlet.load(outletState);

        waterSupply = placeNetworkTank(INLET.west(4).south(), Fluids.WATER.get());
        steamReceiver = placeNetworkTank(OUTLET.east(4).south(), Fluids.SUPERHOTSTEAM.get());
        boolean formed = waterSupply != null && steamReceiver != null
                && placeDuct(INLET.west(), Fluids.WATER.get())
                && placeDuct(INLET.west(2), Fluids.WATER.get())
                && placeDuct(OUTLET.east(), Fluids.SUPERHOTSTEAM.get())
                && placeDuct(OUTLET.east(2), Fluids.SUPERHOTSTEAM.get());
        check("reasim_external_loop_formed", formed);
        if (formed) {
            waterSupply.handleButtonPacket(0, 0);
            waterSupply.handleButtonPacket(0, 0);
            waterSupply.tank.setFill(REASIM_FEED);
        }
        return formed;
    }

    private TileEntityMachineFluidTank placeNetworkTank(BlockPos pos, FluidTypeHBM fluid) {
        BlockDummyable block = (BlockDummyable) ModBlocks.MACHINE_FLUIDTANK.get();
        placeCore(pos, block.getCoreState(Direction.NORTH));
        if (!(level.getBlockEntity(pos) instanceof TileEntityMachineFluidTank tank)) return null;
        tank.setFluidType(fluid);
        return tank;
    }

    private boolean placeDuct(BlockPos pos, FluidTypeHBM fluid) {
        level.setBlockAndUpdate(pos, ModBlocks.FLUID_DUCT.get().defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof TileEntityPipeBaseNT duct)) return false;
        duct.setFluidType(fluid);
        return true;
    }


    private void verifyReasimLimits(MinecraftServer server) {
        BlockPos center = BOILER.west(6);
        TileEntityRBMKColumn core = place(ModBlocks.RBMK_BLANK.get(), center);
        TileEntityRBMKColumn north = place(ModBlocks.RBMK_BLANK.get(), center.north());
        TileEntityRBMKColumn south = place(ModBlocks.RBMK_BLANK.get(), center.south());
        TileEntityRBMKColumn west = place(ModBlocks.RBMK_BLANK.get(), center.west());
        TileEntityRBMKColumn isolated = place(ModBlocks.RBMK_BLANK.get(), center.west(4));
        boolean formed = core != null && north != null && south != null && west != null && isolated != null;
        check("reasim_limit_fixture_formed", formed);
        if (!formed) return;

        setContents(core, 15_999, 7, 20);
        setContents(north, 16_000, 0, 20);
        setContents(south, 16_000, 0, 20);
        setContents(west, 16_000, 0, 20);
        TileEntityRBMKColumn.serverTick(level, center, core.getBlockState(), core);
        int totalWater = 0;
        int totalSteam = 0;
        for (TileEntityRBMKColumn member : new TileEntityRBMKColumn[] {core, north, south, west}) {
            CompoundTag state = member.saveWithoutMetadata();
            int water = state.getInt("reasimWater");
            if (water > 16_000) {
                check("reasim_capacity_and_water_conservation", false);
                return;
            }
            totalWater += water;
            totalSteam += state.getInt("reasimSteam");
        }
        check("reasim_capacity_and_water_conservation", totalWater == 63_999);
        check("reasim_rounding_remainder_stays_at_origin",
                totalSteam == 7 && core.saveWithoutMetadata().getInt("reasimSteam") == 4);

        var rules = level.getGameRules();
        var speed = rules.getRule(RBMKDials.REASIM_BOILING_SPEED);
        var cost = rules.getRule(RBMKDials.BOILER_COST);
        var cooling = rules.getRule(RBMKDials.PASSIVE_COOLING);
        int oldSpeed = speed.get(), oldCost = cost.get(), oldCooling = cooling.get();
        try {
            speed.set(1000, server);
            cost.set(100, server);
            cooling.set(2500, server);
            setContents(isolated, 20, 15_996, 101);
            TileEntityRBMKColumn.serverTick(level, isolated.getBlockPos(), isolated.getBlockState(), isolated);
            CompoundTag boiled = isolated.saveWithoutMetadata();
            check("reasim_boils_before_cooling_and_respects_steam_capacity",
                    boiled.getInt("reasimWater") == 16 && boiled.getInt("reasimSteam") == 16_000
                            && Math.abs(boiled.getDouble("heat") - 98.1) < 1E-8);
            TileEntityRBMKColumn copy = TileEntityRBMKColumn.create(isolated.getBlockPos(), isolated.getBlockState());
            copy.load(boiled);
            check("reasim_saturated_column_round_trip", boiled.equals(copy.saveWithoutMetadata()));
        } finally {
            speed.set(oldSpeed, server);
            cost.set(oldCost, server);
            cooling.set(oldCooling, server);
        }
    }

    private static void setContents(TileEntityRBMKColumn column, int water, int steam, double heat) {
        CompoundTag tag = column.saveWithoutMetadata();
        tag.putInt("reasimWater", water);
        tag.putInt("reasimSteam", steam);
        tag.putDouble("heat", heat);
        column.load(tag);
    }

    private TileEntityRBMKColumn place(net.minecraft.world.level.block.Block block, BlockPos pos) {
        RBMKColumn column = (RBMKColumn) block;
        column.setPlacedBy(level, pos, column.defaultBlockState(), player, new ItemStack(column));
        return level.getBlockEntity(pos) instanceof TileEntityRBMKColumn placed ? placed : null;
    }
}
