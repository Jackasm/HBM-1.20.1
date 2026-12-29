package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.BlockPWR;
import com.hbm.blocks.machine.MachinePWRController;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.PWRFuel;
import com.hbm.tileentity.machine.pwr.PWRStructure;
import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import com.hbm.tileentity.machine.pwr.TileEntityPWRPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.util.LinkedHashMap;
import java.util.Map;

/** Серверная проверка жизненного цикла игровой PWR-машины, без вмешательства в чужой мир. */
public class PWRStructureTestRunner extends TestRunner {
    private static final BlockPos CORE = new BlockPos(0, 120, 0);
    private static final BlockPos ROD = CORE.offset(0, 0, 1);
    private static final BlockPos PORT = ROD.below();
    private final Map<BlockPos, BlockState> originals = new LinkedHashMap<>();
    private TileEntityPWRController core;
    private final boolean accident;
    private boolean accidentStarted;

    public PWRStructureTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        accident = "pwr_corium".equals(scenario);
    }

    @Override public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            if (accident) testCorium();
            prepare();
            if (core == null || !core.isAssembled()) {
                finish(false);
                return true;
            }
            return false;
        }
        if (tickCount < 180) return false;
        if (accident) {
            if (!accidentStarted) {
                accidentStarted = true;
                var process = core.getProcess();
                process.coreHeat = process.capacity(core.getTopology()) * 2;
                process.hullHeat = process.coreHeat;
                core.setChanged();
                return false;
            }
            if (tickCount < 190 && level.getBlockEntity(CORE) == core) return false;
            check("accident_controller_removed", level.getBlockEntity(CORE) != core);
            check("accident_tripped", core.getProcess().tripped);
            check("accident_no_bound_parts", originals.keySet().stream().noneMatch(
                    pos -> level.getBlockEntity(pos) instanceof TileEntityPWRPart));
            finish(checks.stream().allMatch(c -> c.pass));
            return true;
        }
        check("working_cycle", core.getProcess().amount > 0 && core.getProcess().flux > 0);
        check("control", core.getProcess().rodTarget == 0 && core.getProcess().rodLevel < 100);
        metric("loaded_items", core.getProcess().amount);
        metric("game_flux", core.getProcess().flux);
        metric("core_heat", core.getProcess().coreHeat);
        metric("hot_coolant", core.getHot().getFill());
        var saved = core.saveWithoutMetadata();
        TileEntityPWRController copy = new TileEntityPWRController(CORE, core.getBlockState());
        copy.load(saved);
        check("controller_nbt", copy.isAssembled() && copy.getParts().equals(core.getParts())
                && copy.getProcess().amount == core.getProcess().amount
                && copy.getProcess().coreHeat == core.getProcess().coreHeat
                && copy.getCold().getFill() == core.getCold().getFill());

        // Разрушение одной ячейки разбирает всю структуру, но не воскрешает сломанную.
        level.setBlock(PORT, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        check("teardown", !core.isAssembled() && level.getBlockState(PORT).isAir());
        boolean restored = true;
        for (var entry : originals.entrySet()) {
            if (entry.getKey().equals(PORT) || entry.getKey().equals(CORE)) continue;
            restored &= level.getBlockState(entry.getKey()).equals(entry.getValue());
        }
        check("restored_original_states", restored);
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private void testCorium() {
        BlockPos src = CORE.offset(12, 0, 0);
        clearArea(src, 3, 3, 3);
        var fluid = com.hbm.blocks.fluid.ModFluids.CORIUM_FLUID.get();
        var block = ModBlocks.CORIUM_BLOCK.get();
        level.setBlock(src, block.defaultBlockState(), Block.UPDATE_ALL);
        check("corium_source_encoding", level.getFluidState(src).isSource());
        fluid.tick(level, src, level.getFluidState(src));
        check("corium_vertical_source_removed", level.getBlockState(src).isAir());
        check("corium_vertical_destination", level.getFluidState(src.below()).isSource());
        // Полный нижний блок исключает затвердевание верхнего при этом шаге.
        level.setBlock(src, block.defaultBlockState(), Block.UPDATE_ALL);
        fluid.tick(level, src, level.getFluidState(src));
        int total = 0;
        int occupied = 0;
        for (BlockPos pos : BlockPos.betweenClosed(src.offset(-1,-1,-1), src.offset(1,0,1))) {
            var state = level.getFluidState(pos);
            if (fluid.isSame(state.getType())) {
                total += Math.min(5, state.getAmount());
                occupied++;
            }
        }
        check("corium_horizontal_volume", total == 10);
        check("corium_horizontal_spread", occupied > 2);
        metric("corium_volume", total);
        clearArea(src, 3, 3, 3);
    }

    private void testFuelPool() {
        var drumPos = CORE.offset(-4, 0, 0);
        level.setBlock(drumPos, ModBlocks.MACHINE_WASTE_DRUM.get().defaultBlockState(), Block.UPDATE_ALL);
        if (!(level.getBlockEntity(drumPos) instanceof com.hbm.tileentity.machine.TileEntityWasteDrum drum)) {
            check("fuel_pool_registered", false);
            return;
        }
        check("fuel_pool_dry", drum.waterNeighbors() == 0);
        level.setBlock(drumPos.above(), Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(drumPos.below(), Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
        check("fuel_pool_water_count", drum.waterNeighbors() == 2);
        boolean variants = true;
        for (PWRFuel type : PWRFuel.values()) {
            variants &= net.minecraft.world.item.ItemStack.isSameItemSameTags(
                    com.hbm.inventory.recipes.FuelPoolRecipes.cool(type.hot()), type.spent());
        }
        check("fuel_pool_all_variants", variants);
        check("fuel_pool_interval", com.hbm.inventory.recipes.FuelPoolRecipes.interval(0) == 0
                && com.hbm.inventory.recipes.FuelPoolRecipes.interval(1) == 72000
                && com.hbm.inventory.recipes.FuelPoolRecipes.interval(6) == 12000);
        var malformed = PWRFuel.MEU.hot();
        malformed.getOrCreateTag().putInt("CustomModelData", 999);
        check("fuel_pool_invalid_variant", !com.hbm.inventory.recipes.FuelPoolRecipes.accepts(malformed));
        var handler = drum.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
        if (handler != null) {
            var stack = PWRFuel.HEU233.hot();
            stack.setCount(2);
            check("fuel_pool_single_slot", handler.insertItem(0, stack, false).getCount() == 1);
            check("fuel_pool_automation_hot_lock", handler.extractItem(0, 1, false).isEmpty());
            var copy = new com.hbm.tileentity.machine.TileEntityWasteDrum(drumPos, drum.getBlockState());
            copy.load(drum.saveWithoutMetadata());
            check("fuel_pool_nbt", net.minecraft.world.item.ItemStack.isSameItemSameTags(
                    copy.getInventory().getStackInSlot(0), PWRFuel.HEU233.hot()));
            drum.getInventory().setStackInSlot(0, com.hbm.inventory.recipes.FuelPoolRecipes.cool(handler.getStackInSlot(0)));
            check("fuel_pool_automation_cold", net.minecraft.world.item.ItemStack.isSameItemSameTags(
                    handler.extractItem(0, 1, false), PWRFuel.HEU233.spent()));
        } else check("fuel_pool_capability", false);
        level.setBlock(drumPos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(drumPos.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(drumPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }

    private void prepare() {
        clearArea(CORE, 5, 5, 6);
        testFuelPool();
        Map<BlockPos, BlockState> inside = new LinkedHashMap<>();
        inside.put(ROD, ModBlocks.PWR_FUEL.get().defaultBlockState()
                .setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        inside.put(CORE.offset(0, 0, 2), ModBlocks.PWR_CONTROL.get().defaultBlockState());
        inside.put(CORE.offset(0, 0, 3), ModBlocks.PWR_FUEL.get().defaultBlockState());
        inside.put(CORE.offset(1, 0, 2), ModBlocks.PWR_NEUTRON_SOURCE.get().defaultBlockState());
        inside.put(CORE.offset(1, 0, 3), ModBlocks.PWR_CHANNEL.get().defaultBlockState());
        inside.put(CORE.offset(1, 0, 1), ModBlocks.PWR_HEATEX.get().defaultBlockState());
        for (BlockPos pos : inside.keySet()) {
            for (Direction side : Direction.values()) {
                BlockPos neighbor = pos.relative(side);
                if (!inside.containsKey(neighbor))
                    originals.putIfAbsent(neighbor, ModBlocks.PWR_CASING.get().defaultBlockState());
            }
        }
        originals.putAll(inside);
        originals.put(PORT, ModBlocks.PWR_PORT.get().defaultBlockState());
        originals.put(CORE, ModBlocks.PWR_CONTROLLER.get().defaultBlockState()
                .setValue(MachinePWRController.FACING, Direction.NORTH));
        originals.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_ALL));
        level.setBlock(PORT, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        var invalid = PWRStructure.inspect(level, CORE, Direction.NORTH);
        check("reject_open_shell", invalid.failure() == PWRStructure.Failure.FOREIGN_BLOCK);
        level.setBlock(PORT, originals.get(PORT), Block.UPDATE_ALL);
        if (!(level.getBlockEntity(CORE) instanceof TileEntityPWRController found)) {
            check("controller_registered", false);
            return;
        }
        core = found;
        boolean assembled = core.assemble(null, Direction.NORTH);
        check("assembly", assembled);
        if (!assembled) return;
        check("topology", core.getTopology().rodCount() == 2
                && core.getTopology().controlledConnections() == 1
                && core.getTopology().sources() == 1 && core.getTopology().ports().size() == 1);
        metric("parts", core.getParts().size());
        var print = com.hbm.inventory.container.PWRPrintData.capture(core);
        boolean printPass = false;
        if (print != null) {
            var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
            try {
                buf.writeByteArray(print.encode());
                var decoded = com.hbm.inventory.container.PWRPrintData.read(buf);
                printPass = decoded.cells().equals(originals) && decoded.controller().equals(CORE);
            } catch (java.io.IOException | RuntimeException ex) {
                info("printer_error", ex.getMessage());
            } finally {
                buf.release();
            }
        }
        check("printer_snapshot", printPass);
        boolean allBound = core.getParts().size() == originals.size() - 1;
        for (BlockPos pos : core.getParts()) {
            allBound &= level.getBlockEntity(pos) instanceof TileEntityPWRPart part
                    && part.getOriginal().equals(originals.get(pos)) && part.findCore() == core;
        }
        check("parts_bound", allBound);
        if (!(level.getBlockEntity(PORT) instanceof TileEntityPWRPart port)) {
            check("port_registered", false);
            return;
        }
        check("port_flag", level.getBlockState(PORT).getValue(BlockPWR.PORT));
        check("fluid_io", port.transferFluid(Fluids.COOLANT.get(), 0, 1000) == 0
                && core.getCold().getFill() == 1000);
        var handler = port.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
        check("item_io", handler != null && handler.insertItem(0, PWRFuel.MEU.fresh(), false).isEmpty()
                && core.getInventory().getStackInSlot(0).is(PWRFuel.MEU.fresh().getItem()));
        check("ror", port.runRORFunction("FUN:setrods", new String[]{"100"}) == null
                && core.getProcess().rodTarget == 0);
        if (level.getBlockEntity(ROD) instanceof TileEntityPWRPart part) {
            TileEntityPWRPart saved = new TileEntityPWRPart(ROD, part.getBlockState());
            saved.load(part.saveWithoutMetadata());
            check("part_nbt_axis", saved.getOriginal().equals(originals.get(ROD)));
        } else check("part_nbt_axis", false);
    }
}
