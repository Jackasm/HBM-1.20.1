package com.hbm_addons.network;

import com.hbm.network.PacketHandler;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.network.client.AddonFlagsPacket;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.hbm_addons.network.client.QuestSyncPacket;
import com.hbm_addons.network.client.IntroSyncPacket;
import net.minecraft.core.BlockPos;
import com.hbm_addons.network.server.QuestActionPacket;
import com.hbm_addons.quests.QuestInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;

import java.util.Map;
import java.util.Set;

/** Сетевые пакеты аддона: регистрация и отправка. */
@Mod.EventBusSubscriber(modid = "hbm")
public final class AddonNetwork {

    private static volatile boolean registered;
    public static boolean isRegistered() { return registered; }

    private AddonNetwork() {
    }

    /**
     * Вызывается после PacketHandler.register(), чтобы id шли следом за
     * пакетами мода и совпадали на клиенте и сервере.
     */
    public static void registerPackets() {
        if (registered) return;
        PacketHandler.registerPacket(QuestSyncPacket.class, NetworkDirection.PLAY_TO_CLIENT);
        PacketHandler.registerPacket(QuestActionPacket.class, NetworkDirection.PLAY_TO_SERVER);
        PacketHandler.registerPacket(IntroSyncPacket.class, NetworkDirection.PLAY_TO_CLIENT);
        PacketHandler.registerPacket(com.hbm_addons.network.server.IntroReadPacket.class, NetworkDirection.PLAY_TO_SERVER);
        PacketHandler.registerPacket(com.hbm_addons.network.client.TerminalStatePacket.class, NetworkDirection.PLAY_TO_CLIENT);
        PacketHandler.registerPacket(com.hbm_addons.network.client.TerminalRecipesPacket.class, NetworkDirection.PLAY_TO_CLIENT);
        PacketHandler.registerPacket(com.hbm_addons.network.server.TerminalRequestPacket.class, NetworkDirection.PLAY_TO_SERVER);
        PacketHandler.registerPacket(com.hbm_addons.network.client.CarrySyncPacket.class, NetworkDirection.PLAY_TO_CLIENT);
        PacketHandler.registerPacket(com.hbm_addons.network.server.SupplySubmitPacket.class, NetworkDirection.PLAY_TO_SERVER);
        PacketHandler.registerPacket(AddonFlagsPacket.class, NetworkDirection.PLAY_TO_CLIENT);
        registered = true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void syncFlags(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && registered) {
            PacketHandler.sendToPlayer(new AddonFlagsPacket(AddonConfig.featureMask()), player);
        }
    }

    public static void sendQuestSync(ServerPlayer player, Map<String, QuestInstance> activeQuests,
                                     Set<String> completedQuests) {
        PacketHandler.sendToPlayer(new QuestSyncPacket(activeQuests, completedQuests), player);
    }
    public static void sendIntroSync(ServerPlayer player, IntroSyncPacket snapshot) {
        PacketHandler.sendToPlayer(snapshot, player);
    }
}
