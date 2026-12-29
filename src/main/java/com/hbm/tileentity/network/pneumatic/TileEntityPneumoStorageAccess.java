package com.hbm.tileentity.network.pneumatic;

import com.hbm.api.pneumatic.StackCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

public class TileEntityPneumoStorageAccess extends TileEntityPneumaticMachineBase {
    public TileEntityPneumoStorageAccess(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public List<StackCache.CacheSlot> snapshot(Player player) {
        StackCache cache = getCache();
        return cache != null && isUsableByPlayer(player) ? cache.snapshot() : List.of();
    }

    /** Перемещение только реального предмета с курсора меню; остаток остаётся у игрока. */
    public ItemStack deposit(Player player, ItemStack carried) {
        StackCache cache = getCache();
        if (cache == null || carried.isEmpty() || !isUsableByPlayer(player)) return carried;
        long left = cache.addItemsAndReturnQuantity(carried, carried.getCount());
        if (left == 0) return ItemStack.EMPTY;
        ItemStack result = carried.copy();
        result.setCount((int)left);
        return result;
    }

    /** Выдаём не больше одного нормального стака, только фактически снятое со склада. */
    public ItemStack withdraw(Player player, ItemStack sample, int requested) {
        StackCache cache = getCache();
        if (cache == null || sample.isEmpty() || requested <= 0 || !isUsableByPlayer(player)) return ItemStack.EMPTY;
        int limit = Math.min(requested, sample.getMaxStackSize());
        long removed = cache.consumeItemsAndReturnQuantity(sample, limit);
        if (removed <= 0) return ItemStack.EMPTY;
        ItemStack result = sample.copy();
        result.setCount((int)removed);
        return result;
    }
}
