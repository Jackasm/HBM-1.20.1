package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.ComparableStack;
import net.minecraft.tags.ItemTags;
import static com.hbm.util.ResLocation.ResLocation;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModAmmoItems;
import com.hbm.items.fluid.ItemFluidTank;
import com.hbm.items.ModItems;
import com.hbm.items.fluid.ItemFluidCanister;
import com.hbm.items.fluid.FluidContainerHelper;
import com.hbm.items.fluid.ItemFluidPack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Каталог сборочной машины в порядке эталона 1.7.10 @ 3612ab29f; пробелы порта отмечены на месте. */
public final class AssemblyMachineRecipes extends GenericRecipes<GenericRecipe> {
    public static final AssemblyMachineRecipes INSTANCE = new AssemblyMachineRecipes();
    private AssemblyMachineRecipes() { }
    @Override public int inputItemLimit() { return 12; }
    @Override public int inputFluidLimit() { return 1; }
    @Override public int outputItemLimit() { return 1; }
    @Override public int outputFluidLimit() { return 1; }
    @Override public String getFileName() { return "hbmAssemblyMachine.json"; }
    @Override public GenericRecipe instantiateRecipe(String name) { return new GenericRecipe(name); }
    /** Обновляет только собственные рецепты и членство в пулах, сохраняя другие каталоги. */
    public void initializeBuiltins() {
        for (String id : recipeNameMap.keySet()) {
            pooledBlueprints.remove(id);
            blueprintPools.values().forEach(ids -> ids.removeIf(id::equals));
        }
        blueprintPools.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        deleteRecipes();
        registerDefaults();
    }
    /** Проверка структуры нужна и реестру, и процессору до любых мутаций. */
    public static boolean isValidRecipe(GenericRecipe recipe) {
        if (recipe == null || recipe.duration <= 0 || recipe.power < 0 || recipe.power > Long.MAX_VALUE / 1200)
            return false;
        int items = recipe.inputItem == null ? 0 : recipe.inputItem.length;
        int fluids = recipe.inputFluid == null ? 0 : recipe.inputFluid.length;
        int outItems = recipe.outputItem == null ? 0 : recipe.outputItem.length;
        int outFluids = recipe.outputFluid == null ? 0 : recipe.outputFluid.length;
        if (items + fluids == 0 || outItems + outFluids == 0
                || items > 12 || fluids > 1 || outItems > 1 || outFluids > 1) return false;
        if (recipe.inputItem != null) for (var input : recipe.inputItem) {
            if (input == null || input.getStackSize() <= 0 || input.getStackSize() > 64) return false;
            if (input instanceof ComparableStack stack && (stack.toStack().isEmpty()
                    || stack.toStack().is(com.hbm.items.ModItems.NOTHING.get()))) return false;
        }
        if (!validFluids(recipe.inputFluid) || !validFluids(recipe.outputFluid)) return false;
        if (recipe.outputItem != null) for (var output : recipe.outputItem) {
            if (output instanceof ChanceOutput chance) {
                if (!validGuaranteedOutput(chance)) return false;
            } else if (output instanceof ChanceOutputMulti weighted) {
                long totalWeight = 0;
                for (var choice : weighted.pool) {
                    if (!validGuaranteedOutput(choice) || choice.itemWeight <= 0) return false;
                    totalWeight += choice.itemWeight;
                }
                if (totalWeight == 0 || totalWeight > Integer.MAX_VALUE) return false;
            } else {
                return false;
            }
        }
        if (recipe.getPools() != null) for (String pool : recipe.getPools())
            if (pool == null || pool.isBlank()) return false;
        return true;
    }

    private static boolean validGuaranteedOutput(ChanceOutput output) {
        if (output == null || output.chance != 1F) return false;
        ItemStack stack = output.getSingle();
        return stack != null && !stack.isEmpty() && !stack.is(ModItems.NOTHING.get())
                && stack.getCount() <= stack.getMaxStackSize();
    }

    /** Проверяет вместимость всех вариантов, чтобы содержимое слота не влияло на бросок. */
    public static boolean canAcceptItemOutput(GenericRecipe recipe, ItemStack existing, int slotLimit) {
        if (recipe.outputItem == null || recipe.outputItem.length == 0) return true;
        for (ItemStack result : recipe.outputItem[0].getAllPossibilities()) {
            if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing, result)) return false;
            if (existing.getCount() + result.getCount() > Math.min(slotLimit, result.getMaxStackSize())) return false;
        }
        return true;
    }

    private static boolean validFluids(FluidStackHBM[] fluids) {
        if (fluids != null) for (FluidStackHBM fluid : fluids)
            if (fluid == null || fluid.type == null || fluid.type == Fluids.NONE.get()
                    || fluid.fill <= 0 || fluid.fill > 32_000 || fluid.pressure < 0) return false;
        return true;
    }

    @Override public void register(GenericRecipe recipe) {
        if (recipe == null || !recipe.getInternalName().startsWith("ass.")
                || recipe.getInternalName().length() <= 4
                || recipe.getInternalName().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 512
                || !isValidRecipe(recipe)
                || recipeNameMap.containsKey(recipe.getInternalName()))
            throw new IllegalArgumentException("Неверный или повторяющийся сборочный рецепт: " + (recipe == null ? "null" : recipe.getInternalName()));
        super.register(recipe);
    }

    /** Каталог из доверенного серверного пакета применяется целиком; файлы игрока не читаются. */
    @Override public void readRecipeStream(java.io.Reader reader) {
        var oldPools = new java.util.HashMap<String, java.util.List<String>>();
        blueprintPools.forEach((key, value) -> oldPools.put(key, new java.util.ArrayList<>(value)));
        var oldPooled = new java.util.HashMap<>(pooledBlueprints);
        AssemblyMachineRecipes candidate = new AssemblyMachineRecipes();
        boolean valid = false;
        try (reader) {
            // Реализация родителя вызывает readRecipe и наш валидатор регистрации.
            candidate.readCatalog(reader);
            valid = true;
        } catch (Exception ex) {
            com.hbm.main.MainRegistry.logger.error("Сборочный каталог отклонён целиком; предыдущий сохранён", ex);
        } finally {
            blueprintPools.clear();
            blueprintPools.putAll(oldPools);
            pooledBlueprints.clear();
            pooledBlueprints.putAll(oldPooled);
        }
        if (!valid) return;
        for (String oldId : recipeNameMap.keySet()) {
            pooledBlueprints.remove(oldId);
            blueprintPools.values().forEach(ids -> ids.removeIf(oldId::equals));
        }
        blueprintPools.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        deleteRecipes();
        recipeOrderedList.addAll(candidate.recipeOrderedList);
        recipeNameMap.putAll(candidate.recipeNameMap);
        autoSwitchGroups.putAll(candidate.autoSwitchGroups);
        for (GenericRecipe recipe : recipeOrderedList)
            if (recipe.getPools() != null) for (String pool : recipe.getPools()) addToPool(pool, recipe);
    }

    private void readCatalog(java.io.Reader reader) { super.readRecipeStream(reader); }

    public String serializeCatalog() {
        java.io.StringWriter text = new java.io.StringWriter();
        try (var writer = new com.google.gson.stream.JsonWriter(text)) {
            writer.beginObject().name("recipes").beginArray();
            for (GenericRecipe recipe : recipeOrderedList) {
                writer.beginObject();
                writeRecipe(recipe, writer);
                writer.endObject();
            }
            writer.endArray().endObject();
        } catch (java.io.IOException ex) { throw new IllegalStateException("Не удалось сериализовать сборочный каталог", ex); }
        return text.toString();
    }

    private GenericRecipe with528Pools(GenericRecipe recipe, String... pools) {
        return GeneralConfig.ENABLE_528 ? recipe.setPools(pools) : recipe;
    }
    @Override public void registerDefaults() {
        if (!recipeOrderedList.isEmpty()) return;

		boolean no528 = !GeneralConfig.ENABLE_528;

		// Пластины и слитки
		String autoPlate = "autoswitch.plates";
		this.register(new GenericRecipe("ass.plateiron").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_IRON.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/iron")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.plategold").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_GOLD.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/gold")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platetitanium").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_TITANIUM.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/titanium")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platealu").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_ALUMINIUM.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/aluminum")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platesteel").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_STEEL.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platelead").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_LEAD.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/lead")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platecopper").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_COPPER.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/copper")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.plateschrab").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_SCHRABIDIUM.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/schrabidium")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platecmb").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_COMBINE_STEEL.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/cmb_steel")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.plategunmetal").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_GUNMETAL.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/gunmetal")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.plateweaponsteel").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_WEAPON_STEEL.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/weapon_steel")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platesaturnite").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_SATURNITE.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/saturnite")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));
		this.register(new GenericRecipe("ass.platedura").setup(60, 100).outputItems(new ItemStack(ModItems.PLATE_DURA_STEEL.get(), 1)).inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel")))).setPools(GenericRecipes.POOL_PREFIX_ALT + "plates").setGroup(autoPlate, this));

		this.register(new GenericRecipe("ass.platemixed").setup(50, 100).outputItems(new ItemStack(ModItems.PLATE_MIXED.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 2), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/saturnite")), 1)));
		this.register(new GenericRecipe("ass.dalekanium").setup(200, 100).outputItems(new ItemStack(ModItems.PLATE_DALEKANIUM.get(), 1))
				.inputItems(new ComparableStack(ModBlocks.BLOCK_METEOR.get(), 1)));
		this.register(new GenericRecipe("ass.platedesh").setup(200, 100).outputItems(new ItemStack(ModItems.PLATE_DESH.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/desh")), 4), new TagStack(ItemTags.create(ResLocation("assembly/any_plastic_dust")), 2), new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel")), 1)));
		this.register(new GenericRecipe("ass.platebismuth").setup(200, 100).outputItems(new ItemStack(ModItems.PLATE_BISMUTH.get(), 1))
				.inputItems(new ComparableStack(ModItems.NUGGET_BISMUTH.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "billets/uranium238")), 2), new TagStack(ItemTags.create(ResLocation("forge", "powders/niobium")), 1)));

		// Детали дорогого режима
		this.register(new GenericRecipe("ass.exsteelplating").setup(200, 400).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 4), new TagStack(ItemTags.create(ResLocation("forge", "bolts/steel")), 16)));
		this.register(new GenericRecipe("ass.exheavyframe").setup(600, 800).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 1))
				.inputItems(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 3), new TagStack(ItemTags.create(ResLocation("any_plastic")), 8), new ComparableStack(ModItems.PLATE_WELDED_COPPER.get(), 4), new ComparableStack(ModItems.INGOT_DESH.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 32)));
		this.register(new GenericRecipe("ass.excircuit").setup(400, 4000).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 1))
				.inputItems(new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 12), new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 8), new ComparableStack(ModItems.INGOT_RUBBER.get(), 4)).inputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 1000, 0)));
		this.register(new GenericRecipe("ass.exleadplating").setup(400, 4000).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 1))
				.inputItems(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 8), new ComparableStack(ModItems.INGOT_BORON.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "bolts/tungsten")), 32)).inputFluids(new FluidStackHBM(Fluids.LUBRICANT.get(), 1000, 0)));
		this.register(new GenericRecipe("ass.exferroplating").setup(1200, 10000).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 1))
				.inputItems(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 3), new ComparableStack(ModItems.PLATE_CAST_FERROURANIUM.get(), 4), new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 4)).inputFluids(new FluidStackHBM(Fluids.UNSATURATEDS.get(), 1000, 0)));
		this.register(new GenericRecipe("ass.excomputer").setup(1200, 16000).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 1))
				.inputItems(new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 3), new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 4), new ComparableStack(ModItems.CIRCUIT_CAPACITOR_BOARD.get(), 4), new ComparableStack(ModBlocks.GLASS_QUARTZ.get(), 8)).inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 2000, 0)));
		this.register(new GenericRecipe("ass.bronzetubes").setup(3000, 250000).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get(), 1))
				.inputItems(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 1), new TagStack(ItemTags.create(ResLocation("any_bismoid_plate_cast")), 4), new ComparableStack(ModItems.PLATE_WELDED_ZIRCONIUM.get(), 1)).inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), 4000, 0))
				.outputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 4000, 0)));
		this.register(new GenericRecipe("ass.explastic").setup(600, 20000).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 4), new TagStack(ItemTags.create(ResLocation("any_plastic")), 16), new ComparableStack(ModItems.INGOT_RUBBER.get(), 8)).inputFluids(new FluidStackHBM(Fluids.SOLVENT.get(), 1000, 0)));
		this.register(new GenericRecipe("ass.exgold").setup(600, 10000).outputItems(new ItemStack(ModItems.ITEM_EXPENSIVE_GOLD_DUST.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/gold")), 64), new TagStack(ItemTags.create(ResLocation("forge", "powders/gold")), 64)));

		// Ткани и фильтры
		this.register(new GenericRecipe("ass.hazcloth").setup(50, 100).outputItems(new ItemStack(ModItems.HAZMAT_CLOTH.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/lead")), 4), new ComparableStack(Items.STRING, 8)));
		this.register(new GenericRecipe("ass.firecloth").setup(50, 100).outputItems(new ItemStack(ModItems.ASBESTOS_CLOTH.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/asbestos")), 1), new ComparableStack(Items.STRING, 8)));
		this.register(new GenericRecipe("ass.filtercoal").setup(50, 100).outputItems(new ItemStack(ModItems.FILTER_COAL.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "dusts/coal")), 4), new ComparableStack(Items.STRING, 2), new ComparableStack(Items.PAPER, 1)));

		// Компоненты
		if(!GeneralConfig.ENABLE_528) { // В режиме 528 используются рецепты Precision Assembler.
			this.register(new GenericRecipe("ass.chip").setup(50, 250).outputItems(new ItemStack(ModItems.CIRCUIT_CHIP.get(), 1))
					.inputItems(new ComparableStack(ModItems.PLATE_POLYMER.get()), new ComparableStack(new ItemStack(ModItems.CIRCUIT_SILICON.get(), 1)), new TagStack(ItemTags.create(ResLocation("forge", "wires/gold")))));
			this.register(new GenericRecipe("ass.chipBismoid").setup(100, 1_500).outputItems(new ItemStack(ModItems.CIRCUIT_CHIP_BISMOID.get(), 1))
					.inputItems(new ComparableStack(ModItems.PLATE_POLYMER.get(), 2), new ComparableStack(new ItemStack(ModItems.CIRCUIT_SILICON.get(), 2)), new TagStack(ItemTags.create(ResLocation("any_bismoid_nugget"))), new TagStack(ItemTags.create(ResLocation("forge", "wires/gold")), 2)));
			this.register(new GenericRecipe("ass.chipQuantum").setup(200, 15_000).outputItems(new ItemStack(ModItems.CIRCUIT_CHIP_QUANTUM.get(), 1))
					.inputItems(new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 2), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/bscco"))), new ComparableStack(ModItems.PELLET_CHARGED.get()), new TagStack(ItemTags.create(ResLocation("forge", "wires/gold")), 8)));
			this.register(new GenericRecipe("ass.atomicClock").setup(300, 1_000).outputItems(new ItemStack(ModItems.CIRCUIT_ATOMIC_CLOCK.get(), 1))
					.inputItems(new TagStack(ItemTags.create(ResLocation("any_plastic")), 2), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CHIP.get(), 3)), new TagStack(ItemTags.create(ResLocation("forge", "powders/strontium")), 1)));

			// Альтернативные рецепты
			this.register(new GenericRecipe("ass.analogAlt").setupNamed(200, 250).outputItems(new ItemStack(ModItems.CIRCUIT_ANALOG.get(), 1))
					.inputItems(new ComparableStack(new ItemStack(ModItems.CIRCUIT_PCB.get(), 4)), new TagStack(ItemTags.create(ResLocation("any_plastic")), 4), new TagStack(ItemTags.create(ResLocation("forge", "wires/tungsten")), 8), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")))).setPools(POOL_PREFIX_ALT + ".circuit"));
			this.register(new GenericRecipe("ass.factorioChip").setupNamed(300, 20_000).outputItems(new ItemStack(ModItems.CIRCUIT_BASIC.get(), 1))
					.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/rubber")), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/iron")), 4), new TagStack(ItemTags.create(ResLocation("forge", "wires/copper")), 8)).setPools(POOL_PREFIX_ALT + ".circuit"));
			this.register(new GenericRecipe("ass.atomicClockAlt").setupNamed(300, 20_000).outputItems(new ItemStack(ModItems.CIRCUIT_ATOMIC_CLOCK.get(), 4))
					.inputItems(new TagStack(ItemTags.create(ResLocation("any_plastic")), 4), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CHIP.get(), 3)), new TagStack(ItemTags.create(ResLocation("forge", "powders/caesium137")), 1)).setPools(POOL_PREFIX_ALT + ".circuit"));
		}

        this.register(new GenericRecipe("ass.flashdrive").setup(100, 250)
                .outputItems(new ItemStack(ModItems.DRIVE_FLASH_EMPTY.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("any_plastic")), 2),
                        new ComparableStack(ModItems.CIRCUIT_CHIP.get()),
                        new TagStack(ItemTags.create(ResLocation("forge", "plates/gold")))));

        this.register(new GenericRecipe("ass.diskdrive").setup(200, 250)
                .outputItems(new ItemStack(ModItems.DRIVE_DISK_EMPTY.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("any_plastic")), 8),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get()),
                        new ComparableStack(ModItems.WIRE_DENSE_NEODYMIUM.get())));

		// Детали машин
		this.register(new GenericRecipe("ass.centrifugetower").setup(100, 100).outputItems(new ItemStack(ModItems.CENTRIFUGE_ELEMENT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 4), new ComparableStack(ModItems.MOTOR.get(), 1)));
		this.register(new GenericRecipe("ass.reactorcore").setup(100, 100).outputItems(new ItemStack(ModItems.REACTOR_CORE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 4), new ComparableStack(ModItems.INGOT_BERYLLIUM.get(), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "ingots/asbestos")), 4)));

        this.register(new GenericRecipe("ass.thermoelement").setup(60, 100).outputItems(new ItemStack(ModItems.THERMO_ELEMENT.get(), 1))
        		.inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 1), new ComparableStack(ModItems.WIRE_FINE_RED_COPPER.get(), 2), new ComparableStack(ModItems.POWDER_QUARTZ.get(), 2)));

		this.register(new GenericRecipe("ass.thermoelementsilicon").setup(60, 100).outputItems(new ItemStack(ModItems.THERMO_ELEMENT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 1), new TagStack(ItemTags.create(ResLocation("forge", "wires/gold")), 2), new TagStack(ItemTags.create(ResLocation("forge", "billets/silicon")), 1)));
		this.register(new GenericRecipe("ass.rtgunit").setup(100, 100).outputItems(new ItemStack(ModItems.RTG_UNIT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4), new ComparableStack(ModItems.THERMO_ELEMENT.get(), 2)));
		this.register(new GenericRecipe("ass.magnetron").setup(40, 100).outputItems(new ItemStack(ModItems.MAGNETRON.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 3), new TagStack(ItemTags.create(ResLocation("forge", "wires/tungsten")), 4)));

        this.register(new GenericRecipe("ass.titaniumdrill").setup(100, 100).outputItems(new ItemStack(ModItems.DRILL_TITANIUM.get(), 1))
        	.inputItems(new ComparableStack(ModItems.PLATE_CAST_DURA.get(), 1), new ComparableStack(ModItems.PLATE_TITANIUM.get(), 8)));

		this.register(new GenericRecipe("ass.entanglementkit").setup(200, 100).outputItems(new ItemStack(ModItems.ENTANGLEMENT_KIT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/dura_steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 24), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 16))
				.inputFluids(new FluidStackHBM(Fluids.XENON.get(), 8_000)));
		this.register(new GenericRecipe("ass.protoreactor").setup(200, 100).outputItems(new ItemStack(ModItems.DYSFUNCTIONAL_REACTOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 4), new ComparableStack(ModItems.ROD_QUAD_EMPTY.get(), 10), new ComparableStack(net.minecraft.world.item.Items.BROWN_DYE, 3)));

		// Стержни исследовательского реактора
		// Стержни новой чикагской поленницы.
		String autoPileRodMk2 = "autoswitch.pilerod_mk2";
		this.register(new GenericRecipe("ass.pilepabe").setup(40, 200)
                .outputItems(new ItemStack(ModItems.PILE_MK2_ROD_RA226BE.get(), 1))
                .inputItems(new ComparableStack(ModItems.BILLET_RA226BE.get(), 3)).setGroup(autoPileRodMk2, INSTANCE));
		this.register(new GenericRecipe("ass.pilepobe").setup(40, 200)
                .outputItems(new ItemStack(ModItems.PILE_MK2_ROD_PO210BE.get(), 1))
                .inputItems(new ComparableStack(ModItems.BILLET_PO210BE.get(), 3)).setGroup(autoPileRodMk2, INSTANCE));
		this.register(new GenericRecipe("ass.pilezr").setup(40, 200)
                .outputItems(new ItemStack(ModItems.PILE_MK2_ROD_ZR.get(), 3))
                .inputItems(new ComparableStack(ModItems.BILLET_ZIRCONIUM.get(), 1)).setGroup(autoPileRodMk2, INSTANCE));
		this.register(new GenericRecipe("ass.pilemk2nu").setup(40, 200)
                .outputItems(new ItemStack(ModItems.PILE_MK2_ROD_NU.get(), 1))
                .inputItems(new ComparableStack(ModItems.BILLET_URANIUM.get(), 3)).setGroup(autoPileRodMk2, INSTANCE));
		this.register(new GenericRecipe("ass.pilemk2thorium").setup(40, 200)
                .outputItems(new ItemStack(ModItems.PILE_MK2_ROD_THORIUM.get(), 1))
                .inputItems(new ComparableStack(ModItems.BILLET_TH232.get(), 3)).setGroup(autoPileRodMk2, INSTANCE));

		// Порошки
		String autoCyclotron = "autoswitch.cyclotron";
		this.register(new GenericRecipe("ass.partlith").setup(40, 100).outputItems(new ItemStack(ModItems.PART_LITHIUM.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/lithium")), 1))
				.setGroup("autoswitch.cyclotron", this));
		this.register(new GenericRecipe("ass.partberyl").setup(40, 100).outputItems(new ItemStack(ModItems.PART_BERYLLIUM.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/beryllium")), 1))
				.setGroup("autoswitch.cyclotron", this));
		this.register(new GenericRecipe("ass.partcoal").setup(40, 100).outputItems(new ItemStack(ModItems.PART_CARBON.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "dusts/coal")), 1))
				.setGroup("autoswitch.cyclotron", this));
		this.register(new GenericRecipe("ass.partcop").setup(40, 100).outputItems(new ItemStack(ModItems.PART_COPPER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/copper")), 1))
				.setGroup("autoswitch.cyclotron", this));
		this.register(new GenericRecipe("ass.partplut").setup(40, 100).outputItems(new ItemStack(ModItems.PART_PLUTONIUM.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/plutonium")), 1))
				.setGroup("autoswitch.cyclotron", this));

		// Блоки бункера
		this.register(new GenericRecipe("ass.cmbtile").setup(100, 100).outputItems(new ItemStack(ModBlocks.CMB_BRICK.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_concrete")), 4), new ComparableStack(ModItems.PLATE_COMBINE_STEEL.get(), 4)));
		this.register(new GenericRecipe("ass.cmbbrick").setup(100, 100).outputItems(new ItemStack(ModBlocks.CMB_BRICK_REINFORCED.get(), 8))
                .inputItems(new ComparableStack(ModItems.INGOT_MAGNETIZED_TUNGSTEN.get(), 8),
                        new ComparableStack(ModBlocks.DUCRETE.get(), 4),
                        new ComparableStack(ModBlocks.CMB_BRICK.get(), 8)));
		this.register(new GenericRecipe("ass.sealframe").setup(100, 100).outputItems(new ItemStack(ModBlocks.SEAL_FRAME.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel")), 1), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 1), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/red_copper")), 1)));
        this.register(new GenericRecipe("ass.sealcontroller").setup(100, 100)
                .outputItems(new ItemStack(ModBlocks.SEAL_CONTROLLER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel"))),
                        new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel"))),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4),
                        new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/red_copper")), 4)));
        // Дополнительный рецепт порта с составом рецепта наковальни.
        this.register(new GenericRecipe("ass.electricheater").setup(100, 100)
                .outputItems(new ItemStack(ModItems.HEATER_ELECTRIC_ITEM.get()))
                .inputItems(new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4),
                        new TagStack(ModItemTags.INGOTS_COPPER, 8),
                        new TagStack(ModItemTags.PLATES_STEEL, 8),
                        new ComparableStack(ModItems.COIL_TUNGSTEN.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get())));

		// Блоки
		this.register(new GenericRecipe("ass.yellowbarrel").setup(400, 400).outputItems(new ItemStack(ModBlocks.YELLOW_BARREL.get(), 1))
			.inputItems(new ComparableStack(ModItems.TANK_STEEL.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 2), new ComparableStack(ModItems.NUCLEAR_WASTE.get(), 10)));
		this.register(new GenericRecipe("ass.vitrifiedbarrel").setup(400, 400).outputItems(new ItemStack(ModBlocks.VITRIFIED_BARREL.get(), 1))
				.inputItems(new ComparableStack(ModItems.TANK_STEEL.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 2), new ComparableStack(ModItems.NUCLEAR_WASTE_VITRIFIED.get(), 10)));

		// Герметичные двери
		this.register(new GenericRecipe("ass.vaultdoor").setup(600, 100).outputItems(new ItemStack(ModBlocks.VAULT_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 32), new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel")), 32), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 8), new TagStack(ItemTags.create(ResLocation("assembly/any_rubber_ingot")), 12), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 32), new ComparableStack(ModItems.MOTOR.get(), 3)));
        this.register(new GenericRecipe("ass.blastdoor").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.VERTICAL_BLAST_DOOR.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 12),
                        new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 6),
                        new TagStack(ItemTags.create(ResLocation("assembly/any_rubber_ingot")), 2),
                        new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 8),
                        new ComparableStack(ModItems.MOTOR.get())));
		this.register(new GenericRecipe("ass.firedoor").setup(300, 100).outputItems(new ItemStack(ModBlocks.FIRE_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 8), new ComparableStack(ModItems.MOTOR.get(), 2)));
        this.register(new GenericRecipe("ass.seal").setup(1_200, 100)
                .outputItems(new ItemStack(ModBlocks.TRANSITION_SEAL.get()))
                .inputItems(new ComparableStack(ModBlocks.CMB_BRICK_REINFORCED.get(), 16),
                        new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 64),
                        new TagStack(ItemTags.create(ResLocation("assembly/any_rubber_ingot")), 36),
                        new ComparableStack(ModBlocks.BLOCK_STEEL.get(), 32),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 16),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/yellow")), 4)));
		this.register(new GenericRecipe("ass.slidingdoor").setup(200, 100).outputItems(new ItemStack(ModBlocks.SLIDING_BLAST_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new ComparableStack(ModBlocks.REINFORCED_GLASS.get(), 4), new TagStack(ItemTags.create(ResLocation("assembly/any_rubber_ingot")), 4), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 16), new ComparableStack(ModItems.MOTOR.get(), 2)));
		this.register(new GenericRecipe("ass.vehicledoor").setup(400, 100).outputItems(new ItemStack(ModBlocks.LARGE_VEHICLE_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 16), new ComparableStack(ModItems.PLATE_POLYMER.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 4), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "dyes/green")), 4)));
		this.register(new GenericRecipe("ass.waterdoor").setup(200, 100).outputItems(new ItemStack(ModBlocks.WATER_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "dyes/red")), 1)));
		this.register(new GenericRecipe("ass.qedoor").setup(400, 100).outputItems(new ItemStack(ModBlocks.QE_CONTAINMENT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 6), new ComparableStack(ModItems.PLATE_POLYMER.get(), 8), new ComparableStack(ModItems.MOTOR.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 32), new TagStack(ItemTags.create(ResLocation("forge", "dyes/black")), 4)));
		this.register(new GenericRecipe("ass.queslidingdoor").setup(200, 100).outputItems(new ItemStack(ModBlocks.QE_SLIDING_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 4), new ComparableStack(ModItems.PLATE_POLYMER.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "dyes/white")), 4), new ComparableStack(Blocks.GLASS, 4)));
		this.register(new GenericRecipe("ass.roundairlock").setup(400, 100).outputItems(new ItemStack(ModBlocks.ROUND_AIRLOCK_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 12), new ComparableStack(ModItems.PLATE_POLYMER.get(), 16), new ComparableStack(ModItems.MOTOR.get(), 4), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "dyes/green")), 4)));
		this.register(new GenericRecipe("ass.secureaccess").setup(400, 100).outputItems(new ItemStack(ModBlocks.SECURE_ACCESS_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 12), new ComparableStack(ModItems.PLATE_POLYMER.get(), 8), new ComparableStack(ModItems.MOTOR.get(), 4), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 32), new TagStack(ItemTags.create(ResLocation("forge", "dyes/red")), 8)));
		this.register(new GenericRecipe("ass.slidingseal").setup(200, 100).outputItems(new ItemStack(ModBlocks.SLIDING_SEAL_DOOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12), new ComparableStack(ModItems.PLATE_POLYMER.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "dyes/white")), 2)));
		this.register(new GenericRecipe("ass.silohatch").setup(200, 100).outputItems(new ItemStack(ModBlocks.SILO_HATCH.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_sextuples/steel")), 4), new ComparableStack(ModItems.PLATE_POLYMER.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "bolts/steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "dyes/green")), 4)));
		this.register(new GenericRecipe("ass.silohatchlarge").setup(300, 100).outputItems(new ItemStack(ModBlocks.SILO_HATCH_LARGE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_sextuples/steel")), 6), new ComparableStack(ModItems.PLATE_POLYMER.get(), 8), new ComparableStack(ModItems.MOTOR.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "bolts/steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "dyes/green")), 8)));
		this.register(new GenericRecipe("ass.cargodoor").setup(200, 100).outputItems(new ItemStack(ModBlocks.CARGO_DOOR.get(), 1))
			.inputItems(new ComparableStack(ModBlocks.STEEL_BEAM.get(), 32), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "bolts/dura_steel")), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "dyes/gray")), 1)));
		// Декорации
		this.register(new GenericRecipe("ass.capnuka").setup(10, 100).outputItems(new ItemStack(ModBlocks.BLOCK_CAP_NUKA.get(), 1))
				.inputItems(new ComparableStack(ModItems.CAP_NUKA.get(), 64), new ComparableStack(ModItems.CAP_NUKA.get(), 64)));
		this.register(new GenericRecipe("ass.capquantum").setup(10, 100).outputItems(new ItemStack(ModBlocks.BLOCK_CAP_QUANTUM.get(), 1))
				.inputItems(new ComparableStack(ModItems.CAP_QUANTUM.get(), 64), new ComparableStack(ModItems.CAP_QUANTUM.get(), 64)));
		this.register(new GenericRecipe("ass.capsparkle").setup(10, 100).outputItems(new ItemStack(ModBlocks.BLOCK_CAP_SPARKLE.get(), 1))
				.inputItems(new ComparableStack(ModItems.CAP_SPARKLE.get(), 64), new ComparableStack(ModItems.CAP_SPARKLE.get(), 64)));
		this.register(new GenericRecipe("ass.caprad").setup(10, 100).outputItems(new ItemStack(ModBlocks.BLOCK_CAP_RAD.get(), 1))
				.inputItems(new ComparableStack(ModItems.CAP_RAD.get(), 64), new ComparableStack(ModItems.CAP_RAD.get(), 64)));
		this.register(new GenericRecipe("ass.capfritz").setup(10, 100).outputItems(new ItemStack(ModBlocks.BLOCK_CAP_FRITZ.get(), 1))
				.inputItems(new ComparableStack(ModItems.CAP_FRITZ.get(), 64), new ComparableStack(ModItems.CAP_FRITZ.get(), 64)));
		this.register(new GenericRecipe("ass.capkorl").setup(10, 100).outputItems(new ItemStack(ModBlocks.BLOCK_CAP_KORL.get(), 1))
				.inputItems(new ComparableStack(ModItems.CAP_KORL.get(), 64), new ComparableStack(ModItems.CAP_KORL.get(), 64)));

		// Машины
		this.register(new GenericRecipe("ass.shredder").setup(100, 100).outputItems(new ItemStack(ModBlocks.MACHINE_SHREDDER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4), new ComparableStack(ModItems.MOTOR.get(), 2))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4), new ComparableStack(ModItems.MOTOR.get(), 2)));
		this.register(new GenericRecipe("ass.assembler").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_ASSEMBLY_MACHINE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(new ItemStack(ModItems.CIRCUIT_BASIC.get(), 1))));
		this.register(new GenericRecipe("ass.chemplant").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CHEMICAL_PLANT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "pipes/copper")), 2), new ComparableStack(ModItems.PLATE_POLYMER.get(), 16), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(ModItems.COIL_TUNGSTEN.get(), 2), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 3), new TagStack(ItemTags.create(ResLocation("forge", "pipes/copper")), 2), new ComparableStack(ModItems.PLATE_POLYMER.get(), 16), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(ModItems.COIL_TUNGSTEN.get(), 2), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 3)));
		this.register(new GenericRecipe("ass.chemplantAlt").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CHEMICAL_PLANT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "pipes/copper")), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 5), new TagStack(ItemTags.create(ResLocation("forge", "pipes/copper")), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 2)));
		this.register(new GenericRecipe("ass.purex").setup(300, 100).outputItems(new ItemStack(ModBlocks.MACHINE_PUREX.get(), 1))
                .inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.PIPE_RUBBER.get(), 8),
                        new ComparableStack(ModItems.PLATE_CAST_LEAD.get(), 4),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 2),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.PIPE_RUBBER.get(), 12),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 3),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 2)));
		this.register(new GenericRecipe("ass.precass").setup(1_200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_PRECASS.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 8),
                        new ComparableStack(ModItems.INGOT_ZIRCONIUM.get(), 8),
                        new ComparableStack(ModItems.MOTOR.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_BOARD.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 4),
                        new ComparableStack(ModItems.INGOT_ZIRCONIUM.get(), 8),
                        new ComparableStack(ModItems.MOTOR.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_BOARD.get(), 8)));
		this.register(new GenericRecipe("ass.sal9000").setup(400, 1000).outputItems(new ItemStack(ModBlocks.MACHINE_SUPERCOMPUTER.get(), 1))
                .inputItems(new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 16),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 64),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 32),
                        new ComparableStack(ModItems.PIPE_COPPER.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 1))
                .inputItemsEx(new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 16),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 8),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 64),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 8)));
		this.register(new GenericRecipe("ass.centrifuge").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CENTRIFUGE.get(), 1))
				.inputItems(new ComparableStack(ModItems.CENTRIFUGE_ELEMENT.get(), 1), new TagStack(ItemTags.create(ResLocation("any_plastic")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.CENTRIFUGE_ELEMENT.get(), 1), new TagStack(ItemTags.create(ResLocation("any_plastic")), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 3), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/copper")), 4), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 1)));
		this.register(new GenericRecipe("ass.gascent").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_GAS_CENT.get(), 1))
				.inputItems(new ComparableStack(ModItems.CENTRIFUGE_ELEMENT.get(), 4), new TagStack(ItemTags.create(ResLocation("any_plastic")), 8), new ComparableStack(ModItems.INGOT_DESH.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8), new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.CENTRIFUGE_ELEMENT.get(), 4), new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 1), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 1)));
		this.register(new GenericRecipe("ass.arcfurnace").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_ARC_FURNACE_LARGE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_concrete")), 12), new TagStack(ItemTags.create(ResLocation("any_plastic")), 8), new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 8), new ComparableStack(ModItems.MACHINE_TRANSFORMER.get(), 1), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 1))
				.inputItemsEx(new TagStack(ItemTags.create(ResLocation("any_concrete")), 12), new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4), new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16), new ComparableStack(ModItems.MACHINE_TRANSFORMER.get(), 1), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 3)));

        this.register(new GenericRecipe("ass.acidizer").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CRYSTALLIZER.get(), 1))
         		.inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 2), new ComparableStack(ModItems.SHELL_TITANIUM.get(), 3), new ComparableStack(ModItems.INGOT_DESH.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 1), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 2))
         		.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 2), new ComparableStack(ModItems.SHELL_TITANIUM.get(), 3), new ComparableStack(ModItems.MOTOR.get(), 1), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 1)));

		this.register(new GenericRecipe("ass.electrolyzer").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_ELECTROLYSER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 16), new ComparableStack(ModItems.INGOT_RUBBER.get(), 8), new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16), new ComparableStack(ModItems.ARC_ELECTRODE_GRAPHITE.get(), 1), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4), new ComparableStack(ModItems.INGOT_RUBBER.get(), 8), new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16), new ComparableStack(ModItems.COIL_COPPER.get(), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 4)));

        this.register(new GenericRecipe("ass.rtg").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_RTG_GREY.get(), 1))
        		.inputItems(new ComparableStack(ModItems.RTG_UNIT.get(), 3), new ComparableStack(ModItems.PLATE_STEEL.get(), 4), new ComparableStack(ModItems.WIRE_FINE_RED_COPPER.get(), 16), new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4)));

		this.register(with528Pools(new GenericRecipe("ass.derrick").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_OIL_WELL.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 8),
                        new ComparableStack(ModItems.PLATE_CAST_COPPER.get(), 2),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 4),
                        new ComparableStack(ModItems.MOTOR.get(), 1),
                        new ComparableStack(ModItems.DRILL_TITANIUM.get(), 1))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 2),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 4),
                        new ComparableStack(ModItems.MOTOR.get(), 3),
                        new ComparableStack(ModItems.DRILL_TITANIUM.get(), 1)), "528.steel"));
		this.register(new GenericRecipe("ass.pumpjack").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_PUMPJACK.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 8), new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 8), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 12), new ComparableStack(ModItems.MOTOR_DESH.get(), 1), new ComparableStack(ModItems.DRILL_TITANIUM.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 12), new ComparableStack(ModItems.MOTOR_DESH.get(), 3), new ComparableStack(ModItems.DRILL_TITANIUM.get(), 1)));
		this.register(with528Pools(new GenericRecipe("ass.fracker").setup(600, 100).outputItems(new ItemStack(ModBlocks.MACHINE_FRACKING_TOWER.get(), 1))
                .inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 24),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 12),
                        new ComparableStack(ModBlocks.CONCRETE_SMOOTH.get(), 64),
                        new ComparableStack(ModItems.DRILL_TITANIUM.get()),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 2),
                        new ComparableStack(ModItems.PLATE_DESH.get(), 24),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 16))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 2),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 12),
                        new ComparableStack(ModBlocks.CONCRETE_SMOOTH.get(), 64),
                        new ComparableStack(ModItems.DRILL_TITANIUM.get()),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 5),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 4)), "528.plastic"));
        GenericRecipe flare = new GenericRecipe("ass.flarestack").setup(100, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4),
                        new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 4), new ComparableStack(ModItems.THERMO_ELEMENT.get(), 3))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 8),
                        new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4), new ComparableStack(ModItems.THERMO_ELEMENT.get(), 3))
                .outputItems(new ItemStack(ModItems.MACHINE_FLARE.get()));
        if (com.hbm.config.GeneralConfig.ENABLE_528) flare.setPools("528.plastic");
        register(flare);
		this.register(new GenericRecipe("ass.refinery").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_REFINERY.get(), 1))
				.inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 3), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 8), new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 12), new ComparableStack(ModItems.PLATE_POLYMER.get(), 8), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 3))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 12), new ComparableStack(ModItems.PLATE_POLYMER.get(), 8), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 5)));
		this.register(new GenericRecipe("ass.crackingtower").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CATALYTIC_CRACKER.get(), 1))
				.inputItems(new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 16), new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 6), new ComparableStack(ModItems.INGOT_DESH.get(), 12), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 2), new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 8), new TagStack(ItemTags.create(ResLocation("any_plastic")), 16), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 4)));
		this.register(new GenericRecipe("ass.radiolysis").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_RADIOLYSIS.get(), 1))
                .inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 4),
                        new ComparableStack(ModItems.PLATE_LEAD.get(), 12),
                        new ComparableStack(ModItems.PLATE_CAST_COPPER.get(), 4),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 8),
                        new ComparableStack(ModItems.THERMO_ELEMENT.get(), 8))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 2),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 4),
                        new ComparableStack(ModItems.PLATE_CAST_COPPER.get(), 4),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16),
                        new ComparableStack(ModItems.THERMO_ELEMENT.get(), 8)));
		this.register(with528Pools(new GenericRecipe("ass.coker").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_COKER.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 8),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 8),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 4),
                        new ComparableStack(ModItems.INGOT_NIOBIUM.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 8),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16),
                        new ComparableStack(ModItems.INGOT_NIOBIUM.get(), 4)), "528.rubber"));
		this.register(new GenericRecipe("ass.vaccumrefinery").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_VACUUM_DISTILL.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 16), new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 4), new ComparableStack(ModItems.SPHERE_STEEL.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 12), new ComparableStack(ModItems.MOTOR_DESH.get(), 3), new ComparableStack(ModItems.CIRCUIT_CHIP_BISMOID.get(), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get(), 2), new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 16), new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 3), new ComparableStack(ModItems.CIRCUIT_CHIP_BISMOID.get(), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 1)));
		this.register(new GenericRecipe("ass.reformer").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CATALYTIC_REFORMER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 8), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 8), new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 4), new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 8), new ComparableStack(ModItems.MOTOR.get(), 1), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 8), new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 16), new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 8), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 1)));
		this.register(new GenericRecipe("ass.hydrotreater").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_HYDROTREATER.get(), 1))
				.inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 8), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/copper")), 4), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 8), new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 4), new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 2), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 8), new ComparableStack(ModItems.MOTOR_DESH.get(), 2), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 8), new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 16), new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 8), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 1)));
		this.register(new GenericRecipe("ass.pyrooven").setup(300, 100).outputItems(new ItemStack(ModBlocks.MACHINE_PYRO_OVEN.get(), 1))
				.inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 16), new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 24), new TagStack(ItemTags.create(ResLocation("forge", "pipes/copper")), 12), new ComparableStack(ModItems.MOTOR_DESH.get(), 1), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get(), 6), new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 32), new ComparableStack(ModItems.INGOT_CFT.get(), 4), new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 4), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 2)));
		this.register(new GenericRecipe("ass.liquefactor").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_LIQUEFACTOR.get(), 1))
                .inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 12),
                        new TagStack(ModItemTags.ANY_TAR, 4),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 12),
                        new ComparableStack(ModItems.COIL_TUNGSTEN.get(), 8))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 1),
                        new TagStack(ModItemTags.ANY_TAR, 16),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 16)));
		this.register(new GenericRecipe("ass.solidifier").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_SOLIDIFIER.get(), 1))
                .inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.PLATE_ALUMINIUM.get(), 12),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 12),
                        new ComparableStack(ModItems.COIL_COPPER.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 1),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 16),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 16)));

		this.register(new GenericRecipe("ass.compressor").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_COMPRESSOR.get(), 1))
        		.inputItems(new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 8), new ComparableStack(ModItems.PLATE_COPPER.get(), 4), new ComparableStack(ModItems.SHELL_STEEL.get(), 2), new ComparableStack(ModItems.MOTOR.get(), 3), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 1))
        		.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 3), new ComparableStack(ModItems.SHELL_STEEL.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 3), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 3)));

		this.register(new GenericRecipe("ass.compactcompressor").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_COMPRESSOR_COMPACT.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 8), new ComparableStack(ModItems.SHELL_TITANIUM.get(), 4), new ComparableStack(ModItems.PIPE_COPPER.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 4), new ComparableStack(ModItems.PIPE_COPPER.get(), 16), new ComparableStack(ModItems.MOTOR.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 1)));

        this.register(new GenericRecipe("ass.epress").setup(100, 100).outputItems(new ItemStack(ModBlocks.MACHINE_EPRESS.get(), 1))
        		.inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 8), new TagStack(ModItemTags.ANY_RUBBER_INGOT, 4), new ComparableStack(ModItems.PART_GENERIC_PISTON_HYDRAULIC.get(), 2), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 1))
        		.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 1), new ComparableStack(ModItems.PART_GENERIC_PISTON_HYDRAULIC.get(), 4), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 4)));

		this.register(new GenericRecipe("ass.fel").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_FEL.get(), 1))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LITHIUM.get(), 1),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 64),
                        new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 12),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 16),
                        new ComparableStack(ModItems.PART_GENERIC_GLASS_POLARIZED.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 3),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 64),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 16),
                        new ComparableStack(ModItems.PART_GENERIC_GLASS_POLARIZED.get(), 4),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 3)));
		this.register(new GenericRecipe("ass.silex").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_SILEX.get(), 1))
                .inputItems(new ComparableStack(ModBlocks.GLASS_QUARTZ.get(), 16),
                        new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 8),
                        new ComparableStack(ModItems.INGOT_DESH.get(), 4),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 8),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 8))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 2),
                        new ComparableStack(ModBlocks.GLASS_QUARTZ.get(), 16),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16)));
		this.register(new GenericRecipe("ass.excavator").setup(200, 100).outputItems(new ItemStack(ModItems.MACHINE_EXCAVATOR.get(), 1))
				.inputItems(new ComparableStack(Blocks.STONE_BRICKS, 8), new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "ingots/iron")), 8), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 1)));
		this.register(new GenericRecipe("ass.drillsteel").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_STEEL.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 12), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 4)));
		this.register(new GenericRecipe("ass.drillsteeldiamond").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_STEEL_DIAMOND.get(), 1))
				.inputItems(new ComparableStack(new ItemStack(ModItems.DRILLBIT_STEEL.get(), 1)), new TagStack(ItemTags.create(ResLocation("forge", "dusts/diamond")), 16)));
		this.register(new GenericRecipe("ass.drilldura").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_HSS.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel")), 12), new TagStack(ItemTags.create(ResLocation("any_plastic")), 12), new TagStack(ItemTags.create(ResLocation("forge", "ingots/titanium")), 8)));
		this.register(new GenericRecipe("ass.drillduradiamond").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_HSS_DIAMOND.get(), 1))
				.inputItems(new ComparableStack(new ItemStack(ModItems.DRILLBIT_HSS.get(), 1)), new TagStack(ItemTags.create(ResLocation("forge", "dusts/diamond")), 24)));
		this.register(new GenericRecipe("ass.drilldesh").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_DESH.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/desh")), 16), new TagStack(ItemTags.create(ResLocation("forge", "ingots/rubber")), 12), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 4)));
		this.register(new GenericRecipe("ass.drilldeshdiamond").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_DESH_DIAMOND.get(), 1))
				.inputItems(new ComparableStack(new ItemStack(ModItems.DRILLBIT_DESH.get(), 1)), new TagStack(ItemTags.create(ResLocation("forge", "dusts/diamond")), 32)));
		this.register(new GenericRecipe("ass.drilltc").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_TCALLOY.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 20), new TagStack(ItemTags.create(ResLocation("forge", "ingots/desh")), 12), new TagStack(ItemTags.create(ResLocation("forge", "ingots/rubber")), 8)));
		this.register(new GenericRecipe("ass.drilltcdiamond").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_TCALLOY_DIAMOND.get(), 1))
				.inputItems(new ComparableStack(new ItemStack(ModItems.DRILLBIT_TCALLOY.get(), 1)), new TagStack(ItemTags.create(ResLocation("forge", "dusts/diamond")), 48)));
		this.register(new GenericRecipe("ass.drillferro").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_FERRO.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/ferrouranium")), 24), new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 12), new TagStack(ItemTags.create(ResLocation("forge", "ingots/bismuth")), 4)));
		this.register(new GenericRecipe("ass.drillferrodiamond").setup(100, 100).outputItems(new ItemStack(ModItems.DRILLBIT_FERRO_DIAMOND.get(), 1))
				.inputItems(new ComparableStack(new ItemStack(ModItems.DRILLBIT_FERRO.get(), 1)), new TagStack(ItemTags.create(ResLocation("forge", "dusts/diamond")), 56)));
		this.register(new GenericRecipe("ass.slopper").setup(200, 100).outputItems(new ItemStack(ModItems.MACHINE_ORE_SLOPPER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 8), new TagStack(ItemTags.create(ResLocation("forge", "pipes/copper")), 3), new ComparableStack(ModItems.MOTOR.get(), 3), new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 1)));
		this.register(new GenericRecipe("ass.mininglaser").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_MINING_LASER.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new ComparableStack(ModItems.SHELL_TITANIUM.get(), 4),
                        new ComparableStack(ModItems.PLATE_DURA_STEEL.get(), 4),
                        new ComparableStack(ModItems.CRYSTAL_REDSTONE.get(), 3),
                        new ComparableStack(Items.DIAMOND, 3),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 8),
                        new ComparableStack(ModItems.MOTOR.get(), 3))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
                        new ComparableStack(ModItems.PLATE_DURA_STEEL.get(), 4),
                        new ComparableStack(ModItems.CRYSTAL_REDSTONE.get(), 12),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 16),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 3)));
		this.register(new GenericRecipe("ass.teleporter").setup(100, 100).outputItems(new ItemStack(ModBlocks.MACHINE_TELEPORTER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 12), new TagStack(ItemTags.create(ResLocation("forge", "wires/gold")), 32), new ComparableStack(ModItems.ENTANGLEMENT_KIT.get(), 1), new ComparableStack(new ItemStack(ModItems.BATTERY_PACK_BATTERY_LITHIUM.get(), 1))));
		this.register(new GenericRecipe("ass.radar").setup(300, 100).outputItems(new ItemStack(ModBlocks.MACHINE_RADAR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12), new TagStack(ItemTags.create(ResLocation("rubber_ingots")), 12), new ComparableStack(ModItems.MAGNETRON.get(), 5), new ComparableStack(ModItems.MOTOR.get(), 1), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 8), new ComparableStack(ModItems.CRT_DISPLAY.get(), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 2), new ComparableStack(ModItems.MAGNETRON.get(), 16), new ComparableStack(ModItems.MOTOR.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 2), new ComparableStack(ModItems.CRT_DISPLAY.get(), 4)));
		this.register(new GenericRecipe("ass.radarlarge").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_RADAR_LARGE.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 6),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 4),
                        new TagStack(ModItemTags.ANY_RUBBER_INGOT, 24),
                        new ComparableStack(ModItems.MAGNETRON.get(), 16),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 4),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 8),
                        new TagStack(ModItemTags.ANY_RUBBER_INGOT, 24),
                        new ComparableStack(ModItems.MAGNETRON.get(), 16),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 3),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 6),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 4)));
		this.register(new GenericRecipe("ass.forcefield").setup(600, 100).outputItems(new ItemStack(ModBlocks.MACHINE_FORCEFIELD.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_DURA_STEEL.get(), 8),
                        new ComparableStack(ModItems.PLATE_DESH.get(), 4),
                        new ComparableStack(ModItems.COIL_GOLD_TORUS.get(), 6),
                        new ComparableStack(ModItems.COIL_MAGNETIZED_TUNGSTEN.get(), 12),
                        new ComparableStack(ModItems.MOTOR.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_RADIUS.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_HEALTH.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 4),
                        new ComparableStack(ModBlocks.MACHINE_TRANSFORMER.get(), 1)));
		this.register(new GenericRecipe("ass.strandcaster").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_STRAND_CASTER.get(), 1))
                .inputItems(new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16),
                        new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 6),
                        new ComparableStack(ModItems.PLATE_WELDED_COPPER.get(), 2),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 2),
                        new TagStack(ModItemTags.ANY_CONCRETE, 8))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 8),
                        new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new TagStack(ModItemTags.ANY_CONCRETE, 8)));
		this.register(new GenericRecipe("ass.assemfac").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_ASSEMBLY_FACTORY.get(), 1))
                .inputItems(new ComparableStack(ModItems.INGOT_DURA_STEEL.get(), 16),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 8),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16),
                        new ComparableStack(ModItems.INGOT_BORON.get(), 8),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.MOTOR.get(), 12),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 16))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 16),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16),
                        new ComparableStack(ModItems.INGOT_BORON.get(), 8),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.MOTOR.get(), 24),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 4)));
		this.register(new GenericRecipe("ass.chemfac").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CHEMICAL_FACTORY.get(), 1))
                .inputItems(new ComparableStack(ModItems.INGOT_DURA_STEEL.get(), 16),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 8),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 12),
                        new ComparableStack(ModItems.PIPE_COPPER.get(), 8),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 4),
                        new ComparableStack(ModItems.COIL_TUNGSTEN.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 16))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 16),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 12),
                        new ComparableStack(ModItems.PIPE_COPPER.get(), 16),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 16),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 4)));

		// Генераторы

        this.register(new GenericRecipe("ass.dieselgen").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_DIESEL.get(), 1))
        		.inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 1), new ComparableStack(ModItems.PLATE_CAST_COPPER.get(), 2), new ComparableStack(ModItems.COIL_COPPER.get(), 4))
        		.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 1), new ComparableStack(ModItems.PIPE_COPPER.get(), 2), new ComparableStack(ModItems.COIL_COPPER.get(), 4)));

		this.register(new GenericRecipe("ass.combustiongen").setup(300, 100).outputItems(new ItemStack(ModBlocks.MACHINE_COMBUSTION_ENGINE.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new ComparableStack(Items.COPPER_INGOT, 12),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 8),
                        ComparableStack.emptyFluidContainer((ItemFluidCanister) ModItems.FLUID_CANISTER.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 1))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 2),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 16),
                        ComparableStack.emptyFluidContainer((ItemFluidCanister) ModItems.FLUID_CANISTER.get(), 4),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 1)));
		this.register(new GenericRecipe("ass.pistonsetsteel").setup(200, 100).outputItems(new ItemStack(ModItems.PISTON_SET_STEEL.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 4),
                        new ComparableStack(ModItems.INGOT_TUNGSTEN.get(), 8),
                        new ComparableStack(ModItems.BOLT_TUNGSTEN.get(), 16)));
		this.register(new GenericRecipe("ass.pistonsetdura").setup(200, 100).outputItems(new ItemStack(ModItems.PISTON_SET_DURA.get(), 1))
                .inputItems(new ComparableStack(ModItems.INGOT_DURA_STEEL.get(), 24),
                        new ComparableStack(ModItems.PLATE_TITANIUM.get(), 8),
                        new ComparableStack(ModItems.INGOT_TUNGSTEN.get(), 8),
                        new ComparableStack(ModItems.BOLT_DURA_STEEL.get(), 16)));
		this.register(new GenericRecipe("ass.pistonsetdesh").setup(200, 100).outputItems(new ItemStack(ModItems.PISTON_SET_DESH.get(), 1))
                .inputItems(new ComparableStack(ModItems.INGOT_DESH.get(), 24),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 12),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 24),
                        new ComparableStack(ModItems.INGOT_TUNGSTEN.get(), 16),
                        new ComparableStack(ModItems.PIPE_DURA_STEEL.get(), 4)));
		this.register(new GenericRecipe("ass.pistonsetstar").setup(200, 100).outputItems(new ItemStack(ModItems.PISTON_SET_STARMETAL.get(), 1))
                .inputItems(new ComparableStack(ModItems.INGOT_STARMETAL.get(), 24),
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 16),
                        new ComparableStack(ModItems.PLATE_SATURNITE.get(), 24),
                        new ComparableStack(ModItems.INGOT_NIOBIUM.get(), 16),
                        new ComparableStack(ModItems.PIPE_DURA_STEEL.get(), 4)));
		this.register(new GenericRecipe("ass.turbofan").setup(300, 100).outputItems(new ItemStack(ModBlocks.MACHINE_TURBOFAN.get(), 1))
                .inputItems(new ComparableStack(ModItems.SHELL_TITANIUM.get(), 8),
                        new ComparableStack(ModItems.PIPE_DURA_STEEL.get(), 4),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 12),
                        new ComparableStack(ModItems.TURBINE_TUNGSTEN.get(), 1),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 12),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 3))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 3),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 16),
                        new ComparableStack(ModItems.TURBINE_TUNGSTEN.get(), 3),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 16),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 3)));
		this.register(new GenericRecipe("ass.gasturbine").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_TURBINEGAS.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 10), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 12),
						new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 4),
						new ComparableStack(ModItems.TURBINE_TUNGSTEN.get(), 1), new ComparableStack(ModItems.INGOT_RUBBER.get(), 12),
						new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 3))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
						new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 16), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 16),
						new ComparableStack(ModItems.TURBINE_TUNGSTEN.get(), 2),
						new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 3)));
		this.register(new GenericRecipe("ass.hephaestus").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_HEPHAESTUS.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 12), new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 24), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 24), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 4), new ComparableStack(ModItems.INGOT_RUBBER.get(), 12), new ComparableStack(ModBlocks.GLASS_QUARTZ.get(), 16))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4), new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 16), new ComparableStack(ModItems.INGOT_RUBBER.get(), 16), new ComparableStack(ModBlocks.GLASS_QUARTZ.get(), 16)));
		this.register(new GenericRecipe("ass.iturbine").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_INDUSTRIAL_TURBINE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16), new ComparableStack(ModItems.INGOT_RUBBER.get(), 4),
						new ComparableStack(ModItems.TURBINE_TITANIUM.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 4),
						new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 4), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 2))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
						new ComparableStack(ModItems.TURBINE_TITANIUM.get(), 3), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 16),
						new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 3)));

        this.register(new GenericRecipe("ass.leviturbine").setup(600, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CHUNGUS.get(), 1))
        		.inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 6), new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 16), new ComparableStack(ModItems.PLATE_TITANIUM.get(), 12), new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 16), new ComparableStack(ModItems.TURBINE_TUNGSTEN.get(), 5), new ComparableStack(ModItems.TURBINE_TITANIUM.get(), 3), new ComparableStack(ModItems.FLYWHEEL_BERYLLIUM.get(), 1), new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 48), new ComparableStack(ModItems.PLATE_DURA_STEEL.get(), 16), new ComparableStack(ModItems.PIPE_STEEL.get(), 16))
        		.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 8), new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 4), new ComparableStack(ModItems.TURBINE_TUNGSTEN.get(), 5), new ComparableStack(ModItems.TURBINE_TITANIUM.get(), 12), new ComparableStack(ModItems.FLYWHEEL_BERYLLIUM.get(), 1), new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 64)));

		this.register(new GenericRecipe("ass.radgen").setup(400, 100).outputItems(new ItemStack(ModBlocks.MACHINE_RADGEN.get(), 1)).setPools("discover.radgen")
                .inputItems(new ComparableStack(ModItems.INGOT_STEEL.get(), 8),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 32),
                        new ComparableStack(ModItems.COIL_MAGNETIZED_TUNGSTEN.get(), 6),
                        new ComparableStack(ModItems.WIRE_FINE_MAGNETIZED_TUNGSTEN.get(), 24),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 16),
                        new ComparableStack(ModItems.REACTOR_CORE.get(), 3),
                        new ComparableStack(ModItems.INGOT_STARMETAL.get(), 1),
                        new TagStack(ModItemTags.DYES_RED, 1))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 4),
                        new ComparableStack(ModItems.COIL_MAGNETIZED_TUNGSTEN.get(), 16),
                        new ComparableStack(ModItems.REACTOR_CORE.get(), 3),
                        new ComparableStack(ModItems.INGOT_STARMETAL.get(), 1),
                        new TagStack(ModItemTags.DYES_RED, 1),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 3)));

		// Конденсаторы пара
		this.register(new GenericRecipe("ass.hpcondenser").setup(600, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CONDENSER_POWERED.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 8),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_PLATE_WELDED, 4),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 16),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 3),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 24),
                        new ComparableStack(ItemFluidTank.createForFluid(Fluids.LUBRICANT.get()), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 4),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 5),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 24),
                        new ComparableStack(ItemFluidTank.createForFluid(Fluids.LUBRICANT.get()), 16)));

		// Батареи
		this.register(new GenericRecipe("ass.capacitorgold").setup(100, 100).outputItems(new ItemStack(ModItems.BATTERY_PACK_CAPACITOR_GOLD.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8),
						new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 16)));
		this.register(new GenericRecipe("ass.capacitorniobium").setup(100, 1_000).outputItems(new ItemStack(ModItems.BATTERY_PACK_CAPACITOR_NIOBIUM.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_plastic")), 12),
						new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/niobium")), 24)));
		this.register(new GenericRecipe("ass.capacitortantalum").setup(100, 10_000).outputItems(new ItemStack(ModItems.BATTERY_PACK_CAPACITOR_TANTALUM.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 16),
						new TagStack(ItemTags.create(ResLocation("forge", "ingots/tantalum")), 24)));
		this.register(new GenericRecipe("ass.capacitorbismuth").setup(100, 25_000).outputItems(new ItemStack(ModItems.BATTERY_PACK_CAPACITOR_BISMUTH.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 24),
						new TagStack(ItemTags.create(ResLocation("forge", "ingots/bismuth")), 24),
						new ComparableStack(new ItemStack(ModItems.CIRCUIT_CHIP_QUANTUM.get(), 1))));
		this.register(new GenericRecipe("ass.capacitorspark").setup(100, 100_000).outputItems(new ItemStack(ModItems.BATTERY_PACK_CAPACITOR_SPARK.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/cmb_steel")), 12),
						new ComparableStack(ModItems.POWDER_SPARK_MIX.get(), 32),
						new ComparableStack(ModItems.PELLET_CHARGED.get(), 32),
						new ComparableStack(new ItemStack(ModItems.CIRCUIT_CHIP_QUANTUM.get(), 16)))
				.inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), 8_000))
				.outputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 8_000)));

		// Резервуары
		this.register(new GenericRecipe("ass.tank").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_FLUIDTANK.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8), new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 4), new TagStack(ItemTags.create(ResLocation("any_tar")), 16)));
		this.register(new GenericRecipe("ass.bigasstank").setup(200, 100).outputItems(new ItemStack(ModBlocks.MACHINE_BIGASSTANK.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_PLATE_WELDED, 4),
                        new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 16))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 6),
                        new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 16),
                        new TagStack(ModItemTags.ANY_TAR, 16)));
		this.register(new GenericRecipe("ass.orbus").setup(300, 100).outputItems(new ItemStack(ModBlocks.MACHINE_ORBUS.get(), 1))
                .inputItems(new TagStack(ModItemTags.ANY_RESISTANTALLOY_PLATE_WELDED, 8),
                        new ComparableStack(ModItems.PLATE_CAST_SATURNITE.get(), 4),
                        new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 8),
                        new ComparableStack(ModItems.BATTERY_SC_POLONIUM.get(), 1))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 8),
                        new ComparableStack(ModItems.PLATE_CAST_SATURNITE.get(), 16),
                        new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 16),
                        new ComparableStack(ModItems.BATTERY_SC_POLONIUM.get(), 1)));

        this.register(new GenericRecipe("ass.cyclotron").setup(600, 100).outputItems(new ItemStack(ModBlocks.MACHINE_CYCLOTRON.get(), 1))
        		.inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LITHIUM.get(), 1), new ComparableStack(ModItems.WIRE_DENSE_NEODYMIUM.get(), 32), new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 16), new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 24), new TagStack(ModItemTags.ANY_RUBBER_INGOT, 24), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 16))
         		.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 8), new ComparableStack(ModItems.WIRE_DENSE_NEODYMIUM.get(), 32), new ComparableStack(ModItems.PLATE_WELDED_ALUMINIUM.get(), 16), new TagStack(ModItemTags.ANY_RUBBER_INGOT, 32), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 8)));

		this.register(with528Pools(new GenericRecipe("ass.beamline").setup(200, 100).outputItems(new ItemStack(ModBlocks.PA_BEAMLINE.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 8), new ComparableStack(ModItems.PLATE_COPPER.get(), 16), new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 4), new ComparableStack(ModItems.PLATE_COPPER.get(), 16), new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 4)), "528.chip_quantum"));
		this.register(with528Pools(new GenericRecipe("ass.rfc").setup(400, 100).outputItems(new ItemStack(ModBlocks.PA_RFC.get(), 1))
                .inputItems(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 3), new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 16), new ComparableStack(ModItems.PLATE_COPPER.get(), 64), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16), new ComparableStack(ModItems.MAGNETRON.get(), 16))
                .inputItemsEx(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 4), new ComparableStack(ModItems.PLATE_COPPER.get(), 64), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 4), new ComparableStack(ModItems.MAGNETRON.get(), 16)), "528.chip_quantum"));
		this.register(with528Pools(new GenericRecipe("ass.quadrupole").setup(400, 100).outputItems(new ItemStack(ModBlocks.PA_QUADRUPOLE.get(), 1))
                .inputItems(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 1), new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 16), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 1))
                .inputItemsEx(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 1), new ComparableStack(ModItems.ITEM_EXPENSIVE_CMB_TUBES.get(), 2), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 4), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 1)), "528.chip_quantum"));
		this.register(with528Pools(new GenericRecipe("ass.dipole").setup(400, 100).outputItems(new ItemStack(ModBlocks.PA_DIPOLE.get(), 1))
                .inputItems(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 2), new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 16), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 32), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4))
                .inputItemsEx(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 2), new ComparableStack(ModItems.ITEM_EXPENSIVE_CMB_TUBES.get(), 2), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 4), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 1)), "528.chip_quantum"));
		this.register(with528Pools(new GenericRecipe("ass.source").setup(400, 100).outputItems(new ItemStack(ModBlocks.PA_SOURCE.get(), 1))
                .inputItems(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 3), new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 16), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16), new ComparableStack(ModItems.MAGNETRON.get(), 16), new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 1))
                .inputItemsEx(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_CMB_TUBES.get(), 8), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 8), new ComparableStack(ModItems.MAGNETRON.get(), 16), new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 4)), "528.chip_quantum"));
		this.register(with528Pools(new GenericRecipe("ass.detector").setup(400, 100).outputItems(new ItemStack(ModBlocks.PA_DETECTOR.get(), 1))
                .inputItems(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 3), new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 24), new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 16), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16), new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 4))
                .inputItemsEx(new ComparableStack(ModBlocks.PA_BEAMLINE.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_CMB_TUBES.get(), 8), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 8), new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 64), new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 8)), "528.chip_quantum"));
		this.register(new GenericRecipe("ass.pagold").setup(400, 100).outputItems(new ItemStack(ModItems.PA_COIL_GOLD.get(), 1)).inputItems(new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 64), new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 64)));
		this.register(new GenericRecipe("ass.panbti").setup(400, 100).outputItems(new ItemStack(ModItems.PA_COIL_NIOBIUM.get(), 1)).inputItems(new ComparableStack(ModItems.WIRE_DENSE_NIOBIUM.get(), 64), new ComparableStack(ModItems.WIRE_DENSE_TITANIUM.get(), 64)));
		this.register(new GenericRecipe("ass.pabscco").setup(400, 100).outputItems(new ItemStack(ModItems.PA_COIL_BSCCO.get(), 1)).inputItems(new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 64), new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 64)));
		this.register(new GenericRecipe("ass.pachlorophyte").setup(400, 100).outputItems(new ItemStack(ModItems.PA_COIL_CHLOROPHYTE.get(), 1)).inputItems(new ComparableStack(ModItems.WIRE_DENSE_COPPER.get(), 64), new ComparableStack(ModItems.WIRE_DENSE_COPPER.get(), 64), new ComparableStack(ModItems.POWDER_CHLOROPHYTE.get(), 16)));
		this.register(with528Pools(new GenericRecipe("ass.exposurechamber").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.MACHINE_EXPOSURE_CHAMBER.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_CAST_ALUMINIUM.get(), 12),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 4),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 12),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 32),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 2),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4),
                        new ComparableStack(ModItems.BATTERY_PACK_CAPACITOR_TANTALUM.get(), 1),
                        new ComparableStack(ModBlocks.GLASS_QUARTZ.get(), 16))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 8),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 24),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 2)),
                "528.chip_quantum"));

		// Исследовательский реактор
		this.register(new GenericRecipe("ass.pileblock").setup(20, 250)
                .outputItems(new ItemStack(ModBlocks.PILE_BRICK.get(), 1))
                .inputItems(new TagStack(net.minecraft.tags.ItemTags.PLANKS, 1),
                        new ComparableStack(ModItems.INGOT_GRAPHITE.get(), 2), new ComparableStack(ModItems.BOLT_STEEL.get(), 2))
                .inputItemsEx(new TagStack(net.minecraft.tags.ItemTags.PLANKS, 1),
                        new ComparableStack(ModItems.INGOT_GRAPHITE.get(), 8), new ComparableStack(ModItems.PLATE_STEEL.get(), 1)));

		// Реакторы
		this.register(new GenericRecipe("ass.cirnox").setup(600, 100).outputItems(new ItemStack(ModBlocks.REACTOR_ZIRNOX.get(), 1))
                .inputItems(new ComparableStack(ModItems.SHELL_STEEL.get(), 4),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 8),
                        new ComparableStack(ModItems.INGOT_BORON.get(), 8),
                        new ComparableStack(ModItems.INGOT_GRAPHITE.get(), 16),
                        new TagStack(ModItemTags.ANY_RUBBER_INGOT, 16),
                        new TagStack(ModItemTags.ANY_CONCRETE, 16),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 4),
                        new ComparableStack(ModItems.INGOT_GRAPHITE.get(), 16),
                        new TagStack(ModItemTags.ANY_RUBBER_INGOT, 16),
                        new TagStack(ModItemTags.ANY_CONCRETE, 16),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 2)));

        this.register(with528Pools(new GenericRecipe("ass.rbmk").setup(100, 100)
                .outputItems(new ItemStack(ModBlocks.RBMK_BLANK.get()))
                .inputItems(new ComparableStack(ModBlocks.CONCRETE_ASBESTOS.get(), 4),
                        new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 2),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 4),
                        new TagStack(ModItemTags.ANY_RUBBER_INGOT, 2))
                .inputItemsEx(new ComparableStack(ModBlocks.CONCRETE_ASBESTOS.get(), 4),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 1),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 16)), "528.ferrouranium"));

        this.register(with528Pools(new GenericRecipe("ass.rbmkautoloader").setup(100, 100)
                .outputItems(new ItemStack(ModBlocks.RBMK_AUTOLOADER.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 4),
                        new ComparableStack(ModItems.PLATE_CAST_LEAD.get(), 4),
                        new ComparableStack(ModItems.INGOT_BORON.get(), 4),
                        new ComparableStack(ModItems.MOTOR.get(), 3))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 1),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 3)), "528.ferrouranium"));

		// PWR
		this.register(new GenericRecipe("ass.pwrfuel").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_FUEL.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 4), new ComparableStack(ModItems.PLATE_WELDED_ZIRCONIUM.get(), 2))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 1), new ComparableStack(ModItems.PLATE_WELDED_ZIRCONIUM.get(), 2)));
		this.register(new GenericRecipe("ass.pwrcontrol").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_CONTROL.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 2), new ComparableStack(ModItems.INGOT_BORON.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 1))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 1), new ComparableStack(ModItems.INGOT_BORON.get(), 4), new ComparableStack(ModItems.MOTOR.get(), 1)));
		this.register(new GenericRecipe("ass.pwrchannel").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_CHANNEL.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 4)));
		this.register(new GenericRecipe("ass.pwrheatex").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_HEATEX.get(), 4))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/copper")), 4), new ComparableStack(ModItems.MOTOR.get(), 1))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/copper")), 4))
                .inputFluidsEx(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 4_000, 0)));
		this.register(new GenericRecipe("ass.pwrheatsink").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_HEATSINK.get(), 4))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/bismuth_bronze")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/copper")), 4))
                .inputItemsEx(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/bismuth_bronze")), 4), new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 1)));
		this.register(new GenericRecipe("ass.pwrreflector").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_REFLECTOR.get(), 4))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 2), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 1), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 16)));
		this.register(new GenericRecipe("ass.pwrreflectoralt").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_REFLECTOR.get(), 4))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 2), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 16))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_STEEL_PLATING.get(), 1), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 32)));
		this.register(new GenericRecipe("ass.pwrcasing").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_CASING.get(), 4))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 4), new TagStack(ItemTags.create(ResLocation("any_concrete")), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 1), new TagStack(ItemTags.create(ResLocation("any_concrete")), 4)));
		this.register(new GenericRecipe("ass.pwrcontroller").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_CONTROLLER.get(), 1))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 4), new TagStack(ItemTags.create(ResLocation("forge", "ingots/rubber")), 4), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 1), new ComparableStack(ModItems.ITEM_EXPENSIVE_CIRCUIT.get(), 3)));
		this.register(new GenericRecipe("ass.pwrport").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_PORT.get(), 4))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 4), new TagStack(ItemTags.create(ResLocation("any_concrete")), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 1), new TagStack(ItemTags.create(ResLocation("any_concrete")), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 4)));
		this.register(new GenericRecipe("ass.pwrneutronsource").setup(200, 500).outputItems(new ItemStack(ModBlocks.PWR_NEUTRON_SOURCE.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_WELDED_ZIRCONIUM.get(), 1), new ComparableStack(ModItems.BILLET_RA226BE.get(), 3))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_LEAD_PLATING.get(), 1), new ComparableStack(ModItems.PLATE_WELDED_ZIRCONIUM.get(), 1), new ComparableStack(ModItems.BILLET_RA226BE.get(), 3)));

		// Термоядерный реактор

        this.register(with528Pools(new GenericRecipe("ass.fusioncore").setup(600, 100)
                .outputItems(new ItemStack(ModBlocks.FUSION_TORUS.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_welded")), 8),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 32),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 8),
                        new ComparableStack(ModItems.DRIVE_FLASH_PARTICLESIM.get(), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get(), 4),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 8),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get()),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 8),
                        new ComparableStack(ModItems.DRIVE_FLASH_PARTICLESIM.get(), 16)), "528.tcalloy"));




        // В порте тор размещает корпус целиком. Рецепты отдельных деталей ручной сборки 1.7.10 исключены.

		this.register(new GenericRecipe("ass.fusionklystron").setup(300, 100).outputItems(new ItemStack(ModBlocks.FUSION_KLYSTRON.get(), 1))
				.inputItems(new ComparableStack(ModItems.PLATE_WELDED_TUNGSTEN.get(), 4), new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_cast")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 32), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16), new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 8), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 2))
				.inputItemsEx(new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 32), new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 8), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 1)));
		this.register(new GenericRecipe("ass.fusioncollector").setup(300, 100).outputItems(new ItemStack(ModBlocks.FUSION_COLLECTOR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_cast")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16), new ComparableStack(ModItems.INGOT_GRAPHITE.get(), 16), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 2), new ComparableStack(ModItems.INGOT_GRAPHITE.get(), 64), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 4)));
		this.register(new GenericRecipe("ass.fusionbreeder").setup(300, 100).outputItems(new ItemStack(ModBlocks.FUSION_BREEDER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_cast")), 4), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 4), new ComparableStack(ModItems.INGOT_BORON.get(), 16), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 4), new ComparableStack(ModItems.INGOT_BORON.get(), 64), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 4)));
		this.register(new GenericRecipe("ass.fusionboiler").setup(300, 100).outputItems(new ItemStack(ModBlocks.FUSION_BOILER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_cast")), 16), new ComparableStack(ModItems.SHELL_COPPER.get(), 16), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 8), new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 8), new ComparableStack(ModItems.ITEM_EXPENSIVE_HEAVY_FRAME.get(), 8), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 16)));
		this.register(with528Pools(new GenericRecipe("ass.fusionmhdt").setup(1_200, 100).outputItems(new ItemStack(ModBlocks.FUSION_MHDT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_welded")), 16), new ComparableStack(ModItems.PLATE_WELDED_COPPER.get(), 64), new TagStack(ItemTags.create(ResLocation("any_bismoid_plate_cast")), 16), new ComparableStack(ModItems.WIRE_DENSE_SCHRABIDIUM.get(), 64), new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 16), new TagStack(ItemTags.create(ResLocation("any_bismoid_plate_cast")), 32), new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 8)), "528.chlorophyte"));
		this.register(new GenericRecipe("ass.fusioncoupler").setup(300, 100).outputItems(new ItemStack(ModBlocks.FUSION_COUPLER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_welded")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 32), new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 16), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 4), new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 2)));
		this.register(with528Pools(new GenericRecipe("ass.fusionplasmaforge").setup(1_200, 100).outputItems(new ItemStack(ModBlocks.FUSION_PLASMA_FORGE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_welded")), 8), new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 32), new TagStack(ItemTags.create(ResLocation("any_bismoid_plate_cast")), 16), new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 4))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 16), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 16), new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 32), new ComparableStack(ModItems.ITEM_EXPENSIVE_COMPUTER.get(), 4)), "528.chlorophyte"));

		// WATZ
		this.register(new GenericRecipe("ass.watzrod").setup(200, 100).outputItems(new ItemStack(ModBlocks.WATZ_ELEMENT.get(), 3))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 2), new TagStack(ItemTags.create(ResLocation("forge", "ingots/zirconium")), 2), new TagStack(ItemTags.create(ResLocation("forge", "ingots/saturnite")), 2), new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 4))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 8), new ComparableStack(ModItems.PLATE_CAST_SATURNITE.get(), 3), new ComparableStack(ModItems.PLATE_CAST_ZIRCONIUM.get(), 3)));
		this.register(new GenericRecipe("ass.watzcooler").setup(200, 100).outputItems(new ItemStack(ModBlocks.WATZ_COOLER.get(), 3))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 2), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/copper")), 4), new ComparableStack(ModItems.INGOT_RUBBER.get(), 2))
				.inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 3), new ComparableStack(ModItems.ITEM_EXPENSIVE_PLASTIC.get(), 4)));
		this.register(new GenericRecipe("ass.watzcasing").setup(100, 100).outputItems(new ItemStack(ModBlocks.WATZ_END.get(), 3))
                .inputItems(new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_welded"))), new ComparableStack(ModItems.INGOT_BORON.get(), 3), new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 2))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 6), new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_welded"))), new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 2)));

		// Улучшения
		if(no528) {
			this.register(new GenericRecipe("ass.overdrive1").setup(200, 100).outputItems(new ItemStack(ModItems.UPGRADE_OVERDRIVE_1.get(), 1))
					.inputItems(new ComparableStack(ModItems.UPGRADE_SPEED_3.get(), 1), new ComparableStack(ModItems.UPGRADE_EFFECT_3.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "ingots/saturnite")), 16), new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 16), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 16))));
			this.register(new GenericRecipe("ass.overdrive2").setup(600, 100).outputItems(new ItemStack(ModItems.UPGRADE_OVERDRIVE_2.get(), 1))
					.inputItems(new ComparableStack(ModItems.UPGRADE_OVERDRIVE_1.get(), 1), new ComparableStack(ModItems.UPGRADE_SPEED_3.get(), 1), new ComparableStack(ModItems.UPGRADE_EFFECT_3.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "ingots/saturnite")), 16), new ComparableStack(ModItems.INGOT_CFT.get(), 8), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CAPACITOR_BOARD.get(), 16))));
			this.register(new GenericRecipe("ass.overdrive3").setup(1_200, 100).outputItems(new ItemStack(ModItems.UPGRADE_OVERDRIVE_3.get(), 1))
					.inputItems(new ComparableStack(ModItems.UPGRADE_OVERDRIVE_2.get(), 1), new ComparableStack(ModItems.UPGRADE_SPEED_3.get(), 1), new ComparableStack(ModItems.UPGRADE_EFFECT_3.get(), 1), new TagStack(ItemTags.create(ResLocation("assembly/any_bismoidbronze_ingot")), 16), new ComparableStack(ModItems.INGOT_CFT.get(), 16), new ComparableStack(new ItemStack(ModItems.CIRCUIT_BISMOID.get(), 16))));
		}

		// Предметы призыва мобов
		this.register(new GenericRecipe("ass.chopper").setup(1_200, 100).outputItems(new ItemStack(ModItems.SPAWN_CHOPPER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/cmb_steel")), 24), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 32), new TagStack(ItemTags.create(ResLocation("forge", "wires/magnetized_tungsten")), 48), new ComparableStack(ModItems.MOTOR_DESH.get(), 5), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 1))));
		this.register(new GenericRecipe("ass.ballsotron").setup(1200, 100).outputItems(new ItemStack(ModItems.SPAWN_WORM.get(), 1))
				.inputItems(new ComparableStack(ModItems.PLATE_WELDED_TITANIUM.get(), 32), new ComparableStack(ModItems.INGOT_RUBBER.get(), 64), new ComparableStack(ModItems.MOTOR.get(), 64), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 64), new TagStack(ItemTags.create(ResLocation("forge", "blocks/uranium")), 10), new ComparableStack(ModItems.MECH_KEY.get(), 1)));

		// Детали оружия
		this.register(new GenericRecipe("ass.clusterpellets").setup(50, 100).outputItems(new ItemStack(ModItems.PELLET_CLUSTER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 4), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 1)));
		this.register(new GenericRecipe("ass.buckshot").setup(50, 100).outputItems(new ItemStack(ModItems.PELLET_BUCKSHOT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/lead")), 6)));

		// Бомбы
		this.register(new GenericRecipe("ass.minenaval").setup(300, 100).outputItems(new ItemStack(ModBlocks.MINE_NAVAL.get(), 1))
				.inputItems(new ComparableStack(ModItems.SPHERE_STEEL.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 3), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 1)), new TagStack(ItemTags.create(ResLocation("any_plasticexplosive_ingot")), 24)));
        this.register(with528Pools(new GenericRecipe("ass.gadget").setup(300, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_GADGET.get()))
                .inputItems(new ComparableStack(ModItems.SPHERE_STEEL.get(), 1),
                        new ComparableStack(ModItems.FINS_FLAT.get(), 2),
                        new ComparableStack(ModItems.PEDESTAL_STEEL.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 3),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/gray")), 8)),
                "528.controller"));
        this.register(with528Pools(new GenericRecipe("ass.littleboy").setup(300, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_BOY.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 2),
                        new ComparableStack(ModItems.FINS_SMALL_STEEL.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 2),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/blue")), 4)),
                "528.controller"));
		this.register(with528Pools(new GenericRecipe("ass.fatman").setup(300, 100).outputItems(new ItemStack(ModBlocks.NUKE_MAN.get(), 1))
				.inputItems(new ComparableStack(ModItems.SPHERE_STEEL.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 2), new ComparableStack(ModItems.FINS_BIG_STEEL.get(), 1), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CONTROLLER.get(), 3)), new TagStack(ItemTags.create(ResLocation("forge", "dyes/yellow")), 6))
				, "528." + "controller"));
        this.register(with528Pools(new GenericRecipe("ass.ivymike").setup(600, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_MIKE.get()))
                .inputItems(new ComparableStack(ModItems.SPHERE_STEEL.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 4),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 8),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/light_gray")), 16)),
                "528.controller"));
        this.register(with528Pools(new GenericRecipe("ass.tsarbomba").setup(1_200, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_TSAR.get()))
                .inputItems(new ComparableStack(ModItems.SPHERE_STEEL.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("forge", "shells/titanium")), 6),
                        new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 2),
                        new ComparableStack(ModItems.FINS_TRI_STEEL.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 16),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/black")), 8)),
                "528.controller"));
        this.register(with528Pools(new GenericRecipe("ass.ninadidnothingwrong").setup(300, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_PROTOTYPE.get()))
                .inputItems(new ComparableStack(ModItems.DYSFUNCTIONAL_REACTOR.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 2),
                        new ComparableStack(ModItems.INGOT_EUPHEMIUM.get(), 3),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 8)),
                "528.controller"));
        this.register(with528Pools(new GenericRecipe("ass.fleija").setup(300, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_FLEIJA.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 1),
                        new ComparableStack(ModItems.FINS_QUAD_TITANIUM.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/white")), 4)),
                "528.controller"));
        this.register(with528Pools(new GenericRecipe("ass.solinium").setup(300, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_SOLINIUM.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 2),
                        new ComparableStack(ModItems.FINS_QUAD_TITANIUM.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/gray")), 8)),
                "528.controller"));
		this.register(with528Pools(new GenericRecipe("ass.n2mine").setup(200, 100).outputItems(new ItemStack(ModBlocks.NUKE_N2.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "wires/magnetized_tungsten")), 12), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CONTROLLER.get(), 2)), new TagStack(ItemTags.create(ResLocation("forge", "dyes/green")), 8))
				, "528." + "controller"));
        this.register(with528Pools(new GenericRecipe("ass.balefirebomb").setup(400, 100)
                .outputItems(new ItemStack(ModBlocks.NUKE_FSTBMB.get()))
                .inputItems(new ComparableStack(ModItems.SPHERE_STEEL.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("forge", "shells/titanium")), 6),
                        new ComparableStack(ModItems.FINS_BIG_STEEL.get(), 1),
                        new ComparableStack(ModItems.POWDER_MAGIC.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 4),
                        new TagStack(ItemTags.create(ResLocation("forge", "dyes/gray")), 8)),
                "528.controller"));
		this.register(with528Pools(new GenericRecipe("ass.customnuke").setup(300, 100).outputItems(new ItemStack(ModBlocks.NUKE_CUSTOM.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 2), new ComparableStack(ModItems.FINS_SMALL_STEEL.get(), 1), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 8)), new TagStack(ItemTags.create(ResLocation("forge", "dyes/gray")), 4))
				, "528." + "controller"));
		this.register(new GenericRecipe("ass.levibomb").setup(200, 100).outputItems(new ItemStack(ModBlocks.FLOAT_BOMB.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 12), new TagStack(ItemTags.create(ResLocation("forge", "nuggets/schrabidium")), 3), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 4)), new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/gold")), 8)));
        this.register(new GenericRecipe("ass.endobomb").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.THERM_ENDO.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 12),
                        new ComparableStack(ModItems.POWDER_ICE.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
                        new ComparableStack(ModItems.COIL_GOLD.get(), 4)));
        this.register(new GenericRecipe("ass.exobomb").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.THERM_EXO.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 12),
                        new TagStack(ItemTags.create(ResLocation("forge", "dusts/red_phosphorus")), 32),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
                        new ComparableStack(ModItems.COIL_GOLD.get(), 4)));

		// Детали бомб
		this.register(new GenericRecipe("ass.explosivelenses1").setup(400, 100).outputItems(new ItemStack(ModItems.EARLY_EXPLOSIVE_LENSES.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 8), new ComparableStack(ModBlocks.DET_CORD.get(), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/saturnite")), 2), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 20), new TagStack(ItemTags.create(ResLocation("any_plastic")), 4)));
		this.register(new GenericRecipe("ass.explosivelenses2").setup(400, 100).outputItems(new ItemStack(ModItems.EXPLOSIVE_LENSES.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 8), new TagStack(ItemTags.create(ResLocation("any_plasticexplosive_ingot")), 4), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 2), new ComparableStack(ModItems.BALL_TATB.get(), 16), new TagStack(ItemTags.create(ResLocation("forge", "ingots/rubber")), 2)));
		this.register(new GenericRecipe("ass.wiring").setup(200, 100).outputItems(new ItemStack(ModItems.GADGET_WIREING.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "wires/gold")), 24)));
		this.register(new GenericRecipe("ass.core1").setup(1_200, 100).outputItems(new ItemStack(ModItems.GADGET_CORE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/plutonium239")), 7), new TagStack(ItemTags.create(ResLocation("forge", "nuggets/uranium238")), 3)));
		this.register(new GenericRecipe("ass.boyshield").setup(200, 100).outputItems(new ItemStack(ModItems.BOY_SHIELDING.get(), 1))
				.inputItems(new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 12), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 4)));
		this.register(new GenericRecipe("ass.boytarget").setup(200, 100).outputItems(new ItemStack(ModItems.BOY_TARGET.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/uranium235")), 18)));
		this.register(new GenericRecipe("ass.boybullet").setup(200, 100).outputItems(new ItemStack(ModItems.BOY_BULLET.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/uranium235")), 9)));
		this.register(new GenericRecipe("ass.boypropellant").setup(200, 100).outputItems(new ItemStack(ModItems.BOY_PROPELLANT.get(), 1))
				.inputItems(new ComparableStack(ModItems.CORDITE.get(), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/iron")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 4), new TagStack(ItemTags.create(ResLocation("forge", "wires/red_copper")), 4)));
		this.register(new GenericRecipe("ass.boyigniter").setup(200, 100).outputItems(new ItemStack(ModItems.BOY_IGNITER.get(), 1))
				.inputItems(new ComparableStack(ModItems.SHELL_ALUMINIUM.get(), 3), new ComparableStack(ModItems.PLATE_CAST_DURA.get(), 1),
						new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1), new ComparableStack(ModItems.WIRE_FINE_RED_COPPER.get(), 16)));
		this.register(new GenericRecipe("ass.manigniter").setup(200, 100).outputItems(new ItemStack(ModItems.MAN_IGNITER.get(), 1))
				.inputItems(new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 3)), new TagStack(ItemTags.create(ResLocation("forge", "wires/gold")), 24)));
		this.register(new GenericRecipe("ass.mancore").setup(1_200, 100).outputItems(new ItemStack(ModItems.MAN_CORE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/plutonium239")), 8), new TagStack(ItemTags.create(ResLocation("forge", "nuggets/beryllium")), 2)));
		this.register(new GenericRecipe("ass.mikecore").setup(1200, 100).outputItems(new ItemStack(ModItems.MIKE_CORE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/uranium")), 24), new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 6)));
		this.register(new GenericRecipe("ass.mikedeut").setup(600, 100).outputItems(new ItemStack(ModItems.MIKE_DEUT.get(), 1))
				.inputItems(new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 16)));
		this.register(new GenericRecipe("ass.mikecooler").setup(300, 100).outputItems(new ItemStack(ModItems.MIKE_COOLING_UNIT.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 8), new ComparableStack(ModItems.COIL_COPPER.get(), 5), new ComparableStack(ModItems.COIL_TUNGSTEN.get(), 5), new ComparableStack(ModItems.MOTOR.get(), 2)));
		this.register(new GenericRecipe("ass.fleijaigniter").setup(200, 100).outputItems(new ItemStack(ModItems.FLEIJA_IGNITER.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 6),
						new ComparableStack(ModItems.WIRE_FINE_SCHRABIDIUM.get(), 2),
						new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1)));
		this.register(new GenericRecipe("ass.fleijacore").setup(600, 100).outputItems(new ItemStack(ModItems.FLEIJA_CORE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/uranium235")), 8),
						new ComparableStack(ModItems.NUGGET_NEPTUNIUM.get(), 2),
						new TagStack(ItemTags.create(ResLocation("forge", "nuggets/beryllium")), 4),
						new ComparableStack(ModItems.COIL_COPPER.get(), 2)));
		this.register(new GenericRecipe("ass.fleijacharge").setup(300, 100).outputItems(new ItemStack(ModItems.FLEIJA_PROPELLANT.get(), 1))
				.inputItems(new TagStack(ModItemTags.ANY_HIGHEXPLOSIVE, 3),
						new TagStack(ItemTags.create(ResLocation("forge", "plates/schrabidium")), 8)));
		this.register(new GenericRecipe("ass.soliniumigniter").setup(200, 100)
				.outputItems(new ItemStack(ModItems.SOLINIUM_IGNITER.get()))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 4),
						new ComparableStack(ModItems.WIRE_FINE_RED_COPPER.get(), 8),
						new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
						new ComparableStack(ModItems.COIL_GOLD.get(), 1)));
		this.register(new GenericRecipe("ass.soliniumcore").setup(600, 100)
				.outputItems(new ItemStack(ModItems.SOLINIUM_CORE.get()))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "nuggets/solinium")), 9),
						new ComparableStack(ModItems.NUGGET_EUPHEMIUM.get(), 1)));
		this.register(new GenericRecipe("ass.soliniumcharge").setup(300, 100)
				.outputItems(new ItemStack(ModItems.SOLINIUM_PROPELLANT.get()))
				.inputItems(new TagStack(ModItemTags.ANY_HIGHEXPLOSIVE, 3),
						new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 2),
						new ComparableStack(ModItems.PLATE_POLYMER.get(), 6),
						new ComparableStack(ModItems.WIRE_FINE_TUNGSTEN.get(), 6),
						new ComparableStack(ModItems.BIOMASS_COMPRESSED.get(), 4)));

		// Турели
		this.register(with528Pools(new GenericRecipe("ass.turretchekhov").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_CHEKHOV.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 16),
                        new ComparableStack(ModItems.MOTOR.get(), 3),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 3),
                        new ComparableStack(ModItems.GUN_MECHANISM_GUNMETAL.get(), 3),
                        new ComparableStack(ModBlocks.CRATE_IRON.get(), 1),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.bmg"));
		this.register(with528Pools(new GenericRecipe("ass.turretfriendly").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_FRIENDLY.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 16),
                        new ComparableStack(ModItems.MOTOR.get(), 3),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 1),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 3),
                        new ComparableStack(ModItems.GUN_MECHANISM_GUNMETAL.get(), 1),
                        new ComparableStack(ModBlocks.CRATE_IRON.get(), 1),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.bmg"));
		this.register(with528Pools(new GenericRecipe("ass.turretjeremy").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_JEREMY.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 16),
                        new ComparableStack(ModItems.MOTOR.get(), 2),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 1),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 3),
                        new ComparableStack(ModItems.GUN_MECHANISM_WEAPON_STEEL.get(), 3),
                        new ComparableStack(ModBlocks.CRATE_STEEL.get(), 1),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.bmg"));
		this.register(with528Pools(new GenericRecipe("ass.turrettauon").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_TAUON.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_CAPACITOR_NIOBIUM.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 16),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4),
                        new ComparableStack(ModItems.MOTOR.get(), 2),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 1),
                        new ComparableStack(Items.COPPER_INGOT, 32),
                        new ComparableStack(ModItems.GUN_MECHANISM_SATURNITE.get(), 3),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.bmg"));
		this.register(with528Pools(new GenericRecipe("ass.turretrichard").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_RICHARD.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 16),
                        new ComparableStack(ModItems.MOTOR.get(), 2),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 2),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 8),
                        new ComparableStack(ModItems.GUN_MECHANISM_WEAPON_STEEL.get(), 3),
                        new ComparableStack(ModBlocks.CRATE_STEEL.get(), 1),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.bmg"));
        this.register(new GenericRecipe("ass.repair_edwin").setupNamed(100, 100)
                .inputItems(new ComparableStack(ModItems.TURRET_SENTRY_DAMAGED.get()),
                        new ComparableStack(ModItems.MOTOR.get()), new ComparableStack(ModItems.CIRCUIT_BASIC.get()),
                        new ComparableStack(ModItems.CRT_DISPLAY.get()))
                .outputItems(new ItemStack(ModItems.TURRET_SENTRY.get())));

        this.register(with528Pools(new GenericRecipe("ass.repair_howard").setupNamed(200, 100)
                .inputItems(new ComparableStack(ModItems.TURRET_HOWARD_DAMAGED.get()),
                        new ComparableStack(ModItems.MOTOR.get()), new ComparableStack(ModItems.MOTOR_DESH.get()),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 2),
                        new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get()),
                        new ComparableStack(ModItems.CRT_DISPLAY.get()))
                .outputItems(new ItemStack(ModItems.TURRET_HOWARD.get())), "528.bmg"));

		this.register(with528Pools(new GenericRecipe("ass.turrethoward").setup(200, 100).outputItems(new ItemStack(ModBlocks.TURRET_HOWARD.get(), 1))
				.inputItems(new ComparableStack(new ItemStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get(), 1)), new TagStack(ItemTags.create(ResLocation("forge", "ingots/steel")), 24), new ComparableStack(ModItems.MOTOR.get(), 2), new ComparableStack(ModItems.MOTOR_DESH.get(), 2), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 3)), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 10), new TagStack(ItemTags.create(ResLocation("forge", "gun_mechanisms/weapon_steel")), 3), new ComparableStack(ModBlocks.CRATE_STEEL.get(), 1), new ComparableStack(ModItems.CRT_DISPLAY.get(), 1))
				, "528." + "bmg"));
		this.register(with528Pools(new GenericRecipe("ass.maxwell").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_MAXWELL.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_CAPACITOR_NIOBIUM.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 24),
                        new ComparableStack(ModItems.MOTOR.get(), 2),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 2),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 4),
                        new ComparableStack(ModItems.GUN_MECHANISM_SATURNITE.get(), 3),
                        new ComparableStack(ModItems.MAGNETRON.get(), 16),
                        new TagStack(ModItemTags.ANY_RESISTANTALLOY_INGOT, 8),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.bmg"));
		this.register(with528Pools(new GenericRecipe("ass.fritz").setup(200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_FRITZ.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 16),
                        new ComparableStack(ModItems.MOTOR.get(), 3),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 8),
                        new ComparableStack(ModItems.GUN_MECHANISM_GUNMETAL.get(), 3),
                        new ComparableStack(ModBlocks.BARREL_STEEL.get(), 1)), "528.bmg"));
		this.register(with528Pools(new GenericRecipe("ass.arty").setup(1200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_ARTY.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LITHIUM.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 64),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 64),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 5),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 3),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 12),
                        new ComparableStack(ModItems.GUN_MECHANISM_WEAPON_STEEL.get(), 16),
                        new ComparableStack(ModBlocks.MACHINE_RADAR.get(), 1),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.arty"));
		this.register(with528Pools(new GenericRecipe("ass.himars").setup(1200, 100)
                .outputItems(new ItemStack(ModBlocks.TURRET_HIMARS.get()))
                .inputItems(new ComparableStack(ModItems.BATTERY_PACK_BATTERY_LITHIUM.get(), 1),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 64),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 64),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 64),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 5),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 8),
                        new ComparableStack(ModItems.GUN_MECHANISM_SATURNITE.get(), 8),
                        new ComparableStack(ModBlocks.MACHINE_RADAR.get(), 1),
                        new ComparableStack(ModItems.CRT_DISPLAY.get(), 1)), "528.arty"));
		this.register(new GenericRecipe("ass.himarssmall").setup(100, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_STANDARD.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 12),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 48),
                        new TagStack(ModItemTags.ANY_HIGHEXPLOSIVE, 48),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 6)));
        this.register(new GenericRecipe("ass.himarslarge").setup(200, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_SINGLE.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 12),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 36),
                        new ComparableStack(ModItems.BALL_TATB.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1)));
		this.register(new GenericRecipe("ass.himarssmallhe").setup(100, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_STANDARD_HE.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 24),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 48),
                        new TagStack(ModItemTags.ANY_PLASTIC_EXPLOSIVE, 18),
                        new TagStack(ModItemTags.ANY_HIGHEXPLOSIVE, 48),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 6)));
		this.register(new GenericRecipe("ass.himarssmallwp").setup(100, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_STANDARD_WP.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 24),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 48),
                        new ComparableStack(ModItems.INGOT_PHOSPHORUS.get(), 18),
                        new TagStack(ModItemTags.ANY_HIGHEXPLOSIVE, 48),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 6)));
		this.register(new GenericRecipe("ass.himarssmalltb").setup(100, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_STANDARD_TB.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 24),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 48),
                        new ComparableStack(ModItems.BALL_TATB.get(), 32),
                        new ComparableStack(ItemFluidCanister.createForFluid(Fluids.KEROSENE_REFORM.get()), 12),
                        new ComparableStack(ItemFluidCanister.createForFluid(Fluids.PEROXIDE.get()), 12),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 6)));
		this.register(new GenericRecipe("ass.himarssmallnuke").setup(100, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_STANDARD_MINI_NUKE.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 24),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 48),
                        new ComparableStack(ModItems.BALL_TATB.get(), 6),
                        new ComparableStack(ModItems.NUGGET_PU239.get(), 12),
                        new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 12),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 6)));
		this.register(new GenericRecipe("ass.himarssmalllava").setup(100, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_STANDARD_LAVA.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 12),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 32),
                        new ComparableStack(ModItems.BALL_TATB.get(), 4),
                        new ComparableStack(ModItems.GEM_VOLCANIC.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 6)));
		this.register(new GenericRecipe("ass.himarslargetb").setup(200, 100)
                .outputItems(new ItemStack(ModItems.AMMO_HIMARS_SINGLE_TB.get()))
                .inputItems(new ComparableStack(ModItems.PLATE_STEEL.get(), 24),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 12),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 36),
                        new ComparableStack(ModItems.BALL_TATB.get(), 24),
                        new ComparableStack(ItemFluidCanister.createForFluid(Fluids.KEROSENE_REFORM.get()), 16),
                        new ComparableStack(ItemFluidCanister.createForFluid(Fluids.PEROXIDE.get()), 16),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 1)));

		// Детали ракет
		this.register(new GenericRecipe("ass.missileassembly").setup(200, 100).outputItems(new ItemStack(ModItems.MISSILE_ASSEMBLY.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 2), new TagStack(ItemTags.create(ResLocation("forge", "shells/titanium")), 4), new TagStack(ItemTags.create(ResLocation("any_plastic")), 8), new ComparableStack(ModItems.ROCKET_FUEL.get(), 8), new ComparableStack(new ItemStack(ModItems.CIRCUIT_BASIC.get(), 1))));
		this.register(new GenericRecipe("ass.warheadhe1").setup(100, 100).outputItems(new ItemStack(ModItems.WARHEAD_GENERIC_SMALL.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 4), new ComparableStack(ModItems.BALL_DYNAMITE.get(), 2), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CHIP.get(), 1))));
		this.register(new GenericRecipe("ass.warheadhe2").setup(200, 100).outputItems(new ItemStack(ModItems.WARHEAD_GENERIC_MEDIUM.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 8), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 4), new ComparableStack(new ItemStack(ModItems.CIRCUIT_BASIC.get(), 1))));
		this.register(new GenericRecipe("ass.warheadhe3").setup(400, 100).outputItems(new ItemStack(ModItems.WARHEAD_GENERIC_LARGE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 16), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 8), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 1))));
		this.register(new GenericRecipe("ass.warheadinc1").setup(100, 100).outputItems(new ItemStack(ModItems.WARHEAD_INCENDIARY_SMALL.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_SMALL.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "powders/red_phosphorus")), 2)));
		this.register(new GenericRecipe("ass.warheadinc2").setup(200, 100).outputItems(new ItemStack(ModItems.WARHEAD_INCENDIARY_MEDIUM.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_MEDIUM.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "powders/red_phosphorus")), 4)));
		this.register(new GenericRecipe("ass.warheadinc3").setup(400, 100).outputItems(new ItemStack(ModItems.WARHEAD_INCENDIARY_LARGE.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_LARGE.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "powders/red_phosphorus")), 8)));
		this.register(new GenericRecipe("ass.warheadcl1").setup(100, 100).outputItems(new ItemStack(ModItems.WARHEAD_CLUSTER_SMALL.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_SMALL.get(), 1), new ComparableStack(ModItems.PELLET_CLUSTER.get(), 2)));
		this.register(new GenericRecipe("ass.warheadcl2").setup(200, 100).outputItems(new ItemStack(ModItems.WARHEAD_CLUSTER_MEDIUM.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_MEDIUM.get(), 1), new ComparableStack(ModItems.PELLET_CLUSTER.get(), 4)));
		this.register(new GenericRecipe("ass.warheadcl3").setup(400, 100).outputItems(new ItemStack(ModItems.WARHEAD_CLUSTER_LARGE.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_LARGE.get(), 1), new ComparableStack(ModItems.PELLET_CLUSTER.get(), 8)));
		this.register(new GenericRecipe("ass.warheadbb1").setup(100, 100).outputItems(new ItemStack(ModItems.WARHEAD_BUSTER_SMALL.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_SMALL.get(), 1), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 2)));
		this.register(new GenericRecipe("ass.warheadbb2").setup(200, 100).outputItems(new ItemStack(ModItems.WARHEAD_BUSTER_MEDIUM.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_MEDIUM.get(), 1), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 4)));
		this.register(new GenericRecipe("ass.warheadbb3").setup(400, 100).outputItems(new ItemStack(ModItems.WARHEAD_BUSTER_LARGE.get(), 1))
				.inputItems(new ComparableStack(ModItems.WARHEAD_GENERIC_LARGE.get(), 1), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 8)));
		this.register(with528Pools(new GenericRecipe("ass.warheadnuke").setup(400, 100).outputItems(new ItemStack(ModItems.WARHEAD_NUCLEAR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/titanium")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 6), new TagStack(ItemTags.create(ResLocation("forge", "billets/uranium235")), 6), new ComparableStack(ModItems.CORDITE.get(), 12), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CONTROLLER.get(), 1)))
				, "528." + "controller"));
		this.register(with528Pools(new GenericRecipe("ass.warheadthermonuke").setup(600, 100).outputItems(new ItemStack(ModItems.WARHEAD_MIRV.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/titanium")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/lead")), 6), new TagStack(ItemTags.create(ResLocation("forge", "billets/plutonium239")), 8), new ComparableStack(ModItems.BALL_TATB.get(), 12), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 2)))
				.inputFluids(new FluidStackHBM(Fluids.DEUTERIUM.get(), 4_000))
				, "528." + "controller"));
		this.register(new GenericRecipe("ass.warheadvolcano").setup(600, 100).outputItems(new ItemStack(ModItems.WARHEAD_VOLCANO.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/titanium")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 6), new ComparableStack(ModBlocks.DET_NUKE.get(), 3), new TagStack(ItemTags.create(ResLocation("forge", "storage_blocks/uranium238")), 24), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CAPACITOR_BOARD.get(), 5))));
		this.register(new GenericRecipe("ass.thrusternerva").setup(600, 100).outputItems(new ItemStack(ModItems.THRUSTER_NUCLEAR.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel")), 32), new ComparableStack(ModItems.INGOT_BORON.get(), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 16), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 4)));
		this.register(new GenericRecipe("ass.stealthmissile").setup(1_200, 100).outputItems(new ItemStack(ModItems.MISSILE_STEALTH.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 20), new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 20), new TagStack(ItemTags.create(ResLocation("forge", "dyes/black")), 16), new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 16), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 4), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 4)), new TagStack(ItemTags.create(ResLocation("forge", "bolts/steel")), 32)));

        this.register(new GenericRecipe("ass.shuttlemissile").setup(200, 100).outputItems(new ItemStack(ModItems.MISSILE_SHUTTLE.get(), 1))
                .inputItems(new ComparableStack(ModItems.MISSILE_GENERIC.get(), 1), new ComparableStack(ModItems.MISSILE_STRONG.get(), 1), new ComparableStack(Items.ORANGE_DYE, 5), new ComparableStack(ItemFluidCanister.createForFluid(Fluids.GASOLINE_LEADED.get()), 16), new ComparableStack(ItemFluidCanister.createForFluid(Fluids.GASOLINE_LEADED.get()), 8), new ComparableStack(ModItems.INGOT_FIBERGLASS.get(), 12), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 3), new TagStack(ModItemTags.ANY_PLASTIC_EXPLOSIVE, 8), new TagStack(ModItemTags.ANY_GLASS_PANES, 6), new ComparableStack(ModItems.PLATE_STEEL.get(), 4)));

		this.register(new GenericRecipe("ass.launchpad").setup(200, 100).outputItems(new ItemStack(ModBlocks.LAUNCH_PAD_LARGE.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/steel")), 6), new TagStack(ItemTags.create(ResLocation("assembly/any_concrete")), 64), new TagStack(ItemTags.create(ResLocation("any_plastic")), 16), new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 24), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 2))));
		this.register(new GenericRecipe("ass.launchpadsilo").setup(200, 100).outputItems(new ItemStack(ModBlocks.LAUNCH_PAD.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_sextuples/steel")), 8), new TagStack(ItemTags.create(ResLocation("assembly/any_concrete")), 8), new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 16), new ComparableStack(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 4))));

		// Двигатели составных ракет
		this.register(new GenericRecipe("ass.mpt10kero").setup(100, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_10_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 1), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 4)));
		this.register(new GenericRecipe("ass.mpt10solid").setup(100, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_10_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 1), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 4), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 4)));
		this.register(new GenericRecipe("ass.mpt10xenon").setup(100, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_10_XENON.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 4), new ComparableStack(ModItems.ARC_ELECTRODE_GRAPHITE.get(), 1)));
		this.register(new GenericRecipe("ass.mpt15kero").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpt15kerodual").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_KEROSENE_DUAL.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpt15kerotriple").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_KEROSENE_TRIPLE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpt15solid").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpt15solid16").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_SOLID_HEXADECUPLE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpt15hydro").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_HYDROGEN.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new ComparableStack(ModItems.INGOT_DESH.get(), 4)));
		this.register(new GenericRecipe("ass.mpt15hydrodual").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_HYDROGEN_DUAL.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 3), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 8), new ComparableStack(ModItems.INGOT_DESH.get(), 4)));
		this.register(new GenericRecipe("ass.mpt15bfshort").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_BALEFIRE_SHORT.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 5), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/tungsten")), 8), new TagStack(ItemTags.create(ResLocation("forge", "plates/saturnite")), 8)));
		this.register(new GenericRecipe("ass.mpt15bf").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_BALEFIRE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 5), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/saturnite")), 16)));
		this.register(new GenericRecipe("ass.mpt15bflarge").setup(200, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_15_BALEFIRE_LARGE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 10), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/saturnite")), 24)));
		this.register(new GenericRecipe("ass.mpt20kero").setup(400, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_20_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));
		this.register(new GenericRecipe("ass.mpt20kerodual").setup(400, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_20_KEROSENE_DUAL.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));
		this.register(new GenericRecipe("ass.mpt20kerotriple").setup(400, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_20_KEROSENE_TRIPLE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));
		this.register(new GenericRecipe("ass.mpt20solid").setup(400, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_20_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));
		this.register(new GenericRecipe("ass.mpt20solidmulti").setup(400, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_20_SOLID_MULTI.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));
		this.register(new GenericRecipe("ass.mpt20solidmultier").setup(400, 100).outputItems(new ItemStack(ModItems.MP_THRUSTER_20_SOLID_MULTIER.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "pipes/dura_steel")), 6), new TagStack(ItemTags.create(ResLocation("forge", "ingots/tungsten")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));

		// Корпуса составных ракет
		this.register(new GenericRecipe("ass.mpf10kero").setup(100, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 3)));
		this.register(new GenericRecipe("ass.mpf10kerolong").setup(100, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_LONG_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 6)));
		this.register(new GenericRecipe("ass.mpf10solid").setup(100, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 3)));
		this.register(new GenericRecipe("ass.mpf10solidlong").setup(100, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_LONG_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 16), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 6)));
		this.register(new GenericRecipe("ass.mpf10xenon").setup(100, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_XENON.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 12), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 3)));
		this.register(new GenericRecipe("ass.mpf1015kero").setup(200, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_15_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 24), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpf1015solid").setup(200, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_15_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 24), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpf1015hydro").setup(200, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_15_HYDROGEN.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 24), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpf1015bf").setup(200, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_10_15_BALEFIRE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/saturnite")), 24), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 8)));
		this.register(new GenericRecipe("ass.mpf15kero").setup(200, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_15_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 32), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12)));
		this.register(new GenericRecipe("ass.mpf15solid").setup(200, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_15_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 32), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12)));
		this.register(new GenericRecipe("ass.mpf15hydro").setup(200, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_15_HYDROGEN.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 2), new TagStack(ItemTags.create(ResLocation("forge", "plates/copper")), 32), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12)));
		this.register(new GenericRecipe("ass.mpf1520kero").setup(400, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_15_20_KEROSENE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 48), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));
		this.register(new GenericRecipe("ass.mpf1520solid").setup(400, 100).outputItems(new ItemStack(ModItems.MP_FUSELAGE_15_20_SOLID.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new ComparableStack(ModItems.SEG_20.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 48), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 16)));

		// Боеголовки составных ракет
		this.register(new GenericRecipe("ass.mpw10he").setup(100, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_10_HE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 6), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 3), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 1)));
		this.register(new GenericRecipe("ass.mpw10inc").setup(100, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_10_INCENDIARY.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 6), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 2), new TagStack(ItemTags.create(ResLocation("forge", "powders/red_phosphorus")), 6), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 1)));
		this.register(new GenericRecipe("ass.mpw10bus").setup(100, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_10_BUSTER.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 6), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 6), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 2)));
		this.register(with528Pools(new GenericRecipe("ass.mpw10nukesmall").setup(200, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_10_NUCLEAR.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 16), new ComparableStack(ModItems.BILLET_PU239.get(), 2), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 4), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 4), new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 1))
				, "528." + "controller"));
		this.register(with528Pools(new GenericRecipe("ass.mpw10nukelarge").setup(200, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_10_NUCLEAR_LARGE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 16), new ComparableStack(ModItems.BILLET_PU239.get(), 6), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 8), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 12), new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 1))
				, "528." + "controller"));
		this.register(new GenericRecipe("ass.mpw10taint").setup(100, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_10_TAINT.get(), 1))
                .inputItems(new ComparableStack(ModItems.SEG_10.get(), 1),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 12),
                        new ComparableStack(ModBlocks.DET_CORD.get(), 2),
                        new ComparableStack(ModItems.POWDER_MAGIC.get(), 12),
                        new ComparableStack(ItemFluidTank.createForFluid(Fluids.WATZ.get()), 1)));
		this.register(new GenericRecipe("ass.mpw10cloud").setup(100, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_10_CLOUD.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_10.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12), new ComparableStack(ModBlocks.DET_CORD.get(), 2), new ComparableStack(ModItems.POWDER_MAGIC.get(), 16)));
		this.register(new GenericRecipe("ass.mpw15he").setup(200, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_15_HE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 12), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 3)));
		this.register(new GenericRecipe("ass.mpw15inc").setup(200, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_15_INCENDIARY.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 12), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 8), new TagStack(ItemTags.create(ResLocation("forge", "powders/red_phosphorus")), 16), new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 3)));
		this.register(with528Pools(new GenericRecipe("ass.mpw15nuke").setup(400, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_15_NUCLEAR.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 32), new ComparableStack(ModItems.BILLET_PU239.get(), 12), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 12), new ComparableStack(ModItems.BALL_TATB.get(), 24), new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 3))
				, "528." + "controller"));
		this.register(with528Pools(new GenericRecipe("ass.mpw15n2").setup(400, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_15_N2.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 32), new ComparableStack(ModItems.BALL_TATB.get(), 32), new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 8))
				, "528." + "controller"));
		this.register(with528Pools(new GenericRecipe("ass.mpw15bf").setup(400, 100).outputItems(new ItemStack(ModItems.MP_WARHEAD_15_BALEFIRE.get(), 1))
				.inputItems(new ComparableStack(ModItems.SEG_15.get(), 1), new ComparableStack(ModItems.PLATE_WEAPON_STEEL.get(), 32), new ComparableStack(ModItems.NEUTRON_REFLECTOR.get(), 16), new ComparableStack(ModItems.POWDER_MAGIC.get(), 8), new ComparableStack(ModItems.EGG_BALEFIRE_SHARD.get(), 4), new TagStack(ItemTags.create(ResLocation("any_highexplosive")), 16), new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 2))
				, "528." + "controller"));

		// Боеприпасы
		this.register(new GenericRecipe("ass.50bmgsm").setup(100, 100).outputItems(new ItemStack(ModAmmoItems.AMMO_BMG50_SM.get(), 6))
                .inputItems(new ComparableStack(ModItems.CASING_LARGE_STEEL.get(), 1),
                        new TagStack(ModItemTags.ANY_SMOKELESS_DUST, 6),
                        new ComparableStack(ModItems.INGOT_STARMETAL.get(), 3))
                .setPools("discover.silverstorm"));
        this.register(new GenericRecipe("ass.50bmgbypass").setup(100, 100)
                .outputItems(new ItemStack(ModAmmoItems.AMMO_BMG50_BLACK.get(), 12))
                .inputItems(new ComparableStack(ModItems.CASING_LARGE_STEEL.get(), 2),
                        new TagStack(ModItemTags.ANY_SMOKELESS_DUST, 24),
                        new ComparableStack(ModItems.ITEM_SECRET_SELENIUM_STEEL.get()),
                        new ComparableStack(ModItems.BLACK_DIAMOND.get()))
                .setPools(POOL_PREFIX_SECRET + "psalm"));
        this.register(new GenericRecipe("ass.shellchlorine").setup(100, 1_000)
                .outputItems(new ItemStack(ModAmmoItems.AMMO_ARTY_CHLORINE.get()))
                .inputItems(new ComparableStack(ModAmmoItems.AMMO_ARTY_STANDARD.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("any_plastic")), 1))
                .inputFluids(new FluidStackHBM(Fluids.CHLORINE.get(), 4_000, 0)));
        this.register(new GenericRecipe("ass.shellphosgene").setup(100, 1_000)
                .outputItems(new ItemStack(ModAmmoItems.AMMO_ARTY_PHOSGENE.get()))
                .inputItems(new ComparableStack(ModAmmoItems.AMMO_ARTY_STANDARD.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("any_plastic")), 1))
                .inputFluids(new FluidStackHBM(Fluids.PHOSGENE.get(), 4_000, 0)));
        this.register(new GenericRecipe("ass.shellmustard").setup(100, 1_000)
                .outputItems(new ItemStack(ModAmmoItems.AMMO_ARTY_MUSTARD.get()))
                .inputItems(new ComparableStack(ModAmmoItems.AMMO_ARTY_STANDARD.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("any_plastic")), 1))
                .inputFluids(new FluidStackHBM(Fluids.MUSTARDGAS.get(), 4_000, 0)));

		// Космическая техника
        this.register(new GenericRecipe("ass.launchpadsoyuz").setup(1_200, 5_000)
                .outputItems(new ItemStack(ModBlocks.LAUNCH_PAD_SOYUZ.get()))
                .inputItems(new ComparableStack(ModBlocks.CONCRETE_REBAR.get(), 64),
                        new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 48),
                        new TagStack(ItemTags.create(ResLocation("any_resistantalloy_plate_welded")), 12),
                        new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 24),
                        new ComparableStack(ModItems.MOTOR.get(), 24),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get()))
                .inputItemsEx(new ComparableStack(ModBlocks.CONCRETE_REBAR.get(), 64),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_FERRO_PLATING.get(), 32),
                        new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 64),
                        new ComparableStack(ModItems.MOTOR.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get())));
        this.register(new GenericRecipe("ass.launchpadlambda").setup(1_200, 5_000)
                .outputItems(new ItemStack(ModBlocks.LAUNCH_PAD_LAMBDA.get()))
                .inputItems(new ComparableStack(ModBlocks.CONCRETE_REBAR.get(), 64),
                        new ComparableStack(ModItems.PLATE_WELDED_STEEL.get(), 24),
                        new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get()),
                        new ComparableStack(ModItems.DRIVE_DISK_FLIGHTDATA_PROCESSED.get()))
                .inputItemsEx(new ComparableStack(ModBlocks.CONCRETE_REBAR.get(), 64),
                        new ComparableStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 3),
                        new ComparableStack(ModItems.DRIVE_DISK_FLIGHTDATA_PROCESSED.get(), 16)));
		this.register(new GenericRecipe("ass.satdock").setup(100, 5_000).outputItems(new ItemStack(ModBlocks.SAT_DOCK.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("assembly/any_resistantalloy_ingot")), 2), new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 8), new ComparableStack(new ItemStack(ModItems.CIRCUIT_CONTROLLER.get(), 1))));

		this.register(new GenericRecipe("ass.alclad").setupNamed(200, 50_000).outputItems(new ItemStack(ModItems.PLATE_ALCLAD.get(), 1))
                .inputItems(new ComparableStack(ModItems.POWDER_ALUMINIUM.get(), 8),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 2)));
		this.register(new GenericRecipe("ass.titaniumconstruction").setupNamed(600, 1_000).outputItems(new ItemStack(ModItems.PLATE_ALCLAD.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_TITANIUM.get(), 4),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 8)));

        this.register(with528Pools(new GenericRecipe("ass.soyuz").setup(6_000, 25_000)
                .outputItems(new ItemStack(ModItems.MISSILE_SOYUZ_ORIG.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/titanium")), 32),
                        new TagStack(ItemTags.create(ResLocation("forge", "ingots/rubber")), 64),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 64),
                        new ComparableStack(ModItems.THRUSTER_SMALL.get(), 12),
                        new ComparableStack(ModItems.THRUSTER_MEDIUM.get(), 12),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 4),
                        new ComparableStack(ModItems.LDE.get(), 32),
                        new ComparableStack(ModItems.DRIVE_FLASH_FLIGHTSIM.get(), 4)), "528.soyuz"));
        this.register(with528Pools(new GenericRecipe("ass.lander").setup(2_400, 25_000)
                .outputItems(new ItemStack(ModItems.MISSILE_SOYUZ_LANDER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 4),
                        new TagStack(ItemTags.create(ResLocation("forge", "ingots/rubber")), 16),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 16),
                        new ComparableStack(ModItems.THRUSTER_SMALL.get(), 3),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 3),
                        new ComparableStack(ModItems.LDE.get(), 12),
                        new ComparableStack(ModItems.DRIVE_FLASH_FLIGHTSIM.get(), 8)), "528.soyuz"));
        this.register(with528Pools(new GenericRecipe("ass.lambdarocket").setup(1_200, 50_000)
                .outputItems(new ItemStack(ModItems.MISSILE_LAMBDA.get()))
                .inputItems(new ComparableStack(ModItems.PART_GENERIC_ALCLAD.get(), 32),
                        new ComparableStack(ModItems.INGOT_TUNGSTEN_CARBIDE.get(), 12),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 64),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 24),
                        new ComparableStack(ModItems.DRIVE_DISK_FLIGHTDATA_PROCESSED.get())), "528.soyuz"));

        this.register(new GenericRecipe("ass.spacelab").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_SCIENCE.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_ATOMIC_CLOCK.get(), 4),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get())));
        this.register(new GenericRecipe("ass.sensorrelay").setup(600, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_SCIENCE_SENSOR.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium"))),
                        new ComparableStack(ModItems.COIL_GOLD.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_QUANTUM.get()),
                        new ComparableStack(ModItems.LDE.get()))
                .inputItemsEx(new ComparableStack(ModItems.ITEM_EXPENSIVE_BRONZE_TUBES.get()),
                        new ComparableStack(ModItems.CIRCUIT_QUANTUM.get()),
                        new ComparableStack(ModItems.LDE.get())));
        this.register(new GenericRecipe("ass.0gassembler").setup(600, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_SCIENCE_ASSEMBLER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 4),
                        new TagStack(ModItemTags.ANY_BISMOID_BRONZE_PLATE_CAST, 4),
                        new ComparableStack(ModItems.BILLET_PU_MIX.get(), 16),
                        new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 4),
                        new ComparableStack(ModItems.LDE.get(), 4)));

        this.register(new GenericRecipe("ass.spysat").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_MAPPER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 16),
                        new ComparableStack(ModItems.PART_GENERIC_GLASS_POLARIZED.get(), 8),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 3)));

        this.register(new GenericRecipe("ass.scansat").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_SCANNER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 32),
                        new ComparableStack(ModItems.WIRE_DENSE_GOLD.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 16),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 3)));

        this.register(new GenericRecipe("ass.radarsat").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_RADAR.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/gold")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 32),
                        new ComparableStack(ModItems.MAGNETRON.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 16),
                        new ComparableStack(ModItems.LDE.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 3)));

        this.register(new GenericRecipe("ass.astrominer").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_MINER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/saturnite")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 8),
                        new ComparableStack(ModItems.THRUSTER_MEDIUM.get()),
                        new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 4),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 2)));

        this.register(new GenericRecipe("ass.lunarminer").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_LUNAR_MINER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/saturnite")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 8),
                        new ComparableStack(ModItems.THRUSTER_MEDIUM.get()),
                        new ComparableStack(ModItems.MOTOR_BISMUTH.get(), 4),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 2)));
        this.register(new GenericRecipe("ass.orbitallaser").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_PRECISION_LASER.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/weapon_steel")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 32),
                        new ComparableStack(ModItems.BATTERY_PACK_CAPACITOR_TANTALUM.get()),
                        new ComparableStack(ModItems.CRYSTAL_REDSTONE.get(), 16),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 3)));
        this.register(new GenericRecipe("ass.deathray").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_DEATH_RAY.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/weapon_steel")), 32),
                        new ComparableStack(ModItems.BILLET_PU_MIX.get(), 32),
                        new ComparableStack(ModItems.BATTERY_PACK_CAPACITOR_BISMUTH.get()),
                        new TagStack(ItemTags.create(ResLocation("forge", "gems/emerald")), 32),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 5)));

        this.register(new GenericRecipe("ass.xenrelay").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_RESONATOR.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/gold")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 32),
                        new ComparableStack(ModItems.CRYSTAL_XEN.get()),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 24),
                        new ComparableStack(ModItems.LDE.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get())));

        this.register(new GenericRecipe("ass.relaysat").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_FOEQ.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/aluminium")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 24),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get())));
        this.register(new GenericRecipe("ass.detectorsat").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_DETECTOR.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/gold")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 64),
                        new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 24),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get())));
        this.register(new GenericRecipe("ass.rayscansat").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_RAY_SCAN.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/saturnite")), 16),
                        new ComparableStack(ModItems.PHOTO_PANEL.get(), 32),
                        new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/schrabidate")), 16),
                        new ComparableStack(ModItems.CIRCUIT_QUANTUM.get(), 16),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 3)));

        this.register(new GenericRecipe("ass.asat").setup(1_200, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_ASAT.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/saturnite")), 24),
                        new ComparableStack(ModItems.BILLET_PU_MIX.get(), 12),
                        new ComparableStack(ModItems.CIRCUIT_ATOMIC_CLOCK.get(), 12),
                        new ComparableStack(ModItems.LDE.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 5)));
        this.register(new GenericRecipe("ass.asatmissile").setup(600, 25_000)
                .outputItems(new ItemStack(ModItems.SAT_ASAT_AMMO.get()))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "shells/weapon_steel")), 12),
                        new ComparableStack(ModItems.ROCKET_FUEL.get(), 32),
                        new ComparableStack(ModItems.PART_GENERIC_ALCLAD.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get())));

		this.register(new GenericRecipe("ass.satlink").setup(100, 1_000).outputItems(new ItemStack(ModBlocks.MACHINE_SATLINK.get()))
                .inputItems(new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 16),
                new ComparableStack(ModItems.PLATE_ALUMINIUM.get(), 16),
                new ComparableStack(ModItems.MAGNETRON.get(), 3),
                new ComparableStack(ModItems.CIRCUIT_CONTROLLER.get(), 1)));

        // Старые корпуса гранат и взрыватель отсутствуют в текущей системе гранат.
        var nitraOutputs = new ChanceOutputMulti();
        nitraOutputs.pool.addAll(java.util.List.of(
                new ChanceOutput(new ItemStack(ModItems.CASING_SHOTSHELL.get()), 20),
                new ChanceOutput(new ItemStack(ModItems.CASING_BUCKSHOT.get()), 10),
                new ChanceOutput(new ItemStack(ModItems.CASING_SMALL.get(), 2), 20),
                new ChanceOutput(new ItemStack(ModItems.CASING_LARGE.get()), 10),
                new ChanceOutput(new ItemStack(Items.GUNPOWDER), 30),
                new ChanceOutput(new ItemStack(ModItems.CORDITE.get()), 20),
                new ChanceOutput(new ItemStack(ModItems.BALLISTITE.get()), 20)));
        this.register(new GenericRecipe("ass.nitra").setupNamed(200, 500)
                .inputItems(new ComparableStack(ModItems.NITRA.get()))
                .setIcon(new ItemStack(ModItems.NITRA.get()))
                .outputItems(nitraOutputs));

		this.register(new GenericRecipe("ass.emptypackage").setup(40, 100).outputItems(new ItemStack(ModItems.FLUID_PACK_EMPTY.get(), 1))
				.inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/titanium")), 4), new TagStack(ItemTags.create(ResLocation("any_plastic")), 2)));


        registerFluidPacks();


        // Внешние интеграции не входят в каталог сборочной машины.

    }
    private void registerFluidPacks() {
        var fluids = java.util.Arrays.stream(Fluids.getAllFluids())
                .filter(type -> type != Fluids.NONE.get() && !type.hasNoContainer())
                .sorted(java.util.Comparator.comparing(type -> type.getName()))
                .toList();
        for (var type : fluids) {
            var packed = FluidContainerHelper.createFilled(ModItems.FLUID_PACK_FULL.get(), type);
            register(new GenericRecipe("ass.package" + type.getName()).setup(40, 100)
                    .inputItems(new ComparableStack(ModItems.FLUID_PACK_EMPTY.get()))
                    .inputFluids(new FluidStackHBM(type, ItemFluidPack.CAPACITY, 0))
                    .outputItems(packed));
            register(new GenericRecipe("ass.unpackage" + type.getName()).setup(40, 100)
                    .setIcon(packed)
                    .inputItems(new ComparableStack(packed))
                    .outputItems(new ItemStack(ModItems.FLUID_PACK_EMPTY.get()))
                    .outputFluids(new FluidStackHBM(type, ItemFluidPack.CAPACITY, 0)));
        }
    }

}
