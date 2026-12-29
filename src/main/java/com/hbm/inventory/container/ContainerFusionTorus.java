package com.hbm.inventory.container;

import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerFusionTorus extends AbstractContainerMenu {
    private final TileEntityFusionTorus torus;

    public ContainerFusionTorus(int id, Inventory player, TileEntityFusionTorus torus) {
        super(ModContainers.FUSION_TORUS.get(), id);
        this.torus = torus;
        addSlot(new SlotItemHandler(torus.getInventory(), 0, 8, 82));
        addSlot(new SlotItemHandler(torus.getInventory(), 1, 71, 81));
        addSlot(new SlotItemHandler(torus.getInventory(), 2, 130, 36));
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++)
                addSlot(new Slot(player, x + y * 9 + 9, 35 + x * 18, 162 + y * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(player, x, 35 + x * 18, 220));
    }

    public TileEntityFusionTorus getMachine() { return torus; }
    @Override public boolean stillValid(Player player) { return torus.isUsableByPlayer(player); }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (player.level().isClientSide || !stillValid(player)) return false;
        var recipes = FusionRecipes.INSTANCE.recipeOrderedList;
        if (id == 0) return torus.selectRecipe("");
        return id > 0 && id <= recipes.size() && torus.selectRecipe(recipes.get(id - 1).getInternalName());
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 3) {
            if (!moveItemStackTo(stack, 3, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 2, false)) return ItemStack.EMPTY;
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }
}
