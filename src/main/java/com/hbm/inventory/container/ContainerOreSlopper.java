package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.SlotCraftingOutput;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineOreSlopper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class ContainerOreSlopper extends AbstractContainerMenu {
    public final TileEntityMachineOreSlopper slopper;

    public ContainerOreSlopper(int id, Inventory player, TileEntityMachineOreSlopper te) {
        super(ModContainers.ORE_SLOPPER.get(), id);
        this.slopper = te;
        addSlot(new SlotItemHandler(te.inventory, 0, 8, 72));
        addSlot(new SlotItemHandler(te.inventory, 1, 26, 72));
        addSlot(new SlotItemHandler(te.inventory, 2, 71, 27));
        int[] xs = {134, 152, 134, 152, 134, 152};
        int[] ys = {18, 18, 36, 36, 54, 54};
        for (int i = 0; i < 6; i++) addSlot(new SlotCraftingOutput(player.player, te.inventory, i + 3, xs[i], ys[i]));
        addSlot(new UpgradeTooltipSlot(te.inventory, 9, 62, 72, te, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.ore_yield")));
        addSlot(new UpgradeTooltipSlot(te.inventory, 10, 80, 72, te, Map.of(UpgradeType.EFFECT, "hbm.upgrade_slot.effect.ore_yield")));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(player, col + row * 9 + 9, 8 + col * 18, 122 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 8 + col * 18, 180));
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem().copy();
        ItemStack moving = slot.getItem();
        if (index < 11) {
            if (!moveItemStackTo(moving, 11, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int target;
            if (moving.is(ModItems.BEDROCK_ORE_BASE.get())) target = 2;
            else if (moving.getItem() instanceof ItemMachineUpgrade) target = 9;
            else if (moving.getItem() instanceof IItemFluidIdentifier) target = 1;
            else if (moving.getItem() instanceof IBatteryItem) target = 0;
            else return ItemStack.EMPTY;
            if (!moveItemStackTo(moving, target, target == 9 ? 11 : target + 1, false)) return ItemStack.EMPTY;
        }
        if (moving.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override public boolean stillValid(@NotNull Player player) {
        return slopper.getBlockPos().distSqr(player.blockPosition()) <= 64;
    }
}
