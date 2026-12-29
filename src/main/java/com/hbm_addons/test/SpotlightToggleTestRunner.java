package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.BlockSpotlight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * #460: цена массового переключения ламп — то, что произойдёт на рассвете и
 * закате, если включать светильники по датчику освещённости.
 *
 * Стенд ставит 64 обычные лампы в открытом поле, даёт свету устояться и гасит
 * их разом красным камнем (в порте сигнал инвертирован: POWERED = выключено),
 * затем снимает сигнал. Время тика берётся из {@code MinecraftServer.tickTimes},
 * поэтому видно именно спайк переключения, а не средний фон.
 */
public final class SpotlightToggleTestRunner extends TestRunner {

    private final boolean beam = getScenarioName().contains("beam");
    private final int lamps = beam ? 16 : 64;
    private static final int Y = 200;
    private static final int SAMPLES = 60;

    private int stage;
    private int ticks;
    private int sampleIndex;
    private final long[] samples = new long[SAMPLES];

    public SpotlightToggleTestRunner(ServerLevel level, String scenarioName) {
        super(level, scenarioName);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        switch (stage) {
            case 0 -> {
                level.setDayTime(18000L);
                level.updateSkyBrightness();
                server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, server);
                build();
                stage = 1;
            }
            case 1 -> {
                if (++ticks < 100) return false;
                metric("tick_last_ms_baseline", millis(lastTick(server)));
                signal(true);          // красный камень = выключить
                sampleIndex = 0;
                stage = 2;
            }
            case 2 -> {
                samples[sampleIndex++] = lastTick(server);
                if (sampleIndex < SAMPLES) return false;
                record("off");
                check("off_all_dark", countLit() == 0);
                if (beam) {
                    metric("beams_off", countBeams());
                    check("off_beams_cleared", countBeams() == 0);
                }
                signal(false);         // снять сигнал = включить
                sampleIndex = 0;
                stage = 3;
            }
            case 3 -> {
                samples[sampleIndex++] = lastTick(server);
                if (sampleIndex < SAMPLES) return false;
                record("on");
                ticks = 0;
                stage = 4;
            }
            case 4 -> {
                // Лампы пересобирают луч на своём тике (40–60), даём им один период.
                if (++ticks < 80) return false;
                check("on_all_lit", countLit() == lamps);
                if (beam) {
                    metric("beams_on", countBeams());
                    // Длина лучей после переключения проверяется в spotlight; здесь только метрика.
                }
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
            default -> {
                return true;
            }
        }
        return false;
    }

    private void build() {
        for (int i = 0; i < lamps; i++) {
            BlockPos base = base(i);
            level.setBlock(base.relative(facing()), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(base, lamp(), 3);
        }
        metric("lamps", lamps);
    }

    private BlockPos base(int index) {
        return beam ? new BlockPos(0, Y, index * 4) : new BlockPos((index % 8) * 4, Y, (index / 8) * 4);
    }

    private Direction facing() {
        return beam ? Direction.WEST : Direction.DOWN;
    }

    private BlockState lamp() {
        var block = (BlockSpotlight) (beam ? ModBlocks.SPOTLIGHT_HALOGEN.get() : ModBlocks.SPOTLIGHT_INCANDESCENT.get());
        return block.defaultBlockState()
                .setValue(BlockSpotlight.FACING, facing())
                .setValue(BlockSpotlight.POWERED, false)
                .setValue(BlockSpotlight.BROKEN, false)
                .setValue(BlockSpotlight.AUTO, false);
    }

    private void signal(boolean powered) {
        for (int i = 0; i < lamps; i++) {
            BlockPos above = base(i).above();
            level.setBlock(above, powered
                    ? Blocks.REDSTONE_BLOCK.defaultBlockState()
                    : Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private int countLit() {
        int lit = 0;
        var block = beam ? ModBlocks.SPOTLIGHT_HALOGEN.get() : ModBlocks.SPOTLIGHT_INCANDESCENT.get();
        for (int i = 0; i < lamps; i++) {
            BlockPos base = base(i);
            BlockState state = level.getBlockState(base);
            if (state.is(block) && state.getLightEmission(level, base) > 0) lit++;
        }
        return lit;
    }

    private int countBeams() {
        int count = 0;
        for (int x = 1; x <= 32; x++) {
            for (int z = 0; z < 64; z++) {
                if (level.getBlockState(new BlockPos(x, Y, z)).is(ModBlocks.SPOTLIGHT_BEAM.get())) count++;
            }
        }
        return count;
    }

    private long lastTick(MinecraftServer server) {
        int index = Math.floorMod(server.getTickCount() - 1, server.tickTimes.length);
        return server.tickTimes[index];
    }

    private static double millis(long nanos) {
        return Math.round(nanos / 10_000.0) / 100.0;
    }

    private void record(String phase) {
        long sum = 0;
        long max = 0;
        for (int i = 0; i < SAMPLES; i++) {
            sum += samples[i];
            max = Math.max(max, samples[i]);
        }
        metric("tick_avg_ms_" + phase, Math.round(sum / (double) SAMPLES / 10_000.0) / 100.0);
        metric("tick_max_ms_" + phase, Math.round(max / 10_000.0) / 100.0);
    }
}
