package com.hbm.inventory.container;

import com.hbm.items.BobmazonOfferFactory;
import com.hbm.items.BobmazonOffer.Requirement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ContainerCatalog extends AbstractContainerMenu {
    private final ItemStack catalog;
    private final Player player;
    private final DataSlot accessMask = DataSlot.standalone();

    public ContainerCatalog(int windowId, Inventory inv) {
        super(ModContainers.CATALOG.get(), windowId);
        catalog = BobmazonOfferFactory.heldCatalog(inv.player).copy();
        player = inv.player;
        addDataSlot(accessMask);
        refreshAccess();
    }

    private void refreshAccess() {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        int mask = 0;
        for (Requirement requirement : Requirement.values()) {
            if (serverPlayer.isCreative() || requirement.fulfills(serverPlayer))
                mask |= 1 << requirement.ordinal();
        }
        accessMask.set(mask);
    }

    @Override
    public void broadcastChanges() {
        refreshAccess();
        super.broadcastChanges();
    }

    public boolean isUnlocked(Requirement requirement) {
        return requirement == Requirement.NONE || (accessMask.get() & (1 << requirement.ordinal())) != 0;
    }

    public ItemStack getCatalog() { return catalog.copy(); }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return BobmazonOfferFactory.getOffers(catalog) != null
                && ItemStack.isSameItemSameTags(catalog, BobmazonOfferFactory.heldCatalog(player));
    }
}
