package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.api.pneumatic.*;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/** Original pneumatic transport: real endpoints, conservation, air and split/rejoin. */
public final class PneumaticTestRunner extends TestRunner {
    private static final BlockPos START = new BlockPos(808, 120, 808);
    private final List<ChunkPos> forced = new ArrayList<>();
    private boolean ok = true;
    private int chunkWaitTicks;

    public PneumaticTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    private BlockPos pos(int offset) { return START.offset(offset, 0, 0); }
    private TileEntityPneumoTube tube(int offset) { return (TileEntityPneumoTube) level.getBlockEntity(pos(offset)); }
    private Container chest(int offset) { return (Container) level.getBlockEntity(pos(offset)); }
    private void expect(String name, boolean value) { check(name, value); ok &= value; }
    private void placeTube(int offset) {
        level.setBlockAndUpdate(pos(offset), ModBlocks.PNEUMATIC_TUBE.get().defaultBlockState());
    }

    private void transferChecks() {
        int[] ranges = {10, 25, 100, 250, 1000};
        for (int pressure = 1; pressure <= 5; pressure++) {
            int range = ranges[pressure - 1];
            expect("range_" + pressure, PneumaticTransport.range(pressure) == range
                    && PneumaticTransport.withinRange(BlockPos.ZERO, new BlockPos(range, 0, 0), pressure)
                    && !PneumaticTransport.withinRange(BlockPos.ZERO, new BlockPos(range + 1, 0, 0), pressure));
        }
        var from = new ItemStackHandler(2);
        var to = new ItemStackHandler(1);
        from.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 64));
        to.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 60));
        int moved = PneumaticInventoryTransfer.move(from, s -> true, to, s -> true,
                PneumaticInventoryTransfer.SendOrder.FIRST, 64, s -> expect("unexpected_recovery", false));
        expect("partial_destination_conservation", moved == 4 && from.getStackInSlot(0).getCount() == 60
                && to.getStackInSlot(0).getCount() == 64);
        moved = PneumaticInventoryTransfer.move(from, s -> true, to, s -> true,
                PneumaticInventoryTransfer.SendOrder.FIRST, 64, s -> expect("unexpected_recovery", false));
        expect("full_destination_no_loss", moved == 0 && from.getStackInSlot(0).getCount() == 60);
        to.setStackInSlot(0, ItemStack.EMPTY);
        moved = PneumaticInventoryTransfer.move(from, s -> true, to, s -> false,
                PneumaticInventoryTransfer.SendOrder.FIRST, 64, s -> expect("unexpected_recovery", false));
        expect("filter_no_loss", moved == 0 && from.getStackInSlot(0).getCount() == 60 && to.getStackInSlot(0).isEmpty());
    }

    @Override public boolean tick(MinecraftServer server) {
        try {
            if (tickCount == 0) {
                if (forced.isEmpty()) forced.add(TestChunks.force(level, START.getX() >> 4, START.getZ() >> 4));
                if (!level.isPositionEntityTicking(START)) {
                    if (++chunkWaitTicks < 600) return false;
                    throw new IllegalStateException("Чанк пневматического стенда не начал тикать");
                }
            }
            tickCount++;
            if (tickCount == 1) transferChecks();
            if (tickCount == 10) {
                clearArea(START, 5, 2, 1);
                level.setBlockAndUpdate(pos(0), Blocks.CHEST.defaultBlockState());
                level.setBlockAndUpdate(pos(4), Blocks.CHEST.defaultBlockState());
                for (int i = 1; i <= 3; i++) placeTube(i);
                tube(1).setDirections(Direction.WEST, null);
                tube(3).setDirections(null, Direction.EAST);
                chest(0).setItem(0, new ItemStack(Items.IRON_INGOT, 64));
                tube(1).compair.setFill(100);
            }
            if (tickCount == 60) {
                expect("connected_transfer", chest(0).isEmpty() && chest(4).getItem(0).getCount() == 64);
                expect("only_success_costs_air", tube(1).compair.getFill() == 50);
                level.removeBlock(pos(2), false);
                chest(0).setItem(0, new ItemStack(Items.GOLD_INGOT, 16));
            }
            if (tickCount == 100) {
                expect("split_no_transfer", chest(0).getItem(0).getCount() == 16 && chest(4).getItem(1).isEmpty());
                expect("split_no_air_cost", tube(1).compair.getFill() == 50);
                placeTube(2);
            }
            if (tickCount < 150 && ok) return false;
            if (tickCount < 150) throw new IllegalStateException("Earlier pneumatic assertion failed");
            expect("rejoined_transfer", chest(0).isEmpty() && chest(4).getItem(0).getCount() == 64
                    && chest(4).getItem(1).is(Items.GOLD_INGOT) && chest(4).getItem(1).getCount() == 16);
            expect("rejoined_air_cost", tube(1).compair.getFill() == 0);
        } catch (Exception ex) {
            ex.printStackTrace();
            expect("exception_" + ex.getClass().getSimpleName(), false);
        }
        finally {
            if (tickCount >= 150 || !ok) {
                // Cleanup is also performed on a failed assertion or exception.
                for (int i = 0; i <= 4; i++) level.removeBlock(pos(i), false);
                TestChunks.release(level, forced);
            }
        }
        if (tickCount < 150 && ok) return false;
        metric("checks", checks.size());
        finish(ok);
        return true;
    }
}
