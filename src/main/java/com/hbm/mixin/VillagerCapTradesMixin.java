package com.hbm.mixin;

import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.trade.CustomTradesHandler;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Дополняет уже выбранные ванильные сделки, не вмешиваясь в случайную выборку. */
@Mixin(AbstractVillager.class)
public abstract class VillagerCapTradesMixin {
    @Inject(method = "getOffers", at = @At("RETURN"))
    private void hbm$addCapOffers(CallbackInfoReturnable<MerchantOffers> callback) {
        AbstractVillager trader = (AbstractVillager) (Object) this;
        if (!trader.level().isClientSide && (trader instanceof Villager || trader instanceof WanderingTrader)) {
            if (AddonConfig.enableCapTrading) {
                CustomTradesHandler.addCapOffers(callback.getReturnValue());
            } else {
                CustomTradesHandler.removeCapOffers(callback.getReturnValue());
            }
        }
    }
}
