package com.hbm_addons.test;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidProvider;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.machine.ItemRBMKFuel;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.inventory.container.ContainerRBMKHeater;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKHeater;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.OutgasserRecipes;
import com.hbm.inventory.recipes.OutgasserDataRecipe;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAutomaticControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.IItemHandler;

import java.util.UUID;

public final class RBMKChannelsTestRunner extends TestRunner {
    private static final BlockPos HEATER = new BlockPos(4, 200, 4);
    private static final BlockPos POWERED = HEATER.east(8);
    private static final BlockPos OUTGASSER = HEATER.south(9);
    private static final BlockPos RADIAL = HEATER.offset(8, 0, 9);
    private static final double FRESH_UEU = 100_000_000;
    private final FakePlayer player;
    private TileEntityRBMKColumn heater;
    private TileEntityRBMKColumn powered;
    private TileEntityRBMKAutomaticControl poweredAutomatic;
    private TileEntityRBMKColumn receiver;
    private TileEntityRBMKOutgasser outgasser;
    private IItemHandler outgasserAutomation;
    private int previousReasimOutput;

    public RBMKChannelsTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "rbmk_channels"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            clearArea(HEATER, 14, 14, 14);
            heater = place(ModBlocks.RBMK_HEATER.get(), HEATER);
            powered = place(ModBlocks.RBMK_CONTROL_REASIM.get(), POWERED);
            poweredAutomatic = (TileEntityRBMKAutomaticControl) place(ModBlocks.RBMK_CONTROL_REASIM_AUTO.get(), POWERED.east(3));
            outgasser = (TileEntityRBMKOutgasser) place(ModBlocks.RBMK_OUTGASSER.get(), OUTGASSER);
            TileEntityRBMKColumn source = place(ModBlocks.RBMK_ROD.get(), OUTGASSER.west());
            TileEntityRBMKColumn radial = place(ModBlocks.RBMK_ROD_REASIM.get(), RADIAL);
            receiver = place(ModBlocks.RBMK_ROD.get(), RADIAL.offset(1, 0, 1));
            if (heater == null || powered == null || poweredAutomatic == null || outgasser == null || source == null || radial == null || receiver == null) {
                check("channels_formed", false);
                finish(false);
                return true;
            }
            check("channels_formed", true);
            heater.setHeat(700);
            IFluidReceiver input = (IFluidReceiver) heater;
            check("heater_accepts_default_coolant", input.transferFluid(Fluids.COOLANT.get(), 0, 100) == 0);
            check("powered_rod_connects_only_below", ((IEnergyReceiver) powered).canConnect(Direction.DOWN)
                    && !((IEnergyReceiver) powered).canConnect(Direction.UP));
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            powered.interact(player, InteractionHand.MAIN_HAND);
            poweredAutomatic.configure(2, 100);
            poweredAutomatic.configure(3, 100);

            outgasserAutomation = outgasser.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
            check("outgasser_accepts_lithium", outgasserAutomation.insertItem(0, new ItemStack(ModItems.LITHIUM.get()), false).isEmpty());
            check("outgasser_rejects_output_insertion",
                    !outgasserAutomation.insertItem(1, new ItemStack(ModItems.LITHIUM.get()), true).isEmpty());
            load(source, new ItemStack(ModItems.RBMK_FUEL_PO210BE.get()));
            var reasimOutput = level.getGameRules().getRule(RBMKDials.REASIM_OUTPUT);
            previousReasimOutput = reasimOutput.get();
            reasimOutput.set(0, server);
            load(radial, new ItemStack(ModItems.RBMK_FUEL_PO210BE.get()));
            load(receiver, new ItemStack(ModItems.RBMK_FUEL_UEU.get()));
        }
        if (tickCount == 12) {
            IFluidProvider hot = (IFluidProvider) heater;
            check("heater_converts_coolant", hot.getFluidAvailable(Fluids.COOLANT_HOT.get(), 0) == 100);
            check("heater_consumes_feed", heater.saveWithoutMetadata().getInt("feed_fill") == 0);
            check("heater_tank_round_trip", roundTrips(heater));
            if (heater instanceof TileEntityRBMKHeater machine) {
                ContainerRBMKHeater menu = machine.createMenu(1, player.getInventory(), player);
                check("heater_menu_syncs_both_tanks", menu.feed().getTankType() == Fluids.COOLANT.get()
                        && menu.feed().getFill() == 0 && menu.product().getTankType() == Fluids.COOLANT_HOT.get()
                        && menu.product().getFill() == 100);
                check("heater_slot_rejects_non_heatable_identifier",
                        !menu.slots.get(0).mayPlace(ItemFluidID.createForFluid(Fluids.PERFLUOROMETHYL_COLD.get())));
                ItemStack oil = ItemFluidID.createForFluid(Fluids.OIL.get());
                check("heater_slot_accepts_valid_identifier", menu.slots.get(0).mayPlace(oil)
                        && machine.identifier().insertItem(0, oil, false).isEmpty()
                        && roundTrips(machine));
            } else {
                check("heater_menu_syncs_both_tanks", false);
            }
            check("powered_rod_stays_closed_without_energy", powered.controlOpening() == 0);
            check("powered_rod_accepts_energy", ((IEnergyReceiver) powered).transferPower(10_000) == 0);
            check("powered_automatic_stays_closed_without_energy", poweredAutomatic.controlOpening() == 0);
            poweredAutomatic.transferPower(5_000);
            check("reasim_zero_output_blocks_diagonal_flux",
                    receiver.saveWithoutMetadata().getCompound("fuel").getCompound("tag").getDouble("yield") == FRESH_UEU);
            level.getGameRules().getRule(RBMKDials.REASIM_OUTPUT).set(1000, server);
        }
        if (tickCount == 20 && heater instanceof TileEntityRBMKHeater machine) {
            check("heater_present_fluid_prevents_reconfiguration", machine.product().getFill() == 100
                    && machine.feed().getTankType() == Fluids.COOLANT.get());
            machine.useUpFluid(Fluids.COOLANT_HOT.get(), 0, 100);
        }
        if (tickCount == 25) {
            if (heater instanceof TileEntityRBMKHeater machine) {
                check("heater_identifier_switches_both_empty_tanks", machine.feed().getTankType() == Fluids.OIL.get()
                        && machine.product().getTankType() == Fluids.HOTOIL.get());
            }
            check("powered_rod_moves_two_ticks_and_stops", Math.abs(powered.controlOpening() - 0.00554) < 1E-8
                    && ((IEnergyReceiver) powered).getPower() == 0);
            check("powered_automatic_obeys_its_target_with_energy",
                    Math.abs(poweredAutomatic.controlOpening() - 0.00277) < 1E-8 && poweredAutomatic.getPower() == 0);
        }
        if (tickCount == 230) {
            level.getGameRules().getRule(RBMKDials.REASIM_OUTPUT).set(previousReasimOutput, server);
            check("reasim_flux_reaches_diagonal_channel",
                    receiver.saveWithoutMetadata().getCompound("fuel").getCompound("tag").getDouble("yield") < FRESH_UEU);
            check("gameplay_flux_produces_tritium", outgasser.gasAmount() == 1000 && outgasser.gasType() == Fluids.TRITIUM.get());
            check("irradiation_consumes_one_lithium", outgasser.items().getStackInSlot(0).isEmpty());
            outgasserAutomation.insertItem(0, new ItemStack(Items.COAL), false);
            check("different_gas_blocks_processing", !outgasser.irradiate(20_000, true) && outgasser.gasAmount() == 1000);
            outgasser.useUpFluid(Fluids.TRITIUM.get(), 0, 1000);
            check("fast_flux_yields_only_one_fifth", outgasser.irradiate(25_000, false) && outgasser.displayedProgress() == 50);
            check("irradiation_progress_round_trip", roundTrips(outgasser));
            outgasser.irradiate(5_001, true);
            check("coal_yields_tar_and_syngas", outgasser.gasType() == Fluids.SYNGAS.get() && outgasser.gasAmount() == 50
                    && outgasserAutomation.extractItem(1, 1, false).is(ModItems.OIL_TAR_COAL.get()));
            check("gold_recipe_is_solid_only", OutgasserRecipes.get(new ItemStack(Items.GOLD_INGOT)).item().is(ModItems.INGOT_AU198.get()));
            check("powered_rod_round_trip", roundTrips(powered));
            verifyCustomIrradiation();
            verifyCoreDials(server);
            verifyNeutronDials(server);
            finish(checks.stream().allMatch(check -> check.pass));
            return true;
        }
        return false;
    }

    private void verifyCoreDials(MinecraftServer server) {
        var rules = level.getGameRules();
        var cooling = rules.getRule(RBMKDials.PASSIVE_COOLING);
        var reactivity = rules.getRule(RBMKDials.REACTIVITY);
        var xenon = rules.getRule(RBMKDials.DISABLE_XENON);
        var depletion = rules.getRule(RBMKDials.DISABLE_DEPLETION);
        var speed = rules.getRule(RBMKDials.CONTROL_SPEED);
        var outgasserSpeed = rules.getRule(RBMKDials.OUTGASSER_SPEED);
        int oldCooling = cooling.get(), oldReactivity = reactivity.get(), oldSpeed = speed.get();
        int oldOutgasserSpeed = outgasserSpeed.get();
        boolean oldXenon = xenon.get(), oldDepletion = depletion.get();
        try {
            BlockPos isolated = HEATER.west(10);
            TileEntityRBMKColumn blank = place(ModBlocks.RBMK_BLANK.get(), isolated);
            check("dial_test_column_formed", blank != null);
            if (blank != null) {
                blank.setHeat(100);
                cooling.set(10_000, server);
                TileEntityRBMKColumn.serverTick(level, isolated, blank.getBlockState(), blank);
                check("dial_passive_cooling_controls_temperature", blank.saveWithoutMetadata().getDouble("heat") == 90);
            }

            var rod = new ItemStack(ModItems.RBMK_FUEL_UEU.get());
            var fuel = (ItemRBMKFuel) rod.getItem();
            rod.getOrCreateTag().putDouble("xenon", 100);
            rod.getOrCreateTag().putDouble("yield", FRESH_UEU);
            xenon.set(true, server);
            depletion.set(true, server);
            check("dial_disables_poison_and_depletion", fuel.burn(level, rod, 10, 10) > 0
                    && rod.getOrCreateTag().getDouble("xenon") == 100
                    && rod.getOrCreateTag().getDouble("yield") == FRESH_UEU);
            reactivity.set(0, server);
            check("dial_zero_reactivity_stops_flux", fuel.burn(level, rod, 10, 10) == 0);

            BlockPos control = isolated.south(4);
            var channel = place(ModBlocks.RBMK_CONTROL.get(), control);
            if (channel != null) {
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                channel.interact(player, InteractionHand.MAIN_HAND);
                speed.set(2000, server);
                TileEntityRBMKColumn.serverTick(level, control, channel.getBlockState(), channel);
            }
            check("dial_control_speed_scales_movement", channel != null
                    && Math.abs(channel.controlOpening() - 0.00554) < 1E-8);

            outgasserAutomation.extractItem(1, 64, false);
            outgasserSpeed.set(0, server);
            outgasserAutomation.insertItem(0, new ItemStack(Items.GOLD_INGOT), false);
            check("dial_zero_outgasser_speed_stops_irradiation", !outgasser.irradiate(50_000, true)
                    && outgasser.displayedProgress() == 0 && outgasser.items().getStackInSlot(0).is(Items.GOLD_INGOT));
        } finally {
            cooling.set(oldCooling, server);
            reactivity.set(oldReactivity, server);
            speed.set(oldSpeed, server);
            outgasserSpeed.set(oldOutgasserSpeed, server);
            xenon.set(oldXenon, server);
            depletion.set(oldDepletion, server);
        }
    }

    private void verifyNeutronDials(MinecraftServer server) {
        BlockPos origin = HEATER.west(8).north(8);
        clearArea(origin, 3, 5, 3);
        var source = place(ModBlocks.RBMK_ROD.get(), origin);
        var receiver = place(ModBlocks.RBMK_OUTGASSER.get(), origin.east(2));
        if (source == null || !(receiver instanceof TileEntityRBMKOutgasser probe)) {
            check("neutron_dial_fixture_formed", false);
            return;
        }
        check("neutron_dial_fixture_formed", true);
        load(source, new ItemStack(ModItems.RBMK_FUEL_BALEFIRE.get()));
        probe.items().insertItem(0, new ItemStack(ModItems.LITHIUM.get()), false);
        var rules = level.getGameRules();
        var moderator = rules.getRule(RBMKDials.MODERATOR_EFFICIENCY);
        var absorber = rules.getRule(RBMKDials.ABSORBER_EFFICIENCY);
        var reflector = rules.getRule(RBMKDials.REFLECTOR_EFFICIENCY);
        var surge = rules.getRule(RBMKDials.CONTROL_SURGE);
        var diffusion = rules.getRule(RBMKDials.DIFFUSION);
        int oldDiffusion = diffusion.get();
        int oldModerator = moderator.get(), oldAbsorber = absorber.get();
        int oldReflector = reflector.get(), oldSurge = surge.get();
        BlockPos middle = origin.east();
        try {
            diffusion.set(0, server);
            place(ModBlocks.RBMK_MODERATOR.get(), middle);
            moderator.set(0, server);
            int fast = sampleIrradiation(source, probe);
            moderator.set(500, server);
            int mixed = sampleIrradiation(source, probe);
            moderator.set(1000, server);
            int slow = sampleIrradiation(source, probe);
            check("moderator_dial_controls_fast_and_slow_mix", fast > 0 && fast < mixed && mixed < slow);

            level.destroyBlock(middle, false);
            var absorberColumn = place(ModBlocks.RBMK_ABSORBER.get(), middle);
            absorber.set(1000, server);
            int absorbed = sampleIrradiation(source, probe);
            absorber.set(500, server);
            int transmitted = sampleIrradiation(source, probe);
            check("absorber_dial_controls_transmission", absorberColumn != null
                    && absorbed == 0 && transmitted > 0 && transmitted < fast);

            level.destroyBlock(middle, false);
            place(ModBlocks.RBMK_REFLECTOR.get(), middle);
            reflector.set(1000, server);
            int reflected = sampleIrradiation(source, probe);
            reflector.set(500, server);
            int through = sampleIrradiation(source, probe);
            check("reflector_dial_controls_transmission", reflected == 0 && through > 0 && through < fast);

            level.destroyBlock(middle, false);
            var control = place(ModBlocks.RBMK_CONTROL.get(), middle);
            if (control != null) {
                var state = control.saveWithoutMetadata();
                state.putDouble("controlStart", 1);
                state.putDouble("controlTarget", 0);
                state.putDouble("controlPosition", 0.05);
                control.load(state);
                surge.set(0, server);
                int steady = sampleIrradiation(source, probe);
                surge.set(1000, server);
                int withSurge = sampleIrradiation(source, probe);
                check("manual_rod_surge_increases_transmitted_flux", withSurge > steady && roundTrips(control));
            } else {
                check("manual_rod_surge_increases_transmitted_flux", false);
            }
        } finally {
            moderator.set(oldModerator, server);
            absorber.set(oldAbsorber, server);
            reflector.set(oldReflector, server);
            surge.set(oldSurge, server);
            diffusion.set(oldDiffusion, server);
        }
    }

    private int sampleIrradiation(TileEntityRBMKColumn source, TileEntityRBMKOutgasser probe) {
        probe.items().extractItem(0, 1, false);
        probe.items().insertItem(0, new ItemStack(ModItems.LITHIUM.get()), false);
        for (int i = 0; i < 80; i++) {
            TileEntityRBMKColumn.serverTick(level, source.getBlockPos(), source.getBlockState(), source);
        }
        return probe.displayedProgress();
    }

    private void verifyCustomIrradiation() {
        var id = new ResourceLocation("hbm_test", "custom_irradiation");
        var json = JsonParser.parseString("""
                {"ingredient":{"item":"minecraft:gold_ingot"},
                 "item_result":{"item":"minecraft:iron_nugget","count":2},
                 "fluid_result":{"fluid":"water","amount":321}}
                """).getAsJsonObject();
        var recipe = OutgasserDataRecipe.SERIALIZER.fromJson(id, json);
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            OutgasserDataRecipe.SERIALIZER.toNetwork(buffer, recipe);
            var decoded = OutgasserDataRecipe.SERIALIZER.fromNetwork(id, buffer);
            check("custom_irradiation_network_preserves_outputs", decoded != null
                    && decoded.ingredient().test(new ItemStack(Items.GOLD_INGOT))
                    && decoded.product().item().is(Items.IRON_NUGGET) && decoded.product().item().getCount() == 2
                    && decoded.product().fluid() == Fluids.WATER.get() && decoded.product().amount() == 321);
        } finally {
            buffer.release();
        }

        boolean invalidRejected = false;
        try {
            var invalid = json.deepCopy();
            invalid.getAsJsonObject("fluid_result").addProperty("amount", OutgasserDataRecipe.TANK_CAPACITY + 1);
            OutgasserDataRecipe.SERIALIZER.fromJson(id, invalid);
        } catch (JsonSyntaxException expected) {
            invalidRejected = true;
        }
        check("custom_irradiation_rejects_excess_fluid", invalidRejected);

        var manager = level.getRecipeManager();
        var previous = new ArrayList<>(manager.getRecipes());
        var withCustom = new ArrayList<>(previous);
        withCustom.add(recipe);
        try {
            manager.replaceRecipes(withCustom);
            var input = new ItemStack(Items.GOLD_INGOT);
            check("custom_irradiation_overrides_builtin", OutgasserRecipes.get(level, input) == recipe.product());
            var displays = OutgasserRecipes.displayRecipes(level);
            check("custom_irradiation_catalog_matches_machine",
                    displays.stream().filter(entry -> entry.inputs().stream().anyMatch(stack -> stack.is(Items.GOLD_INGOT)))
                            .allMatch(entry -> entry.product() == recipe.product())
                            && displays.stream().anyMatch(entry -> entry.product() == recipe.product())
                            && displays.stream().anyMatch(entry -> entry.product().fluid() == Fluids.TRITIUM.get()));
            outgasser.useUpFluid(Fluids.SYNGAS.get(), 0, 50);
            check("custom_recipe_accepts_input_and_runs_in_machine",
                    outgasserAutomation.insertItem(0, input, false).isEmpty()
                            && outgasser.irradiate(10_001, true)
                            && outgasser.items().getStackInSlot(1).is(Items.IRON_NUGGET)
                            && outgasser.items().getStackInSlot(1).getCount() == 2
                            && outgasser.gasType() == Fluids.WATER.get() && outgasser.gasAmount() == 321);
            check("custom_irradiation_liquid_survives_reload", roundTrips(outgasser));
        } finally {
            manager.replaceRecipes(previous);
        }
    }

    private TileEntityRBMKColumn place(Block block, BlockPos pos) {
        RBMKColumn column = (RBMKColumn) block;
        column.setPlacedBy(level, pos, column.defaultBlockState(), player, new ItemStack(column));
        return level.getBlockEntity(pos) instanceof TileEntityRBMKColumn placed ? placed : null;
    }

    private void load(TileEntityRBMKColumn channel, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        channel.interact(player, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static boolean roundTrips(TileEntityRBMKColumn machine) {
        CompoundTag tag = machine.saveWithoutMetadata();
        TileEntityRBMKColumn copy = TileEntityRBMKColumn.create(machine.getBlockPos(), machine.getBlockState());
        copy.load(tag);
        return copy.saveWithoutMetadata().equals(tag);
    }
}
