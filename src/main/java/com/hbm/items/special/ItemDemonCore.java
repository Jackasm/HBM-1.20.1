package com.hbm.items.special;

import com.hbm.items.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ItemDemonCore extends Item {

    public ItemDemonCore(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Level level = entity.level();
        if (level.isClientSide || !entity.onGround()) {
            return false;
        }
        entity.setItem(new ItemStack(ModItems.DEMON_CORE_CLOSED.get(), stack.getCount()));
        for (int i = 0; i < stack.getCount(); i++) {
            ItemEntity screwdriver = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(ModItems.SCREWDRIVER.get()));
            screwdriver.setDefaultPickUpDelay();
            level.addFreshEntity(screwdriver);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("[").append(Component.translatable("trait.drop")).append("]")
                .withStyle(ChatFormatting.RED));
    }
}
