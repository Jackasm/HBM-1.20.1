package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.network.pneumatic.*;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageExporter.RequestMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ChunkPos;
import java.util.ArrayList;
import java.util.List;

/** Import/export of actual items through an original pneumatic Mono store. */
public final class PneumaticDevicesTestRunner extends TestRunner {
    private static final BlockPos START = new BlockPos(872, 120, 872);
    private final List<ChunkPos> forced = new ArrayList<>();
    private boolean ok = true;
    private int chunkWaitTicks;
    private TileEntityPneumoStorageMono mono;
    private TileEntityPneumoStorageImporter importer;
    private TileEntityPneumoStorageExporter exporter;

    public PneumaticDevicesTestRunner(ServerLevel level, String scenario) { super(level, scenario); }
    private BlockPos pos(int offset) { return START.offset(offset, 0, 0); }
    private void expect(String name, boolean value) { check(name, value); ok &= value; }
    private ItemStack iron(int count) { return new ItemStack(Items.IRON_INGOT, count); }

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
            if (tickCount == 10) {
                level.removeBlock(pos(5), false);
                for (int i = 0; i <= 4; i++) level.removeBlock(pos(i), false);
                level.setBlockAndUpdate(pos(0), ModBlocks.PNEUMATIC_STORAGE_IMPORTER.get().defaultBlockState());
                level.setBlockAndUpdate(pos(1), ModBlocks.PNEUMATIC_TUBE.get().defaultBlockState());
                level.setBlockAndUpdate(pos(2), ModBlocks.PNEUMATIC_STORAGE_MONO.get().defaultBlockState());
                level.setBlockAndUpdate(pos(3), ModBlocks.PNEUMATIC_TUBE.get().defaultBlockState());
                level.setBlockAndUpdate(pos(4), ModBlocks.PNEUMATIC_STORAGE_EXPORTER.get().defaultBlockState());
                importer = (TileEntityPneumoStorageImporter) level.getBlockEntity(pos(0));
                mono = (TileEntityPneumoStorageMono) level.getBlockEntity(pos(2));
                exporter = (TileEntityPneumoStorageExporter) level.getBlockEntity(pos(4));
                expect("mono_sample", mono.setType(0, iron(1)));
                mono.compair.setFill(4000);
                exporter.configure(false, false, RequestMode.FULL_REQUEST);
            }
            if (tickCount == 40) {
                importer.setItem(0, iron(48));
                importer.setItem(1, new ItemStack(Items.GOLD_INGOT, 7));
            }
            if (tickCount == 60) {
                expect("import_conservation", importer.getItem(0).isEmpty() && mono.getAmountAt(0) == 48);
                expect("import_unsupported_retained", importer.getItem(1).getCount() == 7);
                exporter.setFilter(0, iron(32));
                exporter.setFilter(1, iron(32));
                exporter.doRequest(true);
                expect("full_request_aggregate_rejected", exporter.isEmpty() && mono.getAmountAt(0) == 48);
                exporter.configure(false, false, RequestMode.FULL_STACK);
                exporter.doRequest(true);
                expect("full_stack_partial_rejected", exporter.getItem(0).getCount() == 32
                        && exporter.getItem(1).isEmpty() && mono.getAmountAt(0) == 16);
                exporter.configure(false, false, RequestMode.AS_MUCH_AS_POSSIBLE);
                exporter.doRequest(true);
                expect("partial_request_conservation", exporter.getItem(0).getCount() == 48 && mono.getAmountAt(0) == 0);
                expect("export_sided_output_only", !exporter.canPlaceItemThroughFace(0, iron(1), Direction.UP)
                        && exporter.canTakeItemThroughFace(0, iron(1), Direction.DOWN));
                ItemStack extracted = exporter.removeItem(0, 48);
                expect("export_extract", extracted.getCount() == 48 && exporter.isEmpty());
                importer.setItem(0, extracted);
            }
            if (tickCount == 85) {
                expect("roundtrip", importer.getItem(0).isEmpty() && mono.getAmountAt(0) == 48);
                mono.compair.setFill(0);
                exporter.doRequest(true);
                expect("no_air_no_export", exporter.isEmpty() && mono.getAmountAt(0) == 48);
                mono.compair.setFill(4000);
                exporter.setFilter(0, iron(24));
                exporter.setFilter(1, iron(24));
                exporter.configure(false, false, RequestMode.FULL_REQUEST);
                exporter.doRequest(true);
                expect("full_request_success", exporter.getItem(0).getCount() == 24
                        && exporter.getItem(1).getCount() == 24 && mono.getAmountAt(0) == 0);
                exporter.clearContent();
                mono.addItem(0, 64);
                exporter.setFilter(0, iron(8));
                exporter.setFilter(1, ItemStack.EMPTY);
                exporter.configure(false, false, RequestMode.FULL_STACK);
            }
            if (tickCount == 90) {
                expect("redstone_idle", exporter.isEmpty() && mono.getAmountAt(0) == 64);
                level.setBlockAndUpdate(pos(5), Blocks.REDSTONE_BLOCK.defaultBlockState());
            }
            if (tickCount == 95) {
                expect("redstone_rising_edge", exporter.getItem(0).getCount() == 8 && mono.getAmountAt(0) == 56);
                exporter.removeItem(0, 8);
            }
            if (tickCount == 100) {
                expect("redstone_held_no_repeat", exporter.isEmpty() && mono.getAmountAt(0) == 56);
                level.removeBlock(pos(5), false);
            }
            if (tickCount == 105) level.setBlockAndUpdate(pos(5), Blocks.REDSTONE_BLOCK.defaultBlockState());
            if (tickCount == 110) {
                expect("redstone_second_edge", exporter.getItem(0).getCount() == 8 && mono.getAmountAt(0) == 48);
                level.removeBlock(pos(5), false);
                exporter.clearContent();
                exporter.configure(false, true, RequestMode.FULL_STACK);
                exporter.runRORFunction("setfilter", new String[]{"1", Integer.toString(Item.getId(Items.IRON_INGOT)), "0", "12"});
                expect("radio_filter_separate", exporter.getRadioFilter(0).getCount() == 12 && exporter.getFilter(0).getCount() == 8);
                exporter.runRORFunction("requestslot", new String[]{"1"});
                expect("radio_request_slot", exporter.getItem(0).getCount() == 12 && mono.getAmountAt(0) == 36);
                exporter.runRORFunction("request", new String[0]);
                expect("radio_request_all", exporter.getItem(0).getCount() == 24 && mono.getAmountAt(0) == 24);
                exporter.runRORFunction("setcontinuous", new String[]{"on"});
                expect("radio_continuous_on", exporter.isContinuous());
            }
            if (tickCount == 120) {
                expect("continuous_export", exporter.getItem(0).getCount() == 48 && mono.getAmountAt(0) == 0);
                exporter.runRORFunction("setcontinuous", new String[]{"off"});
                expect("radio_continuous_off", !exporter.isContinuous());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            expect("exception_" + ex.getClass().getSimpleName(), false);
        }
        if (ok && tickCount < 120) return false;
        if (importer != null) importer.clearContent();
        if (exporter != null) exporter.clearContent();
        if (mono != null) mono.useUpItem(0, Long.MAX_VALUE);
        for (int i = 0; i <= 5; i++) level.removeBlock(pos(i), false);
        TestChunks.release(level, forced);
        metric("checks", checks.size());
        finish(ok);
        return true;
    }
}
