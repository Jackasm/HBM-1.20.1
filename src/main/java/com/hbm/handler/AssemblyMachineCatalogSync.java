package com.hbm.handler;

import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.network.PacketHandler;
import com.hbm.network.client.AssemblyMachineCatalogPacket;
import com.hbm.util.RefStrings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Чертежи и селектор на подключённом клиенте видят каталог сервера. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AssemblyMachineCatalogSync {
    @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            PacketHandler.sendToPlayer(new AssemblyMachineCatalogPacket(AssemblyMachineRecipes.INSTANCE.serializeCatalog()), player);
    }
}
