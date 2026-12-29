package com.hbm.inventory.container;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.tileentity.network.TileEntityCraneExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * The first nine slots are ghost filter positions, represented on the screen
 * rather than server-owned inventory slots. Two upgrade slots are real.
 */
public class ContainerCraneExtractor extends AbstractContainerMenu {
    private final TileEntityCraneExtractor extractor;

    public ContainerCraneExtractor(int id, Inventory inv, TileEntityCraneExtractor extractor) {
        super(ModContainers.CRANE_EXTRACTOR.get(), id);
        this.extractor = extractor;
        addDataSlot(new net.minecraft.world.inventory.DataSlot() {
            @Override public int get() { return extractor.maxEject() ? 1 : 0; }
            @Override public void set(int value) { extractor.setClientMaxEject(value != 0); }
        });

        // Original slot 18: stack upgrade (upper); slot 19: ejector (lower).
        addSlot(new UpgradeTooltipSlot(extractor.upgrades(), 1, 152, 23, Component.translatable("hbm.upgrade_slot.special.crane_stack")));
        addSlot(new UpgradeTooltipSlot(extractor.upgrades(), 0, 152, 47, Component.translatable("hbm.upgrade_slot.special.crane_ejector")));

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 3; col++)
                addSlot(new SlotItemHandler(extractor.buffer(), col + row * 3, 8 + col * 18, 17 + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 26 + col * 18, 103 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 26 + col * 18, 161));
    }

    public TileEntityCraneExtractor getExtractor() { return extractor; }

    @Override public boolean stillValid(@NotNull Player player) {
        return extractor.getLevel() != null && extractor.getLevel().getBlockEntity(extractor.getBlockPos()) == extractor
                && player.distanceToSqr(extractor.getBlockPos().getX() + 0.5,
                extractor.getBlockPos().getY() + 0.5, extractor.getBlockPos().getZ() + 0.5) <= 64;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        // Layout: 0-1 upgrades, 2-10 buffer, 11-46 player inventory.
        if (index < 11) {
            if (!moveItemStackTo(stack, 11, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int upgradeSlot = extractor.upgrades().isItemValid(1, stack) ? 0 :
                    extractor.upgrades().isItemValid(0, stack) ? 1 : -1;
            if (upgradeSlot >= 0 && moveItemStackTo(stack, upgradeSlot, upgradeSlot + 1, false)) {
                // Inserted into its dedicated upgrade slot.
            } else if (!moveItemStackTo(stack, 2, 11, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
