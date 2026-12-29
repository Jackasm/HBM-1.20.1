package com.hbm.mixin;

import com.hbm.handler.ArmorModHandler;
import com.hbm.items.armor.ItemModObsidian;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Protect dropped armor with obsidian cladding from item-entity damage. */
@Mixin(ItemEntity.class)
public abstract class ArmorItemEntityProtectionMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void hbm$protectObsidianArmor(DamageSource source, float amount, CallbackInfoReturnable<Boolean> result) {
        ItemEntity entity = (ItemEntity) (Object) this;
        ItemStack stack = entity.getItem();
        if (stack.getItem() instanceof ArmorItem
                && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                && ArmorModHandler.pryMod(stack, ArmorModHandler.CLADDING).getItem() instanceof ItemModObsidian) {
            result.setReturnValue(false);
        }
    }
}
