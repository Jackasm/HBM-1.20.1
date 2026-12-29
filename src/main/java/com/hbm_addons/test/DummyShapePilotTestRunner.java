package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * #292, пилот старого прямоугольного рефакторинга: форма, подсветка, клик и снос
 * для четырёх FACING.
 *
 * <p>Стенд независим от удаляемых override: он не зовёт удалённый код напрямую,
 * а сверяет три источника — набор {@code getFilledPositions}, мировые заглушки
 * после {@code setPlacedBy} и клетки из {@code getHighlightBoxes}. Пока подсветка
 * считается вручную, стенд доказывает её эквивалентность базовому контракту;
 * после удаления override он доказывает, что ничего не поехало.</p>
 *
 * <p>Плюс отдельная проверка UX-политики ADR-0035: клик должен стоять на ближнем
 * краю, а корпус уходить вперёд от игрока, а не назад. Поперечное правило чётной
 * ширины пока не реализовано в общем helper — оно снимается метрикой, а не
 * провалом стенда.</p>
 */
public class DummyShapePilotTestRunner extends TestRunner {

    private record Case(String name, Supplier<Block> block, int[] dims, int zOffset,
                        int cells, int extras, int extraY, boolean dropsSelf) {}

    private static final Case[] CASES = {
            new Case("furnace_combination", () -> ModBlocks.FURNACE_COMBINATION.get(),
                    new int[]{1, 0, 1, 1, 1, 1}, -1, 17, 0, 0, false),
            new Case("press", () -> ModBlocks.MACHINE_PRESS.get(),
                    new int[]{2, 0, 0, 0, 0, 0}, 0, 2, 0, 0, false),
            new Case("furnace_iron", () -> ModBlocks.FURNACE_IRON.get(),
                    new int[]{1, 0, 1, 0, 1, 0}, -1, 7, 0, 0, false),
            new Case("launch_pad_rusted", () -> ModBlocks.LAUNCH_PAD_RUSTED.get(),
                    new int[]{0, 0, 1, 1, 1, 1}, -1, 8, 0, 0, false),
            new Case("solar_boiler", () -> ModBlocks.MACHINE_SOLAR_BOILER.get(),
                    new int[]{2, 0, 1, 1, 1, 1}, -1, 26, 1, 2, false),
            // Партия B-2 (#292): те же проверки плюс базовые getMachineItem/getGuiID.
            new Case("furnace_steel", () -> ModBlocks.FURNACE_STEEL.get(),
                    new int[]{1, 0, 1, 1, 1, 1}, -1, 17, 0, 0, false),
            new Case("heater_firebox", () -> ModBlocks.HEATER_FIREBOX.get(),
                    new int[]{0, 0, 1, 1, 1, 1}, -1, 8, 0, 0, false),
            new Case("heater_oven", () -> ModBlocks.HEATER_OVEN.get(),
                    new int[]{0, 0, 1, 1, 1, 1}, -1, 8, 0, 0, false),
            new Case("machine_ashpit", () -> ModBlocks.MACHINE_ASHPIT.get(),
                    new int[]{0, 0, 1, 1, 1, 1}, -1, 8, 0, 0, false),
            new Case("machine_crucible", () -> ModBlocks.MACHINE_CRUCIBLE.get(),
                    new int[]{1, 0, 1, 1, 1, 1}, -1, 17, 0, 0, false),
            // Партия C-1 (#292): extra-пометки сохраняются, positions проверяются по findCore.
            new Case("arc_welder", () -> ModBlocks.MACHINE_ARC_WELDER.get(),
                    new int[]{1, 0, 1, 0, 1, 1}, -1, 11, 6, -1, false),
            new Case("cargo_container", () -> ModBlocks.CARGO_CONTAINER.get(),
                    new int[]{2, 0, 1, 1, 2, 2}, -1, 44, 4, -1, false),
            new Case("centrifuge", () -> ModBlocks.MACHINE_CENTRIFUGE.get(),
                    new int[]{3, 0, 0, 0, 0, 0}, 0, 3, 2, -1, false),
            new Case("crystallizer", () -> ModBlocks.MACHINE_CRYSTALLIZER.get(),
                    new int[]{6, 0, 1, 1, 1, 1}, -1, 62, 4, -1, false),
            // Партия C-2 (#292).
            new Case("fluid_tank", () -> ModBlocks.MACHINE_FLUIDTANK.get(),
                    new int[]{2, 0, 1, 1, 2, 2}, -1, 44, 4, -1, false),
            new Case("pump_steam", () -> ModBlocks.PUMP_STEAM.get(),
                    new int[]{3, 0, 1, 1, 1, 1}, -1, 35, 4, -1, false),
            new Case("pump_electric", () -> ModBlocks.PUMP_ELECTRIC.get(),
                    new int[]{3, 0, 1, 1, 1, 1}, -1, 35, 4, -1, false),
            new Case("rotary_furnace", () -> ModBlocks.MACHINE_ROTARY_FURNACE.get(),
                    new int[]{4, 0, 1, 1, 2, 2}, -1, 74, 8, -1, false),
            new Case("sawmill", () -> ModBlocks.MACHINE_SAWMILL.get(),
                    new int[]{1, 0, 1, 1, 1, 1}, -1, 17, 4, -1, false),
            // Партия C-3 (#292).
            new Case("compressor", () -> ModBlocks.MACHINE_COMPRESSOR.get(),
                    new int[]{2, 0, 1, 1, 3, 3}, -1, 62, 0, 0, false),
            new Case("stirling", () -> ModBlocks.MACHINE_STIRLING.get(),
                    new int[]{1, 0, 1, 1, 1, 1}, -1, 17, 4, -1, false),
            new Case("stirling_steel", () -> ModBlocks.MACHINE_STIRLING_STEEL.get(),
                    new int[]{1, 0, 1, 1, 1, 1}, -1, 17, 4, -1, false),
            new Case("gas_cent", () -> ModBlocks.MACHINE_GAS_CENT.get(),
                    new int[]{3, 0, 0, 0, 0, 0}, 0, 3, 2, -1, false),
            new Case("steam_engine", () -> ModBlocks.MACHINE_STEAM_ENGINE.get(),
                    new int[]{1, 0, 1, 1, 3, 3}, -1, 41, 3, -1, false),
            new Case("heater_oilburner", () -> ModBlocks.HEATER_OILBURNER.get(),
                    new int[]{1, 0, 1, 1, 1, 1}, -1, 17, 5, -1, false),
            // Партия C-4 (#292).
            new Case("heat_boiler", () -> ModBlocks.MACHINE_HEAT_BOILER.get(),
                    new int[]{3, 0, 1, 1, 1, 1}, -1, 35, 3, -1, false),
            new Case("industrial_boiler", () -> ModBlocks.MACHINE_INDUSTRIAL_BOILER.get(),
                    new int[]{4, 0, 1, 1, 1, 1}, -1, 44, 5, -1, false),
            new Case("launch_pad", () -> ModBlocks.LAUNCH_PAD.get(),
                    new int[]{0, 0, 1, 1, 1, 1}, -1, 8, 4, -1, false),
            new Case("soldering_station", () -> ModBlocks.MACHINE_SOLDERING_STATION.get(),
                    new int[]{0, 0, 1, 0, 1, 0}, -1, 3, 3, -1, false),
            // Партия C-5 (#292).
            new Case("nuke_custom", () -> ModBlocks.NUKE_CUSTOM.get(),
                    new int[]{0, 0, 0, 0, 1, 1}, 0, 2, 0, 0, false),
            new Case("launch_pad_large", () -> ModBlocks.LAUNCH_PAD_LARGE.get(),
                    new int[]{0, 0, 4, 4, 4, 4}, -4, 80, 8, -1, false),
            // Партия C-6 (#292): API-хвосты простых A/C-классов.
            new Case("vending_machine", () -> ModBlocks.VENDING_MACHINE_SODA.get(),
                    new int[]{1, 0, 0, 0, 0, 0}, 0, 1, 0, 0, false),
            new Case("lantern", () -> ModBlocks.LANTERN.get(),
                    new int[]{4, 0, 0, 0, 0, 0}, 0, 4, 0, 0, false),
            new Case("lantern_behemoth", () -> ModBlocks.LANTERN_BEHEMOTH.get(),
                    new int[]{4, 0, 0, 0, 0, 0}, 0, 4, 0, 0, false),
            new Case("fraction_spacer", () -> ModBlocks.FRACTION_SPACER.get(),
                    new int[]{0, 0, 1, 1, 1, 1}, -1, 8, 0, 0, false),
            new Case("radar_screen", () -> ModBlocks.RADAR_SCREEN.get(),
                    new int[]{1, 0, 0, 0, 1, 0}, 0, 3, 0, 0, false),
            // Партия B-3 (#292): все машины используют базовую подсветку по getDimensions().
            new Case("sat_dock", () -> ModBlocks.SAT_DOCK.get(),
                    new int[]{0, 0, 1, 1, 1, 1}, -1, 8, 0, 0, false),
            new Case("ammo_press", () -> ModBlocks.MACHINE_AMMO_PRESS.get(),
                    new int[]{1, 0, 0, 0, 1, 1}, 0, 5, 0, 0, false),
            new Case("radio_telex", () -> ModBlocks.RADIO_TELEX.get(),
                    new int[]{0, 0, 0, 0, 1, 0}, 0, 1, 0, 0, false),
            new Case("turret_howard", () -> ModBlocks.TURRET_HOWARD.get(),
                    new int[]{2, 0, 1, 0, 1, 0}, -1, 11, 3, -1, false),
            new Case("turret_howard_damaged", () -> ModBlocks.TURRET_HOWARD_DAMAGED.get(),
                    new int[]{2, 0, 1, 0, 1, 0}, -1, 11, 0, 0, false),
            // Партия C-8 (#292): launch-структуры с core-дропом.
    };

    private static final Direction[] FACINGS = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private final FakePlayer player;
    private int caseIndex;
    private int facingIndex;
    private int phase;

    public DummyShapePilotTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "dummy_shape_pilot"));
    }

    /** yaw, при котором Direction.fromYRot даёт нужный FACING. */
    private static float yawFor(Direction dir) {
        return switch (dir) {
            case SOUTH -> 0.0F;
            case WEST -> 90.0F;
            case NORTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        };
    }

    private static String lc(Direction dir) {
        return dir.name().toLowerCase();
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (caseIndex >= CASES.length) {
            finish(checks.stream().allMatch(c -> c.pass));
            return true;
        }

        Case c = CASES[caseIndex];
        BlockDummyable block = (BlockDummyable) c.block().get();
        Direction dir = FACINGS[facingIndex];
        BlockPos clicked = new BlockPos(8 + caseIndex * 24, 200, 8);
        player.setYRot(yawFor(dir));
        player.setXRot(0.0F);

        if (phase == 0) {
            clearArea(clicked, 8, 10, 8);

            BlockPos core = clicked.relative(dir, -c.zOffset());
            block.setPlacedBy(level, clicked, block.defaultBlockState(), player, new ItemStack(c.block().get()));

            List<BlockPos> manifest = new ArrayList<>(block.getFilledPositions(core, dir));
            Set<BlockPos> shape = new LinkedHashSet<>(manifest);
            shape.add(core);

            check(c.name() + "_" + lc(dir) + "_core_formed", level.getBlockEntity(core) != null);
            if (facingIndex == 0) {
                check(c.name() + "_dims_unchanged", java.util.Arrays.equals(block.getDimensions(), c.dims()));
                check(c.name() + "_zoffset_unchanged", block.getZOffset() == c.zOffset());
                checkItemRepresentation(c, block, core, dir);
            }
            if (caseIndex == 0 && facingIndex == 0) {
                BlockDummyable pad = (BlockDummyable) ModBlocks.LAUNCH_PAD.get();
                BlockDummyable rusted = (BlockDummyable) ModBlocks.LAUNCH_PAD_RUSTED.get();
                check("launch_pad_rusted_matches_pad_dims",
                        java.util.Arrays.equals(pad.getDimensions(), rusted.getDimensions()));
                check("launch_pad_rusted_matches_pad_zoffset", pad.getZOffset() == rusted.getZOffset());
            }
            check(c.name() + "_" + lc(dir) + "_manifest_count", manifest.size() == c.cells());

            int missing = 0;
            for (BlockPos p : manifest) {
                if (!level.getBlockState(p).is(block)) missing++;
            }
            check(c.name() + "_" + lc(dir) + "_manifest_filled", missing == 0);
            check(c.name() + "_" + lc(dir) + "_clicked_inside_shape", level.getBlockState(clicked).is(block));

            // ADR-0035: клик — ближний край, корпус уходит вперёд, за спиной игрока блоков нет.
            int stepX = dir.getStepX();
            int stepZ = dir.getStepZ();
            boolean behind = false;
            for (BlockPos p : shape) {
                if ((p.getX() - clicked.getX()) * stepX + (p.getZ() - clicked.getZ()) * stepZ < 0) {
                    behind = true;
                    break;
                }
            }
            check(c.name() + "_" + lc(dir) + "_click_is_near_edge", !behind);

            Set<BlockPos> highlight = highlightCells(block, core, dir);
            check(c.name() + "_" + lc(dir) + "_highlight_matches_shape", highlight.equals(shape));

            if (block instanceof com.hbm.blocks.machine.MachineFluidTank) {
                checkFluidTankPorts(block, core, dir);
            }

            if (c.extras() > 0) {
                List<BlockPos> extraPositions = new ArrayList<>();
                for (BlockPos p : manifest) {
                    BlockState st = level.getBlockState(p);
                    if (st.is(block) && st.getValue(BlockDummyable.DUMMY_STATE) == 1) {
                        extraPositions.add(p);
                    }
                }
                if (c.extraY() >= 0) {
                    BlockPos expectedExtra = core.above(c.extraY());
                    check(c.name() + "_" + lc(dir) + "_extra_marked",
                            extraPositions.size() == c.extras() && extraPositions.contains(expectedExtra));
                    check(c.name() + "_" + lc(dir) + "_extra_reaches_core",
                            core.equals(block.findCore(level, expectedExtra)));
                } else {
                    check(c.name() + "_" + lc(dir) + "_extra_marked",
                            extraPositions.size() == c.extras());
                    check(c.name() + "_" + lc(dir) + "_extra_reaches_core",
                            extraPositions.stream().allMatch(p -> core.equals(block.findCore(level, p))));
                }
            }

            // Поперечное правило чётной ширины (ADR-0035 п.4) в общем helper ещё не реализовано:
            // фиксируем факт метрикой, а не провалом стенда.
            int width = widthAcross(dir, c.dims());
            if (width % 2 == 0) {
                Direction right = rightOf(dir);
                int projMin = Integer.MAX_VALUE;
                for (BlockPos p : shape) {
                    int along = (p.getX() - clicked.getX()) * stepX + (p.getZ() - clicked.getZ()) * stepZ;
                    if (along != 0) continue;
                    int proj = p.getX() * right.getStepX() + p.getZ() * right.getStepZ();
                    if (proj < projMin) projMin = proj;
                }
                int clickProj = clicked.getX() * right.getStepX() + clicked.getZ() * right.getStepZ();
                int expectedClickProj = projMin + width / 2 - 1;
                metric(c.name() + "_" + lc(dir) + "_even_width_click",
                        clickProj == expectedClickProj ? "left_centre" : "shifted");
            }

            metric(c.name() + "_" + lc(dir) + "_cells", manifest.size());

            level.destroyBlock(core, false);
            int left = 0;
            for (BlockPos p : manifest) {
                if (level.getBlockState(p).is(block)) left++;
            }
            check(c.name() + "_" + lc(dir) + "_removed_clean", left == 0);

            phase = 1;
            return false;
        }

        // Отказ на занятой клетке: чужой блок не перезаписывается и не повреждается.
        clearArea(clicked, 8, 10, 8);
        BlockState coreState = block.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 2)
                .setValue(BlockDummyable.FACING, dir);
        BlockPos core = clicked.relative(dir, -c.zOffset());
        List<BlockPos> manifest = new ArrayList<>(block.getFilledPositions(core, dir));
        BlockPos far = manifest.get(manifest.size() - 1);
        level.setBlock(far, Blocks.STONE.defaultBlockState(), 3);
        placeCore(core, coreState);
        boolean placed = block.placeMultiblock(level, core, dir);
        check(c.name() + "_" + lc(dir) + "_occupied_rejected", !placed);
        check(c.name() + "_" + lc(dir) + "_foreign_block_kept", level.getBlockState(far).is(Blocks.STONE));

        clearArea(clicked, 8, 10, 8);
        phase = 0;
        facingIndex++;
        if (facingIndex >= FACINGS.length) {
            facingIndex = 0;
            caseIndex++;
        }
        return false;
    }

    /**
     * Предметное представление и меню-провайдер. {@code getMachineItem()} не
     * регистрирует BlockItem и не управляет дропом, поэтому каждая величина
     * проверяется отдельно: предмет блока, стек машины, лут и MenuProvider.
     */
    private void checkItemRepresentation(Case c, BlockDummyable block, BlockPos core, Direction dir) {
        ItemStack machineItem = block.getMachineItem();
        var item = machineItem.getItem();
        check(c.name() + "_item_registered", item != net.minecraft.world.item.Items.AIR);
        check(c.name() + "_machine_item", !machineItem.isEmpty() && machineItem.is(item));

        BlockState coreState = block.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 2)
                .setValue(BlockDummyable.FACING, dir);
        List<ItemStack> drops = block.getDrops(coreState, level, core, level.getBlockEntity(core));
        boolean dropped = drops.stream().anyMatch(stack -> stack.is(item));
        if (c.dropsSelf()) {
            check(c.name() + "_drops_self", dropped);
        } else {
            // У классов с noLootTable ванильная таблица пуста — фактический дроп проверяет dummy_drops.
            check(c.name() + "_loot_table_empty", drops.isEmpty());
        }

        // Не у каждой машины есть GUI: отсутствие MenuProvider — факт, а не провал,
        // потому что getGuiID/standardOpenBehavior его не создают (#292, #296).
        metric(c.name() + "_menu_provider",
                level.getBlockEntity(core) instanceof net.minecraft.world.MenuProvider);
    }

    /** Клетки, покрытые AABB подсветки; база строит мировые координаты. */    private Set<BlockPos> highlightCells(BlockDummyable block, BlockPos core, Direction dir) {
        Set<BlockPos> cells = new HashSet<>();
        for (AABB box : block.getHighlightBoxes(level, core, dir)) {
            for (int x = (int) Math.floor(box.minX); x <= (int) Math.ceil(box.maxX) - 1; x++) {
                for (int y = (int) Math.floor(box.minY); y <= (int) Math.ceil(box.maxY) - 1; y++) {
                    for (int z = (int) Math.floor(box.minZ); z <= (int) Math.ceil(box.maxZ) - 1; z++) {
                        cells.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        return cells;
    }

    /** Ширина ближней грани: вдоль локальной оси X после поворота. */
    private static int widthAcross(Direction dir, int[] dims) {
        return switch (dir) {
            case NORTH, SOUTH -> dims[4] + dims[5] + 1;
            case EAST, WEST -> dims[2] + dims[3] + 1;
            default -> 0;
        };
    }

    private static Direction rightOf(Direction dir) {
        return dir.getClockWise();
    }

    private void checkFluidTankPorts(BlockDummyable block, BlockPos core, Direction facing) {
        var gas = com.hbm.inventory.fluid.Fluids.GAS.get();
        var tank = (com.hbm.tileentity.storage.TileEntityMachineFluidTank) level.getBlockEntity(core);
        tank.tank.setType(gas);

        Direction along = BlockDummyable.rotateDirection(Direction.SOUTH, facing);
        Direction cross = BlockDummyable.rotateDirection(Direction.EAST, facing);
        Set<BlockPos> expected = Set.of(core.relative(along).relative(cross),
                core.relative(along).relative(cross.getOpposite()),
                core.relative(along.getOpposite()).relative(cross),
                core.relative(along.getOpposite()).relative(cross.getOpposite()));
        String key = "fluid_tank_" + lc(facing);
        check(key + "_modeled_ports", new HashSet<>(block.getPortPositions(core, facing)).equals(expected));
        var duct = (com.hbm.blocks.network.FluidDuctStandard) ModBlocks.FLUID_DUCT.get();
        check(key + "_outward_connection_only", block.getPortConnections(core, facing).stream().allMatch(port -> {
            var proxy = level.getBlockEntity(port.pos().relative(port.dir().getOpposite()));
            return proxy instanceof com.hbm.tileentity.TileEntityProxyCombo combo
                    && combo.canConnect(gas, port.dir()) && !combo.canConnect(gas, port.dir().getOpposite())
                    && duct.canConnectTo(level, port.pos(), port.dir().getOpposite(), gas);
        }));

        BlockPos oldCorner = core.relative(cross, 2).relative(along);
        BlockState oldCornerState = level.getBlockState(oldCorner);
        block.makeExtra(level, oldCorner);
        var proxy = level.getBlockEntity(oldCorner);
        check(key + "_legacy_corner_refuses_gas", proxy instanceof com.hbm.tileentity.TileEntityProxyCombo combo
                && !combo.canConnect(gas, cross) && combo.getDemand(gas, 0) == 0
                && !duct.canConnectTo(level, oldCorner.relative(cross), cross.getOpposite(), gas)
                && !combo.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER, cross).isPresent());
        // Восстанавливаем клетку формы для остальных проверок сценария.
        level.setBlockAndUpdate(oldCorner, oldCornerState);
    }
}
