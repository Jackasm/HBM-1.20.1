package com.hbm_addons.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import java.util.List;

/** Цельная кипа: расходуется однажды, как топливо из 16 углей Minecraft. */
public final class ItemEmploymentForms extends Item {
    public static final int BURN_TICKS = 25_600;
    public ItemEmploymentForms() { super(new Properties().stacksTo(64)); }
    @Override public int getBurnTime(ItemStack stack, RecipeType<?> recipeType) { return BURN_TICKS; }
    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> text, TooltipFlag flag) {
        text.add(Component.translatable("item.hbm.employment_forms_stack.desc"));
        text.add(Component.translatable("item.hbm.employment_forms_stack.fuel").withStyle(ChatFormatting.ITALIC));
    }
}
