package com.hbm.items.tool;

import com.hbm.inventory.ItemBagInventory;
import com.hbm.inventory.container.ContainerAmmoBag;
import com.hbm.items.ModItems;
import com.hbm.items.ammo.ItemAmmo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ItemAmmoBag extends Item {
    public ItemAmmoBag() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ContainerAmmoBag.open(serverPlayer, hand, bag);
        }
        return InteractionResultHolder.sidedSuccess(bag, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(@NotNull ItemStack stack) {
        return this != ModItems.AMMO_BAG_INFINITE.get() && getBarWidth(stack) > 0;
    }

    @Override
    public int getBarWidth(@NotNull ItemStack stack) {
        var inventory = new InventoryAmmoBag(stack);
        int capacity = 0;
        int bullets = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack slot = inventory.getItem(i);
            capacity += slot.isEmpty() ? 64 : slot.getMaxStackSize();
            bullets += slot.getCount();
        }
        return bullets >= capacity ? 0 : Math.max(1, Math.round(13 * (1F - (float) bullets / capacity)));
    }

    @Override public int getBarColor(@NotNull ItemStack stack) { return 0x00FF00; }

    public static class InventoryAmmoBag extends ItemBagInventory {
        public InventoryAmmoBag(ItemStack bag) { super(bag, 8); }

        @Override
        public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
            return stack.getItem() instanceof ItemAmmo && !stack.hasTag();
        }
    }
}
