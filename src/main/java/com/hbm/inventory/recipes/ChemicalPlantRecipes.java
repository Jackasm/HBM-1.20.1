package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.fluid.ItemFluidCanister;
import com.hbm.util.HBMEnums.EnumBacteriaType;
import com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutput;
import com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutputMulti;
import com.hbm.config.GeneralConfig;
import net.minecraft.tags.ItemTags;
import static com.hbm.util.ResLocation.ResLocation;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Проверенные рецепты химического завода; недоступные зависимости не заменяются заглушками. */
public final class ChemicalPlantRecipes extends GenericRecipes<GenericRecipe> {

    public static final ChemicalPlantRecipes INSTANCE = new ChemicalPlantRecipes();

    private ChemicalPlantRecipes() { }

    /** Единственный источник производственных рецептов — встроенные регистрации этого мода. */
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
                || items > 3 || fluids > 3 || outItems > 3 || outFluids > 3) return false;
        if (recipe.inputItem != null) for (var input : recipe.inputItem) {
            if (input == null || input.getStackSize() <= 0 || input.getStackSize() > 64) return false;
            if (input instanceof ComparableStack stack && (stack.toStack().isEmpty()
                    || stack.toStack().is(com.hbm.items.ModItems.NOTHING.get()))) return false;
        }
        if (!validFluids(recipe.inputFluid) || !validFluids(recipe.outputFluid)) return false;
        if (recipe.outputItem != null) for (var output : recipe.outputItem) {
            if (output instanceof ChanceOutput chance) {
                if (!validItemOutput(chance)) return false;
            } else if (output instanceof ChanceOutputMulti weighted) {
                if (weighted.pool == null) return false;
                long totalWeight = 0;
                for (var choice : weighted.pool) {
                    if (!validItemOutput(choice) || choice.itemWeight <= 0) return false;
                    totalWeight += choice.itemWeight;
                }
                if (totalWeight == 0 || totalWeight > Integer.MAX_VALUE) return false;
            } else return false;
        }
        if (recipe.getPools() != null) for (String pool : recipe.getPools())
            if (pool == null || pool.isBlank()) return false;
        return true;
    }

    private static boolean validItemOutput(ChanceOutput choice) {
        if (choice == null || choice.chance != 1F) return false;
        ItemStack stack = choice.getSingle();
        return stack != null && !stack.isEmpty() && !stack.is(ModItems.NOTHING.get())
                && stack.getCount() <= stack.getMaxStackSize();
    }

    private static boolean validFluids(FluidStackHBM[] fluids) {
        if (fluids != null) for (FluidStackHBM fluid : fluids)
            if (fluid == null || fluid.type == null || fluid.type == Fluids.NONE.get()
                    || fluid.fill <= 0 || fluid.fill > 24_000 || fluid.pressure < 0) return false;
        return true;
    }

    @Override public void register(GenericRecipe recipe) {
        if (recipe == null || !recipe.getInternalName().startsWith("chem.")
                || recipe.getInternalName().length() <= 5
                || recipe.getInternalName().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 512
                || !isValidRecipe(recipe)
                || recipeNameMap.containsKey(recipe.getInternalName()))
            throw new IllegalArgumentException("Неверный или повторяющийся химический рецепт: " + (recipe == null ? "null" : recipe.getInternalName()));
        super.register(recipe);
    }

    /** Каталог из доверенного серверного пакета применяется целиком; файлы игрока не читаются. */
    @Override public void readRecipeStream(java.io.Reader reader) {
        var oldPools = new java.util.HashMap<String, java.util.List<String>>();
        blueprintPools.forEach((key, value) -> oldPools.put(key, new java.util.ArrayList<>(value)));
        var oldPooled = new java.util.HashMap<>(pooledBlueprints);
        ChemicalPlantRecipes candidate = new ChemicalPlantRecipes();
        boolean valid = false;
        try (reader) {
            // Реализация родителя вызывает readRecipe и наш валидатор регистрации.
            candidate.readCatalog(reader);
            valid = true;
        } catch (Exception ex) {
            com.hbm.main.MainRegistry.logger.error("Химический каталог отклонён целиком; предыдущий сохранён", ex);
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
        } catch (java.io.IOException ex) { throw new IllegalStateException("Не удалось сериализовать химический каталог", ex); }
        return text.toString();
    }

    @Override
    public int inputItemLimit() {
        return 3;
    }

    @Override
    public int inputFluidLimit() {
        return 3;
    }

    @Override
    public int outputItemLimit() {
        return 3;
    }

    @Override
    public int outputFluidLimit() {
        return 3;
    }

    // Имя требуется унаследованному API; файловый обработчик для этого каталога не регистрируется.
    @Override
    public String getFileName() {
        return "hbmChemicalPlant.json";
    }

    @Override
    public GenericRecipe instantiateRecipe(String name) {
        return new GenericRecipe(name);
    }

    @Override
    public void registerDefaults() {
        if (!recipeOrderedList.isEmpty()) return;
        // Числа, составы и пулы из эталона; отсутствующие материалы перечислены в аудите #248.
        register(new GenericRecipe("chem.hydrogen").setupNamed(20, 400)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "gems/coal")), 1))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 8_000))
                .outputFluids(new FluidStackHBM(Fluids.HYDROGEN.get(), 500)));

        register(new GenericRecipe("chem.hydrogencoke").setupNamed(20, 400)
                .inputItems(new TagStack(ItemTags.create(ResLocation("any_coke")), 1))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 8_000))
                .outputFluids(new FluidStackHBM(Fluids.HYDROGEN.get(), 500)));

        register(new GenericRecipe("chem.oxygen").setupNamed(20, 400)
                .inputFluids(new FluidStackHBM(Fluids.AIR.get(), 8_000))
                .outputFluids(new FluidStackHBM(Fluids.OXYGEN.get(), 500)));

        register(new GenericRecipe("chem.xenon").setupNamed(300, 1_000)
                .inputFluids(new FluidStackHBM(Fluids.AIR.get(), 16_000))
                .outputFluids(new FluidStackHBM(Fluids.XENON.get(), 50)));

        register(new GenericRecipe("chem.xenonoxy").setupNamed(20, 1_000)
                .inputFluids(new FluidStackHBM(Fluids.AIR.get(), 8_000), new FluidStackHBM(Fluids.OXYGEN.get(), 250))
                .outputFluids(new FluidStackHBM(Fluids.XENON.get(), 50)).setPools(GenericRecipes.POOL_PREFIX_ALT + ".xenonoxy"));

        register(new GenericRecipe("chem.helium3").setupNamed(25, 2_000)
                .inputItems(new ComparableStack(ModBlocks.MOON_TURF.get(), 1))
                .outputFluids(new FluidStackHBM(Fluids.HELIUM3.get(), 500)));

        register(new GenericRecipe("chem.co2").setup(60, 100)
                .inputFluids(new FluidStackHBM(Fluids.GAS.get(), 1_000))
                .outputFluids(new FluidStackHBM(Fluids.CARBONDIOXIDE.get(), 1_000)));

        register(new GenericRecipe("chem.perfluoromethyl").setup(20, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/fluorite"))))
                .inputFluids(new FluidStackHBM(Fluids.PETROLEUM.get(), 1_000), new FluidStackHBM(Fluids.UNSATURATEDS.get(), 500))
                .outputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 1_000)));

        register(new GenericRecipe("chem.cccentrifuge").setup(200, 100)
                .inputFluids(new FluidStackHBM(Fluids.CHLOROCALCITE_CLEANED.get(), 500), new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 8_000))
                .outputFluids(new FluidStackHBM(Fluids.POTASSIUM_CHLORIDE.get(), 250), new FluidStackHBM(Fluids.CALCIUM_CHLORIDE.get(), 250)));

        register(new GenericRecipe("chem.ethanol").setupNamed(50, 100)
                .inputItems(new ComparableStack(Items.SUGAR, 10))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 500))
                .outputFluids(new FluidStackHBM(Fluids.ETHANOL.get(), 1000)));

        register(new GenericRecipe("chem.biogas").setupNamed(60, 100)
                .inputItems(new ComparableStack(ModItems.BIOMASS.get(), 16))
                .inputFluids(new FluidStackHBM(Fluids.AIR.get(), 4_000))
                .outputFluids(new FluidStackHBM(Fluids.BIOGAS.get(), 2_000)));

        register(new GenericRecipe("chem.biofuel").setupNamed(60, 100)
                .inputFluids(new FluidStackHBM(Fluids.BIOGAS.get(), 1_500), new FluidStackHBM(Fluids.ETHANOL.get(), 250))
                .outputFluids(new FluidStackHBM(Fluids.BIOFUEL.get(), 1_000)));

        register(new GenericRecipe("chem.reoil").setupNamed(40, 100)
                .inputFluids(new FluidStackHBM(Fluids.SMEAR.get(), 1_000))
                .outputFluids(new FluidStackHBM(Fluids.RECLAIMED.get(), 800)));

        register(new GenericRecipe("chem.gasoline").setupNamed(40, 100)
                .inputFluids(new FluidStackHBM(Fluids.NAPHTHA.get(), 1000))
                .outputFluids(new FluidStackHBM(Fluids.GASOLINE.get(), 800)));

        register(new GenericRecipe("chem.coallube").setupNamed(40, 100)
                .inputFluids(new FluidStackHBM(Fluids.COALCREOSOTE.get(), 1_000))
                .outputFluids(new FluidStackHBM(Fluids.LUBRICANT.get(), 1_000)).setPools(GenericRecipes.POOL_PREFIX_ALT + ".lube"));

        register(new GenericRecipe("chem.heavylube").setupNamed(40, 100)
                .inputFluids(new FluidStackHBM(Fluids.HEAVYOIL.get(), 2_000))
                .outputFluids(new FluidStackHBM(Fluids.LUBRICANT.get(), 1_000)).setPools(GenericRecipes.POOL_PREFIX_ALT + ".lube"));

        register(new GenericRecipe("chem.tarsand").setupNamed(200, 100)
                .inputItems(new ComparableStack(ModBlocks.ORE_OIL_SAND.get(), 16), new TagStack(ItemTags.create(ResLocation("any_tar")), 1))
                .outputItems(new ItemStack(Blocks.SAND, 16))
                .outputFluids(new FluidStackHBM(Fluids.BITUMEN.get(), 1_000)));

        register(new GenericRecipe("chem.cobble").setup(20, 100)
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000), new FluidStackHBM(Fluids.LAVA.get(), 25))
                .outputItems(new ItemStack(Blocks.COBBLESTONE)));

        register(new GenericRecipe("chem.stone").setup(60, 500).setPools(GenericRecipes.POOL_PREFIX_DISCOVER + ".stone")
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000), new FluidStackHBM(Fluids.LAVA.get(), 25), new FluidStackHBM(Fluids.AIR.get(), 4_000))
                .outputItems(new ItemStack(Blocks.STONE)));

        register(new GenericRecipe("chem.obsidian").setup(60, 500).setPools(GenericRecipes.POOL_PREFIX_DISCOVER + ".stone")
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000), new FluidStackHBM(Fluids.LAVA.get(), 500), new FluidStackHBM(Fluids.AIR.get(), 4_000))
                .outputItems(new ItemStack(Blocks.OBSIDIAN)));

        register(new GenericRecipe("chem.aggregate").setupNamed(320, 500).setPools(GenericRecipes.POOL_PREFIX_DISCOVER + ".stone")
                .inputItems(new ComparableStack(Blocks.COBBLESTONE, 16))
                .outputItems(new ItemStack(Blocks.GRAVEL, 8), new ItemStack(Blocks.SAND, 8)));

        // Аналог верстачного рецепта: вода поступает через жидкостный вход.
        register(new GenericRecipe("chem.clay").setup(40, 100)
                .inputItems(new TagStack(net.minecraftforge.common.Tags.Items.SAND), new ComparableStack(ModItems.DUST.get(), 2))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000))
                .outputItems(new ItemStack(Items.CLAY_BALL, 4)));

        register(new GenericRecipe("chem.concrete").setup(100, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_CEMENT.get(), 1), new ComparableStack(Blocks.GRAVEL, 8), new TagStack(ItemTags.create(ResLocation("forge", "sand")), 8))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 2_000))
                .outputItems(new ItemStack(ModBlocks.CONCRETE_SMOOTH.get(), 16)));

        register(new GenericRecipe("chem.concreteasbestos").setup(100, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_CEMENT.get(), 4), new TagStack(ItemTags.create(ResLocation("forge", "ingots/asbestos")), (GeneralConfig.ENABLE_LBSM && GeneralConfig.enableLBSMSimpleChemsitryValue) ? 1 : 4), new TagStack(ItemTags.create(ResLocation("forge", "sand")), 8))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 2_000))
                .outputItems(new ItemStack(ModBlocks.CONCRETE_ASBESTOS.get(), 16)));

        register(new GenericRecipe("chem.ducrete").setup(150, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_CEMENT.get(), 4), new TagStack(ItemTags.create(ResLocation("forge", "ingots/ferrouranium"))), new TagStack(ItemTags.create(ResLocation("forge", "sand")), 8))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 2_000))
                .outputItems(new ItemStack(ModBlocks.DUCRETE_SMOOTH.get(), 8)));

        register(new GenericRecipe("chem.liquidconk").setup(100, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_CEMENT.get(), 1), new ComparableStack(Blocks.GRAVEL, 8), new TagStack(ItemTags.create(ResLocation("forge", "sand")), 8))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 2_000))
                .outputFluids(new FluidStackHBM(Fluids.CONCRETE.get(), 16_000)));

        register(new GenericRecipe("chem.asphalt").setup(100, 100)
                .inputItems(new ComparableStack(Blocks.GRAVEL, 2), new TagStack(ItemTags.create(ResLocation("forge", "sand")), 6))
                .inputFluids(new FluidStackHBM(Fluids.BITUMEN.get(), 1_000))
                .outputItems(new ItemStack(ModBlocks.ASPHALT.get(), 16)));

        register(new GenericRecipe("chem.batterylead").setup(100, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "plates/steel")), 4),
                        new TagStack(ItemTags.create(ResLocation("forge", "ingots/lead")), 4))
                .inputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 8_000))
                .outputItems(new ItemStack(ModItems.BATTERY_PACK_BATTERY_LEAD.get())));

        register(new GenericRecipe("chem.batterylithium").setup(100, 1_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/lithium")), 12),
                        new TagStack(ItemTags.create(ResLocation("forge", "powders/cobalt")), 8),
                        new TagStack(ItemTags.create(ResLocation("any_plastic")), 4))
                .inputFluids(new FluidStackHBM(Fluids.OXYGEN.get(), 2_000))
                .outputItems(new ItemStack(ModItems.BATTERY_PACK_BATTERY_LITHIUM.get())));

        register(new GenericRecipe("chem.batterysodium").setup(100, 10_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/sodium")), 24),
                        new TagStack(ItemTags.create(ResLocation("forge", "dusts/iron")), 24),
                        new TagStack(ItemTags.create(ResLocation("any_hard_plastic")), 12))
                .outputItems(new ItemStack(ModItems.BATTERY_PACK_BATTERY_SODIUM.get())));

        register(new GenericRecipe("chem.batteryschrabidium").setup(100, 25_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/schrabidium")), 24),
                        new TagStack(ItemTags.create(ResLocation("any_bismoid_plate_cast")), 8))
                .inputFluids(new FluidStackHBM(Fluids.HELIUM4.get(), 8_000))
                .outputItems(new ItemStack(ModItems.BATTERY_PACK_BATTERY_SCHRABIDIUM.get())));

        register(new GenericRecipe("chem.batteryquantum").setup(100, 100_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "wire_denses/bscco")), 24),
                        new ComparableStack(ModItems.PELLET_CHARGED.get(), 32),
                        new ComparableStack(ModItems.INGOT_CFT.get(), 16))
                .inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), 8_000))
                .outputItems(new ItemStack(ModItems.BATTERY_PACK_BATTERY_QUANTUM.get()))
                .outputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 8_000)));

        register(new GenericRecipe("chem.desh").setup(100, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_DESH_MIX.get()))
                .inputFluids((GeneralConfig.ENABLE_LBSM && GeneralConfig.enableLBSMSimpleChemsitryValue) ?
                                new FluidStackHBM[] {new FluidStackHBM(Fluids.LIGHTOIL.get(), 200)} :
                                new FluidStackHBM[] {new FluidStackHBM(Fluids.LIGHTOIL.get(), 200), new FluidStackHBM(Fluids.MERCURY.get(), 200)})
                .outputItems(new ItemStack(ModItems.INGOT_DESH.get())));

        register(new GenericRecipe("chem.deshcracked").setupNamed(100, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_DESH_MIX.get()))
                .inputFluids((GeneralConfig.ENABLE_LBSM && GeneralConfig.enableLBSMSimpleChemsitryValue) ?
                                new FluidStackHBM[] {new FluidStackHBM(Fluids.LIGHTOIL_CRACK.get(), 500)} :
                                new FluidStackHBM[] {new FluidStackHBM(Fluids.LIGHTOIL_CRACK.get(), 500, 1), new FluidStackHBM(Fluids.MERCURY.get(), 100)})
                .outputItems(new ItemStack(ModItems.INGOT_DESH.get())));

        register(new GenericRecipe("chem.polymer").setup(100, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "dusts/coal")), 2), new TagStack(ItemTags.create(ResLocation("forge", "powders/fluorite"))))
                .inputFluids(new FluidStackHBM(Fluids.PETROLEUM.get(), 1_000, GeneralConfig.ENABLE_528 ? 1 : 0))
                .outputItems(new ItemStack(ModItems.INGOT_POLYMER.get(), 4)));

        register(new GenericRecipe("chem.bakelite").setup(100, 100)
                .inputFluids(new FluidStackHBM(Fluids.AROMATICS.get(), 500, GeneralConfig.ENABLE_528 ? 1 : 0), new FluidStackHBM(Fluids.PETROLEUM.get(), 500, GeneralConfig.ENABLE_528 ? 1 : 0))
                .outputItems(new ItemStack(ModItems.INGOT_BAKELITE.get())));

        register(new GenericRecipe("chem.rubber").setup(100, 200)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/sulfur"))))
                .inputFluids(new FluidStackHBM(Fluids.UNSATURATEDS.get(), 500, GeneralConfig.ENABLE_528 ? 2 : 0))
                .outputItems(new ItemStack(ModItems.INGOT_RUBBER.get(), 2)));

        register(new GenericRecipe("chem.hardplastic").setup(100, 1_000)
                .inputFluids(new FluidStackHBM(Fluids.XYLENE.get(), 500, GeneralConfig.ENABLE_528 ? 2 : 0), new FluidStackHBM(Fluids.PHOSGENE.get(), 500, GeneralConfig.ENABLE_528 ? 2 : 0))
                .outputItems(new ItemStack(ModItems.INGOT_PC.get())));

        register(new GenericRecipe("chem.pvc").setup(100, 1_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/cadmium"))))
                .inputFluids(new FluidStackHBM(Fluids.UNSATURATEDS.get(), 250, GeneralConfig.ENABLE_528 ? 2 : 0), new FluidStackHBM(Fluids.CHLORINE.get(), 250, GeneralConfig.ENABLE_528 ? 2 : 0))
                .outputItems(new ItemStack(ModItems.INGOT_PVC.get(), 2)));

        register(new GenericRecipe("chem.kevlar").setup(60, 300)
                .inputFluids(new FluidStackHBM(Fluids.AROMATICS.get(), 200), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 100), new FluidStackHBM(GeneralConfig.ENABLE_528 ? Fluids.PHOSGENE.get() : Fluids.CHLORINE.get(), 100))
                .outputItems(new ItemStack(ModItems.PLATE_KEVLAR.get(), 4)));

        register(new GenericRecipe("chem.meth").setup(60, 300)
                .inputItems(new ComparableStack(Items.WHEAT), new ComparableStack(Items.COCOA_BEANS, 2))
                .inputFluids(new FluidStackHBM(Fluids.LUBRICANT.get(), 400), new FluidStackHBM(Fluids.PEROXIDE.get(), 500))
                .outputItems(new ItemStack(ModItems.CHOCOLATE.get(), 4)));

        register(new GenericRecipe("chem.epearl").setup(100, 300)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "dusts/diamond")), 1))
                .inputFluids(new FluidStackHBM(Fluids.XPJUICE.get(), 500))
                .outputFluids(new FluidStackHBM(Fluids.ENDERJUICE.get(), 100)));

        register(new GenericRecipe("chem.meatprocessing").setupNamed(200, 200)
                .inputItems(new TagStack(ItemTags.create(ResLocation("glyphid_meat")), 3))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000))
                .outputItems(new ItemStack(ModItems.SULFUR.get(), 4), new ItemStack(ModItems.NITER.get(), 3))
                .outputFluids(new FluidStackHBM(Fluids.SALIENT.get(), 250)));

        register(new GenericRecipe("chem.rustysteel").setup(40, 100)
                .inputItems(new ComparableStack(ModBlocks.DECO_STEEL.get(), 8))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1000))
                .outputItems(new ItemStack(ModBlocks.DECO_RUSTY_STEEL.get(), 8)));

        register(new GenericRecipe("chem.biosolidfuel").setupNamed(40, 100)
                .inputItems(new ComparableStack(ModItems.BIOMASS_COMPRESSED.get(), 4))
                .outputItems(new ItemStack(ModItems.SOLID_FUEL.get(), 1)).setPools(GenericRecipes.POOL_PREFIX_ALT + ".biosolidfuel"));

        register(new GenericRecipe("chem.biooilsolidfuel").setupNamed(40, 100)
                .inputItems(new ComparableStack(ModItems.BIOMASS_COMPRESSED.get(), 2))
                .inputFluids(new FluidStackHBM(Fluids.HEATINGOIL.get(), 100))
                .outputItems(new ItemStack(ModItems.SOLID_FUEL.get(), 1)).setPools(GenericRecipes.POOL_PREFIX_ALT + ".biosolidfuel"));

        // В эталоне ItemStack без metadata использует EnumElectrodeType.GRAPHITE (10 применений).
        register(new GenericRecipe("chem.oilelectrodes").setupNamed(600, 100)
                .inputFluids(new FluidStackHBM(Fluids.HEATINGOIL.get(), 4_000))
                .outputItems(new ItemStack(ModItems.ARC_ELECTRODE_GRAPHITE.get()))
                .setPools(GenericRecipes.POOL_PREFIX_ALT + ".electrodes"));

        register(new GenericRecipe("chem.lubeelectrodes").setupNamed(600, 100)
                .inputFluids(new FluidStackHBM(Fluids.LUBRICANT.get(), 8_000))
                .outputItems(new ItemStack(ModItems.ARC_ELECTRODE_GRAPHITE.get()))
                .setPools(GenericRecipes.POOL_PREFIX_ALT + ".electrodes"));

        register(new GenericRecipe("chem.peroxide").setup(50, 100)
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000))
                .outputFluids(new FluidStackHBM(Fluids.PEROXIDE.get(), 1_000)));

        register(new GenericRecipe("chem.sulfuricacid").setup(50, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/sulfur"))))
                .inputFluids(new FluidStackHBM(Fluids.PEROXIDE.get(), 1_000), new FluidStackHBM(Fluids.WATER.get(), 1_000))
                .outputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 2_000)));

        register(new GenericRecipe("chem.nitricacid").setup(50, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/niter"))))
                .inputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 500))
                .outputFluids(new FluidStackHBM(Fluids.NITRIC_ACID.get(), 1_000)));

        register(new GenericRecipe("chem.birkeland").setupNamed(200, 5_000)
                .inputFluids(new FluidStackHBM(Fluids.AIR.get(), 8_000), new FluidStackHBM(Fluids.WATER.get(), 2_000))
                .outputFluids(new FluidStackHBM(Fluids.NITRIC_ACID.get(), 1_000)).setPools(GenericRecipes.POOL_PREFIX_ALT + ".birkeland"));

        register(new GenericRecipe("chem.schrabidic").setup(60, 5_000)
                .inputItems(new ComparableStack(ModItems.PELLET_CHARGED.get()))
                .inputFluids(new FluidStackHBM(Fluids.SAS3.get(), 2000), new FluidStackHBM(Fluids.PEROXIDE.get(), 2000))
                .outputFluids(new FluidStackHBM(Fluids.SCHRABIDIC.get(), 2000)));

        register(new GenericRecipe("chem.schrabidate").setup(150, 5_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "dusts/iron"))))
                .inputFluids(new FluidStackHBM(Fluids.SCHRABIDIC.get(), 250))
                .outputItems(new ItemStack(ModItems.POWDER_SCHRABIDATE.get())));

        // Очищенный танталит получается после chem.coltancleaning, а не напрямую из руды.
        register(new GenericRecipe("chem.coltanpain").setup(120, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_COLTAN.get()), new TagStack(ItemTags.create(ResLocation("forge", "powders/fluorite"))))
                .inputFluids(new FluidStackHBM(Fluids.GAS.get(), 1_000), new FluidStackHBM(Fluids.OXYGEN.get(), 500))
                .outputFluids(new FluidStackHBM(Fluids.PAIN.get(), 1_000)));

        register(new GenericRecipe("chem.coltancrystal").setup(80, 100)
                .inputFluids(new FluidStackHBM(Fluids.PAIN.get(), 1_000), new FluidStackHBM(Fluids.PEROXIDE.get(), 500))
                .outputItems(new ItemStack(ModItems.GEM_TANTALIUM.get()), new ItemStack(ModItems.DUST.get(), 3))
                .outputFluids(new FluidStackHBM(Fluids.WATER.get(), 250)));

        register(new GenericRecipe("chem.cordite").setup(40, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/niter")), 2), new ComparableStack(ModItems.POWDER_SAWDUST.get(), 2))
                .inputFluids((GeneralConfig.ENABLE_LBSM && GeneralConfig.enableLBSMSimpleChemsitryValue) ? new FluidStackHBM(Fluids.HEATINGOIL.get(), 200) : new FluidStackHBM(Fluids.GAS.get(), 200))
                .outputItems(new ItemStack(ModItems.CORDITE.get(), 4)));

        register(new GenericRecipe("chem.rocketfuel").setup(200, 100)
                .inputItems(new ComparableStack(ModItems.SOLID_FUEL.get(), 2))
                .inputFluids(new FluidStackHBM(Fluids.PETROLEUM.get(), 200, GeneralConfig.ENABLE_528 ? 1 : 0), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 100))
                .outputItems(new ItemStack(ModItems.ROCKET_FUEL.get(), 4)));

        register(new GenericRecipe("chem.dynamite").setup(50, 100)
                .inputItems(new ComparableStack(Items.SUGAR), new TagStack(ItemTags.create(ResLocation("forge", "powders/niter"))), new TagStack(ItemTags.create(ResLocation("forge", "sand"))))
                .outputItems(new ItemStack(ModItems.BALL_DYNAMITE.get(), 2)));

        register(new GenericRecipe("chem.tnt").setup(100, 1_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/niter"))))
                .inputFluids(new FluidStackHBM(Fluids.AROMATICS.get(), 500, GeneralConfig.ENABLE_528 ? 1 : 0))
                .outputItems(new ItemStack(ModItems.BALL_TNT.get(), 4)));

        register(new GenericRecipe("chem.tatb").setup(50, 5_000)
                .inputItems(new ComparableStack(ModItems.BALL_TNT.get()))
                .inputFluids(new FluidStackHBM(Fluids.SOURGAS.get(), 200, 1), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 10))
                .outputItems(new ItemStack(ModItems.BALL_TATB.get())));

        register(new GenericRecipe("chem.c4").setup(100, 1_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/niter"))))
                .inputFluids(new FluidStackHBM(Fluids.UNSATURATEDS.get(), 500, GeneralConfig.ENABLE_528 ? 1 : 0))
                .outputItems(new ItemStack(ModItems.INGOT_C4.get(), 4)));

        register(new GenericRecipe("chem.polarized").setup(100, 500)
                .inputFluids(new FluidStackHBM(Fluids.PETROLEUM.get(), 1_000))
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "glass_panes"))))
                .outputItems(new ItemStack(ModItems.PART_GENERIC_GLASS_POLARIZED.get(), 16)));

        register(new GenericRecipe("chem.yellowcake").setup(250, 500)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "billets/uranium")), 2), new TagStack(ItemTags.create(ResLocation("forge", "powders/sulfur")), 2))
                .inputFluids(new FluidStackHBM(Fluids.PEROXIDE.get(), 500))
                .outputItems(new ItemStack(ModItems.POWDER_YELLOWCAKE.get())));

        register(new GenericRecipe("chem.uf6").setup(100, 500).preferFluidOutput()
                .inputItems(new ComparableStack(ModItems.POWDER_YELLOWCAKE.get()), new TagStack(ItemTags.create(ResLocation("forge", "powders/fluorite")), 4))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000))
                .outputItems(new ItemStack(ModItems.SULFUR.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.UF6.get(), 1_200)));

        register(new GenericRecipe("chem.puf6").setup(200, 500)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/plutonium"))), new TagStack(ItemTags.create(ResLocation("forge", "powders/fluorite")), 3))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 1_000))
                .outputFluids(new FluidStackHBM(Fluids.PUF6.get(), 900)));

        register(new GenericRecipe("chem.sas3").setup(200, 5_000)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "powders/schrabidium"))), new TagStack(ItemTags.create(ResLocation("forge", "powders/sulfur")), 2))
                .inputFluids(new FluidStackHBM(Fluids.PEROXIDE.get(), 2_000))
                .outputFluids(new FluidStackHBM(Fluids.SAS3.get(), 1_000)));

        register(new GenericRecipe("chem.balefire").setup(100, 10_000)
                .inputItems(new ComparableStack(ModItems.EGG_BALEFIRE_SHARD.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 6_000))
                .outputItems(new ItemStack(ModItems.POWDER_BALEFIRE.get()))
                .outputFluids(new FluidStackHBM(Fluids.BALEFIRE.get(), 8_000)));

        register(new GenericRecipe("chem.dhc").setup(400, 500)
                .inputFluids(new FluidStackHBM(Fluids.DEUTERIUM.get(), 500), new FluidStackHBM(Fluids.REFORMGAS.get(), 250), new FluidStackHBM(Fluids.SYNGAS.get(), 250))
                .outputFluids(new FluidStackHBM(Fluids.DHC.get(), 500)));

        register(new GenericRecipe("chem.osmiridiumdeath").setup(240, 1_000)
                .inputItems(new ComparableStack(ModItems.POWDER_PALEOGENITE.get()), new TagStack(ItemTags.create(ResLocation("forge", "powders/fluorite")), 8), new ComparableStack(ModItems.NUGGET_BISMUTH.get(), 4))
                .inputFluids(new FluidStackHBM(Fluids.PEROXIDE.get(), 1_000, 5))
                .outputFluids(new FluidStackHBM(Fluids.DEATH.get(), 1_000, 0)));

        register(new GenericRecipe("chem.ticl4").setup(60, 500)
                .inputItems(new ComparableStack(ModItems.CHUNK_ORE_ILMENITE.get(), 4), new TagStack(ModItemTags.ANY_COKE))
                .inputFluids(new FluidStackHBM(Fluids.CHLORINE.get(), 500))
                .outputFluids(new FluidStackHBM(Fluids.TITANIUM_TETRACHLORIDE.get(), 4_000)));

        register(new GenericRecipe("chem.tel").setup(40, 100)
                .inputItems(new TagStack(ItemTags.create(ResLocation("forge", "tar"))), new ComparableStack(ModItems.POWDER_LEAD.get()))
                .inputFluids(new FluidStackHBM(Fluids.PETROLEUM.get(), 100), new FluidStackHBM(Fluids.STEAM.get(), 1000))
                .outputItems(com.hbm.items.ItemEnumMulti.createStackWithMeta(ModItems.FUEL_ADDITIVE, 1, 0)));

        register(new GenericRecipe("chem.deicer").setup(40, 100)
                .inputFluids(new FluidStackHBM(Fluids.GAS.get(), 100), new FluidStackHBM(Fluids.HYDROGEN.get(), 50))
                .outputItems(com.hbm.items.ItemEnumMulti.createStackWithMeta(ModItems.FUEL_ADDITIVE, 1, 1)));


        register(new GenericRecipe("chem.lightconstruction").setupNamed(400, 25_000).outputItems(new ItemStack(ModItems.PART_GENERIC_ALCLAD.get(), 1))
                .inputItems(new ComparableStack(ModItems.PLATE_DURA_STEEL.get(), 2))
                .inputFluids(new FluidStackHBM(Fluids.XYLENE.get(), 1_000), new FluidStackHBM(Fluids.PHOSGENE.get(), 1_000), new FluidStackHBM(Fluids.SOURGAS.get(), 4_000)));


        this.register(new GenericRecipe("chem.carboncarbon").setupNamed(400, 100_000).outputItems(new ItemStack(ModItems.PART_GENERIC_ALCLAD.get(), 1))
                .inputItems(new TagStack(ModItemTags.ANY_COKE, 8), new ComparableStack(ModItems.PLATE_TITANIUM.get(), 1))
                .inputFluids(new FluidStackHBM(Fluids.HEAVYOIL_VACUUM.get(), 1_000), new FluidStackHBM(Fluids.SYNGAS.get(), 8_000)));

        register(new GenericRecipe("chem.coltancleaning").setup(60, 100)
                .inputItems(new ComparableStack(ModItems.POWDER_COLTAN_ORE.get(), 2), new ComparableStack(ModItems.POWDER_COAL.get()))
                .inputFluids(new FluidStackHBM(Fluids.PEROXIDE.get(), 250), new FluidStackHBM(Fluids.HYDROGEN.get(), 500))
                .outputItems(new ItemStack(ModItems.POWDER_COLTAN.get()), new ItemStack(ModItems.POWDER_NIOBIUM.get()), new ItemStack(ModItems.DUST.get()))
                .outputFluids(new FluidStackHBM(Fluids.WATER.get(), 500)));

        register(new GenericRecipe("chem.napalm").setup(40, 100)
                .inputItems(ComparableStack.emptyFluidContainer((ItemFluidCanister) ModItems.FLUID_CANISTER.get(), 1))
                .inputFluids(new FluidStackHBM(Fluids.GASOLINE.get(), 100), new FluidStackHBM(Fluids.AROMATICS.get(), 50))
                .outputItems(new ItemStack(ModItems.CANISTER_NAPALM.get())));

        register(new GenericRecipe("chem.laminate").setup(20, 100)
                .inputItems(new TagStack(ModItemTags.ANY_GLASS_BLOCKS),
                        new TagStack(ItemTags.create(ResLocation("forge", "bolts/steel")), 4))
                .inputFluids(new FluidStackHBM(Fluids.XYLENE.get(), 50), new FluidStackHBM(Fluids.PHOSGENE.get(), 50))
                .outputItems(new ItemStack(ModBlocks.REINFORCED_LAMINATE.get())));

        ItemStack agar = bacteria(EnumBacteriaType.AGAR, 1);
        ItemStack inert = bacteria(EnumBacteriaType.ANTHRAX_INERT, 1);
        ItemStack mutated = bacteria(EnumBacteriaType.ANTHRAX_MUTATED, 1);

        register(new GenericRecipe("chem.agar").setup(100, 250)
                .inputItems(new ComparableStack(Items.SUGAR), new ComparableStack(ModItems.POWDER_SAWDUST.get()))
                .inputFluids(new FluidStackHBM(Fluids.SALIENT.get(), 1_000))
                .outputItems(agar));

        register(new GenericRecipe("chem.anthraxrecycling").setupNamed(100, 250)
                .inputItems(new ComparableStack(bacteria(EnumBacteriaType.ANTHRAX_DEAD, 4)))
                .inputFluids(new FluidStackHBM(Fluids.SALIENT.get(), 250))
                .outputItems(agar.copy()));

        register(new GenericRecipe("chem.growinertanthrax").setupNamed(600, 500)
                .inputItems(new ComparableStack(inert), new ComparableStack(agar))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 4_000))
                .outputItems(inert.copyWithCount(2)));

        register(new GenericRecipe("chem.growmutatedanthrax").setupNamed(600, 500)
                .inputItems(new ComparableStack(mutated), new ComparableStack(agar))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 4_000))
                .outputItems(mutated.copyWithCount(2)));

        ChanceOutputMulti outcomes = new ChanceOutputMulti();
        outcomes.pool.add(new ChanceOutput(mutated.copy(), 1));
        outcomes.pool.add(new ChanceOutput(bacteria(EnumBacteriaType.ANTHRAX_DEAD, 1), 79));
        outcomes.pool.add(new ChanceOutput(inert.copy(), 20));
        register(new GenericRecipe("chem.mutateanthrax").setupNamed(600, 2_000)
                .inputItems(new ComparableStack(inert), new ComparableStack(agar),
                        new ComparableStack(ModItems.NUGGET_CO60.get()))
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 4_000))
                .outputItems(outcomes, new ChanceOutput(new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get()))));
    }

    private static ItemStack bacteria(EnumBacteriaType variant, int count) {
        return ItemEnumMulti.stackFromEnum(ModItems.BACTERIA.get(), variant, count);
    }
}
