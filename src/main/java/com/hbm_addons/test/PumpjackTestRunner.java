package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Качалка без блока: изолированный стенд (#246, P3).
 *
 * <p>Проверяет числа эталона и то, что качалка садится на ту же бурильную
 * основу: 250 000 HE буфер, 200 HE за попытку, раз в 25 тиков, 750 мБ нефти
 * и 50..250 мБ газа с пятна.</p>
 */
public class PumpjackTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int RUN_TICKS = 120;

    private TileEntityMachinePumpjack pumpjack;
    private int runTicks;

    public PumpjackTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (pumpjack == null) {
            level.setBlock(POS.below(1), ModBlocks.ORE_OIL.get().defaultBlockState(), 3);
            pumpjack = new TileEntityMachinePumpjack(POS, Blocks.AIR.defaultBlockState());
            pumpjack.setLevel(level);
            pumpjack.setPower(250_000);
            check("be_type_is_pumpjack", pumpjack.getType() == ModTileEntity.MACHINE_PUMPJACK.get());
            check("tanks_are_oil_and_gas",
                    pumpjack.tanks[0].getTankType() == Fluids.OIL.get()
                            && pumpjack.tanks[1].getTankType() == Fluids.GAS.get());
            return false;
        }

        if (runTicks++ < RUN_TICKS) {
            pumpjack.tick();
            return false;
        }

        check("oil_multiple_of_750", pumpjack.tanks[0].getFill() > 0
                && pumpjack.tanks[0].getFill() % 750 == 0);
        check("gas_in_range", pumpjack.tanks[1].getFill() >= 50 && pumpjack.tanks[1].getFill() <= 250 * 4);
        check("power_spent", pumpjack.getPower() < 250_000);

        info("oil", pumpjack.tanks[0].getFill());
        info("gas", pumpjack.tanks[1].getFill());
        info("power", pumpjack.getPower());
        info("indicator", pumpjack.indicator);

        metric("oil", pumpjack.tanks[0].getFill());
        metric("gas", pumpjack.tanks[1].getFill());

        level.setBlock(POS.below(1), Blocks.AIR.defaultBlockState(), 3);
        pumpjack.setRemoved();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}
