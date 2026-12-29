package com.hbm_addons.test;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.blocks.machine.rbmk.RBMKConsole;
import com.hbm.blocks.machine.rbmk.RBMKCraneConsole;
import com.hbm.blocks.machine.rbmk.RBMKMiniPanel;
import com.hbm.blocks.network.RadioTorchBase;
import com.hbm.inventory.container.ContainerAnvil;
import com.hbm.inventory.container.ContainerRBMKControl;
import com.hbm.inventory.recipes.AnvilRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemRBMKTool;
import com.hbm.network.server.RBMKControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAutomaticControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKCrane;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel.Settings;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRadioPanel.DisplayOptions;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.tileentity.network.TileEntityRadioTorchController;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;

public final class RBMKControlsTestRunner extends TestRunner {
    private static final BlockPos CONTROL = new BlockPos(4, 200, 4);
    private static final BlockPos CONSOLE_PLACEMENT = CONTROL.north(10);
    private static final int CENTER = TileEntityRBMKConsole.CELL_COUNT / 2;
    private static final int AUTO_CELL = CENTER + 3 * TileEntityRBMKConsole.GRID_SIZE;
    private static final double FRESH_UEU = 100_000_000;
    private final FakePlayer player;
    private TileEntityRBMKConsole console;
    private ContainerRBMKControl menu;
    private TileEntityRBMKColumn manual;
    private TileEntityRBMKColumn receiver;
    private TileEntityRBMKColumn other;
    private TileEntityRBMKAutomaticControl automatic;
    private boolean telemetryChecked;

    public RBMKControlsTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "rbmk_controls"));
    }

    private void verifyAnvilRecycling() {
        List<Block> expected = List.of(ModBlocks.RBMK_MODERATOR.get(), ModBlocks.RBMK_ABSORBER.get(),
                ModBlocks.RBMK_REFLECTOR.get(), ModBlocks.RBMK_CONTROL.get(), ModBlocks.RBMK_CONTROL_MOD.get(),
                ModBlocks.RBMK_CONTROL_AUTO.get(), ModBlocks.RBMK_ROD_REASIM.get(), ModBlocks.RBMK_ROD_REASIM_MOD.get(),
                ModBlocks.RBMK_OUTGASSER.get(), ModBlocks.RBMK_STORAGE.get(), ModBlocks.RBMK_ROD.get(),
                ModBlocks.RBMK_ROD_MOD.get(), ModBlocks.RBMK_BOILER.get(), ModBlocks.RBMK_COOLER.get());
        var recipes = AnvilRecipes.getConstruction();
        var inventory = player.getInventory();
        ContainerAnvil anvil = new ContainerAnvil(2, inventory, 4);
        for (Block block : expected) {
            String id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block).getPath();
            ItemStack input = new ItemStack(block);
            var matches = recipes.stream().filter(recipe ->
                    recipe.getOverlay() == AnvilRecipes.OverlayType.RECYCLING && recipe.getDisplay().is(input.getItem())).toList();
            check("anvil_unique_" + id, matches.size() == 1);
            if (matches.size() != 1) continue;

            var recipe = matches.get(0);
            inventory.setItem(0, input);
            anvil.tryCraft(recipes.indexOf(recipe), false);
            boolean crafted = !inventory.contains(new ItemStack(block));
            for (var output : recipe.output) {
                ItemStack stack = output.getStack();
                crafted &= inventory.countItem(stack.getItem()) == stack.getCount();
            }
            check("anvil_recycles_" + id, crafted);
            inventory.clearContent();
        }
    }


    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            verifyAnvilRecycling();
            clearArea(CONTROL, 13, 7, 15);
            manual = column(ModBlocks.RBMK_CONTROL.get(), CONTROL);
            other = column(ModBlocks.RBMK_CONTROL_MOD.get(), CONTROL.north());
            TileEntityRBMKColumn source = column(ModBlocks.RBMK_ROD.get(), CONTROL.west());
            receiver = column(ModBlocks.RBMK_ROD.get(), CONTROL.east());
            automatic = (TileEntityRBMKAutomaticControl) column(ModBlocks.RBMK_CONTROL_AUTO.get(), CONTROL.south(3));

            player.setYRot(0);
            RBMKConsole consoleBlock = (RBMKConsole) ModBlocks.RBMK_CONSOLE.get();
            consoleBlock.setPlacedBy(level, CONSOLE_PLACEMENT, consoleBlock.defaultBlockState(), player, new ItemStack(consoleBlock));
            BlockPos consolePos = CONSOLE_PLACEMENT.south();
            if (!(level.getBlockEntity(consolePos) instanceof TileEntityRBMKConsole placed)
                    || manual == null || other == null || source == null || receiver == null || automatic == null) {
                check("control_blocks_formed", false);
                finish(false);
                return true;
            }
            console = placed;
            check("control_blocks_formed", true);
            check("console_multiblock_formed", level.getBlockState(consolePos.above(3).east(2)).is(consoleBlock));
            player.setPos(consolePos.getX() + 0.5, consolePos.getY(), consolePos.getZ() + 1.5);
            check("tool_links_from_column_top",
                    useTool(CONTROL.above(RBMKColumn.COLUMN_HEIGHT)) && useTool(consolePos)
                            && console.columnAt(CENTER) == manual);
            load(source, new ItemStack(ModItems.RBMK_FUEL_PO210BE.get()));
            load(receiver, new ItemStack(ModItems.RBMK_FUEL_UEU.get()));

            menu = new ContainerRBMKControl(1, player.getInventory(), console);
            check("manual_and_auto_report_distinct_types",
                    (menu.value(CENTER) & 7) == 1 && (menu.value(AUTO_CELL) & 7) == 2);
            check("automatic_rod_cannot_be_selected_for_manual_drive",
                    !menu.clickMenuButton(player, AUTO_CELL));
            check("console_assigns_and_selects_color_group", menu.clickMenuButton(player, CENTER)
                    && menu.clickMenuButton(player, ContainerRBMKControl.ASSIGN_GROUP + 1)
                    && menu.clickMenuButton(player, ContainerRBMKControl.CLEAR)
                    && menu.clickMenuButton(player, ContainerRBMKControl.SELECT_GROUP)
                    && menu.selected(CENTER));
            check("group_receives_opening_command", menu.clickMenuButton(player, ContainerRBMKControl.OPENING + 60)
                    && manual.saveWithoutMetadata().getDouble("controlTarget") == 0.6
                    && other.saveWithoutMetadata().getDouble("controlTarget") == 0);

            ContainerRBMKControl autoMenu = new ContainerRBMKControl(2, player.getInventory(), automatic);
            int field = ContainerRBMKControl.AUTO_SETTING_STRIDE;
            check("automatic_regulator_accepts_menu_settings", autoMenu.clickMenuButton(player, 200)
                    && autoMenu.clickMenuButton(player, field + 400)
                    && autoMenu.clickMenuButton(player, 2 * field + 20)
                    && autoMenu.clickMenuButton(player, 3 * field + 80));
            check("linear_curve", automatic.openingAt(300) == 50);
            check("quadratic_rise", autoMenu.clickMenuButton(player, 4 * field + 1) && automatic.openingAt(300) == 35);
            check("quadratic_fall", autoMenu.clickMenuButton(player, 4 * field + 2) && automatic.openingAt(300) == 65);
            check("invalid_settings_and_actions_rejected", !autoMenu.clickMenuButton(player, 3 * field + 101)
                    && !menu.clickMenuButton(player, Integer.MAX_VALUE));
            automatic.setHeat(305);
            verifyDisplay();
            verifyRadioPanels();
            verifyTerminal();
            verifyCrane();
            verifyConsoleMonitors();
            check("control_packet_preserves_large_action", packetRoundTrip(2, 4 * field + 2));
            check("link_and_auto_settings_round_trip", roundTrips(console) && roundTrips(automatic));
        }
        if (!telemetryChecked && tickCount >= 10 && level.getGameTime() % 10 == 0) {
            telemetryChecked = true;
            verifyTelemetryPanels();
        }
        if (tickCount == 8) {
            double target = automatic.saveWithoutMetadata().getDouble("controlTarget");
            check("automatic_rod_updates_its_target_from_heat", target > 0.3 && target < 0.8
                    && automatic.controlOpening() > 0);
        }
        if (tickCount == 260) {
            check("manual_rod_reaches_commanded_opening", Math.abs(manual.controlOpening() - 0.6) < 0.001);
            check("console_opening_allows_fuel_burnup",
                    receiver.saveWithoutMetadata().getCompound("fuel").getCompound("tag").getDouble("yield") < FRESH_UEU);
            check("map_rotation_clears_previous_selection", menu.clickMenuButton(player, ContainerRBMKControl.ROTATE)
                    && !menu.selected(CENTER) && console.columnAt(CENTER) == manual);
            check("scram_commands_all_manual_rods_closed", menu.clickMenuButton(player, ContainerRBMKControl.SCRAM)
                    && manual.saveWithoutMetadata().getDouble("controlTarget") == 0);
        }
        if (tickCount == 500) {
            check("scram_closes_manual_rod", manual.controlOpening() == 0);
            finish(checks.stream().allMatch(check -> check.pass));
            return true;
        }
        return false;
    }

    private void verifyDisplay() {
        BlockPos pos = CONTROL.north(5);
        var block = (RBMKMiniPanel) ModBlocks.RBMK_DISPLAY.get();
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        var display = (TileEntityRBMKDisplay) level.getBlockEntity(pos);
        int center = TileEntityRBMKDisplay.CELL_COUNT / 2;
        check("mini_display_links_with_existing_tool", display != null && useTool(CONTROL) && useTool(pos)
                && display.background(center) == 0xFF0000 && display.indicator(center - 1) != 0);
        if (display == null) return;
        check("mini_display_rotation_moves_fuel_indicator", block.onScrew(level, player, pos, Direction.NORTH,
                0.5F, 0.5F, 0.5F, IToolable.ToolType.SCREWDRIVER)
                && display.background(center) == 0xFF0000 && display.indicator(center + 7) != 0
                && display.indicator(center - 1) == 0);
        check("mini_display_link_and_rotation_round_trip", roundTrips(display));
        var client = new TileEntityRBMKDisplay(pos, block.defaultBlockState());
        client.load(display.getUpdateTag());
        check("mini_display_sync_preserves_colors", client.background(center) == display.background(center)
                && client.indicator(center + 7) == display.indicator(center + 7));
    }

    private void verifyRadioPanels() {
        var keypad = placeRadio(ModBlocks.RBMK_KEY_PAD.get(), CONTROL.west(4), Direction.EAST);
        var lever = placeRadio(ModBlocks.RBMK_LEVER.get(), CONTROL.west(5), Direction.NORTH);
        var indicator = placeRadio(ModBlocks.RBMK_INDICATOR.get(), CONTROL.west(6), Direction.NORTH);
        if (keypad == null || lever == null || indicator == null) {
            check("radio_panels_formed", false);
            return;
        }
        check("radio_panels_formed", keypad.kind().count == 4 && lever.kind().count == 2 && indicator.kind().count == 6);

        configureRadio(keypad, 1, new Settings(true, false, 0x112233, "Key", "rbmk-test-a", "17", "", 0, 0));
        configureRadio(indicator, 0, new Settings(true, true, 0xFF0000, "Alarm", "rbmk-test-a", "", "", 17, 18));
        configureRadio(indicator, 1, new Settings(true, false, 0xFF8800, "Invert", "rbmk-test-a", "", "", 20, 10));
        BlockPos at = keypad.getBlockPos();
        var hit = new BlockHitResult(new Vec3(at.getX() + 0.75, at.getY() + 0.75, at.getZ() + 0.75),
                Direction.EAST, at, false);
        check("rotated_keypad_selects_front_button", keypad.getBlockState().getBlock()
                .use(keypad.getBlockState(), level, at, player, InteractionHand.MAIN_HAND, hit).consumesAction());
        RTTYSystem.updateBroadcastQueue();
        tickRadio(indicator);
        check("keypad_pulse_reaches_indicator", "17".equals(radioSignal("rbmk-test-a"))
                && indicator.lit(0) && !indicator.lit(1));
        for (int i = 0; i < 7; i++) tickRadio(keypad);
        check("keypad_pulse_releases", !keypad.lit(1));
        configureRadio(keypad, 0, new Settings(true, true, 0x22FF22, "", "rbmk-test-b", "5", "", 0, 0));
        keypad.activate(0);
        tickRadio(keypad);
        RTTYSystem.updateBroadcastQueue();
        check("latched_key_broadcasts", "5".equals(radioSignal("rbmk-test-b")) && keypad.lit(0));
        keypad.activate(0);

        configureRadio(lever, 0, new Settings(true, false, 0xFFFFFF, "Lever", "rbmk-test-c", "on", "off", 0, 0));
        lever.activate(0);
        for (int i = 0; i < 9; i++) tickRadio(lever);
        RTTYSystem.updateBroadcastQueue();
        check("lever_waits_until_end_of_travel", radioSignal("rbmk-test-c") == null && lever.progress(0) == 9);
        tickRadio(lever);
        RTTYSystem.updateBroadcastQueue();
        check("lever_sends_on_at_end_of_travel", "on".equals(radioSignal("rbmk-test-c")));
        lever.activate(0);
        for (int i = 0; i < 10; i++) tickRadio(lever);
        RTTYSystem.updateBroadcastQueue();
        check("lever_sends_off_at_end_of_travel", "off".equals(radioSignal("rbmk-test-c"))
                && lever.progress(0) == 0);
        check("radio_settings_and_state_round_trip", roundTrips(keypad) && roundTrips(lever) && roundTrips(indicator));
        check("radio_settings_require_matching_menu", !keypad.hasPermission(player));
    }

    private void verifyTelemetryPanels() {
        var gauge = placeRadio(ModBlocks.RBMK_GAUGE.get(), CONTROL.west(7), Direction.NORTH);
        var numitron = placeRadio(ModBlocks.RBMK_NUMITRON.get(), CONTROL.west(8), Direction.NORTH);
        var graph = placeRadio(ModBlocks.RBMK_GRAPH.get(), CONTROL.west(9), Direction.NORTH);
        if (gauge == null || numitron == null || graph == null) {
            check("telemetry_panels_formed", false);
            return;
        }
        check("telemetry_panels_formed", gauge.kind().count == 4 && numitron.kind().count == 2 && graph.kind().count == 2);
        configureRadio(gauge, 0, new Settings(true, false, 0xAAFFEE, "Gauge", "rbmk-telemetry", "", "", -100, 100));
        configureRadio(numitron, 0, new Settings(true, false, 0xAAFFEE, "Counter", "rbmk-telemetry", "", "", 0, 0,
                new DisplayOptions(false, false, true, false, 0x7F)));
        configureRadio(graph, 0, new Settings(true, false, 0xAAFFEE, "Graph", "rbmk-telemetry", "", "", 0, 50,
                new DisplayOptions(true, false, false, false, 0x7F)));
        RTTYSystem.broadcast(level, "rbmk-telemetry", "-25");
        RTTYSystem.updateBroadcastQueue();
        tickRadio(gauge);
        tickRadio(numitron);
        tickRadio(graph);
        check("gauge_scales_negative_reading", gauge.reading(0) == -25 && gauge.needleFraction(0) == 0.375);
        check("numitron_pads_signed_reading", numitron.reading(0) == -25 && "-000025".equals(numitron.displayText(0)));
        check("graph_samples_and_scales_history", graph.sample(0, 29) == -25 && graph.graphMinimum(0) == -25
                && graph.graphMaximum(0) == 50);

        RTTYSystem.broadcast(level, "rbmk-telemetry", "-999999999999999999");
        RTTYSystem.updateBroadcastQueue();
        configureRadio(numitron, 1, new Settings(true, false, 0xAAFFEE, "", "rbmk-telemetry", "", "", 0, 0,
                new DisplayOptions(false, false, false, true, 0x7E)));
        tickRadio(numitron);
        tickRadio(graph);
        check("numitron_handles_overflow_and_digit_mask", "-999999".equals(numitron.displayText(0))
                && numitron.displayText(1).length() == 7 && numitron.displayText(1).endsWith(" "));
        check("graph_shifts_older_sample", graph.sample(0, 28) == -25 && graph.sample(0, 29) == -999999999999999999L);
        check("telemetry_settings_and_samples_round_trip", roundTrips(gauge) && roundTrips(numitron) && roundTrips(graph));
    }

    private void verifyConsoleMonitors() {
        check("console_monitor_selects_non_manual_columns", menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_SELECT)
                && menu.clickMenuButton(player, AUTO_CELL) && menu.selected(AUTO_CELL));
        check("console_monitor_configures_and_averages_temperature",
                menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_CYCLE)
                        && menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_ASSIGN)
                        && console.screenType(0) == TileEntityRBMKConsole.ScreenType.COLUMN_TEMP
                        && console.getUpdateTag().getIntArray("screenReadings")[0] == 3050);

        int fuelCell = CENTER - 1;
        check("console_second_monitor_samples_only_fueled_columns",
                menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_SELECT + 1)
                        && menu.clickMenuButton(player, fuelCell)
                        && menu.clickMenuButton(player, CENTER)
                        && menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_CYCLE)
                        && menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_CYCLE)
                        && menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_ASSIGN)
                        && console.screenType(1) == TileEntityRBMKConsole.ScreenType.FUEL_DEPLETION
                        && console.getUpdateTag().getIntArray("screenReadings")[1] == 0);
        check("console_monitor_does_not_drive_rods_while_editing",
                !menu.clickMenuButton(player, ContainerRBMKControl.OPENING + 5)
                        && manual.saveWithoutMetadata().getDouble("controlTarget") == 0.6);
        var client = new TileEntityRBMKConsole(console.getBlockPos(), console.getBlockState());
        client.load(console.getUpdateTag());
        check("console_world_map_and_screen_sync",
                client.mapBackground(CENTER) == 0xFF0000 && client.mapIndicator(fuelCell) != 0
                        && console.screenText(0).equals(client.screenText(0)));
        check("console_monitor_settings_persist", roundTrips(console)
                && menu.clickMenuButton(player, ContainerRBMKControl.MONITOR_CLOSE) && menu.activeMonitor() == -1);
    }

    private void verifyCrane() {
        BlockPos center = CONTROL.south(9);
        BlockPos station = center.east(6);
        TileEntityRBMKColumn source = column(ModBlocks.RBMK_ROD.get(), center);
        var craneBlock = (RBMKCraneConsole) ModBlocks.RBMK_CRANE.get();
        craneBlock.setPlacedBy(level, station, craneBlock.defaultBlockState(), player, new ItemStack(craneBlock));
        BlockPos core = craneBlock.findCore(level, station);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityRBMKCrane crane) || source == null) {
            check("crane_and_source_formed", false);
            return;
        }
        check("crane_and_source_formed", true);
        BlockPos destination = center.relative(crane.forward());
        TileEntityRBMKColumn storage = column(ModBlocks.RBMK_STORAGE.get(), destination);
        BlockPos obstacle = center.relative(crane.forward(), 2).above(RBMKColumn.COLUMN_HEIGHT + 1 + TileEntityRBMKCrane.GIRDER_HEIGHT);
        level.setBlockAndUpdate(obstacle, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        check("crane_tool_links_above_fuel_and_stops_at_obstacle",
                useTool(center.above(RBMKColumn.COLUMN_HEIGHT)) && useTool(station)
                        && center.equals(crane.target()) && crane.frontSpan() == 1);

        var rod = new ItemStack(ModItems.RBMK_FUEL_PO210BE.get());
        rod.getOrCreateTag().putDouble("hull", 350);
        load(source, rod);
        crane.tickControls(0, 0, true);
        for (int i = 1; i < 10; i++) crane.tickControls(1, 0, false);
        check("crane_lowers_without_horizontal_motion", crane.busy() && crane.front() == 0 && !crane.loaded());
        check("crane_active_cycle_round_trips", roundTrips(crane));
        for (int i = 10; i < TileEntityRBMKCrane.LIFT_TICKS; i++) crane.tickControls(0, 0, false);
        check("crane_extracts_hot_fuel_and_preserves_temperature",
                crane.loaded() && crane.cargoHeat() == 350 && source.saveWithoutMetadata().getCompound("fuel").isEmpty());
        for (int i = 0; i < TileEntityRBMKCrane.LIFT_TICKS; i++) crane.tickControls(0, 0, false);
        for (int i = 0; i < 30; i++) crane.tickControls(1, 0, false);
        check("crane_stops_at_girder_limit", crane.front() == 1 && destination.equals(crane.currentColumnPos()));
        crane.tickControls(0, 0, true);
        for (int i = 1; i < TileEntityRBMKCrane.LIFT_TICKS; i++) crane.tickControls(0, 0, false);
        boolean stored = storage != null && storage.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER)
                .map(items -> items.getStackInSlot(11)).filter(stack -> stack.is(ModItems.RBMK_FUEL_PO210BE.get())
                        && stack.getOrCreateTag().getDouble("hull") == 350).isPresent();
        check("crane_deposits_rod_at_storage_input", stored && !crane.loaded());
        craneBlock.onScrew(level, player, station, Direction.UP, 0.5F, 0.5F, 0.5F,
                IToolable.ToolType.SCREWDRIVER);
        check("crane_rotates_girder_and_saves_orientation", crane.girderRotation() == 90 && roundTrips(crane));
    }

    private void verifyTerminal() {
        BlockPos at = CONTROL.west(10);
        var block = ModBlocks.RBMK_TERMINAL.get();
        level.setBlockAndUpdate(at, block.defaultBlockState());
        if (!(level.getBlockEntity(at) instanceof TileEntityRBMKTerminal terminal)) {
            check("terminal_formed", false);
            return;
        }
        check("terminal_formed", true);
        check("terminal_permission_requires_its_menu", !terminal.hasPermission(player));
        var previousMenu = player.containerMenu;
        player.containerMenu = terminal.createMenu(93, player.getInventory(), player);
        try {
            check("terminal_accepts_nearby_bound_menu", terminal.hasPermission(player));
        } finally {
            player.containerMenu = previousMenu;
        }

        terminalCommand(terminal, "send blocked");
        check("terminal_requires_channel_before_sending", terminal.channel().isEmpty()
                && terminal.line(1).getString().equals("send blocked"));
        terminalCommand(terminal, "chan rbmk-term-tx");
        terminalCommand(terminal, "send payload with spaces");
        RTTYSystem.updateBroadcastQueue();
        check("terminal_sends_complete_signal_once", "payload with spaces".equals(radioSignal("rbmk-term-tx")));
        terminalCommand(terminal, "start repeat");
        TileEntityRBMKTerminal.serverTick(level, at, terminal.getBlockState(), terminal);
        RTTYSystem.updateBroadcastQueue();
        check("terminal_repeat_and_history_round_trip", "repeat".equals(radioSignal("rbmk-term-tx"))
                && terminal.repeating() && roundTrips(terminal));

        BlockPos torchPos = at.east();
        var torch = ModBlocks.RADIO_TORCH_CONTROLLER.get();
        level.setBlockAndUpdate(torchPos, torch.defaultBlockState().setValue(RadioTorchBase.FACING, Direction.WEST));
        if (level.getBlockEntity(torchPos) instanceof TileEntityRadioTorchController controller) {
            controller.channel = "rbmk-term-rx";
            RTTYSystem.broadcast(level, controller.channel, "write!external:reply");
            RTTYSystem.updateBroadcastQueue();
            controller.tick();
            check("terminal_displays_reply_from_radio_controller", "external reply".equals(terminal.line(0).getString()));
            RTTYSystem.broadcast(level, controller.channel, "submit!stop");
            RTTYSystem.updateBroadcastQueue();
            controller.tick();
            check("terminal_stops_repeat_via_radio_controller", !terminal.repeating());
        } else {
            check("terminal_displays_reply_from_radio_controller", false);
        }

        terminalCommand(terminal, "clear");
        boolean cleared = true;
        for (int i = 0; i < TileEntityRBMKTerminal.HISTORY_SIZE; i++) {
            cleared &= terminal.line(i).getString().isEmpty();
        }
        check("terminal_clear_erases_entire_history", cleared);
        terminalCommand(terminal, "chan");
        check("terminal_can_unset_channel", terminal.channel().isEmpty());
    }

    private static void terminalCommand(TileEntityRBMKTerminal terminal, String command) {
        var tag = new CompoundTag();
        tag.putString("cmd", command);
        terminal.receiveControl(tag);
    }

    private Object radioSignal(String channel) {
        var entry = RTTYSystem.listen(level, channel);
        return entry == null ? null : entry.signal;
    }

    private void tickRadio(TileEntityRBMKRadioPanel panel) {
        TileEntityRBMKRadioPanel.serverTick(level, panel.getBlockPos(), panel.getBlockState(), panel);
    }

    private static void configureRadio(TileEntityRBMKRadioPanel panel, int index, Settings settings) {
        var data = new CompoundTag();
        data.putInt("index", index);
        data.put("settings", settings.save());
        panel.receiveControl(data);
    }

    private TileEntityRBMKRadioPanel placeRadio(Block block, BlockPos pos, Direction facing) {
        level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(RBMKMiniPanel.FACING, facing));
        return level.getBlockEntity(pos) instanceof TileEntityRBMKRadioPanel panel ? panel : null;
    }

    private boolean useTool(BlockPos pos) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof ItemRBMKTool)) {
            stack = new ItemStack(ModItems.RBMK_TOOL.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        }
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        return ((ItemRBMKTool) stack.getItem()).onItemUseFirst(stack, context).consumesAction();
    }

    private TileEntityRBMKColumn column(Block block, BlockPos pos) {
        RBMKColumn column = (RBMKColumn) block;
        column.setPlacedBy(level, pos, column.defaultBlockState(), player, new ItemStack(column));
        return level.getBlockEntity(pos) instanceof TileEntityRBMKColumn placed ? placed : null;
    }

    private void load(TileEntityRBMKColumn channel, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        channel.interact(player, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static boolean roundTrips(net.minecraft.world.level.block.entity.BlockEntity machine) {
        CompoundTag tag = machine.saveWithoutMetadata();
        var copy = machine.getType().create(machine.getBlockPos(), machine.getBlockState());
        if (copy == null) return false;
        copy.load(tag);
        return copy.saveWithoutMetadata().equals(tag);
    }

    private static boolean packetRoundTrip(int id, int action) {
        var encoded = new FriendlyByteBuf(Unpooled.buffer());
        var decoded = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new RBMKControlPacket(id, action).encode(encoded);
            new RBMKControlPacket().decode(encoded).encode(decoded);
            return decoded.readVarInt() == id && decoded.readVarInt() == action;
        } finally {
            encoded.release();
            decoded.release();
        }
    }
}
