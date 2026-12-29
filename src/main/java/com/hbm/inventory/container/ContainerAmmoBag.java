package com.hbm.inventory.container;

import com.hbm.items.tool.ItemAmmoBag.InventoryAmmoBag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

public class ContainerAmmoBag extends ContainerItemBag {
    public ContainerAmmoBag(int id, Inventory inventory, ItemStack bag, int inventorySlot) {
        super(ModContainers.AMMO_BAG.get(), id, inventory, bag, inventorySlot,
                new InventoryAmmoBag(bag), 4, 53, 82);
    }

    public static void open(ServerPlayer player, InteractionHand hand, ItemStack bag) {
        int slot = heldSlot(player.getInventory(), hand);
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (id, inventory, ignored) -> new ContainerAmmoBag(id, inventory, bag, slot),
                Component.translatable("container.ammoBag")), data -> data.writeVarInt(slot));
    }
}
