package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Бурильная основа без машины: изолированный стенд (#246, P1).
 *
 * <p>Проверяет то, что дороже всего проверить в игре: бурильщик идёт вниз,
 * ставит {@code oil_pipe}, находит залежь, качает из неё и истощает блок.
 * Наследник здесь тестовый — настоящая вышка приедет отдельным срезом (P2),
 * а логика основы от неё не зависит.</p>
 */
public class OilDrillTestRunner extends TestRunner {

    private static final BlockPos MACHINE = new BlockPos(8, 250, 8);
    /** Сколько серверных тиков крутим: период попытки — 5 тиков, нужно несколько. */
    private static final int RUN_TICKS = 30;

    private DrillHarness drill;
    private int runTicks;

    public OilDrillTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    public static class DrillHarness extends TileEntityOilDrillBase {
        public DrillHarness(BlockPos pos, BlockState state) {
            super(ModTileEntity.MACHINE_FRACTION_TOWER.get(), pos, state);
        }

        @Override public int getPowerReq() { return 100; }
        @Override public int getDelay() { return 5; }
        @Override public long getMaxPower() { return 100_000; }

        @Override
        public net.minecraft.network.chat.Component getDisplayName() {
            return net.minecraft.network.chat.Component.literal("drill_harness");
        }

        @Override
        public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int windowId,
                                                                            net.minecraft.world.entity.player.Inventory inventory,
                                                                            net.minecraft.world.entity.player.Player player) {
            return null;
        }

        @Override
        public void onSuck(int x, int y, int z) {
            // Детерминированная версия вышки: наливаем и сразу истощаем блок.
            tanks[0].setFill(Math.min(tanks[0].getFill() + 500, tanks[0].getMaxFill()));
            tanks[1].setFill(Math.min(tanks[1].getFill() + 100, tanks[1].getMaxFill()));
            if (level != null) {
                level.setBlock(new BlockPos(x, y, z), ModBlocks.ORE_OIL_EMPTY.get().defaultBlockState(), 3);
            }
        }
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (drill == null) {
            setup();
            return false;
        }

        if (runTicks++ < RUN_TICKS) {
            drill.tick();
            return false;
        }

        check("machine_tank_oil", drill.tanks[0].getFill() > 0);
        check("machine_tank_gas", drill.tanks[1].getFill() > 0);
        check("oil_exactly_once", drill.tanks[0].getFill() == 500);
        check("gas_exactly_once", drill.tanks[1].getFill() == 100);
        check("deposit_no_longer_oil",
                !level.getBlockState(MACHINE.below(3)).is(ModBlocks.ORE_OIL.get()));
        check("pipes_placed",
                level.getBlockState(MACHINE.below(1)).is(ModBlocks.OIL_PIPE.get())
                        || level.getBlockState(MACHINE.below(2)).is(ModBlocks.OIL_PIPE.get()));
        check("indicator_working_or_dry",
                drill.indicator == TileEntityOilDrillBase.INDICATOR_WORKING
                        || drill.indicator == TileEntityOilDrillBase.INDICATOR_DRY);

        info("oil", drill.tanks[0].getFill());
        info("gas", drill.tanks[1].getFill());
        info("indicator", drill.indicator);
        info("below1", level.getBlockState(MACHINE.below(1)).getBlock());
        info("below2", level.getBlockState(MACHINE.below(2)).getBlock());
        info("below3", level.getBlockState(MACHINE.below(3)).getBlock());

        metric("oil", drill.tanks[0].getFill());
        metric("gas", drill.tanks[1].getFill());

        clear();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private void setup() {
        // Колонна: два камня и нефть — бурильщик должен пройти их сверху вниз.
        level.setBlock(MACHINE.below(1), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(MACHINE.below(2), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(MACHINE.below(3), ModBlocks.ORE_OIL.get().defaultBlockState(), 3);

        drill = new DrillHarness(MACHINE, Blocks.AIR.defaultBlockState());
        drill.setLevel(level);
        drill.setPower(100_000);
    }

    private void clear() {
        // Бурильщик за 30 тиков успевает уйти вниз: убираем всё, что он поставил.
        for (int y = 5; y < MACHINE.getY(); y++) {
            BlockPos pos = new BlockPos(MACHINE.getX(), y, MACHINE.getZ());
            if (level.getBlockState(pos).is(ModBlocks.OIL_PIPE.get())) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
        }
        level.setBlock(MACHINE.below(1), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(MACHINE.below(2), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(MACHINE.below(3), Blocks.AIR.defaultBlockState(), 3);
        drill.setRemoved();
    }
}
