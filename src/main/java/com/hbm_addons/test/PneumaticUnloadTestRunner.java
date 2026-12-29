package com.hbm_addons.test;

import com.hbm.api.pneumatic.*;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageMono;
import com.hbm.uninos.UniNodespace;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Real chunk eviction, not a direct invocation of the unload callback. */
public final class PneumaticUnloadTestRunner extends TestRunner {
    private static final BlockPos STORE = new BlockPos(16008, 120, 16008);
    private static final BlockPos ACCESS = STORE.east();
    private static final int TIMEOUT = 600;
    private static final long STOCK = 98765;
    private int phase, phaseTick;
    private boolean ok = true;
    private TileEntityPneumoStorageMono oldStorage;
    private PneumaticNode oldNode;
    private StackCache oldCache;

    public PneumaticUnloadTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    private void expect(String name, boolean value) { check(name, value); ok &= value; }
    private void force(boolean value) { level.setChunkForced(STORE.getX() >> 4, STORE.getZ() >> 4, value); }
    private boolean loaded() { return level.getChunkSource().getChunkNow(STORE.getX() >> 4, STORE.getZ() >> 4) != null; }
    private ItemStack sample() {
        ItemStack stack = new ItemStack(Items.IRON_INGOT);
        stack.getOrCreateTag().putString("pneumatic_test", "reload");
        return stack;
    }
    private TileEntityPneumoStorageMono store() {
        return (TileEntityPneumoStorageMono) level.getBlockEntity(STORE);
    }
    private PneumaticNode node() {
        return (PneumaticNode) UniNodespace.getNode(level, ACCESS, PneumaticNode.PROVIDER);
    }
    private long amount(StackCache cache) {
        return cache.snapshot().stream().filter(e -> ItemStack.isSameItemSameTags(e.displayStack(), sample()))
                .mapToLong(StackCache.CacheSlot::amount).sum();
    }

    @Override public boolean tick(MinecraftServer server) {
        tickCount++;
        try {
            if (tickCount == 1) force(true);
            if (phase == 0 && level.isPositionEntityTicking(STORE)) {
                level.removeBlock(STORE, false);
                level.removeBlock(ACCESS, false);
                level.setBlockAndUpdate(STORE, ModBlocks.PNEUMATIC_STORAGE_MONO.get().defaultBlockState());
                level.setBlockAndUpdate(ACCESS, ModBlocks.PNEUMATIC_STORAGE_ACCESS.get().defaultBlockState());
                expect("sample_configured", store().setType(0, sample()));
                expect("initial_stock", store().addItem(0, STOCK) == 0);
                store().compair.setFill(4000);
                phase = 1;
                phaseTick = tickCount;
            } else if (phase == 1 && tickCount - phaseTick >= 30) {
                oldStorage = store();
                oldNode = node();
                oldCache = new StackCache(oldNode, ACCESS);
                expect("initial_catalogue", amount(oldCache) == STOCK);
                force(false);
                phase = 2;
                phaseTick = tickCount;
            } else if (phase == 2 && !loaded() && oldStorage.isRemoved()) {
                expect("actual_chunk_evicted", true);
                expect("old_node_detached", node() == null && oldNode.isExpired());
                expect("old_cache_empty", amount(oldCache) == 0);
                expect("old_cache_no_withdraw", oldCache.consumeItemsAndReturnQuantity(sample(), 1) == 0);
                force(true);
                phase = 3;
                phaseTick = tickCount;
            } else if (phase == 3 && level.isPositionEntityTicking(STORE)) {
                phase = 4;
                phaseTick = tickCount;
            } else if (phase == 4 && tickCount - phaseTick >= 40) {
                var mono = store();
                expect("stock_persisted", mono.getAmountAt(0) == STOCK && ItemStack.isSameItemSameTags(sample(), mono.getSlotAt(0)));
                mono.compair.setFill(4000);
                PneumaticNode fresh = node();
                expect("fresh_node", fresh != null && fresh != oldNode && fresh.hasValidNet());
                var cache = new StackCache(fresh, ACCESS);
                expect("catalogue_after_reload", amount(cache) == STOCK);
                expect("old_cache_stays_empty", amount(oldCache) == 0);
                expect("withdraw_after_reload", cache.consumeItemsAndReturnQuantity(sample(), 1) == 1 && mono.getAmountAt(0) == STOCK - 1);
                cache.dissolveCache();
                phase = 5;
            }
            if (phase < 5 && tickCount - phaseTick > TIMEOUT) expect("phase_timeout_" + phase, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            expect("exception_" + ex.getClass().getSimpleName(), false);
        }
        if (ok && phase < 5) return false;
        if (oldCache != null) oldCache.dissolveCache();
        if (loaded()) {
            if (level.getBlockEntity(STORE) instanceof TileEntityPneumoStorageMono mono) mono.useUpItem(0, Long.MAX_VALUE);
            level.removeBlock(STORE, false);
            level.removeBlock(ACCESS, false);
        }
        force(false);
        metric("checks", checks.size());
        finish(ok);
        return true;
    }
}
