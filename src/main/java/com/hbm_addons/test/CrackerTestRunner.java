package com.hbm_addons.test;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticCracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Крекинг (#246, P5): 100 мБ входа + 200 мБ пара → выходы и отработанный пар.
 *
 * <p>Стенд без блока: тикает машину на серверных тиках, потому что крекер
 * работает раз в 5 тиков по игровому времени, как в эталоне.</p>
 */
public class CrackerTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int RUN_TICKS = 20;

    private TileEntityMachineCatalyticCracker cracker;
    private int runTicks;

    public CrackerTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (cracker == null) {
            BlockState state = Blocks.AIR.defaultBlockState();
            cracker = new TileEntityMachineCatalyticCracker(POS, state);
            cracker.setLevel(level);
            check("be_type_is_cracker", cracker.getType() == ModTileEntity.MACHINE_CATALYTIC_CRACKER.get());
            cracker.tanks[0].setType(Fluids.OIL.get());
            cracker.tanks[0].setFill(1_000);
            cracker.tanks[1].setType(Fluids.STEAM.get());
            cracker.tanks[1].setFill(2_000);
            return false;
        }

        if (runTicks++ < RUN_TICKS) {
            cracker.tick();
            return false;
        }

        check("crackoil_out", cracker.tanks[2].getTankType() == Fluids.CRACKOIL.get()
                && cracker.tanks[2].getFill() > 0);
        check("petroleum_out", cracker.tanks[3].getTankType() == Fluids.PETROLEUM.get()
                && cracker.tanks[3].getFill() > 0);
        check("spentsteam_out", cracker.tanks[4].getTankType() == Fluids.SPENTSTEAM.get()
                && cracker.tanks[4].getFill() > 0);
        check("steam_consumed", cracker.tanks[1].getFill() < 2_000);
        // На 100 мБ входа приходится 80 мБ CRACKOIL и 20 мБ PETROLEUM.
        check("ratio", cracker.tanks[2].getFill() == cracker.tanks[3].getFill() * 4);

        info("crackoil", cracker.tanks[2].getFill());
        info("petroleum", cracker.tanks[3].getFill());
        info("spent", cracker.tanks[4].getFill());
        info("steam_left", cracker.tanks[1].getFill());

        metric("crackoil", cracker.tanks[2].getFill());
        metric("petroleum", cracker.tanks[3].getFill());

        cracker.setRemoved();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}
