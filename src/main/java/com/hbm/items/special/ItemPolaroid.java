package com.hbm.items.special;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class ItemPolaroid extends Item {
    public ItemPolaroid(Properties properties) { super(properties); }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player && player.getHealth() < 10F)
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 2));
    }
    @Override public void appendHoverText(ItemStack stack, Level level, java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(net.minecraft.network.chat.Component.translatable("item.hbm.polaroid.fate"));
        tooltip.add(net.minecraft.network.chat.Component.empty());
        int variant = com.hbm.main.MainRegistry.polaroidID;
        for (int i=0; i<(variant==18 ? 4 : 1); i++)
            tooltip.add(net.minecraft.network.chat.Component.translatable("item.hbm.polaroid.desc." + variant + "." + i));
    }
}
