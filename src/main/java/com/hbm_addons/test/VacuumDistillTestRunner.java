package com.hbm_addons.test;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Вакуумная переработка Oil 3 (#246, P6): доли фракций и расход питания. */
public class VacuumDistillTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int OPS = 10;

    public VacuumDistillTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        var be = new TileEntityMachineVacuumDistill(ModTileEntity.MACHINE_VACUUM_DISTILL.get(), POS,
                Blocks.AIR.defaultBlockState());
        be.setLevel(level);
        be.setPower(TileEntityMachineVacuumDistill.MAX_POWER);
        be.tanks[0].setType(Fluids.OIL.get());
        be.tanks[0].setFill(100 * OPS);

        for (int i = 0; i < OPS; i++) {
            be.tick();
        }

        check("input_consumed", be.tanks[0].getFill() == 0);
        check("heavy_vacuum", be.tanks[1].getFill() == 400
                && be.tanks[1].getTankType() == Fluids.HEAVYOIL_VACUUM.get());
        check("reformate", be.tanks[2].getFill() == 250);
        check("light_vacuum", be.tanks[3].getFill() == 200);
        check("sourgas", be.tanks[4].getFill() == 150);

        info("heavy", be.tanks[1].getFill());
        info("reformate", be.tanks[2].getFill());
        info("light", be.tanks[3].getFill());
        info("sour", be.tanks[4].getFill());
        info("power", be.getPower());

        metric("heavy", be.tanks[1].getFill());
        metric("sour", be.tanks[4].getFill());

        be.setRemoved();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}