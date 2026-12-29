package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineChemicalFactory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Раскладка эталона: 32 слотов машины, затем инвентарь игрока. */
public class ContainerMachineChemicalFactory extends AbstractContainerMenu {
    private final TileEntityMachineChemicalFactory machine;

    public ContainerMachineChemicalFactory(int id, Inventory player, TileEntityMachineChemicalFactory machine) {
        super(ModContainers.CHEMICAL_FACTORY.get(), id);
        this.machine = machine;
        addMachineSlot(0, 224, 88);
        for (int i = 0; i < 3; i++) addUpgradeSlot(1 + i, 206, 125 + i * 18);
        for (int i = 0; i < 4; i++) {
            int y = 20 + i * 22, base = 4 + i * 7;
            addMachineSlot(base, 93, y);
            for (int col = 0; col < 3; col++)
                addMachineSlot(base + 1 + col, 10 + col * 16, y);
            for (int col = 0; col < 3; col++)
                addMachineSlot(base + 4 + col, 139 + col * 16, y);
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(player, 9 + row * 9 + col, 26 + col * 18, 134 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 26 + col * 18, 192));
    }

    private void addUpgradeSlot(int index, int x, int y) {
        addSlot(new UpgradeTooltipSlot(machine.getItemHandler(), index, x, y, machine));
    }

    private void addMachineSlot(int index, int x, int y) {
        addSlot(new SlotItemHandler(machine.getItemHandler(), index, x, y));
    }

    public TileEntityMachineChemicalFactory getMachine() { return machine; }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index < 32) moved = moveItemStackTo(stack, 32, slots.size(), true);
        else if (stack.getItem() instanceof IBatteryItem) moved = moveItemStackTo(stack, 0, 1, false);
        else if (stack.getItem() instanceof ItemMachineUpgrade) moved = moveItemStackTo(stack, 1, 4, false);
        else {
            moved = false;
            if (stack.getItem() instanceof ItemBlueprints) {
                for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                    int base = 4 + i * 7;
                    moved |= moveItemStackTo(stack, base, base + 1, false);
                }
            } else {
                for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
                    for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                        var recipe = machine.core.lines[i].getRecipe();
                        moved |= moveRecipeInputs(stack, recipe, 5 + i * 7, 3, pass == 0);
                    }
                }
                if (!moved) for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                    int start = 5 + i * 7;
                    var line = machine.core.lines[i];
                    if (line.acceptsIngredient(start, stack)) moved |= moveItemStackTo(stack, start, start + 1, false);
                }
                if (!moved) for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                    int start = 5 + i * 7;
                    if (machine.core.lines[i].getRecipe() == null)
                        moved |= moveItemStackTo(stack, start, start + 3, false);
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
