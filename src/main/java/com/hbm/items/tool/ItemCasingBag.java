package com.hbm.items.tool;

import com.hbm.inventory.ItemBagInventory;
import com.hbm.inventory.container.ContainerCasingBag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ItemCasingBag extends Item {
    public ItemCasingBag() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ContainerCasingBag.open(serverPlayer, hand, bag);
        }
        return InteractionResultHolder.sidedSuccess(bag, level.isClientSide);
    }

    /** Adds fractional casing recovery and deposits each whole recovered stack. */
    public static boolean pushCasing(ItemStack bag, ItemStack casing, float amount) {
        if (bag.isEmpty() || casing.isEmpty() || !Float.isFinite(amount) || amount <= 0) return false;

        var tag = bag.getOrCreateTag();
        String key = casing.getDescriptionId() + "@" + casing.getDamageValue();
        float pending = tag.getFloat(key);
        boolean accepted = pending < 1;
        if (accepted) pending += amount;

        if (pending >= 1) {
            var inventory = new InventoryCasingBag(bag);
            int space = inventory.spaceFor(casing);
            while (pending >= 1 && space >= casing.getCount()) {
                inventory.addItem(casing);
                pending -= 1;
                space -= casing.getCount();
                accepted = true;
            }
        }

        if (accepted) {
            if (pending > 0) tag.putFloat(key, pending);
            else tag.remove(key);
        }
        return accepted;
    }

    public static class InventoryCasingBag extends ItemBagInventory {
        public InventoryCasingBag(ItemStack bag) { super(bag, 15); }

        private int spaceFor(ItemStack stack) {
            int space = 0;
            int maxStackSize = Math.min(getMaxStackSize(), stack.getMaxStackSize());
            for (int i = 0; i < getContainerSize(); i++) {
                ItemStack slot = getItem(i);
                if (slot.isEmpty() || ItemStack.isSameItemSameTags(slot, stack)) {
                    space += Math.max(0, maxStackSize - slot.getCount());
                }
            }
            return space;
        }

        @Override
        public boolean canPlaceItem(int slot, @NotNull ItemStack stack) { return false; }
    }
}
