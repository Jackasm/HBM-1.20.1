package com.hbm.inventory.container;

import com.hbm.tileentity.machine.TileEntityMachineCombustionEngine;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemPistons;
import com.hbm.api.energy.IBatteryItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerCombustionEngine extends AbstractContainerMenu {
    private final TileEntityMachineCombustionEngine engine;
    public ContainerCombustionEngine(int id, Inventory player, TileEntityMachineCombustionEngine engine) {
        super(ModContainers.MACHINE_COMBUSTION_ENGINE.get(), id);
        this.engine = engine;
        var handler = engine.getItemHandler();
        if (!player.player.level().isClientSide) engine.playersUsing++;
        addSlot(new SlotItemHandler(handler, 0, 17, 17));
        addSlot(new SlotItemHandler(handler, 1, 17, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(handler, 2, 88, 71));
        addSlot(new SlotItemHandler(handler, 3, 143, 71));
        addSlot(new SlotItemHandler(handler, 4, 35, 71));
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 121 + i * 18));
        for (int j = 0; j < 9; j++) addSlot(new Slot(player, j, 8 + j * 18, 179));
    }
    public TileEntityMachineCombustionEngine getEngine() { return engine; }
    @Override public boolean stillValid(@NotNull Player player) { return engine.isUsableByPlayer(player); }
    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        boolean moved;
        if (index < 5) moved = moveItemStackTo(stack, 5, slots.size(), true);
        else if (stack.getItem() instanceof IItemFluidIdentifier) moved = moveItemStackTo(stack, 4, 5, false);
        else if (stack.getItem() instanceof IBatteryItem) moved = moveItemStackTo(stack, 3, 4, false);
        else if (stack.getItem() instanceof ItemPistons) moved = moveItemStackTo(stack, 2, 3, false);
        else moved = moveItemStackTo(stack, 0, 1, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
    @Override public void removed(@NotNull Player player) {
        super.removed(player);
        if (!player.level().isClientSide) engine.playersUsing = Math.max(0, engine.playersUsing - 1);
    }
}
