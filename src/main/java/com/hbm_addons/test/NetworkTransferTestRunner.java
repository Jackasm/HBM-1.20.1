package com.hbm_addons.test;

import com.hbm.api.energy.EnergyNet;
import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.FluidNet;
import com.hbm.api.fluid.IFluidProvider;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.conduit.ConduitEntry;
import com.hbm.tileentity.conduit.ConduitTileEntity;
import com.hbm.uninos.EnergyNode;
import com.hbm.uninos.EnergyNodespace;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

public final class NetworkTransferTestRunner extends TestRunner {

    public NetworkTransferTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    private final EnergyPort idleProvider = new EnergyPort(10, 1, IEnergyReceiver.ConnectionPriority.NORMAL);
    private EnergyNet idleNetwork;

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            testEnergy();
            testFluid();
            testTopology();
            testConduitRemoval();
            testDimensionUnload(server);
            idleNetwork = new EnergyNet();
            idleNetwork.addProvider(idleProvider);
        }
        if (tickCount == 60) {
            check("idle_provider_survives_before_tick_timeout", idleNetwork.isProvider(idleProvider));
        }
        if (tickCount < 64) return false;

        check("idle_provider_expires_without_receivers_after_tick_timeout", !idleNetwork.isProvider(idleProvider));
        idleNetwork.destroy();
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private void testDimensionUnload(MinecraftServer server) {
        ServerLevel end = server.getLevel(net.minecraft.world.level.Level.END);
        if (end == null) {
            check("dimension_available_for_unload", false);
            return;
        }

        BlockPos pos = end.getSharedSpawnPos().above(300);
        EnergyNode node = new EnergyNode(pos);
        UniNodespace.createNode(end, node);
        UniNodespace.tick();
        EnergyNet net = node.getNet();
        UniNodespace.unload(end);
        check("dimension_unload_removes_world_nodes_and_active_network",
                net != null && !net.isValid() && node.isExpired()
                        && !UniNodespace.ACTIVE_NODE_NETS.contains(net) && !UniNodespace.WORLDS.containsKey(end));
    }

    private void testEnergy() {
        EnergyNet net = new EnergyNet();
        try {
            EnergyPort high = new EnergyPort(0, 3, IEnergyReceiver.ConnectionPriority.HIGH);
            EnergyPort normal = new EnergyPort(0, 4, IEnergyReceiver.ConnectionPriority.NORMAL);
            EnergyPort low = new EnergyPort(0, 5, IEnergyReceiver.ConnectionPriority.LOW);
            net.addReceiver(high);
            net.addReceiver(normal);
            net.addReceiver(low);

            check("diode_priorities_and_leftover", net.sendPowerDiode(15) == 3
                    && high.power == 3 && normal.power == 4 && low.power == 5);

            high.setPower(0);
            normal.setPower(0);
            low.setPower(0);
            EnergyPort first = new EnergyPort(100, 4, IEnergyReceiver.ConnectionPriority.NORMAL);
            EnergyPort second = new EnergyPort(100, 5, IEnergyReceiver.ConnectionPriority.NORMAL);
            net.addProvider(first);
            net.addProvider(second);
            net.resetTrackers();
            net.tick();
            check("energy_priorities_and_conservation", high.power == 3 && normal.power == 4
                    && low.power == 2 && net.energyTracker == 9);
            check("provider_speed_after_rounding", first.power == 96 && second.power == 95);

            net.removeProvider(second);
            first.setPower(100);
            high.setPower(0);
            normal.setPower(0);
            low.setPower(0);
            net.tick();
            check("higher_priority_keeps_its_full_share", high.power == 3 && normal.power == 1
                    && low.power == 0 && first.power == 96);
        } finally {
            net.destroy();
        }
    }

    private void testFluid() {
        FluidNet net = new FluidNet(Fluids.WATER.get());
        try {
            FluidPort first = new FluidPort(2);
            FluidPort second = new FluidPort(2);
            FluidPort receiver = new FluidPort(0);
            net.addProvider(first);
            net.addProvider(second);
            net.addReceiver(receiver);
            net.tick();
            check("fluid_rounding_and_shared_reservoir", receiver.amount == 4
                    && first.amount == 0 && second.amount == 0 && net.fluidTracker == 4);

            net.removeProvider(second);
            first.amount = 2;
            receiver.amount = 0;
            net.resetTrackers();
            net.tick();
            check("fluid_pressure_speed_and_debit", first.amount == 0 && receiver.amount == 2
                    && net.fluidTracker == 2);

            first.amount = 1;
            receiver.amount = 0;
            net.resetTrackers();
            net.tick();
            check("fluid_does_not_spend_shared_stock_twice", first.amount == 0 && receiver.amount == 1
                    && net.fluidTracker == 1);

            first.amount = 1;
            second.amount = 1;
            receiver.amount = 9;
            net.addProvider(second);
            net.tick();
            check("fluid_rounds_provider_debits_without_creating_stock", receiver.amount == 10
                    && first.amount + second.amount == 1);

            net.removeReceiver(receiver);
            first.loaded = false;
            net.tick();
            check("fluid_removes_invalid_provider_without_receiver", !net.isProvider(first));
        } finally {
            net.destroy();
        }
    }

    private void testTopology() {
        BlockPos leftPos = level.getSharedSpawnPos().above(300);
        BlockPos rightPos = leftPos.east();
        EnergyNode left = new EnergyNode(leftPos);
        EnergyNode right = new EnergyNode(rightPos);
        UniNodespace.createNode(level, left);
        UniNodespace.createNode(level, right);
        try {
            UniNodespace.tick();
            check("unconnected_nodes_start_separate", left.hasValidNet() && right.hasValidNet()
                    && left.getNet() != right.getNet());

            left.addConnection(rightPos, Direction.EAST);
            right.addConnection(leftPos, Direction.WEST);
            UniNodespace.tick();
            check("added_ports_merge_networks", left.getNet() == right.getNet());

            EnergyNet joined = left.getNet();
            left.setConnections(new GenNode.ConnectionPoint[0]);
            check("removed_port_invalidates_shared_network_immediately", !joined.isValid());
            UniNodespace.tick();
            check("removed_port_splits_network", left.hasValidNet() && right.hasValidNet()
                    && left.getNet() != right.getNet());
        } finally {
            UniNodespace.destroyNode(level, left);
            UniNodespace.destroyNode(level, right);
        }
    }
    private void testConduitRemoval() {
        BlockPos pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 8);
        var fluid = Fluids.WATER.get();
        var fluidEntry = ConduitEntry.fluid(fluid, 0);
        level.setBlockAndUpdate(pos, ModBlocks.CONDUIT.get().defaultBlockState());
        try {
            if (!(level.getBlockEntity(pos) instanceof ConduitTileEntity conduit)) {
                check("conduit_created", false);
                return;
            }
            conduit.addChannel(ConduitEntry.energy());
            conduit.addChannel(fluidEntry);
            conduit.tick();
            UniNodespace.tick();
            check("conduit_registers_both_channel_types", EnergyNodespace.getNode(level, pos) != null
                    && UniNodespace.getNode(level, pos, fluid.getNetworkProvider()) != null);

            conduit.removeChannel(fluidEntry);
            check("removed_channel_drops_only_its_node", EnergyNodespace.getNode(level, pos) != null
                    && UniNodespace.getNode(level, pos, fluid.getNetworkProvider()) == null);

            conduit.addChannel(fluidEntry);
            conduit.tick();
            UniNodespace.tick();
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            check("broken_conduit_drops_all_its_nodes", EnergyNodespace.getNode(level, pos) == null
                    && UniNodespace.getNode(level, pos, fluid.getNetworkProvider()) == null);
        } finally {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static final class EnergyPort implements IEnergyProvider, IEnergyReceiver {
        private long power;
        private final long speed;
        private final ConnectionPriority priority;

        private EnergyPort(long power, long speed, ConnectionPriority priority) {
            this.power = power;
            this.speed = speed;
            this.priority = priority;
        }

        @Override public long getPower() { return power; }
        @Override public void setPower(long power) { this.power = power; }
        @Override public long getMaxPower() { return 100; }
        @Override public long getReceiverSpeed() { return speed; }
        @Override public long getProviderSpeed() { return speed; }
        @Override public ConnectionPriority getPriority() { return priority; }
        @Override public boolean isLoaded() { return true; }
    }

    private static final class FluidPort implements IFluidProvider, IFluidReceiver {
        private int amount;
        private boolean loaded = true;

        private FluidPort(int amount) {
            this.amount = amount;
        }

        @Override public long getFluidAvailable(FluidTypeHBM type, int pressure) { return amount; }
        @Override public void useUpFluid(FluidTypeHBM type, int pressure, long used) { amount -= (int) used; }
        @Override public long getProviderSpeed(FluidTypeHBM type, int pressure) { return 1; }
        @Override public int[] getProvidingPressureRange(FluidTypeHBM type) { return new int[]{0, 1}; }
        @Override public int[] getReceivingPressureRange(FluidTypeHBM type) { return new int[]{0, 1}; }
        @Override public long getDemand(FluidTypeHBM type, int pressure) { return 10 - amount; }
        @Override public long transferFluid(FluidTypeHBM type, int pressure, long offered) {
            amount += (int) offered;
            return 0;
        }
        @Override public boolean isLoaded() { return loaded; }
        @Override public boolean canConnect(FluidTypeHBM type, Direction direction) { return true; }
        @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[0]; }
    }
}
