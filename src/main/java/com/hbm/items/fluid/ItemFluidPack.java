package com.hbm.items.fluid;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemFluidPack extends Item {
    public static final int CAPACITY = 32_000;

    public ItemFluidPack(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId(), FluidContainerHelper.getFluid(stack).getLocalizedName());
    }
}
