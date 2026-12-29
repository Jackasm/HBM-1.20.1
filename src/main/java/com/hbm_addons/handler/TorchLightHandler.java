package com.hbm_addons.handler;

import com.hbm.blocks.gas.BlockGasBase;
import com.hbm.blocks.gas.BlockGasFlammable;
import com.hbm.items.armor.ArmorNo9;
import com.hbm.util.RefStrings;
import com.hbm_addons.config.AddonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import com.hbm.blocks.ModBlocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TorchLightHandler {

    // Храним UUID игрока -> позиция света
    private record LightLocation(ServerLevel level, BlockPos pos) {}
    private static final ConcurrentHashMap<UUID, LightLocation> playerLightPositions = new ConcurrentHashMap<>();
    private static final int UPDATE_INTERVAL = 5;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Player player = event.player;
        Level level = player.level();
        if (level.isClientSide()) return;

        UUID uuid = player.getUUID();
        LightLocation previous = playerLightPositions.get(uuid);
        if (previous != null && previous.level() != level) {
            cleanupPlayerLight(player);
            previous = null;
        }
        BlockPos currentLightPos = previous == null ? null : previous.pos();
        boolean shouldHaveLight = AddonConfig.enableHeldTorchLight && shouldHaveTorchLight(player);

        // Проверяем, не надет ли шлем No9 (он сам управляет светом)
        ItemStack helmet = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
        if (helmet.getItem() instanceof ArmorNo9) {
            // Если шлем No9 надет — удаляем свет от факела и выходим
            if (currentLightPos != null) {
                cleanupPlayerLight(player);
            }
            return;
        }

        if (!shouldHaveLight) {
            if (currentLightPos != null) {
                cleanupPlayerLight(player);
            }
            return;
        }

        if (level.getGameTime() % UPDATE_INTERVAL != 0) return;

        BlockPos desiredLightPos = calculateLightPosition(player);
        if (desiredLightPos == null) {
            desiredLightPos = findAlternativePosition(player);
            if (desiredLightPos == null) {
                cleanupPlayerLight(player);
                return;
            }
        }

        // A lit held torch is an ignition source at its actual light position.
        igniteNearbyGas((ServerLevel) level, desiredLightPos);

        if (currentLightPos == null) {
            if (placeLightBlock(level, desiredLightPos)) {
                playerLightPositions.put(uuid, new LightLocation((ServerLevel) level, desiredLightPos));
            }
        } else if (currentLightPos.equals(desiredLightPos)) {
            BlockState state = level.getBlockState(currentLightPos);
            if (state.isAir() || (state.getBlock() instanceof BlockGasBase
                    && !state.getValue(BlockGasBase.GLOWING))) {
                placeLightBlock(level, currentLightPos);
            }
        } else {
            // Если позиция изменилась, переносим свет
            if (placeLightBlock(level, desiredLightPos)) {
                playerLightPositions.put(uuid, new LightLocation((ServerLevel) level, desiredLightPos));
                com.hbm.blocks.TemporaryLightBlock.release(level, currentLightPos);
            } else {
                cleanupPlayerLight(player);
            }
        }
    }

    private static void igniteNearbyGas(ServerLevel level, BlockPos lightPos) {
        // Match the adjacency rule used by stationary torches.
        if (igniteGasAt(level, lightPos)) return;
        for (Direction direction : Direction.values()) {
            if (igniteGasAt(level, lightPos.relative(direction))) return;
        }
    }

    private static boolean igniteGasAt(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) return false;
        if (level.getBlockState(pos).getBlock() instanceof BlockGasFlammable gas) {
            gas.igniteFromHeldTorch(level, pos);
            return true;
        }
        return false;
    }

    private static BlockPos calculateLightPosition(Player player) {
        double x = player.getX();
        double y = player.getY() + 1.4;
        double z = player.getZ();

        float yaw = player.getYRot();
        double offsetX = -Math.sin(Math.toRadians(yaw)) * 0.5;
        double offsetZ = Math.cos(Math.toRadians(yaw)) * 0.5;

        BlockPos pos = BlockPos.containing(x + offsetX, y, z + offsetZ);

        return canPlaceLightBlock(player.level(), pos) ? pos : null;
    }

    private static BlockPos findAlternativePosition(Player player) {
        Level level = player.level();
        BlockPos base = player.blockPosition();

        BlockPos above = base.above(2);
        if (canPlaceLightBlock(level, above)) return above;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos nearby = base.offset(dx, 1, dz);
                if (canPlaceLightBlock(level, nearby)) return nearby;
            }
        }

        if (canPlaceLightBlock(level, base)) return base;
        return null;
    }

    private static boolean placeLightBlock(Level level, BlockPos pos) {
        if (canPlaceLightBlock(level, pos)) {
            BlockState existing = level.getBlockState(pos);
            // Если это газ — включаем подсветку
            if (existing.getBlock() instanceof BlockGasBase gasBlock) {
                gasBlock.setGlowing(level, pos, true);
                return true;
            }
            if (existing.getBlock() == ModBlocks.TEMPORARY_LIGHT.get()) return true;
            // Иначе ставим LightBlock
            return level.setBlock(pos, ModBlocks.TEMPORARY_LIGHT.get().defaultBlockState().setValue(LightBlock.LEVEL, 15), 3);
        }
        return false;
    }

    private static boolean canPlaceLightBlock(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos)) return false;
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof BlockGasBase || state.isAir() && state.getBlock() == Blocks.AIR
                || (state.getBlock() == ModBlocks.TEMPORARY_LIGHT.get());
    }

    public static boolean isTorchClaimed(Level level, BlockPos pos) {
        return playerLightPositions.values().stream()
                .anyMatch(location -> location.level() == level && location.pos().equals(pos));
    }


    private static boolean shouldHaveTorchLight(Player player) {
        return isHoldingTorch(player) && !player.isUnderWater() && !player.isInLava();
    }

    private static boolean isHoldingTorch(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return main.is(Items.TORCH) || off.is(Items.TORCH);
    }

    // === Очистка ===

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        cleanupPlayerLight(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        cleanupPlayerLight(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        cleanupPlayerLight(event.getEntity());
    }

    @SubscribeEvent
    public static void onUnload(net.minecraftforge.event.level.LevelEvent.Unload event) {
        playerLightPositions.values().removeIf(location -> location.level() == event.getLevel());
    }

    @SubscribeEvent
    public static void onLeave(net.minecraftforge.event.entity.EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof Player player && !event.getLevel().isClientSide) {
            LightLocation light = playerLightPositions.get(player.getUUID());
            if (light != null && light.level() == event.getLevel()) cleanupPlayerLight(player);
        }
    }

    private static void cleanupPlayerLight(Player player) {
        UUID uuid = player.getUUID();
        LightLocation light = playerLightPositions.remove(uuid);
        if (light != null) {
            com.hbm.blocks.TemporaryLightBlock.release(light.level(), light.pos());
        }
    }
}