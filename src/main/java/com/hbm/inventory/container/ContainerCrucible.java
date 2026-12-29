package com.hbm.inventory.container;

import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.CrucibleRecipes.CrucibleRecipe;
import com.hbm.tileentity.machine.TileEntityCrucible;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerCrucible extends AbstractContainerMenu {

    private final TileEntityCrucible crucible;
    private int selectedButton;

    public ContainerCrucible(int windowId, Inventory playerInv, TileEntityCrucible tile) {
        super(ModContainers.CRUCIBLE.get(), windowId);
        this.crucible = tile;

        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return playerInv.player.level().isClientSide
                        ? selectedButton : CrucibleRecipes.recipes.indexOf(crucible.getLoadedRecipe()) + 1;
            }

            @Override
            public void set(int value) {
                selectedButton = value;
            }
        });

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.addSlot(new SlotItemHandler(tile.getItemHandler(), j + i * 3, 107 + j * 18, 18 + i * 18) {
                    @Override
                    public boolean mayPlace(@NotNull ItemStack stack) {
                        return crucible.isItemSmeltable(stack);
                    }
                });
            }
        }

        // Player inventory
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 132 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInv, i, 8 + i * 18, 190));
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot.hasItem()) {
            ItemStack original = slot.getItem();
            stack = original.copy();

            int inputs = TileEntityCrucible.INPUT_SLOTS;
            if (index < inputs) {
                if (!this.moveItemStackTo(original, inputs, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!this.moveItemStackTo(original, 0, inputs, false)) {
                return ItemStack.EMPTY;
            }

            if (original.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return stack;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return crucible.isUsableByPlayer(player);
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int button) {
        if (button < 0 || !stillValid(player)) return false;
        CrucibleRecipe recipe = CrucibleRecipes.byIndex(button - 1);
        if (button != 0 && recipe == null) return false;
        crucible.selectRecipe(recipe);
        return true;
    }

    public CrucibleRecipe getSelectedRecipe() {
        return CrucibleRecipes.byIndex(selectedButton - 1);
    }

    public TileEntityCrucible getCrucible() {
        return crucible;
    }
}