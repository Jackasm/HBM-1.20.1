package com.hbm_addons.config;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** На удалённом сервере используем его флаги, не переписывая локальный TOML. */
@Mod.EventBusSubscriber(modid = "hbm", value = Dist.CLIENT)
public final class AddonClientFlags {
    private static Integer localMask;

    private AddonClientFlags() {}

    public static void receive(int mask) {
        // В одиночной игре обе логические стороны уже используют общие поля.
        if (Minecraft.getInstance().hasSingleplayerServer()) return;
        if (localMask == null) localMask = AddonConfig.featureMask();
        // HUD — ещё и личное предпочтение игрока.
        if (!AddonConfig.ENABLE_QUEST_OVERLAY.get()) mask &= ~AddonFeatureFlags.QUEST_OVERLAY;
        AddonConfig.applyFeatureMask(mask);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (localMask != null) {
            AddonConfig.applyFeatureMask(localMask);
            localMask = null;
        }
    }
}
