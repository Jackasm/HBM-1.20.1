package com.hbm.items.armor;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.ArmorModHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import java.util.List;

public class ItemModQuartz extends ItemArmorMod {
    public ItemModQuartz(Properties properties) {
        super(ArmorModHandler.EXTRA, true, true, true, true, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.quartz_plutonium.desc").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public void addDesc(List<Component> list, ItemStack mod, ItemStack armor) {
        list.add(Component.literal("  ").append(mod.getHoverName()).append(" (-10 RAD)").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void modDamage(LivingHurtEvent event, ItemStack armor) {
        if (!event.getEntity().level().isClientSide) {
            HbmLivingProps.setRadiation(event.getEntity(), Math.max(0F, HbmLivingProps.getRadiation(event.getEntity()) - 10F));
        }
    }
}
