package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class ContainerMachineGasFlare extends AbstractContainerMenu {
    private final TileEntityMachineGasFlare flare;
    public ContainerMachineGasFlare(int id, Inventory player, TileEntityMachineGasFlare flare) {
        super(ModContainers.MACHINE_FLARE.get(), id);
        this.flare = flare;
        var handler = flare.getItemHandler();
        addSlot(new SlotItemHandler(handler, 0, 143, 71));
        addSlot(new SlotItemHandler(handler, 1, 17, 17));
        addSlot(new SlotItemHandler(handler, 2, 17, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(handler, 3, 35, 71));
        addSlot(new UpgradeTooltipSlot(handler, 4, 80, 71, flare, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.gas_energy")));
        addSlot(new UpgradeTooltipSlot(handler, 5, 98, 71, flare, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.gas_energy")));
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlot(new Slot(player, j + i * 9 + 9, 8 + j * 18, 121 + i * 18));
        for (int j = 0; j < 9; j++) addSlot(new Slot(player, j, 8 + j * 18, 179));
    }
    public TileEntityMachineGasFlare getFlare() { return flare; }
    @Override public boolean stillValid(@NotNull Player player) { return flare.isUsableByPlayer(player); }
    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        boolean moved;
        if (index < 6) moved = moveItemStackTo(stack, 6, slots.size(), true);
        else if (stack.getItem() instanceof IItemFluidIdentifier) moved = moveItemStackTo(stack, 3, 4, false);
        else if (stack.getItem() instanceof IBatteryItem) moved = moveItemStackTo(stack, 0, 1, false);
        else if (stack.getItem() instanceof ItemMachineUpgrade) moved = moveItemStackTo(stack, 4, 6, false);
        else moved = moveItemStackTo(stack, 1, 2, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
