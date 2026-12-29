package com.hbm_addons.supply;

import com.hbm.util.RefStrings;
import com.hbm_addons.intro.IntroSoyuzData;
import com.hbm_addons.main.AddonRegistry;
import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Защита стандартных взаимодействий и управляемое восстановление только оставшегося груза. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID)
public final class SupplyEvents {
    @SubscribeEvent public static void breakBlock(BlockEvent.BreakEvent event) {
        if (event.getState().is(AddonRegistry.CORPORATE_SOYUZ.get()) && !event.getPlayer().isCreative()) event.setCanceled(true);
    }
    @SubscribeEvent public static void explosion(ExplosionEvent.Detonate event) {
        event.getAffectedBlocks().removeIf(pos -> event.getLevel().getBlockState(pos).is(AddonRegistry.CORPORATE_SOYUZ.get()));
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("hbm_supply").requires(s -> s.hasPermission(2))
                .then(Commands.literal("remove").executes(c -> change(c.getSource(), false)))
                .then(Commands.literal("restore").executes(c -> change(c.getSource(), true))));
    }
    private static int change(net.minecraft.commands.CommandSourceStack source, boolean restore) {
        var level = source.getServer().overworld();
        var data = IntroSoyuzData.get(level);
        if (data.cargo == null || data.delivery == null || data.landing == null) {
            source.sendFailure(Component.translatable("hbm.supply.admin.missing")); return 0;
        }
        level.getChunkAt(data.landing);
        var state = level.getBlockState(data.landing);
        if (restore) {
            if (!state.isAir() && !state.is(AddonRegistry.CORPORATE_SOYUZ.get())) {
                source.sendFailure(Component.translatable("hbm.supply.admin.occupied")); return 0;
            }
            if (!state.is(AddonRegistry.CORPORATE_SOYUZ.get()))
                level.setBlock(data.landing, AddonRegistry.CORPORATE_SOYUZ.get().defaultBlockState(), 3);
            if (!(level.getBlockEntity(data.landing) instanceof TileEntityCorporateSoyuzCapsule tile)) return 0;
            tile.bind(data.delivery);
        } else if (state.is(AddonRegistry.CORPORATE_SOYUZ.get())) {
            level.setBlock(data.landing, Blocks.AIR.defaultBlockState(), 3);
        }
        source.sendSuccess(() -> Component.translatable(restore ? "hbm.supply.admin.restored" : "hbm.supply.admin.removed"), true);
        return Command.SINGLE_SUCCESS;
    }
}
