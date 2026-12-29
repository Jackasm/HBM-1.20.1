package com.hbm_addons.test;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockTallPlant;
import com.hbm.blocks.machine.MachineThresher;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.AnvilRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityMachineAutosaw;
import com.hbm.tileentity.machine.TileEntityMachineThresher;
import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayerFactory;

public final class FieldHarvestTestRunner extends TestRunner {
    private static final BlockPos MACHINE = new BlockPos(0, 290, 0);
    private static final BlockPos SAW = MACHINE.south(7);
    private static final BlockPos CHERRY = SAW.east(6);
    private static final BlockPos SAW_BAMBOO = SAW.south(4);
    private TileEntityMachineThresher thresher;
    private BlockPos ripe;
    private BlockPos immature;

    public FieldHarvestTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount == 1) {
            clearArea(MACHINE, 8, 4, 13);
            level.getEntitiesOfClass(ItemEntity.class, new AABB(MACHINE).inflate(16)).forEach(ItemEntity::discard);
            for (int z = 1; z <= 5; z++) level.setBlockAndUpdate(MACHINE.south(z).below(), Blocks.STONE.defaultBlockState());
            var block = (MachineThresher) ModBlocks.MACHINE_THRESHER.get();
            placeCore(MACHINE, block.defaultBlockState().setValue(MachineThresher.FACING, Direction.NORTH));
            thresher = (TileEntityMachineThresher) level.getBlockEntity(MACHINE);
            thresher.getTankToPaste().setFill(30);
            check("thresher_lateral_fuel_ports", thresher.canConnect(Fluids.COALCREOSOTE.get(), Direction.EAST)
                    && thresher.canConnect(Fluids.WOODOIL.get(), Direction.WEST)
                    && !thresher.canConnect(Fluids.ETHANOL.get(), Direction.NORTH)
                    && !thresher.canConnect(Fluids.WATER.get(), Direction.EAST));

            var wheat = (CropBlock) Blocks.WHEAT;
            ripe = MACHINE.north(6);
            immature = ripe.east();
            plant(ripe, wheat.getStateForAge(7), Blocks.FARMLAND);
            plant(immature, wheat.getStateForAge(2), Blocks.FARMLAND);
            var carrot = (CropBlock) Blocks.CARROTS;
            var carrotPos = MACHINE.east(4);
            plant(carrotPos, carrot.getStateForAge(7), Blocks.FARMLAND);
            thresher.harvestAt(level, carrotPos);
            check("carrot_replanted", level.getBlockState(carrotPos).equals(carrot.getStateForAge(0)));
            var wart = MACHINE.east(5);
            plant(wart, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, 3), Blocks.SOUL_SAND);
            thresher.harvestAt(level, wart);
            check("wart_replanted", level.getBlockState(wart).is(Blocks.NETHER_WART)
                    && level.getBlockState(wart).getValue(NetherWartBlock.AGE) == 0);

            var bamboo = MACHINE.east(6);
            plant(bamboo, Blocks.BAMBOO.defaultBlockState(), Blocks.DIRT);
            level.setBlockAndUpdate(bamboo.above(), Blocks.BAMBOO.defaultBlockState());
            level.setBlockAndUpdate(bamboo.above(2), Blocks.BAMBOO.defaultBlockState());
            thresher.harvestAt(level, bamboo.above());
            check("bamboo_base_preserved", level.getBlockState(bamboo).is(Blocks.BAMBOO)
                    && level.isEmptyBlock(bamboo.above()) && level.isEmptyBlock(bamboo.above(2)));

            var bush = MACHINE.east(7);
            plant(bush, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3), Blocks.DIRT);
            thresher.harvestAt(level, bush);
            check("berry_bush_regrows", level.getBlockState(bush).getValue(SweetBerryBushBlock.AGE) == 1);
            var vines = MACHINE.east(8);
            level.setBlockAndUpdate(vines.above(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(vines, Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.BERRIES, true));
            thresher.harvestAt(level, vines);
            check("glow_berries_preserve_vine", level.getBlockState(vines).is(Blocks.CAVE_VINES)
                    && !level.getBlockState(vines).getValue(BlockStateProperties.BERRIES));

            var willow = MACHINE.west(4);
            var willowBlock = ModBlocks.PLANT_TALL_CD4.get();
            level.setBlockAndUpdate(willow.below(), Blocks.DIRT.defaultBlockState());
            level.setBlock(willow, willowBlock.defaultBlockState().setValue(BlockTallPlant.HALF, DoubleBlockHalf.LOWER), 2);
            level.setBlockAndUpdate(willow.above(), willowBlock.defaultBlockState().setValue(BlockTallPlant.HALF, DoubleBlockHalf.UPPER));
            thresher.harvestAt(level, willow);
            check("willow_uses_port_drops", level.isEmptyBlock(willow) && level.isEmptyBlock(willow.above())
                    && stored(thresher, ModItems.PLANT_ITEM_MUSTARDWILLOW.get()));

            var sawBlock = ModBlocks.MACHINE_AUTOSAW.get();
            placeCore(SAW, sawBlock.defaultBlockState());
            var saw = (TileEntityMachineAutosaw) level.getBlockEntity(SAW);
            saw.getTankToPaste().setFill(30);
            check("autosaw_duct_connections", java.util.Arrays.stream(Direction.values()).allMatch(side ->
                    Library.canConnectFluid(level, SAW, side, Fluids.WOODOIL.get())
                            && !Library.canConnectFluid(level, SAW, side, Fluids.WATER.get())));
            plant(SAW_BAMBOO, Blocks.BAMBOO.defaultBlockState(), Blocks.DIRT);
            level.setBlockAndUpdate(SAW_BAMBOO.above(), Blocks.BAMBOO.defaultBlockState());
            plant(CHERRY, Blocks.CHERRY_LOG.defaultBlockState(), Blocks.DIRT);
            level.setBlockAndUpdate(CHERRY.above(), Blocks.CHERRY_LOG.defaultBlockState());
            level.setBlockAndUpdate(CHERRY.above(2).east(), Blocks.CHERRY_LOG.defaultBlockState());
            level.setBlockAndUpdate(CHERRY.above(3).east(), Blocks.CHERRY_LEAVES.defaultBlockState());
            level.setBlockAndUpdate(CHERRY.above(3).east(2), Blocks.CHERRY_LEAVES.defaultBlockState());
            level.setBlockAndUpdate(CHERRY.above(2).east().south(), Blocks.CHERRY_LEAVES.defaultBlockState());
            level.setBlockAndUpdate(CHERRY.above(3).west(), Blocks.CHERRY_LEAVES.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
            level.setBlockAndUpdate(CHERRY.above(3).east(3), Blocks.BIRCH_LOG.defaultBlockState());
            check("autosaw_wood_only", TileEntityMachineAutosaw.canSaw(Blocks.CHERRY_LOG.defaultBlockState())
                    && TileEntityMachineAutosaw.canSaw(Blocks.MANGROVE_ROOTS.defaultBlockState())
                    && !TileEntityMachineAutosaw.canSaw(wheat.getStateForAge(7))
                    && !TileEntityMachineAutosaw.canSaw(Blocks.BAMBOO.defaultBlockState())
                    && !TileEntityMachineAutosaw.canSaw(Blocks.TORCHFLOWER.defaultBlockState()));
            check("thresher_anvil_recipe", AnvilRecipes.constructionRecipes.stream().anyMatch(recipe ->
                    recipe.getDisplay().is(ModItems.MACHINE_THRESHER.get()) && recipe.isTierValid(2)
                            && recipe.input.stream().map(input -> input.getStackSize()).toList().equals(java.util.List.of(8, 12, 2, 1))));
        }
        if (tickCount == 90) {
            var player = FakePlayerFactory.getMinecraft(level);
            var block = (MachineThresher) ModBlocks.MACHINE_THRESHER.get();
            check("swept_harvest_replanted", level.getBlockState(ripe).is(Blocks.WHEAT)
                    && !((CropBlock) Blocks.WHEAT).isMaxAge(level.getBlockState(ripe)));
            check("swept_harvest_skips_immature", level.getBlockState(immature).is(Blocks.WHEAT)
                    && level.getBlockState(immature).getValue(CropBlock.AGE) >= 2);
            check("swept_harvest_stores_wheat", stored(thresher, Items.WHEAT));
            check("engine_uses_fuel", thresher.getTankToPaste().getFill() < 30);
            check("screwdriver_pauses", block.onScrew(level, player, MACHINE, Direction.UP, 0, 0, 0,
                    IToolable.ToolType.SCREWDRIVER) && thresher.suspended);
            var restored = new TileEntityMachineThresher(MACHINE, thresher.getBlockState());
            restored.load(thresher.saveWithoutMetadata());
            check("thresher_persists", restored.suspended
                    && restored.getTankToPaste().getFill() == thresher.getTankToPaste().getFill());
        }
        if (tickCount == 95) {
            var id = com.hbm.items.fluid.ItemFluidID.createForFluid(Fluids.ETHANOL.get());
            check("fuel_identifier_accepts_only_fuel", thresher.acceptsIdentifier(id)
                    && !thresher.acceptsIdentifier(com.hbm.items.fluid.ItemFluidID.createForFluid(Fluids.WATER.get())));
            thresher.storage.setStackInSlot(11, id);
        }
        if (tickCount == 120) {
            check("fuel_identifier_preserves_existing_fuel", thresher.getTankToPaste().getTankType() == Fluids.WOODOIL.get()
                    && thresher.getTankToPaste().getFill() > 0);
            thresher.getTankToPaste().setFill(0);
        }
        if (tickCount == 145) {
            check("fuel_identifier_switches_empty_tank", thresher.getTankToPaste().getTankType() == Fluids.ETHANOL.get());
            var menu = thresher.createMenu(1, FakePlayerFactory.getMinecraft(level).getInventory(), FakePlayerFactory.getMinecraft(level));
            check("field_menu_has_twelve_machine_slots", menu.slots.size() == 48 && !menu.getSlot(10).mayPlace(
                    new net.minecraft.world.item.ItemStack(Items.WHEAT)));
        }
        if (tickCount == 380) {
            check("autosaw_fells_and_replants_cherry", level.getBlockState(CHERRY).is(Blocks.CHERRY_SAPLING)
                    && level.isEmptyBlock(CHERRY.above()) && level.isEmptyBlock(CHERRY.above(2).east()));
            var saw = (TileEntityMachineAutosaw) level.getBlockEntity(SAW);
            check("autosaw_cuts_canopy", level.isEmptyBlock(CHERRY.above(2).east().south()));
            check("autosaw_leaves_neighbor_canopy", level.getBlockState(CHERRY.above(3).east(2)).is(Blocks.CHERRY_LEAVES)
                    && level.getBlockState(CHERRY.above(3).east(3)).is(Blocks.BIRCH_LOG));
            check("autosaw_stores_logs", stored(saw, Blocks.CHERRY_LOG.asItem()));
            check("autosaw_leaves_bamboo_for_thresher", level.getBlockState(SAW_BAMBOO).is(Blocks.BAMBOO)
                    && level.getBlockState(SAW_BAMBOO.above()).is(Blocks.BAMBOO) && !stored(saw, Items.BAMBOO));
            finish(checks.stream().allMatch(result -> result.pass));
            return true;
        }
        return false;
    }

    private static boolean stored(com.hbm.tileentity.machine.TileEntityFieldHarvester harvester,
                                  net.minecraft.world.item.Item item) {
        for (int i = 0; i < 9; i++) if (harvester.storage.getStackInSlot(i).is(item)) return true;
        return false;
    }

    private void plant(BlockPos pos, net.minecraft.world.level.block.state.BlockState plant,
                       net.minecraft.world.level.block.Block soil) {
        level.setBlockAndUpdate(pos.below(), soil.defaultBlockState());
        level.setBlockAndUpdate(pos, plant);
    }
}
