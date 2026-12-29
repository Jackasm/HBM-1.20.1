package com.hbm_addons.test;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineFractionTower;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Фракционатор Oil 6 (#246, P8): тяжёлая нефть -> битум и смазка. */
public class FractionTowerTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int RUN_TICKS = 25;

    private TileEntityMachineFractionTower tower;
    private int ticks;

    public FractionTowerTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (tower == null) {
            tower = new TileEntityMachineFractionTower(POS, Blocks.AIR.defaultBlockState());
            tower.setLevel(level);
            tower.tanks[0].setType(Fluids.HEAVYOIL.get());
            tower.tanks[0].setFill(1_000);
            return false;
        }

        if (ticks++ < RUN_TICKS) {
            tower.tick();
            return false;
        }

        check("bitumen_out", tower.tanks[1].getTankType() == Fluids.BITUMEN.get() && tower.tanks[1].getFill() > 0);
        check("smear_out", tower.tanks[2].getTankType() == Fluids.SMEAR.get() && tower.tanks[2].getFill() > 0);
        check("input_consumed", tower.tanks[0].getFill() < 1_000);

        info("heavy_left", tower.tanks[0].getFill());
        info("bitumen", tower.tanks[1].getFill());
        info("smear", tower.tanks[2].getFill());

        metric("bitumen", tower.tanks[1].getFill());
        metric("smear", tower.tanks[2].getFill());

        tower.setRemoved();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}