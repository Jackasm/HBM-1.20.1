package com.hbm.mixin;

import com.hbm.entity.item.EntityConveyorItem;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** У Forge 1.20.1 нет события слияния; закрытый ванильный предикат ограничен только грузом на ленте. */
@Mixin(ItemEntity.class)
public abstract class ConveyorItemMergeMixin {
    @Inject(method = "isMergable", at = @At("HEAD"), cancellable = true)
    private void hbm$keepConveyorLanes(CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof EntityConveyorItem item
                && EntityConveyorItem.isOnConveyor(item))
            result.setReturnValue(false);
    }
}
