package com.hbm.inventory.recipes;

import com.hbm.config.GeneralConfig;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.items.BrokenAssemblyPart;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;

/** Рецепты точной сборки и переработки бракованных деталей. */
public final class PrecAssRecipes extends GenericRecipes<GenericRecipe> {
    public static final PrecAssRecipes INSTANCE = new PrecAssRecipes();
    private PrecAssRecipes() {}

    @Override public int inputItemLimit() { return 9; }
    @Override public int inputFluidLimit() { return 1; }
    @Override public int outputItemLimit() { return 9; }
    @Override public int outputFluidLimit() { return 1; }
    @Override public String getFileName() { return "hbmPrecisionAssembly.json"; }
    @Override public GenericRecipe instantiateRecipe(String name) { return new GenericRecipe(name); }

    public void initializeBuiltins() {
        for (String id : recipeNameMap.keySet()) {
            pooledBlueprints.remove(id);
            blueprintPools.values().forEach(ids -> ids.removeIf(id::equals));
        }
        blueprintPools.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        deleteRecipes();
        registerDefaults();
    }

    /** Каталог из доверенного серверного пакета применяется целиком; файлы игрока не читаются. */
    @Override public void readRecipeStream(java.io.Reader reader) {
        var oldPools = new java.util.HashMap<String, java.util.List<String>>();
        blueprintPools.forEach((key, value) -> oldPools.put(key, new java.util.ArrayList<>(value)));
        var oldPooled = new java.util.HashMap<>(pooledBlueprints);
        PrecAssRecipes candidate = new PrecAssRecipes();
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

    private static final String POOL_PREFIX_528 = "528.";

    @Override public void registerDefaults() {
        registerPair(new GenericRecipe("precass.crystalcircuit").setup(600, 20_000L)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_CHIP_QUANTUM.get(), 4),
                        new ComparableStack(ModItems.INGOT_CFT.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_PCB.get(), 16),
                        new ComparableStack(ModItems.WIRE_FINE_GOLD.get(), 32))
                .inputItemsEx(new ComparableStack(ModItems.CIRCUIT_CHIP_QUANTUM.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_TANTALIUM.get(), 16),
                        new ComparableStack(ModItems.INGOT_CFT.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_PCB.get(), 16),
                        new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 4)),
                new ItemStack(ModItems.ORBITAL_CRYSTAL_CIRCUIT.get()), GeneralConfig.ENABLE_EXPENSIVE_MODE ? 25 : 50, 100);

        registerPair(with528Pool(new GenericRecipe("precass.chip"), "chip").setup(100, 200L)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_SILICON.get(), 1),
                        new ComparableStack(ModItems.PLATE_POLYMER.get(), 3),
                        new ComparableStack(ModItems.WIRE_FINE_GOLD.get(), 4)),
                new ItemStack(ModItems.CIRCUIT_CHIP.get()), 90, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 90);

        registerPair(with528Pool(new GenericRecipe("precass.chip_bismoid"), "chip_bismoid").setup(200, 1_000L)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_SILICON.get(), 4),
                        new ComparableStack(ModItems.PLATE_POLYMER.get(), 8),
                        new TagStack(ModItemTags.ANY_BISMOID_NUGGET, 2),
                        new ComparableStack(ModItems.WIRE_FINE_GOLD.get(), 4))
                .inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 500)),
                new ItemStack(ModItems.CIRCUIT_CHIP_BISMOID.get()), 75, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);

        registerPair(with528Pool(new GenericRecipe("precass.chip_quantum"), "chip_quantum").setup(300, 20_000L)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_SILICON.get(), 8),
                        new ComparableStack(ModItems.WIRE_DENSE_BSCCO.get(), 2),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 4),
                        new ComparableStack(ModItems.PELLET_CHARGED.get(), 4),
                        new ComparableStack(ModItems.WIRE_FINE_GOLD.get(), 8))
                .inputFluids(new FluidStackHBM(Fluids.HELIUM4.get(), 250)),
                new ItemStack(ModItems.CIRCUIT_CHIP_QUANTUM.get()), 90, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);

        registerPair(with528Pool(new GenericRecipe("precass.atomic_clock"), "strontium").setup(200, 2_000L)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_CHIP.get(), 8),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4),
                        new ComparableStack(ModItems.WIRE_FINE_ZIRCONIUM.get(), 8),
                        new ComparableStack(ModItems.POWDER_STRONTIUM.get(), 1)),
                new ItemStack(ModItems.CIRCUIT_ATOMIC_CLOCK.get()), 50, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);

        registerPair(new GenericRecipe("precass.controller").setup(400, 15_000L)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_CHIP.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR.get(), 32),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_TANTALIUM.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_CHASSIS.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_SPEED_1.get()),
                        new ComparableStack(ModItems.WIRE_FINE_LEAD.get(), 16))
                .inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 1_000)),
                new ItemStack(ModItems.CIRCUIT_CONTROLLER.get()), 75, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 90);

        registerPair(new GenericRecipe("precass.controller_advanced").setup(600, 25_000)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_CHIP_BISMOID.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_TANTALIUM.get(), 48),
                        new ComparableStack(ModItems.CIRCUIT_ATOMIC_CLOCK.get(), 1),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_CHASSIS.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_SPEED_3.get()),
                        new ComparableStack(ModItems.WIRE_FINE_LEAD.get(), 24))
                .inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 4_000)),
                new ItemStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get()), 50, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);

        registerPair(new GenericRecipe("precass.controller_quantum").setup(600, 250_000)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_CHIP_QUANTUM.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CHIP_BISMOID.get(), 48),
                        new ComparableStack(ModItems.CIRCUIT_ATOMIC_CLOCK.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 2),
                        new ComparableStack(ModItems.UPGRADE_OVERDRIVE_1.get()),
                        new ComparableStack(ModItems.WIRE_FINE_LEAD.get(), 32))
                .inputFluids(new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), 6_000)),
                new ItemStack(ModItems.CIRCUIT_CONTROLLER_QUANTUM.get()), 75, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);

        addFirstUpgrade(ModItems.UPGRADE_SPEED_1.get(), ModItems.UPGRADE_SPEED_2.get(), "precass.upgrade_speed_ii");
        addSecondUpgrade(ModItems.UPGRADE_SPEED_2.get(), ModItems.UPGRADE_SPEED_3.get(), "precass.upgrade_speed_iii");
        addFirstUpgrade(ModItems.UPGRADE_EFFECT_1.get(), ModItems.UPGRADE_EFFECT_2.get(), "precass.upgrade_effect_ii");
        addSecondUpgrade(ModItems.UPGRADE_EFFECT_2.get(), ModItems.UPGRADE_EFFECT_3.get(), "precass.upgrade_effect_iii");
        addFirstUpgrade(ModItems.UPGRADE_POWER_1.get(), ModItems.UPGRADE_POWER_2.get(), "precass.upgrade_power_ii");
        addSecondUpgrade(ModItems.UPGRADE_POWER_2.get(), ModItems.UPGRADE_POWER_3.get(), "precass.upgrade_power_iii");
        addFirstUpgrade(ModItems.UPGRADE_FORTUNE_1.get(), ModItems.UPGRADE_FORTUNE_2.get(), "precass.upgrade_fortune_ii");
        addSecondUpgrade(ModItems.UPGRADE_FORTUNE_2.get(), ModItems.UPGRADE_FORTUNE_3.get(), "precass.upgrade_fortune_iii");
        addFirstUpgrade(ModItems.UPGRADE_AFTERBURN_1.get(), ModItems.UPGRADE_AFTERBURN_2.get(), "precass.upgrade_ab_ii");
        addSecondUpgrade(ModItems.UPGRADE_AFTERBURN_2.get(), ModItems.UPGRADE_AFTERBURN_3.get(), "precass.upgrade_ab_iii");

        registerPair(new GenericRecipe("precass.upgrade_overdive_i").setup(200, 1_000)
                .inputItems(new ComparableStack(ModItems.UPGRADE_SPEED_3.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_EFFECT_3.get(), 1),
                        new ComparableStack(ModItems.INGOT_SATURNITE.get(), 16),
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 16),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 16)),
                new ItemStack(ModItems.UPGRADE_OVERDRIVE_1.get()), 50, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);
        registerPair(new GenericRecipe("precass.upgrade_overdive_ii").setup(600, 5_000)
                .inputItems(new ComparableStack(ModItems.UPGRADE_OVERDRIVE_1.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_SPEED_3.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_EFFECT_3.get(), 1),
                        new ComparableStack(ModItems.INGOT_SATURNITE.get(), 16),
                        new ComparableStack(ModItems.INGOT_CFT.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_BOARD.get(), 16)),
                new ItemStack(ModItems.UPGRADE_OVERDRIVE_2.get()), 50, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);
        registerPair(new GenericRecipe("precass.upgrade_overdive_iii").setup(1_200, 100_000)
                .inputItems(new ComparableStack(ModItems.UPGRADE_OVERDRIVE_2.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_SPEED_3.get(), 1),
                        new ComparableStack(ModItems.UPGRADE_EFFECT_3.get(), 1),
                        new TagStack(ModItemTags.ANY_BISMOID_BRONZE_INGOT, 16),
                        new ComparableStack(ModItems.INGOT_CFT.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_BISMOID.get(), 16)),
                new ItemStack(ModItems.UPGRADE_OVERDRIVE_3.get()), 25, GeneralConfig.ENABLE_EXPENSIVE_MODE ? 50 : 75);

        int min = 1_200;

        this.register(new GenericRecipe("precass.blueprints").setup(5 * min, 20_000L)
                .inputItems(new ComparableStack(Items.PAPER, 16),
                        new TagStack(Tags.Items.DYES_BLUE, 16),
                        new ComparableStack(Items.PUFFERFISH, 4))
                .outputItems(weighted(
                    new ChanceOutput(folder(0), 10),
                    new ChanceOutput(new ItemStack(Items.PAPER, 16), 90))
                ));
        this.register(new GenericRecipe("precass.beigeprints").setup(5 * min, 50_000L)
                .inputItems(new ComparableStack(Items.PAPER, 24),
                        new ComparableStack(ModItems.CINNABAR.get(), 24),
                        new ComparableStack(Items.PUFFERFISH, 8))
                .outputItems(weighted(
                    new ChanceOutput(folder(1), 5),
                    new ChanceOutput(new ItemStack(Items.PAPER, 24), 95))
                ));

        this.register(new GenericRecipe("precass.rpahelmet").setup(3 * min, 25_000L)
                .inputItems(new ComparableStack(ModItems.PLATE_ARMOR_AJR.get(), 12),
                        new ComparableStack(ModItems.PLATE_CAST_SATURNITE.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_ADVANCED.get(), 4),
                        new ComparableStack(ModItems.PLATE_KEVLAR.get(), 8))
                .outputItems(new ItemStack(ModArmorItems.RPA_HELMET.get())).setPools(this.POOL_PREFIX_DISCOVER + ".rpa"));
        this.register(new GenericRecipe("precass.rpaplate").setup(3 * min, 25_000L)
                .inputItems(new ComparableStack(ModItems.PLATE_ARMOR_AJR.get(), 24),
                        new ComparableStack(ModItems.PLATE_CAST_SATURNITE.get(), 8),
                        new ComparableStack(ModItems.GUN_MECHANISM_SATURNITE.get(), 8),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 8),
                        new ComparableStack(ModItems.PLATE_KEVLAR.get(), 16),
                        new ComparableStack(ModItems.PARTS_LEGENDARY_T2.get()))
                .outputItems(new ItemStack(ModArmorItems.RPA_CHESTPLATE.get())).setPools(this.POOL_PREFIX_DISCOVER + ".rpa"));
        this.register(new GenericRecipe("precass.rpalegs").setup(3 * min, 25_000L)
                .inputItems(new ComparableStack(ModItems.PLATE_ARMOR_AJR.get(), 24),
                        new ComparableStack(ModItems.PLATE_CAST_SATURNITE.get(), 8),
                        new ComparableStack(ModItems.MOTOR_DESH.get(), 8),
                        new ComparableStack(ModItems.PLATE_KEVLAR.get(), 16))
                .outputItems(new ItemStack(ModArmorItems.RPA_LEGGINGS.get())).setPools(this.POOL_PREFIX_DISCOVER + ".rpa"));
        this.register(new GenericRecipe("precass.rpaboots").setup(3 * min, 25_000L)
                .inputItems(new ComparableStack(ModItems.PLATE_ARMOR_AJR.get(), 12),
                        new ComparableStack(ModItems.PLATE_CAST_SATURNITE.get(), 4),
                        new ComparableStack(ModItems.PLATE_KEVLAR.get(), 8))
                .outputItems(new ItemStack(ModArmorItems.RPA_BOOTS.get())).setPools(this.POOL_PREFIX_DISCOVER + ".rpa"));
    }

    private void addFirstUpgrade(Item lower, Item higher, String name) {

        registerPair(new GenericRecipe(name).setup(300, 10_000)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_CHIP.get(), 8),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_TANTALIUM.get(), 4),
                        new ComparableStack(lower), new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4)),
                new ItemStack(higher), 50, 75);
    }

    private void addSecondUpgrade(Item lower, Item higher, String name) {

        registerPair(new GenericRecipe(name).setup(400, 25_000)
                .inputItems(new ComparableStack(ModItems.CIRCUIT_CHIP.get(), 16),
                        new ComparableStack(ModItems.CIRCUIT_CAPACITOR_TANTALIUM.get(), 16),
                        new ComparableStack(lower), new ComparableStack(ModItems.INGOT_RUBBER.get(), 4))
                .inputFluids(new FluidStackHBM(Fluids.SOLVENT.get(), 500)),
                new ItemStack(higher), 25, 75);
    }

    private static GenericRecipe with528Pool(GenericRecipe recipe, String pool) {
        return GeneralConfig.ENABLE_528 ? recipe.setPools(POOL_PREFIX_528 + pool) : recipe;
    }

    private static ItemStack folder(int tier) {
        ItemStack folder = new ItemStack(ModItems.BLUEPRINT_FOLDER.get());
        if (tier != 0) folder.getOrCreateTag().putInt("folderTier", tier);
        return folder;
    }

    private static ChanceOutputMulti weighted(ChanceOutput... outputs) {
        ChanceOutputMulti result = new ChanceOutputMulti();
        result.pool.addAll(java.util.List.of(outputs));
        return result;
    }

    private void registerPair(GenericRecipe recipe, ItemStack output, int chance, int reclaim) {
        ItemStack broken = BrokenAssemblyPart.of(output);
        recipe.outputItems(weighted(new ChanceOutput(output, chance), new ChanceOutput(broken, 100 - chance)));
        register(recipe);

        float fraction = reclaim / 100F;
        IOutput[] recovered = new IOutput[recipe.inputItem.length];
        for (int i = 0; i < recovered.length; i++) {
            var ingredient = recipe.inputItem[i];
            ItemStack stack = ingredient instanceof TagStack tag
                    ? new ItemStack(recoveryItem(tag), tag.getStackSize())
                    : ingredient.extractForNEI().get(0).copy();
            recovered[i] = new ChanceOutput(stack, fraction);
        }
        GenericRecipe recycling = new GenericRecipe(recipe.getInternalName() + ".recycle")
                .setup(recipe.duration, recipe.power).setNameWrapper("precass.recycle")
                .setIcon(broken).inputItems(new ComparableStack(broken)).outputItems(recovered);
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0) {
            FluidStackHBM fluid = recipe.inputFluid[0];
            recycling.outputFluids(new FluidStackHBM(fluid.type, Math.round(fluid.fill * fraction)));
        }
        register(recycling);
    }

    /** Сборка принимает весь тег. Разборка возвращает его канонический материал. */
    private static Item recoveryItem(TagStack ingredient) {
        var tag = ingredient.tag;
        if (tag.equals(ModItemTags.ANY_PLASTIC_INGOT)) return ModItems.INGOT_POLYMER.get();
        if (tag.equals(ModItemTags.ANY_HARDPLASTIC_INGOT)) return ModItems.INGOT_PC.get();
        if (tag.equals(ModItemTags.ANY_BISMOID_NUGGET)) return ModItems.NUGGET_BISMUTH.get();
        if (tag.equals(ModItemTags.ANY_BISMOID_BRONZE_INGOT)) return ModItems.INGOT_BISMUTH_BRONZE.get();
        throw new IllegalArgumentException("Не задан материал разборки для " + tag.location());
    }
}
