package com.hbm.items;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Идентификатор изделия отличает брак разных рецептов точной сборки. */
public final class BrokenAssemblyPart extends Item {
    private static final String PRODUCT = "itemID";

    public BrokenAssemblyPart(Properties properties) {
        super(properties);
    }

    public static ItemStack of(ItemStack product) {
        ItemStack broken = new ItemStack(ModItems.BROKEN_ASSEMBLY_PART.get(), product.getCount());
        broken.getOrCreateTag().putString(PRODUCT, BuiltInRegistries.ITEM.getKey(product.getItem()).toString());
        return broken;
    }

    @Override
    public Component getName(ItemStack stack) {
        var tag = stack.getTag();
        var id = tag == null ? null : ResourceLocation.tryParse(tag.getString(PRODUCT));
        return id == null ? super.getName(stack) : BuiltInRegistries.ITEM.getOptional(id)
                .map(item -> (Component) Component.translatable(getDescriptionId() + ".product", item.getDescription()))
                .orElseGet(() -> super.getName(stack));
    }
}
