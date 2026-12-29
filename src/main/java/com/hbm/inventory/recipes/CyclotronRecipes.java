package com.hbm.inventory.recipes;

import com.hbm.items.ModItems;
import com.hbm.util.ResLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import java.util.ArrayList;
import java.util.List;

/**
 * Все 42 рецепта циклотронa 1.7.10. OreDict dustX -> forge:dusts/x.
 * Для отсутствующего в OreDictManager dustPhosphorus выбран существующий красный фосфор
 * (единственный оригинальный порошок фосфора); белый фосфор — ingot_phosphorus.
 */
public final class CyclotronRecipes {
    private CyclotronRecipes() {}
    public record Result(ItemStack output, int antimatter) {}
    public record Entry(Item particle, Object input, Item output, int antimatter) {}
    private static final List<Entry> RECIPES = new ArrayList<>();
    static {
        add(ModItems.PART_LITHIUM.get(), "dustLithium", ModItems.POWDER_BERYLLIUM.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustBeryllium", ModItems.POWDER_BORON.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustBoron", ModItems.POWDER_COAL.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustNetherQuartz", ModItems.POWDER_RED_PHOSPHORUS.get(), 50);
        add(ModItems.PART_LITHIUM.get(), ModItems.POWDER_RED_PHOSPHORUS.get(), ModItems.SULFUR.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustIron", ModItems.POWDER_COBALT.get(), 50);
        add(ModItems.PART_LITHIUM.get(), ModItems.POWDER_STRONTIUM.get(), ModItems.POWDER_ZIRCONIUM.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustGold", ModItems.INGOT_MERCURY.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustPolonium", ModItems.POWDER_ASTATINE.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustLanthanium", ModItems.POWDER_CERIUM.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustActinium", ModItems.POWDER_THORIUM.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustUranium", ModItems.POWDER_NEPTUNIUM.get(), 50);
        add(ModItems.PART_LITHIUM.get(), "dustNeptunium237", ModItems.POWDER_PLUTONIUM.get(), 50);
        add(ModItems.PART_BERYLLIUM.get(), "dustLithium", ModItems.POWDER_BORON.get(), 25);
        add(ModItems.PART_BERYLLIUM.get(), "dustNetherQuartz", ModItems.SULFUR.get(), 25);
        add(ModItems.PART_BERYLLIUM.get(), "dustTitanium", ModItems.POWDER_IRON.get(), 25);
        add(ModItems.PART_BERYLLIUM.get(), "dustCobalt", ModItems.POWDER_COPPER.get(), 25);
        add(ModItems.PART_BERYLLIUM.get(), ModItems.POWDER_STRONTIUM.get(), ModItems.POWDER_NIOBIUM.get(), 25);
        add(ModItems.PART_BERYLLIUM.get(), ModItems.POWDER_CERIUM.get(), ModItems.POWDER_NEODYMIUM.get(), 25);
        add(ModItems.PART_BERYLLIUM.get(), "dustThorium", ModItems.POWDER_URANIUM.get(), 25);
        add(ModItems.PART_CARBON.get(), "dustBoron", ModItems.POWDER_ALUMINIUM.get(), 10);
        add(ModItems.PART_CARBON.get(), "dustSulfur", ModItems.POWDER_TITANIUM.get(), 10);
        add(ModItems.PART_CARBON.get(), "dustTitanium", ModItems.POWDER_COBALT.get(), 10);
        add(ModItems.PART_CARBON.get(), ModItems.POWDER_CAESIUM.get(), ModItems.POWDER_LANTHANIUM.get(), 10);
        add(ModItems.PART_CARBON.get(), ModItems.POWDER_NEODYMIUM.get(), ModItems.POWDER_GOLD.get(), 10);
        add(ModItems.PART_CARBON.get(), ModItems.INGOT_MERCURY.get(), ModItems.POWDER_POLONIUM.get(), 10);
        add(ModItems.PART_CARBON.get(), "dustLead", ModItems.POWDER_RA226.get(), 10);
        add(ModItems.PART_CARBON.get(), ModItems.POWDER_ASTATINE.get(), ModItems.POWDER_ACTINIUM.get(), 10);
        add(ModItems.PART_COPPER.get(), "dustBeryllium", ModItems.POWDER_QUARTZ.get(), 15);
        add(ModItems.PART_COPPER.get(), "dustCoal", ModItems.POWDER_BROMINE.get(), 15);
        add(ModItems.PART_COPPER.get(), "dustTitanium", ModItems.POWDER_STRONTIUM.get(), 15);
        add(ModItems.PART_COPPER.get(), "dustIron", ModItems.POWDER_NIOBIUM.get(), 15);
        add(ModItems.PART_COPPER.get(), ModItems.POWDER_BROMINE.get(), ModItems.POWDER_IODINE.get(), 15);
        add(ModItems.PART_COPPER.get(), ModItems.POWDER_STRONTIUM.get(), ModItems.POWDER_NEODYMIUM.get(), 15);
        add(ModItems.PART_COPPER.get(), ModItems.POWDER_NIOBIUM.get(), ModItems.POWDER_CAESIUM.get(), 15);
        add(ModItems.PART_COPPER.get(), ModItems.POWDER_IODINE.get(), ModItems.POWDER_POLONIUM.get(), 15);
        add(ModItems.PART_COPPER.get(), ModItems.POWDER_CAESIUM.get(), ModItems.POWDER_ACTINIUM.get(), 15);
        add(ModItems.PART_COPPER.get(), "dustGold", ModItems.POWDER_URANIUM.get(), 15);
        add(ModItems.PART_PLUTONIUM.get(), ModItems.POWDER_RED_PHOSPHORUS.get(), ModItems.POWDER_TENNESSINE.get(), 100);
        add(ModItems.PART_PLUTONIUM.get(), "dustPlutonium", ModItems.POWDER_TENNESSINE.get(), 100);
        add(ModItems.PART_PLUTONIUM.get(), ModItems.POWDER_TENNESSINE.get(), ModItems.POWDER_AUSTRALIUM.get(), 100);
        add(ModItems.PART_PLUTONIUM.get(), ModItems.PELLET_CHARGED.get(), ModItems.NUGGET_SCHRABIDIUM.get(), 1000);
    }
    private static void add(Item particle, Item input, Item output, int antimatter) {
        RECIPES.add(new Entry(particle, input, output, antimatter));
    }
    private static void add(Item particle, String oreName, Item output, int antimatter) {
        if (!oreName.startsWith("dust")) return;
        String suffix = oreName.substring(4).replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT);
        RECIPES.add(new Entry(particle,
                TagKey.create(Registries.ITEM, ResLocation.ResLocation("forge", "dusts/" + suffix)),
                output, antimatter));
    }
    public static Result getOutput(ItemStack input, ItemStack particle) {
        if (input.isEmpty() || particle.isEmpty()) return null;
        for (Entry recipe : RECIPES) {
            if (!particle.is(recipe.particle)) continue;
            boolean matches = recipe.input instanceof Item item ? input.is(item)
                    : input.is((TagKey<Item>) recipe.input);
            if (matches) return new Result(new ItemStack(recipe.output), recipe.antimatter);
        }
        return null;
    }
    public static List<Entry> getAllRecipes() { return List.copyOf(RECIPES); }
}
