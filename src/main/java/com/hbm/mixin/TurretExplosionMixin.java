package com.hbm.mixin;

import com.hbm.blocks.turret.DamagedTurretHits;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
public abstract class TurretExplosionMixin {
    @Shadow @Final private Level level;
    @Shadow @Final private float radius;

    // VNT can fire Forge's Detonate event twice, but calls vanilla explode only once.
    @Inject(method = "explode", at = @At("TAIL"))
    private void hbm$damageHostileTurrets(CallbackInfo ci) {
        DamagedTurretHits.explode(level, ((Explosion) (Object) this).getPosition(), radius);
    }
}
