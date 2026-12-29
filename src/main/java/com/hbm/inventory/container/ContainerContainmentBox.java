package com.hbm.inventory.container;

import com.hbm.blocks.generic.BlockStorageCrate;
import com.hbm.inventory.ItemBagInventory;
import com.hbm.items.tool.ItemContainmentBox;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

public class ContainerContainmentBox extends ContainerItemBag {
    public ContainerContainmentBox(int id, Inventory inventory, ItemStack bag, int inventorySlot) {
        super(ModContainers.CONTAINMENT_BOX.get(), id, inventory, bag, inventorySlot,
                new InventoryContainmentBox(bag), 5, 43, 104);
    }

    private static final class InventoryContainmentBox extends ItemBagInventory {
        private InventoryContainmentBox(ItemStack stack) {
            super(stack, ItemContainmentBox.SLOTS);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem().canFitInsideContainerItems()
                    && !(stack.getItem() instanceof BlockItem block && block.getBlock() instanceof BlockStorageCrate);
        }
    }

    // Vanilla merges into occupied slots before checking the container's one-item limit.
    @Override
    protected boolean moveItemStackTo(ItemStack stack, int start, int end, boolean reverse) {
        if (start != 0) return super.moveItemStackTo(stack, start, end, reverse);
        int before = stack.getCount();
        for (int i = start; i < end && !stack.isEmpty(); i++) {
            var slot = getSlot(i);
            if (!slot.hasItem() && slot.mayPlace(stack)) slot.set(stack.split(1));
        }
        return stack.getCount() < before;
    }

    public static void open(ServerPlayer player, InteractionHand hand, ItemStack bag) {
        int slot = heldSlot(player.getInventory(), hand);
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (id, inventory, ignored) -> new ContainerContainmentBox(id, inventory, bag, slot),
                bag.getHoverName()), data -> data.writeVarInt(slot));
    }
}
