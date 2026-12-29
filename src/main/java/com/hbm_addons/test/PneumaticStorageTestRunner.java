package com.hbm_addons.test;

import com.hbm.api.pneumatic.*;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.network.pneumatic.*;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import java.util.ArrayList;
import java.util.List;

/** Original bulk storage and catalogue regression, using placed block entities. */
public final class PneumaticStorageTestRunner extends TestRunner {
    private static final BlockPos START = new BlockPos(840, 120, 840);
    private final List<ChunkPos> forced = new ArrayList<>();
    private boolean ok = true;
    private int chunkWaitTicks;
    private TileEntityPneumoStorageMono mono;
    private TileEntityPneumoStorageClutter clutter;
    private StackCache cache;

    public PneumaticStorageTestRunner(ServerLevel level, String scenario) { super(level, scenario); }
    private BlockPos pos(int offset) { return START.offset(offset, 0, 0); }
    private void expect(String name, boolean value) { check(name, value); ok &= value; }
    private ItemStack sample(String tag) {
        ItemStack stack = new ItemStack(Items.IRON_INGOT);
        stack.getOrCreateTag().putString("test", tag);
        return stack;
    }
    private long amount(ItemStack type) {
        return cache.snapshot().stream().filter(e -> ItemStack.isSameItemSameTags(type, e.displayStack()))
                .mapToLong(StackCache.CacheSlot::amount).sum();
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
            if (tickCount == 10) {
                clearArea(START, 1, 2, 1);
                for (int i = 0; i <= 3; i++) level.removeBlock(pos(i), false);
                level.setBlockAndUpdate(pos(0), ModBlocks.PNEUMATIC_STORAGE_MONO.get().defaultBlockState());
                level.setBlockAndUpdate(pos(1), ModBlocks.PNEUMATIC_TUBE.get().defaultBlockState());
                level.setBlockAndUpdate(pos(2), ModBlocks.PNEUMATIC_STORAGE_ACCESS.get().defaultBlockState());
                level.setBlockAndUpdate(pos(3), ModBlocks.PNEUMATIC_STORAGE_CLUTTER.get().defaultBlockState());
                mono = (TileEntityPneumoStorageMono) level.getBlockEntity(pos(0));
                clutter = (TileEntityPneumoStorageClutter) level.getBlockEntity(pos(3));
                expect("mono_three_slots", mono.getMonitors().length == 3);
                expect("clutter_54_slots", clutter.getContainerSize() == 54);
                expect("mono_requires_sample", mono.setupType(0, sample("a"), 1) == 1);
                expect("mono_set_sample", mono.setType(0, sample("a")));
                expect("mono_capacity", mono.addItem(0, 100005) == 5 && mono.getAmountAt(0) == 100000);
                expect("mono_no_retype_when_filled", !mono.setType(0, sample("b")));
                expect("clutter_stack_limit", clutter.setupType(0, sample("b"), 70) == 6);
                var monoTag = mono.saveContents();
                var clutterTag = clutter.saveContents();
                mono.useUpItem(0, 100000);
                clutter.clearContent();
                mono.loadContents(monoTag);
                clutter.loadContents(clutterTag);
                expect("mono_nbt_roundtrip", mono.getAmountAt(0) == 100000 && ItemStack.isSameItemSameTags(mono.getSlotAt(0), sample("a")));
                expect("clutter_nbt_roundtrip", clutter.getAmountAt(0) == 64 && ItemStack.isSameItemSameTags(clutter.getSlotAt(0), sample("b")));
                mono.compair.setFill(4000);
                clutter.compair.setFill(4000);
            }
            if (tickCount == 40) {
                PneumaticNode node = (PneumaticNode) UniNodespace.getNode(level, pos(2), PneumaticNode.PROVIDER);
                cache = new StackCache(node, pos(2));
                expect("catalogue_nbt_distinct", amount(sample("a")) == 100000 && amount(sample("b")) == 64);
                expect("catalogue_withdraw", cache.consumeItemsAndReturnQuantity(sample("a"), 65) == 65 && mono.getAmountAt(0) == 99935);
                expect("catalogue_deposit", cache.addItemsAndReturnQuantity(sample("a"), 65) == 0 && mono.getAmountAt(0) == 100000);
                mono.compair.setFill(0);
                expect("no_air_hidden", amount(sample("a")) == 0 && amount(sample("b")) == 64);
                expect("no_air_no_withdraw", cache.consumeItemsAndReturnQuantity(sample("a"), 1) == 0 && mono.getAmountAt(0) == 100000);
                mono.compair.setFill(4000);
                level.removeBlock(pos(1), false);
            }
            if (tickCount == 70) {
                expect("split_storage_hidden", amount(sample("a")) == 0);
                expect("split_no_withdraw", cache.consumeItemsAndReturnQuantity(sample("a"), 1) == 0 && mono.getAmountAt(0) == 100000);
                level.setBlockAndUpdate(pos(1), ModBlocks.PNEUMATIC_TUBE.get().defaultBlockState());
            }
            if (tickCount == 100) {
                PneumaticNode node = (PneumaticNode) UniNodespace.getNode(level, pos(2), PneumaticNode.PROVIDER);
                cache = new StackCache(node, pos(2));
                expect("rejoined_storage", amount(sample("a")) == 100000 && amount(sample("b")) == 64);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            expect("exception_" + ex.getClass().getSimpleName(), false);
        }
        if (ok && tickCount < 100) return false;
        if (cache != null) cache.dissolveCache();
        if (mono != null) mono.useUpItem(0, Long.MAX_VALUE);
        if (clutter != null) clutter.clearContent();
        for (int i = 0; i <= 3; i++) level.removeBlock(pos(i), false);
        TestChunks.release(level, forced);
        metric("checks", checks.size());
        finish(ok);
        return true;
    }
}
