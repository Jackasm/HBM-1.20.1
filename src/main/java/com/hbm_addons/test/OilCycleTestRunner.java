package com.hbm_addons.test;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer;
import com.hbm.tileentity.machine.oil.TileEntityMachineFractionTower;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * Полный цикл нефти (#246, P8): HOTOIL → refinery → фракционатор и риформинг.
 *
 * <p>Машины соединены напрямую в тесте: выход refinery (тяжёлая нефть и нафта)
 * скармливается фракционатору и риформингу. Проверяются не «примерно», а
 * конкретные объёмы эталонных пропорций.</p>
 */
public class OilCycleTestRunner extends TestRunner {

    private static final BlockPos POS = new BlockPos(8, 250, 8);
    private static final int FRACTION_TICKS = 60;
    private static final int REFORM_TICKS = 10;

    private TileEntityMachineRefinery refinery;
    private TileEntityMachineFractionTower tower;
    private TileEntityMachineCatalyticReformer reformer;
    private int stage;
    private int ticks;

    public OilCycleTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        switch (stage) {
            case 0 -> {
                refinery = new TileEntityMachineRefinery(POS, Blocks.AIR.defaultBlockState());
                refinery.setLevel(level);
                refinery.setPower(TileEntityMachineRefinery.MAX_POWER);
                refinery.tanks[0].setType(Fluids.HOTOIL.get());
                refinery.tanks[0].setFill(1_000);
                for (int i = 0; i < 10; i++) {
                    refinery.setPower(TileEntityMachineRefinery.MAX_POWER);
                    refinery.tick();
                }
                check("refinery_heavy", refinery.tanks[1].getFill() == 500);
                check("refinery_naphtha", refinery.tanks[2].getFill() == 250);
                info("heavy", refinery.tanks[1].getFill());
                info("naphtha", refinery.tanks[2].getFill());
                stage = 1;
                return false;
            }
            case 1 -> {
                tower = new TileEntityMachineFractionTower(POS, Blocks.AIR.defaultBlockState());
                tower.setLevel(level);
                tower.tanks[0].setType(Fluids.HEAVYOIL.get());
                tower.tanks[0].setFill(refinery.tanks[1].getFill());
                stage = 2;
                return false;
            }
            case 2 -> {
                tower.tick();
                if (ticks++ < FRACTION_TICKS) return false;
                check("fraction_bitumen", tower.tanks[1].getFill() == 150);
                check("fraction_smear", tower.tanks[2].getFill() == 350);
                info("bitumen", tower.tanks[1].getFill());
                info("smear", tower.tanks[2].getFill());
                ticks = 0;
                stage = 3;
                return false;
            }
            case 3 -> {
                reformer = new TileEntityMachineCatalyticReformer(POS, Blocks.AIR.defaultBlockState());
                reformer.setLevel(level);
                reformer.setPower(TileEntityMachineCatalyticReformer.MAX_POWER);
                reformer.tanks[0].setType(Fluids.NAPHTHA.get());
                reformer.tanks[0].setFill(refinery.tanks[2].getFill());
                reformer.getItemHandler().setStackInSlot(10, new ItemStack(ModItems.CATALYTIC_CONVERTER.get()));
                for (int i = 0; i < REFORM_TICKS; i++) {
                    reformer.setPower(TileEntityMachineCatalyticReformer.MAX_POWER);
                    reformer.tick();
                }
                check("reformer_reformate", reformer.tanks[1].getFill() == 100);
                check("reformer_hydrogen", reformer.tanks[3].getFill() == 20);
                info("reformate", reformer.tanks[1].getFill());
                info("hydrogen", reformer.tanks[3].getFill());
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
            default -> {
                return true;
            }
        }
    }
}