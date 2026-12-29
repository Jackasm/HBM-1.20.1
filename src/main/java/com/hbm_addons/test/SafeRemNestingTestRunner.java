package com.hbm_addons.test;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.MultiblockUtil;
import com.hbm.blocks.machine.MachinePress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * #347: nested safeRem sections must restore the caller's original value.
 * Covers normal block placement/removal and exceptions from protected work.
 */
public class SafeRemNestingTestRunner extends TestRunner {

    private static final BlockPos ORIGIN = new BlockPos(408, 200, 408);
    private static final BlockPos PUMP = ORIGIN.offset(24, 0, 0);
    private static final int[] SINGLE_UP = {1, 0, 0, 0, 0, 0};

    private boolean executed;

    public SafeRemNestingTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (executed) return true;
        executed = true;
        tickCount++;

        boolean initialSafeRem = BlockDummyable.safeRem;
        try {
            BlockDummyable.setSafeRem(false);
            clearArea(ORIGIN, 7, 6, 7);
            clearArea(PUMP, 10, 12, 10);
            check("clearArea_restores_false", !BlockDummyable.safeRem);

            BlockDummyable.setSafeRem(true);
            clearArea(ORIGIN, 7, 6, 7);
            check("clearArea_preserves_outer_true", BlockDummyable.safeRem);

            MachinePress press = (MachinePress) ModBlocks.MACHINE_PRESS.get();
            MultiblockUtil.fillRegion(level, ORIGIN, SINGLE_UP, Direction.NORTH, press);
            BlockPos dummy = ORIGIN.above();
            check("fillRegion_preserves_outer_true", BlockDummyable.safeRem);
            check("fillRegion_places_dummy", level.getBlockState(dummy).is(press));

            press.makeExtra(level, dummy);
            BlockState extra = level.getBlockState(dummy);
            check("makeExtra_preserves_outer_true", BlockDummyable.safeRem
                    && extra.is(press) && extra.getValue(BlockDummyable.DUMMY_STATE) == 1);

            press.removeExtra(level, dummy);
            BlockState ordinary = level.getBlockState(dummy);
            check("removeExtra_preserves_outer_true", BlockDummyable.safeRem
                    && ordinary.is(press) && ordinary.getValue(BlockDummyable.DUMMY_STATE) == 0);

            BlockPos legacy = ORIGIN.offset(4, 0, 0);
            MultiblockUtil.fillSpace(level, legacy, SINGLE_UP, press, Direction.NORTH);
            check("legacy_fillSpace_preserves_outer_true", BlockDummyable.safeRem
                    && level.getBlockState(legacy.above()).is(press));

            boolean drilled = press.onScrew(level, null, legacy.above(), Direction.UP,
                    0F, 0F, 0F, IToolable.ToolType.HAND_DRILL);
            check("press_drill_preserves_outer_true", drilled && BlockDummyable.safeRem
                    && level.getBlockState(legacy.above()).isAir());

            BlockDummyable pumpjack = (BlockDummyable) ModBlocks.MACHINE_PUMPJACK.get();
            level.setBlock(PUMP, pumpjack.getCoreState(Direction.NORTH), 3);
            boolean pumpPlaced = pumpjack.placeMultiblock(level, PUMP, Direction.NORTH);
            check("pumpjack_preserves_outer_true", pumpPlaced && BlockDummyable.safeRem);

            checkException("fillRegion_exception_restores_true", true,
                    () -> MultiblockUtil.fillRegion(null, ORIGIN, SINGLE_UP, Direction.NORTH, press));
            checkException("fillSpace_exception_restores_true", true,
                    () -> MultiblockUtil.fillSpace(null, ORIGIN, SINGLE_UP, press, Direction.NORTH));
            checkException("fillRegion_exception_restores_false", false,
                    () -> MultiblockUtil.fillRegion(null, ORIGIN, SINGLE_UP, Direction.NORTH, press));
            checkException("fillSpace_exception_restores_false", false,
                    () -> MultiblockUtil.fillSpace(null, ORIGIN, SINGLE_UP, press, Direction.NORTH));
        } finally {
            // Never leak the global flag into the following test, including failures.
            BlockDummyable.setSafeRem(true);
            try {
                clearArea(ORIGIN, 7, 6, 7);
                clearArea(PUMP, 10, 12, 10);
            } finally {
                BlockDummyable.setSafeRem(initialSafeRem);
            }
        }

        check("global_state_restored", BlockDummyable.safeRem == initialSafeRem);
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private void checkException(String name, boolean outerValue, Runnable operation) {
        BlockDummyable.setSafeRem(outerValue);
        boolean thrown = false;
        try {
            operation.run();
        } catch (NullPointerException expected) {
            thrown = true;
        }
        check(name, thrown && BlockDummyable.safeRem == outerValue);
    }
}
