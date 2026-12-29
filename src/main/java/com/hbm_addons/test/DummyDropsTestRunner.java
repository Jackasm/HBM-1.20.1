package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityHeatBoiler;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * #292: контракт добычи мультиблоков до массового перехода на {@code noLootTable()}.
 *
 * <p>Проверяет фактические {@link ItemEntity}, а не только {@code Block.getDrops}:
 * один предмет машины с ядра, содержимое инвентаря ровно один раз, CREATIVE и
 * выключенный {@code doTileDrops} без дропа, техническое удаление без предмета,
 * снос заглушки не дублирует выдачу, у разбитого котла — запчасти.</p>
 */
public class DummyDropsTestRunner extends TestRunner {

    private record Case(String name, Supplier<Block> block) {}

    private static final Case[] CASES = {
            new Case("furnace_combination", () -> ModBlocks.FURNACE_COMBINATION.get()),
            new Case("press", () -> ModBlocks.MACHINE_PRESS.get()),
            new Case("furnace_iron", () -> ModBlocks.FURNACE_IRON.get()),
            new Case("launch_pad_rusted", () -> ModBlocks.LAUNCH_PAD_RUSTED.get()),
            new Case("solar_boiler", () -> ModBlocks.MACHINE_SOLAR_BOILER.get()),
            new Case("furnace_steel", () -> ModBlocks.FURNACE_STEEL.get()),
            new Case("heater_firebox", () -> ModBlocks.HEATER_FIREBOX.get()),
            new Case("heater_oven", () -> ModBlocks.HEATER_OVEN.get()),
            new Case("machine_ashpit", () -> ModBlocks.MACHINE_ASHPIT.get()),
            // Партия B-3 (#292).
            new Case("machine_crucible", () -> ModBlocks.MACHINE_CRUCIBLE.get()),
            new Case("sat_dock", () -> ModBlocks.SAT_DOCK.get()),
            new Case("ammo_press", () -> ModBlocks.MACHINE_AMMO_PRESS.get()),
            new Case("radio_telex", () -> ModBlocks.RADIO_TELEX.get()),
            // Партия C-1 (#292).
            new Case("arc_welder", () -> ModBlocks.MACHINE_ARC_WELDER.get()),
            new Case("cargo_container", () -> ModBlocks.CARGO_CONTAINER.get()),
            new Case("centrifuge", () -> ModBlocks.MACHINE_CENTRIFUGE.get()),
            new Case("crystallizer", () -> ModBlocks.MACHINE_CRYSTALLIZER.get()),
            // Партия C-2 (#292).
            new Case("fluid_tank", () -> ModBlocks.MACHINE_FLUIDTANK.get()),
            new Case("pump_steam", () -> ModBlocks.PUMP_STEAM.get()),
            new Case("pump_electric", () -> ModBlocks.PUMP_ELECTRIC.get()),
            new Case("rotary_furnace", () -> ModBlocks.MACHINE_ROTARY_FURNACE.get()),
            new Case("sawmill", () -> ModBlocks.MACHINE_SAWMILL.get()),
            // Партия C-3 (#292).
            new Case("compressor", () -> ModBlocks.MACHINE_COMPRESSOR.get()),
            new Case("stirling", () -> ModBlocks.MACHINE_STIRLING.get()),
            new Case("stirling_steel", () -> ModBlocks.MACHINE_STIRLING_STEEL.get()),
            new Case("gas_cent", () -> ModBlocks.MACHINE_GAS_CENT.get()),
            new Case("steam_engine", () -> ModBlocks.MACHINE_STEAM_ENGINE.get()),
            new Case("heater_oilburner", () -> ModBlocks.HEATER_OILBURNER.get()),
            // Партия C-4 (#292). HeatBoiler уже проверяется отдельно (целый/взорванный).
            new Case("launch_pad", () -> ModBlocks.LAUNCH_PAD.get()),
            new Case("soldering_station", () -> ModBlocks.MACHINE_SOLDERING_STATION.get()),
            // Партия C-5 (#292).
            new Case("nuke_custom", () -> ModBlocks.NUKE_CUSTOM.get()),
            // Партия C-6 (#292): API-хвосты простых A/C-классов.
            new Case("vending_machine", () -> ModBlocks.VENDING_MACHINE_SODA.get()),
            new Case("lantern", () -> ModBlocks.LANTERN.get()),
            new Case("lantern_behemoth", () -> ModBlocks.LANTERN_BEHEMOTH.get()),
            new Case("rbmk_blank", () -> ModBlocks.RBMK_BLANK.get()),
            new Case("rbmk_absorber", () -> ModBlocks.RBMK_ABSORBER.get()),
            new Case("rbmk_moderator", () -> ModBlocks.RBMK_MODERATOR.get()),
            new Case("rbmk_reflector", () -> ModBlocks.RBMK_REFLECTOR.get()),
            new Case("fraction_spacer", () -> ModBlocks.FRACTION_SPACER.get()),
            new Case("radar_screen", () -> ModBlocks.RADAR_SCREEN.get()),
            // Партия C-7 (#292): турели.
            new Case("turret_howard", () -> ModBlocks.TURRET_HOWARD.get()),
            new Case("turret_howard_damaged", () -> ModBlocks.TURRET_HOWARD_DAMAGED.get()),
            // Партия C-8 (#292): дроп — structure core, а не предмет блока.
            new Case("compact_launcher", () -> ModBlocks.COMPACT_LAUNCHER.get()),
            new Case("launch_table", () -> ModBlocks.LAUNCH_TABLE.get()),
            new Case("launch_pad_large", () -> ModBlocks.LAUNCH_PAD_LARGE.get()),
    };

    private static final Direction[] FACINGS = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private boolean creative;
    private final FakePlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "dummy_drops")) {
        @Override
        public boolean isCreative() {
            return DummyDropsTestRunner.this.creative;
        }
    };

    public DummyDropsTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    private int caseIndex;
    private int facingIndex;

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
            checkBoiler();
            checkInventoryOnce();
            checkCreativeInventory();
            checkDummyInventory();
            checkRuleInventory(server);
            checkMachineInventory("ammo_press", (com.hbm.blocks.BlockDummyable) ModBlocks.MACHINE_AMMO_PRESS.get(), 10);
            checkMachineInventory("sat_dock", (com.hbm.blocks.BlockDummyable) ModBlocks.SAT_DOCK.get(), 16);
            checkMachineInventory("machine_crucible", (com.hbm.blocks.BlockDummyable) ModBlocks.MACHINE_CRUCIBLE.get(), 10);
            checkOilNoDoubleDrop();
            checkZirnoxDrops();
            finish(checks.stream().allMatch(c -> c.pass));
            return true;
        }

        Case c = CASES[caseIndex];
        BlockDummyable block = (BlockDummyable) c.block().get();
        Direction dir = FACINGS[facingIndex];
        BlockPos clicked = new BlockPos(16 + caseIndex * 24, 200, 8);
        player.setYRot(yawFor(dir));
        player.setXRot(0.0F);

        if (facingIndex == 0) {
            // Только на SOUTH проверяем контексты, чтобы не гонять лишние миры.
            runBreakScenario(c, block, dir, clicked);
            runCreativeScenario(c, block, dir, clicked);
            runRuleScenario(c, block, dir, clicked, server);
            runTechnicalScenario(c, block, dir, clicked);
            checkDummyBreak(c, block, dir, clicked);
        }
        runFacingScenario(c, block, dir, clicked);

        facingIndex++;
        if (facingIndex >= FACINGS.length) {
            facingIndex = 0;
            caseIndex++;
        }
        return false;
    }

    private void runBreakScenario(Case c, BlockDummyable block, Direction dir, BlockPos clicked) {
        BlockPos core = place(block, dir, clicked);
        clearItems(clicked);
        creative = false;
        breakByPlayer(block, core);
        List<ItemStack> drops = itemsNear(clicked);
        check(c.name() + "_survival_one_machine", count(drops, block.getMachineItem().getItem()) == 1);
        check(c.name() + "_survival_only_one_stack", countTotal(drops) == 1);
    }

    private void runCreativeScenario(Case c, BlockDummyable block, Direction dir, BlockPos clicked) {
        BlockPos core = place(block, dir, clicked);
        clearItems(clicked);
        creative = true;
        breakByPlayer(block, core);
        check(c.name() + "_creative_no_machine", count(itemsNear(clicked), block.getMachineItem().getItem()) == 0);
        creative = false;
    }

    private void runRuleScenario(Case c, BlockDummyable block, Direction dir, BlockPos clicked, MinecraftServer server) {
        BlockPos core = place(block, dir, clicked);
        clearItems(clicked);
        GameRules rules = level.getGameRules();
        boolean previous = rules.getBoolean(GameRules.RULE_DOBLOCKDROPS);
        rules.getRule(GameRules.RULE_DOBLOCKDROPS).set(false, server);
        breakByPlayer(block, core);
        check(c.name() + "_no_tile_drops_no_machine", count(itemsNear(clicked), block.getMachineItem().getItem()) == 0);
        rules.getRule(GameRules.RULE_DOBLOCKDROPS).set(previous, server);
    }

    private void runTechnicalScenario(Case c, BlockDummyable block, Direction dir, BlockPos clicked) {
        BlockPos core = place(block, dir, clicked);
        clearItems(clicked);
        level.destroyBlock(core, false);
        check(c.name() + "_technical_no_machine", count(itemsNear(clicked), block.getMachineItem().getItem()) == 0);
    }

    private void checkDummyBreak(Case c, BlockDummyable block, Direction dir, BlockPos clicked) {
        BlockPos core = place(block, dir, clicked);
        clearItems(clicked);
        List<BlockPos> parts = new ArrayList<>(block.getFilledPositions(core, dir));
        BlockPos dummy = parts.get(0);
        breakByPlayer(block, dummy);
        check(c.name() + "_dummy_break_one_machine", count(itemsNear(clicked), block.getMachineItem().getItem()) == 1);
    }

    private void runFacingScenario(Case c, BlockDummyable block, Direction dir, BlockPos clicked) {
        BlockPos core = place(block, dir, clicked);
        clearItems(clicked);
        breakByPlayer(block, core);
        check(c.name() + "_" + lc(dir) + "_one_machine", count(itemsNear(clicked), block.getMachineItem().getItem()) == 1);
    }

    /** Снос заглушки с заполненным инвентарём: машина и содержимое ровно по одному разу. */
    private void checkDummyInventory() {
        BlockDummyable block = (BlockDummyable) ModBlocks.FURNACE_STEEL.get();
        BlockPos clicked = new BlockPos(16, 200, 88);
        BlockPos core = place(block, Direction.SOUTH, clicked);
        clearItems(clicked);
        BlockEntity be = level.getBlockEntity(core);
        if (be == null) {
            check("dummy_inventory_be_present", false);
            return;
        }
        IItemHandler handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null || handler.getSlots() < 2) {
            check("dummy_inventory_handler_present", false);
            return;
        }
        handler.insertItem(0, new ItemStack(Items.IRON_ORE, 3), false);
        handler.insertItem(1, new ItemStack(Items.GOLD_ORE, 2), false);

        List<BlockPos> parts = new ArrayList<>(block.getFilledPositions(core, Direction.SOUTH));
        breakByPlayer(block, parts.get(0));
        List<ItemStack> drops = itemsNear(clicked);
        check("dummy_inventory_machine_once", count(drops, block.getMachineItem().getItem()) == 1);
        check("dummy_inventory_ores_once",
                stackCount(drops, Items.IRON_ORE) == 3 && stackCount(drops, Items.GOLD_ORE) == 2);
        check("dummy_inventory_no_duplicates", countTotal(drops) == 3);
    }

    /** {@code doTileDrops=false} с заполненным инвентарём: ни машины, ни содержимого. */
    private void checkRuleInventory(MinecraftServer server) {
        BlockDummyable block = (BlockDummyable) ModBlocks.FURNACE_STEEL.get();
        BlockPos clicked = new BlockPos(16, 200, 104);
        BlockPos core = place(block, Direction.SOUTH, clicked);
        clearItems(clicked);
        BlockEntity be = level.getBlockEntity(core);
        if (be == null) {
            check("rule_inventory_be_present", false);
            return;
        }
        IItemHandler handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null || handler.getSlots() < 2) {
            check("rule_inventory_handler_present", false);
            return;
        }
        handler.insertItem(0, new ItemStack(Items.IRON_ORE, 3), false);
        handler.insertItem(1, new ItemStack(Items.GOLD_ORE, 2), false);

        GameRules rules = level.getGameRules();
        boolean previous = rules.getBoolean(GameRules.RULE_DOBLOCKDROPS);
        rules.getRule(GameRules.RULE_DOBLOCKDROPS).set(false, server);
        breakByPlayer(block, core);
        check("rule_inventory_no_drops", itemsNear(clicked).isEmpty());
        rules.getRule(GameRules.RULE_DOBLOCKDROPS).set(previous, server);
    }

    /**
     * CREATIVE: машина не дропается, содержимое инвентаря — выпадает
     * (решение владельца 13.11.2026).
     */
    private void checkCreativeInventory() {
        BlockDummyable block = (BlockDummyable) ModBlocks.FURNACE_STEEL.get();
        BlockPos clicked = new BlockPos(16, 200, 72);
        BlockPos core = place(block, Direction.SOUTH, clicked);
        clearItems(clicked);
        BlockEntity be = level.getBlockEntity(core);
        if (be == null) {
            check("creative_inventory_be_present", false);
            return;
        }
        IItemHandler handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null || handler.getSlots() < 2) {
            check("creative_inventory_handler_present", false);
            return;
        }
        handler.insertItem(0, new ItemStack(Items.IRON_ORE, 3), false);
        handler.insertItem(1, new ItemStack(Items.GOLD_ORE, 2), false);

        creative = true;
        breakByPlayer(block, core);
        List<ItemStack> drops = itemsNear(clicked);
        check("creative_no_machine", count(drops, block.getMachineItem().getItem()) == 0);
        check("creative_inventory_drops",
                stackCount(drops, Items.IRON_ORE) == 3 && stackCount(drops, Items.GOLD_ORE) == 2);
        creative = false;
    }

    /**
     * Инвентарь трёх машин, переведённых на общий ITEM_HANDLER (#302): заполняем
     * реальные слоты через {@link ItemStackHandler}, проверяем состояние до сноса
     * и точные дропы после — ядро, заглушка и CREATIVE.
     */
    private void checkMachineInventory(String name, BlockDummyable block, int slots) {
        // Позиции внутри загруженной тестовой зоны: дальние z не попадают в entity-тик,
        // и itemsNear() не видит дроп, хотя он создан.
        BlockPos clicked = new BlockPos(16, 200, 100 + inventoryCase * 10);
        inventoryCase++;

        ItemStack a = new ItemStack(Items.IRON_ORE, 3);
        ItemStack b = new ItemStack(slots == 16 ? ModItems.SAT_MAPPER.get() : ModItems.INGOT_STEEL.get(), 2);
        if (slots == 16) {
            b.getOrCreateTag().putString("hbm_test", "chip");
        }

        checkInventoryBreak(name + "_core", block, clicked, slots, a, b, false, false);
        checkInventoryBreak(name + "_dummy", block, clicked, slots, a, b, true, false);
        checkInventoryBreak(name + "_creative", block, clicked, slots, a, b, false, true);
    }

    private int inventoryCase;

    private void checkInventoryBreak(String label, BlockDummyable block, BlockPos clicked, int slots,
                                     ItemStack a, ItemStack b, boolean breakDummy, boolean creativeMode) {
        BlockPos core = place(block, Direction.SOUTH, clicked);
        clearItems(clicked);

        BlockEntity be = level.getBlockEntity(core);
        if (be == null) {
            check(label + "_be_present", false);
            return;
        }
        var cap = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (!(cap instanceof ItemStackHandler handler) || handler.getSlots() != slots) {
            check(label + "_handler", false);
            return;
        }

        handler.setStackInSlot(0, a.copy());
        handler.setStackInSlot(slots - 1, b.copy());
        check(label + "_fixture_before_break",
                ItemStack.matches(handler.getStackInSlot(0), a)
                        && ItemStack.matches(handler.getStackInSlot(slots - 1), b));

        creative = creativeMode;
        if (breakDummy) {
            List<BlockPos> parts = new ArrayList<>(block.getFilledPositions(core, Direction.SOUTH));
            breakByPlayer(block, parts.get(0));
        } else {
            breakByPlayer(block, core);
        }
        creative = false;

        List<ItemStack> drops = itemsNear(clicked);
        check(label + "_machine_once", count(drops, block.getMachineItem().getItem()) == (creativeMode ? 0 : 1));
        check(label + "_stack_a_once", hasExactStack(drops, a));
        check(label + "_stack_b_once", hasExactStack(drops, b));
        check(label + "_no_duplicates", countTotal(drops) == (creativeMode ? 2 : 3));
    }

    private static boolean hasExactStack(List<ItemStack> drops, ItemStack expected) {
        return drops.stream().anyMatch(stack -> stack.is(expected.getItem())
                && stack.getCount() == expected.getCount()
                && ItemStack.matches(stack, expected));
    }

    /**
     * Нефтяная машина сама выдаёт предмет в {@code playerWillDestroy}; база
     * не должна добавлять второй. Это проверка совместимости до перевода
     * нефтяного эпика на общий контракт.
     */
    private void checkOilNoDoubleDrop() {
        BlockDummyable refinery = (BlockDummyable) ModBlocks.MACHINE_REFINERY.get();
        BlockPos clicked = new BlockPos(16, 200, 200);
        BlockPos core = place(refinery, Direction.SOUTH, clicked);
        if (level.getBlockEntity(core) == null) {
            metric("refinery_placed", false);
            return;
        }
        clearItems(clicked);
        breakByPlayer(refinery, core);
        check("refinery_player_break_single_item", count(itemsNear(clicked), refinery.getMachineItem().getItem()) == 1);
    }

    /**
     * ZirnoxDestroyed: в 1.7.10 дроп — 6 бетона, 4 трубы, 2 решётки,
     * 6 металлолома, 2 графита, 4 осадка. В порте это делает onRemove;
     * проверяем ровно один комплект и отсутствие предмета-блока.
     */
    private void checkZirnoxDrops() {
        BlockDummyable zirnox = (BlockDummyable) ModBlocks.ZIRNOX_DESTROYED.get();
        BlockPos clicked = new BlockPos(16, 200, 232);
        BlockPos core = place(zirnox, Direction.SOUTH, clicked);
        if (level.getBlockEntity(core) == null) {
            metric("zirnox_placed", false);
            return;
        }
        clearItems(clicked);
        breakByPlayer(zirnox, core);
        List<ItemStack> drops = itemsNear(clicked);

        check("zirnox_concrete_smooth", stackCount(drops, ModBlocks.CONCRETE_SMOOTH.get().asItem()) == 6);
        check("zirnox_pipe_steel", stackCount(drops, ModItems.PIPE_STEEL.get()) == 4);
        check("zirnox_steel_grate", stackCount(drops, ModBlocks.STEEL_GRATE.get().asItem()) == 2);
        check("zirnox_debris_metal", stackCount(drops, ModItems.DEBRIS_METAL.get()) == 6);
        check("zirnox_debris_graphite", stackCount(drops, ModItems.DEBRIS_GRAPHITE.get()) == 2);
        check("zirnox_fallout", stackCount(drops, ModItems.FALLOUT.get()) == 4);
        check("zirnox_no_extra_stacks", countTotal(drops) == 6);
    }

    private void checkBoiler() {
        BlockDummyable boiler = (BlockDummyable) ModBlocks.MACHINE_HEAT_BOILER.get();
        BlockPos clicked = new BlockPos(16, 200, 40);
        player.setYRot(0.0F);

        BlockPos core = place(boiler, Direction.SOUTH, clicked);
        clearItems(clicked);
        breakByPlayer(boiler, core);
        List<ItemStack> drops = itemsNear(clicked);
        check("boiler_intact_machine", count(drops, ModItems.MACHINE_HEAT_BOILER.get()) == 1);
        check("boiler_intact_no_parts", count(drops, ModItems.INGOT_STEEL.get()) == 0);

        core = place(boiler, Direction.SOUTH, clicked);
        if (level.getBlockEntity(core) instanceof TileEntityHeatBoiler be) be.hasExploded = true;
        clearItems(clicked);
        breakByPlayer(boiler, core);
        drops = itemsNear(clicked);
        check("boiler_exploded_no_machine", count(drops, ModItems.MACHINE_HEAT_BOILER.get()) == 0);
        check("boiler_exploded_steel", stackCount(drops, ModItems.INGOT_STEEL.get()) == 4);
        check("boiler_exploded_copper", stackCount(drops, ModItems.PLATE_COPPER.get()) == 8);

        // Взрыв/техническое разрушение взорванного котла: без игрока и без дропа.
        core = place(boiler, Direction.SOUTH, clicked);
        if (level.getBlockEntity(core) instanceof TileEntityHeatBoiler be) be.hasExploded = true;
        clearItems(clicked);
        level.destroyBlock(core, false);
        check("boiler_exploded_technical_removal_no_drops", itemsNear(clicked).isEmpty());

        // Настоящий взрыв: переполненный выходной бак + тепло → tryConvert → ExplosionVNT.
        core = place(boiler, Direction.SOUTH, clicked);
        clearItems(clicked);
        if (level.getBlockEntity(core) instanceof TileEntityHeatBoiler live) {
            live.tanks[0].setType(Fluids.WATER.get());
            live.tanks[0].setFill(live.tanks[0].getMaxFill());
            live.tanks[1].setFill(live.tanks[1].getMaxFill());
            live.heat = TileEntityHeatBoiler.maxHeat;
            for (int i = 0; i < 3 && !live.hasExploded; i++) live.tick();

            check("boiler_real_explosion_flag", live.hasExploded);
            check("boiler_real_explosion_no_boiler_item",
                    count(itemsNear(clicked), ModItems.MACHINE_HEAT_BOILER.get()) == 0);
            check("boiler_real_explosion_no_parts",
                    stackCount(itemsNear(clicked), ModItems.INGOT_STEEL.get()) == 0);
            metric("ACTUAL_BOILER_EXPLOSION", "PASS");
        } else {
            check("boiler_real_explosion_setup", false);
        }
    }

    private void checkInventoryOnce() {
        BlockDummyable block = (BlockDummyable) ModBlocks.FURNACE_STEEL.get();
        BlockPos clicked = new BlockPos(16, 200, 56);
        BlockPos core = place(block, Direction.SOUTH, clicked);
        clearItems(clicked);

        BlockEntity be = level.getBlockEntity(core);
        if (be == null) {
            check("inventory_be_present", false);
            return;
        }
        IItemHandler handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        check("inventory_handler_present", handler != null);
        if (handler == null || handler.getSlots() < 2) return;

        handler.insertItem(0, new ItemStack(Items.IRON_ORE, 3), false);
        handler.insertItem(1, new ItemStack(Items.GOLD_ORE, 2), false);

        breakByPlayer(block, core);
        List<ItemStack> drops = itemsNear(clicked);
        check("inventory_machine_once", count(drops, block.getMachineItem().getItem()) == 1);
        check("inventory_iron_ore_once", stackCount(drops, Items.IRON_ORE) == 3);
        check("inventory_gold_ore_once", stackCount(drops, Items.GOLD_ORE) == 2);
    }

    private BlockPos place(BlockDummyable block, Direction dir, BlockPos clicked) {
        clearArea(clicked, 10, 10, 10);
        clearItems(clicked);
        BlockPos core = clicked.relative(dir, -block.getZOffset());
        block.setPlacedBy(level, clicked, block.defaultBlockState(), player, new ItemStack(block));
        return core;
    }

    private void breakByPlayer(BlockDummyable block, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        block.playerWillDestroy(level, pos, state, player);
        level.destroyBlock(pos, false);
    }

    private void clearItems(BlockPos center) {
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(center).inflate(12))) {
            entity.discard();
        }
    }

    private List<ItemStack> itemsNear(BlockPos center) {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(center).inflate(12))) {
            stacks.add(entity.getItem());
        }
        return stacks;
    }

    private static int count(List<ItemStack> stacks, Item item) {
        return (int) stacks.stream().filter(stack -> stack.is(item)).count();
    }

    private static int stackCount(List<ItemStack> stacks, Item item) {
        return stacks.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static int countTotal(List<ItemStack> stacks) {
        return stacks.size();
    }
}
