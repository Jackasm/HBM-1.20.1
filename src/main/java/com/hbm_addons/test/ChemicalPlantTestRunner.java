package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineChemicalPlant;
import com.hbm.inventory.container.ContainerMachineChemicalPlant;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraft.world.InteractionHand;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.UUID;

/** #248: реальный серверный тикер, три маршрута, блокировки, сохранение, IO и демонтаж. */
public class ChemicalPlantTestRunner extends TestRunner {
    private static final BlockPos CORE = new BlockPos(16, 240, 16);
    private TileEntityMachineChemicalPlant live;
    private final MachineChemicalPlant block = (MachineChemicalPlant) ModBlocks.MACHINE_CHEMICAL_PLANT.get();
    private final FakePlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "chemical_test"));

    public ChemicalPlantTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            try {
                check("catalog_loaded", ChemicalPlantRecipes.INSTANCE.recipeNameMap.containsKey("chem.ethanol"));
                cycleTests();
                recipeAndTankTests();
                upgradeTests();
                inventoryTests();
                recipeShiftClickTests();
                blueprintTests();
                catalogTests();
                catalogProductionTests();
                configurationTests();
                recipeViewTests();
                selectorTests();
                indicatorAndTankSwitchTests();
                shapeAndDropsTests();
                live = place(Direction.NORTH);
                live.selectRecipe("chem.ethanol");
                live.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
                live.inputTanks[0].setFill(500);
                live.setPower(5_000);
                progress("world_ticker_started");
            } catch (Exception ex) {
                ex.printStackTrace();
                check("setup_exception", false);
                finish(false);
                return true;
            }
        }
        if (tickCount < 52) return false;
        check("world_ticker_ethanol", live.outputTanks[0].getFill() == 1_000);
        check("world_ticker_exact_energy", live.power == 0);
        check("world_ticker_exact_input", live.getItemHandler().getStackInSlot(4).isEmpty() && live.inputTanks[0].getFill() == 0);
        check("world_ticker_no_duplicate", live.outputTanks[0].getFill() == 1_000);
        clearArea(CORE, 3, 4, 3);
        metric("checks", checks.size());
        metric("ethanol_mb", 1_000);
        metric("ethanol_he", 5_000);
        metric("cobble_mb", "1000/25");
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private TileEntityMachineChemicalPlant fresh() {
        var te = new TileEntityMachineChemicalPlant(CORE, block.getCoreState(Direction.NORTH));
        te.setLevel(level);
        return te;
    }

    private void run(TileEntityMachineChemicalPlant te, int ticks) { for (int i = 0; i < ticks; i++) te.tick(); }

    private void cycleTests() {
        var te = fresh();
        te.selectRecipe("chem.ethanol");
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        run(te, 60);
        check("no_power", te.progress == 0 && te.outputTanks[0].getFill() == 0 && te.getItemHandler().getStackInSlot(4).getCount() == 10);
        te.setPower(5_000);
        te.inputTanks[0].setFill(499);
        run(te, 1);
        check("ethanol_requires_500_mb_water", te.progress == 0 && te.power == 5_000
                && te.inputTanks[0].getFill() == 499);
        te.inputTanks[0].setFill(500);
        run(te, 25);
        check("half_cycle", te.progress == 25 && te.power == 2_500 && te.outputTanks[0].getFill() == 0);
        CompoundTag saved = te.saveWithoutMetadata();
        var restored = fresh();
        restored.load(saved);
        check("nbt_progress", restored.progress == 25 && restored.selectedRecipe.equals("chem.ethanol") && restored.power == 2_500);
        restored.setPower(0);
        run(restored, 10);
        check("power_pause_no_free_work", restored.progress == 25 && restored.outputTanks[0].getFill() == 0);
        restored.setPower(2_500);
        run(restored, 25);
        check("ethanol_exact", restored.power == 0 && restored.outputTanks[0].getFill() == 1_000
                && restored.outputTanks[0].getTankType() == Fluids.ETHANOL.get()
                && restored.inputTanks[0].getFill() == 0 && restored.getItemHandler().getStackInSlot(4).isEmpty());
        run(restored, 100);
        check("no_duplicate_after_complete", restored.outputTanks[0].getFill() == 1_000);
        var after = fresh();
        after.load(restored.saveWithoutMetadata());
        run(after, 60);
        check("no_duplicate_after_reload", after.outputTanks[0].getFill() == 1_000);

        te = fresh();
        te.selectRecipe("chem.ethanol");
        te.setPower(10_000);
        run(te, 60);
        check("no_input", te.power == 10_000 && te.progress == 0 && !te.didProcess);
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        te.inputTanks[0].setFill(500);
        te.outputTanks[0].setFill(23_500);
        run(te, 60);
        check("full_output", te.power == 10_000 && te.outputTanks[0].getFill() == 23_500 && te.getItemHandler().getStackInSlot(4).getCount() == 10);
        te.outputTanks[0].setFill(0);
        run(te, 10);
        te.getItemHandler().setStackInSlot(4, ItemStack.EMPTY);
        run(te, 1);
        check("removed_input_resets_progress", te.progress == 0 && te.outputTanks[0].getFill() == 0);
    }

    private void recipeAndTankTests() {
        var te = fresh();
        check("invalid_id_rejected", !te.selectRecipe("chem.does_not_exist") && te.selectedRecipe.isEmpty());
        check("closed_recipe_rejected", !te.selectRecipe("chem.stone"));
        ItemStack forged = new ItemStack(Items.PAPER);
        forged.getOrCreateTag().putString("pool", "discover..stone");
        te.getItemHandler().setStackInSlot(1, forged);
        check("forged_item_rejected", !te.selectRecipe("chem.stone"));
        te.getItemHandler().setStackInSlot(1, ItemBlueprints.make("discover.wrong"));
        check("wrong_pool_rejected", !te.selectRecipe("chem.stone"));
        te.getItemHandler().setStackInSlot(1, ItemBlueprints.make("discover..stone"));
        check("blueprint_recipe_selected", te.selectRecipe("chem.stone"));
        check("three_input_types", te.inputTanks[0].getTankType() == Fluids.WATER.get()
                && te.inputTanks[1].getTankType() == Fluids.LAVA.get() && te.inputTanks[2].getTankType() == Fluids.AIR.get());
        te.inputTanks[0].setFill(1_000);
        te.inputTanks[1].setFill(25);
        te.inputTanks[2].setFill(4_000);
        te.setPower(30_000);
        run(te, 60);
        check("stone_three_fluids", te.getItemHandler().getStackInSlot(7).is(Items.STONE) && te.power == 0
                && te.inputTanks[0].getFill() == 0 && te.inputTanks[1].getFill() == 0 && te.inputTanks[2].getFill() == 0);
        te.getItemHandler().setStackInSlot(1, ItemStack.EMPTY);
        run(te, 1);
        check("removed_blueprint_clears_recipe", te.selectedRecipe.isEmpty() && te.progress == 0);

        te = fresh();
        te.selectRecipe("chem.cobble");
        check("network_demand", te.getDemand(Fluids.WATER.get(), 0) == 24_000);
        check("network_wrong_fluid", te.transferFluid(Fluids.ETHANOL.get(), 0, 1_000) == 1_000);
        check("network_fill", te.transferFluid(Fluids.WATER.get(), 0, 1_000) == 0 && te.transferFluid(Fluids.LAVA.get(), 0, 25) == 0);
        te.setPower(2_000);
        run(te, 20);
        check("cobble_exact", te.getItemHandler().getStackInSlot(7).is(Items.COBBLESTONE) && te.power == 0
                && te.inputTanks[0].getFill() == 0 && te.inputTanks[1].getFill() == 0);
        te.inputTanks[0].setFill(1_000);
        te.inputTanks[1].setFill(25);
        te.getItemHandler().setStackInSlot(7, new ItemStack(Items.COBBLESTONE, 64));
        te.setPower(2_000);
        run(te, 20);
        check("full_item_output", te.inputTanks[0].getFill() == 1_000 && te.power == 2_000);
        te.inputTanks[0].setType(Fluids.ETHANOL.get());
        te.inputTanks[0].setFill(1_000);
        te.selectRecipe("chem.ethanol");
        check("recipe_switch_replaces_wrong_liquid", te.inputTanks[0].getFill() == 0
                && te.inputTanks[0].getTankType() == Fluids.WATER.get());
        check("recipe_switch_clears_unused_input", te.inputTanks[1].getFill() == 0
                && te.inputTanks[1].getTankType() == Fluids.NONE.get());

        te = fresh();
        te.selectRecipe("chem.cobble");
        IFluidHandler fluids = te.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new);
        var water = new FluidStack(Fluids.WATER.get().getForgeFluid(), 1_000);
        check("forge_six_tanks", fluids.getTanks() == 6);
        check("forge_simulate", fluids.fill(water, IFluidHandler.FluidAction.SIMULATE) == 1_000 && te.inputTanks[0].getFill() == 0);
        check("forge_fill_input", fluids.fill(water, IFluidHandler.FluidAction.EXECUTE) == 1_000 && te.inputTanks[0].getFill() == 1_000);
        check("forge_cannot_drain_input", fluids.drain(water, IFluidHandler.FluidAction.EXECUTE).isEmpty());
        te.outputTanks[0].setType(Fluids.ETHANOL.get());
        te.outputTanks[0].setFill(1_000);
        check("forge_drain_output", fluids.drain(500, IFluidHandler.FluidAction.EXECUTE).getAmount() == 500 && te.outputTanks[0].getFill() == 500);
        te.outputTanks[0].withPressure(1);
        // Смена давления очищает бак: заполняем фикстуру после выбора давления.
        te.outputTanks[0].setFill(500);
        check("forge_cannot_erase_pressure", fluids.drain(500, IFluidHandler.FluidAction.EXECUTE).isEmpty()
                && te.outputTanks[0].getFill() == 500 && te.outputTanks[0].getPressure() == 1);
        var copy = fresh();
        copy.load(te.saveWithoutMetadata());
        check("six_tanks_nbt", copy.inputTanks[0].getFill() == 1_000 && copy.outputTanks[0].getFill() == 500
                && copy.outputTanks[0].getPressure() == 1 && copy.outputTanks[0].getTankType() == Fluids.ETHANOL.get());

        te = fresh();
        te.selectRecipe("chem.cobble");
        te.getItemHandler().setStackInSlot(10, new ItemStack(Items.WATER_BUCKET));
        te.tick();
        check("container_input_and_return", te.inputTanks[0].getFill() == 1_000
                && te.getItemHandler().getStackInSlot(10).isEmpty() && te.getItemHandler().getStackInSlot(13).is(Items.BUCKET));
        te.getItemHandler().setStackInSlot(10, new ItemStack(Items.WATER_BUCKET));
        te.getItemHandler().setStackInSlot(13, new ItemStack(Items.BUCKET, 16));
        te.tick();
        check("container_full_return_no_loss", te.inputTanks[0].getFill() == 1_000 && te.getItemHandler().getStackInSlot(10).is(Items.WATER_BUCKET));
        te = fresh();
        te.selectRecipe("chem.ethanol");
        te.outputTanks[0].setFill(8_000);
        te.getItemHandler().setStackInSlot(16, com.hbm.items.fluid.ItemFluidContainer.createEmpty(ModItems.FLUID_CANISTER.get()));
        te.tick();
        check("container_output_and_return", te.outputTanks[0].getFill() == 0
                && !te.getItemHandler().getStackInSlot(19).isEmpty()
                && com.hbm.items.fluid.ItemFluidContainer.getFluidType(te.getItemHandler().getStackInSlot(19)) == Fluids.ETHANOL.get());
    }

    private void upgradeTests() {
        var te = fresh();
        te.selectRecipe("chem.ethanol");
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        te.inputTanks[0].setFill(500);
        te.getItemHandler().setStackInSlot(2, new ItemStack(ModItems.UPGRADE_SPEED_3.get()));
        te.setPower(20_000);
        run(te, 25);
        check("speed_3_original", te.outputTanks[0].getFill() == 1_000 && te.power == 10_000);
        te = fresh();
        te.selectRecipe("chem.ethanol");
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        te.inputTanks[0].setFill(500);
        te.getItemHandler().setStackInSlot(2, new ItemStack(ModItems.UPGRADE_POWER_3.get()));
        te.setPower(5_000);
        run(te, 50);
        check("power_3_original", te.outputTanks[0].getFill() == 1_000 && te.power == 3_750);
        te = fresh();
        te.selectRecipe("chem.ethanol");
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        te.inputTanks[0].setFill(500);
        te.getItemHandler().setStackInSlot(2, new ItemStack(ModItems.UPGRADE_OVERDRIVE_3.get()));
        te.setPower(20_000);
        run(te, 13);
        check("overdrive_3_original", te.outputTanks[0].getFill() == 1_000 && te.power == 5_700);
    }

    private void recipeShiftClickTests() {
        player.getInventory().clearContent();
        var single = fresh();
        single.selectedRecipe = "chem.concrete";
        var singleMenu = new ContainerMachineChemicalPlant(1, player.getInventory(), single);
        player.getInventory().setItem(9, new ItemStack(Items.GRAVEL, 8));
        singleMenu.quickMoveStack(player, 22);
        check("shift_recipe_second_slot", single.getItem(4).isEmpty()
                && single.getItem(5).is(Items.GRAVEL) && single.getItem(5).getCount() == 8
                && player.getInventory().getItem(9).isEmpty());
        var factory = new com.hbm.tileentity.machine.TileEntityMachineChemicalFactory(CORE,
                ModBlocks.MACHINE_CHEMICAL_FACTORY.get().defaultBlockState());
        factory.core.lines[1].selectedRecipe = "chem.concrete";
        var factoryMenu = new com.hbm.inventory.container.ContainerMachineChemicalFactory(2, player.getInventory(), factory);
        player.getInventory().setItem(9, new ItemStack(Items.GRAVEL, 8));
        factoryMenu.quickMoveStack(player, 32);
        check("shift_factory_second_line_second_slot", factory.getItem(5).isEmpty()
                && factory.getItem(12).isEmpty() && factory.getItem(13).is(Items.GRAVEL)
                && factory.getItem(13).getCount() == 8 && player.getInventory().getItem(9).isEmpty());
        player.getInventory().clearContent();
    }

    private void inventoryTests() {
        var te = place(Direction.NORTH);
        var all = te.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
        check("inventory_22_slots", all.getSlots() == 22);
        var side = te.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElseThrow(IllegalStateException::new);
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        check("automation_no_extract_input", side.extractItem(0, 10, false).isEmpty());
        check("automation_no_insert_output", side.insertItem(3, new ItemStack(Items.SUGAR), false).getCount() == 1);
        te.getItemHandler().setStackInSlot(7, new ItemStack(Items.COBBLESTONE));
        check("automation_extract_output", side.extractItem(3, 1, false).is(Items.COBBLESTONE));
        var port = block.getPortPositions(CORE, Direction.NORTH).iterator().next();
        var proxy = level.getBlockEntity(port);
        check("proxy_present", proxy != null);
        var proxyItems = proxy.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
        check("proxy_inventory_visible", proxyItems.getSlots() == 18);
        check("proxy_item_input", proxyItems.insertItem(0, new ItemStack(Items.SUGAR, 3), false).isEmpty()
                && te.getItemHandler().getStackInSlot(4).getCount() == 13);
        te.selectRecipe("chem.cobble");
        var proxyFluids = proxy.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new);
        check("proxy_fluid_input", proxyFluids.fill(new FluidStack(Fluids.WATER.get().getForgeFluid(), 1_000), IFluidHandler.FluidAction.EXECUTE) == 1_000
                && te.inputTanks[0].getFill() == 1_000);
        var menu = new ContainerMachineChemicalPlant(1, player.getInventory(), te);
        player.setPos(CORE.getX(), CORE.getY(), CORE.getZ());
        check("control_requires_open_menu", !te.hasPermission(player));
        player.containerMenu = menu;
        check("control_open_menu_allowed", te.hasPermission(player));
        player.setPos(100, 240, 100);
        check("control_distance_rejected", !te.hasPermission(player));
        player.containerMenu = player.inventoryMenu;
        te.selectRecipe("chem.ethanol");
        player.getInventory().setItem(9, new ItemStack(Items.SUGAR, 10));
        te.getItemHandler().setStackInSlot(4, ItemStack.EMPTY);
        check("shift_click_input", !menu.quickMoveStack(player, 22).isEmpty() && te.getItemHandler().getStackInSlot(4).getCount() == 10);
        check("shift_click_return", !menu.quickMoveStack(player, 4).isEmpty() && te.getItemHandler().getStackInSlot(4).isEmpty());
        var cap = te.getCapability(ForgeCapabilities.ITEM_HANDLER);
        te.invalidateCaps();
        check("caps_invalidated", !cap.isPresent());
        te.reviveCaps();
        check("caps_revived", te.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent());
        clearArea(CORE, 3, 4, 3);
    }

    private void blueprintTests() {
        player.getInventory().clearContent();
        for (InteractionHand hand : InteractionHand.values()) {
            for (int tier = 0; tier <= 1; tier++) {
                ItemStack folder = new ItemStack(ModItems.BLUEPRINT_FOLDER.get());
                if (tier == 1) folder.getOrCreateTag().putInt("folderTier", tier);
                player.setItemInHand(hand, folder);
                var result = folder.use(level, player, hand);
                player.setItemInHand(hand, result.getObject());
                ItemStack held = player.getItemInHand(hand);
                String chosen = ItemBlueprints.grabPool(held);
                String prefix = tier == 0 ? GenericRecipes.POOL_PREFIX_ALT : GenericRecipes.POOL_PREFIX_DISCOVER;
                check("folder_to_blueprint_" + hand + "_" + tier,
                        held.is(ModItems.BLUEPRINTS.get()) && chosen != null && chosen.startsWith(prefix)
                                && GenericRecipes.blueprintPools.containsKey(chosen)
                                && player.getInventory().countItem(ModItems.BLUEPRINTS.get()) == 1);
                player.getInventory().clearContent();
            }
        }
        ItemStack legacy = new ItemStack(ModItems.BLUEPRINT_FOLDER.get());
        legacy.getOrCreateTag().putInt("Damage", 1);
        check("folder_legacy_tier", com.hbm.items.machine.ItemBlueprintFolder.getFolderTier(legacy) == 1);
        player.getInventory().clearContent();
        ItemStack blueprint = ItemBlueprints.make("discover..stone");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, blueprint);
        player.getInventory().setItem(9, new ItemStack(Items.PAPER, 2));
        blueprint.getItem().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        check("blueprint_copy_with_paper", blueprint.getCount() == 2 && player.getInventory().getItem(9).getCount() == 1);
        ItemStack secret = ItemBlueprints.make("secret.test");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, secret);
        secret.getItem().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        check("secret_not_copied", secret.getCount() == 1 && player.getInventory().getItem(9).getCount() == 1);
        player.getInventory().clearContent();
    }

    private void catalogTests() {
        var catalog = ChemicalPlantRecipes.INSTANCE;
        check("external_file_handler_disabled", !com.hbm.inventory.recipes.loader.SerializableRecipe.recipeHandlers.contains(catalog));
        var builtIn = catalog.recipeNameMap.get("chem.ethanol");
        check("builtin_ethanol_balance", builtIn != null && builtIn.duration == 50 && builtIn.power == 100
                && builtIn.outputFluid[0].fill == 1_000 && builtIn.inputItem[0].getStackSize() == 10
                && builtIn.inputFluid[0].type == Fluids.WATER.get() && builtIn.inputFluid[0].fill == 500);
        int count = catalog.recipeOrderedList.size();
        catalog.readRecipeStream(new StringReader("{\"recipes\":[{\"name\":\"chem.free\",\"duration\":1,\"power\":0,\"inputItem\":[],\"outputFluid\":[[\"ETHANOL\",1000]]}]}"));
        check("empty_inputs_rejected", catalog.recipeOrderedList.size() == count && !catalog.recipeNameMap.containsKey("chem.free"));
        catalog.readRecipeStream(new StringReader("{ broken json"));
        check("malformed_json_atomic", catalog.recipeOrderedList.size() == count);
        try {
            StringWriter text = new StringWriter();
            var writer = new com.google.gson.stream.JsonWriter(text);
            writer.beginObject().name("recipes").beginArray();
            for (var recipe : catalog.recipeOrderedList) {
                writer.beginObject();
                catalog.writeRecipe(recipe, writer);
                writer.endObject();
            }
            writer.endArray().endObject();
            writer.close();
            String before = text.toString();
            catalog.readRecipeStream(new StringReader(before));
            check("catalog_json_round_trip", catalog.recipeOrderedList.size() == count && before.equals(catalog.serializeCatalog()));
            var ethanol = catalog.recipeNameMap.get("chem.ethanol");
            check("json_input_identity", ethanol.inputItem[0].matchesRecipe(new ItemStack(Items.SUGAR, 10), false));
            check("json_output_identity", catalog.recipeNameMap.get("chem.cobble").outputItem[0].getSingle().is(Items.COBBLESTONE));
            var byteBuf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
            var encoded = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
            try {
                new com.hbm.network.client.ChemicalPlantCatalogPacket(before).encode(byteBuf);
                var decoded = new com.hbm.network.client.ChemicalPlantCatalogPacket().decode(byteBuf);
                decoded.encode(encoded);
                check("catalog_packet_round_trip", encoded.readUtf(1_048_576).equals(before));
            } finally { byteBuf.release(); encoded.release(); }
            String entry = com.google.gson.JsonParser.parseString(before).getAsJsonObject().getAsJsonArray("recipes").get(0).toString();
            catalog.readRecipeStream(new StringReader("{\"recipes\":[" + entry + "," + entry + "]}"));
            check("duplicate_ids_atomic", before.equals(catalog.serializeCatalog()));
            catalog.readRecipeStream(new StringReader("{\"recipes\":[]}"));
            check("empty_catalog_safe", catalog.recipeOrderedList.isEmpty() && !fresh().selectRecipe("chem.ethanol"));
            catalog.readRecipeStream(new StringReader(before));
            catalog.initializeBuiltins();
            check("builtin_reinit_preserves_catalog", before.equals(catalog.serializeCatalog()));
            var pool = com.hbm.inventory.recipes.loader.GenericRecipes.blueprintPools.get("discover..stone");
            check("pool_no_duplicates_on_reload", pool != null && pool.size() == pool.stream().distinct().count());
        } catch (Exception ex) { check("catalog_round_trip_exception", false); }
    }

    /** Независимые время и мощность взяты из эталона d4708ef9, а не из исполняемого реестра. */
    private static final String REFERENCE_TIMINGS = """
            chem.hydrogen 20 400
            chem.hydrogencoke 20 400
            chem.oxygen 20 400
            chem.xenon 300 1000
            chem.xenonoxy 20 1000
            chem.helium3 25 2000
            chem.co2 60 100
            chem.perfluoromethyl 20 100
            chem.cccentrifuge 200 100
            chem.ethanol 50 100
            chem.biogas 60 100
            chem.biofuel 60 100
            chem.reoil 40 100
            chem.gasoline 40 100
            chem.coallube 40 100
            chem.heavylube 40 100
            chem.tarsand 200 100
            chem.tel 40 100
            chem.deicer 40 100
            chem.cobble 20 100
            chem.stone 60 500
            chem.obsidian 60 500
            chem.aggregate 320 500
            chem.concrete 100 100
            chem.concreteasbestos 100 100
            chem.ducrete 150 100
            chem.liquidconk 100 100
            chem.asphalt 100 100
            chem.batterylead 100 100
            chem.batterylithium 100 1000
            chem.batterysodium 100 10000
            chem.batteryschrabidium 100 25000
            chem.batteryquantum 100 100000
            chem.desh 100 100
            chem.deshcracked 100 100
            chem.polymer 100 100
            chem.bakelite 100 100
            chem.rubber 100 200
            chem.hardplastic 100 1000
            chem.pvc 100 1000
            chem.kevlar 60 300
            chem.meth 60 300
            chem.epearl 100 300
            chem.meatprocessing 200 200
            chem.rustysteel 40 100
            chem.biosolidfuel 40 100
            chem.biooilsolidfuel 40 100
            chem.oilelectrodes 600 100
            chem.lubeelectrodes 600 100
            chem.peroxide 50 100
            chem.sulfuricacid 50 100
            chem.nitricacid 50 100
            chem.birkeland 200 5000
            chem.schrabidic 60 5000
            chem.schrabidate 150 5000
            chem.coltanpain 120 100
            chem.coltancrystal 80 100
            chem.cordite 40 100
            chem.rocketfuel 200 100
            chem.dynamite 50 100
            chem.tnt 100 1000
            chem.tatb 50 5000
            chem.c4 100 1000
            chem.polarized 100 500
            chem.yellowcake 250 500
            chem.uf6 100 500
            chem.puf6 200 500
            chem.sas3 200 5000
            chem.balefire 100 10000
            chem.dhc 400 500
            chem.osmiridiumdeath 240 1000
            chem.clay 40 100
            chem.ticl4 60 500
            chem.lightconstruction 400 25000
            chem.carboncarbon 400 100000
            chem.coltancleaning 60 100
            chem.napalm 40 100
            chem.laminate 20 100
            chem.agar 100 250
            chem.anthraxrecycling 100 250
            chem.growinertanthrax 600 500
            chem.growmutatedanthrax 600 500
            chem.mutateanthrax 600 2000
            """;

    private void catalogProductionTests() {
        var catalog = ChemicalPlantRecipes.INSTANCE;
        var expectedIds = java.util.Arrays.stream(REFERENCE_TIMINGS.strip().split("\\n"))
                .map(line -> line.trim().split(" ")[0]).collect(java.util.stream.Collectors.toSet());
        check("catalog_expected_recipes", catalog.recipeOrderedList.size() == expectedIds.size()
                && catalog.recipeNameMap.keySet().equals(expectedIds));
        for (String line : REFERENCE_TIMINGS.strip().split("\n")) {
            String[] reference = line.trim().split(" ");
            String id = reference[0];
            int ticks = Integer.parseInt(reference[1]);
            long expectedPower = Long.parseLong(reference[2]);
            var recipe = catalog.recipeNameMap.get(id);
            check(id + "_reference_time_power", recipe != null && recipe.duration == ticks && recipe.power == expectedPower);
            if (recipe == null) continue;
            var te = fresh();
            if (recipe.isPooled()) te.getItemHandler().setStackInSlot(1, ItemBlueprints.make(recipe.getPools()[0]));
            check(id + "_select", te.selectRecipe(id));
            boolean available = true;
            if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++) {
                var choices = recipe.inputItem[i].extractForNEI();
                if (choices.isEmpty()) { available = false; break; }
                ItemStack input = choices.get(0).copy();
                input.setCount(recipe.inputItem[i].getStackSize());
                te.getItemHandler().setStackInSlot(4 + i, input);
            }
            check(id + "_real_ingredients", available);
            if (!available) continue;
            if (recipe.inputFluid != null) for (int i = 0; i < recipe.inputFluid.length; i++) {
                te.inputTanks[i].setFill(recipe.inputFluid[i].fill);
            }
            if (id.equals("chem.mutateanthrax")) {
                var occupied = recipe.outputItem[0].getAllPossibilities()[0].copy();
                te.getItemHandler().setStackInSlot(7, occupied);
                te.transferPower(expectedPower);
                te.tick();
                check("weighted_output_blocks_incompatible_alternatives", te.getStatusKey().equals("gui.hbm.chemical_plant.full_output")
                        && te.getPower() == expectedPower
                        && te.inputTanks[0].getFill() == recipe.inputFluid[0].fill
                        && ItemStack.matches(te.getItemHandler().getStackInSlot(7), occupied));
                te.getItemHandler().setStackInSlot(7, ItemStack.EMPTY);
                te.setPower(0);
            }
            for (int i = 0; i < ticks; i++) { te.transferPower(expectedPower); te.tick(); }
            check(id + "_reference_energy", te.power == 0);
            boolean consumed = true;
            for (int i = 0; i < 3; i++) consumed &= te.getItemHandler().getStackInSlot(4 + i).isEmpty()
                    && te.inputTanks[i].getFill() == 0;
            check(id + "_inputs_consumed_once", consumed);
            boolean outputs = true;
            for (int i = 0; i < 3; i++) {
                ItemStack actual = te.getItemHandler().getStackInSlot(7 + i);
                if (recipe.outputItem != null && i < recipe.outputItem.length) {
                    outputs &= java.util.Arrays.stream(recipe.outputItem[i].getAllPossibilities())
                            .anyMatch(expected -> ItemStack.matches(actual, expected));
                } else outputs &= actual.isEmpty();
                if (recipe.outputFluid != null && i < recipe.outputFluid.length) {
                    var expected = recipe.outputFluid[i];
                    outputs &= te.outputTanks[i].getTankType() == expected.type && te.outputTanks[i].getFill() == expected.fill
                            && te.outputTanks[i].getPressure() == expected.pressure;
                } else outputs &= te.outputTanks[i].getFill() == 0;
            }
            check(id + "_all_outputs", outputs);
        }
        check("electrode_original_graphite_durability", ModItems.ARC_ELECTRODE_GRAPHITE.get() instanceof com.hbm.items.machine.ItemArcElectrode electrode
                && electrode.getMaxDurability() == 10);
        metric("catalog_recipes", catalog.recipeOrderedList.size());
        try {
            var snapshot = java.nio.file.Path.of("test-results", "chemical-catalog-snapshot.json");
            java.nio.file.Files.createDirectories(snapshot.getParent());
            java.nio.file.Files.writeString(snapshot, catalog.serializeCatalog(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException ex) { check("catalog_snapshot_written", false); }
    }

    private void configurationTests() {
        var catalog = ChemicalPlantRecipes.INSTANCE;
        boolean original528 = com.hbm.config.GeneralConfig.ENABLE_528;
        boolean originalLbsm = com.hbm.config.GeneralConfig.ENABLE_LBSM;
        boolean originalSimple = com.hbm.config.GeneralConfig.enableLBSMSimpleChemsitryValue;
        try {
            com.hbm.config.GeneralConfig.ENABLE_528 = true;
            com.hbm.config.GeneralConfig.ENABLE_LBSM = false;
            catalog.initializeBuiltins();
            check("mode_528_polymer_pressure", catalog.recipeNameMap.get("chem.polymer").inputFluid[0].pressure == 1);
            check("mode_528_rubber_pressure", catalog.recipeNameMap.get("chem.rubber").inputFluid[0].pressure == 2);
            check("mode_528_kevlar_phosgene", catalog.recipeNameMap.get("chem.kevlar").inputFluid[2].type == Fluids.PHOSGENE.get());
            com.hbm.config.GeneralConfig.ENABLE_528 = false;
            com.hbm.config.GeneralConfig.ENABLE_LBSM = true;
            com.hbm.config.GeneralConfig.enableLBSMSimpleChemsitryValue = true;
            catalog.initializeBuiltins();
            check("mode_lbsm_asbestos_amount", catalog.recipeNameMap.get("chem.concreteasbestos").inputItem[1].getStackSize() == 1);
            check("mode_lbsm_desh_no_mercury", catalog.recipeNameMap.get("chem.desh").inputFluid.length == 1);
            check("mode_lbsm_cordite_heatingoil", catalog.recipeNameMap.get("chem.cordite").inputFluid[0].type == Fluids.HEATINGOIL.get());
            com.hbm.config.GeneralConfig.enableLBSMSimpleChemsitryValue = false;
            catalog.initializeBuiltins();
            check("mode_regular_asbestos_amount", catalog.recipeNameMap.get("chem.concreteasbestos").inputItem[1].getStackSize() == 4);
            check("mode_regular_desh_mercury", catalog.recipeNameMap.get("chem.desh").inputFluid.length == 2);
            check("mode_regular_cordite_gas", catalog.recipeNameMap.get("chem.cordite").inputFluid[0].type == Fluids.GAS.get());
        } finally {
            com.hbm.config.GeneralConfig.ENABLE_528 = original528;
            com.hbm.config.GeneralConfig.ENABLE_LBSM = originalLbsm;
            com.hbm.config.GeneralConfig.enableLBSMSimpleChemsitryValue = originalSimple;
            catalog.initializeBuiltins();
        }
    }

    private void recipeViewTests() {
        int count = 0;
        for (var recipe : ChemicalPlantRecipes.INSTANCE.recipeOrderedList) {
            var view = com.hbm.inventory.recipes.ChemicalPlantRecipeView.of(recipe);
            boolean valid = view.id().equals(recipe.getInternalName())
                    && view.duration() == recipe.duration && view.power() == recipe.power;
            valid &= view.inputs().size() == (recipe.inputItem == null ? 0 : recipe.inputItem.length);
            for (int i = 0; i < view.inputs().size(); i++) {
                var ingredient = recipe.inputItem[i];
                var alternatives = ingredient.extractForNEI();
                valid &= !view.inputs().get(i).isEmpty() && view.inputs().get(i).size() == alternatives.size();
                for (var stack : view.inputs().get(i))
                    valid &= stack.getCount() == ingredient.getStackSize() && ingredient.matchesRecipe(stack, false);
            }
            valid &= view.outputSlots().size() == (recipe.outputItem == null ? 0 : recipe.outputItem.length);
            for (int i = 0; i < view.outputSlots().size(); i++) {
                var options = view.outputSlots().get(i).options();
                var expected = recipe.outputItem[i].getAllPossibilities();
                valid &= options.size() == expected.length;
                for (int j = 0; j < Math.min(options.size(), expected.length); j++)
                    valid &= ItemStack.matches(options.get(j), expected[j]);
            }
            var sourceFluids = new com.hbm.inventory.FluidStackHBM[][]{recipe.inputFluid, recipe.outputFluid};
            var shownFluids = java.util.List.of(view.inputFluids(), view.outputFluids());
            for (int side = 0; side < 2; side++) {
                valid &= shownFluids.get(side).size() == (sourceFluids[side] == null ? 0 : sourceFluids[side].length);
                for (int i = 0; i < shownFluids.get(side).size(); i++) {
                    var shown = shownFluids.get(side).get(i);
                    var source = sourceFluids[side][i];
                    valid &= shown != source && shown.type == source.type
                            && shown.fill == source.fill && shown.pressure == source.pressure;
                }
            }
            valid &= view.blueprints().size() == (recipe.getPools() == null ? 0 : recipe.getPools().length);
            for (int i = 0; i < view.blueprints().size(); i++)
                valid &= recipe.getPools()[i].equals(ItemBlueprints.grabPool(view.blueprints().get(i)));
            check("jei_view_" + recipe.getInternalName(), valid);
            count++;
        }
        check("jei_view_all_registered_recipes", count == ChemicalPlantRecipes.INSTANCE.recipeOrderedList.size());
        var ethanol = ChemicalPlantRecipes.INSTANCE.recipeNameMap.get("chem.ethanol");
        var snapshot = com.hbm.inventory.recipes.ChemicalPlantRecipeView.of(ethanol);
        snapshot.inputs().get(0).get(0).setCount(1);
        snapshot.outputFluids().get(0).fill = 1;
        check("jei_view_does_not_mutate_recipe", ethanol.inputItem[0].getStackSize() == 10
                && ethanol.outputFluid[0].fill == 1000);
        metric("jei_recipes", count);
    }

    private void selectorTests() {
        var uf6 = ChemicalPlantRecipes.INSTANCE.recipeNameMap.get("chem.uf6");
        String uf6Name = Fluids.UF6.get().getLocalizedName();
        check("selector_uf6_primary_output", uf6.displaysFluidOutput() && uf6.getLocalizedName().equals(uf6Name)
                && uf6.matchesSearch(uf6Name) && uf6.getIcon().is(com.hbm.items.ModItems.FLUID_ICON.get()));
        var acid = ChemicalPlantRecipes.INSTANCE.recipeNameMap.get("chem.sulfuricacid");
        check("selector_fluid_name_and_search", acid.getLocalizedName().equals(Fluids.SULFURIC_ACID.get().getLocalizedName())
                && acid.matchesSearch(Fluids.SULFURIC_ACID.get().getLocalizedName()));
        var recipes = new java.util.ArrayList<com.hbm.inventory.recipes.loader.GenericRecipe>();
        for (int i = 0; i < 69; i++) recipes.add(new com.hbm.inventory.recipes.loader.GenericRecipe("selector.test." + i).setNamed());
        var model = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(recipes, null, "");
        check("selector_first_40_icons", model.visible().size() == 40 && model.maxRow() == 4);
        model.scroll(Integer.MAX_VALUE);
        check("selector_last_row", model.row() == 4 && model.visible().get(0) == recipes.get(32)
                && model.visible().get(model.visible().size() - 1) == recipes.get(68));
        model.scroll(-Integer.MAX_VALUE);
        check("selector_scroll_clamped", model.row() == 0);
        model.toggle(recipes.get(0));
        check("selector_select", model.selected().equals("selector.test.0"));
        model.toggle(recipes.get(0));
        check("selector_toggle_off", model.selected().isEmpty());
        model.search("  SELECTOR.TEST.68  ");
        check("selector_search_case_and_trim", model.size() == 1 && model.visible().get(0) == recipes.get(68) && model.row() == 0);
        model.toggle(recipes.get(0));
        check("selector_hidden_not_selectable", model.selected().isEmpty());
        model.search("missing-no-result");
        model.scroll(20);
        check("selector_empty_search", model.visible().isEmpty() && model.maxRow() == 0 && model.row() == 0);
        model.search("");
        check("selector_clear_search", model.size() == 69 && model.visible().size() == 40);
        for (int size : new int[]{0, 1, 40, 41, 48, 49}) {
            var page = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(recipes.subList(0, size), null, "");
            page.scroll(100);
            check("selector_boundary_" + size, page.row() == Math.max(0, (int)Math.ceil((size - 40) / 8D))
                    && page.visible().size() <= 40);
        }
        for (var recipe : ChemicalPlantRecipes.INSTANCE.recipeOrderedList) if (recipe.isPooled()) {
            var locked = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(java.util.List.of(recipe), null, "");
            var allowed = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(java.util.List.of(recipe), recipe.getPools()[0], "");
            check("selector_blueprint_" + recipe.getInternalName(), locked.size() == 0 && allowed.size() == 1);
        }
        var te = fresh();
        te.selectRecipe("chem.ethanol");
        te.progress = 17;
        te.setPower(5000);
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        te.inputTanks[0].setFill(100);
        te.outputTanks[0].setFill(250);
        check("selector_server_clear", te.selectRecipe("") && te.selectedRecipe.isEmpty() && te.progress == 0);
        check("selector_clear_keeps_resources", te.power == 5000 && te.getItemHandler().getStackInSlot(4).getCount() == 10
                && te.inputTanks[0].getFill() == 100 && te.outputTanks[0].getFill() == 250);
        check("selector_unknown_still_rejected", !te.selectRecipe("unknown-selector-id") && te.selectedRecipe.isEmpty());
    }

    private void indicatorAndTankSwitchTests() {
        var te = fresh();
        te.setPower(1000);
        run(te, 1);
        check("led_no_recipe_red_red", te.getActivityIndicator() == 0 && te.getEnergyIndicator() == 0);
        te.selectRecipe("chem.ethanol");
        te.setPower(99);
        run(te, 1);
        check("led_missing_inputs_amber_red", te.status == 3 && te.powerRequirement == 100
                && te.getActivityIndicator() == 1 && te.getEnergyIndicator() == 0);
        te.setPower(100);
        run(te, 1);
        check("led_missing_inputs_with_power_amber_amber", te.status == 3
                && te.getActivityIndicator() == 1 && te.getEnergyIndicator() == 1);
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 10));
        te.inputTanks[0].setFill(500);
        te.setPower(0);
        run(te, 1);
        check("led_no_power_amber_red", te.status == 2 && te.getActivityIndicator() == 1 && te.getEnergyIndicator() == 0);
        te.setPower(100);
        run(te, 1);
        check("led_running_green_green", te.didProcess && te.power == 0
                && te.getActivityIndicator() == 2 && te.getEnergyIndicator() == 2);
        te.setPower(1000);
        te.outputTanks[0].setFill(24_000);
        run(te, 1);
        check("led_output_blocked_amber_amber", te.status == 4 && !te.didProcess
                && te.getActivityIndicator() == 1 && te.getEnergyIndicator() == 1);
        te.selectRecipe("");
        check("led_deselect_red_red", te.getActivityIndicator() == 0 && te.getEnergyIndicator() == 0);

        te = fresh();
        te.selectRecipe("chem.cobble");
        te.inputTanks[0].setFill(1000);
        te.inputTanks[1].setFill(25);
        te.inputTanks[2].setType(Fluids.ETHANOL.get());
        te.inputTanks[2].withPressure(3).setFill(400);
        te.outputTanks[0].setType(Fluids.ETHANOL.get());
        te.outputTanks[0].setFill(250);
        te.setPower(5000);
        check("tank_switch_denied_blueprint_keeps_input", !te.selectRecipe("chem.stone") && te.inputTanks[0].getFill() == 1000);
        te.getItemHandler().setStackInSlot(1, ItemBlueprints.make("discover..stone"));
        te.selectRecipe("chem.stone");
        check("tank_switch_matching_reagents_kept", te.inputTanks[0].getTankType() == Fluids.WATER.get()
                && te.inputTanks[0].getFill() == 1000 && te.inputTanks[1].getFill() == 25);
        check("tank_switch_incompatible_reagent_cleared", te.inputTanks[2].getTankType() == Fluids.AIR.get()
                && te.inputTanks[2].getFill() == 0 && te.inputTanks[2].getPressure() == 0);
        check("tank_switch_output_and_power_kept", te.outputTanks[0].getTankType() == Fluids.ETHANOL.get()
                && te.outputTanks[0].getFill() == 250 && te.power == 5000);
        te.inputTanks[0].withPressure(2).setFill(700);
        te.selectRecipe("chem.cobble");
        check("tank_switch_pressure_change_cleared", te.inputTanks[0].getTankType() == Fluids.WATER.get()
                && te.inputTanks[0].getPressure() == 0 && te.inputTanks[0].getFill() == 0);
        te.inputTanks[0].setFill(600);
        te.selectRecipe("chem.cobble");
        check("tank_same_recipe_no_reset", te.inputTanks[0].getFill() == 600);
        te.selectRecipe("chem.ethanol");
        check("tank_switch_ethanol_keeps_water", te.inputTanks[0].getTankType() == Fluids.WATER.get()
                && te.inputTanks[0].getFill() == 600);
        check("tank_switch_unused_reset", java.util.Arrays.stream(te.inputTanks).skip(1).allMatch(t ->
                t.getTankType() == Fluids.NONE.get() && t.getFill() == 0 && t.getPressure() == 0));
        var restored = fresh();
        restored.load(te.saveWithoutMetadata());
        check("tank_switch_reset_persisted", restored.inputTanks[0].getTankType() == Fluids.WATER.get()
                && restored.inputTanks[0].getFill() == 600
                && java.util.Arrays.stream(restored.inputTanks).skip(1).allMatch(t ->
                t.getTankType() == Fluids.NONE.get() && t.getFill() == 0 && t.getPressure() == 0));
    }

    private TileEntityMachineChemicalPlant place(Direction facing) {
        clearArea(CORE, 3, 4, 3);
        placeCore(CORE, block.getCoreState(facing));
        block.placeMultiblock(level, CORE, facing);
        return (TileEntityMachineChemicalPlant) level.getBlockEntity(CORE);
    }

    private void shapeAndDropsTests() {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            var te = place(facing);
            var filled = block.getFilledPositions(CORE, facing);
            check("shape_" + facing, te != null && filled.size() == 26 && filled.stream().allMatch(p -> CORE.equals(block.findCore(level, p))));
        }
        var te = place(Direction.NORTH);
        te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 17));
        level.getEntitiesOfClass(ItemEntity.class, new AABB(CORE).inflate(4)).forEach(ItemEntity::discard);
        var state = level.getBlockState(CORE);
        block.playerWillDestroy(level, CORE, state, player);
        level.removeBlock(CORE, false);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(CORE).inflate(4));
        check("drop_one_machine", drops.stream().filter(e -> e.getItem().is(block.asItem())).mapToInt(e -> e.getItem().getCount()).sum() == 1);
        check("drop_inventory_once", drops.stream().filter(e -> e.getItem().is(Items.SUGAR)).mapToInt(e -> e.getItem().getCount()).sum() == 17);
        check("drop_no_orphan_blocks", block.getFilledPositions(CORE, Direction.NORTH).stream().noneMatch(p -> level.getBlockState(p).is(block)));
        drops.forEach(ItemEntity::discard);
        boolean rule = level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS);
        try {
            level.getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS).set(false, level.getServer());
            te = place(Direction.NORTH);
            te.getItemHandler().setStackInSlot(4, new ItemStack(Items.SUGAR, 17));
            block.playerWillDestroy(level, CORE, level.getBlockState(CORE), player);
            level.removeBlock(CORE, false);
            check("gamerule_no_drops", level.getEntitiesOfClass(ItemEntity.class, new AABB(CORE).inflate(4)).isEmpty());
        } finally { level.getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS).set(rule, level.getServer()); }
    }
}
