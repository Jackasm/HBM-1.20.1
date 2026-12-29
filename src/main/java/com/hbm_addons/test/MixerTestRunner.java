package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineMixer;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.ModItems;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MixerTestRunner extends TestRunner {
    private static final BlockPos CORE = new BlockPos(16, 240, 16);
    private TileEntityMachineMixer mixer;
    public MixerTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            clearArea(CORE, 2, 4, 2);
            var block = (MachineMixer) ModBlocks.MACHINE_MIXER.get();
            placeCore(CORE, block.getCoreState(Direction.NORTH));
            block.placeMultiblock(level, CORE, Direction.NORTH);
            if (!(level.getBlockEntity(CORE) instanceof TileEntityMachineMixer tile)) {
                check("core_created", false); finish(false); return true;
            }
            mixer = tile;
            check("core_created", true);
            var ports = block.getPortConnections(CORE, Direction.NORTH);
            check("ports", ports.size() == 6);
            check("bottom_port", ports.stream().anyMatch(port -> port.pos().equals(CORE.below()) && port.dir() == Direction.DOWN));
            check("top_port", ports.stream().anyMatch(port -> port.pos().equals(CORE.above(3)) && port.dir() == Direction.UP));
            check("top_proxy", level.getBlockEntity(CORE.above(2)) instanceof com.hbm.tileentity.TileEntityProxyCombo);
            check("upper_dummy", CORE.equals(block.findCore(level, CORE.above(2))));
            mixer.tanks[2].setType(Fluids.PERFLUOROMETHYL.get());
            mixer.tanks[0].setType(Fluids.PETROLEUM.get());
            mixer.tanks[1].setType(Fluids.UNSATURATEDS.get());
            mixer.tanks[0].setFill(1000);
            mixer.tanks[1].setFill(500);
            mixer.getItemHandler().setStackInSlot(1, new ItemStack(ModItems.POWDER_FLUORITE.get()));
            if (level.getBlockEntity(CORE.above(2)) instanceof com.hbm.tileentity.TileEntityProxyCombo proxy) {
                check("top_energy_connect", proxy.canConnect(Direction.UP));
                check("top_fluid_connect", proxy.canConnect(Fluids.PETROLEUM.get(), Direction.UP));
                proxy.transferPower(1000);
                check("top_energy_transfer", mixer.getPower() == 1000);
            } else mixer.setPower(1000);
            check("bottom_fluid_connect", mixer.canConnect(Fluids.PETROLEUM.get(), Direction.DOWN));
        }
        if (tickCount < 60) return false;
        check("mixer_output", mixer.tanks[2].getFill() == 1000);
        check("input_consumption", mixer.tanks[0].getFill() == 0 && mixer.tanks[1].getFill() == 0
            && mixer.getItemHandler().getStackInSlot(1).isEmpty());
        check("energy_consumption", mixer.getPower() == 0);
        var saved = mixer.saveWithoutMetadata();
        var copy = new TileEntityMachineMixer(CORE, mixer.getBlockState());
        copy.load(saved);
        check("saved_output", copy.tanks[2].getTankType() == Fluids.PERFLUOROMETHYL.get() && copy.tanks[2].getFill() == 1000);
        mixer.tanks[2].setType(Fluids.FRACKSOL.get());
        CompoundTag toggle = new CompoundTag(); toggle.putBoolean("toggle", true);
        mixer.receiveControl(toggle);
        check("alternate_recipe", mixer.recipeIndex == 1 && mixer.getRecipe().input1.type == Fluids.WATER.get());
        mixer.receiveControl(toggle);
        check("alternate_wrap", mixer.recipeIndex == 0);
        var antiknock = com.hbm.items.ItemEnumMulti.createStackWithMeta(ModItems.FUEL_ADDITIVE, 1, 0);
        var deicer = com.hbm.items.ItemEnumMulti.createStackWithMeta(ModItems.FUEL_ADDITIVE, 1, 1);
        for (var output : new com.hbm.inventory.fluid.FluidTypeHBM[] {
                Fluids.PETROIL_LEADED.get(), Fluids.GASOLINE_LEADED.get(), Fluids.COALGAS_LEADED.get() }) {
            var recipes = com.hbm.inventory.recipes.MixerRecipes.getOutput(output);
            check(output.getName() + "_recipe", recipes.length == 1 && recipes[0].output == 12000
                    && recipes[0].input1.fill == 10000 && recipes[0].processTime == 40
                    && recipes[0].solidInput.matchesRecipe(antiknock, false)
                    && !recipes[0].solidInput.matchesRecipe(deicer, false));
        }
        verifyRecipe(Fluids.ETHANOL.get(), new ItemStack(Items.SUGAR, 10), 500);
        verifyRecipe(Fluids.PEROXIDE.get(), ItemStack.EMPTY, 1_000);
        clearArea(CORE, 2, 4, 2);
        metric("checks", checks.size());
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private void verifyRecipe(FluidTypeHBM output, ItemStack solid, int water) {
        String name = output.getName();
        mixer.setPower(0);
        mixer.getItemHandler().setStackInSlot(2, ItemFluidID.createForFluid(output));
        mixer.tick();
        check(name + "_selected", mixer.tanks[2].getTankType() == output && mixer.tanks[2].getFill() == 0
                && mixer.tanks[0].getTankType() == Fluids.WATER.get());
        mixer.getItemHandler().setStackInSlot(1, solid);
        mixer.tanks[0].setFill(water - 1);
        mixer.setPower(5_000);
        mixer.tick();
        check(name + "_needs_full_water_input", mixer.progress == 0 && mixer.getPower() == 5_000
                && mixer.tanks[0].getFill() == water - 1);
        mixer.tanks[0].setFill(water);
        for (int tick = 0; tick < 99; tick++) mixer.tick();
        check(name + "_takes_100_ticks", mixer.tanks[2].getFill() == 0);
        mixer.tick();
        check(name + "_produced", mixer.tanks[2].getFill() == 1_000);
        check(name + "_inputs_consumed", mixer.tanks[0].getFill() == 0
                && mixer.getItemHandler().getStackInSlot(1).isEmpty() && mixer.getPower() == 0);
    }
}
