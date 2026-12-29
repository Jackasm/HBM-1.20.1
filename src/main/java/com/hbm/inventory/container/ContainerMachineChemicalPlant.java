package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Раскладка эталона: 22 слота машины, затем инвентарь игрока. */
public class ContainerMachineChemicalPlant extends AbstractContainerMenu {
    private final TileEntityMachineChemicalPlant machine;

    public ContainerMachineChemicalPlant(int id, Inventory player, TileEntityMachineChemicalPlant machine) {
        super(ModContainers.CHEMICAL_PLANT.get(), id);
        this.machine = machine;
        addMachineSlot(0, 152, 81);
        addMachineSlot(1, 35, 126);
        addUpgradeSlot(2, 152, 108);
        addUpgradeSlot(3, 152, 126);
        for (int i = 0; i < 3; i++) addMachineSlot(4 + i, 8 + i * 18, 99);
        for (int i = 0; i < 3; i++) addMachineSlot(7 + i, 80 + i * 18, 99);
        for (int i = 0; i < 3; i++) addMachineSlot(10 + i, 8 + i * 18, 54);
        for (int i = 0; i < 3; i++) addMachineSlot(13 + i, 8 + i * 18, 72);
        for (int i = 0; i < 3; i++) addMachineSlot(16 + i, 80 + i * 18, 54);
        for (int i = 0; i < 3; i++) addMachineSlot(19 + i, 80 + i * 18, 72);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(player, 9 + row * 9 + col, 8 + col * 18, 174 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 8 + col * 18, 232));
    }

    private void addUpgradeSlot(int index, int x, int y) {
        addSlot(new UpgradeTooltipSlot(machine.getItemHandler(), index, x, y, machine));
    }

    private void addMachineSlot(int index, int x, int y) {
        addSlot(new SlotItemHandler(machine.getItemHandler(), index, x, y));
    }

    public TileEntityMachineChemicalPlant getMachine() { return machine; }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index < 22) moved = moveItemStackTo(stack, 22, slots.size(), true);
        else if (stack.getItem() instanceof IBatteryItem) moved = moveItemStackTo(stack, 0, 1, false);
        else if (stack.getItem() instanceof ItemBlueprints) moved = moveItemStackTo(stack, 1, 2, false);
        else if (stack.getItem() instanceof ItemMachineUpgrade) moved = moveItemStackTo(stack, 2, 4, false);
        else {
            var recipe = machine.getRecipe();
            moved = recipe == null ? moveItemStackTo(stack, 4, 7, false)
                    : moveRecipeInputs(stack, recipe, 4, 3, true);
            if (!stack.isEmpty()) moved |= moveRecipeInputs(stack, recipe, 4, 3, false);
            if (!moved && recipe != null && recipe.autoSwitchGroup != null) {
                var group = com.hbm.inventory.recipes.ChemicalPlantRecipes.INSTANCE.autoSwitchGroups.get(recipe.autoSwitchGroup);
                if (group != null) for (var next : group) {
                    if (next.inputItem != null && next.inputItem.length > 0 && next.inputItem[0].matchesRecipe(stack, true)) {
                        moved = moveItemStackTo(stack, 4, 5, false);
                        if (moved) break;
                    }
                }
            }
        }
        if (!moved || stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }

    // Сначала закрываем потребность каждого подходящего слота, затем пополняем запас.
    private boolean moveRecipeInputs(ItemStack stack, com.hbm.inventory.recipes.loader.GenericRecipe recipe,
                                     int start, int count, boolean requiredOnly) {
        if (recipe == null || recipe.inputItem == null) return false;
        boolean moved = false;
        for (int i = 0; i < Math.min(count, recipe.inputItem.length) && !stack.isEmpty(); i++) {
            var ingredient = recipe.inputItem[i];
            if (!ingredient.matchesRecipe(stack, true)) continue;
            Slot target = getSlot(start + i);
            if (!target.mayPlace(stack)) continue;
            int limit = requiredOnly ? ingredient.getStackSize() - target.getItem().getCount() : stack.getCount();
            if (limit <= 0) continue;
            ItemStack portion = stack.copy();
            portion.setCount(Math.min(limit, stack.getCount()));
            int initial = portion.getCount();
            if (moveItemStackTo(portion, start + i, start + i + 1, false)) {
                stack.shrink(initial - portion.getCount());
                moved = true;
            }
        }
        return moved;
    }

    @Override public boolean stillValid(@NotNull Player player) { return machine.isUsableByPlayer(player); }
}
