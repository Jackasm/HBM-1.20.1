package com.hbm.inventory.container;

import com.hbm.items.tool.ItemCasingBag.InventoryCasingBag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

public class ContainerCasingBag extends ContainerItemBag {
    public ContainerCasingBag(int id, Inventory inventory, ItemStack bag, int inventorySlot) {
        super(ModContainers.CASING_BAG.get(), id, inventory, bag, inventorySlot,
                new InventoryCasingBag(bag), 5, 44, 100);
    }

    public static void open(ServerPlayer player, InteractionHand hand, ItemStack bag) {
        int slot = heldSlot(player.getInventory(), hand);
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (id, inventory, ignored) -> new ContainerCasingBag(id, inventory, bag, slot),
                Component.translatable("container.casingBag")), data -> data.writeVarInt(slot));
    }
}
