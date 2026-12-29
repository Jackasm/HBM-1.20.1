package com.hbm_addons.test;

import com.hbm.util.ResLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Стенд рецептов стержней и топлива: перенос {@code com.hbm.crafting.RodRecipes} из 1.7.10.
 *
 * <p>Таблица ниже составлена по исходнику 1.7.10, а не по коду датагена, иначе стенд
 * проверял бы генератор сам себя. Для каждого рецепта собирается сетка крафта из эталонных
 * ингредиентов, и {@code RecipeManager} должен вернуть ровно ожидаемый предмет и количество.
 * Отдельная проверка требует, чтобы рецепт с ожидаемым id был загружен из датапака: это ловит
 * расхождение между датагеном и тем, что реально видит сервер.
 *
 * <p>Запуск: {@code gradlew.bat runServer "-Phbm.test=rod_recipes"}.
 * Артефакт: {@code run/test-results/rod_recipes.json}.
 */
public class RodRecipesTestRunner extends TestRunner {

    private record ShapelessSpec(String id, String output, int count, String[] inputs) {}

    private record ShapedSpec(String id, String output, int count, String pattern, Map<Character, String> keys) {}

    private static final List<ShapelessSpec> SHAPELESS = new ArrayList<>();
    private static final List<ShapedSpec> SHAPED = new ArrayList<>();

    private static void shapeless(String id, String output, int count, String... inputs) {
        SHAPELESS.add(new ShapelessSpec(id, output, count, inputs));
    }

    private static void shaped(String id, String output, int count, String pattern, String... keys) {
        Map<Character, String> map = new LinkedHashMap<>();
        for (String key : keys) {
            map.put(key.charAt(0), key.substring(2));
        }
        SHAPED.add(new ShapedSpec(id, output, count, pattern, map));
    }

    static {
        shaped("rod_empty", "rod_empty", 16, "SSS/L L/SSS", "S=plate_steel", "L=plate_lead");
        shaped("rod_zirnox_empty", "rod_zirnox_empty", 4, "Z Z/ZBZ/Z Z", "Z=nugget_zirconium", "B=ingot_beryllium");
        shaped("rbmk_fuel_empty", "rbmk_fuel_empty", 1, "ZRZ/Z Z/ZRZ", "Z=ingot_zirconium", "R=rod_quad_empty");
        shapeless("rod_dual_empty", "rod_dual_empty", 1, "rod_empty:2");
        shapeless("rod_quad_empty", "rod_quad_empty", 1, "rod_empty:4");
        shapeless("rod_empty_from_dual", "rod_empty", 2, "rod_dual_empty:1");
        shapeless("rod_empty_from_quad", "rod_empty", 4, "rod_quad_empty:1");
        shapeless("rod_quad_from_dual", "rod_quad_empty", 1, "rod_dual_empty:2");
        shapeless("rod_load_zirnox_natural_uranium", "rod_zirnox_natural_uranium", 1, "rod_zirnox_empty:1", "billet_uranium:2");
        shapeless("rod_load_zirnox_uranium", "rod_zirnox_uranium", 1, "rod_zirnox_empty:1", "billet_uranium_fuel:2");
        shapeless("rod_load_zirnox_th232", "rod_zirnox_th232", 1, "rod_zirnox_empty:1", "billet_th232:2");
        shapeless("rod_load_zirnox_thorium", "rod_zirnox_thorium", 1, "rod_zirnox_empty:1", "billet_thorium_fuel:2");
        shapeless("rod_load_zirnox_mox", "rod_zirnox_mox", 1, "rod_zirnox_empty:1", "billet_mox_fuel:2");
        shapeless("rod_load_zirnox_plutonium", "rod_zirnox_plutonium", 1, "rod_zirnox_empty:1", "billet_plutonium_fuel:2");
        shapeless("rod_load_zirnox_u233", "rod_zirnox_u233", 1, "rod_zirnox_empty:1", "billet_u233:2");
        shapeless("rod_load_zirnox_u235", "rod_zirnox_u235", 1, "rod_zirnox_empty:1", "billet_u235:2");
        shapeless("rod_load_zirnox_les", "rod_zirnox_les", 1, "rod_zirnox_empty:1", "billet_les:2");
        shapeless("rod_load_zirnox_zfb_mox", "rod_zirnox_zfb_mox", 1, "rod_zirnox_empty:1", "billet_mox_fuel:1", "billet_zirconium:1");
        shapeless("rod_load_zirnox_lithium", "rod_zirnox_lithium", 1, "rod_zirnox_empty:1", "lithium:2");
        shapeless("zirnox_waste_natural_uranium", "waste_natural_uranium", 2, "rod_zirnox_natural_uranium_fuel_depleted:1");
        shapeless("zirnox_waste_uranium", "waste_uranium", 2, "rod_zirnox_uranium_fuel_depleted:1");
        shapeless("zirnox_waste_thorium", "waste_thorium", 2, "rod_zirnox_thorium_fuel_depleted:1");
        shapeless("zirnox_waste_mox", "waste_mox", 2, "rod_zirnox_mox_fuel_depleted:1");
        shapeless("zirnox_waste_plutonium", "waste_plutonium", 2, "rod_zirnox_plutonium_fuel_depleted:1");
        shapeless("zirnox_waste_u233", "waste_u233", 2, "rod_zirnox_u233_fuel_depleted:1");
        shapeless("zirnox_waste_u235", "waste_u235", 2, "rod_zirnox_u235_fuel_depleted:1");
        shapeless("zirnox_waste_les", "waste_schrabidium", 2, "rod_zirnox_les_fuel_depleted:1");
        shapeless("zirnox_waste_zfb_mox", "waste_zfb_mox", 2, "rod_zirnox_zfb_mox_depleted:1");
        shapeless("rod_load_breeding_co", "rod_co", 1, "rod_empty:1", "billet_cobalt:1");
        shapeless("rod_load_breeding_dual_co", "rod_dual_co", 1, "rod_dual_empty:1", "billet_cobalt:2");
        shapeless("rod_load_breeding_quad_co", "rod_quad_co", 1, "rod_quad_empty:1", "billet_cobalt:4");
        shapeless("rod_unload_breeding_co", "billet_cobalt", 1, "rod_co:1");
        shapeless("rod_unload_breeding_dual_co", "billet_cobalt", 2, "rod_dual_co:1");
        shapeless("rod_unload_breeding_quad_co", "billet_cobalt", 4, "rod_quad_co:1");
        shapeless("rod_load_breeding_co60", "rod_co60", 1, "rod_empty:1", "billet_co60:1");
        shapeless("rod_load_breeding_dual_co60", "rod_dual_co60", 1, "rod_dual_empty:1", "billet_co60:2");
        shapeless("rod_load_breeding_quad_co60", "rod_quad_co60", 1, "rod_quad_empty:1", "billet_co60:4");
        shapeless("rod_unload_breeding_co60", "billet_co60", 1, "rod_co60:1");
        shapeless("rod_unload_breeding_dual_co60", "billet_co60", 2, "rod_dual_co60:1");
        shapeless("rod_unload_breeding_quad_co60", "billet_co60", 4, "rod_quad_co60:1");
        shapeless("rod_load_breeding_ra226", "rod_ra226", 1, "rod_empty:1", "billet_ra226:1");
        shapeless("rod_load_breeding_dual_ra226", "rod_dual_ra226", 1, "rod_dual_empty:1", "billet_ra226:2");
        shapeless("rod_load_breeding_quad_ra226", "rod_quad_ra226", 1, "rod_quad_empty:1", "billet_ra226:4");
        shapeless("rod_unload_breeding_ra226", "billet_ra226", 1, "rod_ra226:1");
        shapeless("rod_unload_breeding_dual_ra226", "billet_ra226", 2, "rod_dual_ra226:1");
        shapeless("rod_unload_breeding_quad_ra226", "billet_ra226", 4, "rod_quad_ra226:1");
        shapeless("rod_load_breeding_ac227", "rod_ac227", 1, "rod_empty:1", "billet_actinium:1");
        shapeless("rod_load_breeding_dual_ac227", "rod_dual_ac227", 1, "rod_dual_empty:1", "billet_actinium:2");
        shapeless("rod_load_breeding_quad_ac227", "rod_quad_ac227", 1, "rod_quad_empty:1", "billet_actinium:4");
        shapeless("rod_unload_breeding_ac227", "billet_actinium", 1, "rod_ac227:1");
        shapeless("rod_unload_breeding_dual_ac227", "billet_actinium", 2, "rod_dual_ac227:1");
        shapeless("rod_unload_breeding_quad_ac227", "billet_actinium", 4, "rod_quad_ac227:1");
        shapeless("rod_load_breeding_th232", "rod_th232", 1, "rod_empty:1", "billet_th232:1");
        shapeless("rod_load_breeding_dual_th232", "rod_dual_th232", 1, "rod_dual_empty:1", "billet_th232:2");
        shapeless("rod_load_breeding_quad_th232", "rod_quad_th232", 1, "rod_quad_empty:1", "billet_th232:4");
        shapeless("rod_unload_breeding_th232", "billet_th232", 1, "rod_th232:1");
        shapeless("rod_unload_breeding_dual_th232", "billet_th232", 2, "rod_dual_th232:1");
        shapeless("rod_unload_breeding_quad_th232", "billet_th232", 4, "rod_quad_th232:1");
        shapeless("rod_load_breeding_thf", "rod_thf", 1, "rod_empty:1", "billet_thorium_fuel:1");
        shapeless("rod_load_breeding_dual_thf", "rod_dual_thf", 1, "rod_dual_empty:1", "billet_thorium_fuel:2");
        shapeless("rod_load_breeding_quad_thf", "rod_quad_thf", 1, "rod_quad_empty:1", "billet_thorium_fuel:4");
        shapeless("rod_unload_breeding_thf", "billet_thorium_fuel", 1, "rod_thf:1");
        shapeless("rod_unload_breeding_dual_thf", "billet_thorium_fuel", 2, "rod_dual_thf:1");
        shapeless("rod_unload_breeding_quad_thf", "billet_thorium_fuel", 4, "rod_quad_thf:1");
        shapeless("rod_load_breeding_u235", "rod_u235", 1, "rod_empty:1", "billet_u235:1");
        shapeless("rod_load_breeding_dual_u235", "rod_dual_u235", 1, "rod_dual_empty:1", "billet_u235:2");
        shapeless("rod_load_breeding_quad_u235", "rod_quad_u235", 1, "rod_quad_empty:1", "billet_u235:4");
        shapeless("rod_unload_breeding_u235", "billet_u235", 1, "rod_u235:1");
        shapeless("rod_unload_breeding_dual_u235", "billet_u235", 2, "rod_dual_u235:1");
        shapeless("rod_unload_breeding_quad_u235", "billet_u235", 4, "rod_quad_u235:1");
        shapeless("rod_load_breeding_np237", "rod_np237", 1, "rod_empty:1", "billet_neptunium:1");
        shapeless("rod_load_breeding_dual_np237", "rod_dual_np237", 1, "rod_dual_empty:1", "billet_neptunium:2");
        shapeless("rod_load_breeding_quad_np237", "rod_quad_np237", 1, "rod_quad_empty:1", "billet_neptunium:4");
        shapeless("rod_unload_breeding_np237", "billet_neptunium", 1, "rod_np237:1");
        shapeless("rod_unload_breeding_dual_np237", "billet_neptunium", 2, "rod_dual_np237:1");
        shapeless("rod_unload_breeding_quad_np237", "billet_neptunium", 4, "rod_quad_np237:1");
        shapeless("rod_load_breeding_u238", "rod_u238", 1, "rod_empty:1", "billet_u238:1");
        shapeless("rod_load_breeding_dual_u238", "rod_dual_u238", 1, "rod_dual_empty:1", "billet_u238:2");
        shapeless("rod_load_breeding_quad_u238", "rod_quad_u238", 1, "rod_quad_empty:1", "billet_u238:4");
        shapeless("rod_unload_breeding_u238", "billet_u238", 1, "rod_u238:1");
        shapeless("rod_unload_breeding_dual_u238", "billet_u238", 2, "rod_dual_u238:1");
        shapeless("rod_unload_breeding_quad_u238", "billet_u238", 4, "rod_quad_u238:1");
        shapeless("rod_load_breeding_pu238", "rod_pu238", 1, "rod_empty:1", "billet_pu238:1");
        shapeless("rod_load_breeding_dual_pu238", "rod_dual_pu238", 1, "rod_dual_empty:1", "billet_pu238:2");
        shapeless("rod_load_breeding_quad_pu238", "rod_quad_pu238", 1, "rod_quad_empty:1", "billet_pu238:4");
        shapeless("rod_unload_breeding_pu238", "billet_pu238", 1, "rod_pu238:1");
        shapeless("rod_unload_breeding_dual_pu238", "billet_pu238", 2, "rod_dual_pu238:1");
        shapeless("rod_unload_breeding_quad_pu238", "billet_pu238", 4, "rod_quad_pu238:1");
        shapeless("rod_load_breeding_pu239", "rod_pu239", 1, "rod_empty:1", "billet_pu239:1");
        shapeless("rod_load_breeding_dual_pu239", "rod_dual_pu239", 1, "rod_dual_empty:1", "billet_pu239:2");
        shapeless("rod_load_breeding_quad_pu239", "rod_quad_pu239", 1, "rod_quad_empty:1", "billet_pu239:4");
        shapeless("rod_unload_breeding_pu239", "billet_pu239", 1, "rod_pu239:1");
        shapeless("rod_unload_breeding_dual_pu239", "billet_pu239", 2, "rod_dual_pu239:1");
        shapeless("rod_unload_breeding_quad_pu239", "billet_pu239", 4, "rod_quad_pu239:1");
        shapeless("rod_load_breeding_rgp", "rod_rgp", 1, "rod_empty:1", "billet_pu_mix:1");
        shapeless("rod_load_breeding_dual_rgp", "rod_dual_rgp", 1, "rod_dual_empty:1", "billet_pu_mix:2");
        shapeless("rod_load_breeding_quad_rgp", "rod_quad_rgp", 1, "rod_quad_empty:1", "billet_pu_mix:4");
        shapeless("rod_unload_breeding_rgp", "billet_pu_mix", 1, "rod_rgp:1");
        shapeless("rod_unload_breeding_dual_rgp", "billet_pu_mix", 2, "rod_dual_rgp:1");
        shapeless("rod_unload_breeding_quad_rgp", "billet_pu_mix", 4, "rod_quad_rgp:1");
        shapeless("rod_load_breeding_waste", "rod_waste", 1, "rod_empty:1", "billet_nuclear_waste:1");
        shapeless("rod_load_breeding_dual_waste", "rod_dual_waste", 1, "rod_dual_empty:1", "billet_nuclear_waste:2");
        shapeless("rod_load_breeding_quad_waste", "rod_quad_waste", 1, "rod_quad_empty:1", "billet_nuclear_waste:4");
        shapeless("rod_unload_breeding_waste", "billet_nuclear_waste", 1, "rod_waste:1");
        shapeless("rod_unload_breeding_dual_waste", "billet_nuclear_waste", 2, "rod_dual_waste:1");
        shapeless("rod_unload_breeding_quad_waste", "billet_nuclear_waste", 4, "rod_quad_waste:1");
        shapeless("rod_load_breeding_uranium", "rod_uranium", 1, "rod_empty:1", "billet_uranium:1");
        shapeless("rod_load_breeding_dual_uranium", "rod_dual_uranium", 1, "rod_dual_empty:1", "billet_uranium:2");
        shapeless("rod_load_breeding_quad_uranium", "rod_quad_uranium", 1, "rod_quad_empty:1", "billet_uranium:4");
        shapeless("rod_unload_breeding_uranium", "billet_uranium", 1, "rod_uranium:1");
        shapeless("rod_unload_breeding_dual_uranium", "billet_uranium", 2, "rod_dual_uranium:1");
        shapeless("rod_unload_breeding_quad_uranium", "billet_uranium", 4, "rod_quad_uranium:1");
        shapeless("rod_load_breeding_lithium", "rod_lithium", 1, "rod_empty:1", "lithium:1");
        shapeless("rod_load_breeding_dual_lithium", "rod_dual_lithium", 1, "rod_dual_empty:1", "lithium:2");
        shapeless("rod_load_breeding_quad_lithium", "rod_quad_lithium", 1, "rod_quad_empty:1", "lithium:4");
        shapeless("rod_unload_breeding_lithium", "lithium", 1, "rod_lithium:1");
        shapeless("rod_unload_breeding_dual_lithium", "lithium", 2, "rod_dual_lithium:1");
        shapeless("rod_unload_breeding_quad_lithium", "lithium", 4, "rod_quad_lithium:1");
        shapeless("rod_load_breeding_lead_single", "rod_lead", 1, "rod_empty:1", "nugget_lead:6");
        shapeless("rod_load_breeding_lead_dual", "rod_dual_lead", 1, "rod_dual_empty:1", "ingot_lead:1", "nugget_lead:3");
        shapeless("rod_load_breeding_lead_quad", "rod_quad_lead", 1, "rod_quad_empty:1", "ingot_lead:2", "nugget_lead:6");
        shapeless("rod_unload_breeding_lead_single", "nugget_lead", 6, "rod_lead:1");
        shapeless("rod_unload_breeding_lead_dual", "nugget_lead", 12, "rod_dual_lead:1");
        shapeless("rod_unload_breeding_lead_quad", "nugget_lead", 24, "rod_quad_lead:1");
        shapeless("rod_extract_tritium_single", "cell_tritium", 1, "rod_tritium:1", "cell_empty:1");
        shapeless("rod_extract_tritium_dual", "cell_tritium", 2, "rod_dual_tritium:1", "cell_empty:2");
        shapeless("rod_extract_tritium_quad", "cell_tritium", 4, "rod_quad_tritium:1", "cell_empty:4");
        shapeless("rod_load_rbmk_uzh", "rbmk_fuel_uzh", 1, "rbmk_fuel_empty:1", "billet_uzh:8");
        shapeless("rod_load_rbmk_ueu", "rbmk_fuel_ueu", 1, "rbmk_fuel_empty:1", "billet_uranium:8");
        shapeless("rod_load_rbmk_meu", "rbmk_fuel_meu", 1, "rbmk_fuel_empty:1", "billet_uranium_fuel:8");
        shapeless("rod_load_rbmk_heu233", "rbmk_fuel_heu233", 1, "rbmk_fuel_empty:1", "billet_u233:8");
        shapeless("rod_load_rbmk_heu235", "rbmk_fuel_heu235", 1, "rbmk_fuel_empty:1", "billet_u235:8");
        shapeless("rod_load_rbmk_thmeu", "rbmk_fuel_thmeu", 1, "rbmk_fuel_empty:1", "billet_thorium_fuel:8");
        shapeless("rod_load_rbmk_mox", "rbmk_fuel_mox", 1, "rbmk_fuel_empty:1", "billet_mox_fuel:8");
        shapeless("rod_load_rbmk_lep", "rbmk_fuel_lep", 1, "rbmk_fuel_empty:1", "billet_plutonium_fuel:8");
        shapeless("rod_load_rbmk_mep", "rbmk_fuel_mep", 1, "rbmk_fuel_empty:1", "billet_pu_mix:8");
        shapeless("rod_load_rbmk_hep239", "rbmk_fuel_hep239", 1, "rbmk_fuel_empty:1", "billet_pu239:8");
        shapeless("rod_load_rbmk_hep241", "rbmk_fuel_hep241", 1, "rbmk_fuel_empty:1", "billet_pu241:8");
        shapeless("rod_load_rbmk_lea", "rbmk_fuel_lea", 1, "rbmk_fuel_empty:1", "billet_americium_fuel:8");
        shapeless("rod_load_rbmk_mea", "rbmk_fuel_mea", 1, "rbmk_fuel_empty:1", "billet_am_mix:8");
        shapeless("rod_load_rbmk_hea241", "rbmk_fuel_hea241", 1, "rbmk_fuel_empty:1", "billet_am241:8");
        shapeless("rod_load_rbmk_hea242", "rbmk_fuel_hea242", 1, "rbmk_fuel_empty:1", "billet_am242:8");
        shapeless("rod_load_rbmk_men", "rbmk_fuel_men", 1, "rbmk_fuel_empty:1", "billet_neptunium_fuel:8");
        shapeless("rod_load_rbmk_hen", "rbmk_fuel_hen", 1, "rbmk_fuel_empty:1", "billet_neptunium:8");
        shapeless("rod_load_rbmk_po210be", "rbmk_fuel_po210be", 1, "rbmk_fuel_empty:1", "billet_po210be:8");
        shapeless("rod_load_rbmk_ra226be", "rbmk_fuel_ra226be", 1, "rbmk_fuel_empty:1", "billet_ra226be:8");
        shapeless("rod_load_rbmk_pu238be", "rbmk_fuel_pu238be", 1, "rbmk_fuel_empty:1", "billet_pu238be:8");
        shapeless("rod_load_rbmk_leaus", "rbmk_fuel_leaus", 1, "rbmk_fuel_empty:1", "billet_australium_lesser:8");
        shapeless("rod_load_rbmk_heaus", "rbmk_fuel_heaus", 1, "rbmk_fuel_empty:1", "billet_australium_greater:8");
        shapeless("rod_load_rbmk_les", "rbmk_fuel_les", 1, "rbmk_fuel_empty:1", "billet_les:8");
        shapeless("rod_load_rbmk_mes", "rbmk_fuel_mes", 1, "rbmk_fuel_empty:1", "billet_schrabidium_fuel:8");
        shapeless("rod_load_rbmk_hes", "rbmk_fuel_hes", 1, "rbmk_fuel_empty:1", "billet_hes:8");
        shapeless("rod_load_rbmk_balefire_gold", "rbmk_fuel_balefire_gold", 1, "rbmk_fuel_empty:1", "billet_balefire_gold:8");
        shapeless("rod_load_rbmk_flashlead", "rbmk_fuel_flashlead", 1, "rbmk_fuel_empty:1", "billet_flashlead:8");
        shapeless("rod_load_rbmk_zfb_bismuth", "rbmk_fuel_zfb_bismuth", 1, "rbmk_fuel_empty:1", "billet_zfb_bismuth:8");
        shapeless("rod_load_rbmk_zfb_pu241", "rbmk_fuel_zfb_pu241", 1, "rbmk_fuel_empty:1", "billet_zfb_pu241:8");
        shapeless("rod_load_rbmk_zfb_am_mix", "rbmk_fuel_zfb_am_mix", 1, "rbmk_fuel_empty:1", "billet_zfb_am_mix:8");
        shapeless("rod_load_rbmk_balefire", "rbmk_fuel_balefire", 1, "rbmk_fuel_empty:1", "egg_balefire_shard:8");
        shapeless("rbmk_fuel_drx", "rbmk_fuel_drx", 1, "rbmk_fuel_balefire:1", "particle_digamma:1");
        shaped("watz_pellet_schrabidium", "watz_pellet_schrabidium", 1, " I /IGI/ I ", "I=ingot_schrabidium", "G=ingot_graphite");
        shaped("watz_pellet_hes", "watz_pellet_hes", 1, " I /IGI/ I ", "I=ingot_hes", "G=ingot_graphite");
        shaped("watz_pellet_mes", "watz_pellet_mes", 1, " I /IGI/ I ", "I=ingot_schrabidium_fuel", "G=ingot_graphite");
        shaped("watz_pellet_les", "watz_pellet_les", 1, " I /IGI/ I ", "I=ingot_les", "G=ingot_graphite");
        shaped("watz_pellet_hen", "watz_pellet_hen", 1, " I /IGI/ I ", "I=ingot_neptunium", "G=ingot_graphite");
        shaped("watz_pellet_meu", "watz_pellet_meu", 1, " I /IGI/ I ", "I=ingot_uranium_fuel", "G=ingot_graphite");
        shaped("watz_pellet_mep", "watz_pellet_mep", 1, " I /IGI/ I ", "I=ingot_pu_mix", "G=ingot_graphite");
        shaped("watz_pellet_lead", "watz_pellet_lead", 1, " I /IGI/ I ", "I=ingot_lead", "G=ingot_graphite");
        shaped("watz_pellet_boron", "watz_pellet_boron", 1, " I /IGI/ I ", "I=ingot_boron", "G=ingot_graphite");
        shaped("watz_pellet_du", "watz_pellet_du", 1, " I /IGI/ I ", "I=ingot_u238", "G=ingot_graphite");
        shaped("pwr_fuel_meu", "pwr_fuel_meu", 1, "F/I/F", "F=billet_uranium_fuel", "I=plate_polymer");
        shaped("pwr_fuel_heu233", "pwr_fuel_heu233", 1, "F/I/F", "F=billet_u233", "I=plate_polymer");
        shaped("pwr_fuel_heu235", "pwr_fuel_heu235", 1, "F/I/F", "F=billet_u235", "I=plate_polymer");
        shaped("pwr_fuel_men", "pwr_fuel_men", 1, "F/I/F", "F=billet_neptunium_fuel", "I=plate_polymer");
        shaped("pwr_fuel_hen237", "pwr_fuel_hen237", 1, "F/I/F", "F=billet_neptunium", "I=plate_polymer");
        shaped("pwr_fuel_mox", "pwr_fuel_mox", 1, "F/I/F", "F=billet_mox_fuel", "I=plate_polymer");
        shaped("pwr_fuel_mep", "pwr_fuel_mep", 1, "F/I/F", "F=billet_pu_mix", "I=plate_polymer");
        shaped("pwr_fuel_hep239", "pwr_fuel_hep239", 1, "F/I/F", "F=billet_pu239", "I=plate_polymer");
        shaped("pwr_fuel_hep241", "pwr_fuel_hep241", 1, "F/I/F", "F=billet_pu241", "I=plate_polymer");
        shaped("pwr_fuel_mea", "pwr_fuel_mea", 1, "F/I/F", "F=billet_am_mix", "I=plate_polymer");
        shaped("pwr_fuel_hea242", "pwr_fuel_hea242", 1, "F/I/F", "F=billet_am242", "I=plate_polymer");
        shaped("pwr_fuel_hes326", "pwr_fuel_hes326", 1, "F/I/F", "F=billet_schrabidium", "I=plate_polymer");
        shaped("pwr_fuel_hes327", "pwr_fuel_hes327", 1, "F/I/F", "F=billet_solinium", "I=plate_polymer");
        shaped("pwr_fuel_bfb_am_mix", "pwr_fuel_bfb_am_mix", 1, "NFN/NIN/NBN", "N=nugget_plutonium_fuel", "F=billet_am_mix", "I=plate_polymer", "B=billet_bismuth");
        shaped("pwr_fuel_bfb_pu241", "pwr_fuel_bfb_pu241", 1, "NFN/NIN/NBN", "N=nugget_uranium_fuel", "F=billet_pu241", "I=plate_polymer", "B=billet_bismuth");
        shaped("icf_pellet_empty", "icf_pellet_empty", 1, "ZLZ/L L/ZLZ", "Z=wire_zirconium", "L=wire_lead");
    }

    private boolean executed = false;

    public RodRecipesTestRunner(ServerLevel level, String scenarioName) {
        super(level, scenarioName);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (executed) {
            return true;
        }
        tickCount++;
        // Ждём, пока сервер догрузит датапак и рецепты: тест не должен зависеть от порядка событий старта.
        if (tickCount < 20) {
            return false;
        }
        executed = true;
        finish(runAll(server));
        return true;
    }

    private boolean runAll(MinecraftServer server) {
        RecipeManager manager = server.getRecipeManager();
        Map<ResourceLocation, Recipe<?>> byId = new LinkedHashMap<>();
        for (Recipe<?> recipe : manager.getRecipes()) {
            byId.put(recipe.getId(), recipe);
        }

        int expected = SHAPED.size() + SHAPELESS.size();
        int missing = 0;
        int wrong = 0;
        int unregistered = 0;
        List<String> problems = new ArrayList<>();

        for (ShapelessSpec spec : SHAPELESS) {
            if (!itemExists(spec.output) || !inputsExist(spec.inputs)) {
                unregistered++;
                problems.add(spec.id + ":item_missing");
                continue;
            }
            if (!byId.containsKey(id(spec.id))) {
                missing++;
                problems.add(spec.id + ":recipe_missing");
                check("has_" + spec.id, false);
                continue;
            }
            check("has_" + spec.id, true);

            CraftingContainer grid = grid();
            int slot = 0;
            for (String input : spec.inputs) {
                String[] parts = input.split(":");
                int amount = Integer.parseInt(parts[1]);
                for (int i = 0; i < amount; i++) {
                    grid.setItem(slot++, stack(parts[0]));
                }
            }
            String actual = craft(grid);
            boolean ok = (spec.output + "x" + spec.count).equals(actual);
            if (!ok) {
                wrong++;
                problems.add(spec.id + ":expected=" + spec.output + "x" + spec.count + ",got=" + actual);
            }
            check("craft_" + spec.id, ok);
        }

        for (ShapedSpec spec : SHAPED) {
            if (!itemExists(spec.output) || !keysExist(spec)) {
                unregistered++;
                problems.add(spec.id + ":item_missing");
                continue;
            }
            if (!byId.containsKey(id(spec.id))) {
                missing++;
                problems.add(spec.id + ":recipe_missing");
                check("has_" + spec.id, false);
                continue;
            }
            check("has_" + spec.id, true);

            CraftingContainer grid = grid();
            String[] rows = spec.pattern.split("/");
            int width = rows[0].length();
            for (int y = 0; y < rows.length; y++) {
                for (int x = 0; x < width; x++) {
                    char key = rows[y].charAt(x);
                    if (key == ' ') {
                        continue;
                    }
                    String item = spec.keys.get(key);
                    if (item == null) {
                        continue;
                    }
                    grid.setItem(y * 3 + x, stack(item));
                }
            }
            String actual = craft(grid);
            boolean ok = (spec.output + "x" + spec.count).equals(actual);
            if (!ok) {
                wrong++;
                problems.add(spec.id + ":expected=" + spec.output + "x" + spec.count + ",got=" + actual);
            }
            check("craft_" + spec.id, ok);
        }

        metric("expected_recipes", expected);
        metric("missing_recipes", missing);
        metric("wrong_results", wrong);
        metric("unregistered_items", unregistered);
        if (!problems.isEmpty()) {
            metric("problems", String.join("; ", problems.subList(0, Math.min(8, problems.size()))));
        }

        boolean pass = true;
        for (CheckResult result : checks) {
            if (!result.pass) {
                pass = false;
                break;
            }
        }
        return pass;
    }

    private CraftingContainer grid() {
        return new TransientCraftingContainer(DUMMY_MENU, 3, 3);
    }

    /** Сетке крафта нужно меню-владелец: реальные слоты ей не требуются. */
    private static final AbstractContainerMenu DUMMY_MENU = new AbstractContainerMenu(null, 0) {
        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
            return ItemStack.EMPTY;
        }
    };

    private ItemStack stack(String path) {
        return new ItemStack(BuiltInRegistries.ITEM.get(id(path)));
    }

    private boolean itemExists(String path) {
        return BuiltInRegistries.ITEM.containsKey(id(path));
    }

    private boolean inputsExist(String[] inputs) {
        for (String input : inputs) {
            if (!itemExists(input.split(":")[0])) {
                return false;
            }
        }
        return true;
    }

    private boolean keysExist(ShapedSpec spec) {
        for (String item : spec.keys.values()) {
            if (!itemExists(item)) {
                return false;
            }
        }
        return true;
    }

    private static ResourceLocation id(String path) {
        return ResLocation.ResLocation(path);
    }

    /** Возвращает «предмет x количество» или null, если сетка ни с чем не совпала. */
    private String craft(CraftingContainer grid) {
        Optional<CraftingRecipe> found = level.getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, level);
        if (found.isEmpty()) {
            return null;
        }
        ItemStack result = found.get().getResultItem(level.registryAccess());
        return BuiltInRegistries.ITEM.getKey(result.getItem()).getPath() + "x" + result.getCount();
    }
}