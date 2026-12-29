package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** Раскладка эталона: 60 слотов машины, затем инвентарь игрока. */
public class ContainerMachineAssemblyFactory extends AbstractContainerMenu {
    private final TileEntityMachineAssemblyFactory machine;

    public ContainerMachineAssemblyFactory(int id, Inventory player, TileEntityMachineAssemblyFactory machine) {
        super(ModContainers.ASSEMBLY_FACTORY.get(), id);
        this.machine = machine;
        addMachineSlot(0, 234, 112);
        for (int i = 0; i < 3; i++) addUpgradeSlot(1 + i, 214, 149 + i * 18);
        for (int i = 0; i < 4; i++) {
            int x = (i % 2) * 109, y = (i / 2) * 56, base = 4 + i * 14;
            addMachineSlot(base, 25 + x, 54 + y);
            for (int row = 0; row < 2; row++)
                for (int col = 0; col < 6; col++)
                    addMachineSlot(base + 1 + row * 6 + col, 7 + x + col * 16, 20 + y + row * 16);
            addMachineSlot(base + 13, 87 + x, 54 + y);
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(player, 9 + row * 9 + col, 33 + col * 18, 158 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 33 + col * 18, 216));
    }

    private void addUpgradeSlot(int index, int x, int y) {
        addSlot(new UpgradeTooltipSlot(machine.getItemHandler(), index, x, y, machine));
    }

    private void addMachineSlot(int index, int x, int y) {
        addSlot(new SlotItemHandler(machine.getItemHandler(), index, x, y));
    }

    public TileEntityMachineAssemblyFactory getMachine() { return machine; }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index < 60) moved = moveItemStackTo(stack, 60, slots.size(), true);
        else if (stack.getItem() instanceof IBatteryItem) moved = moveItemStackTo(stack, 0, 1, false);
        else if (stack.getItem() instanceof ItemMachineUpgrade) moved = moveItemStackTo(stack, 1, 4, false);
        else {
            moved = false;
            if (stack.getItem() instanceof ItemBlueprints) {
                for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                    int base = 4 + i * 14;
                    moved |= moveItemStackTo(stack, base, base + 1, false);
                }
            } else {
                for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
                    for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                        var recipe = machine.core.lines[i].getRecipe();
                        moved |= moveRecipeInputs(stack, recipe, 5 + i * 14, 12, pass == 0);
                    }
                }
                if (!moved) for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                    int start = 5 + i * 14;
                    var line = machine.core.lines[i];
                    if (line.acceptsIngredient(start, stack)) moved |= moveItemStackTo(stack, start, start + 1, false);
                }
                if (!moved) for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
                    int start = 5 + i * 14;
                    if (machine.core.lines[i].getRecipe() == null)
                        moved |= moveItemStackTo(stack, start, start + 12, false);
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
