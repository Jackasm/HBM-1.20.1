package com.hbm.items.weapon;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

public final class GunB92Cell extends Item {
    private final Supplier<? extends Item> source;

    public GunB92Cell(Properties properties, Supplier<? extends Item> source) {
        super(properties.stacksTo(1));
        this.source = source;
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !(entity instanceof Player player)
                || B92Charge.get(stack, B92Charge.CELL_CAPACITY) >= B92Charge.CELL_CAPACITY) return;
        for (ItemStack candidate : player.getInventory().items) {
            if (candidate.is(source.get()) && B92Charge.transferToCell(candidate, stack)) break;
        }
    }

    /** DataGen predicate: empty, charging, fully charged. */
    public static float modelVariant(ItemStack stack) {
        int charge = B92Charge.get(stack, B92Charge.CELL_CAPACITY);
        return charge == 0 ? 0F : charge >= B92Charge.CELL_CAPACITY ? 2F : 1F;
    }

    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) {
        return Math.round(13F * B92Charge.get(stack, B92Charge.CELL_CAPACITY) / B92Charge.CELL_CAPACITY);
    }
    @Override public int getBarColor(ItemStack stack) { return 0x55DDEE; }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.b92_cell.charge",
                B92Charge.get(stack, B92Charge.CELL_CAPACITY), B92Charge.CELL_CAPACITY));
    }
}
