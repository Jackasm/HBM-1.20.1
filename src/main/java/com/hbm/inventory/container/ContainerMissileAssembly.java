package com.hbm.inventory.container;

import com.hbm.items.weapon.ItemCustomMissile;
import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.items.weapon.ItemCustomMissilePart.PartType;
import com.hbm.sound.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ContainerMissileAssembly extends AbstractContainerMenu {
    private static final PartType[] TYPES = {PartType.CHIP, PartType.WARHEAD, PartType.FUSELAGE, PartType.FINS, PartType.THRUSTER};
    public final Container table;

    public ContainerMissileAssembly(int id, Inventory inv, Container table) {
        super(ModContainers.MISSILE_ASSEMBLY.get(), id);
        this.table = table;
        for (int i = 0; i < 5; i++) {
            PartType type = TYPES[i];
            addSlot(new Slot(table, i, 8 + i * 18, 36) {
                @Override public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof ItemCustomMissilePart part && part.type == type;
                }
            });
        }
        addSlot(new Slot(table, 5, 152, 36) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, 8 + col * 18, 140 + row * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inv, i, 8 + i * 18, 198));
    }

    private ItemCustomMissilePart part(int i) {
        return table.getItem(i).getItem() instanceof ItemCustomMissilePart part && part.type == TYPES[i] ? part : null;
    }

    public boolean compatible(int i) {
        if (i == 3 && table.getItem(3).isEmpty()) return true;
        var part = part(i);
        if (part == null) return false;
        if (i == 0 || i == 2) return true;
        var body = part(2);
        if (body == null) return false;
        if (i == 1) {
            var motor = part(4);
            return motor != null && part.bottom == body.top && (float) part.attributes[2] <= (float) motor.attributes[2];
        }
        return part.top == body.bottom && (i == 3 || part.attributes[0] == body.attributes[0]);
    }

    public boolean canBuild() {
        for (int i = 0; i < 5; i++) if (!compatible(i)) return false;
        return table.getItem(5).isEmpty();
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (button != 0 || player.level().isClientSide || !stillValid(player) || !canBuild()) return false;
        var result = ItemCustomMissile.buildMissile(table.getItem(0), table.getItem(1), table.getItem(2),
                table.getItem(3).isEmpty() ? null : table.getItem(3), table.getItem(4));
        for (int i = 0; i < 5; i++) table.removeItem(i, 1);
        table.setItem(5, result);
        player.level().playSound(null, player.blockPosition(), ModSounds.MISSILE_ASSEMBLY.get(), SoundSource.BLOCKS, 1, 1);
        return true;
    }

    @Override public boolean stillValid(Player player) { return table.stillValid(player); }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack before = stack.copy();
        if (!(index < 6 ? moveItemStackTo(stack, 6, slots.size(), true) : moveItemStackTo(stack, 0, 5, false)))
            return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }
}
