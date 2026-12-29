package com.hbm_addons.test;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Каталитический риформинг Oil 5 (#246, P7): нафта -> реформат, петролей, водород. */
public class ReformerTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int OPS = 10;

    public ReformerTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        var be = new TileEntityMachineCatalyticReformer(ModTileEntity.MACHINE_CATALYTIC_REFORMER.get(), POS,
                Blocks.AIR.defaultBlockState());
        be.setLevel(level);
        be.setPower(TileEntityMachineCatalyticReformer.MAX_POWER);
        be.tanks[0].setType(Fluids.NAPHTHA.get());
        be.tanks[0].setFill(100 * OPS);
        be.getItemHandler().setStackInSlot(10, new ItemStack(ModItems.CATALYTIC_CONVERTER.get()));

        for (int i = 0; i < OPS; i++) be.tick();

        check("reformate_out", be.tanks[1].getTankType() == Fluids.REFORMATE.get() && be.tanks[1].getFill() == 500);
        check("petroleum_out", be.tanks[2].getFill() == 150);
        check("hydrogen_out", be.tanks[3].getFill() == 100);
        check("power_spent", be.getPower() < TileEntityMachineCatalyticReformer.MAX_POWER);

        info("reformate", be.tanks[1].getFill());
        info("petroleum", be.tanks[2].getFill());
        info("hydrogen", be.tanks[3].getFill());
        info("power", be.getPower());

        metric("reformate", be.tanks[1].getFill());
        metric("hydrogen", be.tanks[3].getFill());

        be.setRemoved();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}