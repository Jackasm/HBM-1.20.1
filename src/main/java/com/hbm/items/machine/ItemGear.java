package com.hbm.items.machine;

import com.hbm.items.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Совместимость сохранений: старый ID скрыт и заменяется двумя обычными предметами. */
public class ItemGear extends Item {
    public ItemGear(Properties properties) { super(properties); }

    public static int getTier(ItemStack stack) {
        if (stack.is(ModItems.GEAR_LARGE_IRON.get())) return 0;
        if (stack.is(ModItems.GEAR_LARGE_STEEL.get())) return 1;
        if (!stack.is(ModItems.LEGACY_GEAR_LARGE.get())) return -1;
        return com.hbm.datagen.recipes.ingredient.VariantIngredient.variant(stack);
    }

    public static ItemStack createStack(int tier, int count) {
        return new ItemStack(tier == 1 ? ModItems.GEAR_LARGE_STEEL.get() : ModItems.GEAR_LARGE_IRON.get(), count);
    }

    public static ItemStack convertLegacy(ItemStack stack) {
        if (!stack.is(ModItems.LEGACY_GEAR_LARGE.get())) return stack.copy();
        ItemStack result = createStack(getTier(stack), stack.getCount());
        if (stack.hasTag()) {
            var tag = stack.getTag().copy();
            tag.remove("CustomModelData");
            tag.remove("Damage");
            if (!tag.isEmpty()) result.setTag(tag);
        }
        return result;
    }

    @Override public Component getName(ItemStack stack) {
        return Component.translatable(getTier(stack) == 1 ? "item.hbm.gear_large_steel" : "item.hbm.gear_large_iron");
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Ищем именно этот стек: индекс inventoryTick неоднозначен для брони и второй руки.
            for (int i=0; i<player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i) == stack) {
                    player.getInventory().setItem(i, convertLegacy(stack));
                    player.getInventory().setChanged();
                    return;
                }
            }
        }
    }
}
