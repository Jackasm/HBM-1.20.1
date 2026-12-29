package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Раскладка эталона: 17 слотов машины, затем инвентарь игрока. */
public class ContainerMachineAssemblyMachine extends AbstractContainerMenu {
    private final TileEntityMachineAssemblyMachine machine;

    public ContainerMachineAssemblyMachine(int id, Inventory player, TileEntityMachineAssemblyMachine machine) {
        super(ModContainers.ASSEMBLY_MACHINE.get(), id);
        this.machine = machine;
        addMachineSlot(0, 152, 81);
        addMachineSlot(1, 35, 126);
        addUpgradeSlot(2, 152, 108);
        addUpgradeSlot(3, 152, 126);
        for (int row = 0; row < 4; row++)
            for (int col = 0; col < 3; col++) addMachineSlot(4 + row * 3 + col, 8 + col * 18, 18 + row * 18);
        addMachineSlot(16, 98, 45);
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

    public TileEntityMachineAssemblyMachine getMachine() { return machine; }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index < 17) moved = moveItemStackTo(stack, 17, slots.size(), true);
        else if (stack.getItem() instanceof IBatteryItem) moved = moveItemStackTo(stack, 0, 1, false);
        else if (stack.getItem() instanceof ItemBlueprints) moved = moveItemStackTo(stack, 1, 2, false);
        else if (stack.getItem() instanceof ItemMachineUpgrade) moved = moveItemStackTo(stack, 2, 4, false);
        else {
            var recipe = machine.getRecipe();
            moved = recipe == null ? moveItemStackTo(stack, 4, 16, false)
                    : moveRecipeInputs(stack, recipe, 4, 12, true);
            if (!stack.isEmpty()) moved |= moveRecipeInputs(stack, recipe, 4, 12, false);
            if (!moved && recipe != null && recipe.autoSwitchGroup != null) {
                var group = com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.autoSwitchGroups.get(recipe.autoSwitchGroup);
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
