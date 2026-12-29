package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Нефтепереработка Oil 1 (#246, P4): HOTOIL → четыре фракции плюс сера.
 *
 * <p>10 операций по 100 мБ: 500 / 250 / 150 / 100 мБ фракций и один твёрдый
 * предмет на выходе. Числа — эталон 1.7.10, сценарий проверяет их напрямую,
 * без мира и ГУИ.</p>
 */
public class RefineryTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int OPS = 10;

    public RefineryTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        BlockState state = Blocks.AIR.defaultBlockState();
        TileEntityMachineRefinery refinery = new TileEntityMachineRefinery(POS, state);
        refinery.setLevel(level);
        refinery.setPower(TileEntityMachineRefinery.MAX_POWER);

        refinery.tanks[0].setType(Fluids.HOTOIL.get());
        refinery.tanks[0].setFill(100 * OPS);

        for (int i = 0; i < OPS; i++) {
            refinery.transferPower(TileEntityMachineRefinery.POWER_PER_OP);
            refinery.tick();
        }

        check("input_consumed", refinery.tanks[0].getFill() == 0);
        check("heavyoil", refinery.tanks[1].getFill() == 500
                && refinery.tanks[1].getTankType() == Fluids.HEAVYOIL.get());
        check("naphtha", refinery.tanks[2].getFill() == 250
                && refinery.tanks[2].getTankType() == Fluids.NAPHTHA.get());
        check("lightoil", refinery.tanks[3].getFill() == 150
                && refinery.tanks[3].getTankType() == Fluids.LIGHTOIL.get());
        check("petroleum", refinery.tanks[4].getFill() == 100
                && refinery.tanks[4].getTankType() == Fluids.PETROLEUM.get());
        check("solid_sulfur", refinery.getItemHandler().getStackInSlot(11).is(ModItems.SULFUR.get()));

        info("heavy", refinery.tanks[1].getFill());
        info("naphtha", refinery.tanks[2].getFill());
        info("light", refinery.tanks[3].getFill());
        info("petro", refinery.tanks[4].getFill());
        info("solid", refinery.getItemHandler().getStackInSlot(11));

        metric("heavy", refinery.tanks[1].getFill());
        metric("naphtha", refinery.tanks[2].getFill());
        metric("light", refinery.tanks[3].getFill());
        metric("petro", refinery.tanks[4].getFill());

        refinery.setRemoved();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}
