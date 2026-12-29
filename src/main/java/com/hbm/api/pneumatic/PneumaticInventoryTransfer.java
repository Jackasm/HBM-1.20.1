package com.hbm.api.pneumatic;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import java.util.function.Consumer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/** Передача между ванильными инвентарями на серверном потоке. */
public final class PneumaticInventoryTransfer {
    private PneumaticInventoryTransfer() {}

    public enum SendOrder { FIRST, LAST, RANDOM }

    private static List<Integer> slots(Container inventory, Direction side) {
        List<Integer> result = new ArrayList<>();
        if (inventory instanceof WorldlyContainer sided) {
            for (int slot : sided.getSlotsForFace(side)) {
                if (slot >= 0 && slot < inventory.getContainerSize() && !result.contains(slot)) result.add(slot);
            }
        } else {
            for (int i = 0; i < inventory.getContainerSize(); i++) result.add(i);
        }
        return result;
    }

    /** Передача через sided capability: сначала симуляция, затем извлечение и вставка.
     * Непринятый остаток возвращается в источник или передаётся обработчику восстановления. */
    public static int move(IItemHandler source, Predicate<ItemStack> sourceFilter,
                           IItemHandler target, Predicate<ItemStack> targetFilter,
                           SendOrder order, int itemCap, Consumer<ItemStack> recover) {
        if (source == target || itemCap <= 0) return 0;
        List<Integer> from = new ArrayList<>();
        for (int i = 0; i < source.getSlots(); i++) from.add(i);
        if (order == SendOrder.LAST) Collections.reverse(from);
        if (order == SendOrder.RANDOM) Collections.shuffle(from);
        int mass = PneumaticTransport.ITEMS_PER_TRANSFER;
        int moved = 0;
        for (int slot : from) {
            if (mass <= 0 || moved >= itemCap) break;
            ItemStack sample = source.extractItem(slot, Math.min(64, itemCap - moved), true);
            if (sample.isEmpty() || !sourceFilter.test(sample) || !targetFilter.test(sample)) continue;
            int unitMass = Math.max(1, Math.min(64, 64 / Math.max(1, sample.getMaxStackSize())));
            sample.setCount(Math.min(sample.getCount(), mass / unitMass));
            if (sample.isEmpty()) continue;
            ItemStack simulated = ItemHandlerHelper.insertItemStacked(target, sample.copy(), true);
            int accepted = sample.getCount() - simulated.getCount();
            if (accepted <= 0) continue;
            ItemStack extracted = source.extractItem(slot, accepted, false);
            if (extracted.isEmpty()) continue;
            int extractedCount = extracted.getCount();
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(target, extracted, false);
            int delivered = extractedCount - remainder.getCount();
            moved += delivered;
            mass -= delivered * unitMass;
            if (!remainder.isEmpty()) {
                remainder = source.insertItem(slot, remainder, false);
                if (!remainder.isEmpty()) remainder = ItemHandlerHelper.insertItemStacked(source, remainder, false);
                if (!remainder.isEmpty()) recover.accept(remainder);
            }
        }
        return moved;
    }

    /** Возвращает фактическое число перемещённых предметов. Лимит массы общий для всей операции. */
    public static int move(Container source, Direction sourceSide, Predicate<ItemStack> sourceFilter,
                           Container target, Direction targetSide, Predicate<ItemStack> targetFilter,
                           SendOrder order, int itemCap) {
        if (source == target || itemCap <= 0) return 0;
        List<Integer> from = slots(source, sourceSide);
        List<Integer> to = slots(target, targetSide);
        if (order == SendOrder.LAST) Collections.reverse(from);
        if (order == SendOrder.RANDOM) Collections.shuffle(from);
        int mass = PneumaticTransport.ITEMS_PER_TRANSFER;
        int moved = 0;
        for (int sourceSlot : from) {
            if (mass <= 0 || moved >= itemCap) break;
            ItemStack stack = source.getItem(sourceSlot);
            if (stack.isEmpty() || !sourceFilter.test(stack) || !targetFilter.test(stack)) continue;
            if (source instanceof WorldlyContainer sided && !sided.canTakeItemThroughFace(sourceSlot, stack, sourceSide)) continue;
            int unitMass = Math.max(1, Math.min(64, 64 / Math.max(1, stack.getMaxStackSize())));
            // Сначала неполные стаки, затем пустые слоты.
            for (int pass = 0; pass < 2; pass++) {
                for (int targetSlot : to) {
                    if (mass < unitMass || moved >= itemCap || stack.isEmpty()) break;
                    ItemStack existing = target.getItem(targetSlot);
                    if (pass == 0 ? existing.isEmpty() : !existing.isEmpty()) continue;
                    if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(stack, existing)) continue;
                    int room = Math.min(target.getMaxStackSize(), stack.getMaxStackSize()) - existing.getCount();
                    int count = Math.min(Math.min(room, stack.getCount()), Math.min(mass / unitMass, itemCap - moved));
                    if (count <= 0) continue;
                    ItemStack proposed = stack.copy();
                    proposed.setCount(existing.getCount() + count);
                    if (!target.canPlaceItem(targetSlot, proposed)) continue;
                    if (target instanceof WorldlyContainer sided && !sided.canPlaceItemThroughFace(targetSlot, proposed, targetSide)) continue;
                    ItemStack remaining = stack.copy();
                    remaining.shrink(count);
                    source.setItem(sourceSlot, remaining.isEmpty() ? ItemStack.EMPTY : remaining);
                    target.setItem(targetSlot, proposed);
                    stack = source.getItem(sourceSlot);
                    mass -= count * unitMass;
                    moved += count;
                }
            }
        }
        if (moved > 0) {
            source.setChanged();
            target.setChanged();
        }
        return moved;
    }
}
