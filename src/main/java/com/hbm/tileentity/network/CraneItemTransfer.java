package com.hbm.tileentity.network;

import com.hbm.blocks.machine.FurnaceCombination;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.Optional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Shared inventory transport for cranes. Uses sided Forge item handlers,
 * simulation before extraction and an exact remainder to avoid item loss.
 *
 * The caller must provide the source and destination positions and the faces
 * through which the respective inventories are accessed.
 */
public final class CraneItemTransfer {
    private CraneItemTransfer() {}

    static Optional<IItemHandler> findInventory(Level level, BlockPos pos, Direction face) {
        if (!level.hasChunkAt(pos)) return Optional.empty();
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile == null && level.getBlockState(pos).getBlock() instanceof FurnaceCombination oven) {
            // У коксовой печи внешние заглушки могут не иметь блок-сущности.
            BlockPos core = oven.findCore(level, pos);
            if (core != null && level.hasChunkAt(core)) tile = level.getBlockEntity(core);
        }
        return tile == null ? Optional.empty() : tile.getCapability(ForgeCapabilities.ITEM_HANDLER, face).resolve();
    }

    public static int move(Level level, BlockPos source, Direction sourceFace,
                           BlockPos destination, Direction destinationFace, int limit) {
        if (level.isClientSide || limit <= 0 || source.equals(destination)
                || !level.hasChunkAt(source) || !level.hasChunkAt(destination)) return 0;
        BlockEntity fromTile = level.getBlockEntity(source);
        BlockEntity toTile = level.getBlockEntity(destination);
        if (fromTile == null || toTile == null) return 0;
        var sourceCap = fromTile.getCapability(ForgeCapabilities.ITEM_HANDLER, sourceFace).resolve();
        var destinationCap = toTile.getCapability(ForgeCapabilities.ITEM_HANDLER, destinationFace).resolve();
        if (sourceCap.isEmpty() || destinationCap.isEmpty()) return 0;
        return move(sourceCap.get(), destinationCap.get(), limit,
                leftover -> Block.popResource(level, source, leftover));
    }

    /** Filtered transfer for extractor and other cranes with ghost patterns. */
    public static int move(Level level, BlockPos source, Direction sourceFace,
                           BlockPos destination, Direction destinationFace, int limit,
                           Predicate<ItemStack> filter) {
        if (level.isClientSide || limit <= 0 || source.equals(destination)
                || !level.hasChunkAt(source) || !level.hasChunkAt(destination)) return 0;
        BlockEntity from = level.getBlockEntity(source);
        BlockEntity to = level.getBlockEntity(destination);
        if (from == null || to == null) return 0;
        var sourceCap = from.getCapability(ForgeCapabilities.ITEM_HANDLER, sourceFace).resolve();
        var targetCap = to.getCapability(ForgeCapabilities.ITEM_HANDLER, destinationFace).resolve();
        if (sourceCap.isEmpty() || targetCap.isEmpty()) return 0;
        return move(sourceCap.get(), targetCap.get(), limit,
                leftover -> Block.popResource(level, source, leftover), filter);
    }

    /**
     * Moves at most {@code limit} items. Never extracts more than the
     * destination first accepts in simulation.
     */
    public static int move(IItemHandler source, IItemHandler destination, int limit) {
        return move(source, destination, limit, leftover -> {
            throw new IllegalStateException("Crane transfer needs world recovery for " + leftover);
        });
    }

    /** World-aware callers recover any unreturned stack as an item entity. */
    public static int move(IItemHandler source, IItemHandler destination, int limit,
                           Consumer<ItemStack> recover) {
        return move(source, destination, limit, recover, stack -> true);
    }

    public static int move(IItemHandler source, IItemHandler destination, int limit,
                           Consumer<ItemStack> recover, Predicate<ItemStack> filter) {
        if (source == destination || limit <= 0) return 0;
        int moved = 0;
        for (int slot = 0; slot < source.getSlots() && moved < limit; slot++) {
            ItemStack available = source.extractItem(slot, limit - moved, true);
            if (available.isEmpty() || !filter.test(available)) continue;
            ItemStack simulatedRemainder = ItemHandlerHelper.insertItemStacked(destination, available.copy(), true);
            int accepted = available.getCount() - simulatedRemainder.getCount();
            if (accepted <= 0) continue;
            ItemStack extracted = source.extractItem(slot, accepted, false);
            if (extracted.isEmpty()) continue;
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(destination, extracted, false);
            moved += extracted.getCount() - remainder.getCount();
            if (!remainder.isEmpty()) {
                // A handler can change between simulation and insertion.
                // Restore unaccepted items to the source if possible; never silently discard.
                ItemStack unreturned = ItemHandlerHelper.insertItemStacked(source, remainder, false);
                if (!unreturned.isEmpty()) {
                    // Drop the remaining items into the world rather than losing them.
                    recover.accept(unreturned);
                }
            }
        }
        return moved;
    }
}
