package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.machine.oil.TileEntityMachineOilWell;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Временный: вышка должна истощать весь связанный пласт, а не столбец под трубой. */
public class OilWellDepositTestRunner extends TestRunner {
    private static final BlockPos CENTER = new BlockPos(100, 100, 100);

    public OilWellDepositTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        clearArea(CENTER, 4, 4, 4);
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                for (int dz = -1; dz <= 1; dz++)
                    level.setBlock(CENTER.offset(dx, dy, dz), ModBlocks.ORE_OIL.get().defaultBlockState(), 2);

        TileEntityMachineOilWell well = new TileEntityMachineOilWell(CENTER, level.getBlockState(CENTER));
        well.setLevel(level);
        well.trySuck(CENTER);
        int afterOne = well.tanks[0].getFill();
        for (int i = 0; i < 5000; i++) {
            well.trySuck(CENTER);
        }

        int remaining = 0;
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                for (int dz = -1; dz <= 1; dz++)
                    if (level.getBlockState(CENTER.offset(dx, dy, dz)).is(ModBlocks.ORE_OIL.get())) remaining++;

        info("after_one_oil", afterOne);
        info("remaining_oil", remaining);
        metric("after_one_oil", afterOne);
        metric("remaining_oil", remaining);
        finish(afterOne == 500 && remaining == 0);
        return true;
    }
}
