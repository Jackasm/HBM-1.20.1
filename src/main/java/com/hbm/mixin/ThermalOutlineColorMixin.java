package com.hbm.mixin;

import com.hbm.client.ThermalVision;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class ThermalOutlineColorMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void hbm$thermalColor(CallbackInfoReturnable<Integer> result) {
        if ((Object) this instanceof LivingEntity living && living.level().isClientSide) {
            int color = ThermalVision.outlineColor(living);
            if (color != -1) result.setReturnValue(color);
        }
    }
}
