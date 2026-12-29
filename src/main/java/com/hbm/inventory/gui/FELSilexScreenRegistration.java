package com.hbm.inventory.gui;

import com.hbm.inventory.container.ModContainers;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = "hbm", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FELSilexScreenRegistration {
    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModContainers.MACHINE_FEL.get(), GUIFEL::new);
            MenuScreens.register(ModContainers.MACHINE_SILEX.get(), GUISILEX::new);
            MenuScreens.register(ModContainers.MACHINE_MINING_LASER.get(), GUIMiningLaser::new);
            MenuScreens.register(ModContainers.MACHINE_EXPOSURE_CHAMBER.get(), GUIMachineExposureChamber::new);
        });
    }
}
