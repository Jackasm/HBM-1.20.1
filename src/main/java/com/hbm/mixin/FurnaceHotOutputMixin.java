package com.hbm.mixin;

import com.hbm.items.special.ItemHot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceHotOutputMixin {
    @Redirect(method = "canBurn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;isSameItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean hbm$canStackHotOutput(ItemStack first, ItemStack second) {
        if (first.getItem() instanceof ItemHot || second.getItem() instanceof ItemHot) {
            return ItemStack.isSameItemSameTags(first, second);
        }
        return ItemStack.isSameItem(first, second);
    }
}
