package com.hbm.inventory.container;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.fluid.ItemFluidID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ContainerFluidIdentifier extends AbstractContainerMenu {
    private final InteractionHand hand;
    private final ItemStack identifier;
    private final int hotbarSlot;

    public ContainerFluidIdentifier(int windowId, Player player, InteractionHand hand) {
        super(ModContainers.FLUID_IDENTIFIER.get(), windowId);
        this.hand = hand;
        identifier = player.getItemInHand(hand);
        hotbarSlot = player.getInventory().selected;
    }

    public ItemStack getIdentifier() {
        return identifier;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return identifier.is(ModItems.FLUID_IDENTIFIER.get()) && player.getItemInHand(hand) == identifier
                && (hand == InteractionHand.OFF_HAND || player.getInventory().selected == hotbarSlot);
    }

    public boolean selectFluid(@NotNull Player player, int id) {
        if (player.level().isClientSide || !stillValid(player)) return false;
        var fluid = Fluids.fromID(id);
        if (Fluids.getID(fluid) != id) return false;
        ItemFluidID.setFluidType(identifier, fluid);
        player.getInventory().setChanged();
        return true;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }
}
