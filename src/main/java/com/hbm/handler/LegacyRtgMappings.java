package com.hbm.handler;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.RefStrings;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

import java.util.Set;

@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LegacyRtgMappings {
    private static final Set<String> OLD_PATHS = Set.of("machines/machine_minirtg", "machines/machine_powerrtg");

    private LegacyRtgMappings() {}

    @SubscribeEvent
    public static void remap(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(ForgeRegistries.Keys.BLOCKS, RefStrings.MODID)) {
            if (OLD_PATHS.contains(mapping.getKey().getPath())) mapping.remap(ModBlocks.MACHINE_RTG_GREY.get());
        }
        for (var mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, RefStrings.MODID)) {
            if (OLD_PATHS.contains(mapping.getKey().getPath())) mapping.remap(ModItems.MACHINE_RTG_GREY.get());
        }
        for (var mapping : event.getMappings(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES, RefStrings.MODID)) {
            if (mapping.getKey().getPath().equals("machine_mini_rtg")) mapping.remap(ModTileEntity.MACHINE_RTG.get());
        }
    }
}
