package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class ContainerMachineCyclotron extends AbstractContainerMenu {
    private final TileEntityMachineCyclotron machine;

    public ContainerMachineCyclotron(int id, Inventory playerInventory, TileEntityMachineCyclotron machine) {
        super(ModContainers.MACHINE_CYCLOTRON.get(), id);
        this.machine = machine;
        IItemHandler handler = machine.getInventory();
        for (int i = 0; i < 3; i++)
            addSlot(new SlotItemHandler(handler, i, 11, 18 + i * 18));
        for (int i = 0; i < 3; i++)
            addSlot(new SlotItemHandler(handler, i + 3, 101, 18 + i * 18));
        for (int i = 0; i < 3; i++)
            addSlot(new SlotItemHandler(handler, i + 6, 131, 18 + i * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
            });
        addSlot(new SlotItemHandler(handler, 9, 168, 83));
        addSlot(new UpgradeTooltipSlot(handler, 10, 60, 81, machine, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.coolant")));
        addSlot(new UpgradeTooltipSlot(handler, 11, 78, 81, machine, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.coolant")));
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++)
                addSlot(new Slot(playerInventory, x + y * 9 + 9, 15 + x * 18, 133 + y * 18));
        for (int x = 0; x < 9; x++)
            addSlot(new Slot(playerInventory, x, 15 + x * 18, 191));
    }

    public TileEntityMachineCyclotron getMachine() { return machine; }

    @Override public boolean stillValid(@NotNull Player player) {
        return machine.canPlayerAccessInventory(player);
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack original = source.copy();
        if (index < 12) {
            if (!moveItemStackTo(source, 12, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            boolean moved;
            if (source.getItem() instanceof IBatteryItem)
                moved = moveItemStackTo(source, 9, 10, false);
            else if (source.getItem() instanceof ItemMachineUpgrade)
                moved = moveItemStackTo(source, 10, 12, false);
            else if (TileEntityMachineCyclotron.isCyclotronParticle(source))
                moved = moveItemStackTo(source, 0, 3, false);
            else
                moved = moveItemStackTo(source, 3, 6, false);
            if (!moved) return ItemStack.EMPTY;
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
