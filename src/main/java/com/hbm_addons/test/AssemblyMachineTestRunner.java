package com.hbm_addons.test;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineAssemblyMachine;
import com.hbm.integration.jei.assembly.AssemblyRecipeCard;
import com.hbm.inventory.container.ContainerMachineAssemblyMachine;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.lang.reflect.Proxy;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.UUID;

/** #247: установка, каталог, выбор, производство, сохранение и демонтаж. */
public class AssemblyMachineTestRunner extends TestRunner {
    private static final BlockPos CLICK = new BlockPos(15, 240, 15);
    private final MachineAssemblyMachine block = (MachineAssemblyMachine) ModBlocks.MACHINE_ASSEMBLY_MACHINE.get();
    private final FakePlayer player;
    private TileEntityMachineAssemblyMachine live;
    public AssemblyMachineTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "assembly_test"));
    }
    @Override public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            for (int x = -1; x <= 2; x++) for (int z = -1; z <= 2; z++) level.setChunkForced(x, z, true);
        }
        if (tickCount == 40) {
            level.getEntitiesOfClass(ItemEntity.class, new AABB(CLICK).inflate(80)).forEach(ItemEntity::discard);
            for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++)
                level.setBlock(CLICK.offset(x, -2, z), Blocks.STONE.defaultBlockState(), 3);
            check("block_item_registered", block.asItem() == ModItems.MACHINE_ASSEMBLY_MACHINE.get()
                    && block.asItem() instanceof BlockItem);
            var recipes = AssemblyMachineRecipes.INSTANCE;
            recipes.registerDefaults();
            check("catalog_loaded", !recipes.recipeOrderedList.isEmpty()
                    && recipes.recipeOrderedList.size() == recipes.recipeNameMap.size());
            catalogTests();
            jeiCards();
            check("recipe_limits", recipes.inputItemLimit() == 12 && recipes.inputFluidLimit() == 1
                    && recipes.outputItemLimit() == 1 && recipes.outputFluidLimit() == 1);
            for (Direction facing : Direction.Plane.HORIZONTAL) placementAndDrops(facing);
            live = place(Direction.NORTH);
            inventoryAndMenu(live);
            recipeShiftClickTests();
            persistenceAndFluid(live);
            recipeSelectionTests(live);
            productionTests();
            for (int i = 2; i <= 16; i++) live.setItem(i, ItemStack.EMPTY);
            live.setItem(1, com.hbm.items.machine.ItemBlueprints.make("alt.plates"));
            live.selectRecipe("ass.plateiron");
            live.getItemHandler().setStackInSlot(4, new ItemStack(Items.IRON_INGOT, 10));
            live.getItemHandler().setStackInSlot(16, ItemStack.EMPTY);
            live.setPower(50_000);
            progress("production_live_ticker");
        }
        if (tickCount < 100) return false;
        check("live_ticker_consumption", live.getItem(4).getCount() == 9);
        check("live_ticker_output", live.getItem(16).is(ModItems.PLATE_IRON.get()) && live.getItem(16).getCount() == 1);
        check("live_ticker_energy", Math.abs((50_000 - live.getPower()) / 100D - 60 - live.progress) < 1E-6);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(CLICK).inflate(10));
        check("one_machine_per_removal", drops.stream().filter(e -> e.getItem().is(block.asItem()))
                .mapToInt(e -> e.getItem().getCount()).sum() == 4);
        check("all_input_drops", drops.stream().filter(e -> e.getItem().is(Items.DIAMOND))
                .mapToInt(e -> e.getItem().getCount()).sum() == 28);
        check("hidden_blueprint_drops", drops.stream().filter(e -> e.getItem().is(ModItems.BLUEPRINTS.get()))
                .mapToInt(e -> e.getItem().getCount()).sum() == 4);
        clearArea(CLICK, 5, 5, 5);
        metric("checks", checks.size());
        metric("catalog_recipes", AssemblyMachineRecipes.INSTANCE.recipeOrderedList.size());
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
    private void jeiCards() {
        var cards = AssemblyRecipeCard.getRecipes();
        check("jei_cards_match_catalog", cards.stream().map(card -> card.view().id()).toList()
                .equals(AssemblyMachineRecipes.INSTANCE.recipeOrderedList.stream()
                        .map(recipe -> recipe.getInternalName()).toList()));
        boolean layoutsValid = true;
        for (var card : cards) {
            var slots = new EnumMap<RecipeIngredientRole, Integer>(RecipeIngredientRole.class);
            var positions = new HashSet<String>();
            var slot = (IRecipeSlotBuilder) Proxy.newProxyInstance(IRecipeSlotBuilder.class.getClassLoader(),
                    new Class<?>[]{IRecipeSlotBuilder.class}, (proxy, method, args) -> proxy);
            var layout = (IRecipeLayoutBuilder) Proxy.newProxyInstance(IRecipeLayoutBuilder.class.getClassLoader(),
                    new Class<?>[]{IRecipeLayoutBuilder.class}, (proxy, method, args) -> {
                        if (!method.getName().equals("addSlot")) throw new UnsupportedOperationException(method.getName());
                        slots.merge((RecipeIngredientRole) args[0], 1, Integer::sum);
                        if (!positions.add(args[1] + "," + args[2])) throw new IllegalStateException(card.view().id());
                        return slot;
                    });
            card.setRecipe(layout);
            var view = card.view();
            layoutsValid &= slots.getOrDefault(RecipeIngredientRole.INPUT, 0) == view.inputs().size() + view.inputFluids().size()
                    && slots.getOrDefault(RecipeIngredientRole.OUTPUT, 0) == (view.outputs().isEmpty() ? 0 : 1) + view.outputFluids().size()
                    && slots.getOrDefault(RecipeIngredientRole.CATALYST, 0) == (view.blueprints().isEmpty() ? 0 : 1);
        }
        check("jei_slots_match_items_fluids_and_blueprints", layoutsValid);
        var plate = cards.stream().map(AssemblyRecipeCard::view).filter(view -> view.id().equals("ass.plateiron")).findFirst().orElseThrow();
        check("jei_iron_plate_items_and_blueprint", plate.inputs().get(0).stream().anyMatch(stack -> stack.is(Items.IRON_INGOT))
                && plate.outputs().get(0).is(ModItems.PLATE_IRON.get())
                && plate.blueprints().stream().anyMatch(stack -> "alt.plates".equals(com.hbm.items.machine.ItemBlueprints.grabPool(stack))));
        metric("jei_cards", cards.size());
    }

    /** Порядок и баланс сверяются с манифестом эталона, компоненты — с реальными реестрами и тегами мира. */
    private void catalogTests() {
        var catalog = AssemblyMachineRecipes.INSTANCE;
        boolean previous528 = com.hbm.config.GeneralConfig.ENABLE_528;
        boolean previousExpensive = com.hbm.config.GeneralConfig.ENABLE_EXPENSIVE_MODE;
        try (var stream = getClass().getResourceAsStream("/hbm-tests/assembly_machine_catalog.json")) {
            if (stream == null) throw new IllegalStateException("Нет манифеста эталонных рецептов");
            var manifest = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream,
                    java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var rows = manifest.getAsJsonArray("recipes");
            var resistant = new com.hbm.inventory.recipes.common.TagStack(net.minecraft.tags.ItemTags.create(com.hbm.util.ResLocation.ResLocation("assembly/any_resistantalloy_ingot")));
            var legacy = com.hbm.inventory.recipes.loader.SerializableRecipe.readAStack(
                    com.google.gson.JsonParser.parseString("[\"dict\",\"ingots/iron\",4]").getAsJsonArray());
            check("legacy_dict_default_forge_namespace", legacy instanceof com.hbm.inventory.recipes.common.TagStack legacyTag
                    && legacyTag.tag.location().toString().equals("forge:ingots/iron") && legacyTag.getStackSize() == 4);
            var qualified = com.hbm.inventory.recipes.loader.SerializableRecipe.readAStack(
                    com.google.gson.JsonParser.parseString("[\"dict\",\"hbm:assembly/any_resistantalloy_ingot\",2]").getAsJsonArray());
            check("legacy_dict_explicit_namespace", qualified instanceof com.hbm.inventory.recipes.common.TagStack qualifiedTag
                    && qualifiedTag.tag.location().toString().equals("hbm:assembly/any_resistantalloy_ingot") && qualifiedTag.getStackSize() == 2);
            var serialized = new java.io.StringWriter();
            try (var writer = new com.google.gson.stream.JsonWriter(serialized)) {
                com.hbm.inventory.recipes.loader.SerializableRecipe.writeAStack(legacy, writer);
            }
            var json = com.google.gson.JsonParser.parseString(serialized.toString()).getAsJsonArray();
            check("legacy_dict_written_as_tag", json.get(0).getAsString().equals("tag")
                    && json.get(1).getAsString().equals("forge:ingots/iron") && json.get(2).getAsInt() == 4);
            var four = resistant.copy(4);
            var one = new ItemStack(ModItems.INGOT_TCALLOY.get());
            check("tag_count_ignored_for_slot_matching", four.matchesRecipe(one, true));
            check("tag_count_required_for_processing", !four.matchesRecipe(one, false)
                    && four.matchesRecipe(new ItemStack(ModItems.INGOT_TCALLOY.get(), 4), false));
            check("tag_count_copy", four.getStackSize() == 4 && four.stacksize == 4 && resistant.getStackSize() == 1);
            check("resistant_alloy_accepts_both_steels", resistant.matchesRecipe(new ItemStack(ModItems.INGOT_TCALLOY.get()), false)
                    && resistant.matchesRecipe(new ItemStack(ModItems.INGOT_CDALLOY.get()), false));
            check("resistant_alloy_rejects_pure_elements", !resistant.matchesRecipe(new ItemStack(ModItems.INGOT_TECHNETIUM.get()), false)
                    && !resistant.matchesRecipe(new ItemStack(ModItems.INGOT_CADMIUM.get()), false));
            check("catalog_manifest_source", manifest.get("source_registrations").getAsInt() == 357
                    && manifest.get("deferred").getAsInt() + rows.size()
                    - manifest.get("port_added").getAsInt() + manifest.get("port_removed").getAsInt() == 357);
            // Дополнение к историческому эталону: позднее принятые рецепты порта.
            var mergedRows = new java.util.ArrayList<com.google.gson.JsonElement>();
            rows.forEach(mergedRows::add);
            try (var supplement = getClass().getResourceAsStream("/hbm-tests/assembly_machine_catalog_supplement.json")) {
                if (supplement == null) throw new IllegalStateException("Нет дополнения каталога");
                var extraRows = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(supplement,
                        java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("recipes");
                for (var entry : extraRows) {
                    var extra = entry.getAsJsonObject();
                    String after = extra.get("after").getAsString();
                    int anchor = -1;
                    for (int i = 0; i < mergedRows.size(); i++)
                        if (after.equals(mergedRows.get(i).getAsJsonObject().get("id").getAsString())) anchor = i;
                    if (anchor < 0) throw new IllegalStateException("Нет позиции каталога: " + after);
                    mergedRows.add(anchor + 1, extra);
                }
            }
            rows = new com.google.gson.JsonArray();
            mergedRows.forEach(rows::add);
            check("catalog_manifest_unique_ids", mergedRows.stream()
                    .map(row -> row.getAsJsonObject().get("id").getAsString()).distinct().count() == mergedRows.size());
            var otherPools = new java.util.HashMap<String, java.util.List<String>>();
            com.hbm.inventory.recipes.loader.GenericRecipes.blueprintPools.forEach((pool, ids) -> {
                var other = ids.stream().filter(id -> !id.startsWith("ass.")).toList();
                if (!other.isEmpty()) otherPools.put(pool, other);
            });
            for (boolean mode528 : new boolean[]{false, true}) {
                for (boolean expensive : new boolean[]{false, true}) {
                    com.hbm.config.GeneralConfig.ENABLE_528 = mode528;
                    com.hbm.config.GeneralConfig.ENABLE_EXPENSIVE_MODE = expensive;
                    catalog.initializeBuiltins();
                    String profile = "catalog_" + mode528 + "_" + expensive;
                    var expected = new java.util.ArrayList<com.google.gson.JsonObject>();
                    for (var row : rows) {
                        var value = row.getAsJsonObject();
                        if (!mode528 || !value.get("disabled_in_528").getAsBoolean()) expected.add(value);
                    }
                    var ids = expected.stream().map(row -> row.get("id").getAsString()).toList();
                    var expectedIds = new java.util.ArrayList<>(ids);
                    var packable = java.util.Arrays.stream(Fluids.getAllFluids())
                            .filter(type -> type != Fluids.NONE.get() && !type.hasNoContainer())
                            .sorted(java.util.Comparator.comparing(type -> type.getName())).toList();
                    for (var type : packable) {
                        String packId = "ass.package" + type.getName();
                        String unpackId = "ass.unpackage" + type.getName();
                        expectedIds.add(packId);
                        expectedIds.add(unpackId);
                        var pack = catalog.recipeNameMap.get(packId);
                        var unpack = catalog.recipeNameMap.get(unpackId);
                        check(profile + "_" + packId, pack != null && unpack != null
                                && pack.inputFluid[0].type == type && pack.inputFluid[0].fill == 32_000
                                && unpack.outputFluid[0].type == type && unpack.outputFluid[0].fill == 32_000
                                && pack.inputItem[0].matchesRecipe(new ItemStack(ModItems.FLUID_PACK_EMPTY.get()), false)
                                && pack.outputItem[0].getSingle().is(ModItems.FLUID_PACK_FULL.get())
                                && com.hbm.items.fluid.FluidContainerHelper.getFluid(pack.outputItem[0].getSingle()) == type
                                && unpack.inputItem[0].matchesRecipe(pack.outputItem[0].getSingle(), false)
                                && !unpack.inputItem[0].matchesRecipe(new ItemStack(ModItems.FLUID_PACK_FULL.get()), false)
                                && unpack.outputItem[0].getSingle().is(ModItems.FLUID_PACK_EMPTY.get()));
                    }
                    check(profile + "_order", expectedIds.equals(catalog.recipeOrderedList.stream()
                            .map(com.hbm.inventory.recipes.loader.GenericRecipe::getInternalName).toList()));
                    check(profile + "_unique", catalog.recipeNameMap.keySet().equals(new java.util.HashSet<>(expectedIds))
                            && new java.util.HashSet<>(expectedIds).size() == expectedIds.size());
                    catalog.registerDefaults();
                    check(profile + "_idempotent", expectedIds.equals(catalog.recipeOrderedList.stream()
                            .map(com.hbm.inventory.recipes.loader.GenericRecipe::getInternalName).toList())
                            && catalog.recipeNameMap.keySet().equals(new java.util.HashSet<>(expectedIds)));
                    for (var row : expected) {
                        String id = row.get("id").getAsString();
                        String key = profile + "_" + id;
                        var recipe = catalog.recipeNameMap.get(id);
                        check(key + "_exists", recipe != null);
                        if (recipe == null) continue;
                        check(key + "_balance", recipe.duration == row.get("duration").getAsInt()
                                && recipe.power == row.get("power").getAsLong());
                        var inputs = row.getAsJsonArray(expensive && !row.getAsJsonArray("inputs_ex").isEmpty()
                                ? "inputs_ex" : "inputs");
                        check(key + "_limits", (recipe.inputItem == null ? 0 : recipe.inputItem.length) == inputs.size()
                                && inputs.size() <= 12 && recipe.outputItem != null && recipe.outputItem.length == 1
                                && (recipe.outputFluid == null || recipe.outputFluid.length <= 1));
                        for (int i = 0; i < inputs.size(); i++) {
                            var input = inputs.get(i).getAsJsonObject();
                            var actual = recipe.inputItem[i];
                            boolean identity;
                            if (input.has("tag")) {
                                String expectedTag = input.get("tag").getAsString();
                                identity = (actual instanceof com.hbm.inventory.recipes.common.TagStack tagStack
                                                && tagStack.tag.location().toString().equals(expectedTag));
                            }
                            else identity = actual instanceof com.hbm.inventory.recipes.common.ComparableStack item
                                    && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.getItem()).toString()
                                    .equals(input.get("item").getAsString());
                            check(key + "_input_" + i, identity && actual.getStackSize() == input.get("count").getAsInt());
                            var stacks = actual.extractForNEI();
                            boolean available = !stacks.isEmpty() && stacks.stream().allMatch(stack -> !stack.isEmpty()
                                    && !stack.is(ModItems.NOTHING.get()) && actual.matchesRecipe(stack, false));
                            check(key + "_available_" + i, available);
                            if (!available) info("unavailable_assembly_input", id + "/" + i + " " + input);
                        }
                        var actualOutput = recipe.outputItem[0];
                        var possibilities = actualOutput.getAllPossibilities();
                        if (row.has("outputs")) {
                            var outputs = row.getAsJsonArray("outputs");
                            var choices = actualOutput instanceof com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutputMulti multi
                                    ? multi.pool : java.util.List.<com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutput>of();
                            check(key + "_output_count", possibilities.length == outputs.size() && choices.size() == outputs.size());
                            for (int i = 0; i < Math.min(outputs.size(), Math.min(possibilities.length, choices.size())); i++) {
                                var expectedChoice = outputs.get(i).getAsJsonObject();
                                check(key + "_output_" + i, matchesCatalogOutput(possibilities[i], expectedChoice)
                                        && choices.get(i).itemWeight == expectedChoice.get("weight").getAsInt()
                                        && choices.get(i).chance == 1F);
                            }
                        } else {
                            check(key + "_output", possibilities.length == 1
                                    && matchesCatalogOutput(possibilities[0], row.getAsJsonObject("output")));
                        }
                        var fluids = row.getAsJsonArray(expensive && !row.getAsJsonArray("fluids_ex").isEmpty()
                                ? "fluids_ex" : "fluids");
                        check(key + "_fluid_count", fluids.size() <= 1
                                && (recipe.inputFluid == null ? 0 : recipe.inputFluid.length) == fluids.size());
                        for (int i = 0; i < fluids.size(); i++) {
                            var fluid = fluids.get(i).getAsJsonObject();
                            var expectedType = (net.minecraftforge.registries.RegistryObject<?>) Fluids.class
                                    .getField(fluid.get("fluid").getAsString()).get(null);
                            check(key + "_fluid_" + i, recipe.inputFluid[i].type == expectedType.get()
                                    && recipe.inputFluid[i].fill == fluid.get("amount").getAsInt()
                                    && recipe.inputFluid[i].pressure == fluid.get("pressure").getAsInt());
                        }
                        var outFluids = row.getAsJsonArray("output_fluids");
                        check(key + "_output_fluid_count", (recipe.outputFluid == null ? 0 : recipe.outputFluid.length) == outFluids.size());
                        for (int i = 0; i < outFluids.size(); i++) {
                            var fluid = outFluids.get(i).getAsJsonObject();
                            var expectedType = (net.minecraftforge.registries.RegistryObject<?>) Fluids.class
                                    .getField(fluid.get("fluid").getAsString()).get(null);
                            check(key + "_output_fluid_" + i, recipe.outputFluid[i].type == expectedType.get()
                                    && recipe.outputFluid[i].fill == fluid.get("amount").getAsInt()
                                    && recipe.outputFluid[i].pressure == fluid.get("pressure").getAsInt());
                        }
                        var pools = row.getAsJsonArray(mode528 && !row.getAsJsonArray("pools_528").isEmpty()
                                ? "pools_528" : "pools");
                        var expectedPools = new java.util.ArrayList<String>();
                        for (var pool : pools) expectedPools.add(pool.getAsString());
                        var actualPools = recipe.getPools() == null ? java.util.List.<String>of()
                                : java.util.Arrays.asList(recipe.getPools());
                        check(key + "_pools", expectedPools.equals(actualPools));
                        for (String pool : expectedPools) {
                            var members = com.hbm.inventory.recipes.loader.GenericRecipes.blueprintPools.get(pool);
                            check(key + "_pool_membership_" + pool, members != null
                                    && java.util.Collections.frequency(members, id) == 1);
                        }
                    }
                    for (var group : catalog.autoSwitchGroups.entrySet()) {
                        var groupIds = catalog.recipeOrderedList.stream()
                                .filter(recipe -> group.getKey().equals(recipe.autoSwitchGroup))
                                .map(com.hbm.inventory.recipes.loader.GenericRecipe::getInternalName).toList();
                        check(profile + "_autoswitch_" + group.getKey(), groupIds.equals(group.getValue().stream()
                                .map(com.hbm.inventory.recipes.loader.GenericRecipe::getInternalName).toList()));
                    }
                    check(profile + "_autoswitch_present", catalog.autoSwitchGroups.containsKey("autoswitch.plates"));
                    check(profile + "_preserves_other_pools", otherPools.entrySet().stream().allMatch(entry -> {
                        var pool = com.hbm.inventory.recipes.loader.GenericRecipes.blueprintPools.get(entry.getKey());
                        return pool != null && pool.stream().filter(id -> !id.startsWith("ass.")).toList().equals(entry.getValue());
                    }));
                }
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Проверка каталога Assembly Machine", ex);
        } finally {
            com.hbm.config.GeneralConfig.ENABLE_528 = previous528;
            com.hbm.config.GeneralConfig.ENABLE_EXPENSIVE_MODE = previousExpensive;
            catalog.initializeBuiltins();
        }
    }

    private TileEntityMachineAssemblyMachine place(Direction facing) {
        clearArea(CLICK, 5, 5, 5);
        level.setBlock(CLICK.below(), Blocks.STONE.defaultBlockState(), 3);
        player.setPos(CLICK.getX() + 0.5, CLICK.getY(), CLICK.getZ() + 0.5);
        player.setYRot(facing.toYRot());
        ItemStack stack = new ItemStack(block);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var hit = new BlockHitResult(Vec3.atCenterOf(CLICK.below()), Direction.UP, CLICK.below(), false);
        var result = ((BlockItem) block.asItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit));
        BlockPos core = CLICK.relative(facing);
        check("actual_item_placement_" + facing, result.consumesAction()
                && level.getBlockEntity(core) instanceof TileEntityMachineAssemblyMachine);
        return (TileEntityMachineAssemblyMachine) level.getBlockEntity(core);
    }
    private void placementAndDrops(Direction facing) {
        var te = place(facing);
        BlockPos core = te.getBlockPos();
        var cells = block.getFilledPositions(core, facing);
        check("shape_" + facing, cells.size() == 26 && cells.stream().allMatch(pos -> core.equals(block.findCore(level, pos))));
        check("orientation_" + facing, te.getBlockState().getValue(BlockDummyable.FACING) == facing);
        var ports = new java.util.LinkedHashSet<>(block.getPortPositions(core, facing));
        check("ports_" + facing, ports.size() == 8 && block.getPortConnections(core, facing).size() == 12);
        for (BlockPos port : ports) {
            var proxy = level.getBlockEntity(port);
            check("proxy_" + facing + "_" + port.toShortString(), proxy instanceof IEnergyReceiver
                    && proxy.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent()
                    && proxy.getCapability(ForgeCapabilities.FLUID_HANDLER).isPresent()
                    && core.equals(block.findCore(level, port)));
            var restored = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(port,
                    level.getBlockState(port), proxy.saveWithFullMetadata());
            if (restored != null) restored.setLevel(level);
            check("proxy_reload_" + facing + "_" + port.toShortString(), restored instanceof IEnergyReceiver
                    && restored.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent()
                    && restored.getCapability(ForgeCapabilities.FLUID_HANDLER).isPresent());
        }
        var connection = block.getPortConnections(core, facing).get(0);
        var proxy = (IEnergyReceiver) level.getBlockEntity(connection.pos().relative(connection.dir().getOpposite()));
        check("proxy_energy_" + facing, proxy.transferPower(1000) == 0 && te.getPower() == 1000);
        te.setItem(4, new ItemStack(Items.DIAMOND, 7));
        te.setItem(1, new ItemStack(ModItems.BLUEPRINTS.get()));
        BlockPos broken = ports.iterator().next();
        block.playerWillDestroy(level, broken, level.getBlockState(broken), player);
        level.removeBlock(broken, false);
        check("removed_all_" + facing, level.getBlockState(core).isAir()
                && cells.stream().allMatch(pos -> !level.getBlockState(pos).is(block)));
        // Отказ реальной установки не должен перезаписывать занятую клетку.
        clearArea(CLICK, 5, 5, 5);
        BlockPos obstacle = core.above(2);
        level.setBlock(obstacle, Blocks.OBSIDIAN.defaultBlockState(), 3);
        check("occupied_rejected_" + facing, !block.checkRequirement(level, CLICK, core, facing)
                && level.getBlockState(obstacle).is(Blocks.OBSIDIAN));
    }
    private void recipeShiftClickTests() {
        player.getInventory().clearContent();
        var single = new TileEntityMachineAssemblyMachine(CLICK, block.defaultBlockState());
        single.selectedRecipe = "ass.platemixed";
        var singleMenu = new ContainerMachineAssemblyMachine(1, player.getInventory(), single);
        player.getInventory().setItem(9, new ItemStack(ModItems.NEUTRON_REFLECTOR.get(), 1));
        singleMenu.quickMoveStack(player, 17);
        check("shift_recipe_second_slot", single.getItem(4).isEmpty()
                && single.getItem(5).is(ModItems.NEUTRON_REFLECTOR.get()) && single.getItem(5).getCount() == 1
                && player.getInventory().getItem(9).isEmpty());
        var factory = new com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory(CLICK,
                ModBlocks.MACHINE_ASSEMBLY_FACTORY.get().defaultBlockState());
        factory.core.lines[1].selectedRecipe = "ass.platemixed";
        var factoryMenu = new com.hbm.inventory.container.ContainerMachineAssemblyFactory(2, player.getInventory(), factory);
        player.getInventory().setItem(9, new ItemStack(ModItems.NEUTRON_REFLECTOR.get(), 1));
        factoryMenu.quickMoveStack(player, 60);
        check("shift_factory_second_line_second_slot", factory.getItem(5).isEmpty()
                && factory.getItem(19).isEmpty() && factory.getItem(20).is(ModItems.NEUTRON_REFLECTOR.get())
                && factory.getItem(20).getCount() == 1 && player.getInventory().getItem(9).isEmpty());
        player.getInventory().clearContent();
    }

    private void inventoryAndMenu(TileEntityMachineAssemblyMachine te) {
        var inventory = te.getItemHandler();
        check("seventeen_slots", inventory.getSlots() == 17);
        check("battery_validation", !inventory.isItemValid(0, new ItemStack(Items.DIRT))
                && inventory.isItemValid(0, new ItemStack(ModItems.BATTERY_PACK_BATTERY_REDSTONE.get())));
        check("blueprint_validation", !inventory.isItemValid(1, new ItemStack(Items.PAPER))
                && inventory.isItemValid(1, new ItemStack(ModItems.BLUEPRINTS.get())));
        check("upgrade_validation", inventory.isItemValid(2, new ItemStack(ModItems.UPGRADE_SPEED_1.get()))
                && !inventory.isItemValid(3, new ItemStack(Items.DIRT)));
        check("output_validation", !inventory.isItemValid(16, new ItemStack(Items.IRON_INGOT)));
        var menu = new ContainerMachineAssemblyMachine(1, player.getInventory(), te);
        check("menu_slot_count", menu.slots.size() == 53);
        check("menu_layout", menu.slots.get(4).x == 8 && menu.slots.get(4).y == 18
                && menu.slots.get(15).x == 44 && menu.slots.get(15).y == 72
                && menu.slots.get(16).x == 98 && menu.slots.get(16).y == 45
                && menu.slots.get(17).x == 8 && menu.slots.get(17).y == 174
                && menu.slots.get(44).y == 232);
        check("output_slot_rejects_insert", !menu.slots.get(16).mayPlace(new ItemStack(Items.STONE)));
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 5));
        menu.quickMoveStack(player, 17);
        check("shift_input", te.getItem(4).is(Items.IRON_INGOT) && te.getItem(4).getCount() == 5
                && player.getInventory().getItem(9).isEmpty());
        player.getInventory().setItem(9, new ItemStack(ModItems.BLUEPRINTS.get()));
        menu.quickMoveStack(player, 17);
        check("shift_blueprint", te.getItem(1).is(ModItems.BLUEPRINTS.get()));
        var auto = te.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.NORTH).orElseThrow(IllegalStateException::new);
        check("automation_hides_service_slots", auto.getSlots() == 13);
        check("automation_input_not_extractable", auto.extractItem(0, 64, false).isEmpty());
        check("automation_output_not_insertable", auto.insertItem(12, new ItemStack(Items.DIRT), false).getCount() == 1);
        te.setItem(16, new ItemStack(Items.GOLD_INGOT, 2));
        check("automation_extracts_output", auto.extractItem(12, 1, false).is(Items.GOLD_INGOT) && te.getItem(16).getCount() == 1);
        menu.quickMoveStack(player, 16);
        check("shift_output", te.getItem(16).isEmpty() && player.getInventory().countItem(Items.GOLD_INGOT) == 1);
        ItemStack battery = new ItemStack(ModItems.BATTERY_PACK_BATTERY_REDSTONE.get());
        var batteryItem = (com.hbm.api.energy.IBatteryItem) battery.getItem();
        batteryItem.setCharge(battery, batteryItem.getMaxCharge(battery));
        long energyBefore = batteryItem.getCharge(battery);
        te.setItem(0, battery); te.setPower(0); te.tick();
        check("battery_charge_conserves_energy", te.getPower() > 0
                && te.getPower() + batteryItem.getCharge(battery) == energyBefore);
        te.setItem(0, ItemStack.EMPTY);
        player.setPos(CLICK.getX() + 100, CLICK.getY(), CLICK.getZ());
        check("remote_menu_invalid", !menu.stillValid(player));
        player.setPos(CLICK.getX(), CLICK.getY(), CLICK.getZ());
        check("near_menu_valid", menu.stillValid(player));
    }
    private void recipeSelectionTests(TileEntityMachineAssemblyMachine te) {
        var catalog = AssemblyMachineRecipes.INSTANCE;
        var selection = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(catalog.recipeOrderedList, null, "");
        check("selector_filters_blueprints", selection.visible().stream().allMatch(recipe -> !recipe.isPooled()));
        selection.scroll(Integer.MAX_VALUE);
        check("selector_scroll_clamped", selection.row() == selection.maxRow() && selection.visible().size() <= 40);
        selection.search("__no_such_assembly_recipe__");
        check("selector_empty_search", selection.size() == 0 && selection.row() == 0);
        var mixed = catalog.recipeNameMap.get("ass.platemixed");
        selection.search(mixed.getLocalizedName());
        check("selector_localized_search", selection.visible().contains(mixed));
        selection.toggle(mixed);
        check("selector_choose", selection.selected().equals("ass.platemixed"));
        selection.toggle(mixed);
        check("selector_clear", selection.selected().isEmpty());
        selection.toggle(new com.hbm.inventory.recipes.loader.GenericRecipe("ass.forged"));
        check("selector_rejects_foreign_recipe", selection.selected().isEmpty());
        var plates = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(catalog.recipeOrderedList, "alt.plates", "");
        check("selector_matching_pool", plates.visible().stream().anyMatch(recipe -> recipe.getInternalName().equals("ass.plateiron")));
        // JEI и селектор показывают один каталог, но доступность остаётся за чертежом.
        var all = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(catalog.recipeOrderedList, null, "", true);
        check("selector_shows_all_jei_recipes", all.size() == AssemblyRecipeCard.getRecipes().size()
                && all.size() == catalog.recipeOrderedList.size());
        var circuit = catalog.recipeNameMap.get("ass.factorioChip");
        check("alternate_circuit_mode", (circuit != null) == !com.hbm.config.GeneralConfig.ENABLE_528);
        if (circuit != null) {
            String resultName = new ItemStack(ModItems.CIRCUIT_BASIC.get()).getHoverName().getString();
            all.search(resultName);
            check("selector_circuit_found_by_output", all.visible().contains(circuit));
            check("selector_circuit_locked_without_blueprint", !all.canSelect(circuit));
            all.toggle(circuit);
            check("selector_locked_circuit_not_selected", all.selected().isEmpty());
            all.search(circuit.getLocalizedName());
            check("selector_circuit_found_by_recipe_name", all.visible().contains(circuit));
            var circuitCard = AssemblyRecipeCard.getRecipes().stream()
                    .filter(card -> card.view().id().equals("ass.factorioChip")).findFirst().orElseThrow().view();
            check("jei_circuit_blueprint_matches_original", circuitCard.blueprints().stream()
                    .anyMatch(stack -> "alt..circuit".equals(com.hbm.items.machine.ItemBlueprints.grabPool(stack))));
            var unlocked = new com.hbm.inventory.recipes.ChemicalPlantRecipeSelection(
                    catalog.recipeOrderedList, "alt..circuit", "", true);
            unlocked.search(resultName);
            unlocked.toggle(circuit);
            check("selector_circuit_unlocked_by_blueprint", unlocked.canSelect(circuit)
                    && unlocked.selected().equals("ass.factorioChip"));
            te.setItem(1, ItemStack.EMPTY);
            check("server_circuit_rejects_missing_blueprint", !te.selectRecipe("ass.factorioChip"));
            te.setItem(1, com.hbm.items.machine.ItemBlueprints.make("alt.plates"));
            check("server_circuit_rejects_wrong_blueprint", !te.selectRecipe("ass.factorioChip"));
            te.setItem(1, com.hbm.items.machine.ItemBlueprints.make("alt..circuit"));
            check("server_circuit_accepts_original_blueprint", te.selectRecipe("ass.factorioChip") && te.hasBlueprint());
        }
        te.setItem(1, ItemStack.EMPTY);
        check("select_unpooled", te.selectRecipe("ass.platemixed"));
        check("select_unknown_rejected", !te.selectRecipe("ass.not_present") && te.selectedRecipe.equals("ass.platemixed"));
        check("select_missing_blueprint_rejected", !te.selectRecipe("ass.plateiron"));
        te.setItem(1, com.hbm.items.machine.ItemBlueprints.make("wrong.pool"));
        check("select_wrong_blueprint_rejected", !te.selectRecipe("ass.plateiron"));
        var counterfeit = new ItemStack(Items.STONE); counterfeit.getOrCreateTag().putString("pool", "alt.plates");
        te.setItem(1, counterfeit);
        check("select_counterfeit_blueprint_rejected", !te.selectRecipe("ass.plateiron"));
        te.setItem(1, com.hbm.items.machine.ItemBlueprints.make("alt.plates"));
        check("select_matching_blueprint", te.selectRecipe("ass.plateiron") && te.hasBlueprint());
        var copy = new TileEntityMachineAssemblyMachine(te.getBlockPos(), te.getBlockState());
        copy.load(te.saveWithoutMetadata());
        check("selection_nbt", copy.selectedRecipe.equals("ass.plateiron") && copy.hasBlueprint());
        var buffer = Unpooled.buffer();
        try { te.serialize(buffer); copy.deserialize(buffer); }
        finally { buffer.release(); }
        check("selection_network_snapshot", copy.selectedRecipe.equals("ass.plateiron"));
        te.setItem(1, ItemStack.EMPTY); te.tick();
        check("removed_blueprint_blocks_selection", !te.hasBlueprint() && te.getStatusKey().endsWith("blueprint"));
        player.containerMenu = new ContainerMachineAssemblyMachine(4, player.getInventory(), te);
        check("control_open_menu", te.hasPermission(player));
        player.setPos(CLICK.getX() + 100, CLICK.getY(), CLICK.getZ());
        check("control_remote_rejected", !te.hasPermission(player));
        player.setPos(CLICK.getX(), CLICK.getY(), CLICK.getZ());
        player.containerMenu = player.inventoryMenu;
        check("control_closed_menu_rejected", !te.hasPermission(player));
        var other = new TileEntityMachineAssemblyMachine(te.getBlockPos(), te.getBlockState());
        player.containerMenu = new ContainerMachineAssemblyMachine(5, player.getInventory(), other);
        check("control_other_machine_rejected", !te.hasPermission(player));
        player.containerMenu = new ContainerMachineAssemblyMachine(6, player.getInventory(), te);
        var control = new CompoundTag(); control.putString("recipe", "ass.capacitorspark");
        control.putLong("power", 999_999); long before = te.getPower();
        te.inputTank.setType(Fluids.WATER.get()); te.inputTank.setFill(1000);
        te.outputTank.setType(Fluids.WATER.get()); te.outputTank.setFill(500);
        te.receiveControl(control);
        check("control_recipe_only", te.selectedRecipe.equals("ass.capacitorspark") && te.getPower() == before);
        check("selection_resets_incompatible_input", te.inputTank.getFill() == 0
                && te.inputTank.getTankType() == Fluids.PERFLUOROMETHYL_COLD.get() && te.inputTank.getCapacity() >= 8000);
        check("selection_preserves_output", te.outputTank.getFill() == 500 && te.outputTank.getTankType() == Fluids.WATER.get());
        te.drain(500, IFluidHandler.FluidAction.EXECUTE); te.tick();
        check("selection_sets_empty_output", te.outputTank.getTankType() == Fluids.PERFLUOROMETHYL.get()
                && te.outputTank.getCapacity() >= 8000);
        te.inputTank.setType(Fluids.NONE.get()); te.tick();
        check("selected_recipe_restores_empty_input_type", te.inputTank.getTankType() == Fluids.PERFLUOROMETHYL_COLD.get());
        te.inputTank.setFill(1000); te.outputTank.setFill(7000);
        te.selectRecipe("ass.platemixed");
        check("selection_clears_unused_input", te.inputTank.getFill() == 0 && te.inputTank.getTankType() == Fluids.NONE.get());
        check("selection_never_truncates_output", te.outputTank.getFill() == 7000 && te.outputTank.getCapacity() >= 7000);
        control = new CompoundTag(); control.putInt("recipe", 5); te.receiveControl(control);
        check("control_wrong_type_ignored", te.selectedRecipe.equals("ass.platemixed"));
        control.putString("recipe", "ass.invalid"); te.receiveControl(control);
        check("control_unknown_ignored", te.selectedRecipe.equals("ass.platemixed"));
        control.putString("recipe", ""); te.receiveControl(control);
        check("selection_clear", te.getRecipe() == null);
        String json = catalog.serializeCatalog();
        var names = catalog.recipeOrderedList.stream().map(com.hbm.inventory.recipes.loader.GenericRecipe::getInternalName).toList();
        var otherPools = new java.util.HashMap<String, java.util.List<String>>();
        com.hbm.inventory.recipes.loader.GenericRecipes.blueprintPools.forEach((pool, ids) -> {
            var idsOther = ids.stream().filter(id -> !id.startsWith("ass.")).toList();
            if (!idsOther.isEmpty()) otherPools.put(pool, idsOther);
        });
        catalog.readRecipeStream(new java.io.StringReader(json));
        check("catalog_wire_roundtrip", names.equals(catalog.recipeOrderedList.stream()
                .map(com.hbm.inventory.recipes.loader.GenericRecipe::getInternalName).toList()));
        catalog.readRecipeStream(new java.io.StringReader("{broken}"));
        check("catalog_bad_snapshot_atomic", names.equals(catalog.recipeOrderedList.stream()
                .map(com.hbm.inventory.recipes.loader.GenericRecipe::getInternalName).toList()));
        var bad = new com.hbm.inventory.recipes.loader.GenericRecipe("ass.bad").setup(1, 1)
                .inputItems(new com.hbm.inventory.recipes.common.ComparableStack(Items.STONE))
                .outputItems(new ItemStack(Items.IRON_INGOT));
        bad.inputItem = new com.hbm.inventory.recipes.common.AStack[13];
        java.util.Arrays.fill(bad.inputItem, new com.hbm.inventory.recipes.common.ComparableStack(Items.STONE));
        var text = new java.io.StringWriter();
        try (var writer = new com.google.gson.stream.JsonWriter(text)) {
            writer.beginObject().name("recipes").beginArray().beginObject(); catalog.writeRecipe(bad, writer);
            writer.endObject().endArray().endObject();
        } catch (java.io.IOException ex) { throw new IllegalStateException(ex); }
        catalog.readRecipeStream(new java.io.StringReader(text.toString()));
        check("catalog_oversized_recipe_atomic", catalog.recipeOrderedList.size() == names.size() && !catalog.recipeNameMap.containsKey("ass.bad"));
        check("catalog_snapshot_preserves_other_pools", otherPools.entrySet().stream().allMatch(entry -> {
            var pool = com.hbm.inventory.recipes.loader.GenericRecipes.blueprintPools.get(entry.getKey());
            return pool != null && pool.stream().filter(id -> !id.startsWith("ass.")).toList().equals(entry.getValue());
        }));
        var encoded = new net.minecraft.network.FriendlyByteBuf(Unpooled.buffer());
        var encodedCopy = new net.minecraft.network.FriendlyByteBuf(Unpooled.buffer());
        try {
            new com.hbm.network.client.AssemblyMachineCatalogPacket(json).encode(encoded);
            var decoded = new com.hbm.network.client.AssemblyMachineCatalogPacket(); decoded.decode(encoded); decoded.encode(encodedCopy);
            check("catalog_packet_codec", encodedCopy.readUtf(1_048_576).equals(json));
        } finally { encoded.release(); encodedCopy.release(); }
        te.selectRecipe("ass.assembler");
        te.tick();
        check("recipe_selected_missing_inputs", te.getRecipe() != null && te.getStatusKey().endsWith("no_input"));
    }

    private TileEntityMachineAssemblyMachine productionMachine(String id) {
        var te = new TileEntityMachineAssemblyMachine(live.getBlockPos(), live.getBlockState());
        te.setLevel(level);
        var recipe = AssemblyMachineRecipes.INSTANCE.recipeNameMap.get(id);
        if (recipe.isPooled()) te.setItem(1, com.hbm.items.machine.ItemBlueprints.make(recipe.getPools()[0]));
        if (!te.selectRecipe(id)) throw new IllegalStateException("Не выбран тестовый рецепт " + id);
        if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++) {
            var stacks = recipe.inputItem[i].extractForNEI();
            if (stacks.isEmpty()) throw new IllegalStateException("Пустой ингредиент " + id);
            ItemStack stack = stacks.get(0).copy(); stack.setCount(recipe.inputItem[i].getStackSize());
            te.setItem(4 + i, stack);
        }
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0) {
            te.inputTank.setType(recipe.inputFluid[0].type); te.inputTank.withPressure(recipe.inputFluid[0].pressure);
            te.inputTank.setFill(recipe.inputFluid[0].fill);
        }
        te.tick(); // Настройка буфера без энергии не оплачивает прогресс.
        te.setPower(te.getMaxPower());
        return te;
    }
    /** Реальные рецепты каталога исполняются, а не только сравниваются с JSON-манифестом. */
    private void superComputerSimulationTests() {
        var recipes = com.hbm.inventory.recipes.SuperComputerRecipes.INSTANCE;
        for (String id : java.util.List.of("com.particlecalc_water", "com.particlecalc_pfm",
                "com.particlecalc_helium", "com.flightcalc_water", "com.flightcalc_pfm", "com.flightcalc_helium",
                "com.processflight_water", "com.processflight_pfm", "com.processflight_helium",
                "com.processorbit_water", "com.processorbit_pfm", "com.processorbit_helium")) {
            var recipe = recipes.recipeNameMap.get(id);
            check(id + "_registered", recipe != null);
            if (recipe == null) continue;
            var machine = new com.hbm.tileentity.machine.TileEntityMachineSuperComputer(
                    net.minecraft.core.BlockPos.ZERO, ModBlocks.MACHINE_SUPERCOMPUTER.get().defaultBlockState());
            machine.setLevel(level);
            check(id + "_selection", machine.selectRecipe(id));
            machine.tick();
            var feed = recipe.inputFluid[0];
            machine.inputTanks[0].setFill(feed.fill);
            String operation = id.substring(0, id.indexOf('_'));
            var input = switch (operation) {
                case "com.processflight" -> ModItems.DRIVE_DISK_FLIGHTDATA.get();
                case "com.processorbit" -> ModItems.DRIVE_DISK_ORBITDATA.get();
                default -> ModItems.DRIVE_FLASH_EMPTY.get();
            };
            var broken = input == ModItems.DRIVE_FLASH_EMPTY.get()
                    ? ModItems.DRIVE_FLASH_BROKEN.get() : ModItems.DRIVE_DISK_BROKEN.get();
            machine.inventory.setStackInSlot(2, new ItemStack(input));
            machine.setPower(20_000);
            machine.progress = recipe.duration - 1;
            machine.tick();

            var output = machine.inventory.getStackInSlot(5);
            var expected = switch (operation) {
                case "com.processorbit" -> ModItems.DRIVE_DISK_ORBITDATA_PROCESSED.get();
                case "com.processflight" -> ModItems.DRIVE_DISK_FLIGHTDATA_PROCESSED.get();
                case "com.particlecalc" -> ModItems.DRIVE_FLASH_PARTICLESIM.get();
                default -> ModItems.DRIVE_FLASH_FLIGHTSIM.get();
            };
            check(id + "_result", output.getCount() == 1
                    && (output.is(expected) || output.is(broken)));
            check(id + "_consumption", machine.inventory.getStackInSlot(2).isEmpty()
                    && machine.inputTanks[0].getFill() == 0 && machine.getPower() == 10_000);
            var spent = recipe.outputFluid;
            check(id + "_coolant_output", spent == null || spent.length == 0
                    ? machine.outputTanks[0].getFill() == 0
                    : machine.outputTanks[0].getTankType() == spent[0].type
                    && machine.outputTanks[0].getFill() == 16_000);
        }
    }

    private void superComputerCopyTests() {
        var recipes = com.hbm.inventory.recipes.SuperComputerRecipes.INSTANCE;
        for (String id : java.util.List.of("com.copyflightcalc", "com.copyparticlecalc", "com.copyfligthdata")) {
            var recipe = recipes.recipeNameMap.get(id);
            check(id + "_registered", recipe != null);
            if (recipe == null) continue;
            boolean copyingDisk = id.equals("com.copyfligthdata");
            var expected = switch (id) {
                case "com.copyfligthdata" -> ModItems.DRIVE_DISK_FLIGHTDATA_PROCESSED.get();
                case "com.copyflightcalc" -> ModItems.DRIVE_FLASH_FLIGHTSIM.get();
                default -> ModItems.DRIVE_FLASH_PARTICLESIM.get();
            };
            var blank = copyingDisk ? ModItems.DRIVE_DISK_EMPTY.get() : ModItems.DRIVE_FLASH_EMPTY.get();
            var broken = copyingDisk ? ModItems.DRIVE_DISK_BROKEN.get() : ModItems.DRIVE_FLASH_BROKEN.get();
            var machine = new com.hbm.tileentity.machine.TileEntityMachineSuperComputer(
                    net.minecraft.core.BlockPos.ZERO, ModBlocks.MACHINE_SUPERCOMPUTER.get().defaultBlockState());
            machine.setLevel(level);
            check(id + "_selection", machine.selectRecipe(id));
            machine.setPower(20_000);
            machine.progress = recipe.duration - 1;
            machine.inventory.setStackInSlot(2, new ItemStack(expected));
            machine.tick();
            check(id + "_no_blank", machine.getPower() == 20_000
                    && machine.inventory.getStackInSlot(2).is(expected)
                    && machine.inventory.getStackInSlot(5).isEmpty());

            machine.inventory.setStackInSlot(3, new ItemStack(blank));
            machine.tick();
            var output = machine.inventory.getStackInSlot(5);
            check(id + "_result", output.getCount() == 2
                    && (output.is(expected) || output.is(broken)));
            check(id + "_consumption", machine.inventory.getStackInSlot(2).isEmpty()
                    && machine.inventory.getStackInSlot(3).isEmpty() && machine.getPower() == 10_000);
        }
    }

    private void satelliteRecipeTypes() {
        var items = java.util.Map.of(
                ModItems.SAT_SCIENCE.get(), com.hbm.saveddata.satellites.SatelliteScience.class,
                ModItems.SAT_RAY_SCAN.get(), com.hbm.saveddata.satellites.SatelliteRayScan.class,
                ModItems.SAT_DETECTOR.get(), com.hbm.saveddata.satellites.SatelliteDetector.class,
                ModItems.SAT_MAPPER.get(), com.hbm.saveddata.satellites.SatelliteMapper.class,
                ModItems.SAT_SCANNER.get(), com.hbm.saveddata.satellites.SatelliteScanner.class,
                ModItems.SAT_RADAR.get(), com.hbm.saveddata.satellites.SatelliteRadar.class,
                ModItems.SAT_MINER.get(), com.hbm.saveddata.satellites.SatelliteMiner.class,
                ModItems.SAT_LUNAR_MINER.get(), com.hbm.saveddata.satellites.SatelliteLunarMiner.class,
                ModItems.SAT_RESONATOR.get(), com.hbm.saveddata.satellites.SatelliteResonator.class,
                ModItems.SAT_FOEQ.get(), com.hbm.saveddata.satellites.SatelliteRelay.class);
        items.forEach((item, type) -> {
            int id = com.hbm.saveddata.satellites.Satellite.getIDFromItem(item);
            var satellite = id < 0 ? null : com.hbm.saveddata.satellites.Satellite.create(id);
            check("satellite_type_" + item.getDescriptionId(), satellite != null && satellite.getClass() == type);
        });
    }

    private void satLinkFlightDataTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        var pos = new net.minecraft.core.BlockPos(0, level.getMaxBuildHeight() - 1, 0);
        var station = new com.hbm.tileentity.machine.TileEntityMachineSatLink(
                pos, ModBlocks.MACHINE_SATLINK.get().defaultBlockState());
        station.setLevel(level);
        station.freq = frequency;
        var blank = new ItemStack(ModItems.DRIVE_DISK_EMPTY.get());
        check("satlink_rejects_unassigned_frequency", station.recordFlightData(blank).isEmpty());

        try {
            data.sats.put(frequency, new com.hbm.saveddata.satellites.SatelliteMapper());
            check("satlink_rejects_non_science_satellite", station.recordFlightData(blank).isEmpty());
            data.sats.put(frequency, new com.hbm.saveddata.satellites.SatelliteScience());
            check("satlink_records_flight_data", station.recordFlightData(blank).is(ModItems.DRIVE_DISK_FLIGHTDATA.get()));
            check("satlink_respects_cooldown", station.recordFlightData(blank).isEmpty());
        } finally {
            data.sats.remove(frequency);
        }
    }

    private void scienceSensorTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        var relay = new ItemStack(ModItems.SAT_SCIENCE_SENSOR.get());
        var blank = new ItemStack(ModItems.DRIVE_DISK_EMPTY.get());
        try {
            check("science_sensor_requires_existing_laboratory",
                    !com.hbm.saveddata.satellites.Satellite.deliverPayload(level, relay, frequency, 0, 0, 0));
            var science = new com.hbm.saveddata.satellites.SatelliteScience();
            data.sats.put(frequency, science);
            check("science_sensor_docks_to_laboratory",
                    com.hbm.saveddata.satellites.Satellite.deliverPayload(level, relay, frequency, 0, 0, 0));
            check("science_sensor_keeps_existing_satellite", data.getSatFromFreq(frequency) == science);

            var tag = new net.minecraft.nbt.CompoundTag();
            science.writeToNBT(tag);
            check("science_sensor_count_is_persistent", tag.getInt("sensorCount") == 1);
            tag.putLong("sensorUpdatedAt", level.getGameTime() - 100L * 60 * 60 * 20);
            tag.putLong("nextFlightDataTick", level.getGameTime() + 100);
            science.readFromNBT(tag);
            check("science_sensor_records_orbital_data", science.recordFlightData(level, blank)
                    .is(ModItems.DRIVE_DISK_ORBITDATA.get()));
            check("science_sensor_consumes_one_survey", science.recordFlightData(level, blank).isEmpty());
        } finally {
            data.sats.remove(frequency);
        }
    }

    private void orbitalAssemblyTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        var pos = new net.minecraft.core.BlockPos(0, level.getMaxBuildHeight() - 1, 0);
        var station = new com.hbm.tileentity.machine.TileEntityMachineSatLink(
                pos, ModBlocks.MACHINE_SATLINK.get().defaultBlockState());
        station.setLevel(level);
        station.freq = frequency;
        var science = new com.hbm.saveddata.satellites.SatelliteScience();
        data.sats.put(frequency, science);
        try {
            check("orbital_assembler_accepts_module", com.hbm.saveddata.satellites.Satellite.deliverPayload(
                    level, new ItemStack(ModItems.SAT_SCIENCE_ASSEMBLER.get()), frequency, 0, 0, 0));
            check("orbital_assembler_accepts_crystal_kit", com.hbm.saveddata.satellites.Satellite.deliverPayload(
                    level, new ItemStack(ModItems.ORBITAL_CRYSTAL_CIRCUIT.get()), frequency, 0, 0, 0));
            check("orbital_assembler_requires_work_time", station.takeOrbitalAssembly().isEmpty());
            var tag = new net.minecraft.nbt.CompoundTag();
            science.writeToNBT(tag);
            check("orbital_assembler_persists_pending_order", tag.getInt("pendingOrders") == 1);
            tag.putLong("assemblyUpdatedAt", level.getGameTime() - 3L * 60 * 20);
            var reloaded = new com.hbm.saveddata.satellites.SatelliteScience();
            reloaded.readFromNBT(tag);
            data.sats.put(frequency, reloaded);
            check("orbital_assembler_returns_crystal_circuit", station.takeOrbitalAssembly().is(ModItems.CIRCUIT_CRYSTAL.get()));
            check("orbital_assembler_returns_result_once", station.takeOrbitalAssembly().isEmpty());
        } finally {
            data.sats.remove(frequency);
        }
    }

    private void orbitalMissilePlatformTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        var ammunition = new ItemStack(ModItems.SAT_ASAT_AMMO.get());
        var platformPayload = new ItemStack(ModItems.SAT_ASAT.get());
        try {
            check("asat_ammo_requires_existing_platform", !com.hbm.saveddata.satellites.Satellite.deliverPayload(
                    level, ammunition, frequency, 0, 0, 0));
            check("asat_platform_is_registered", com.hbm.saveddata.satellites.Satellite.deliverPayload(
                    level, platformPayload, frequency, 0, 0, 0));
            var platform = data.getSatFromFreq(frequency);
            if (platform == null) return;
            platform.onCommand(level, "fire", "missing-test-target");
            check("asat_without_ammunition", platform.tx.equals("NO AMMO"));
            check("asat_loads_two_missiles", com.hbm.saveddata.satellites.Satellite.deliverPayload(
                    level, ammunition, frequency, 0, 0, 0));
            platform.onCommand(level, "getmissilecount");
            check("asat_reports_ammunition", platform.tx.equals("2"));
            check("asat_accepts_second_payload", com.hbm.saveddata.satellites.Satellite.deliverPayload(
                    level, ammunition, frequency, 0, 0, 0));
            check("asat_rejects_ammunition_when_full", !com.hbm.saveddata.satellites.Satellite.deliverPayload(
                    level, ammunition, frequency, 0, 0, 0));
            var saved = new net.minecraft.nbt.CompoundTag();
            platform.writeToNBT(saved);
            platform = new com.hbm.saveddata.satellites.SatelliteASAT();
            platform.readFromNBT(saved);
            platform.onCommand(level, "fire", "missing-test-target");
            check("asat_reports_missed_target", platform.tx.equals("TARGET MISSED"));
            platform.onCommand(level, "getmissilecount");
            check("asat_restores_ammo_and_consumes_one_on_miss", platform.tx.equals("3"));
        } finally {
            data.sats.remove(frequency);
        }
    }

    private void orbitalDeathRayTests() {
        int satelliteId = com.hbm.saveddata.satellites.Satellite.getIDFromItem(ModItems.SAT_DEATH_RAY.get());
        check("death_ray_satellite_registered", satelliteId >= 0);
        if (satelliteId < 0) return;
        var satellite = com.hbm.saveddata.satellites.Satellite.create(satelliteId);
        BlockPos spawn = level.getSharedSpawnPos();
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, spawn.getX(), spawn.getZ());
        var bounds = new AABB(new BlockPos(spawn.getX(), y, spawn.getZ())).inflate(1);
        var previous = level.getEntitiesOfClass(com.hbm.entity.logic.EntityDeathBlast.class, bounds);
        try {
            satellite.onCommand(level, "settarget", Integer.toString(spawn.getX()), Integer.toString(spawn.getZ()));
            satellite.onCommand(level, "canfire");
            check("death_ray_initially_ready", satellite.tx.equals("TRUE"));
            satellite.onCommand(level, "fire");
            check("death_ray_spawns_blast", level.getEntitiesOfClass(com.hbm.entity.logic.EntityDeathBlast.class, bounds).size()
                    == previous.size() + 1);
            var tag = new net.minecraft.nbt.CompoundTag();
            satellite.writeToNBT(tag);
            check("death_ray_uses_five_minute_cooldown", tag.getLong("readyAt") == level.getGameTime() + 6_000);
            satellite = com.hbm.saveddata.satellites.Satellite.create(satelliteId);
            satellite.readFromNBT(tag);
            satellite.onCommand(level, "canfire");
            check("death_ray_restores_cooldown", satellite.tx.equals("FALSE"));
            satellite.onCommand(level, "fire");
            check("death_ray_rejects_repeated_fire", level.getEntitiesOfClass(com.hbm.entity.logic.EntityDeathBlast.class, bounds).size()
                    == previous.size() + 1);
        } finally {
            level.getEntitiesOfClass(com.hbm.entity.logic.EntityDeathBlast.class, bounds).stream()
                    .filter(entity -> !previous.contains(entity))
                    .forEach(net.minecraft.world.entity.Entity::discard);
        }
    }

    private void soyuzFlightTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        BlockPos launch = level.getSharedSpawnPos().above(20);
        var bounds = new AABB(launch).inflate(4);
        var science = new ItemStack(ModItems.SAT_SCIENCE.get());
        var type = com.hbm.entity.missile.EntityRocketSoyuz.class;
        check("soyuz_rejects_non_orbital_payload", !com.hbm.entity.missile.EntityRocketSoyuz.launch(
                level, launch, new ItemStack(net.minecraft.world.item.Items.STONE), frequency));
        check("soyuz_launches_science_payload",
                com.hbm.entity.missile.EntityRocketSoyuz.launch(level, launch, science, frequency));
        var rockets = level.getEntitiesOfClass(type, bounds);
        check("soyuz_spawns_flight_entity", rockets.size() == 1);
        if (rockets.size() != 1) return;
        var rocket = rockets.get(0);
        try {
            rocket.tick();
            check("soyuz_ascends_before_deploying", rocket.getY() > launch.getY() && !data.isFreqTaken(frequency));
            var tag = rocket.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            rocket.discard();
            rocket = new com.hbm.entity.missile.EntityRocketSoyuz(com.hbm.entity.ModEntities.SOYUZ_ROCKET.get(), level);
            rocket.load(tag);
            rocket.setPos(rocket.getX(), com.hbm.entity.missile.EntityRocketSoyuz.ORBIT_ALTITUDE + 1, rocket.getZ());
            rocket.tick();
            check("soyuz_delivers_persisted_payload", data.getSatFromFreq(frequency)
                    instanceof com.hbm.saveddata.satellites.SatelliteScience);
            check("soyuz_removes_completed_flight", rocket.isRemoved());
        } finally {
            rocket.discard();
            data.sats.remove(frequency);
        }
    }

    private void soyuzPadTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        BlockPos core = level.getSharedSpawnPos().above(24);
        var block = (com.hbm.blocks.machine.LaunchPadSoyuz) ModBlocks.LAUNCH_PAD_SOYUZ.get();
        var state = block.getCoreState(net.minecraft.core.Direction.SOUTH);
        var pad = new com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz(core, state);
        pad.setLevel(level);
        var fuel = com.hbm.inventory.fluid.Fluids.KEROSENE_REFORM.get();
        var oxygen = com.hbm.inventory.fluid.Fluids.OXYGEN.get();
        var direction = net.minecraft.core.Direction.SOUTH;
        var footprint = block.getFilledPositions(core, direction);
        check("soyuz_pad_ports_are_in_structure", footprint.containsAll(block.getPortPositions(core, direction)));
        check("soyuz_pad_ports_face_open_cells", block.getPortConnections(core, direction).stream()
                .noneMatch(port -> footprint.contains(port.pos())));
        BlockPos placement = new BlockPos(core.getX() + 96, level.getMaxBuildHeight() - 55, core.getZ());
        block.getFilledPositions(placement, direction).stream()
                .map(net.minecraft.world.level.ChunkPos::new).distinct()
                .forEach(chunk -> level.getChunk(chunk.x, chunk.z));
        level.setBlock(placement, state, 3);
        try {
            boolean placed = block.placeMultiblock(level, placement, direction);
            check("soyuz_pad_full_structure_can_be_placed", placed);
            check("soyuz_pad_full_structure_has_block_entity",
                    placed && level.getBlockEntity(placement) instanceof com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz);
            check("soyuz_pad_all_proxies_resolve_to_core", placed && block.getFilledPositions(placement, direction).stream()
                    .allMatch(part -> placement.equals(block.findCore(level, part))));
        } finally {
            level.removeBlock(placement, false);
        }
        check("soyuz_pad_demolition_removes_structure", block.getFilledPositions(placement, direction).stream()
                .noneMatch(part -> level.getBlockState(part).is(block)));
        check("soyuz_pad_loads_rocket", pad.loadItem(new ItemStack(ModItems.MISSILE_SOYUZ_ORIG.get())));
        check("soyuz_pad_loads_payload", pad.loadItem(new ItemStack(ModItems.SAT_SCIENCE.get())));
        pad.setFrequency(frequency);
        pad.setPower(10_000);
        check("soyuz_pad_rejects_launch_without_fuel", !pad.requestLaunch());
        pad.transferFluid(fuel, 0, 100_000);
        pad.transferFluid(oxygen, 0, 100_000);
        check("soyuz_pad_accepts_fueled_launch", pad.requestLaunch());

        var tag = pad.saveWithoutMetadata();
        tag.putInt("countdown", 1);
        pad = new com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz(core, state);
        pad.setLevel(level);
        pad.load(tag);
        var bounds = new AABB(pad.launchPosition()).inflate(4);
        var flightType = com.hbm.entity.missile.EntityRocketSoyuz.class;
        var previous = level.getEntitiesOfClass(flightType, bounds);
        try {
            pad.tick();
            var flights = level.getEntitiesOfClass(flightType, bounds).stream().filter(e -> !previous.contains(e)).toList();
            check("soyuz_pad_starts_saved_countdown", flights.size() == 1);
            check("soyuz_pad_consumes_fuel_and_energy", pad.getDemand(fuel, 0) == 128_000
                    && pad.getDemand(oxygen, 0) == 128_000 && pad.getPower() == 0);
            check("soyuz_pad_consumes_rocket_and_cargo", pad.unload().isEmpty());
            if (flights.size() == 1) {
                var flight = flights.get(0);
                flight.setPos(flight.getX(), com.hbm.entity.missile.EntityRocketSoyuz.ORBIT_ALTITUDE + 1, flight.getZ());
                flight.tick();
                check("soyuz_pad_launch_reaches_selected_frequency", data.getSatFromFreq(frequency)
                        instanceof com.hbm.saveddata.satellites.SatelliteScience);
            }
        } finally {
            level.getEntitiesOfClass(flightType, bounds).stream()
                    .filter(entity -> !previous.contains(entity)).forEach(net.minecraft.world.entity.Entity::discard);
            data.sats.remove(frequency);
        }
    }

    private void soyuzOrbitalModuleTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        BlockPos core = level.getSharedSpawnPos().above(24);
        var block = (com.hbm.blocks.machine.LaunchPadSoyuz) ModBlocks.LAUNCH_PAD_SOYUZ.get();
        var state = block.getCoreState(net.minecraft.core.Direction.SOUTH);
        var pad = new com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz(core, state);
        pad.setLevel(level);
        var fuel = com.hbm.inventory.fluid.Fluids.KEROSENE_REFORM.get();
        var oxygen = com.hbm.inventory.fluid.Fluids.OXYGEN.get();
        var lunarCargo = new ItemStack(ModItems.SAT_LUNAR_MINER.get());
        var module = new ItemStack(ModItems.MISSILE_SOYUZ_LANDER.get());
        check("soyuz_deep_orbit_loads_rocket", pad.loadItem(new ItemStack(ModItems.MISSILE_SOYUZ_ORIG.get())));
        check("soyuz_deep_orbit_loads_lunar_cargo", pad.loadItem(lunarCargo));
        pad.setFrequency(frequency);
        pad.setPower(10_000);
        pad.transferFluid(fuel, 0, 100_000);
        pad.transferFluid(oxygen, 0, 100_000);
        check("soyuz_deep_orbit_requires_module", !pad.requestLaunch());
        check("soyuz_deep_orbit_flight_rejects_missing_module", !com.hbm.entity.missile.EntityRocketSoyuz.launch(
                level, pad.launchPosition(), lunarCargo, frequency));
        check("soyuz_deep_orbit_accepts_module", pad.loadItem(module));
        check("soyuz_deep_orbit_starts_countdown", pad.requestLaunch());

        var tag = pad.saveWithoutMetadata();
        tag.putInt("countdown", 1);
        pad = new com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz(core, state);
        pad.setLevel(level);
        pad.load(tag);
        var bounds = new AABB(pad.launchPosition()).inflate(4);
        var type = com.hbm.entity.missile.EntityRocketSoyuz.class;
        var previous = level.getEntitiesOfClass(type, bounds);
        try {
            pad.tick();
            var flights = level.getEntitiesOfClass(type, bounds).stream().filter(e -> !previous.contains(e)).toList();
            check("soyuz_deep_orbit_restores_module_on_reload", flights.size() == 1);
            check("soyuz_deep_orbit_consumes_module", pad.unload().isEmpty());
            if (flights.size() == 1) {
                var flight = flights.get(0);
                flight.setPos(flight.getX(), com.hbm.entity.missile.EntityRocketSoyuz.ORBIT_ALTITUDE + 1, flight.getZ());
                flight.tick();
                check("soyuz_deep_orbit_delivers_lunar_miner", data.getSatFromFreq(frequency)
                        instanceof com.hbm.saveddata.satellites.SatelliteLunarMiner);
            }
        } finally {
            level.getEntitiesOfClass(type, bounds).stream()
                    .filter(entity -> !previous.contains(entity)).forEach(net.minecraft.world.entity.Entity::discard);
            data.sats.remove(frequency);
        }
    }

    private void lambdaPadTests() {
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        BlockPos core = level.getSharedSpawnPos().above(24);
        var block = (com.hbm.blocks.machine.LaunchPadLambda) ModBlocks.LAUNCH_PAD_LAMBDA.get();
        var direction = net.minecraft.core.Direction.SOUTH;
        var state = block.getCoreState(direction);
        var pad = new com.hbm.tileentity.machine.TileEntityLaunchPadLambda(core, state);
        pad.setLevel(level);
        var footprint = block.getFilledPositions(core, direction);
        check("lambda_pad_ports_are_in_structure", footprint.containsAll(block.getPortPositions(core, direction)));
        check("lambda_pad_ports_face_open_cells", block.getPortConnections(core, direction).stream()
                .noneMatch(port -> footprint.contains(port.pos())));
        check("lambda_rejects_soyuz_rocket", !pad.loadItem(new ItemStack(ModItems.MISSILE_SOYUZ_ORIG.get())));
        check("lambda_rejects_deep_orbit_payload", !pad.loadItem(new ItemStack(ModItems.SAT_LUNAR_MINER.get())));
        check("lambda_loads_native_rocket", pad.loadItem(new ItemStack(ModItems.MISSILE_LAMBDA.get())));
        check("lambda_loads_payload", pad.loadItem(new ItemStack(ModItems.SAT_SCIENCE.get())));
        pad.setFrequency(frequency);
        pad.setPower(10_000);
        var fuel = com.hbm.inventory.fluid.Fluids.GASOLINE_LEADED.get();
        var oxidizer = com.hbm.inventory.fluid.Fluids.PEROXIDE.get();
        check("lambda_rejects_soyuz_fuel", pad.transferFluid(com.hbm.inventory.fluid.Fluids.KEROSENE_REFORM.get(),
                0, 24_000) == 24_000);
        pad.transferFluid(fuel, 0, 24_000);
        pad.transferFluid(oxidizer, 0, 24_000);
        check("lambda_requests_launch", pad.requestLaunch());

        var tag = pad.saveWithoutMetadata();
        check("lambda_has_original_countdown", tag.getInt("countdown") == 200);
        tag.putInt("countdown", 1);
        pad = new com.hbm.tileentity.machine.TileEntityLaunchPadLambda(core, state);
        pad.setLevel(level);
        pad.load(tag);
        var bounds = new AABB(pad.launchPosition()).inflate(4);
        var type = com.hbm.entity.missile.EntityRocketLambda.class;
        var previous = level.getEntitiesOfClass(type, bounds);
        try {
            pad.tick();
            var flights = level.getEntitiesOfClass(type, bounds).stream().filter(e -> !previous.contains(e)).toList();
            check("lambda_spawns_native_rocket", flights.size() == 1);
            check("lambda_consumes_fuel_and_power", pad.getDemand(fuel, 0) == 64_000
                    && pad.getDemand(oxidizer, 0) == 64_000 && pad.getPower() == 0);
            if (flights.size() == 1) {
                var flight = flights.get(0);
                flight.setPos(flight.getX(), com.hbm.entity.missile.EntityRocketSoyuz.ORBIT_ALTITUDE + 1, flight.getZ());
                flight.tick();
                check("lambda_delivers_payload", data.getSatFromFreq(frequency)
                        instanceof com.hbm.saveddata.satellites.SatelliteScience);
            }
        } finally {
            level.getEntitiesOfClass(type, bounds).stream()
                    .filter(entity -> !previous.contains(entity)).forEach(net.minecraft.world.entity.Entity::discard);
            data.sats.remove(frequency);
        }
    }

    private void sealControllerTests() {
        var controller = (com.hbm.blocks.machine.BlockSealController) ModBlocks.SEAL_CONTROLLER.get();
        var hatch = ModBlocks.SEAL_HATCH.get();
        var frame = ModBlocks.SEAL_FRAME.get();
        BlockPos center = level.getSharedSpawnPos().above(32);
        var owner = center.north();
        var corner = center.north().east();
        var cells = BlockPos.betweenClosedStream(center.north().west(), center.south().east()).map(BlockPos::immutable).toList();
        cells.stream().map(net.minecraft.world.level.ChunkPos::new).distinct().forEach(chunk -> level.getChunk(chunk.x, chunk.z));
        boolean areaClear = cells.stream().allMatch(level::isEmptyBlock);
        check("seal_test_fixture_is_clear", areaClear);
        if (!areaClear) return;
        try {
            var ownerState = controller.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,
                    net.minecraft.core.Direction.NORTH);
            level.setBlockAndUpdate(owner, ownerState);
            check("seal_rejects_incomplete_frame", !controller.explode(level, owner).wasSuccessful());
            for (BlockPos pos : cells) {
                if (!pos.equals(center) && !pos.equals(owner)) level.setBlockAndUpdate(pos, frame.defaultBlockState());
            }
            level.setBlockAndUpdate(center, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            check("seal_preserves_foreign_block", !controller.explode(level, owner).wasSuccessful()
                    && level.getBlockState(center).is(net.minecraft.world.level.block.Blocks.STONE));
            level.removeBlock(center, false);
            check("seal_closes_frame", controller.explode(level, owner).wasSuccessful() && level.getBlockState(center).is(hatch));
            var seal = (com.hbm.tileentity.machine.TileEntitySealHatch) level.getBlockEntity(center);
            check("seal_remembers_owner", seal != null && seal.belongsTo(owner));
            if (seal != null) {
                var copy = new com.hbm.tileentity.machine.TileEntitySealHatch(center, hatch.defaultBlockState());
                copy.load(seal.saveWithoutMetadata());
                check("seal_round_trips_owner", copy.belongsTo(owner));
            }
            check("seal_opens_frame", controller.explode(level, owner).wasSuccessful() && level.isEmptyBlock(center));
            check("seal_recloses", controller.explode(level, owner).wasSuccessful());
            level.removeBlock(corner, false);
            level.getBlockState(center).tick(level, center, level.random);
            check("seal_retracts_after_frame_damage", level.isEmptyBlock(center));
        } finally {
            cells.forEach(pos -> level.removeBlock(pos, false));
        }
    }

    private void verticalBlastDoorTests() {
        var block = (com.hbm.blocks.generic.BlockDoorGeneric) ModBlocks.VERTICAL_BLAST_DOOR.get();
        BlockPos core = level.getSharedSpawnPos().above(31);
        var direction = net.minecraft.core.Direction.SOUTH;
        var footprint = block.getFilledPositions(core, direction);
        if (!level.isEmptyBlock(core) || footprint.stream().anyMatch(pos -> !level.isEmptyBlock(pos))) {
            check("vertical_blast_door_fixture_is_clear", false);
            return;
        }
        level.setBlockAndUpdate(core, block.getCoreState(direction));
        try {
            check("vertical_blast_door_places_six_sections", block.placeMultiblock(level, core, direction)
                    && footprint.size() == 6);
            var door = (com.hbm.tileentity.TileEntityDoorGeneric) level.getBlockEntity(core);
            check("vertical_blast_door_uses_generic_logic", door != null
                    && door.getDoorType() == com.hbm.tileentity.DoorDecl.VERTICAL_BLAST_DOOR);
            if (door == null) return;
            check("vertical_blast_door_opens", door.tryToggle((net.minecraft.world.entity.player.Player) null));
            for (int i = 0; i < 100; i++) door.tick();
            check("vertical_blast_door_reaches_open_state", door.state == com.hbm.tileentity.TileEntityDoorGeneric.STATE_OPEN);
            check("vertical_blast_door_opens_five_cells", java.util.stream.IntStream.rangeClosed(1, 5)
                    .mapToObj(core::above).allMatch(pos -> level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()));
            check("vertical_blast_door_keeps_frame_collision", !level.getBlockState(core).getCollisionShape(level, core).isEmpty()
                    && !level.getBlockState(core.above(6)).getCollisionShape(level, core.above(6)).isEmpty());
            check("vertical_blast_door_closes", door.tryToggle((net.minecraft.world.entity.player.Player) null));
            for (int i = 0; i < 100; i++) door.tick();
            check("vertical_blast_door_restores_collision",
                    door.state == com.hbm.tileentity.TileEntityDoorGeneric.STATE_CLOSED
                    && !level.getBlockState(core.above(1)).getCollisionShape(level, core.above(1)).isEmpty());
        } finally {
            level.removeBlock(core, false);
        }
    }

    private void transitionSealTests() {
        var block = (com.hbm.blocks.generic.BlockDoorGeneric) ModBlocks.TRANSITION_SEAL.get();
        BlockPos core = level.getSharedSpawnPos().above(38);
        var direction = net.minecraft.core.Direction.NORTH;
        var footprint = block.getFilledPositions(core, direction);
        if (!level.isEmptyBlock(core) || footprint.stream().anyMatch(pos -> !level.isEmptyBlock(pos))) {
            check("transition_seal_fixture_is_clear", false);
            return;
        }
        level.setBlockAndUpdate(core, block.getCoreState(direction));
        try {
            check("transition_seal_places_original_footprint", block.placeMultiblock(level, core, direction)
                    && footprint.size() == 623);
            var door = (com.hbm.tileentity.TileEntityDoorGeneric) level.getBlockEntity(core);
            check("transition_seal_uses_original_duration", door != null && door.getDoorType().timeToOpen() == 480);
            if (door == null) return;
            check("transition_seal_begins_opening", door.tryToggle((net.minecraft.world.entity.player.Player) null));
            for (int i = 0; i < 480; i++) door.tick();
            int open = 0;
            for (BlockPos pos : footprint) {
                if (level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) open++;
            }
            check("transition_seal_opens_twenty_square", open == 400
                    && door.state == com.hbm.tileentity.TileEntityDoorGeneric.STATE_OPEN);
            check("transition_seal_keeps_core_collision", !level.getBlockState(core).getCollisionShape(level, core).isEmpty());
            check("transition_seal_begins_closing", door.tryToggle((net.minecraft.world.entity.player.Player) null));
            for (int i = 0; i < 480; i++) door.tick();
            check("transition_seal_restores_collision", door.state == com.hbm.tileentity.TileEntityDoorGeneric.STATE_CLOSED
                    && footprint.stream().allMatch(pos -> !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()));
        } finally {
            level.removeBlock(core, false);
        }
    }

    private void fleijaLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukeFleija) ModBlocks.NUKE_FLEIJA.get();
        BlockPos pos = level.getSharedSpawnPos().above(38);
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos)) {
            check("fleija_fixture_is_clear", false);
            return;
        }
        level.setBlockAndUpdate(pos, state);
        try {
            var tile = (com.hbm.tileentity.bomb.TileEntityNukeFleija) level.getBlockEntity(pos);
            check("fleija_creates_inventory", tile != null);
            if (tile == null) return;
            check("fleija_refuses_empty_inventory", block.explode(level, pos)
                    == com.hbm.interfaces.IBomb.BombReturnCode.ERROR_MISSING_COMPONENT && level.getBlockState(pos).is(block));
            for (int slot = 0; slot < 11; slot++) {
                var item = slot < 2 ? ModItems.FLEIJA_IGNITER.get()
                        : slot < 5 ? ModItems.FLEIJA_PROPELLANT.get() : ModItems.FLEIJA_CORE.get();
                tile.setItem(slot, new ItemStack(item));
            }
            check("fleija_accepts_original_loadout", tile.isReady());
            var reloaded = new com.hbm.tileentity.bomb.TileEntityNukeFleija(pos, state);
            reloaded.load(tile.saveWithoutMetadata());
            check("fleija_keeps_loadout_after_save", reloaded.isReady());
            tile.setItem(10, new ItemStack(ModItems.FLEIJA_IGNITER.get()));
            check("fleija_rejects_wrong_component", !tile.isReady());
            tile.clearContent();
        } finally {
            level.removeBlock(pos, false);
        }
    }

    private void soliniumLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukeSolinium) ModBlocks.NUKE_SOLINIUM.get();
        BlockPos pos = level.getSharedSpawnPos().above(38);
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos)) {
            check("solinium_fixture_is_clear", false);
            return;
        }
        level.setBlockAndUpdate(pos, state);
        try {
            var tile = (com.hbm.tileentity.bomb.TileEntityNukeSolinium) level.getBlockEntity(pos);
            check("solinium_creates_inventory", tile != null);
            if (tile == null) return;
            check("solinium_refuses_empty_inventory", block.explode(level, pos)
                    == com.hbm.interfaces.IBomb.BombReturnCode.ERROR_MISSING_COMPONENT && level.getBlockState(pos).is(block));
            for (int slot = 0; slot < 9; slot++) {
                var item = switch (slot) {
                    case 0, 3, 5, 8 -> ModItems.SOLINIUM_IGNITER.get();
                    case 4 -> ModItems.SOLINIUM_CORE.get();
                    default -> ModItems.SOLINIUM_PROPELLANT.get();
                };
                tile.setItem(slot, new ItemStack(item));
            }
            check("solinium_accepts_original_loadout", tile.isReady());
            var reloaded = new com.hbm.tileentity.bomb.TileEntityNukeSolinium(pos, state);
            reloaded.load(tile.saveWithoutMetadata());
            check("solinium_keeps_loadout_after_save", reloaded.isReady());
            tile.setItem(4, new ItemStack(ModItems.SOLINIUM_IGNITER.get()));
            check("solinium_rejects_wrong_component", !tile.isReady());
            tile.clearContent();
        } finally {
            level.removeBlock(pos, false);
        }
    }

    private void boyLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukeBoy) ModBlocks.NUKE_BOY.get();
        BlockPos pos = level.getSharedSpawnPos().above(38);
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos)) {
            check("boy_fixture_is_clear", false);
            return;
        }
        level.setBlockAndUpdate(pos, state);
        try {
            var tile = (com.hbm.tileentity.bomb.TileEntityNukeBoy) level.getBlockEntity(pos);
            check("boy_creates_inventory", tile != null);
            if (tile == null) return;
            check("boy_refuses_empty_inventory", block.explode(level, pos)
                    == com.hbm.interfaces.IBomb.BombReturnCode.ERROR_MISSING_COMPONENT && level.getBlockState(pos).is(block));
            for (int slot = 0; slot < 5; slot++) {
                var item = switch (slot) {
                    case 0 -> ModItems.BOY_SHIELDING.get();
                    case 1 -> ModItems.BOY_TARGET.get();
                    case 2 -> ModItems.BOY_BULLET.get();
                    case 3 -> ModItems.BOY_PROPELLANT.get();
                    default -> ModItems.BOY_IGNITER.get();
                };
                tile.setItem(slot, new ItemStack(item));
            }
            check("boy_accepts_original_loadout", tile.isReady());
            var reloaded = new com.hbm.tileentity.bomb.TileEntityNukeBoy(pos, state);
            reloaded.load(tile.saveWithoutMetadata());
            check("boy_keeps_loadout_after_save", reloaded.isReady());
            tile.setItem(4, new ItemStack(ModItems.BOY_TARGET.get()));
            check("boy_rejects_wrong_component", !tile.isReady());
            tile.clearContent();
        } finally {
            level.removeBlock(pos, false);
        }
    }

    private void thermoBombTests() {
        var cold = (com.hbm.blocks.bomb.BombThermo) ModBlocks.THERM_ENDO.get();
        var hot = (com.hbm.blocks.bomb.BombThermo) ModBlocks.THERM_EXO.get();
        BlockPos center = level.getSharedSpawnPos().above(108);
        BlockPos target = center.east(10);
        BlockPos power = center.below();
        if (!level.isEmptyBlock(center) || !level.isEmptyBlock(target) || !level.isEmptyBlock(power)) {
            check("thermo_fixture_is_clear", false);
            return;
        }

        try {
            level.setBlockAndUpdate(target, Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(center, cold.defaultBlockState());
            check("thermo_cold_detonates_once", cold.explode(level, center).wasSuccessful()
                    && level.isEmptyBlock(center) && !cold.explode(level, center).wasSuccessful());
            check("thermo_cold_converts_stone", level.getBlockState(target).is(Blocks.PACKED_ICE));

            level.setBlockAndUpdate(center, hot.defaultBlockState());
            level.setBlockAndUpdate(power, Blocks.REDSTONE_BLOCK.defaultBlockState());
            check("thermo_hot_responds_to_redstone", level.isEmptyBlock(center));
            check("thermo_hot_melts_packed_ice", level.getBlockState(target).is(Blocks.WATER));
        } finally {
            level.removeBlock(center, false);
            level.removeBlock(target, false);
            level.removeBlock(power, false);
        }
    }

    private void mikeLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukeMike) ModBlocks.NUKE_MIKE.get();
        BlockPos pos = level.getSharedSpawnPos().above(108);
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos)) {
            check("mike_fixture_is_clear", false);
            return;
        }

        for (boolean fullLoad : new boolean[]{false, true}) {
            level.setBlockAndUpdate(pos, state);
            try {
                var tile = (com.hbm.tileentity.bomb.TileEntityNukeMike) level.getBlockEntity(pos);
                check("mike_creates_inventory_" + fullLoad, tile != null);
                if (tile == null) return;
                check("mike_refuses_empty_inventory_" + fullLoad, !block.explode(level, pos).wasSuccessful());
                for (int slot = 0; slot < 4; slot++) {
                    tile.setItem(slot, new ItemStack(ModItems.EXPLOSIVE_LENSES.get()));
                }
                tile.setItem(4, new ItemStack(ModItems.MAN_CORE.get()));
                if (fullLoad) {
                    tile.setItem(5, new ItemStack(ModItems.MIKE_CORE.get()));
                    tile.setItem(6, new ItemStack(ModItems.MIKE_DEUT.get()));
                    tile.setItem(7, new ItemStack(ModItems.MIKE_COOLING_UNIT.get()));
                }

                var reloaded = new com.hbm.tileentity.bomb.TileEntityNukeMike(pos, state);
                reloaded.load(tile.saveWithoutMetadata());
                check("mike_preserves_loadout_" + fullLoad, reloaded.isReady() && reloaded.isFilled() == fullLoad);
                check("mike_detonates_" + fullLoad, block.explode(level, pos).wasSuccessful() && level.isEmptyBlock(pos));
                int radius = fullLoad ? com.hbm.config.BombConfig.MIKE_RADIUS : com.hbm.config.BombConfig.MAN_RADIUS;
                var effects = level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK5.class, new AABB(pos));
                check("mike_uses_loadout_radius_" + fullLoad,
                        effects.size() == 1 && effects.get(0).length == radius);
            } finally {
                var bounds = new AABB(pos);
                level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK5.class, bounds)
                        .forEach(net.minecraft.world.entity.Entity::discard);
                level.getEntitiesOfClass(com.hbm.entity.effect.EntityNukeTorex.class, bounds)
                        .forEach(net.minecraft.world.entity.Entity::discard);
                if (level.getBlockEntity(pos) instanceof com.hbm.tileentity.bomb.TileEntityNukeMike tile) {
                    tile.clearContent();
                }
                level.removeBlock(pos, false);
            }
        }
    }

    private void gadgetLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukeGadget) ModBlocks.NUKE_GADGET.get();
        BlockPos pos = level.getSharedSpawnPos().above(108);
        BlockPos power = pos.below();
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(power)) {
            check("gadget_fixture_is_clear", false);
            return;
        }

        level.setBlockAndUpdate(pos, state);
        try {
            var tile = (com.hbm.tileentity.bomb.TileEntityNukeGadget) level.getBlockEntity(pos);
            check("gadget_creates_inventory", tile != null);
            if (tile == null) return;
            check("gadget_refuses_empty_inventory", !block.explode(level, pos).wasSuccessful());
            tile.setItem(0, new ItemStack(ModItems.GADGET_WIREING.get()));
            for (int slot = 1; slot <= 4; slot++) {
                tile.setItem(slot, new ItemStack(ModItems.EARLY_EXPLOSIVE_LENSES.get()));
            }
            tile.setItem(5, new ItemStack(ModItems.MAN_CORE.get()));
            check("gadget_rejects_wrong_core", !tile.isReady());
            tile.setItem(5, new ItemStack(ModItems.GADGET_CORE.get()));

            var reloaded = new com.hbm.tileentity.bomb.TileEntityNukeGadget(pos, state);
            reloaded.load(tile.saveWithoutMetadata());
            check("gadget_preserves_loadout", reloaded.isReady());
            level.setBlockAndUpdate(power, Blocks.REDSTONE_BLOCK.defaultBlockState());
            check("gadget_redstone_consumes_block_and_parts", level.isEmptyBlock(pos) && tile.isEmpty());
            var effects = level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK5.class, new AABB(pos));
            check("gadget_uses_configured_radius",
                    effects.size() == 1 && effects.get(0).length == com.hbm.config.BombConfig.GADGET_RADIUS);
        } finally {
            var bounds = new AABB(pos);
            level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK5.class, bounds)
                    .forEach(net.minecraft.world.entity.Entity::discard);
            level.getEntitiesOfClass(com.hbm.entity.effect.EntityNukeTorex.class, bounds)
                    .forEach(net.minecraft.world.entity.Entity::discard);
            if (level.getBlockEntity(pos) instanceof com.hbm.tileentity.bomb.TileEntityNukeGadget tile) {
                tile.clearContent();
            }
            level.removeBlock(pos, false);
            level.removeBlock(power, false);
        }
    }

    private void tsarLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukeTsar) ModBlocks.NUKE_TSAR.get();
        BlockPos pos = level.getSharedSpawnPos().above(108);
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos)) {
            check("tsar_fixture_is_clear", false);
            return;
        }

        for (boolean fullLoad : new boolean[]{false, true}) {
            level.setBlockAndUpdate(pos, state);
            try {
                var tile = (com.hbm.tileentity.bomb.TileEntityNukeTsar) level.getBlockEntity(pos);
                check("tsar_creates_inventory_" + fullLoad, tile != null);
                if (tile == null) return;
                check("tsar_refuses_empty_inventory_" + fullLoad, !block.explode(level, pos).wasSuccessful());
                for (int slot = 0; slot < 4; slot++) {
                    tile.setItem(slot, new ItemStack(ModItems.EXPLOSIVE_LENSES.get()));
                }
                tile.setItem(4, new ItemStack(ModItems.MAN_CORE.get()));
                if (fullLoad) {
                    tile.setItem(5, new ItemStack(ModItems.TSAR_CORE.get()));
                }

                var reloaded = new com.hbm.tileentity.bomb.TileEntityNukeTsar(pos, state);
                reloaded.load(tile.saveWithoutMetadata());
                check("tsar_preserves_loadout_" + fullLoad, reloaded.isReady() && reloaded.isFilled() == fullLoad);
                check("tsar_detonates_" + fullLoad, block.explode(level, pos).wasSuccessful() && level.isEmptyBlock(pos));
                int radius = fullLoad ? com.hbm.config.BombConfig.TSAR_RADIUS : com.hbm.config.BombConfig.MAN_RADIUS;
                var effects = level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK5.class, new AABB(pos));
                check("tsar_uses_loadout_radius_" + fullLoad,
                        effects.size() == 1 && effects.get(0).length == radius);
            } finally {
                var bounds = new AABB(pos);
                level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK5.class, bounds)
                        .forEach(net.minecraft.world.entity.Entity::discard);
                level.getEntitiesOfClass(com.hbm.entity.effect.EntityNukeTorex.class, bounds)
                        .forEach(net.minecraft.world.entity.Entity::discard);
                if (level.getBlockEntity(pos) instanceof com.hbm.tileentity.bomb.TileEntityNukeTsar tile) {
                    tile.clearContent();
                }
                level.removeBlock(pos, false);
            }
        }
    }

    private void prototypeLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukePrototype) ModBlocks.NUKE_PROTOTYPE.get();
        BlockPos pos = level.getSharedSpawnPos().above(108);
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos)) {
            check("prototype_fixture_is_clear", false);
            return;
        }

        level.setBlockAndUpdate(pos, state);
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        ItemStack original = player.getItemInHand(hand);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
                net.minecraft.core.Direction.UP, pos, false);
        player.setItemInHand(hand, new ItemStack(ModItems.IGNITER.get()));
        try {
            var tile = (com.hbm.tileentity.bomb.TileEntityNukePrototype) level.getBlockEntity(pos);
            check("prototype_creates_inventory", tile != null);
            if (tile == null) return;
            block.use(state, level, pos, player, hand, hit);
            check("prototype_igniter_refuses_empty_inventory", level.getBlockState(pos).is(block));

            var cell = ModItems.CELL_SAS3.get();
            var uranium = ModItems.ROD_QUAD_URANIUM.get();
            var lead = ModItems.ROD_QUAD_LEAD.get();
            var neptunium = ModItems.ROD_QUAD_NP237.get();
            var loadout = java.util.List.of(cell, cell, uranium, uranium, lead, lead, neptunium, neptunium,
                    lead, lead, uranium, uranium, cell, cell);
            for (int slot = 0; slot < loadout.size(); slot++) {
                tile.setItem(slot, new ItemStack(loadout.get(slot)));
            }
            tile.setItem(6, new ItemStack(lead));
            check("prototype_rejects_misplaced_rod", !tile.isReady());
            tile.setItem(6, new ItemStack(neptunium));
            var reloaded = new com.hbm.tileentity.bomb.TileEntityNukePrototype(pos, state);
            reloaded.load(tile.saveWithoutMetadata());
            check("prototype_preserves_loadout", reloaded.isReady());
            block.use(state, level, pos, player, hand, hit);
            check("prototype_igniter_consumes_block_and_parts", level.isEmptyBlock(pos) && tile.isEmpty());
            var effects = level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK3.class, new AABB(pos));
            check("prototype_uses_configured_radius",
                    effects.size() == 1 && effects.get(0).destructionRange == com.hbm.config.BombConfig.PROTOTYPE_RADIUS);
        } finally {
            player.setItemInHand(hand, original);
            var bounds = new AABB(pos);
            level.getEntitiesOfClass(com.hbm.entity.logic.EntityNukeExplosionMK3.class, bounds)
                    .forEach(net.minecraft.world.entity.Entity::discard);
            level.getEntitiesOfClass(com.hbm.entity.effect.EntityCloudFleija.class, bounds)
                    .forEach(net.minecraft.world.entity.Entity::discard);
            if (level.getBlockEntity(pos) instanceof com.hbm.tileentity.bomb.TileEntityNukePrototype tile) {
                tile.clearContent();
            }
            level.removeBlock(pos, false);
        }
    }

    private void balefireLoadingTests() {
        var block = (com.hbm.blocks.bomb.BlockNukeFstbmb) ModBlocks.NUKE_FSTBMB.get();
        BlockPos pos = level.getSharedSpawnPos().above(108);
        var state = block.defaultBlockState();
        if (!level.isEmptyBlock(pos)) {
            check("balefire_fixture_is_clear", false);
            return;
        }

        level.setBlockAndUpdate(pos, state);
        try {
            var tile = (com.hbm.tileentity.bomb.TileEntityNukeFstbmb) level.getBlockEntity(pos);
            check("balefire_creates_inventory", tile != null);
            if (tile == null) return;
            check("balefire_refuses_empty_inventory", !tile.startCountdown(1) && !block.explode(level, pos).wasSuccessful());
            tile.setItem(0, new ItemStack(ModItems.EGG_BALEFIRE.get()));
            tile.setItem(1, new ItemStack(ModItems.BATTERY_SPARK.get()));
            check("balefire_rejects_out_of_range_timer", !tile.startCountdown(1000));
            check("balefire_accepts_spark_battery", tile.startCountdown(1));
            tile.removeItem(1, 1);
            tile.tickCountdown();
            check("balefire_cancels_when_battery_removed", !tile.isStarted() && level.getBlockState(pos).is(block));

            tile.setItem(1, new ItemStack(ModItems.BATTERY_TRIXITE.get()));
            check("balefire_accepts_trixite_battery", tile.startCountdown(1) && !tile.startCountdown(2));
            tile.tickCountdown();
            tile.load(tile.saveWithoutMetadata());
            check("balefire_saves_active_countdown", tile.isStarted() && tile.isReady() && tile.remainingTicks() == 19);
            for (int tick = 0; tick < 19; tick++) tile.tickCountdown();

            var effects = level.getEntitiesOfClass(com.hbm.entity.logic.EntityBalefire.class, new AABB(pos));
            check("balefire_timer_consumes_block_and_parts", level.isEmptyBlock(pos) && tile.isEmpty());
            check("balefire_timer_spawns_original_effect", effects.size() == 1 && effects.get(0).destructionRange == 250);
        } finally {
            var bounds = new AABB(pos);
            level.getEntitiesOfClass(com.hbm.entity.logic.EntityBalefire.class, bounds)
                    .forEach(net.minecraft.world.entity.Entity::discard);
            level.getEntitiesOfClass(com.hbm.entity.effect.EntityNukeTorex.class, bounds)
                    .forEach(net.minecraft.world.entity.Entity::discard);
            if (level.getBlockEntity(pos) instanceof com.hbm.tileentity.bomb.TileEntityNukeFstbmb tile) {
                tile.clearContent();
            }
            level.removeBlock(pos, false);
        }
    }

    private static boolean matchesCatalogOutput(ItemStack stack, com.google.gson.JsonObject expected) {
        return !stack.isEmpty() && !stack.is(ModItems.NOTHING.get())
                && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()
                        .equals(expected.get("item").getAsString())
                && stack.getCount() == expected.get("count").getAsInt();
    }

    private void nitraProductionTests() {
        var machine = productionMachine("ass.nitra");
        var recipe = machine.getRecipe();
        var outputs = recipe.outputItem[0].getAllPossibilities();
        machine.setItem(16, outputs[0].copy());
        long energy = machine.getPower();
        machine.tick();
        check("nitra_machine_waits_for_output_space", machine.getItem(4).is(ModItems.NITRA.get())
                && machine.getPower() == energy && machine.progress == 0);
        machine.setItem(16, ItemStack.EMPTY);
        for (int tick = 0; tick < recipe.duration; tick++) machine.tick();
        check("nitra_machine_produces_one_choice", machine.getItem(4).isEmpty()
                && java.util.Arrays.stream(outputs).anyMatch(stack -> ItemStack.matches(stack, machine.getItem(16))));

        var inventory = new net.minecraftforge.items.ItemStackHandler(18);
        var line = new com.hbm.tileentity.machine.AssemblyFactoryLine(0, inventory, () -> {});
        check("nitra_factory_selects_recipe", line.selectRecipe("ass.nitra"));
        inventory.setStackInSlot(line.inputSlot, new ItemStack(ModItems.NITRA.get(), 2));
        long available = recipe.duration * recipe.power;
        line.processRecipe(available, recipe.duration, 1, true);
        check("nitra_factory_produces_one_choice", inventory.getStackInSlot(line.inputSlot).getCount() == 1
                && java.util.Arrays.stream(outputs).anyMatch(stack -> ItemStack.matches(stack, inventory.getStackInSlot(line.outputSlot))));
        check("nitra_factory_waits_for_output_space", line.processRecipe(available, recipe.duration, 1, true) == available
                && inventory.getStackInSlot(line.inputSlot).getCount() == 1);
    }

    private void artilleryGasTests() {
        var ammo = java.util.List.of(com.hbm.items.ModAmmoItems.AMMO_ARTY_CHLORINE.get(),
                com.hbm.items.ModAmmoItems.AMMO_ARTY_PHOSGENE.get(), com.hbm.items.ModAmmoItems.AMMO_ARTY_MUSTARD.get());
        var gases = java.util.List.of(Fluids.CHLORINE.get(), Fluids.PHOSGENE.get(), Fluids.MUSTARDGAS.get());
        int[] counts = {1, 3, 5};
        check("gas_shells_are_artillery_ammo", com.hbm.entity.projectile.TurretPayload.ammo(false).containsAll(ammo)
                && java.util.Collections.disjoint(com.hbm.entity.projectile.TurretPayload.ammo(true), ammo));

        // A guided projectile at its destination takes the ordinary impact path during its first tick.
        var pos = level.getSharedSpawnPos().above(108);
        var center = net.minecraft.world.phys.Vec3.atCenterOf(pos);
        var zone = new AABB(pos).inflate(256, 12, 256);
        var heavyMetal = com.hbm.handler.pollution.PollutionType.HEAVYMETAL;
        var poison = com.hbm.handler.pollution.PollutionType.POISON;
        float oldMetal = com.hbm.handler.pollution.PollutionHandler.getPollution(level, pos, heavyMetal);
        float oldPoison = com.hbm.handler.pollution.PollutionHandler.getPollution(level, pos, poison);
        try {
            for (int i = 0; i < ammo.size(); i++) {
                var oldMists = level.getEntitiesOfClass(com.hbm.entity.effect.EntityMist.class, zone);
                var projectile = new com.hbm.entity.projectile.EntityTurretOrdnance(
                        com.hbm.entity.ModEntities.TURRET_ORDNANCE.get(), level);
                projectile.setItem(new ItemStack(ammo.get(i)));
                projectile.setPos(center.x, center.y, center.z);
                projectile.configure(center);
                level.addFreshEntity(projectile);
                projectile.tick();

                var gas = gases.get(i);
                var mists = level.getEntitiesOfClass(com.hbm.entity.effect.EntityMist.class, zone,
                        mist -> !oldMists.contains(mist));
                check("gas_shell_detonates_" + i, projectile.isRemoved()
                        && mists.size() == counts[i] && mists.stream().allMatch(mist -> mist.getFluidType() == gas));
                mists.forEach(net.minecraft.world.entity.Entity::discard);
            }
        } finally {
            com.hbm.handler.pollution.PollutionHandler.setPollution(level, pos, heavyMetal, oldMetal);
            com.hbm.handler.pollution.PollutionHandler.setPollution(level, pos, poison, oldPoison);
        }
    }

    private void productionTests() {
        artilleryGasTests();
        nitraProductionTests();
        balefireLoadingTests();
        prototypeLoadingTests();
        tsarLoadingTests();
        gadgetLoadingTests();
        mikeLoadingTests();
        thermoBombTests();
        fleijaLoadingTests();
        soliniumLoadingTests();
        boyLoadingTests();
        transitionSealTests();
        verticalBlastDoorTests();
        sealControllerTests();
        lambdaPadTests();
        soyuzOrbitalModuleTests();
        soyuzPadTests();
        soyuzFlightTests();
        orbitalDeathRayTests();
        orbitalMissilePlatformTests();
        orbitalAssemblyTests();
        scienceSensorTests();
        var redRoomPool = com.hbm.itempool.ItemPool.getPool(com.hbm.itempool.ItemPoolsRedRoom.POOL_BLACK_PART);
        var redRoomLoot = redRoomPool.generate(net.minecraft.util.RandomSource.create(247L), 512);
        check("red_room_secret_blueprint_folder", redRoomLoot.stream()
                .filter(stack -> stack.is(ModItems.BLUEPRINT_FOLDER.get()))
                .anyMatch(stack -> com.hbm.items.machine.ItemBlueprintFolder.getFolderTier(stack) == 2));
        var science = new com.hbm.saveddata.satellites.SatelliteScience();
        var blankDisk = new ItemStack(ModItems.DRIVE_DISK_EMPTY.get());
        check("science_satellite_rejects_wrong_disk", science.recordFlightData(level,
                new ItemStack(ModItems.DRIVE_FLASH_EMPTY.get())).isEmpty());
        check("science_satellite_records_flight_data",
                science.recordFlightData(level, blankDisk).is(ModItems.DRIVE_DISK_FLIGHTDATA.get()));
        var scienceTag = new net.minecraft.nbt.CompoundTag();
        science.writeToNBT(scienceTag);
        check("science_satellite_cooldown_duration", scienceTag.getLong("nextFlightDataTick") == level.getGameTime()
                + com.hbm.saveddata.satellites.SatelliteScience.FLIGHT_DATA_INTERVAL);
        var reloadedScience = new com.hbm.saveddata.satellites.SatelliteScience();
        reloadedScience.readFromNBT(scienceTag);
        check("science_satellite_cooldown_survives_reload", reloadedScience.recordFlightData(level, blankDisk).isEmpty());
        var detector = new com.hbm.saveddata.satellites.SatelliteDetector();
        detector.onCommand(level, "survey");
        detector.onCommand(level, "count");
        int beforeEmission = Integer.parseInt(detector.tx);
        com.hbm.saveddata.satellites.SatelliteDetector.reportEmission(level, net.minecraft.core.BlockPos.ZERO);
        detector.onCommand(level, "survey");
        detector.onCommand(level, "count");
        check("detector_survey_reports_emission", Integer.parseInt(detector.tx) == beforeEmission + 1);
        String emissionIndex = Integer.toString(beforeEmission + 1);
        detector.onCommand(level, "gettype", emissionIndex);
        check("detector_reports_emission_type", detector.tx.equals("MEDIUM"));
        detector.onCommand(level, "getposition", emissionIndex);
        check("detector_reports_emission_position", detector.tx.matches("-?[0-9]+;-?[0-9]+"));
        var rayScan = new com.hbm.saveddata.satellites.SatelliteRayScan();
        rayScan.onCommand(level, "settarget", "10000", "10000");
        var nearSignal = new net.minecraft.core.BlockPos(10250, 64, 10000);
        var farSignal = nearSignal.east();
        var radarEmission = com.hbm.saveddata.satellites.SatelliteRayScan.Emission.RADAR_WAVES;
        var radioEmission = com.hbm.saveddata.satellites.SatelliteRayScan.Emission.RADIO_WAVES;
        com.hbm.saveddata.satellites.SatelliteRayScan.reportEmission(level, nearSignal, radarEmission, 200);
        com.hbm.saveddata.satellites.SatelliteRayScan.reportEmission(level, nearSignal, radioEmission, 300);
        com.hbm.saveddata.satellites.SatelliteRayScan.reportEmission(level, farSignal, radarEmission, 200);
        rayScan.onCommand(level, "survey");
        rayScan.onCommand(level, "count");
        check("ray_scan_includes_range_boundary_and_deduplicates", rayScan.tx.equals("1"));
        rayScan.onCommand(level, "getinfo", "1");
        check("ray_scan_reports_latest_emission", rayScan.tx.equals("RADIO_WAVES"));
        rayScan.onCommand(level, "getposition", "1");
        check("ray_scan_reports_exact_position", rayScan.tx.equals("10250;10000"));
        var neutronEmission = com.hbm.saveddata.satellites.SatelliteRayScan.Emission.NEUTRON_EMISSION;
        com.hbm.saveddata.satellites.SatelliteRayScan.reportEmission(level, nearSignal, neutronEmission, 200);
        rayScan.onCommand(level, "survey");
        rayScan.onCommand(level, "getinfo", "1");
        check("ray_scan_reports_reactor_emission", rayScan.tx.equals("NEUTRON_EMISSION"));
        satLinkFlightDataTests();
        var laser = new com.hbm.saveddata.satellites.SatellitePrecisionLaser();
        laser.onCommand(level, "canfire");
        check("precision_laser_initially_ready", laser.tx.equals("TRUE"));
        var laserTag = new net.minecraft.nbt.CompoundTag();
        laserTag.putLong("readyAt", level.getGameTime() + 100);
        laser.readFromNBT(laserTag);
        laser.onCommand(level, "canfire");
        check("precision_laser_restores_cooldown", laser.tx.equals("FALSE"));
        laser.onCommand(level, "fire");
        var cooldownTag = new net.minecraft.nbt.CompoundTag();
        laser.writeToNBT(cooldownTag);
        check("precision_laser_cooldown_rejects_fire",
                cooldownTag.getLong("readyAt") == level.getGameTime() + 100);
        int laserId = com.hbm.saveddata.satellites.Satellite.getIDFromItem(ModItems.SAT_PRECISION_LASER.get());
        check("precision_laser_registers_satellite", laserId >= 0
                && com.hbm.saveddata.satellites.Satellite.create(laserId).satIface
                == com.hbm.saveddata.satellites.Satellite.Interfaces.SAT_COORD);
        satelliteRecipeTypes();
        superComputerSimulationTests();
        superComputerCopyTests();
        var emptyCanister = com.hbm.inventory.recipes.common.ComparableStack.emptyFluidContainer(
                (com.hbm.items.fluid.ItemFluidCanister) ModItems.FLUID_CANISTER.get(), 4);
        check("empty_canister_without_tag", emptyCanister.matchesRecipe(new ItemStack(ModItems.FLUID_CANISTER.get(), 4), false));
        check("empty_canister_rejects_filled", !emptyCanister.matchesRecipe(
                com.hbm.items.fluid.ItemFluidCanister.createForFluid(Fluids.LUBRICANT.get()).copyWithCount(4), false));
        var animation = new com.hbm.tileentity.machine.AssemblyMachineAnimation();
        boolean struck = false, moved = false;
        for (int i = 0; i < 200; i++) {
            animation.tick(true); struck |= animation.strike;
            moved |= animation.ring != animation.prevRing;
        }
        check("animation_strikes_and_ring", struck && moved);
        animation.tick(false);
        double[] interpolated = animation.arms[0].getPositions(0.5F);
        check("animation_interpolation", interpolated[0] == (animation.arms[0].prevAngles[0] + animation.arms[0].angles[0]) / 2);
        for (int i = 0; i < 100; i++) animation.tick(false);
        check("animation_returns_to_rest", java.util.Arrays.stream(animation.arms).allMatch(arm ->
                java.util.Arrays.stream(arm.angles).allMatch(angle -> angle == 0)) && !animation.strike);
        for (var recipe : AssemblyMachineRecipes.INSTANCE.recipeOrderedList) {
            var te = productionMachine(recipe.getInternalName());
            te.progress = recipe.duration - 1;
            long energy = te.getPower();
            te.tick();
            String key = "produce_" + recipe.getInternalName();
            check(key + "_energy", te.didProcess && te.getPower() == energy - recipe.power);
            boolean consumed = true;
            if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++) consumed &= te.getItem(4 + i).isEmpty();
            check(key + "_inputs", consumed && (recipe.inputFluid == null || recipe.inputFluid.length == 0 || te.inputTank.getFill() == 0));
            check(key + "_item", recipe.outputItem == null || recipe.outputItem.length == 0
                    ? te.getItem(16).isEmpty() : java.util.Arrays.stream(recipe.outputItem[0].getAllPossibilities())
                            .anyMatch(stack -> ItemStack.matches(te.getItem(16), stack)));
            check(key + "_fluid", recipe.outputFluid == null || recipe.outputFluid.length == 0
                    ? te.outputTank.getFill() == 0 : te.outputTank.getTankType() == recipe.outputFluid[0].type
                    && te.outputTank.getPressure() == recipe.outputFluid[0].pressure && te.outputTank.getFill() == recipe.outputFluid[0].fill);
            long after = te.getPower(); te.tick();
            check(key + "_no_free_repeat", te.getPower() == after && !te.didProcess && te.progress == 0);
        }
        var te = productionMachine("ass.capacitorspark");
        var recipe = te.getRecipe();
        check("production_dynamic_buffers", te.getMaxPower() >= recipe.power * 100 && te.inputTank.getCapacity() >= 16000
                && te.outputTank.getCapacity() >= 16000);
        long initial = te.getPower();
        te.tick();
        check("production_tick_progress", te.progress == 1 && te.didProcess && te.getPower() == initial - recipe.power
                && te.inputTank.getFill() == recipe.inputFluid[0].fill && te.getItem(16).isEmpty());
        double saved = te.progress; te.setPower(0); te.tick();
        check("production_power_pause", te.progress == saved && !te.didProcess && te.getStatusKey().endsWith("no_power"));
        var copy = new TileEntityMachineAssemblyMachine(te.getBlockPos(), te.getBlockState());
        copy.setLevel(level); copy.load(te.saveWithoutMetadata());
        check("production_reload_progress", copy.progress == saved && copy.selectedRecipe.equals(te.selectedRecipe)
                && copy.getMaxPower() == te.getMaxPower());
        var buf = Unpooled.buffer(); try { te.serialize(buf); copy.deserialize(buf); } finally { buf.release(); }
        check("production_network_progress", copy.progress == saved && copy.getStatusKey().equals(te.getStatusKey()));
        copy.setPower(copy.getMaxPower());
        for (int i = 1; i < recipe.duration; i++) copy.tick();
        check("production_exact_duration_energy", copy.getItem(16).getCount() == recipe.outputItem[0].getSingle().getCount()
                && copy.getPower() == copy.getMaxPower() - recipe.power * (recipe.duration - 1));
        te.setPower(te.getMaxPower()); te.setItem(16, new ItemStack(Items.DIRT)); long before = te.getPower(); te.tick();
        check("production_wrong_output_atomic", te.progress == 0 && te.getPower() == before && te.inputTank.getFill() == 8000
                && te.getStatusKey().endsWith("full_output"));
        te.setItem(16, recipe.outputItem[0].getSingle().copy()); te.getItem(16).setCount(64); te.tick();
        check("production_full_output_atomic", !te.didProcess && te.getPower() == before && te.getItem(16).getCount() == 64);
        te.setItem(16, ItemStack.EMPTY); te.outputTank.setType(Fluids.WATER.get()); te.outputTank.setFill(1); te.tick();
        check("production_wrong_output_fluid", !te.didProcess && te.outputTank.getFill() == 1 && te.getPower() == before);
        te.outputTank.setFill(0); te.tick();
        check("production_resume_after_drain", te.didProcess && te.progress == 1);
        te = productionMachine("ass.plateiron"); te.tick();
        te.setItem(1, ItemStack.EMPTY); before = te.getPower(); te.tick();
        check("production_blueprint_removed", !te.didProcess && te.progress == 0 && te.getPower() == before
                && te.getItem(4).getCount() == 1 && te.getStatusKey().endsWith("blueprint"));
        te = productionMachine("ass.capacitorspark"); te.inputTank.setFill(7999); before = te.getPower(); te.tick();
        check("production_short_fluid", !te.didProcess && te.getPower() == before && te.progress == 0);
        te = productionMachine("ass.capacitorspark"); te.inputTank.withPressure(1); te.inputTank.setFill(8000); before = te.getPower(); te.tick();
        check("production_wrong_input_pressure", !te.didProcess && te.getPower() == before && te.inputTank.getFill() == 8000);
        te = productionMachine("ass.capacitorspark"); te.setItem(4, ItemStack.EMPTY); before = te.getPower(); te.tick();
        check("production_missing_item", !te.didProcess && te.getPower() == before && te.inputTank.getFill() == 8000);
        te = productionMachine("ass.capacitorspark"); te.tick(); te.selectRecipe("ass.platemixed");
        check("production_switch_resets", te.progress == 0 && !te.didProcess);
        te = productionMachine("ass.capacitorspark"); te.setItem(2, new ItemStack(ModItems.UPGRADE_SPEED_3.get())); te.tick();
        check("production_speed_upgrade", te.progress == 2 && te.powerRequirement == recipe.power * 4);
        te = productionMachine("ass.capacitorspark"); te.setItem(2, new ItemStack(ModItems.UPGRADE_POWER_3.get())); te.tick();
        check("production_power_upgrade", te.progress == 1 && te.powerRequirement == (long)(recipe.power * 0.25D));
        te = productionMachine("ass.capacitorspark"); te.setItem(2, new ItemStack(ModItems.UPGRADE_OVERDRIVE_3.get())); te.tick();
        check("production_overdrive_upgrade", te.progress == 4 && te.powerRequirement == recipe.power * 11);
        var invalid = te.saveWithoutMetadata(); invalid.putDouble("progress", Double.NaN); te.load(invalid);
        check("production_reject_nan_progress", te.progress == 0);
        invalid.putDouble("progress", recipe.duration); te.load(invalid);
        check("production_reject_completed_progress", te.progress == 0);
        te = productionMachine("ass.plateiron"); te.setItem(4, new ItemStack(ModItems.INGOT_STEEL.get())); te.tick();
        check("production_autoswitch", te.selectedRecipe.equals("ass.platesteel") && te.progress == 0);
    }

    private void persistenceAndFluid(TileEntityMachineAssemblyMachine te) {
        te.inputTank.setType(Fluids.WATER.get()); te.inputTank.setFill(1234);
        te.outputTank.setType(Fluids.WATER.get()); te.outputTank.setFill(987);
        te.setPower(43_210);
        var copy = new TileEntityMachineAssemblyMachine(te.getBlockPos(), te.getBlockState());
        copy.load(te.saveWithoutMetadata());
        check("save_energy", copy.getPower() == 43_210);
        var loaded = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(te.getBlockPos(),
                te.getBlockState(), te.saveWithFullMetadata());
        check("registered_be_reload", loaded instanceof TileEntityMachineAssemblyMachine machine
                && machine.getPower() == 43_210 && machine.getItem(4).getCount() == 5);
        check("save_inventory", copy.getItem(1).is(ModItems.BLUEPRINTS.get()) && copy.getItem(4).getCount() == 5);
        check("save_tanks", copy.inputTank.getFill() == 1234 && copy.outputTank.getFill() == 987
                && copy.inputTank.getTankType() == Fluids.WATER.get());
        var buffer = Unpooled.buffer();
        try { te.serialize(buffer); copy.deserialize(buffer); }
        finally { buffer.release(); }
        check("network_snapshot", copy.getPower() == te.getPower() && copy.getItem(4).getCount() == 5
                && copy.inputTank.getFill() == 1234);
        check("input_fill", te.fill(new FluidStack(Fluids.WATER.get().getForgeFluid(), 100), IFluidHandler.FluidAction.EXECUTE) == 100
                && te.inputTank.getFill() == 1334);
        check("drain_output_only", te.drain(100, IFluidHandler.FluidAction.EXECUTE).getAmount() == 100
                && te.inputTank.getFill() == 1334 && te.outputTank.getFill() == 887);
        check("reject_wrong_fluid", te.fill(new FluidStack(Fluids.LAVA.get().getForgeFluid(), 100), IFluidHandler.FluidAction.EXECUTE) == 0);
        check("native_fluid_input", te.transferFluid(Fluids.WATER.get(), 0, 50) == 0
                && te.inputTank.getFill() == 1384);
        check("native_pressure_filter", te.transferFluid(Fluids.WATER.get(), 1, 50) == 50
                && te.inputTank.getFill() == 1384);
        te.useUpFluid(Fluids.WATER.get(), 0, 50);
        check("native_fluid_output", te.outputTank.getFill() == 837 && te.inputTank.getFill() == 1384);
        copy.load(te.saveWithoutMetadata());
        check("native_fluid_save", copy.inputTank.getFill() == 1384 && copy.outputTank.getFill() == 837);
        te.setPower(Long.MAX_VALUE);
        check("energy_clamped", te.getPower() == 100_000 && te.transferPower(Long.MAX_VALUE) == Long.MAX_VALUE);
        te.setPower(0);
        check("energy_overflow_safe", te.transferPower(Long.MAX_VALUE) == Long.MAX_VALUE - 100_000);
    }
}
