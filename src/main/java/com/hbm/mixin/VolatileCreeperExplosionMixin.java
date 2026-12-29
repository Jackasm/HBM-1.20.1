package com.hbm.mixin;

import com.hbm.entity.mob.EntityCreeperVolatile;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import net.minecraft.network.syncher.EntityDataAccessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
public abstract class VolatileCreeperExplosionMixin {
    @Shadow @Final private static EntityDataAccessor<Boolean> DATA_IS_IGNITED;

    private boolean hbm$isDefused() {
        return ((Creeper) (Object) this).getPersistentData().getBoolean("hfr_defused");
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void hbm$resetDefusedFuse(CallbackInfo callback) {
        Creeper creeper = (Creeper) (Object) this;
        if (!creeper.level().isClientSide && hbm$isDefused()) {
            creeper.getEntityData().set(DATA_IS_IGNITED, false);
            creeper.setSwellDir(-1);
        }
    }

    @Inject(method = "setSwellDir", at = @At("HEAD"), cancellable = true)
    private void hbm$preventDefusedSwelling(int direction, CallbackInfo callback) {
        if (direction > 0 && hbm$isDefused()) callback.cancel();
    }

    @Inject(method = "ignite", at = @At("HEAD"), cancellable = true)
    private void hbm$preventDefusedIgnition(CallbackInfo callback) {
        if (hbm$isDefused()) callback.cancel();
    }

    @Inject(method = "explodeCreeper", at = @At("HEAD"), cancellable = true)
    private void hbm$explodeVolatileCreeper(CallbackInfo callback) {
        if (hbm$isDefused()) {
            callback.cancel();
            return;
        }
        if ((Object) this instanceof EntityCreeperVolatile creeper) {
            callback.cancel();
            creeper.explodeVolatile();
        }
    }
}
