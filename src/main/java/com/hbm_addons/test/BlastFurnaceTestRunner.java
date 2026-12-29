package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineBlastFurnace;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityBlastFurnace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.items.ItemStackHandler;

import static com.hbm.tileentity.machine.TileEntityBlastFurnace.*;

public final class BlastFurnaceTestRunner extends TestRunner {
    public BlastFurnaceTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        var block = (MachineBlastFurnace) ModBlocks.MACHINE_BLAST_FURNACE.get();
        var player = FakePlayerFactory.getMinecraft(level);
        TileEntityBlastFurnace furnace = null;
        int x = -18;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            var clicked = new BlockPos(x, 290, 0);
            x += 12;
            clearArea(clicked, 3, 8, 3);
            player.setYRot(direction.toYRot());
            var state = block.defaultBlockState();
            level.setBlockAndUpdate(clicked, state);
            block.setPlacedBy(level, clicked, state, player, new ItemStack(block));
            var core = clicked.relative(direction);
            var formed = level.getBlockEntity(core) instanceof TileEntityBlastFurnace;
            check("placement_" + direction, formed && core.equals(block.findCore(level, clicked))
                    && block.getFilledPositions(core, direction).size() == 62);
            check("ports_" + direction, block.getPortPositions(core, direction).size() == 7
                    && block.getPortPositions(core, direction).stream().allMatch(pos ->
                    level.getBlockEntity(pos) instanceof TileEntityProxyCombo && core.equals(block.findCore(level, pos))));
            if (formed) furnace = (TileEntityBlastFurnace) level.getBlockEntity(core);
        }
        if (furnace == null) {
            finish(false);
            return true;
        }

        for (int i = 0; i < furnace.getFloorCount(); i++) {
            level.setBlockAndUpdate(furnace.getFloorPosFromIndex(i), Blocks.STONE.defaultBlockState());
        }
        var inventory = (ItemStackHandler) furnace.getInventory();
        var sand = new ItemStack(Items.SAND);
        check("requires_two_iron_ingots", BlastFurnaceRecipes.findRecipe(new ItemStack(Items.IRON_INGOT), sand) == null);
        check("raw_iron_has_recipe", BlastFurnaceRecipes.findRecipe(new ItemStack(Items.RAW_IRON), sand) != null);
        inventory.insertItem(SLOT_UPPER, sand, false);
        inventory.insertItem(SLOT_LOWER, new ItemStack(Items.IRON_INGOT, 2), false);
        inventory.insertItem(SLOT_FUEL, new ItemStack(Items.COAL), false);
        check("wood_is_not_fuel", furnace.getBurnTime(new ItemStack(Items.OAK_PLANKS)) == 0);
        check("two_tanks", furnace.getBlastTank().getTankType() == Fluids.AIRBLAST.get()
                && furnace.getFlueTank().getTankType() == Fluids.FLUE.get());

        inventory.setStackInSlot(SLOT_SLAG, new ItemStack(Items.STONE));
        furnace.tick();
        check("blocked_slag_halts_recipe", furnace.getContainerData().get(0) == 0 && inventory.getStackInSlot(SLOT_LOWER).getCount() == 2);
        inventory.setStackInSlot(SLOT_SLAG, ItemStack.EMPTY);
        for (int i = 0; i < 160; i++) {
            furnace.getBlastTank().setFill(furnace.getBlastTank().getMaxFill());
            furnace.tick();
        }
        check("blast_boost", furnace.getContainerData().get(2) == 500);
        check("steel_output", inventory.getStackInSlot(SLOT_OUTPUT).is(ModItems.INGOT_STEEL.get())
                && inventory.getStackInSlot(SLOT_OUTPUT).getCount() == 2);
        check("slag_output", inventory.getStackInSlot(SLOT_SLAG).is(ModItems.SCRAPS.get()));
        check("swapped_inputs_consumed", inventory.getStackInSlot(SLOT_UPPER).isEmpty() && inventory.getStackInSlot(SLOT_LOWER).isEmpty());
        check("fuel_and_flue", furnace.getContainerData().get(1) == 800 && furnace.getFlueTank().getFill() == 1000);

        furnace.getBlastTank().setFill(0);
        inventory.insertItem(SLOT_UPPER, new ItemStack(Items.IRON_INGOT, 2), false);
        inventory.insertItem(SLOT_LOWER, new ItemStack(Items.SAND), false);
        for (int i = 0; i < 799; i++) furnace.tick();
        check("normal_speed_without_blast", furnace.getContainerData().get(2) == 100
                && inventory.getStackInSlot(SLOT_OUTPUT).getCount() == 2);
        furnace.tick();
        check("steel_without_blast", inventory.getStackInSlot(SLOT_OUTPUT).getCount() == 4
                && furnace.getContainerData().get(1) == 0);

        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
