package com.hbm.inventory.recipes;

import com.hbm.items.ModItems;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.machine.ItemSilexMaterial;
import com.hbm.items.machine.SilexMaterials;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.util.HBMEnums;
import com.hbm.util.ResLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ItemLike;
import java.util.*;

/** Рецепты SILEX из оригинала d4708ef9; параметры и веса не меняются. */
public final class SILEXRecipes {
    private static final List<Recipe> RECIPES = new ArrayList<>();
    private static final Map<FluidTypeHBM, Recipe> FLUID_RECIPES = new LinkedHashMap<>();
    private static final Map<Item, Item> ALIASES = new HashMap<>();
    private static final Map<Item, Item> TINY_WASTE = new HashMap<>();
    private static final Map<TagKey<Item>, Item> TAG_ALIASES = new LinkedHashMap<>();
    private static boolean initialized;
    private SILEXRecipes() {}

    private static synchronized void ensureInitialized() {
        if (initialized) return;
        add(stack(ModItems.INGOT_URANIUM.get()), new Builder(900, 100, EnumWavelengths.VISIBLE)
                .out(stack(ModItems.NUGGET_U235.get()), 1)
                .out(stack(ModItems.NUGGET_U238.get()), 11)
                );
        add(stack(ModItems.INGOT_PU_MIX.get()), new Builder(900, 100, 2)
                .out(stack(ModItems.NUGGET_PU239.get()), 6)
                .out(stack(ModItems.NUGGET_PU240.get()), 3)
                );
        add(stack(ModItems.INGOT_AM_MIX.get()), new Builder(900, 100, 2)
                .out(stack(ModItems.NUGGET_AM241.get()), 3)
                .out(stack(ModItems.NUGGET_AM242.get()), 6)
                );
        add(stack(ModItems.INGOT_PLUTONIUM.get()), new Builder(900, 100, 2)
                .out(stack(ModItems.NUGGET_PU238.get()), 3)
                .out(stack(ModItems.NUGGET_PU239.get()), 4)
                .out(stack(ModItems.NUGGET_PU240.get()), 2)
                );
        add(stack(ModItems.INGOT_SCHRARANIUM.get()), new Builder(900, 100, 2)
                .out(stack(ModItems.NUGGET_SCHRABIDIUM.get()), 4)
                .out(stack(ModItems.NUGGET_URANIUM.get()), 3)
                .out(stack(ModItems.NUGGET_NEPTUNIUM.get()), 2)
                );
        add(stack(ModItems.INGOT_AUSTRALIUM.get()), new Builder(900, 100, 2)
                .out(stack(ModItems.NUGGET_AUSTRALIUM_LESSER.get()), 5)
                .out(stack(ModItems.NUGGET_AUSTRALIUM_GREATER.get()), 1)
                );
        add(stack(ModItems.CRYSTAL_SCHRARANIUM.get()), new Builder(900, 100, 3)
                .out(stack(ModItems.NUGGET_SCHRABIDIUM.get()), 5)
                .out(stack(ModItems.NUGGET_URANIUM.get()), 2)
                .out(stack(ModItems.NUGGET_NEPTUNIUM.get()), 2)
                );
        add(stack(ModItems.ORE_TIKITE.get()), new Builder(900, 100, EnumWavelengths.UV)
                .out(stack(ModItems.POWDER_PLUTONIUM.get()), 2)
                .out(stack(ModItems.POWDER_COBALT.get()), 3)
                .out(stack(ModItems.POWDER_NIOBIUM.get()), 3)
                .out(stack(ModItems.POWDER_NITAN_MIX.get()), 2)
                );
        add(stack(ModItems.CRYSTAL_TRIXITE.get()), new Builder(1200, 100, EnumWavelengths.UV)
                .out(stack(ModItems.POWDER_PLUTONIUM.get()), 2)
                .out(stack(ModItems.POWDER_COBALT.get()), 3)
                .out(stack(ModItems.POWDER_NIOBIUM.get()), 3)
                .out(stack(ModItems.POWDER_NITAN_MIX.get()), 1)
                .out(stack(ModItems.POWDER_SPARK_MIX.get()), 1)
                );
        add(stack(Items.LAPIS_LAZULI), new Builder(100, 100 ,1)
                .out(stack(ModItems.SULFUR.get()), 4)
                .out(stack(ModItems.POWDER_ALUMINIUM.get()), 3)
                .out(stack(ModItems.POWDER_COBALT.get()), 3)
                );
        add(fluidMaterial(Fluids.DEATH.get()), new Builder(1000, 1000, 4)
                .out(stack(ModItems.POWDER_IMPURE_OSMIRIDIUM.get()), 1)
                );
        add(fluidMaterial(Fluids.VITRIOL.get()), new Builder(1000, 300, EnumWavelengths.IR)
                .out(stack(ModItems.POWDER_BROMINE.get()), 5)
                .out(stack(ModItems.POWDER_IODINE.get()), 5)
                .out(stack(ModItems.POWDER_IRON.get()), 5)
                .out(stack(ModItems.SULFUR.get()), 15)
                );
        add(fluidMaterial(Fluids.REDMUD.get()), new Builder(300, 50, EnumWavelengths.VISIBLE)
            .out(stack(ModItems.POWDER_ALUMINIUM.get()), 10)
            .out(stack(ModItems.POWDER_NEODYMIUM_TINY.get(), 3), 5)
            .out(stack(ModItems.POWDER_BORON_TINY.get(), 3), 5)
            .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 5)
            .out(stack(ModItems.POWDER_IRON.get()), 20)
            .out(stack(ModItems.POWDER_TITANIUM.get()), 15)
            .out(stack(ModItems.POWDER_SODIUM.get()), 10)
        );
        for(int i = 0; i < 5; i++) {
            add(stack(ModItems.RBMK_PELLET_UEU.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_URANIUM.get()), 86 - i * 11)
                    .out(i < 2 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 10 + i * 3)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 2 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 2 + 5 * i) );
            add(stack(ModItems.RBMK_PELLET_UEU.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_URANIUM.get()), 86 - i * 11)
                    .out(i < 2 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 10 + i * 3)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 2 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 1 + 5 * i) );
            add(stack(ModItems.RBMK_PELLET_MEU.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_URANIUM_FUEL.get()), 84 - i * 16)
                    .out(i < 1 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 4)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 4 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 6 + 7 * i) );
            add(stack(ModItems.RBMK_PELLET_MEU.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_URANIUM_FUEL.get()), 83 - i * 16)
                    .out(i < 1 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 4)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 4 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 6 + 7 * i) );
            add(stack(ModItems.RBMK_PELLET_HEU233.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_U233.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM233.ordinal()), 4 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM233.ordinal()), 6 + 12 * i) );
            add(stack(ModItems.RBMK_PELLET_HEU233.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_U233.get()), 89 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM233.ordinal()), 4 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM233.ordinal()), 6 + 12 * i) );
            add(stack(ModItems.RBMK_PELLET_HEU235.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_U235.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 4 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 6 + 12 * i) );
            add(stack(ModItems.RBMK_PELLET_HEU235.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_U235.get()), 89 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 4 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 6 + 12 * i) );
            add(stack(ModItems.RBMK_PELLET_UZH.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 75)
                    .out(stack(ModItems.NUGGET_URANIUM_FUEL.get()), 20 - i * 4)
                    .out(stack(ModItems.NUGGET_PU_MIX.get()), 3 + i * 3)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 1 + i * 1)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 1 + i * 1) );
            add(stack(ModItems.RBMK_PELLET_UZH.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 75)
                    .out(stack(ModItems.NUGGET_URANIUM_FUEL.get()), 19 - i * 4)
                    .out(stack(ModItems.NUGGET_PU_MIX.get()), 3 + i * 3)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 1 + i * 1)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 1 + i * 1) );
            add(stack(ModItems.RBMK_PELLET_THMEU.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_THORIUM_FUEL.get()), 84 - i * 20)
                    .out(stack(ModItems.NUGGET_U233.get()), 6 + i * 4)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.THORIUM.ordinal()), 10 + 16 * i) );
            add(stack(ModItems.RBMK_PELLET_THMEU.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_THORIUM_FUEL.get()), 83 - i * 20)
                    .out(stack(ModItems.NUGGET_U233.get()), 6 + i * 4)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.THORIUM.ordinal()), 10 + 16 * i) );
            add(stack(ModItems.RBMK_PELLET_LEP.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_PLUTONIUM_FUEL.get()), 84 - i * 14)
                    .out(i < 1 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 2)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 7 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM240.ordinal()), 3 + 4 * i) );
            add(stack(ModItems.RBMK_PELLET_LEP.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_PLUTONIUM_FUEL.get()), 83 - i * 14)
                    .out(i < 1 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 2)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 7 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM240.ordinal()), 3 + 4 * i) );
            add(stack(ModItems.RBMK_PELLET_MEP.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_PU_MIX.get()), 85 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 10 + 10 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM240.ordinal()), 5 + 5 * i) );
            add(stack(ModItems.RBMK_PELLET_MEP.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_PU_MIX.get()), 84 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 10 + 10 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM240.ordinal()), 5 + 5 * i) );
            add(stack(ModItems.RBMK_PELLET_HEP239.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_PU239.get()), 85 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 15 + 20 * i) );
            add(stack(ModItems.RBMK_PELLET_HEP239.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_PU239.get()), 84 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 15 + 20 * i) );
            add(stack(ModItems.RBMK_PELLET_HEP241.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_PU241.get()), 85 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM241.ordinal()), 15 + 20 * i) );
            add(stack(ModItems.RBMK_PELLET_HEP241.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_PU241.get()), 84 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM241.ordinal()), 15 + 20 * i) );
            add(stack(ModItems.RBMK_PELLET_MEN.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_NEPTUNIUM_FUEL.get()), 84 - i * 14)
                    .out(i < 1 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 2)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 4 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 6 + 7 * i) );
            add(stack(ModItems.RBMK_PELLET_MEN.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_NEPTUNIUM_FUEL.get()), 83 - i * 14)
                    .out(i < 1 ? stack(ModItems.NUGGET_PU239.get()) : stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 2)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 4 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 6 + 7 * i) );
            add(stack(ModItems.RBMK_PELLET_HEN.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_NEPTUNIUM.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 4 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 6 + 12 * i) );
            add(stack(ModItems.RBMK_PELLET_HEN.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_NEPTUNIUM.get()), 89 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 4 + 8 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 6 + 12 * i) );
            add(stack(ModItems.RBMK_PELLET_MOX.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_MOX_FUEL.get()), 84 - i * 20)
                    .out(stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 4)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 2 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 3 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 5 + 8 * i) );
            add(stack(ModItems.RBMK_PELLET_MOX.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_MOX_FUEL.get()), 83 - i * 20)
                    .out(stack(ModItems.NUGGET_PU_MIX.get()), 6 + i * 4)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), 2 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), 3 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), 5 + 8 * i) );
            add(stack(ModItems.RBMK_PELLET_LEAUS.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_AUSTRALIUM_LESSER.get()), 90 - i * 20)
                    .out(stack(ModItems.NUGGET_LEAD.get()), 6 + 12 * i)
                    .out(stack(ModItems.NUGGET_PB209.get()), 4 + 8 * i) );
            add(stack(ModItems.RBMK_PELLET_LEAUS.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_AUSTRALIUM_LESSER.get()), 89 - i * 20)
                    .out(stack(ModItems.NUGGET_LEAD.get()), 6 + 12 * i)
                    .out(stack(ModItems.NUGGET_PB209.get()), 4 + 8 * i) );
            add(stack(ModItems.RBMK_PELLET_HEAUS.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_AUSTRALIUM_GREATER.get()), 90 - i * 20)
                    .out(stack(ModItems.NUGGET_AU198.get()), 5 + 10 * i)
                    .out(stack(Items.GOLD_NUGGET), 3 + 6 * i)
                    .out(stack(ModItems.NUGGET_PB209.get()), 2 + 4 * i) );
            add(stack(ModItems.RBMK_PELLET_HEAUS.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_AUSTRALIUM_GREATER.get()), 89 - i * 20)
                    .out(stack(ModItems.NUGGET_AU198.get()), 5 + 10 * i)
                    .out(stack(Items.GOLD_NUGGET), 3 + 6 * i)
                    .out(stack(ModItems.NUGGET_PB209.get()), 2 + 4 * i) );
            add(stack(ModItems.RBMK_PELLET_LES.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_LES.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 2 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 2 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), 1 + 2 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), 1 + 2 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 4 + 8 * i) );
            add(stack(ModItems.RBMK_PELLET_LES.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_LES.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 2 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 2 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), 1 + 2 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), 1 + 2 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 4 + 8 * i) );
            add(stack(ModItems.RBMK_PELLET_MES.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_SCHRABIDIUM_FUEL.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 1 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 2 + 4 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), 1 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), 2 + 4 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 4 + 6 * i) );
            add(stack(ModItems.RBMK_PELLET_MES.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_SCHRABIDIUM_FUEL.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 1 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 2 + 4 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), 1 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), 2 + 4 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 4 + 6 * i) );
            add(stack(ModItems.RBMK_PELLET_HES.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_HES.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 1 + 2 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 1 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), 2 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), 4 + 6 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 2 + 4 * i) );
            add(stack(ModItems.RBMK_PELLET_HES.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_HES.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), 1 + 2 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), 1 + 3 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), 2 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), 4 + 6 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 2 + 4 * i) );
            add(stack(ModItems.RBMK_PELLET_BALEFIRE.get(), 1, i), new Builder(400, 100, 3)
                    .out(stack(ModItems.POWDER_BALEFIRE.get()), 90 - i * 20)
                    .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 10 + 20 * i) );
            add(stack(ModItems.RBMK_PELLET_BALEFIRE_GOLD.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_AU198.get()), 90 - 20 * i)
                    .out(stack(ModItems.POWDER_BALEFIRE.get()), 10 + 20 * i) );
            add(stack(ModItems.RBMK_PELLET_FLASHLEAD.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_AU198.get()), 44 - 10 * i)
                    .out(stack(ModItems.NUGGET_PB209.get()), 44 - 10 * i)
                    .out(stack(ModItems.NUGGET_BISMUTH.get()), 1 + 6 * i)
                    .out(stack(ModItems.NUGGET_MERCURY.get()), 1 + 6 * i)
                    .out(stack(ModItems.NUGGET_GH336.get()), 10 + 8 * i) );
            add(stack(ModItems.RBMK_PELLET_PO210BE.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_POLONIUM.get()), 45 - 10 * i)
                    .out(stack(ModItems.NUGGET_BERYLLIUM.get()), 45 - 10 * i)
                    .out(stack(ModItems.NUGGET_LEAD.get()), 5 + 10 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 5 + 10 * i) );
            add(stack(ModItems.RBMK_PELLET_PU238BE.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_PU238.get()), 45 - 10 * i)
                    .out(stack(ModItems.NUGGET_BERYLLIUM.get()), 45 - 10 * i)
                    .out(stack(ModItems.NUGGET_LEAD.get()), 3 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 2 + 5 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 5 + 10 * i) );
            add(stack(ModItems.RBMK_PELLET_PU238BE.get(), 1, i + 5), new Builder(600, 100, 1)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 1)
                    .out(stack(ModItems.NUGGET_PU238.get()), 44 - 10 * i)
                    .out(stack(ModItems.NUGGET_BERYLLIUM.get()), 45 - 10 * i)
                    .out(stack(ModItems.NUGGET_LEAD.get()), 3 + 5 * i)
                    .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 2 + 5 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 5 + 10 * i) );
            add(stack(ModItems.RBMK_PELLET_RA226BE.get(), 1, i), new Builder(600, 100, 1)
                    .out(stack(ModItems.NUGGET_RA226.get()), 45 - 10 * i)
                    .out(stack(ModItems.NUGGET_BERYLLIUM.get()), 45 - 10 * i)
                    .out(stack(ModItems.NUGGET_LEAD.get()), 3 + 5 * i)
                    .out(stack(ModItems.NUGGET_POLONIUM.get()), 2 + 5 * i)
                    .out(stack(ModItems.POWDER_COAL_TINY.get()), 5 + 10 * i) );
            add(stack(ModItems.RBMK_PELLET_DRX.get(), 1, i), new Builder(600, 100, 4)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1) );
            add(stack(ModItems.RBMK_PELLET_DRX.get(), 1, i + 5), new Builder(600, 100, 4)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1)
                    .out(stack(ModItems.UNDEFINED.get()), 1) );
            add(stack(ModItems.RBMK_PELLET_ZFB_BISMUTH.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_URANIUM.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_PU241.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_BISMUTH.get()), 50 + i * 20)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 150) );
            add(stack(ModItems.RBMK_PELLET_ZFB_BISMUTH.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 3)
                    .out(stack(ModItems.NUGGET_URANIUM.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_PU241.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_BISMUTH.get()), 50 + i * 20)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 147) );
            add(stack(ModItems.RBMK_PELLET_ZFB_PU241.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_U235.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_PU240.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_PU241.get()), 50 + i * 20)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 150) );
            add(stack(ModItems.RBMK_PELLET_ZFB_PU241.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 3)
                    .out(stack(ModItems.NUGGET_U235.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_PU240.get()), 50 - i * 10)
                    .out(stack(ModItems.NUGGET_PU241.get()), 50 + i * 20)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 147) );
            add(stack(ModItems.RBMK_PELLET_ZFB_AM_MIX.get(), 1, i), new Builder(600, 100, 2)
                    .out(stack(ModItems.NUGGET_PU241.get()), 100 - i * 20)
                    .out(stack(ModItems.NUGGET_AM_MIX.get()), 50 + i * 20)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 150) );
            add(stack(ModItems.RBMK_PELLET_ZFB_AM_MIX.get(), 1, i + 5), new Builder(600, 100, 2)
                    .out(stack(ModItems.POWDER_XE135_TINY.get()), 3)
                    .out(stack(ModItems.NUGGET_PU241.get()), 100 - i * 20)
                    .out(stack(ModItems.NUGGET_AM_MIX.get()), 50 + i * 20)
                    .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 147) );
        }
        add(stack(ModItems.NUCLEAR_WASTE_LONG.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_NEPTUNIUM.get()), 20)
                .out(stack(ModItems.NUGGET_PU239.get()), 45)
                .out(stack(ModItems.NUGGET_PU240.get()), 20)
                .out(stack(ModItems.NUGGET_TECHNETIUM.get()), 15)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get(), 1, SilexMaterials.LongWaste.URANIUM235.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_LEAD.get()), 65)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 20)
                .out(stack(ModItems.DUST_TINY.get()), 15)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_PU238.get()), 12)
                .out(stack(ModItems.POWDER_SR90_TINY.get()), 10)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 10)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 12)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 56)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(), 1, SilexMaterials.ShortWaste.URANIUM235.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 10)
                .out(stack(ModItems.DUST_TINY.get()), 32)
                .out(stack(ModItems.NUGGET_LEAD.get()), 22)
                .out(stack(ModItems.NUGGET_U238.get()), 5)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 15)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 16)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG.get(), 1, SilexMaterials.LongWaste.URANIUM233.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_U235.get()), 15)
                .out(stack(ModItems.NUGGET_NEPTUNIUM.get()), 25)
                .out(stack(ModItems.NUGGET_PU239.get()), 45)
                .out(stack(ModItems.NUGGET_TECHNETIUM.get()), 15)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get(), 1, SilexMaterials.LongWaste.URANIUM233.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_LEAD.get()), 60)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 25)
                .out(stack(ModItems.DUST_TINY.get()), 15)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 1, SilexMaterials.ShortWaste.URANIUM233.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_PU238.get()), 4)
                .out(stack(ModItems.POWDER_SR90_TINY.get()), 12)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 10)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 14)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 60)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(), 1, SilexMaterials.ShortWaste.URANIUM233.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 12)
                .out(stack(ModItems.DUST_TINY.get()), 34)
                .out(stack(ModItems.NUGGET_LEAD.get()), 13)
                .out(stack(ModItems.NUGGET_U238.get()), 2)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 10)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 29)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_PU240.get()), 10)
                .out(stack(ModItems.NUGGET_PU241.get()), 25)
                .out(stack(ModItems.POWDER_SR90_TINY.get()), 2)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 5)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 6)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 52)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM239.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 2)
                .out(stack(ModItems.DUST_TINY.get()), 16)
                .out(stack(ModItems.NUGGET_LEAD.get()), 40)
                .out(stack(ModItems.NUGGET_U238.get()), 3)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 39)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM240.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_PU241.get()), 15)
                .out(stack(ModItems.NUGGET_NEPTUNIUM.get()), 5)
                .out(stack(ModItems.POWDER_SR90_TINY.get()), 2)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 5)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 7)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 66)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM240.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 2)
                .out(stack(ModItems.DUST_TINY.get()), 22)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 20)
                .out(stack(ModItems.NUGGET_LEAD.get()), 17)
                .out(stack(ModItems.NUGGET_U238.get()), 3)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 36)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM241.ordinal()), new Builder(900, 100, 2)
                .out(stack(ModItems.NUGGET_AM241.get()), 25)
                .out(stack(ModItems.NUGGET_AM242.get()), 35)
                .out(stack(ModItems.NUGGET_TECHNETIUM.get()), 5)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 3)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 7)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 25)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(), 1, SilexMaterials.ShortWaste.PLUTONIUM241.ordinal()), new Builder(900, 100, 2)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 60)
                .out(stack(ModItems.DUST_TINY.get()), 20)
                .out(stack(ModItems.NUGGET_LEAD.get()), 15)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 5)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG.get(), 1, SilexMaterials.LongWaste.THORIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_U233.get()), 40)
                .out(stack(ModItems.NUGGET_U235.get()), 35)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 25)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get(), 1, SilexMaterials.LongWaste.THORIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_LEAD.get()), 35)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 40)
                .out(stack(ModItems.DUST_TINY.get()), 15)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 10)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_U238.get()), 15)
                .out(stack(ModItems.NUGGET_PU239.get()), 40)
                .out(stack(ModItems.NUGGET_PU240.get()), 15)
                .out(stack(ModItems.NUGGET_TECHNETIUM.get()), 15)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 15)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get(), 1, SilexMaterials.LongWaste.NEPTUNIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_U238.get()), 16)
                .out(stack(ModItems.NUGGET_LEAD.get()), 55)
                .out(stack(ModItems.DUST_TINY.get()), 20)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 9)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_PU238.get()), 40)
                .out(stack(ModItems.POWDER_SR90_TINY.get()), 7)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 5)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 8)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 40)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(), 1, SilexMaterials.ShortWaste.NEPTUNIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_ZIRCONIUM.get()), 7)
                .out(stack(ModItems.DUST_TINY.get()), 29)
                .out(stack(ModItems.NUGGET_U238.get()), 2)
                .out(stack(ModItems.NUGGET_LEAD.get()), 45)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 17)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_SOLINIUM.get()), 25)
                .out(stack(ModItems.NUGGET_EUPHEMIUM.get()), 18)
                .out(stack(ModItems.NUGGET_GH336.get()), 16)
                .out(stack(ModItems.NUGGET_TANTALIUM.get()), 8)
                .out(stack(ModItems.POWDER_NEODYMIUM_TINY.get()), 8)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 25)
                );
        add(stack(ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get(), 1, SilexMaterials.LongWaste.SCHRABIDIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_SOLINIUM.get()), 20)
                .out(stack(ModItems.NUGGET_EUPHEMIUM.get()), 18)
                .out(stack(ModItems.NUGGET_GH336.get()), 15)
                .out(stack(ModItems.NUGGET_TANTALIUM.get()), 8)
                .out(stack(ModItems.POWDER_NEODYMIUM_TINY.get()), 8)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 31)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_PB209.get()), 7)
                .out(stack(ModItems.NUGGET_AU198.get()), 7)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 5)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 5)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 76)
                );
        add(stack(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get(), 1, SilexMaterials.ShortWaste.SCHRABIDIUM.ordinal()), new Builder(900, 100, 1)
                .out(stack(ModItems.NUGGET_BISMUTH.get()), 7)
                .out(stack(ModItems.NUGGET_MERCURY.get()), 12)
                .out(stack(ModItems.POWDER_CERIUM_TINY.get()), 14)
                .out(stack(ModItems.POWDER_LANTHANIUM_TINY.get()), 15)
                .out(stack(ModItems.DUST_TINY.get()), 20)
                .out(stack(ModItems.NUCLEAR_WASTE_TINY.get()), 32)
                );
        add(stack(ModItems.FALLOUT.get(), 1), new Builder(900, 100, 2)
                .out(stack(ModItems.DUST_TINY.get()), 90)
                .out(stack(ModItems.NUGGET_CO60.get()), 2)
                .out(stack(ModItems.POWDER_SR90_TINY.get()), 3)
                .out(stack(ModItems.POWDER_I131_TINY.get()), 1)
                .out(stack(ModItems.POWDER_CS137_TINY.get()), 3)
                .out(stack(ModItems.NUGGET_AU198.get()), 1)
                );
        add(stack(Blocks.GRAVEL, 1), new Builder(1000, 250, EnumWavelengths.VISIBLE)
                .out(stack(Items.FLINT), 80)
                .out(stack(ModItems.POWDER_BORON.get()), 5)
                .out(stack(ModItems.POWDER_LITHIUM.get()), 10)
                .out(stack(ModItems.FLUORITE.get()), 5)
                );
        add(fluidMaterial(Fluids.FULLERENE.get()),
                new Builder(1_000, 1_000, EnumWavelengths.VISIBLE).out(ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), HBMEnums.EnumAshType.FULLERENE), 1));
        ALIASES.put(ModItems.POWDER_AUSTRALIUM.get(), ModItems.INGOT_AUSTRALIUM.get());
        ALIASES.put(ModItems.POWDER_LAPIS.get(), Items.LAPIS_LAZULI);
        tagAlias("ingots/uranium", ModItems.INGOT_URANIUM.get());
        tagAlias("dusts/uranium", ModItems.INGOT_URANIUM.get());
        tagAlias("ingots/plutonium", ModItems.INGOT_PLUTONIUM.get());
        tagAlias("dusts/plutonium", ModItems.INGOT_PLUTONIUM.get());
        ALIASES.put(ModItems.POWDER_URANIUM.get(), ModItems.INGOT_URANIUM.get());
        ALIASES.put(ModItems.POWDER_PLUTONIUM.get(), ModItems.INGOT_PLUTONIUM.get());
        FLUID_RECIPES.put(Fluids.UF6.get(), direct(stack(ModItems.INGOT_URANIUM.get())));
        FLUID_RECIPES.put(Fluids.PUF6.get(), direct(stack(ModItems.INGOT_PLUTONIUM.get())));
        TINY_WASTE.put(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), ModItems.NUCLEAR_WASTE_LONG.get());
        TINY_WASTE.put(ModItems.NUCLEAR_WASTE_LONG_DEPLETED_TINY.get(), ModItems.NUCLEAR_WASTE_LONG_DEPLETED.get());
        TINY_WASTE.put(ModItems.NUCLEAR_WASTE_SHORT_TINY.get(), ModItems.NUCLEAR_WASTE_SHORT.get());
        TINY_WASTE.put(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED_TINY.get(), ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get());
        initialized = true;
    }

    private static void tagAlias(String path, Item material) {
        TAG_ALIASES.put(TagKey.create(Registries.ITEM, ResLocation.ResLocation("forge", path)), material);
    }

    private static ItemStack stack(ItemLike item) { return new ItemStack(item); }
    private static ItemStack stack(ItemLike item, int count) { return new ItemStack(item, count); }
    private static ItemStack stack(ItemLike item, int count, int variant) {
        return ItemSilexMaterial.stack(item.asItem(), count, variant);
    }

    private static ItemStack fluidMaterial(FluidTypeHBM type) {
        ItemStack stack = new ItemStack(ModItems.FLUID_ICON.get());
        stack.getOrCreateTag().putString("silexFluid", type.getName().toLowerCase(Locale.ROOT));
        return stack;
    }

    private static void add(ItemStack input, Builder builder) {
        Recipe recipe = new Recipe(input, builder.produced, builder.consumed, builder.wavelength, builder.outputs);
        RECIPES.add(recipe);
        for (FluidTypeHBM fluid : new FluidTypeHBM[]{Fluids.DEATH.get(), Fluids.VITRIOL.get(),
                Fluids.REDMUD.get(), Fluids.FULLERENE.get()})
            if (ItemStack.isSameItemSameTags(input, fluidMaterial(fluid))) FLUID_RECIPES.put(fluid, recipe);
    }

    private static final class Builder {
        final int produced, consumed;
        final EnumWavelengths wavelength;
        final List<Output> outputs = new ArrayList<>();
        Builder(int produced, int consumed, int wavelength) {
            this(produced, consumed, EnumWavelengths.values()[wavelength]);
        }
        Builder(int produced, int consumed, EnumWavelengths wavelength) {
            this.produced = produced; this.consumed = consumed; this.wavelength = wavelength;
        }
        Builder out(ItemStack stack, int weight) { outputs.add(new Output(stack, weight)); return this; }
    }

    public static Recipe findSolid(ItemStack input) {
        if (input.is(ModItems.FLUID_ICON.get())) return null;
        return find(input);
    }

    public static void registerFluid(FluidTypeHBM type, Recipe recipe) {
        ensureInitialized();
        FLUID_RECIPES.put(type, recipe);
        if (direct(recipe.input()) == null) RECIPES.add(recipe);
    }

    public static Recipe findFluid(FluidTypeHBM type) {
        ensureInitialized();
        return FLUID_RECIPES.get(type);
    }

    public static Set<FluidTypeHBM> fluidTypes() {
        ensureInitialized();
        return Collections.unmodifiableSet(FLUID_RECIPES.keySet());
    }

    public static List<Recipe> recipes() {
        ensureInitialized();
        return List.copyOf(RECIPES);
    }

    public static void register(Recipe recipe) { ensureInitialized(); RECIPES.add(recipe); }

    private static Recipe direct(ItemStack input) {
        for (Recipe recipe : RECIPES) {
            if (!recipe.input().is(input.getItem())) continue;
            if (input.is(ModItems.FLUID_ICON.get())) {
                if (ItemStack.isSameItemSameTags(recipe.input(), input)) return recipe;
            } else if (ItemSilexMaterial.variant(recipe.input()) == ItemSilexMaterial.variant(input)) return recipe;
        }
        return null;
    }

    public static Recipe find(ItemStack input) {
        ensureInitialized();
        if (input.isEmpty()) return null;
        Item alias = ALIASES.get(input.getItem());
        if (alias != null) return direct(stack(alias));
        Recipe recipe = direct(input);
        if (recipe != null) return recipe;
        for (var entry : TAG_ALIASES.entrySet())
            if (input.is(entry.getKey())) return direct(stack(entry.getValue()));
        Item fullWaste = TINY_WASTE.get(input.getItem());
        if (fullWaste != null) {
            Recipe full = direct(stack(fullWaste, 1, ItemSilexMaterial.variant(input)));
            if (full != null) return new Recipe(stack(input.getItem(), 1, ItemSilexMaterial.variant(input)), (full.produced() / 900) * 100,
                    full.consumed(), full.wavelength(), full.outputs());
        }
        return null;
    }
    public record Output(ItemStack stack, int weight) {}
    public record Recipe(ItemStack input, int produced, int consumed,
                         EnumWavelengths wavelength, List<Output> outputs) {
        public Recipe {
            input = input.copy();
            outputs = List.copyOf(outputs);
            if (input.isEmpty() || produced <= 0 || consumed <= 0 || outputs.isEmpty()
                    || outputs.stream().anyMatch(o -> o.weight() <= 0 || o.stack().isEmpty()))
                throw new IllegalArgumentException("Некорректный рецепт SILEX");
        }
        public ItemStack select(int index) {
            int total = outputs.stream().mapToInt(Output::weight).sum();
            int cursor = Math.floorMod(index, total);
            for (Output output : outputs) {
                cursor -= output.weight();
                if (cursor < 0) return output.stack().copy();
            }
            throw new IllegalStateException("Некорректный вес продукта SILEX");
        }
    }

}
