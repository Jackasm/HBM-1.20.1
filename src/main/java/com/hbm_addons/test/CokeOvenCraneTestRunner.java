package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.FurnaceCombination;
import com.hbm.blocks.network.BlockCraneBase;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.items.ModItems;
import com.hbm.tileentity.network.TileEntityCraneBase;
import com.hbm.tileentity.network.TileEntityCraneExtractor;
import com.hbm.tileentity.machine.TileEntityMachineShredder;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.mojang.authlib.GameProfile;
import com.hbm.tileentity.machine.TileEntityFurnaceCombination;
import com.hbm.tileentity.network.TileEntityCraneInserter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.InvWrapper;

final class CokeOvenCraneTestRunner extends TestRunner {
    CokeOvenCraneTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override public boolean tick(MinecraftServer server) {
        var oven = (FurnaceCombination) ModBlocks.FURNACE_COMBINATION.get();
        BlockPos core = level.getSharedSpawnPos().above(20);
        if (!oven.placeMultiblock(level, core, Direction.SOUTH)) {
            check("coke_oven_placement", false);
            finish(false);
            return true;
        }
        level.setBlockAndUpdate(core, oven.getCoreState(Direction.SOUTH));
        var furnace = (TileEntityFurnaceCombination) level.getBlockEntity(core);
        var inventory = furnace.getItemHandler();

        BlockPos wall = core.east();
        var sideCrane = placeCrane(wall.east(), Direction.WEST);
        sideCrane.inventory().setStackInSlot(0, new ItemStack(Items.COAL, 4));
        sideCrane.inventory().setStackInSlot(1, new ItemStack(Items.DIAMOND));
        TileEntityCraneInserter.serverTick(level, wall.east(), sideCrane.getBlockState(), sideCrane);
        check("crane_inserts_through_oven_wall", level.getBlockEntity(wall) == null
                && inventory.getStackInSlot(0).is(Items.COAL) && inventory.getStackInSlot(0).getCount() == 4
                && sideCrane.inventory().getStackInSlot(0).isEmpty());
        check("oven_rejects_non_recipe_input", sideCrane.inventory().getStackInSlot(1).is(Items.DIAMOND)
                && inventory.getStackInSlot(1).isEmpty());

        BlockPos roof = core.above();
        var topCrane = placeCrane(roof.above(), Direction.DOWN);
        var remainder = topCrane.receiveFromConveyor(Direction.UP, new ItemStack(Items.COAL, 3));
        check("conveyor_inserts_through_oven_roof", remainder.isEmpty() && level.getBlockEntity(roof) == null
                && inventory.getStackInSlot(0).is(Items.COAL) && inventory.getStackInSlot(0).getCount() == 7
                && topCrane.inventory().getStackInSlot(0).isEmpty());

        ((IItemHandlerModifiable) inventory).setStackInSlot(1, new ItemStack(ModItems.COKE_COAL.get()));
        var ovenExtractor = extractOnce(wall.east(), Direction.WEST);
        check("crane_extracts_through_oven_wall",
                ovenExtractor.buffer().getStackInSlot(0).is(ModItems.COKE_COAL.get())
                        && inventory.getStackInSlot(1).isEmpty() && inventory.getStackInSlot(0).getCount() == 7);

        checkCraneControls(core.west(4), (BlockCraneBase) ModBlocks.CRANE_EXTRACTOR.get(), "extractor");
        checkCraneControls(core.east(4), (BlockCraneBase) ModBlocks.CRANE_INSERTER.get(), "inserter");
        checkShredderExtraction(core.south(4));
        checkShredderToBelt(core.north(4));
        checkMachineExtraction(core.above(8));
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private void checkMachineExtraction(BlockPos pos) {
        checkMachine(pos, ModBlocks.MACHINE_CRYSTALLIZER.get(), ModItems.ORE_METEOR_IRON_ITEM.get(),
                ModItems.CRYSTAL_IRON.get(), new int[]{0, 1, 3, 4, 5, 6, 7}, new int[]{2});
        checkMachine(pos.east(3), ModBlocks.MACHINE_CENTRIFUGE.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{0, 1, 6, 7}, new int[]{2, 3, 4, 5});
        checkMachine(pos.east(6), ModBlocks.FURNACE_IRON.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{0, 1, 2, 4}, new int[]{3});
        checkMachine(pos.east(9), ModBlocks.FURNACE_STEEL.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{0, 1, 2}, new int[]{3, 4, 5});
        checkMachine(pos.south(3), ModBlocks.MACHINE_ELECTRIC_FURNACE.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{0, 1, 3}, new int[]{2});
        checkMachine(pos.south(3).east(3), ModBlocks.MACHINE_BLAST_FURNACE.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{0, 1, 2}, new int[]{3, 4});
        checkMachine(pos.south(3).east(6), ModBlocks.MACHINE_FURNACE_BRICK.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{0, 1}, new int[]{2, 3});
        checkMachine(pos.south(3).east(9), ModBlocks.MACHINE_ROTARY_FURNACE.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{0, 1, 2, 3, 4}, new int[]{});
        checkMachine(pos.south(6), ModBlocks.MACHINE_ARC_FURNACE_LARGE.get(), Items.RAW_IRON,
                Items.IRON_INGOT, new int[]{5, 25}, new int[]{6});
    }

    private void checkMachine(BlockPos pos, Block machine, Item input, Item product,
                              int[] protectedSlots, int[] outputSlots) {
        level.setBlockAndUpdate(pos, machine instanceof BlockDummyable multiblock
                ? multiblock.getCoreState(Direction.SOUTH) : machine.defaultBlockState());
        var tile = level.getBlockEntity(pos);
        if (tile instanceof TileEntityMachineArcFurnaceLarge arc) arc.lid = 1;
        var inventory = tile instanceof Container container ? new InvWrapper(container)
                : (IItemHandlerModifiable) tile.getCapability(ForgeCapabilities.ITEM_HANDLER)
                        .orElseThrow(IllegalStateException::new);
        for (int slot : protectedSlots) inventory.setStackInSlot(slot, new ItemStack(input, 2));
        for (int slot : outputSlots) inventory.setStackInSlot(slot, new ItemStack(product, 2));

        var crane = extractOnce(pos.below(), Direction.UP);
        var buffer = crane.buffer().getStackInSlot(0);
        String key = machine.getDescriptionId();
        check(key + "_crane_output", outputSlots.length == 0 ? buffer.isEmpty()
                : buffer.is(product) && buffer.getCount() == 1
                        && inventory.getStackInSlot(outputSlots[0]).getCount() == 1);
        var capability = tile.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN)
                .orElseThrow(IllegalStateException::new);
        boolean protectedInputs = true;
        for (int slot : protectedSlots) {
            protectedInputs &= inventory.getStackInSlot(slot).getCount() == 2;
        }
        for (int slot = 0; slot < capability.getSlots(); slot++) {
            protectedInputs &= !capability.extractItem(slot, 1, true).is(input);
        }
        check(key + "_crane_keeps_inputs", protectedInputs);
    }

    private TileEntityCraneExtractor extractOnce(BlockPos pos, Direction input) {
        level.setBlockAndUpdate(pos, ModBlocks.CRANE_EXTRACTOR.get().defaultBlockState());
        var crane = (TileEntityCraneExtractor) level.getBlockEntity(pos);
        crane.directions().setPlacementFacing(input);
        TileEntityCraneExtractor.serverTick(level, pos, crane.getBlockState(), crane);
        return crane;
    }

    private void checkShredderToBelt(BlockPos pos) {
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_SHREDDER.get().defaultBlockState());
        var shredder = (TileEntityMachineShredder) level.getBlockEntity(pos);
        var inventory = (IItemHandlerModifiable) shredder.getInventory();
        inventory.setStackInSlot(0, new ItemStack(Items.SUGAR_CANE, 64));
        for (int slot = 9; slot < 27; slot++) {
            inventory.setStackInSlot(slot, new ItemStack(Items.SUGAR, 64));
        }

        BlockPos below = pos.below();
        level.setBlockAndUpdate(below, ModBlocks.CRANE_EXTRACTOR.get().defaultBlockState());
        var crane = (TileEntityCraneExtractor) level.getBlockEntity(below);
        crane.directions().setPlacementFacing(Direction.UP);
        crane.directions().setOutput(Direction.EAST);
        BlockPos firstBelt = below.east();
        var belt = BlockConveyor.of(BlockConveyor.Kind.REGULAR).defaultBlockState()
                .setValue(BlockConveyor.PATH, Direction.EAST.get3DDataValue());
        level.setBlockAndUpdate(firstBelt, belt);
        level.setBlockAndUpdate(firstBelt.east(), belt);
        BlockPos chestPos = firstBelt.east(2);
        level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
        var chest = (ChestBlockEntity) level.getBlockEntity(chestPos);

        TileEntityCraneExtractor.serverTick(level, below, crane.getBlockState(), crane);
        var items = level.getEntitiesOfClass(EntityConveyorItem.class, new AABB(firstBelt));
        check("shredder_sugar_ejects_onto_side_belt", inventory.getStackInSlot(9).getCount() == 63
                && inventory.getStackInSlot(0).getCount() == 64 && crane.buffer().getStackInSlot(0).isEmpty()
                && items.size() == 1 && items.get(0).getItem().is(Items.SUGAR));

        if (items.size() == 1) {
            var item = items.get(0);
            for (int tick = 0; tick < 40 && item.isAlive(); tick++) item.tick();
            check("shredder_sugar_travels_to_chest", !item.isAlive() && chest.getItem(0).is(Items.SUGAR)
                    && chest.getItem(0).getCount() == 1);
        } else {
            check("shredder_sugar_travels_to_chest", false);
        }
    }

    private void checkShredderExtraction(BlockPos pos) {
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_SHREDDER.get().defaultBlockState());
        var shredder = (TileEntityMachineShredder) level.getBlockEntity(pos);
        var inventory = (IItemHandlerModifiable) shredder.getInventory();
        inventory.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 4));
        inventory.setStackInSlot(9, new ItemStack(ModItems.POWDER_IRON.get()));
        inventory.setStackInSlot(27, new ItemStack(ModItems.BLADES_STEEL.get()));
        inventory.setStackInSlot(29, new ItemStack(ModItems.BATTERY_CREATIVE.get()));
        BlockPos below = pos.below();
        level.setBlockAndUpdate(below, ModBlocks.CRANE_EXTRACTOR.get().defaultBlockState());
        var crane = (TileEntityCraneExtractor) level.getBlockEntity(below);
        crane.directions().setPlacementFacing(Direction.UP);
        TileEntityCraneExtractor.serverTick(level, below, crane.getBlockState(), crane);
        check("crane_below_shredder_extracts_product", inventory.getStackInSlot(9).isEmpty()
                && crane.buffer().getStackInSlot(0).is(ModItems.POWDER_IRON.get()));
        var cap = shredder.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN);
        var handler = cap.orElseThrow(IllegalStateException::new);
        check("shredder_automation_keeps_raw_blade_and_battery", inventory.getStackInSlot(0).getCount() == 4
                && handler.extractItem(0, 1, true).isEmpty() && handler.extractItem(27, 1, true).isEmpty()
                && handler.extractItem(29, 1, true).isEmpty());
        ItemStack blade = inventory.getStackInSlot(27).copy();
        blade.setDamageValue(blade.getMaxDamage());
        inventory.setStackInSlot(27, blade);
        check("shredder_automation_extracts_worn_blade", handler.extractItem(27, 1, false).is(ModItems.BLADES_STEEL.get()));
        shredder.invalidateCaps();
        shredder.reviveCaps();
        check("shredder_automation_revives", !cap.isPresent()
                && shredder.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).isPresent());
    }

    private void checkCraneControls(BlockPos pos, BlockCraneBase block, String name) {
        var state = block.defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        var crane = (TileEntityCraneBase) level.getBlockEntity(pos);
        var player = new FakePlayer(level, new GameProfile(java.util.UUID.randomUUID(), "crane_test"));
        var tool = ModItems.SCREWDRIVER.get();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
        var inputHit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.EAST, pos, false);
        check(name + "_screwdriver_sets_input",
                block.use(state, level, pos, player, InteractionHand.MAIN_HAND, inputHit) == InteractionResult.PASS
                        && tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, inputHit)).consumesAction()
                        && crane.directions().input() == Direction.EAST
                        && crane.directions().output() == Direction.SOUTH);
        player.setShiftKeyDown(true);
        var outputHit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        check(name + "_shift_screwdriver_sets_output",
                tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, outputHit)).consumesAction()
                        && crane.directions().input() == Direction.EAST
                        && crane.directions().output() == Direction.UP);
    }

    private TileEntityCraneInserter placeCrane(BlockPos pos, Direction output) {
        level.setBlockAndUpdate(pos, ModBlocks.CRANE_INSERTER.get().defaultBlockState());
        var crane = (TileEntityCraneInserter) level.getBlockEntity(pos);
        crane.directions().setPlacementFacing(output.getOpposite());
        return crane;
    }
}
