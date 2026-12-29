package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Газы руд (#246): урановая руда выделяет радон, асбестовая — асбестовую пыль.
 *
 * <p>В 1.7.10 это делает {@code BlockOutgas.updateTick}: на случайном тике
 * выбирает соседний воздух и ставит туда газовый блок. Стенд дёргает
 * {@code randomTick} напрямую — ждать случайных тиков в тесте бессмысленно.</p>
 */
public class OreOutgasTestRunner extends TestRunner {

    private static final BlockPos URANIUM = new BlockPos(8, 250, 8);
    private static final BlockPos ASBESTOS = new BlockPos(9, 250, 8);

    public OreOutgasTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        boolean uraniumGas = false;
        boolean asbestosGas = false;

        level.setBlock(URANIUM, ModBlocks.ORE_URANIUM.get().defaultBlockState(), 3);
        BlockState uraniumState = level.getBlockState(URANIUM);
        for (int i = 0; i < 200 && !uraniumGas; i++) {
            uraniumState.randomTick(level, URANIUM, level.random);
            uraniumGas = hasGasAround(URANIUM, ModBlocks.GAS_RADON.get());
        }

        level.setBlock(ASBESTOS, ModBlocks.ORE_ASBESTOS.get().defaultBlockState(), 3);
        BlockState asbestosState = level.getBlockState(ASBESTOS);
        for (int i = 0; i < 200 && !asbestosGas; i++) {
            asbestosState.randomTick(level, ASBESTOS, level.random);
            asbestosGas = hasGasAround(ASBESTOS, ModBlocks.GAS_ASBESTOS.get());
        }

        check("uranium_emits_radon", uraniumGas);
        check("asbestos_emits_fibers", asbestosGas);

        info("uranium_gas", uraniumGas);
        info("asbestos_gas", asbestosGas);

        clear();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private boolean hasGasAround(BlockPos pos, net.minecraft.world.level.block.Block gas) {
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockState(pos.relative(dir)).is(gas)) return true;
        }
        return false;
    }

    private void clear() {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    level.setBlock(URANIUM.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }
}