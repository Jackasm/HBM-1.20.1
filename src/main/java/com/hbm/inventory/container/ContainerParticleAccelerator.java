package com.hbm.inventory.container;

import com.hbm.blocks.machine.albion.BlockParticleAccelerator;
import com.hbm.tileentity.machine.albion.TileEntityCooledBase;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ContainerParticleAccelerator extends AbstractContainerMenu {
    private final TileEntityCooledBase machine;
    private final BlockParticleAccelerator.Module module;
    private final int machineSlots;

    public ContainerParticleAccelerator(int id, Inventory player, TileEntityCooledBase machine) {
        super(ModContainers.PARTICLE_ACCELERATOR.get(), id);
        this.machine = machine;
        this.module = ((BlockParticleAccelerator) machine.getBlockState().getBlock()).getModule();
        switch (module) {
            case SOURCE -> {
                addMachineSlot(0, 8, 72); addMachineSlot(1, 62, 16);
                addMachineSlot(2, 80, 16); addMachineSlot(3, 62, 43); addMachineSlot(4, 80, 43);
            }
            case DETECTOR -> {
                addMachineSlot(0, 8, 72); addMachineSlot(1, 62, 18);
                addMachineSlot(2, 80, 18); addMachineSlot(3, 62, 45); addMachineSlot(4, 80, 45);
            }
            case RFC -> addMachineSlot(0, 53, 72);
            case QUADRUPOLE -> { addMachineSlot(0, 26, 72); addMachineSlot(1, 71, 36); }
            case DIPOLE -> { addMachineSlot(0, 8, 72); addMachineSlot(1, 89, 26); }
            default -> throw new IllegalArgumentException("Beamline does not have a menu");
        }
        machineSlots = slots.size();
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++)
                addSlot(new Slot(player, x + y * 9 + 9, 8 + x * 18, 122 + y * 18));
        for (int x = 0; x < 9; x++)
            addSlot(new Slot(player, x, 8 + x * 18, 180));
    }

    private void addMachineSlot(int index, int x, int y) {
        addSlot(new SlotItemHandler(machine.getInventory(), index, x, y) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) {
                return index < 3 && super.mayPlace(stack);
            }
        });
    }

    public TileEntityCooledBase getMachine() { return machine; }
    public BlockParticleAccelerator.Module getModule() { return module; }
    @Override public boolean stillValid(@NotNull Player player) { return machine.isUsableByPlayer(player); }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, Math.min(3, machineSlots), false)) return ItemStack.EMPTY;
        }
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (!stillValid(player) || player.level().isClientSide) return false;
        if (machine instanceof com.hbm.tileentity.machine.albion.TileEntityPASource source && id == 0) {
            source.cancelOperation();
            return true;
        }
        if (machine instanceof com.hbm.tileentity.machine.albion.TileEntityPADipole dipole && id >= 1 && id <= 3) {
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putBoolean(switch (id) { case 1 -> "lower"; case 2 -> "upper"; default -> "redstone"; }, true);
            dipole.applyControl(tag);
            return true;
        }
        return false;
    }
}
