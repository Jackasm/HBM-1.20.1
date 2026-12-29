package com.hbm.inventory;

import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.IUpgradeInfoProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SlotUpgrade extends UpgradeTooltipSlot {

    public SlotUpgrade(IItemHandler itemHandler, int index, int xPosition, int yPosition, IUpgradeInfoProvider machine) {
        super(itemHandler, index, xPosition, yPosition, machine);
    }

    public SlotUpgrade(IItemHandler itemHandler, int index, int xPosition, int yPosition, IUpgradeInfoProvider machine,
                       Map<UpgradeType, String> effects) {
        super(itemHandler, index, xPosition, yPosition, machine, effects);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemMachineUpgrade
                && !stack.is(ModItems.UPGRADE_STORAGE.get());
    }
}