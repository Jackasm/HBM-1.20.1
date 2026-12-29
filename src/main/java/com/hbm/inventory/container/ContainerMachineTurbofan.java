package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineTurbofan;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class ContainerMachineTurbofan extends AbstractContainerMenu {
    private final BlockPos pos;
    public final TileEntityMachineTurbofan tile;

    public ContainerMachineTurbofan(int id, Inventory inv, BlockPos pos) {
        super(ModContainers.MACHINE_TURBOFAN.get(), id);
        this.pos = pos;
        tile = (TileEntityMachineTurbofan) inv.player.level().getBlockEntity(pos);
        var handler = tile.getItemHandler();
        addSlot(new SlotItemHandler(handler, 0, 17, 17));
        addSlot(new SlotItemHandler(handler, 1, 17, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        addSlot(new UpgradeTooltipSlot(handler, 2, 98, 71, tile, Map.of(UpgradeType.AFTERBURN, "hbm.upgrade_slot.effect.turbofan_afterburn"),
                Component.translatable("hbm.upgrade_slot.special.flame_pony", ModItems.FLAME_PONY.get().getDescription())));
        addSlot(new SlotItemHandler(handler, 3, 143, 71));
        addSlot(new SlotItemHandler(handler, 4, 44, 71));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 121 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 179));
        addDataSlot(new DataSlot() {
            @Override public int get() { return tile.afterburner; }
            @Override public void set(int value) { tile.afterburner = value; }
        });
    }

    public BlockPos getPos() { return pos; }

    @Override public boolean stillValid(@NotNull Player player) {
        return player.level().getBlockEntity(pos) == tile && !tile.isRemoved()
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 256;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < 5) {
            if (!moveItemStackTo(stack, 5, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int target = stack.getItem() instanceof IBatteryItem ? 3
                    : stack.getItem() instanceof IItemFluidIdentifier ? 4
                    : stack.getItem() instanceof ItemMachineUpgrade || stack.is(ModItems.FLAME_PONY.get()) ? 2 : 0;
            if (!slots.get(target).mayPlace(stack) || !moveItemStackTo(stack, target, target + 1, false))
                return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }
}
