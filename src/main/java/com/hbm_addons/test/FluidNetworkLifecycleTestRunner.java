package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.NodeNet;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.List;

/** Regression for #440: a line spanning five chunks, split/rejoin and type NBT. */
public class FluidNetworkLifecycleTestRunner extends TestRunner {
    private static final BlockPos START = new BlockPos(640, 120, 640);
    private static final int LENGTH = 80;
    private static final int GAP = 40;
    private final List<ChunkPos> forced = new ArrayList<>();
    private boolean ok = true;
    private NodeNet<?, ?, ?> oldNetwork;

    public FluidNetworkLifecycleTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    private BlockPos pos(int offset) { return START.offset(offset, 0, 0); }
    private FluidTypeHBM cold() { return Fluids.PERFLUOROMETHYL_COLD.get(); }

    private void expect(String name, boolean value) {
        check(name, value);
        ok &= value;
    }

    private GenNode<?> node(int offset) {
        return UniNodespace.getNode(level, pos(offset), cold().getNetworkProvider());
    }

    private void place(int offset) {
        level.setBlockAndUpdate(pos(offset), ModBlocks.FLUID_DUCT.get().defaultBlockState());
        if (level.getBlockEntity(pos(offset)) instanceof TileEntityPipeBaseNT pipe) {
            pipe.setFluidType(cold());
        } else {
            expect("pipe_created_" + offset, false);
        }
    }

    private void verifyDieselSupply() {
        BlockPos pos = START.south(4);
        try {
            var ethanol = Fluids.ETHANOL.get();
            if (!(level.getBlockEntity(pos) instanceof com.hbm.tileentity.machine.TileEntityMachineDiesel diesel)) {
                expect("diesel_created", false);
                return;
            }
            var node = UniNodespace.getNode(level, pos.east(), ethanol.getNetworkProvider());
            expect("diesel_selected_ethanol", diesel.tank.getTankType() == ethanol);
            if (node == null || !(node.getNet() instanceof com.hbm.api.fluid.FluidNet net)) {
                expect("diesel_ethanol_network", false);
                return;
            }
            expect("diesel_subscribed_to_pipe", net.isReceiver(diesel));
            var source = new com.hbm.api.fluid.IFluidProvider() {
                private long remaining = 1000;
                public long getFluidAvailable(FluidTypeHBM type, int pressure) {
                    return type == ethanol && pressure == 0 ? remaining : 0;
                }
                public void useUpFluid(FluidTypeHBM type, int pressure, long amount) { remaining -= amount; }
                public boolean canConnect(FluidTypeHBM type, net.minecraft.core.Direction side) { return type == ethanol; }
                public boolean isLoaded() { return true; }
                public com.hbm.inventory.fluid.tank.FluidTankHBM[] getAllTanks() {
                    return new com.hbm.inventory.fluid.tank.FluidTankHBM[0];
                }
            };
            net.addProvider(source);
            try {
                net.tick();
                expect("diesel_receives_ethanol_via_pipe", diesel.tank.getFill() == 1000
                        && source.getFluidAvailable(ethanol, 0) == 0);
            } finally {
                net.removeProvider(source);
            }
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.east(), false);
        }
    }

    @Override public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            for (int x = START.getX() >> 4; x <= pos(LENGTH - 1).getX() >> 4; x++) {
                forced.add(TestChunks.force(level, x, START.getZ() >> 4));
            }
        }
        if (tickCount == 10) {
            for (int i = 0; i < LENGTH; i++) level.removeBlock(pos(i), false);
            for (int i = 0; i < LENGTH; i++) place(i);
            // Отдельная линия: дизель должен сам подписаться на сеть этанола.
            BlockPos dieselPos = START.south(4);
            level.removeBlock(dieselPos, false);
            level.removeBlock(dieselPos.east(), false);
            level.setBlockAndUpdate(dieselPos, ModBlocks.MACHINE_DIESEL.get().defaultBlockState());
            level.setBlockAndUpdate(dieselPos.east(), ModBlocks.FLUID_DUCT.get().defaultBlockState());
            if (level.getBlockEntity(dieselPos) instanceof com.hbm.tileentity.machine.TileEntityMachineDiesel diesel
                    && level.getBlockEntity(dieselPos.east()) instanceof TileEntityPipeBaseNT duct) {
                duct.setFluidType(Fluids.ETHANOL.get());
                diesel.getItemHandler().insertItem(3,
                        com.hbm.items.fluid.ItemFluidID.createForFluid(Fluids.ETHANOL.get()), false);
            } else {
                expect("diesel_ethanol_fixture", false);
            }
            TileEntityPipeBaseNT copy = new TileEntityPipeBaseNT(START, ModBlocks.FLUID_DUCT.get().defaultBlockState());
            CompoundTag legacy = new CompoundTag();
            legacy.putInt("type", Fluids.getID(cold()));
            copy.load(legacy);
            expect("legacy_type", copy.getFluidType() == cold());
            CompoundTag saved = copy.saveWithoutMetadata();
            saved.putInt("type", Fluids.getID(Fluids.NONE.get()));
            copy.load(saved);
            expect("stable_name_preferred", copy.getFluidType() == cold());
            copy.load(new CompoundTag());
            expect("partial_tag_preserves_type", copy.getFluidType() == cold());
        }
        if (tickCount == 60) {
            verifyDieselSupply();
            GenNode<?> first = node(0), last = node(LENGTH - 1);
            oldNetwork = first == null ? null : first.getNet();
            expect("long_line_connected", first != null && last != null && first.hasValidNet()
                    && first.getNet() == last.getNet());
            level.removeBlock(pos(GAP), false);
            expect("old_network_invalidated", oldNetwork != null && !oldNetwork.isValid());
        }
        if (tickCount == 80) {
            GenNode<?> first = node(0), last = node(LENGTH - 1);
            expect("split_networks", first != null && last != null && first.hasValidNet()
                    && last.hasValidNet() && first.getNet() != last.getNet());
            place(GAP);
        }
        if (tickCount == 100) {
            GenNode<?> first = node(0), last = node(LENGTH - 1);
            expect("rejoined_network", first != null && last != null && first.hasValidNet()
                    && first.getNet() == last.getNet());
            if (level.getBlockEntity(pos(GAP)) instanceof TileEntityPipeBaseNT pipe) {
                pipe.setFluidType(Fluids.PERFLUOROMETHYL.get());
            }
        }
        if (tickCount == 120) {
            GenNode<?> first = node(0), last = node(LENGTH - 1);
            expect("retype_splits_network", node(GAP) == null && first != null && last != null
                    && first.hasValidNet() && last.hasValidNet() && first.getNet() != last.getNet());
            if (level.getBlockEntity(pos(GAP)) instanceof TileEntityPipeBaseNT pipe) pipe.setFluidType(cold());
        }
        if (tickCount < 140) return false;
        GenNode<?> first = node(0), last = node(LENGTH - 1);
        expect("retype_restores_network", first != null && last != null && first.hasValidNet()
                && first.getNet() == last.getNet());
        for (int i = 0; i < LENGTH; i++) level.removeBlock(pos(i), false);
        TestChunks.release(level, forced);
        finish(ok);
        return true;
    }
}