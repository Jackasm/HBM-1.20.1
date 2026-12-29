package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import com.hbm.inventory.recipes.ElectrolyserMetalRecipes;
import com.hbm.inventory.recipes.OreClusterRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

/**
 * #341: логика электролизёра — жидкостный и металлический режимы.
 *
 * <p>Проверяет наборы рецептов, разложение воды на водород и кислород,
 * расход энергии и жидкости, а также металлический режим: кристалл железа даёт
 * расплав железа и титана плюс твёрдый побочный продукт, кислота расходуется.</p>
 */
public class ElectrolyserLogicTestRunner extends TestRunner {

    private final FakePlayer player;
    private final BlockDummyable machine = (BlockDummyable) ModBlocks.MACHINE_ELECTROLYSER.get();

    public ElectrolyserLogicTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "electrolyser_logic"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount < 5) return false;

        metric("fluid_recipes", ElectrolyserFluidRecipes.recipes().size());
        metric("metal_recipes", ElectrolyserMetalRecipes.recipes().size());
        check("fluid_recipes_loaded", ElectrolyserFluidRecipes.recipes().size() == 8);
        check("metal_recipes_loaded", ElectrolyserMetalRecipes.recipes().size() == 43);
        OreClusterRecipes.forEachAlias((crystal, cluster) -> {
            var expected = ElectrolyserMetalRecipes.getRecipe(new ItemStack(crystal));
            check("metal_" + cluster.getDescriptionId(), expected != null
                    && expected.equals(ElectrolyserMetalRecipes.getRecipe(new ItemStack(cluster))));
        });

        check("chunk_ilmenite_registered", ModItems.CHUNK_ORE_ILMENITE.get().getDescriptionId().endsWith("chunk_ore_ilmenite"));
        var aluminium = ElectrolyserMetalRecipes.getRecipe(new ItemStack(ModItems.CRYSTAL_ALUMINIUM.get()));
        check("aluminium_cryolite_byproduct", aluminium != null && java.util.Arrays.stream(aluminium.byproducts())
                .anyMatch(stack -> stack.is(ModItems.CHUNK_ORE_CRYOLITE.get()) && stack.getCount() == 4));
        testFluidContainers();
        testUpgradeUsage();
        testFluidMode();
        testMetalMode();

        boolean ok = true;
        for (CheckResult result : checks) {
            if (!result.pass) { ok = false; break; }
        }
        finish(ok);
        return true;
    }

    private TileEntityElectrolyser place(BlockPos spot) {
        clearArea(spot.below(5), 18, 16, 18);
        BlockState state = machine.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.NORTH);
        player.setYRot(180.0F);
        player.setXRot(0.0F);
        level.setBlock(spot, state, 3);
        machine.setPlacedBy(level, spot, state, player, new ItemStack(machine));

        BlockPos core = spot.relative(Direction.NORTH, -machine.getZOffset()).above(machine.getHeightOffset());
        return level.getBlockEntity(core) instanceof TileEntityElectrolyser electrolyser ? electrolyser : null;
    }

    /** Канистры: бак 2 разливается в пустой баллон, полный баллон заливает бак 0. */
    private void testFluidContainers() {
        TileEntityElectrolyser electrolyser = place(new BlockPos(8, 200, -60));
        if (electrolyser == null) {
            check("container:placed", false);
            return;
        }

        electrolyser.getTank(2).setType(Fluids.OXYGEN.get());
        electrolyser.getTank(2).setFill(10_000);
        electrolyser.getItemHandler().insertItem(9, new ItemStack(ModItems.TANK_STEEL.get()), false);
        electrolyser.tick();
        metric("container:slot9", electrolyser.getItemHandler().getStackInSlot(9).getDescriptionId());
        metric("container:slot10", electrolyser.getItemHandler().getStackInSlot(10).getDescriptionId());
        metric("container:tank2", electrolyser.getTank(2).getFill());
        metric("container:tank2_type", electrolyser.getTank(2).getTankType().getName());
        check("container:unload_to_barrel", electrolyser.getItemHandler().getStackInSlot(10)
                .is(com.hbm.blocks.ModBlocks.LOX_BARREL.get().asItem()));
        check("container:unload_reduced", electrolyser.getTank(2).getFill() < 10_000);
        metric("container:tank_after_unload", electrolyser.getTank(2).getFill());

        electrolyser.getTank(0).setType(Fluids.OXYGEN.get());
        electrolyser.getTank(0).setFill(0);
        electrolyser.getItemHandler().extractItem(10, 1, false);
        electrolyser.getItemHandler().insertItem(5,
                new ItemStack(com.hbm.blocks.ModBlocks.LOX_BARREL.get().asItem()), false);
        electrolyser.tick();
        check("container:load_from_barrel", electrolyser.getTank(0).getFill() > 0);
        check("container:load_returns_tank", electrolyser.getItemHandler().getStackInSlot(6)
                .is(ModItems.TANK_STEEL.get()));
        metric("container:tank_after_load", electrolyser.getTank(0).getFill());
    }

    /** Апгрейды: POWER снижает расход на четверть за уровень, SPEED повышает на столько же. */
    private void testUpgradeUsage() {
        TileEntityElectrolyser electrolyser = place(new BlockPos(8, 200, 60));
        if (electrolyser == null) {
            check("upgrade:placed", false);
            return;
        }
        electrolyser.getTank(0).setType(Fluids.WATER.get());
        electrolyser.getTank(0).setFill(4_000);
        electrolyser.setPower(1_000_000L);

        electrolyser.getItemHandler().insertItem(1, new ItemStack(ModItems.UPGRADE_POWER_1.get()), false);
        electrolyser.tick();
        check("upgrade:power_reduces", electrolyser.usageFluid == 7_500);
        metric("upgrade:power_usage", electrolyser.usageFluid);

        electrolyser.getItemHandler().extractItem(1, 1, false);
        electrolyser.getItemHandler().insertItem(1, new ItemStack(ModItems.UPGRADE_SPEED_1.get()), false);
        electrolyser.tick();
        check("upgrade:speed_increases", electrolyser.usageFluid == 20_000);
        metric("upgrade:speed_usage", electrolyser.usageFluid);
    }

    private void testFluidMode() {
        TileEntityElectrolyser electrolyser = place(new BlockPos(8, 200, 8));
        check("fluid:placed", electrolyser != null);
        if (electrolyser == null) return;

        electrolyser.getTank(0).setType(Fluids.WATER.get());
        electrolyser.getTank(0).setFill(4_000);
        electrolyser.setPower(1_000_000L);

        int duration = electrolyser.getDurationFluid();
        metric("fluid:duration", duration);
        for (int i = 0; i < duration + 2; i++) electrolyser.tick();

        check("fluid:water_consumed", electrolyser.getTank(0).getFill() == 2_000);
        check("fluid:hydrogen", electrolyser.getTank(1).getTankType() == Fluids.HYDROGEN.get()
                && electrolyser.getTank(1).getFill() == 200);
        check("fluid:oxygen", electrolyser.getTank(2).getTankType() == Fluids.OXYGEN.get()
                && electrolyser.getTank(2).getFill() == 200);
        metric("fluid:power", electrolyser.getPower());
    }

    private void testMetalMode() {
        TileEntityElectrolyser electrolyser = place(new BlockPos(80, 200, 8));
        check("metal:placed", electrolyser != null);
        if (electrolyser == null) return;

        electrolyser.getItemHandler().insertItem(14, new ItemStack(ModItems.CRYSTAL_IRON.get()), false);
        electrolyser.getTank(3).setType(Fluids.NITRIC_ACID.get());
        electrolyser.getTank(3).setFill(1_000);
        electrolyser.setPower(1_000_000L);

        int duration = electrolyser.getDurationMetal();
        metric("metal:duration", duration);
        for (int i = 0; i < duration + 2; i++) electrolyser.tick();

        check("metal:crystal_consumed", electrolyser.getItemHandler().getStackInSlot(14).isEmpty());
        check("metal:left_iron", electrolyser.leftStack != null
                && electrolyser.leftStack.material == com.hbm.inventory.material.Mats.MAT_IRON
                && electrolyser.leftStack.amount == MaterialShapes.INGOT.q(6));
        check("metal:right_titanium", electrolyser.rightStack != null
                && electrolyser.rightStack.material == com.hbm.inventory.material.Mats.MAT_TITANIUM
                && electrolyser.rightStack.amount == MaterialShapes.INGOT.q(2));
        check("metal:byproduct", electrolyser.getItemHandler().getStackInSlot(15)
                .is(ModItems.POWDER_LITHIUM_TINY.get()));
        check("metal:acid_consumed", electrolyser.getTank(3).getFill() == 900);
        metric("metal:power", electrolyser.getPower());
    }
}
