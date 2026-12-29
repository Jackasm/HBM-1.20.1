package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Форма качалки в разрезе (#246): ASCII-карта слоя для всех четырёх FACING плюс
 * приёмочные проверки — 88 заглушек и ядро, каждая заглушка знает ядро, ровно
 * четыре порта. Карта печатается как диагностика: по ней видно, как поворот
 * ломает эталонную форму, если проверка упадёт.
 */
public class PumpjackMapTestRunner extends TestRunner {

    private static final int Y = 250;
    private static final int DUMMIES = 88;

    public PumpjackMapTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        var block = ModBlocks.MACHINE_PUMPJACK.get();
        Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        int shapesOk = 0;

        for (int i = 0; i < dirs.length; i++) {
            BlockPos core = new BlockPos(8 + i * 40, Y, 8);
            BlockState state = block.defaultBlockState()
                    .setValue(BlockDummyable.DUMMY_STATE, 2)
                    .setValue(BlockDummyable.FACING, dirs[i]);
            level.setBlock(core, state, 3);
            ((BlockDummyable) block).placeMultiblock(level, core, dirs[i]);

            Stats stats = dump(core, dirs[i]);
            if (stats.dummies == DUMMIES && stats.lost == 0 && stats.extras == 4
                    && ((BlockDummyable) block).getFilledPositions(core, dirs[i]).size() == DUMMIES) {
                shapesOk++;
            }
            clear(core);
        }

        check("all_facings_shape", shapesOk == dirs.length);
        metric("shapes_ok", shapesOk);
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private record Stats(int dummies, int lost, int extras) {}

    private Stats dump(BlockPos core, Direction dir) {
        var block = ModBlocks.MACHINE_PUMPJACK.get();
        StringBuilder map = new StringBuilder();
        int dummies = 0;
        int extras = 0;
        int lost = 0;

        // Счёт — по всему объёму: нижний срез показывает только основание.
        for (int dx = -9; dx <= 9; dx++) {
            for (int dy = -1; dy <= 5; dy++) {
                for (int dz = -9; dz <= 9; dz++) {
                    BlockPos pos = core.offset(dx, dy, dz);
                    BlockState st = level.getBlockState(pos);
                    if (pos.equals(core) || !st.is(block)) continue;
                    dummies++;
                    if (st.getValue(BlockDummyable.DUMMY_STATE) == 1) extras++;
                    if (!core.equals(((BlockDummyable) block).findCore(level, pos))) lost++;
                }
            }
        }

        for (int dz = -9; dz <= 9; dz++) {
            StringBuilder row = new StringBuilder();
            for (int dx = -9; dx <= 9; dx++) {
                BlockPos pos = core.offset(dx, 0, dz);
                BlockState st = level.getBlockState(pos);
                if (pos.equals(core)) {
                    row.append('C');
                } else if (st.is(block)) {
                    boolean ok = core.equals(((BlockDummyable) block).findCore(level, pos));
                    row.append(st.getValue(BlockDummyable.DUMMY_STATE) == 1 ? 'P' : (ok ? '#' : '!'));
                } else {
                    row.append('.');
                }
            }
            map.append(row).append('\n');
        }
        info("map_" + dir + "_dummies", dummies);
        info("map_" + dir + "_lost", lost);
        info("map_" + dir, "\n" + map);
        return new Stats(dummies, lost, extras);
    }

    private void clear(BlockPos core) {
        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -1; dy <= 6; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    level.removeBlockEntity(core.offset(dx, dy, dz));
                    level.setBlock(core.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }
}
