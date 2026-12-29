package com.hbm_addons.test;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Гидроочистка Oil 4 (#246, P7): OIL + H2 -> OIL_DS + SOURGAS. */
public class HydrotreaterTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int OPS = 10;

    private TileEntityMachineHydrotreater be;
    private int ticks;

    public HydrotreaterTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (be == null) {
            be = new TileEntityMachineHydrotreater(ModTileEntity.MACHINE_HYDROTREATER.get(), POS,
                    Blocks.AIR.defaultBlockState());
            be.setLevel(level);
            be.setPower(TileEntityMachineHydrotreater.MAX_POWER);
            be.tanks[0].setType(Fluids.OIL.get());
            be.tanks[0].setFill(100 * OPS);
            be.tanks[1].setType(Fluids.HYDROGEN.get());
            be.tanks[1].setFill(5 * OPS);
            be.getItemHandler().setStackInSlot(10, new ItemStack(ModItems.CATALYTIC_CONVERTER.get()));
            check("catalyst_required", be.getItemHandler().getStackInSlot(10).is(ModItems.CATALYTIC_CONVERTER.get()));
            return false;
        }

        if (ticks++ < OPS * 2) {
            be.tick();
            return false;
        }

        check("oil_ds_out", be.tanks[2].getTankType() == Fluids.OIL_DS.get() && be.tanks[2].getFill() > 0);
        check("sourgas_out", be.tanks[3].getFill() > 0);
        check("hydrogen_spent", be.tanks[1].getFill() < 5 * OPS);

        info("oil", be.tanks[0].getFill());
        info("oil_ds", be.tanks[2].getFill());
        info("sourgas", be.tanks[3].getFill());
        info("hydrogen", be.tanks[1].getFill());

        metric("oil_ds", be.tanks[2].getFill());
        metric("sourgas", be.tanks[3].getFill());

        be.setRemoved();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}