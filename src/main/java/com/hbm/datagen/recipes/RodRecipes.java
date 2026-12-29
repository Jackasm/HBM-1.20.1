package com.hbm.datagen.recipes;

import com.hbm.items.ModItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.item.Item;

import java.util.function.Consumer;
import java.util.function.Function;

import static com.hbm.util.RefStrings.MODID;

/**
 * Crafting-table rod recipes migrated from HBM 1.7.10 RodRecipes.
 * Uses the port's data-generation recipe pipeline, not legacy GameRegistry.
 *
 * Only recipes whose item representations are already ported belong here.
 * Additional fuel variants require mapping original metadata to 1.20.1 items.
 */
public final class RodRecipes {
    private RodRecipes() {}

    public static void generateRodRecipes(Consumer<FinishedRecipe> writer,
                                          Function<Item, InventoryChangeTrigger.TriggerInstance> has) {
        // Original breeding-rod casing: 16 empty rods from steel and lead plates.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ROD_EMPTY.get(), 16)
                .pattern("SSS")
                .pattern("L L")
                .pattern("SSS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('L', ModItems.PLATE_LEAD.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                // Ванильный RecipeBuilder запрещает явный id, совпадающий с дефолтным (id результата):
                // такие рецепты сохраняются без аргумента id, иначе runData падает.
                .save(writer);

        // Original Zirnox casing: four empty rods, zirconium nuggets and beryllium ingot.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ROD_ZIRNOX_EMPTY.get(), 4)
                .pattern("Z Z").pattern("ZBZ").pattern("Z Z")
                .define('Z', ModItems.NUGGET_ZIRCONIUM.get())
                .define('B', ModItems.INGOT_BERYLLIUM.get())
                .unlockedBy("has_zirconium", has.apply(ModItems.NUGGET_ZIRCONIUM.get()))
                .save(writer);

        // Original RBMK empty assembly: zirconium ingots around a quad empty rod.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_FUEL_EMPTY.get())
                .pattern("ZRZ").pattern("Z Z").pattern("ZRZ")
                .define('Z', ModItems.INGOT_ZIRCONIUM.get())
                .define('R', ModItems.ROD_QUAD_EMPTY.get())
                .unlockedBy("has_quad_rod", has.apply(ModItems.ROD_QUAD_EMPTY.get()))
                .save(writer);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROD_DUAL_EMPTY.get())
                .requires(ModItems.ROD_EMPTY.get(), 2)
                .unlockedBy("has_rod", has.apply(ModItems.ROD_EMPTY.get()))
                .save(writer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROD_QUAD_EMPTY.get())
                .requires(ModItems.ROD_EMPTY.get(), 4)
                .unlockedBy("has_rod", has.apply(ModItems.ROD_EMPTY.get()))
                .save(writer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROD_EMPTY.get(), 2)
                .requires(ModItems.ROD_DUAL_EMPTY.get())
                .unlockedBy("has_dual", has.apply(ModItems.ROD_DUAL_EMPTY.get()))
                .save(writer, MODID + ":rod_empty_from_dual");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROD_EMPTY.get(), 4)
                .requires(ModItems.ROD_QUAD_EMPTY.get())
                .unlockedBy("has_quad", has.apply(ModItems.ROD_QUAD_EMPTY.get()))
                .save(writer, MODID + ":rod_empty_from_quad");
        load(writer, has, "zirnox_natural_uranium", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_URANIUM, ModItems.ROD_ZIRNOX_NATURAL_URANIUM, 2);
        load(writer, has, "zirnox_uranium", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_URANIUM_FUEL, ModItems.ROD_ZIRNOX_URANIUM, 2);
        load(writer, has, "zirnox_th232", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_TH232, ModItems.ROD_ZIRNOX_TH232, 2);
        load(writer, has, "zirnox_thorium", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_THORIUM_FUEL, ModItems.ROD_ZIRNOX_THORIUM, 2);
        load(writer, has, "zirnox_mox", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_MOX_FUEL, ModItems.ROD_ZIRNOX_MOX, 2);
        load(writer, has, "zirnox_plutonium", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_PLUTONIUM_FUEL, ModItems.ROD_ZIRNOX_PLUTONIUM, 2);
        load(writer, has, "zirnox_u233", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_U233, ModItems.ROD_ZIRNOX_U233, 2);
        load(writer, has, "zirnox_u235", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_U235, ModItems.ROD_ZIRNOX_U235, 2);
        load(writer, has, "zirnox_les", ModItems.ROD_ZIRNOX_EMPTY, ModItems.BILLET_LES, ModItems.ROD_ZIRNOX_LES, 2);
        load(writer, has, "rbmk_uzh", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_UZH, ModItems.RBMK_FUEL_UZH, 8);
        load(writer, has, "rbmk_ueu", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_URANIUM, ModItems.RBMK_FUEL_UEU, 8);
        load(writer, has, "rbmk_meu", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_URANIUM_FUEL, ModItems.RBMK_FUEL_MEU, 8);
        load(writer, has, "rbmk_heu233", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_U233, ModItems.RBMK_FUEL_HEU233, 8);
        load(writer, has, "rbmk_heu235", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_U235, ModItems.RBMK_FUEL_HEU235, 8);
        load(writer, has, "rbmk_thmeu", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_THORIUM_FUEL, ModItems.RBMK_FUEL_THMEU, 8);
        load(writer, has, "rbmk_mox", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_MOX_FUEL, ModItems.RBMK_FUEL_MOX, 8);
        load(writer, has, "rbmk_lep", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_PLUTONIUM_FUEL, ModItems.RBMK_FUEL_LEP, 8);
        load(writer, has, "rbmk_mep", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_PU_MIX, ModItems.RBMK_FUEL_MEP, 8);
        load(writer, has, "rbmk_hep239", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_PU239, ModItems.RBMK_FUEL_HEP239, 8);
        load(writer, has, "rbmk_hep241", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_PU241, ModItems.RBMK_FUEL_HEP241, 8);
        load(writer, has, "rbmk_lea", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_AMERICIUM_FUEL, ModItems.RBMK_FUEL_LEA, 8);
        load(writer, has, "rbmk_mea", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_AM_MIX, ModItems.RBMK_FUEL_MEA, 8);
        load(writer, has, "rbmk_hea241", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_AM241, ModItems.RBMK_FUEL_HEA241, 8);
        load(writer, has, "rbmk_hea242", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_AM242, ModItems.RBMK_FUEL_HEA242, 8);
        load(writer, has, "rbmk_men", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_NEPTUNIUM_FUEL, ModItems.RBMK_FUEL_MEN, 8);
        load(writer, has, "rbmk_hen", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_NEPTUNIUM, ModItems.RBMK_FUEL_HEN, 8);
        load(writer, has, "rbmk_po210be", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_PO210BE, ModItems.RBMK_FUEL_PO210BE, 8);
        load(writer, has, "rbmk_ra226be", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_RA226BE, ModItems.RBMK_FUEL_RA226BE, 8);
        load(writer, has, "rbmk_pu238be", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_PU238BE, ModItems.RBMK_FUEL_PU238BE, 8);
        load(writer, has, "rbmk_leaus", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_AUSTRALIUM_LESSER, ModItems.RBMK_FUEL_LEAUS, 8);
        load(writer, has, "rbmk_heaus", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_AUSTRALIUM_GREATER, ModItems.RBMK_FUEL_HEAUS, 8);
        load(writer, has, "rbmk_les", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_LES, ModItems.RBMK_FUEL_LES, 8);
        load(writer, has, "rbmk_mes", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_SCHRABIDIUM_FUEL, ModItems.RBMK_FUEL_MES, 8);
        load(writer, has, "rbmk_hes", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_HES, ModItems.RBMK_FUEL_HES, 8);
        load(writer, has, "rbmk_balefire_gold", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_BALEFIRE_GOLD, ModItems.RBMK_FUEL_BALEFIRE_GOLD, 8);
        load(writer, has, "rbmk_flashlead", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_FLASHLEAD, ModItems.RBMK_FUEL_FLASHLEAD, 8);
        load(writer, has, "rbmk_zfb_bismuth", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_ZFB_BISMUTH, ModItems.RBMK_FUEL_ZFB_BISMUTH, 8);
        load(writer, has, "rbmk_zfb_pu241", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_ZFB_PU241, ModItems.RBMK_FUEL_ZFB_PU241, 8);
        load(writer, has, "rbmk_zfb_am_mix", ModItems.RBMK_FUEL_EMPTY, ModItems.BILLET_ZFB_AM_MIX, ModItems.RBMK_FUEL_ZFB_AM_MIX, 8);

        // Lead breeding rods: original 6, 12 and 24 nugget equivalents.
        leadRod(writer, has, "single", ModItems.ROD_EMPTY, ModItems.ROD_LEAD, 0, 6, 6);
        leadRod(writer, has, "dual", ModItems.ROD_DUAL_EMPTY, ModItems.ROD_DUAL_LEAD, 1, 3, 12);
        leadRod(writer, has, "quad", ModItems.ROD_QUAD_EMPTY, ModItems.ROD_QUAD_LEAD, 2, 6, 24);

        // Watz pellets: four ingots around a graphite ingot.
        watz(writer, has, "schrabidium", ModItems.INGOT_SCHRABIDIUM, ModItems.WATZ_PELLET_SCHRABIDIUM);
        watz(writer, has, "hes", ModItems.INGOT_HES, ModItems.WATZ_PELLET_HES);
        watz(writer, has, "mes", ModItems.INGOT_SCHRABIDIUM_FUEL, ModItems.WATZ_PELLET_MES);
        watz(writer, has, "les", ModItems.INGOT_LES, ModItems.WATZ_PELLET_LES);
        watz(writer, has, "hen", ModItems.INGOT_NEPTUNIUM, ModItems.WATZ_PELLET_HEN);
        watz(writer, has, "meu", ModItems.INGOT_URANIUM_FUEL, ModItems.WATZ_PELLET_MEU);
        watz(writer, has, "mep", ModItems.INGOT_PU_MIX, ModItems.WATZ_PELLET_MEP);
        watz(writer, has, "lead", ModItems.INGOT_LEAD, ModItems.WATZ_PELLET_LEAD);
        watz(writer, has, "boron", ModItems.INGOT_BORON, ModItems.WATZ_PELLET_BORON);
        watz(writer, has, "du", ModItems.INGOT_U238, ModItems.WATZ_PELLET_DU);

        // PWR fuel: two billets with a polymer plate between them.
        pwr(writer, has, "meu", ModItems.BILLET_URANIUM_FUEL, ModItems.PWR_FUEL_MEU);
        pwr(writer, has, "heu233", ModItems.BILLET_U233, ModItems.PWR_FUEL_HEU233);
        pwr(writer, has, "heu235", ModItems.BILLET_U235, ModItems.PWR_FUEL_HEU235);
        pwr(writer, has, "men", ModItems.BILLET_NEPTUNIUM_FUEL, ModItems.PWR_FUEL_MEN);
        pwr(writer, has, "hen237", ModItems.BILLET_NEPTUNIUM, ModItems.PWR_FUEL_HEN237);
        pwr(writer, has, "mox", ModItems.BILLET_MOX_FUEL, ModItems.PWR_FUEL_MOX);
        pwr(writer, has, "mep", ModItems.BILLET_PU_MIX, ModItems.PWR_FUEL_MEP);
        pwr(writer, has, "hep239", ModItems.BILLET_PU239, ModItems.PWR_FUEL_HEP239);
        pwr(writer, has, "hep241", ModItems.BILLET_PU241, ModItems.PWR_FUEL_HEP241);
        pwr(writer, has, "mea", ModItems.BILLET_AM_MIX, ModItems.PWR_FUEL_MEA);
        pwr(writer, has, "hea242", ModItems.BILLET_AM242, ModItems.PWR_FUEL_HEA242);
        pwr(writer, has, "hes326", ModItems.BILLET_SCHRABIDIUM, ModItems.PWR_FUEL_HES326);
        pwr(writer, has, "hes327", ModItems.BILLET_SOLINIUM, ModItems.PWR_FUEL_HES327);
        bfbPwr(writer, has, "am_mix", ModItems.BILLET_AM_MIX, ModItems.NUGGET_PLUTONIUM_FUEL, ModItems.PWR_FUEL_BFB_AM_MIX);
        bfbPwr(writer, has, "pu241", ModItems.BILLET_PU241, ModItems.NUGGET_URANIUM_FUEL, ModItems.PWR_FUEL_BFB_PU241);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ICF_PELLET_EMPTY.get())
                .pattern("ZLZ").pattern("L L").pattern("ZLZ")
                .define('Z', ModItems.WIRE_FINE_ZIRCONIUM.get())
                .define('L', ModItems.WIRE_FINE_LEAD.get())
                .unlockedBy("has_zirconium_wire", has.apply(ModItems.WIRE_FINE_ZIRCONIUM.get()))
                .save(writer);
        // Remaining original Zirnox and RBMK assembly variants.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROD_ZIRNOX_ZFB_MOX.get())
                .requires(ModItems.ROD_ZIRNOX_EMPTY.get())
                .requires(ModItems.BILLET_MOX_FUEL.get())
                .requires(ModItems.BILLET_ZIRCONIUM.get())
                .unlockedBy("has_empty_zirnox", has.apply(ModItems.ROD_ZIRNOX_EMPTY.get()))
                .save(writer, MODID + ":rod_load_zirnox_zfb_mox");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROD_ZIRNOX_LITHIUM.get())
                .requires(ModItems.ROD_ZIRNOX_EMPTY.get()).requires(ModItems.LITHIUM.get(), 2)
                .unlockedBy("has_empty_zirnox", has.apply(ModItems.ROD_ZIRNOX_EMPTY.get()))
                .save(writer, MODID + ":rod_load_zirnox_lithium");
        load(writer, has, "rbmk_balefire", ModItems.RBMK_FUEL_EMPTY, ModItems.EGG_BALEFIRE_SHARD, ModItems.RBMK_FUEL_BALEFIRE, 8);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RBMK_FUEL_DRX.get())
                .requires(ModItems.RBMK_FUEL_BALEFIRE.get())
                .requires(ModItems.PARTICLE_DIGAMMA.get())
                .unlockedBy("has_balefire", has.apply(ModItems.RBMK_FUEL_BALEFIRE.get()))
                .save(writer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROD_QUAD_EMPTY.get())
                .requires(ModItems.ROD_DUAL_EMPTY.get(), 2)
                .unlockedBy("has_dual", has.apply(ModItems.ROD_DUAL_EMPTY.get()))
                .save(writer, MODID + ":rod_quad_from_dual");


        // Depleted Zirnox fuel processing.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_NATURAL_URANIUM.get(), 2).requires(ModItems.ROD_ZIRNOX_NATURAL_URANIUM_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_NATURAL_URANIUM_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_natural_uranium");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_URANIUM.get(), 2).requires(ModItems.ROD_ZIRNOX_URANIUM_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_URANIUM_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_uranium");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_THORIUM.get(), 2).requires(ModItems.ROD_ZIRNOX_THORIUM_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_THORIUM_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_thorium");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_MOX.get(), 2).requires(ModItems.ROD_ZIRNOX_MOX_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_MOX_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_mox");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_PLUTONIUM.get(), 2).requires(ModItems.ROD_ZIRNOX_PLUTONIUM_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_PLUTONIUM_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_plutonium");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_U233.get(), 2).requires(ModItems.ROD_ZIRNOX_U233_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_U233_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_u233");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_U235.get(), 2).requires(ModItems.ROD_ZIRNOX_U235_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_U235_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_u235");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_SCHRABIDIUM.get(), 2).requires(ModItems.ROD_ZIRNOX_LES_FUEL_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_LES_FUEL_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_les");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WASTE_ZFB_MOX.get(), 2).requires(ModItems.ROD_ZIRNOX_ZFB_MOX_DEPLETED.get()).unlockedBy("has_depleted", has.apply(ModItems.ROD_ZIRNOX_ZFB_MOX_DEPLETED.get())).save(writer, MODID + ":zirnox_waste_zfb_mox");
        // Breeding rod loading and unloading.
        breeding(writer, has, "co", ModItems.ROD_EMPTY, ModItems.BILLET_COBALT, ModItems.ROD_CO, 1);
        breeding(writer, has, "dual_co", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_COBALT, ModItems.ROD_DUAL_CO, 2);
        breeding(writer, has, "quad_co", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_COBALT, ModItems.ROD_QUAD_CO, 4);
        breeding(writer, has, "co60", ModItems.ROD_EMPTY, ModItems.BILLET_CO60, ModItems.ROD_CO60, 1);
        breeding(writer, has, "dual_co60", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_CO60, ModItems.ROD_DUAL_CO60, 2);
        breeding(writer, has, "quad_co60", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_CO60, ModItems.ROD_QUAD_CO60, 4);
        breeding(writer, has, "ra226", ModItems.ROD_EMPTY, ModItems.BILLET_RA226, ModItems.ROD_RA226, 1);
        breeding(writer, has, "dual_ra226", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_RA226, ModItems.ROD_DUAL_RA226, 2);
        breeding(writer, has, "quad_ra226", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_RA226, ModItems.ROD_QUAD_RA226, 4);
        breeding(writer, has, "ac227", ModItems.ROD_EMPTY, ModItems.BILLET_ACTINIUM, ModItems.ROD_AC227, 1);
        breeding(writer, has, "dual_ac227", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_ACTINIUM, ModItems.ROD_DUAL_AC227, 2);
        breeding(writer, has, "quad_ac227", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_ACTINIUM, ModItems.ROD_QUAD_AC227, 4);
        breeding(writer, has, "th232", ModItems.ROD_EMPTY, ModItems.BILLET_TH232, ModItems.ROD_TH232, 1);
        breeding(writer, has, "dual_th232", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_TH232, ModItems.ROD_DUAL_TH232, 2);
        breeding(writer, has, "quad_th232", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_TH232, ModItems.ROD_QUAD_TH232, 4);
        breeding(writer, has, "thf", ModItems.ROD_EMPTY, ModItems.BILLET_THORIUM_FUEL, ModItems.ROD_THF, 1);
        breeding(writer, has, "dual_thf", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_THORIUM_FUEL, ModItems.ROD_DUAL_THF, 2);
        breeding(writer, has, "quad_thf", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_THORIUM_FUEL, ModItems.ROD_QUAD_THF, 4);
        breeding(writer, has, "u235", ModItems.ROD_EMPTY, ModItems.BILLET_U235, ModItems.ROD_U235, 1);
        breeding(writer, has, "dual_u235", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_U235, ModItems.ROD_DUAL_U235, 2);
        breeding(writer, has, "quad_u235", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_U235, ModItems.ROD_QUAD_U235, 4);
        breeding(writer, has, "np237", ModItems.ROD_EMPTY, ModItems.BILLET_NEPTUNIUM, ModItems.ROD_NP237, 1);
        breeding(writer, has, "dual_np237", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_NEPTUNIUM, ModItems.ROD_DUAL_NP237, 2);
        breeding(writer, has, "quad_np237", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_NEPTUNIUM, ModItems.ROD_QUAD_NP237, 4);
        breeding(writer, has, "u238", ModItems.ROD_EMPTY, ModItems.BILLET_U238, ModItems.ROD_U238, 1);
        breeding(writer, has, "dual_u238", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_U238, ModItems.ROD_DUAL_U238, 2);
        breeding(writer, has, "quad_u238", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_U238, ModItems.ROD_QUAD_U238, 4);
        breeding(writer, has, "pu238", ModItems.ROD_EMPTY, ModItems.BILLET_PU238, ModItems.ROD_PU238, 1);
        breeding(writer, has, "dual_pu238", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_PU238, ModItems.ROD_DUAL_PU238, 2);
        breeding(writer, has, "quad_pu238", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_PU238, ModItems.ROD_QUAD_PU238, 4);
        breeding(writer, has, "pu239", ModItems.ROD_EMPTY, ModItems.BILLET_PU239, ModItems.ROD_PU239, 1);
        breeding(writer, has, "dual_pu239", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_PU239, ModItems.ROD_DUAL_PU239, 2);
        breeding(writer, has, "quad_pu239", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_PU239, ModItems.ROD_QUAD_PU239, 4);
        breeding(writer, has, "rgp", ModItems.ROD_EMPTY, ModItems.BILLET_PU_MIX, ModItems.ROD_RGP, 1);
        breeding(writer, has, "dual_rgp", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_PU_MIX, ModItems.ROD_DUAL_RGP, 2);
        breeding(writer, has, "quad_rgp", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_PU_MIX, ModItems.ROD_QUAD_RGP, 4);
        breeding(writer, has, "waste", ModItems.ROD_EMPTY, ModItems.BILLET_NUCLEAR_WASTE, ModItems.ROD_WASTE, 1);
        breeding(writer, has, "dual_waste", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_NUCLEAR_WASTE, ModItems.ROD_DUAL_WASTE, 2);
        breeding(writer, has, "quad_waste", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_NUCLEAR_WASTE, ModItems.ROD_QUAD_WASTE, 4);
        breeding(writer, has, "uranium", ModItems.ROD_EMPTY, ModItems.BILLET_URANIUM, ModItems.ROD_URANIUM, 1);
        breeding(writer, has, "dual_uranium", ModItems.ROD_DUAL_EMPTY, ModItems.BILLET_URANIUM, ModItems.ROD_DUAL_URANIUM, 2);
        breeding(writer, has, "quad_uranium", ModItems.ROD_QUAD_EMPTY, ModItems.BILLET_URANIUM, ModItems.ROD_QUAD_URANIUM, 4);
        breeding(writer, has, "lithium", ModItems.ROD_EMPTY, ModItems.LITHIUM, ModItems.ROD_LITHIUM, 1);
        breeding(writer, has, "dual_lithium", ModItems.ROD_DUAL_EMPTY, ModItems.LITHIUM, ModItems.ROD_DUAL_LITHIUM, 2);
        breeding(writer, has, "quad_lithium", ModItems.ROD_QUAD_EMPTY, ModItems.LITHIUM, ModItems.ROD_QUAD_LITHIUM, 4);
        tritium(writer, has, "single", ModItems.ROD_TRITIUM, 1);
        tritium(writer, has, "dual", ModItems.ROD_DUAL_TRITIUM, 2);
        tritium(writer, has, "quad", ModItems.ROD_QUAD_TRITIUM, 4);
    }

    private static void bfbPwr(Consumer<FinishedRecipe> writer,
                               Function<Item, InventoryChangeTrigger.TriggerInstance> has,
                               String name, RegistryObject<Item> fuelBillet,
                               RegistryObject<Item> nugget, RegistryObject<Item> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, output.get())
                .pattern("NFN").pattern("NIN").pattern("NBN")
                .define('N', nugget.get())
                .define('F', fuelBillet.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('B', ModItems.BILLET_BISMUTH.get())
                .unlockedBy("has_billet", has.apply(fuelBillet.get()))
                .save(writer);
    }

    private static void watz(Consumer<FinishedRecipe> writer,
                             Function<Item, InventoryChangeTrigger.TriggerInstance> has,
                             String name, RegistryObject<Item> material, RegistryObject<Item> pellet) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, pellet.get())
                .pattern(" I ").pattern("IGI").pattern(" I ")
                .define('I', material.get())
                .define('G', ModItems.INGOT_GRAPHITE.get())
                .unlockedBy("has_material", has.apply(material.get()))
                .save(writer);
    }

    private static void pwr(Consumer<FinishedRecipe> writer,
                            Function<Item, InventoryChangeTrigger.TriggerInstance> has,
                            String name, RegistryObject<Item> billet, RegistryObject<Item> fuel) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, fuel.get())
                .pattern("F").pattern("I").pattern("F")
                .define('F', billet.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_billet", has.apply(billet.get()))
                .save(writer);
    }

    private static void leadRod(Consumer<FinishedRecipe> writer,
                                Function<Item, InventoryChangeTrigger.TriggerInstance> has,
                                String name, RegistryObject<Item> casing, RegistryObject<Item> loaded,
                                int ingots, int nuggets, int recovered) {
        ShapelessRecipeBuilder recipe = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, loaded.get())
                .requires(casing.get())
                .unlockedBy("has_casing", has.apply(casing.get()));
        if (ingots > 0) recipe.requires(ModItems.INGOT_LEAD.get(), ingots);
        recipe.requires(ModItems.NUGGET_LEAD.get(), nuggets)
                .save(writer, MODID + ":rod_load_breeding_lead_" + name);
        // Minecraft's recipe result stack is limited to 64; 24 nuggets fits.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.NUGGET_LEAD.get(), recovered)
                .requires(loaded.get())
                .unlockedBy("has_loaded_rod", has.apply(loaded.get()))
                .save(writer, MODID + ":rod_unload_breeding_lead_" + name);
    }

    private static void breeding(Consumer<FinishedRecipe> writer,
                                 Function<Item, InventoryChangeTrigger.TriggerInstance> has,
                                 String name, RegistryObject<Item> empty, RegistryObject<Item> material,
                                 RegistryObject<Item> filled, int count) {
        load(writer, has, "breeding_" + name, empty, material, filled, count);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, material.get(), count)
                .requires(filled.get())
                .unlockedBy("has_loaded_rod", has.apply(filled.get()))
                .save(writer, MODID + ":rod_unload_breeding_" + name);
    }

    private static void tritium(Consumer<FinishedRecipe> writer,
                                Function<Item, InventoryChangeTrigger.TriggerInstance> has,
                                String name, RegistryObject<Item> rod, int count) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CELL_TRITIUM.get(), count)
                .requires(rod.get())
                .requires(ModItems.CELL_EMPTY.get(), count)
                .unlockedBy("has_tritium_rod", has.apply(rod.get()))
                .save(writer, MODID + ":rod_extract_tritium_" + name);
    }

    private static void load(Consumer<FinishedRecipe> writer,
                             Function<Item, InventoryChangeTrigger.TriggerInstance> has,
                             String name, RegistryObject<Item> empty, RegistryObject<Item> billet,
                             RegistryObject<Item> filled, int count) {
        ShapelessRecipeBuilder recipe = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, filled.get())
                .requires(empty.get())
                .requires(billet.get(), count)
                .unlockedBy("has_casing", has.apply(empty.get()));
        recipe.save(writer, MODID + ":rod_load_" + name);
    }
}
