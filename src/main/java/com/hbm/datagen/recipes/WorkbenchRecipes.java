package com.hbm.datagen.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.datagen.recipes.ingredient.FluidTankIngredient;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import com.hbm.items.WorkbenchItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.hbm.datagen.recipes.ModRecipeProvider.hasTag;

import static com.hbm.util.RefStrings.MODID;

public class WorkbenchRecipes {

    private static Consumer<FinishedRecipe> writer;
    private static Function<Item, InventoryChangeTrigger.TriggerInstance> has;

    public static void generateWorkbenchRecipes(Consumer<FinishedRecipe> pWriter,
                                                Function<Item, InventoryChangeTrigger.TriggerInstance> pHas)
    {
        writer = pWriter;
        has = pHas;

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PIPE_ANCHOR_PNEUMATIC.get(), 2)
                .pattern("P").pattern("P").pattern("S")
                .define('P', ModItems.PLATE_WELDED_COPPER.get())
                .define('S', ModItemTags.ANY_RUBBER_INGOT)
                .unlockedBy("has_copper_plate", has.apply(ModItems.PLATE_WELDED_COPPER.get()))
                .save(pWriter, MODID + ":pipe_anchor_pneumatic");

        // Пневматические трубы: CraftingManager оригинала, ed862bef38204c387683b7417e18c2003bbe6adf.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_TUBE.get(), 8)
                .pattern("CRC")
                .define('C', ModItems.PLATE_CAST_COPPER.get())
                .define('R', ModItemTags.ANY_RUBBER_INGOT)
                .unlockedBy("has_copper_plate", has.apply(ModItems.PLATE_CAST_COPPER.get()))
                .save(pWriter, MODID + ":pneumatic_tube_cast");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_TUBE.get(), 24)
                .pattern("CRC")
                .define('C', ModItems.PLATE_WELDED_COPPER.get())
                .define('R', ModItemTags.ANY_RUBBER_INGOT)
                .unlockedBy("has_copper_plate", has.apply(ModItems.PLATE_WELDED_COPPER.get()))
                .save(pWriter, MODID + ":pneumatic_tube_welded");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_TUBE_PAINTABLE.get(), 4)
                .pattern("SAS")
                .pattern("A A")
                .pattern("SAS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('A', ModBlocks.PNEUMATIC_TUBE.get())
                .unlockedBy("has_tube", has.apply(ModBlocks.PNEUMATIC_TUBE.get().asItem()))
                .save(pWriter, MODID + ":pneumatic_tube_paintable");


        // В CraftingManager и проверенных классах crafting/inventory/recipes оригинала ed862bef рецепты хранилищ не найдены.
        // Временные рецепты порта: без расходования заполненных переносных ящиков.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_STORAGE_CLUTTER.get())
                .pattern("STS").pattern("CHC").pattern("STS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('T', ModBlocks.PNEUMATIC_TUBE.get())
                .define('C', Blocks.CHEST)
                .define('H', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_tube", has.apply(ModBlocks.PNEUMATIC_TUBE.get().asItem()))
                .save(pWriter, MODID + ":pneumatic_storage_clutter");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_STORAGE_MONO.get())
                .pattern("STS").pattern("BHB").pattern("STS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('T', ModBlocks.PNEUMATIC_TUBE.get())
                .define('B', Blocks.IRON_BLOCK)
                .define('H', ModItems.CIRCUIT_ANALOG.get())
                .unlockedBy("has_tube", has.apply(ModBlocks.PNEUMATIC_TUBE.get().asItem()))
                .save(pWriter, MODID + ":pneumatic_storage_mono");

        // Временные рецепты устройств порта; баланс не подтверждён оригиналом.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_STORAGE_ACCESS.get())
                .pattern("SGS").pattern("TCT").pattern("SSS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('G', Blocks.GLASS_PANE)
                .define('T', ModBlocks.PNEUMATIC_TUBE.get())
                .define('C', ModItems.CIRCUIT_ANALOG.get())
                .unlockedBy("has_tube", has.apply(ModBlocks.PNEUMATIC_TUBE.get().asItem()))
                .save(pWriter, MODID + ":pneumatic_storage_access");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_STORAGE_IMPORTER.get())
                .pattern("SHS").pattern("TCT").pattern("SSS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('H', Blocks.HOPPER)
                .define('T', ModBlocks.PNEUMATIC_TUBE.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_tube", has.apply(ModBlocks.PNEUMATIC_TUBE.get().asItem()))
                .save(pWriter, MODID + ":pneumatic_storage_importer");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PNEUMATIC_STORAGE_EXPORTER.get())
                .pattern("SDS").pattern("TCT").pattern("SSS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('D', Blocks.DROPPER)
                .define('T', ModBlocks.PNEUMATIC_TUBE.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_tube", has.apply(ModBlocks.PNEUMATIC_TUBE.get().asItem()))
                .save(pWriter, MODID + ":pneumatic_storage_exporter");

        for (BlockShape entry : SLABS) {
            Block source = entry.source().get();
            Block result = entry.result().get();

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result, 6)
                    .pattern("###")
                    .define('#', source)
                    .unlockedBy("has_material", has.apply(source.asItem()))
                    .save(writer);
        }

        for (BlockShape entry : STAIRS) {
            Block source = entry.source().get();
            Block result = entry.result().get();

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result, 4)
                    .pattern("#  ")
                    .pattern("## ")
                    .pattern("###")
                    .define('#', source)
                    .unlockedBy("has_material", has.apply(source.asItem()))
                    .save(writer);
        }

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModToolItems.REDSTONE_SWORD.get(), 1)
                .pattern("R")
                .pattern("R")
                .pattern("S")
                .define('R', Blocks.REDSTONE_BLOCK)
                .define('S', Items.STICK)
                .unlockedBy("has_redstone_block", has.apply(Blocks.REDSTONE_BLOCK.asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModToolItems.BIG_SWORD.get(), 1)
                .pattern("QIQ")
                .pattern("QIQ")
                .pattern("GSG")
                .define('G', Items.GOLD_INGOT)
                .define('S', Items.STICK)
                .define('I', Items.IRON_INGOT)
                .define('Q', Items.QUARTZ)
                .unlockedBy("has_quartz", has.apply(Items.QUARTZ))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_CAST_IRON.get(), 1)
                .pattern("BPB")
                .pattern("BPB")
                .pattern("BPB")
                .define('B', ModItems.BOLT_STEEL.get())
                .define('P', ModItems.PLATE_IRON.get())
                .unlockedBy("has_iron_plate", has.apply(ModItems.PLATE_IRON.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HAZMAT_CLOTH_RED.get(), 1)
                .pattern("C")
                .pattern("R")
                .pattern("C")
                .define('C', ModItems.HAZMAT_CLOTH.get())
                .define('R', Items.REDSTONE)
                .unlockedBy("has_hazmat_cloth", has.apply(ModItems.HAZMAT_CLOTH.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HAZMAT_CLOTH_GREY.get(), 1)
                .pattern(" P ")
                .pattern("ICI")
                .pattern(" L ")
                .define('C', ModItems.HAZMAT_CLOTH_RED.get())
                .define('P', ModItems.PLATE_IRON.get())
                .define('L', ModItems.PLATE_LEAD.get())
                .define('I', ModItemTags.ANY_RUBBER_INGOT)
                .unlockedBy("has_hazmat_cloth_red", has.apply(ModItems.HAZMAT_CLOTH_RED.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ASBESTOS_CLOTH.get(), 8)
                .pattern("SCS")
                .pattern("CPC")
                .pattern("SCS")
                .define('S', Items.STRING)
                .define('P', ModItems.POWDER_BROMINE.get())
                .define('C', ItemTags.WOOL)
                .unlockedBy("has_bromine", has.apply(ModItems.POWDER_BROMINE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOLT_SPIKE.get(), 2)
                .pattern("BB")
                .pattern("B ")
                .pattern("B ")
                .define('B', ModItems.BOLT_STEEL.get())
                .unlockedBy("has_steel_bolt", has.apply(ModItems.BOLT_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_POLYMER.get(), 8)
                .pattern("DD")
                .define('D', ModItemTags.ANY_PLASTIC_INGOT)
                .unlockedBy("has_plastic", hasTag(ModItemTags.ANY_PLASTIC_INGOT))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_POLYMER.get(), 8)
                .pattern("DD")
                .define('D', ModItemTags.ANY_RUBBER_INGOT)
                .unlockedBy("has_rubber", hasTag(ModItemTags.ANY_RUBBER_INGOT))
                .save(pWriter, MODID + ":plate_polymer_from_rubber");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_POLYMER.get(), 16)
                .pattern("DD")
                .define('D', ModItems.INGOT_FIBERGLASS.get())
                .unlockedBy("has_fiberglass", has.apply(ModItems.INGOT_FIBERGLASS.get()))
                .save(pWriter, MODID + ":plate_polymer_from_fiberglass");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_POLYMER.get(), 16)
                .pattern("DD")
                .define('D', ModItems.INGOT_ASBESTOS.get())
                .unlockedBy("has_asbestos", has.apply(ModItems.INGOT_ASBESTOS.get()))
                .save(pWriter, MODID + ":plate_polymer_from_asbestos");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_POLYMER.get(), 4)
                .pattern("SWS")
                .define('S', Items.STRING)
                .define('W', ItemTags.WOOL)
                .unlockedBy("has_string", has.apply(Items.STRING))
                .save(pWriter, MODID + ":plate_polymer_from_wool");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_POLYMER.get(), 4)
                .pattern("BB")
                .define('B', Items.BRICK)
                .unlockedBy("has_brick", has.apply(Items.BRICK))
                .save(pWriter, MODID + ":plate_polymer_from_brick");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_POLYMER.get(), 4)
                .pattern("BB")
                .define('B', Items.NETHER_BRICK)
                .unlockedBy("has_nether_brick", has.apply(Items.NETHER_BRICK))
                .save(pWriter, MODID + ":plate_polymer_from_nether_brick");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_VACUUM_TUBE.get(), 1)
                .pattern("G")
                .pattern("W")
                .pattern("I")
                .define('G', ModItemTags.ANY_GLASS_PANES)
                .define('W', ModItems.WIRE_FINE_TUNGSTEN.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_polymer", has.apply(ModItems.PLATE_POLYMER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_VACUUM_TUBE.get(), 1)
                .pattern("G")
                .pattern("W")
                .pattern("I")
                .define('G', ModItemTags.ANY_GLASS_PANES)
                .define('W', ModItems.WIRE_FINE_CARBON.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_polymer", has.apply(ModItems.PLATE_POLYMER.get()))
                .save(pWriter, MODID + ":circuit_vacuum_tube_carbon");

ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_NUMITRON.get(), 3)
        .pattern("G")
        .pattern("W")
        .pattern("I")
        .define('G', ModItemTags.ANY_GLASS_PANES)
        .define('W', ModItems.COIL_TUNGSTEN.get())
        .define('I', ModItems.PLATE_COPPER.get())
        .unlockedBy("has_coil_tungsten", has.apply(ModItems.COIL_TUNGSTEN.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_CAPACITOR.get(), 1)
                .pattern("I")
                .pattern("N")
                .pattern("W")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('N', ModItems.NUGGET_NIOBIUM.get())
                .define('W', ModItems.WIRE_FINE_ALUMINIUM.get())
                .unlockedBy("has_niobium", has.apply(ModItems.NUGGET_NIOBIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_CAPACITOR.get(), 1)
                .pattern("I")
                .pattern("N")
                .pattern("W")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('N', ModItems.NUGGET_NIOBIUM.get())
                .define('W', ModItems.WIRE_FINE_COPPER.get())
                .unlockedBy("has_niobium", has.apply(ModItems.NUGGET_NIOBIUM.get()))
                .save(pWriter, MODID + ":circuit_capacitor_copper");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_CAPACITOR.get(), 2)
                .pattern("IAI")
                .pattern("W W")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('A', ModItems.POWDER_ALUMINIUM.get())
                .define('W', ModItems.WIRE_FINE_ALUMINIUM.get())
                .unlockedBy("has_aluminium_powder", has.apply(ModItems.POWDER_ALUMINIUM.get()))
                .save(pWriter, MODID + ":circuit_capacitor_aluminium_dust");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_CAPACITOR.get(), 2)
                .pattern("IAI")
                .pattern("W W")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('A', ModItems.POWDER_ALUMINIUM.get())
                .define('W', ModItems.WIRE_FINE_COPPER.get())
                .unlockedBy("has_aluminium_powder", has.apply(ModItems.POWDER_ALUMINIUM.get()))
                .save(pWriter, MODID + ":circuit_capacitor_copper_dust");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_CAPACITOR_TANTALIUM.get(), 1)
                .pattern("I")
                .pattern("N")
                .pattern("W")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('N', ModItems.NUGGET_TANTALIUM.get())
                .define('W', ModItems.WIRE_FINE_ALUMINIUM.get())
                .unlockedBy("has_tantalium", has.apply(ModItems.NUGGET_TANTALIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_CAPACITOR_TANTALIUM.get(), 1)
                .pattern("I")
                .pattern("N")
                .pattern("W")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('N', ModItems.NUGGET_TANTALIUM.get())
                .define('W', ModItems.WIRE_FINE_COPPER.get())
                .unlockedBy("has_tantalium", has.apply(ModItems.NUGGET_TANTALIUM.get()))
                .save(pWriter, MODID + ":circuit_capacitor_tantalium_copper");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_PCB.get(), 1)
                .pattern("I")
                .pattern("P")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('P', ModItems.PLATE_COPPER.get())
                .unlockedBy("has_polymer", has.apply(ModItems.PLATE_POLYMER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_PCB.get(), 4)
                .pattern("I")
                .pattern("P")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('P', ModItems.PLATE_GOLD.get())
                .unlockedBy("has_gold_plate", has.apply(ModItems.PLATE_GOLD.get()))
                .save(pWriter, MODID + ":circuit_pcb_gold");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_CONTROLLER_CHASSIS.get(), 1)
                .pattern("PPP")
                .pattern("CBB")
                .pattern("PPP")
                .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                .define('C', ModItems.CRT_DISPLAY.get())
                .define('B', ModItems.CIRCUIT_PCB.get())
                .unlockedBy("has_crt_display", has.apply(ModItems.CRT_DISPLAY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRT_DISPLAY.get(), 4)
                .pattern(" A ")
                .pattern("SGS")
                .pattern(" T ")
                .define('A', ModItems.POWDER_ALUMINIUM.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .define('G', ModItemTags.ANY_GLASS_PANES)
                .define('T', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CELL_EMPTY.get(), 6)
                .pattern(" S ")
                .pattern("G G")
                .pattern(" S ")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('G', ModItemTags.ANY_GLASS_PANES)
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PARTICLE_EMPTY.get(), 2)
                .pattern("STS")
                .pattern("G G")
                .pattern("STS")
                .define('S', ModItems.PLATE_CAST_LEAD.get())
                .define('T', ModItems.COIL_GOLD.get())
                .define('G', ModItemTags.ANY_GLASS_PANES)
                .unlockedBy("has_gold_coil", has.apply(ModItems.COIL_GOLD.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PARTICLE_COPPER.get(), 1)
                .requires(ModItems.PARTICLE_EMPTY.get())
                .requires(ModItems.POWDER_COPPER.get())
                .requires(ModItems.PELLET_CHARGED.get())
                .unlockedBy("has_particle_empty", has.apply(ModItems.PARTICLE_EMPTY.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PARTICLE_LEAD.get(), 1)
                .requires(ModItems.PARTICLE_EMPTY.get())
                .requires(ModItems.POWDER_LEAD.get())
                .requires(ModItems.PELLET_CHARGED.get())
                .unlockedBy("has_particle_empty", has.apply(ModItems.PARTICLE_EMPTY.get()))
                .save(pWriter);



        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_CANISTER.get(), 2)
             .pattern("S ")
             .pattern("AA")
             .pattern("AA")
             .define('S', ModItems.PLATE_STEEL.get())
             .define('A', ModItems.PLATE_ALUMINIUM.get())
             .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
             .save(pWriter, MODID + ":fluid_canister_workbench");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GAS_TANK.get(), 2)
             .pattern("S ")
             .pattern("AA")
             .pattern("AA")
             .define('A', ModItems.PLATE_STEEL.get())
             .define('S', ModItems.PLATE_COPPER.get())
             .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
             .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BLOCK_WASTE_PAINTED.get(), 1)
                .requires(Items.YELLOW_DYE)
                .requires(ModBlocks.BLOCK_WASTE.get())
                .unlockedBy("has_block_waste", has.apply(ModBlocks.BLOCK_WASTE.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INGOT_ALUMINIUM.get(), 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_ALUMINIUM.get())
                .unlockedBy("has_aluminium_wire", has.apply(ModItems.WIRE_FINE_ALUMINIUM.get()))
                .save(pWriter, MODID + ":ingot_aluminium_from_wire");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.COPPER_INGOT, 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_COPPER.get())
                .unlockedBy("has_copper_wire", has.apply(ModItems.WIRE_FINE_COPPER.get()))
                .save(pWriter, MODID + ":ingot_copper_from_wire");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INGOT_TUNGSTEN.get(), 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_TUNGSTEN.get())
                .unlockedBy("has_tungsten_wire", has.apply(ModItems.WIRE_FINE_TUNGSTEN.get()))
                .save(pWriter, MODID + ":ingot_tungsten_from_wire");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INGOT_RED_COPPER.get(), 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_RED_COPPER.get())
                .unlockedBy("has_red_copper_wire", has.apply(ModItems.WIRE_FINE_RED_COPPER.get()))
                .save(pWriter, MODID + ":ingot_red_copper_from_wire");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.GOLD_INGOT, 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_GOLD.get())
                .unlockedBy("has_gold_wire", has.apply(ModItems.WIRE_FINE_GOLD.get()))
                .save(pWriter, MODID + ":gold_ingot_from_wire");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INGOT_SCHRABIDIUM.get(), 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_SCHRABIDIUM.get())
                .unlockedBy("has_schrabidium_wire", has.apply(ModItems.WIRE_FINE_SCHRABIDIUM.get()))
                .save(pWriter, MODID + ":ingot_schrabidium_from_wire");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INGOT_MAGNETIZED_TUNGSTEN.get(), 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_MAGNETIZED_TUNGSTEN.get())
                .unlockedBy("has_magnetized_tungsten_wire", has.apply(ModItems.WIRE_FINE_MAGNETIZED_TUNGSTEN.get()))
                .save(pWriter, MODID + ":ingot_magnetized_tungsten_from_wire");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INGOT_GRAPHITE.get(), 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WIRE_FINE_CARBON.get())
                .unlockedBy("has_carbon_wire", has.apply(ModItems.WIRE_FINE_CARBON.get()))
                .save(pWriter, MODID + ":ingot_graphite_from_wire");

        generateBiomassRecipes(pWriter);

        for (Item core : new Item[] {
                Items.IRON_INGOT,
                ModItems.INGOT_STEEL.get()
        }) {
            String suffix = core == Items.IRON_INGOT ? "iron" : "steel";

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COIL_COPPER.get(), 1)
                    .pattern("WWW")
                    .pattern("WIW")
                    .pattern("WWW")
                    .define('W', ModItems.WIRE_FINE_RED_COPPER.get())
                    .define('I', core)
                    .unlockedBy("has_wire", has.apply(ModItems.WIRE_FINE_RED_COPPER.get()))
                    .save(pWriter, MODID + ":coil_copper_from_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COIL_GOLD.get(), 1)
                    .pattern("WWW")
                    .pattern("WIW")
                    .pattern("WWW")
                    .define('W', ModItems.WIRE_FINE_GOLD.get())
                    .define('I', core)
                    .unlockedBy("has_wire", has.apply(ModItems.WIRE_FINE_GOLD.get()))
                    .save(pWriter, MODID + ":coil_gold_from_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COIL_MAGNETIZED_TUNGSTEN.get(), 1)
                    .pattern("WWW")
                    .pattern("WIW")
                    .pattern("WWW")
                    .define('W', ModItems.WIRE_FINE_MAGNETIZED_TUNGSTEN.get())
                    .define('I', core)
                    .unlockedBy("has_wire", has.apply(ModItems.WIRE_FINE_MAGNETIZED_TUNGSTEN.get()))
                    .save(pWriter, MODID + ":coil_magnetized_tungsten_from_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COIL_TUNGSTEN.get(), 1)
                    .pattern("WWW")
                    .pattern("WIW")
                    .pattern("WWW")
                    .define('W', ModItems.WIRE_FINE_TUNGSTEN.get())
                    .define('I', core)
                    .unlockedBy("has_wire", has.apply(ModItems.WIRE_FINE_TUNGSTEN.get()))
                    .save(pWriter, MODID + ":coil_tungsten_from_" + suffix);
        }

        for (Item plate : new Item[] {
                ModItems.PLATE_IRON.get(),
                ModItems.PLATE_STEEL.get()
        }) {
            String suffix = plate == ModItems.PLATE_IRON.get() ? "iron" : "steel";

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COIL_COPPER_TORUS.get(), 2)
                    .pattern(" C ")
                    .pattern("CPC")
                    .pattern(" C ")
                    .define('P', plate)
                    .define('C', ModItems.COIL_COPPER.get())
                    .unlockedBy("has_coil", has.apply(ModItems.COIL_COPPER.get()))
                    .save(pWriter, MODID + ":coil_copper_torus_from_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COIL_GOLD_TORUS.get(), 2)
                    .pattern(" C ")
                    .pattern("CPC")
                    .pattern(" C ")
                    .define('P', plate)
                    .define('C', ModItems.COIL_GOLD.get())
                    .unlockedBy("has_coil", has.apply(ModItems.COIL_GOLD.get()))
                    .save(pWriter, MODID + ":coil_gold_torus_from_" + suffix);
        }

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TANK_STEEL.get(), 2)
                .pattern("STS")
                .pattern("S S")
                .pattern("STS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('T', ModItems.PLATE_TITANIUM.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter, MODID + ":tank_steel_workbench");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOTOR.get(), 2)
                .pattern(" R ")
                .pattern("ICI")
                .pattern("ITI")
                .define('R', ModItems.WIRE_FINE_RED_COPPER.get())
                .define('T', ModItems.COIL_COPPER_TORUS.get())
                .define('I', ModItems.PLATE_IRON.get())
                .define('C', ModItems.COIL_COPPER.get())
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter, MODID + ":motor_iron_workbench");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOTOR.get(), 2)
                .pattern(" R ")
                .pattern("ICI")
                .pattern(" T ")
                .define('R', ModItems.WIRE_FINE_RED_COPPER.get())
                .define('T', ModItems.COIL_COPPER_TORUS.get())
                .define('I', ModItems.PLATE_STEEL.get())
                .define('C', ModItems.COIL_COPPER.get())
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter, MODID + ":motor_steel_workbench");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOTOR_DESH.get(), 1)
                .pattern("PCP")
                .pattern("DMD")
                .pattern("PCP")
                .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                .define('C', ModItems.WIRE_DENSE_GOLD.get())
                .define('D', ModItems.INGOT_DESH.get())
                .define('M', ModItems.MOTOR.get())
                .unlockedBy("has_motor", has.apply(ModItems.MOTOR.get()))
                .save(pWriter, MODID + ":motor_desh_workbench");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOTOR_BISMUTH.get(), 1)
                .pattern("BCB")
                .pattern("SDS")
                .pattern("BCB")
                .define('B', ModItems.NUGGET_BISMUTH.get())
                .define('C', ModItems.WIRE_DENSE_NEODYMIUM.get())
                .define('S', ModItems.PLATE_CAST_STEEL.get())
                .define('D', ModItems.INGOT_DURA_STEEL.get())
                .unlockedBy("has_bismuth", has.apply(ModItems.NUGGET_BISMUTH.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DEUTERIUM_FILTER.get(), 1)
                .pattern("TST")
                .pattern("SCS")
                .pattern("TST")
                .define('T', ModItemTags.ANY_RESISTANTALLOY_INGOT)
                .define('S', ModItemTags.DUSTS_SULFUR)
                .define('C', ModItems.CATALYST_CLAY.get())
                .unlockedBy("has_catalyst_clay", has.apply(ModItems.CATALYST_CLAY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FINS_FLAT.get(), 1)
                .pattern("IP")
                .pattern("PP")
                .pattern("IP")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FINS_SMALL_STEEL.get(), 1)
                .pattern(" PP")
                .pattern("PII")
                .pattern(" PP")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FINS_BIG_STEEL.get(), 1)
                .pattern(" PI")
                .pattern("III")
                .pattern(" PI")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FINS_TRI_STEEL.get(), 1)
                .pattern(" PI")
                .pattern("IIB")
                .pattern(" PI")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .define('B', ModBlocks.BLOCK_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FINS_QUAD_TITANIUM.get(), 1)
                .pattern(" PP")
                .pattern("III")
                .pattern(" PP")
                .define('P', ModItems.PLATE_TITANIUM.get())
                .define('I', ModItems.INGOT_TITANIUM.get())
                .unlockedBy("has_titanium_plate", has.apply(ModItems.PLATE_TITANIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SPHERE_STEEL.get(), 1)
                .pattern("PIP")
                .pattern("I I")
                .pattern("PIP")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PEDESTAL_STEEL.get(), 1)
        .pattern("P P")
        .pattern("P P")
        .pattern("III")
        .define('P', ModItems.PLATE_STEEL.get())
        .define('I', ModItems.INGOT_STEEL.get())
        .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
        .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LEMON.get(), 1)
                .pattern(" D ")
                .pattern("DSD")
                .pattern(" D ")
                .define('D', Items.YELLOW_DYE)
                .define('S', Items.STONE)
                .unlockedBy("has_yellow_dye", has.apply(Items.YELLOW_DYE))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLADE_TITANIUM.get(), 2)
                .pattern("TP")
                .pattern("TP")
                .pattern("TT")
                .define('P', ModItems.PLATE_TITANIUM.get())
                .define('T', ModItems.INGOT_TITANIUM.get())
                .unlockedBy("has_titanium_plate", has.apply(ModItems.PLATE_TITANIUM.get()))
                .save(pWriter);

 ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TURBINE_TITANIUM.get(), 1)
         .pattern("BBB")
         .pattern("BSB")
         .pattern("BBB")
         .define('B', ModItems.BLADE_TITANIUM.get())
         .define('S', ModItems.INGOT_STEEL.get())
         .unlockedBy("has_titanium_blade", has.apply(ModItems.BLADE_TITANIUM.get()))
         .save(pWriter);

 ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SHIMMER_HEAD.get(), 1)
         .pattern("SSS")
         .pattern("DTD")
         .pattern("SSS")
         .define('S', ModItems.INGOT_STEEL.get())
         .define('D', ModBlocks.BLOCK_DESH.get())
         .define('T', ModBlocks.BLOCK_TUNGSTEN.get())
         .unlockedBy("has_desh_block", has.apply(ModBlocks.BLOCK_DESH.get().asItem()))
         .save(pWriter);

 ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SHIMMER_AXE_HEAD.get(), 1)
         .pattern("PII")
         .pattern("PBB")
         .pattern("PII")
         .define('P', ModItems.PLATE_STEEL.get())
         .define('B', ModBlocks.BLOCK_DESH.get())
         .define('I', ModItems.INGOT_TUNGSTEN.get())
         .unlockedBy("has_desh_block", has.apply(ModBlocks.BLOCK_DESH.get().asItem()))
         .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SHIMMER_HANDLE.get(), 1)
                .pattern("GP")
                .pattern("GP")
                .pattern("GP")
                .define('G', ModItems.PLATE_GOLD.get())
                .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                .unlockedBy("has_gold_plate", has.apply(ModItems.PLATE_GOLD.get()))
                .save(pWriter);

 ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModToolItems.SHIMMER_SLEDGE.get(), 1)
         .pattern("H")
         .pattern("G")
         .pattern("G")
         .define('G', ModItems.SHIMMER_HANDLE.get())
         .define('H', ModItems.SHIMMER_HEAD.get())
         .unlockedBy("has_shimmer_handle", has.apply(ModItems.SHIMMER_HANDLE.get()))
         .save(pWriter);

 ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModToolItems.SHIMMER_AXE.get(), 1)
         .pattern("H")
         .pattern("G")
         .pattern("G")
         .define('G', ModItems.SHIMMER_HANDLE.get())
         .define('H', ModItems.SHIMMER_AXE_HEAD.get())
         .unlockedBy("has_shimmer_handle", has.apply(ModItems.SHIMMER_HANDLE.get()))
         .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DEFINITELYFOOD.get(), 4)
                .requires(ModItemTags.ANY_RUBBER_INGOT)
                .requires(Items.WHEAT)
                .requires(Items.ROTTEN_FLESH)
                .requires(ItemTags.SAPLINGS)
                .unlockedBy("has_rotten_flesh", has.apply(Items.ROTTEN_FLESH))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DEFINITELYFOOD.get(), 4)
                .requires(ModItemTags.ANY_RUBBER_INGOT)
                .requires(Items.WHEAT)
                .requires(Items.ROTTEN_FLESH)
                .requires(Items.WHEAT_SEEDS, 3)
                .unlockedBy("has_rotten_flesh", has.apply(Items.ROTTEN_FLESH))
                .save(pWriter, MODID + ":definitelyfood_from_seeds");

 ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TURBINE_TUNGSTEN.get(), 1)
         .pattern("BBB")
         .pattern("BSB")
         .pattern("BBB")
         .define('B', ModItems.BLADE_TUNGSTEN.get())
         .define('S', ModItems.INGOT_DURA_STEEL.get())
         .unlockedBy("has_tungsten_blade", has.apply(ModItems.BLADE_TUNGSTEN.get()))
         .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RING_STARMETAL.get(), 1)
                .pattern(" S ")
                .pattern("S S")
                .pattern(" S ")
                .define('S', ModItems.INGOT_STARMETAL.get())
                .unlockedBy("has_starmetal", has.apply(ModItems.INGOT_STARMETAL.get()))
                .save(pWriter);

 ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLYWHEEL_BERYLLIUM.get(), 1)
         .pattern("IBI")
         .pattern("BTB")
         .pattern("IBI")
         .define('B', ModBlocks.BLOCK_BERYLLIUM.get())
         .define('I', ModItems.PLATE_CAST_IRON.get())
         .define('T', ModItems.PIPE_DURA_STEEL.get())
         .unlockedBy("has_beryllium", has.apply(ModBlocks.BLOCK_BERYLLIUM.get().asItem()))
         .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.POWDER_POISON.get(), 1)
                .requires(ModItems.PLANT_FLOWER_NIGHTSHADE.get())
                .unlockedBy("has_nightshade", has.apply(ModItems.PLANT_FLOWER_NIGHTSHADE.get()))
                .save(pWriter,"powder_poison_from_nightshade");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SYRINGE_METAL_STIMPAK.get(), 1)
                .requires(ModItems.SYRINGE_METAL_EMPTY.get())
                .requires(Items.CARROT)
                .requires(ModItems.PLANT_FLOWER_FOXGLOVE.get())
                .unlockedBy("has_empty_syringe", has.apply(ModItems.SYRINGE_METAL_EMPTY.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PILL_HERBAL.get(), 1)
                .requires(ModItems.POWDER_COAL.get())
                .requires(Items.POISONOUS_POTATO)
                .requires(Items.NETHER_WART)
                .requires(ModItems.PLANT_FLOWER_FOXGLOVE.get())
                .unlockedBy("has_foxglove", has.apply(ModItems.PLANT_FLOWER_FOXGLOVE.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PLANT_ITEM_ROPE.get(), 1)
                .requires(Items.STRING, 3)
                .unlockedBy("has_string", has.apply(Items.STRING))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLANT_ITEM_ROPE.get(), 4)
                .pattern("W")
                .pattern("W")
                .pattern("W")
                .define('W', ModItems.PLANT_FLOWER_WEED.get())
                .unlockedBy("has_weed", has.apply(ModItems.PLANT_FLOWER_WEED.get()))
                .save(pWriter, MODID + ":plant_rope_from_weed");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.STRING, 3)
                .requires(ModItems.PLANT_FLOWER_WEED.get())
                .unlockedBy("has_weed", has.apply(ModItems.PLANT_FLOWER_WEED.get()))
                .save(pWriter, MODID + ":string_from_weed");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.PAPER, 3)
                .pattern("SSS")
                .define('S', ModItems.POWDER_SAWDUST.get())
                .unlockedBy("has_sawdust", has.apply(ModItems.POWDER_SAWDUST.get()))
                .save(pWriter, MODID + ":paper_from_sawdust");

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModToolItems.WRENCH.get(), 1)
                .pattern(" S ")
                .pattern(" IS")
                .pattern("I  ")
                .define('S', ModItems.INGOT_STEEL.get())
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModToolItems.WRENCH_FLIPPED.get(), 1)
                .pattern("S")
                .pattern("D")
                .pattern("W")
                .define('S', Items.IRON_SWORD)
                .define('D', ModItems.DUCTTAPE.get())
                .define('W', ModToolItems.WRENCH.get())
                .unlockedBy("has_wrench", has.apply(ModToolItems.WRENCH.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModToolItems.MEMESPOON.get(), 1)
                .pattern("CGC")
                .pattern("PSP")
                .pattern("IAI")
                .define('C', ModItems.POWDER_YELLOWCAKE.get())
                .define('G', ModBlocks.BLOCK_THORIUM.get())
                .define('P', ModItems.PHOTO_PANEL.get())
                .define('S', ModToolItems.STEEL_SHOVEL.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('A', ModItems.INGOT_AUSTRALIUM.get())
                .unlockedBy("has_australium", has.apply(ModItems.INGOT_AUSTRALIUM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CBT_DEVICE.get(), 1)
                .requires(ModItems.BOLT_STEEL.get())
                .requires(ModToolItems.WRENCH.get())
                .unlockedBy("has_wrench", has.apply(ModToolItems.WRENCH.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DUCTTAPE.get(), 4)
                .pattern("F")
                .pattern("P")
                .pattern("S")
                .define('F', Items.STRING)
                .define('P', Items.PAPER)
                .define('S', Items.SLIME_BALL)
                .unlockedBy("has_slime", has.apply(Items.SLIME_BALL))
                .save(pWriter, MODID + ":duct_tape_workbench");

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_TORCH_SENDER.get(), 4)
                .pattern("G")
                .pattern("R")
                .pattern("I")
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Blocks.REDSTONE_TORCH)
                .define('I', Items.QUARTZ)
                .unlockedBy("has_redstone_torch", has.apply(Items.REDSTONE_TORCH))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_TORCH_RECEIVER.get(), 4)
                .pattern("G")
                .pattern("R")
                .pattern("I")
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Blocks.REDSTONE_TORCH)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_redstone_torch", has.apply(Items.REDSTONE_TORCH))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_TORCH_LOGIC.get(), 4)
                .pattern("G")
                .pattern("R")
                .pattern("I")
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Blocks.REDSTONE_TORCH)
                .define('I', ModItems.CIRCUIT_CHIP.get())
                .unlockedBy("has_circuit_chip", has.apply(ModItems.CIRCUIT_CHIP.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_TORCH_COUNTER.get(), 4)
                .pattern("G")
                .pattern("R")
                .pattern("I")
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Blocks.REDSTONE_TORCH)
                .define('I', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_TORCH_READER.get(), 4)
                .pattern(" G ")
                .pattern("IRI")
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Blocks.REDSTONE_TORCH)
                .define('I', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_TORCH_CONTROLLER.get(), 4)
                .pattern(" G ")
                .pattern("IRI")
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Blocks.REDSTONE_TORCH)
                .define('I', ModItems.CIRCUIT_CHIP.get())
                .unlockedBy("has_circuit_chip", has.apply(ModItems.CIRCUIT_CHIP.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_TELEX.get(), 2)
                .pattern("SCR")
                .pattern("W#W")
                .pattern("WWW")
                .define('S', ModBlocks.RADIO_TORCH_SENDER.get())
                .define('C', ModItems.CRT_DISPLAY.get())
                .define('R', ModBlocks.RADIO_TORCH_RECEIVER.get())
                .define('W', ItemTags.PLANKS)
                .define('#', ModItems.CIRCUIT_ANALOG.get())
                .unlockedBy("has_analog_circuit", has.apply(ModItems.CIRCUIT_ANALOG.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIO_AUTOCAL.get(), 1)
                .pattern("TAR")
                .pattern("PAP")
                .pattern("PAP")
                .define('T', ModBlocks.RADIO_TORCH_SENDER.get())
                .define('R', ModBlocks.RADIO_TORCH_RECEIVER.get())
                .define('A', ModItems.CIRCUIT_ANALOG.get())
                .define('P', ModItems.PLATE_CAST_COPPER.get())
                .unlockedBy("has_analog_circuit", has.apply(ModItems.CIRCUIT_ANALOG.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONVEYOR_REGULAR.get(), 16)
                .pattern("LLL")
                .pattern("I I")
                .pattern("LLL")
                .define('L', Items.LEATHER)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_leather", has.apply(Items.LEATHER))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONVEYOR_REGULAR.get(), 16)
                .pattern("RSR")
                .pattern("I I")
                .pattern("RSR")
                .define('R', ModItems.PLANT_ITEM_ROPE.get())
                .define('S', ModItems.PLATE_IRON.get())
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_rope", has.apply(ModItems.PLANT_ITEM_ROPE.get()))
                .save(pWriter, MODID + ":conveyor_regular_from_rope");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONVEYOR_REGULAR.get(), 64)
                .pattern("LLL")
                .pattern("I I")
                .pattern("LLL")
                .define('L', ModItemTags.ANY_RUBBER_INGOT)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_rubber", hasTag(ModItemTags.ANY_RUBBER_INGOT))
                .save(pWriter, MODID + ":conveyor_regular_from_rubber");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONVEYOR_EXPRESS.get(), 8)
                .pattern("CCC")
                .pattern("CLC")
                .pattern("CCC")
                .define('C', ModItems.CONVEYOR_REGULAR.get())
                .define('L', FluidTankIngredient.of(Fluids.LUBRICANT.get()))
                .unlockedBy("has_conveyor", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONVEYOR_DOUBLE.get(), 1)
                .pattern("CPC")
                .define('C', ModItems.CONVEYOR_REGULAR.get())
                .define('P', ModItems.PLATE_IRON.get())
                .unlockedBy("has_conveyor", has.apply(ModItems.CONVEYOR_REGULAR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONVEYOR_TRIPLE.get(), 1)
                .pattern("DPC")
                .define('D', ModItems.CONVEYOR_DOUBLE.get())
                .define('P', ModItems.PLATE_STEEL.get())
                .define('C', ModItems.CONVEYOR_REGULAR.get())
                .unlockedBy("has_double_conveyor", has.apply(ModItems.CONVEYOR_DOUBLE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PIPE_RUBBER.get(), 1)
                .pattern("RRR")
                .define('R', ModItems.INGOT_RUBBER.get())
                .unlockedBy("has_rubber", has.apply(ModItems.INGOT_RUBBER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_ELECTRIC_FURNACE.get(), 1)
                .pattern("BBB")
                .pattern("WFW")
                .pattern("RRR")
                .define('B', ModItems.INGOT_BERYLLIUM.get())
                .define('W', ModItems.PLATE_CAST_COPPER.get())
                .define('F', Blocks.FURNACE)
                .define('R', ModItems.COIL_TUNGSTEN.get())
                .unlockedBy("has_tungsten_coil", has.apply(ModItems.COIL_TUNGSTEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.CABLE_SWITCH.get(), 1)
                .pattern("S")
                .pattern("W")
                .define('S', Blocks.LEVER)
                .define('W', ModBlocks.RED_WIRE_COATED.get())
                .unlockedBy("has_coated_wire", has.apply(ModBlocks.RED_WIRE_COATED.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.CABLE_DETECTOR.get(), 1)
                .pattern("S")
                .pattern("W")
                .define('S', Items.REDSTONE)
                .define('W', ModBlocks.RED_WIRE_COATED.get())
                .unlockedBy("has_coated_wire", has.apply(ModBlocks.RED_WIRE_COATED.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.CABLE_DIODE.get(), 1)
                .pattern(" Q ")
                .pattern("CAC")
                .pattern(" Q ")
                .define('Q', ModItems.NUGGET_SILICON.get())
                .define('C', ModBlocks.RED_CABLE.get())
                .define('A', ModItems.INGOT_ALUMINIUM.get())
                .unlockedBy("has_red_cable", has.apply(ModBlocks.RED_CABLE.get().asItem()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.RED_CABLE_GAUGE.get(), 1)
                .requires(ModBlocks.RED_WIRE_COATED.get())
                .requires(ModItems.INGOT_STEEL.get())
                .requires(ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_basic_circuit", has.apply(ModItems.CIRCUIT_BASIC.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRATE_IRON.get(), 1)
                .pattern("PPP")
                .pattern("I I")
                .pattern("III")
                .define('P', ModItems.PLATE_IRON.get())
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_plate", has.apply(ModItems.PLATE_IRON.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRATE_STEEL.get(), 1)
                .pattern("PPP")
                .pattern("I I")
                .pattern("III")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_WIRE_COATED.get(), 16)
                .pattern("WRW")
                .pattern("RIR")
                .pattern("WRW")
                .define('W', ModItems.PLATE_POLYMER.get())
                .define('I', ModItems.INGOT_RED_COPPER.get())
                .define('R', ModItems.WIRE_FINE_RED_COPPER.get())
                .unlockedBy("has_red_copper_wire", has.apply(ModItems.WIRE_FINE_RED_COPPER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_CABLE_PAINTABLE.get(), 16)
                .pattern("WRW")
                .pattern("RIR")
                .pattern("WRW")
                .define('W', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_RED_COPPER.get())
                .define('R', ModItems.WIRE_FINE_RED_COPPER.get())
                .unlockedBy("has_red_copper_wire", has.apply(ModItems.WIRE_FINE_RED_COPPER.get()))
                .save(pWriter);

        /*
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.OC_CABLE_PAINTABLE.get(), 16)
                .pattern("WRW")
                .pattern("RIR")
                .pattern("WRW")
                .define('W', ModItems.PLATE_STEEL.get())
                .define('I', Items.REDSTONE)
                .define('R', ModItems.WIRE_FINE_RED_COPPER.get())
                .unlockedBy("has_red_copper_wire", has.apply(ModItems.WIRE_FINE_RED_COPPER.get()))
                .save(pWriter);
        */

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.MACHINE_DETECTOR.get(), 1)
                .pattern("IRI")
                .pattern("CTC")
                .pattern("IRI")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('R', Items.REDSTONE)
                .define('C', ModItems.WIRE_FINE_RED_COPPER.get())
                .define('T', ModItems.COIL_TUNGSTEN.get())
                .unlockedBy("has_tungsten_coil", has.apply(ModItems.COIL_TUNGSTEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_CABLE.get(), 16)
                .pattern(" W ")
                .pattern("RRR")
                .pattern(" W ")
                .define('W', ModItems.PLATE_POLYMER.get())
                .define('R', ModItems.WIRE_FINE_RED_COPPER.get())
                .unlockedBy("has_red_copper_wire", has.apply(ModItems.WIRE_FINE_RED_COPPER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.NETWORK_SEPARATOR.get())
                .pattern("SCS")
                .pattern("DTD")
                .pattern("SCS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .define('D', ModItems.COIL_COPPER.get())
                .define('T', ModBlocks.MACHINE_TRANSFORMER.get())
                .unlockedBy("has_transformer", has.apply(ModBlocks.MACHINE_TRANSFORMER.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.MACHINE_CONVERTER_HE_RF.get())
                .pattern("RRR")
                .pattern("WWW")
                .pattern("III")
                .define('R', ModItems.CIRCUIT_CAPACITOR.get())
                .define('W', Items.REDSTONE)
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_capacitor", has.apply(ModItems.CIRCUIT_CAPACITOR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.MACHINE_CONVERTER_RF_HE.get())
                .pattern("RRR")
                .pattern("WWW")
                .pattern("III")
                .define('R', Items.REDSTONE)
                .define('W', ModItems.WIRE_FINE_RED_COPPER.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_redstone", has.apply(Items.REDSTONE))
                .save(pWriter);

        /*
        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

         */

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_CONNECTOR.get(), 4)
                .pattern("C")
                .pattern("I")
                .pattern("S")
                .define('C', ModItems.COIL_COPPER.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('S', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_CONNECTOR_SUPER.get(), 2)
                .pattern("CCC")
                .pattern("III")
                .pattern(" S ")
                .define('C', ModItems.COIL_COPPER.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('S', ModItemTags.ANY_RESISTANTALLOY_INGOT)
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_PYLON.get(), 4)
                .pattern("CWC")
                .pattern("PWP")
                .pattern(" S ")
                .define('C', ModItems.COIL_COPPER.get())
                .define('W', ItemTags.PLANKS)
                .define('P', ModItems.PLATE_POLYMER.get())
                .define('S', Tags.Items.COBBLESTONE)
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_PYLON_STEEL.get(), 4)
                .pattern("CWC")
                .pattern("PWP")
                .pattern(" S ")
                .define('C', ModItems.COIL_COPPER.get())
                .define('W', ModItems.PIPE_STEEL.get())
                .define('P', ModItems.PLATE_POLYMER.get())
                .define('S', Tags.Items.COBBLESTONE)
                .unlockedBy("has_steel_pipe", has.apply(ModItems.PIPE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_PYLON_MEDIUM_WOOD.get(), 2)
                .pattern("CCW")
                .pattern("IIW")
                .pattern("  S")
                .define('C', ModItems.COIL_COPPER.get())
                .define('W', ItemTags.PLANKS)
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('S', Tags.Items.COBBLESTONE)
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.RED_PYLON_MEDIUM_WOOD_TRANSFORMER.get(), 1)
                .requires(ModBlocks.RED_PYLON_MEDIUM_WOOD.get())
                .requires(ModItems.PLATE_POLYMER.get())
                .requires(ModItems.COIL_COPPER.get())
                .unlockedBy("has_medium_wood_pylon", has.apply(ModBlocks.RED_PYLON_MEDIUM_WOOD.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RED_PYLON_MEDIUM_STEEL.get(), 2)
                .pattern("CCW")
                .pattern("IIW")
                .pattern("  S")
                .define('C', ModItems.COIL_COPPER.get())
                .define('W', ModItems.PIPE_STEEL.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('S', Tags.Items.COBBLESTONE)
                .unlockedBy("has_steel_pipe", has.apply(ModItems.PIPE_STEEL.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.RED_PYLON_MEDIUM_STEEL_TRANSFORMER.get(), 1)
                .requires(ModBlocks.RED_PYLON_MEDIUM_STEEL.get())
                .requires(ModItems.PLATE_POLYMER.get())
                .requires(ModItems.COIL_COPPER.get())
                .unlockedBy("has_medium_steel_pylon", has.apply(ModBlocks.RED_PYLON_MEDIUM_STEEL.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.MACHINE_BATTERY_SOCKET.get(), 1)
                .pattern("I I")
                .pattern("I I")
                .pattern("IRI")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('R', ModItems.COIL_COPPER.get())
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.MACHINE_BATTERY_SOCKET.get(), 1)
                .pattern("PRP")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('R', ModItems.INGOT_RED_COPPER.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter, MODID + ":machine_battery_socket_steel");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_WOOD_BURNER.get(), 1)
                .pattern("PPP")
                .pattern("CFC")
                .pattern("I I")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('C', ModItems.COIL_COPPER.get())
                .define('I', Items.IRON_INGOT)
                .define('F', Blocks.FURNACE)
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.BATTERY_PACK_BATTERY_REDSTONE.get(), 1)
                .pattern("IRI")
                .pattern("PRP")
                .pattern("IRI")
                .define('I', ModItems.PLATE_IRON.get())
                .define('R', Blocks.REDSTONE_BLOCK)
                .define('P', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_redstone_block", has.apply(Blocks.REDSTONE_BLOCK.asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.BATTERY_PACK_CAPACITOR_COPPER.get(), 1)
                .pattern("IRI")
                .pattern("PRP")
                .pattern("IRI")
                .define('I', ModItems.PLATE_STEEL.get())
                .define('R', Blocks.COPPER_BLOCK)
                .define('P', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_copper_block", has.apply(Blocks.COPPER_BLOCK.asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BATTERY_SC_EMPTY.get(), 1)
                .pattern("PGP")
                .pattern("L L")
                .pattern("PGP")
                .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                .define('G', ModItems.WIRE_FINE_GOLD.get())
                .define('L', ModItems.PLATE_LEAD.get())
                .unlockedBy("has_gold_wire", has.apply(ModItems.WIRE_FINE_GOLD.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_WASTE.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_NUCLEAR_WASTE.get(), 2)
                .unlockedBy("has_nuclear_waste", has.apply(ModItems.BILLET_NUCLEAR_WASTE.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_RADIUM.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_RA226.get(), 2)
                .unlockedBy("has_ra226", has.apply(ModItems.BILLET_RA226.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_TECHNETIUM.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_TECHNETIUM.get(), 2)
                .unlockedBy("has_tc99", has.apply(ModItems.BILLET_TECHNETIUM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_COBALT.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_CO60.get(), 2)
                .unlockedBy("has_co60", has.apply(ModItems.BILLET_CO60.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_PLUTONIUM.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_PU238.get(), 2)
                .unlockedBy("has_pu238", has.apply(ModItems.BILLET_PU238.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_POLONIUM.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_POLONIUM.get(), 2)
                .unlockedBy("has_po210", has.apply(ModItems.BILLET_POLONIUM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_GOLD.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_AU198.get(), 2)
                .unlockedBy("has_au198", has.apply(ModItems.BILLET_AU198.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_LEAD.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_PB209.get(), 2)
                .unlockedBy("has_pb209", has.apply(ModItems.BILLET_PB209.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_SC_AMERICIUM.get(), 1)
                .requires(ModItems.BATTERY_SC_EMPTY.get())
                .requires(ModItems.BILLET_AM241.get(), 2)
                .unlockedBy("has_am241", has.apply(ModItems.BILLET_AM241.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MASS_STORAGE_0.get(), 1)
                .pattern(" L ")
                .pattern("ICI")
                .pattern(" I ")
                .define('I', ModItems.INGOT_TITANIUM.get())
                .define('C', StrictNBTIngredient.of(ModItems.CRATE_STEEL_ITEM.get().getDefaultInstance()))
                .define('L', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .unlockedBy("has_steel_crate", has.apply(ModBlocks.CRATE_STEEL.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MASS_STORAGE_3.get(), 1)
                .pattern("PPP")
                .pattern("PIP")
                .pattern("PPP")
                .define('P', ItemTags.PLANKS)
                .define('I', ModItems.PLATE_IRON.get())
                .unlockedBy("has_iron_plate", has.apply(ModItems.PLATE_IRON.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRATE_DESH.get(), 1)
                .pattern(" D ")
                .pattern("DSD")
                .pattern(" D ")
                .define('D', ModItems.PLATE_DESH.get())
                .define('S', ModBlocks.CRATE_STEEL.get())
                .unlockedBy("has_steel_crate", has.apply(ModBlocks.CRATE_STEEL.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRATE_TUNGSTEN.get(), 1)
                .pattern("BPB")
                .pattern("PCP")
                .pattern("BPB")
                .define('B', ModBlocks.BLOCK_TUNGSTEN.get())
                .define('P', ModItems.PLATE_CAST_COPPER.get())
                .define('C', ModBlocks.CRATE_STEEL.get())
                .unlockedBy("has_steel_crate", has.apply(ModBlocks.CRATE_STEEL.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SAFE.get(), 1)
                .pattern("LAL")
                .pattern("ACA")
                .pattern("LAL")
                .define('L', ModItems.PLATE_LEAD.get())
                .define('A', ModItems.PLATE_TITANIUM.get())
                .define('C', ModBlocks.CRATE_STEEL.get())
                .unlockedBy("has_steel_crate", has.apply(ModBlocks.CRATE_STEEL.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MASS_STORAGE_1.get(), 1)
                .pattern(" C ")
                .pattern("PMP")
                .pattern(" P ")
                .define('C', ModItems.CIRCUIT_CHIP.get())
                .define('P', ModItems.INGOT_DESH.get())
                .define('M', ModBlocks.MASS_STORAGE_0.get())
                .unlockedBy("has_mass_storage", has.apply(ModBlocks.MASS_STORAGE_0.get().asItem()))
                .save(com.hbm.inventory.recipes.MassStorageUpgrade.wrap(pWriter));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MASS_STORAGE_2.get(), 1)
                .pattern(" C ")
                .pattern("PMP")
                .pattern(" P ")
                .define('C', ModItems.CIRCUIT_ADVANCED.get())
                .define('P', ModItemTags.ANY_RESISTANTALLOY_INGOT)
                .define('M', ModBlocks.MASS_STORAGE_1.get())
                .unlockedBy("has_mass_storage", has.apply(ModBlocks.MASS_STORAGE_1.get().asItem()))
                .save(com.hbm.inventory.recipes.MassStorageUpgrade.wrap(pWriter));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_AUTOCRAFTER.get(), 1)
                .pattern("SCS")
                .pattern("MWM")
                .pattern("SCS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('M', ModItems.MOTOR.get())
                .define('W', Blocks.CRAFTING_TABLE)
                .unlockedBy("has_motor", has.apply(ModItems.MOTOR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_FUNNEL.get(), 1)
                .pattern("S S")
                .pattern("SRS")
                .pattern(" S ")
                .define('S', ModItems.INGOT_STEEL.get())
                .define('R', Items.REDSTONE)
                .unlockedBy("has_steel_ingot", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, Items.HOPPER, 1)
                .pattern("S S")
                .pattern("S S")
                .pattern(" S ")
                .define('S', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_ingot", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter, MODID + ":hopper_from_steel");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.BUCKET, 1)
                .pattern("S S")
                .pattern(" S ")
                .define('S', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_ingot", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter, MODID + ":bucket_from_steel");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_WASTE_DRUM.get(), 1)
                .pattern("LRL")
                .pattern("BRB")
                .pattern("LRL")
                .define('L', ModItems.INGOT_LEAD.get())
                .define('B', Blocks.IRON_BARS)
                .define('R', ModItems.ROD_QUAD_EMPTY.get())
                .unlockedBy("has_empty_quad_rod", has.apply(ModItems.ROD_QUAD_EMPTY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_PRESS_ITEM.get(), 1)
                .pattern("IRI")
                .pattern("IPI")
                .pattern("IBI")
                .define('I', Items.IRON_INGOT)
                .define('R', Blocks.FURNACE)
                .define('P', Blocks.PISTON)
                .define('B', Blocks.IRON_BLOCK)
                .unlockedBy("has_iron_block", has.apply(Blocks.IRON_BLOCK.asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_AMMO_PRESS.get(), 1)
                .pattern("IPI")
                .pattern("C C")
                .pattern("SSS")
                .define('I', Items.IRON_INGOT)
                .define('P', Blocks.PISTON)
                .define('C', Items.COPPER_INGOT)
                .define('S', Blocks.STONE)
                .unlockedBy("has_piston", has.apply(Blocks.PISTON.asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.MACHINE_SIREN.get(), 1)
                .pattern("SIS")
                .pattern("ICI")
                .pattern("SRS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('I', ModItemTags.ANY_RUBBER_INGOT)
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('R', Items.REDSTONE)
                .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_MICROWAVE.get(), 1)
                .pattern("III")
                .pattern("SGM")
                .pattern("IDI")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .define('G', Tags.Items.GLASS_PANES)
                .define('M', ModItems.MAGNETRON.get())
                .define('D', ModItems.MOTOR.get())
                .unlockedBy("has_magnetron", has.apply(ModItems.MAGNETRON.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_SOLAR_BOILER.get(), 1)
                .pattern("SHS")
                .pattern("DHD")
                .pattern("SHS")
                .define('S', ModItems.INGOT_STEEL.get())
                .define('H', ModItems.SHELL_STEEL.get())
                .define('D', Items.BLACK_DYE)
                .unlockedBy("has_steel_shell", has.apply(ModItems.SHELL_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SOLAR_MIRROR.get(), 3)
                .pattern("AAA")
                .pattern(" B ")
                .pattern("SSS")
                .define('A', ModItems.PLATE_ALUMINIUM.get())
                .define('B', ModItems.STEEL_BEAM.get())
                .define('S', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANVIL_IRON.get(), 1)
                .pattern("III")
                .pattern(" B ")
                .pattern("III")
                .define('I', Items.IRON_INGOT)
                .define('B', Blocks.IRON_BLOCK)
                .unlockedBy("has_iron_block", has.apply(Blocks.IRON_BLOCK.asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANVIL_LEAD.get(), 1)
                .pattern("III")
                .pattern(" B ")
                .pattern("III")
                .define('I', ModItems.INGOT_LEAD.get())
                .define('B', ModBlocks.BLOCK_LEAD.get())
                .unlockedBy("has_lead_block", has.apply(ModBlocks.BLOCK_LEAD.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANVIL_MURKY.get(), 1)
                .pattern("UUU")
                .pattern("UAU")
                .pattern("UUU")
                .define('U', ModItems.UNDEFINED.get())
                .define('A', ModItems.ANVIL_STEEL.get())
                .unlockedBy("has_undefined", has.apply(ModItems.UNDEFINED.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_FRACTION_TOWER.get(), 1)
                .pattern("H")
                .pattern("G")
                .pattern("H")
                .define('H', ModItems.PLATE_WELDED_STEEL.get())
                .define('G', ModBlocks.STEEL_GRATE.get())
                .unlockedBy("has_welded_steel_plate", has.apply(ModItems.PLATE_WELDED_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FRACTION_SPACER.get(), 1)
                .pattern("BHB")
                .define('H', ModItems.SHELL_STEEL.get())
                .define('B', Blocks.IRON_BARS)
                .unlockedBy("has_steel_shell", has.apply(ModItems.SHELL_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_FURNACE_BRICK.get(), 1)
                .pattern("III")
                .pattern("I I")
                .pattern("BBB")
                .define('I', Items.BRICK)
                .define('B', Blocks.STONE)
                .unlockedBy("has_bricks", has.apply(Items.BRICK))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FURNACE_IRON.get(), 1)
                .pattern("III")
                .pattern("IFI")
                .pattern("BBB")
                .define('I', Items.IRON_INGOT)
                .define('F', Blocks.FURNACE)
                .define('B', Blocks.STONE_BRICKS)
                .unlockedBy("has_furnace", has.apply(Blocks.FURNACE.asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_MIXER.get(), 1)
                .pattern("PIP")
                .pattern("GCG")
                .pattern("PMP")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_DURA_STEEL.get())
                .define('G', Tags.Items.GLASS_PANES)
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('M', ModItems.MOTOR.get())
                .unlockedBy("has_motor", has.apply(ModItems.MOTOR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.FAN.get(), 1)
                .pattern("BPB")
                .pattern("PRP")
                .pattern("BPB")
                .define('B', ModItems.BOLT_STEEL.get())
                .define('P', ModItems.PLATE_IRON.get())
                .define('R', Items.REDSTONE)
                .unlockedBy("has_steel_bolt", has.apply(ModItems.BOLT_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_MUFFLER.get(), 16)
                .pattern("III")
                .pattern("IWI")
                .pattern("III")
                .define('I', ModItemTags.ANY_RUBBER_INGOT)
                .define('W', ItemTags.WOOL)
                .unlockedBy("has_rubber", hasTag(ModItemTags.ANY_RUBBER_INGOT))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_TEMPLATE.get(), 1)
                .pattern("WIW")
                .pattern("PCP")
                .pattern("WIW")
                .define('W', ModItems.WIRE_FINE_COPPER.get())
                .define('I', ModItems.PLATE_IRON.get())
                .define('C', ModItems.CIRCUIT_ANALOG.get())
                .define('P', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_analog_circuit", has.apply(ModItems.CIRCUIT_ANALOG.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_TEMPLATE.get(), 1)
                .pattern("WIW")
                .pattern("PCP")
                .pattern("WIW")
                .define('W', ModItems.WIRE_FINE_COPPER.get())
                .define('I', ModItemTags.ANY_PLASTIC_INGOT)
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .define('P', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_basic_circuit", has.apply(ModItems.CIRCUIT_BASIC.get()))
                .save(pWriter, MODID + ":upgrade_template_basic");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARC_ELECTRODE_GRAPHITE.get(), 1)
                .pattern("C")
                .pattern("T")
                .pattern("C")
                .define('C', ModItems.INGOT_GRAPHITE.get())
                .define('T', ModItems.BOLT_STEEL.get())
                .unlockedBy("has_graphite", has.apply(ModItems.INGOT_GRAPHITE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARC_ELECTRODE_GRAPHITE.get(), 1)
                .pattern("C")
                .pattern("T")
                .pattern("C")
                .define('C', ModItems.COKE_PETROLEUM.get())
                .define('T', ModItemTags.ANY_TAR)
                .unlockedBy("has_petcoke", has.apply(ModItems.COKE_PETROLEUM.get()))
                .save(pWriter, MODID + ":arc_electrode_graphite_petcoke");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARC_ELECTRODE_LANTHANIUM.get(), 1)
                .pattern("C")
                .pattern("T")
                .pattern("C")
                .define('C', ModItems.INGOT_LANTHANIUM.get())
                .define('T', Items.BRICK)
                .unlockedBy("has_lanthanium", has.apply(ModItems.INGOT_LANTHANIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARC_ELECTRODE_DESH.get(), 1)
                .pattern("C")
                .pattern("T")
                .pattern("C")
                .define('C', ModItems.INGOT_DESH.get())
                .define('T', ModItems.INGOT_TITANIUM.get())
                .unlockedBy("has_desh", has.apply(ModItems.INGOT_DESH.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARC_ELECTRODE_DESH.get(), 1)
                .pattern("C")
                .pattern("T")
                .pattern("C")
                .define('C', ModItems.INGOT_DESH.get())
                .define('T', ModItems.INGOT_TUNGSTEN.get())
                .unlockedBy("has_desh", has.apply(ModItems.INGOT_DESH.get()))
                .save(pWriter, MODID + ":arc_electrode_desh_tungsten");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARC_ELECTRODE_SATURNITE.get(), 1)
                .pattern("C")
                .pattern("T")
                .pattern("C")
                .define('C', ModItems.INGOT_SATURNITE.get())
                .define('T', ModItems.INGOT_NIOBIUM.get())
                .unlockedBy("has_saturnite", has.apply(ModItems.INGOT_SATURNITE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DETONATOR.get(), 1)
                .pattern("C")
                .pattern("S")
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .unlockedBy("has_basic_circuit", has.apply(ModItems.CIRCUIT_BASIC.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.DETONATOR_MULTI.get(), 1)
                .requires(ModItems.DETONATOR.get())
                .requires(ModItems.CIRCUIT_ADVANCED.get())
                .unlockedBy("has_detonator", has.apply(ModItems.DETONATOR.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.DETONATOR_LASER.get(), 1)
                .requires(ModItems.RANGEFINDER.get())
                .requires(ModItems.CIRCUIT_ADVANCED.get())
                .requires(ModItems.INGOT_RUBBER.get())
                .requires(ModItems.WIRE_DENSE_GOLD.get())
                .unlockedBy("has_rangefinder", has.apply(ModItems.RANGEFINDER.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.DETONATOR_DEADMAN.get(), 1)
                .requires(ModItems.DETONATOR.get())
                .requires(ModItems.DEFUSER.get())
                .requires(ModItems.DUCTTAPE.get())
                .unlockedBy("has_detonator", has.apply(ModItems.DETONATOR.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DETONATOR_DE.get(), 1)
                .pattern("T")
                .pattern("D")
                .pattern("T")
                .define('T', Blocks.TNT)
                .define('D', ModItems.DETONATOR_DEADMAN.get())
                .unlockedBy("has_deadman_detonator", has.apply(ModItems.DETONATOR_DEADMAN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY.get(), 1)
                .pattern("ESE")
                .pattern("SBS")
                .pattern("ESE")
                .define('E', ModItems.NUGGET_EUPHEMIUM.get())
                .define('S', ModItems.CELL_ANTI_SCHRABIDIUM.get())
                .define('B', ModBlocks.BLOCK_SCHRABIDIUM.get())
                .unlockedBy("has_anti_schrabidium", has.apply(ModItems.CELL_ANTI_SCHRABIDIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_COUNTER_RESONANT.get(), 1)
                .pattern("CTC")
                .pattern("TST")
                .pattern("CTC")
                .define('C', ModItems.PLATE_COMBINE_STEEL.get())
                .define('T', ModItems.INGOT_MAGNETIZED_TUNGSTEN.get())
                .define('S', ModItems.SINGULARITY.get())
                .unlockedBy("has_singularity", has.apply(ModItems.SINGULARITY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_SUPER_HEATED.get(), 1)
                .pattern("CTC")
                .pattern("TST")
                .pattern("CTC")
                .define('C', ModItems.PLATE_SATURNITE.get())
                .define('T', ModItems.POWDER_POWER.get())
                .define('S', ModItems.SINGULARITY.get())
                .unlockedBy("has_singularity", has.apply(ModItems.SINGULARITY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLACK_HOLE.get(), 1)
                .pattern("SSS")
                .pattern("SCS")
                .pattern("SSS")
                .define('C', ModItems.SINGULARITY.get())
                .define('S', ModItems.CRYSTAL_XEN.get())
                .unlockedBy("has_singularity", has.apply(ModItems.SINGULARITY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRYSTAL_XEN.get(), 1)
                .pattern("EEE")
                .pattern("EIE")
                .pattern("EEE")
                .define('E', ModItems.POWDER_POWER.get())
                .define('I', ModItems.INGOT_EUPHEMIUM.get())
                .unlockedBy("has_euphemium", has.apply(ModItems.INGOT_EUPHEMIUM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.FUSE.get(), 1)
                .requires(ModItems.PLATE_STEEL.get())
                .requires(ModItems.PLATE_POLYMER.get())
                .requires(ModItems.WIRE_FINE_TUNGSTEN.get())
                .unlockedBy("has_tungsten_wire", has.apply(ModItems.WIRE_FINE_TUNGSTEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLADES_STEEL.get(), 1)
                .pattern(" P ")
                .pattern("PIP")
                .pattern(" P ")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLADES_TITANIUM.get(), 1)
                .pattern(" P ")
                .pattern("PIP")
                .pattern(" P ")
                .define('P', ModItems.PLATE_TITANIUM.get())
                .define('I', ModItems.INGOT_TITANIUM.get())
                .unlockedBy("has_titanium_plate", has.apply(ModItems.PLATE_TITANIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLADES_DESH.get(), 1)
                .pattern(" P ")
                .pattern("PBP")
                .pattern(" P ")
                .define('P', ModItems.PLATE_DESH.get())
                .define('B', ModItems.BLADES_TITANIUM.get())
                .unlockedBy("has_titanium_blades", has.apply(ModItems.BLADES_TITANIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLADES_STEEL.get(), 1)
                .pattern("PIP")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.BLADES_STEEL.get())
                .unlockedBy("has_steel_blades", has.apply(ModItems.BLADES_STEEL.get()))
                .save(pWriter, MODID + ":blades_steel_repair");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLADES_TITANIUM.get(), 1)
                .pattern("PIP")
                .define('P', ModItems.PLATE_TITANIUM.get())
                .define('I', ModItems.BLADES_TITANIUM.get())
                .unlockedBy("has_titanium_blades", has.apply(ModItems.BLADES_TITANIUM.get()))
                .save(pWriter, MODID + ":blades_titanium_repair");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LASER_CRYSTAL_BISMUTH.get(), 1)
                .pattern("QUQ")
                .pattern("BCB")
                .pattern("QTQ")
                .define('Q', ModItems.GLASS_QUARTZ.get())
                .define('U', ModItems.INGOT_URANIUM.get())
                .define('T', ModItems.INGOT_TH232.get())
                .define('B', ModItems.NUGGET_BISMUTH.get())
                .define('C', ModItems.CRYSTAL_RARE.get())
                .unlockedBy("has_rare_crystal", has.apply(ModItems.CRYSTAL_RARE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LASER_CRYSTAL_CMB.get(), 1)
                .pattern("QBQ")
                .pattern("CSC")
                .pattern("QBQ")
                .define('Q', ModItems.GLASS_QUARTZ.get())
                .define('B', ModItems.INGOT_COMBINE_STEEL.get())
                .define('C', ModItems.INGOT_SCHRABIDATE.get())
                .define('S', ModItems.CELL_ANTI_SCHRABIDIUM.get())
                .unlockedBy("has_anti_schrabidium", has.apply(ModItems.CELL_ANTI_SCHRABIDIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LASER_CRYSTAL_DNT.get(), 1)
                .pattern("QDQ")
                .pattern("SBS")
                .pattern("QDQ")
                .define('Q', ModItems.GLASS_QUARTZ.get())
                .define('D', ModItems.INGOT_DINEUTRONIUM.get())
                .define('B', ModItems.EGG_BALEFIRE.get())
                .define('S', ModItems.POWDER_SPARK_MIX.get())
                .unlockedBy("has_dineutronium", has.apply(ModItems.INGOT_DINEUTRONIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LASER_CRYSTAL_DIGAMMA.get(), 1)
                .pattern("QUQ")
                .pattern("UEU")
                .pattern("QUQ")
                .define('Q', ModItems.GLASS_QUARTZ.get())
                .define('U', ModItems.UNDEFINED.get())
                .define('E', ModItems.INGOT_ELECTRONIUM.get())
                .unlockedBy("has_electronium", has.apply(ModItems.INGOT_ELECTRONIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LASER_CRYSTAL_CO2.get(), 1)
                .pattern("QDQ")
                .pattern("NCN")
                .pattern("QDQ")
                .define('Q', ModItems.GLASS_QUARTZ.get())
                .define('D', ModItems.INGOT_DESH.get())
                .define('N', ModItems.INGOT_NIOBIUM.get())
                .define('C', FluidTankIngredient.of(Fluids.CARBONDIOXIDE.get()))
                .unlockedBy("has_desh", has.apply(ModItems.INGOT_DESH.get()))
                .save(pWriter);

        Item[] bricks = {Items.BRICK, Items.NETHER_BRICK};

        for (Item brick : bricks) {
            String suffix = brick == Items.BRICK ? "brick" : "nether_brick";

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STAMP_STONE_FLAT.get(), 1)
                    .pattern("III")
                    .pattern("SSS")
                    .define('I', brick)
                    .define('S', Tags.Items.STONE)
                    .unlockedBy("has_brick", has.apply(brick))
                    .save(pWriter, MODID + ":stamp_stone_flat_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STAMP_IRON_FLAT.get(), 1)
                    .pattern("III")
                    .pattern("SSS")
                    .define('I', brick)
                    .define('S', Items.IRON_INGOT)
                    .unlockedBy("has_brick", has.apply(brick))
                    .save(pWriter, MODID + ":stamp_iron_flat_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STAMP_STEEL_FLAT.get(), 1)
                    .pattern("III")
                    .pattern("SSS")
                    .define('I', brick)
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_brick", has.apply(brick))
                    .save(pWriter, MODID + ":stamp_steel_flat_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STAMP_TITANIUM_FLAT.get(), 1)
                    .pattern("III")
                    .pattern("SSS")
                    .define('I', brick)
                    .define('S', ModItems.INGOT_TITANIUM.get())
                    .unlockedBy("has_brick", has.apply(brick))
                    .save(pWriter, MODID + ":stamp_titanium_flat_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STAMP_OBSIDIAN_FLAT.get(), 1)
                    .pattern("III")
                    .pattern("SSS")
                    .define('I', brick)
                    .define('S', Blocks.OBSIDIAN)
                    .unlockedBy("has_brick", has.apply(brick))
                    .save(pWriter, MODID + ":stamp_obsidian_flat_" + suffix);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STAMP_DESH_FLAT.get(), 1)
                    .pattern("BDB")
                    .pattern("DSD")
                    .pattern("BDB")
                    .define('B', brick)
                    .define('D', ModItems.INGOT_DESH.get())
                    .define('S', ModItems.INGOT_FERROURANIUM.get())
                    .unlockedBy("has_desh", has.apply(ModItems.INGOT_DESH.get()))
                    .save(pWriter, MODID + ":stamp_desh_flat_" + suffix);
        }

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.


             */


            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_STONE.get(), 4)
                    .pattern("FBF")
                    .pattern("BFB")
                    .pattern("FBF")
                    .define('F', Blocks.COBBLESTONE)
                    .define('B', Blocks.STONE)
                    .unlockedBy("has_cobblestone", has.apply(Items.COBBLESTONE))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_LIGHT.get(), 4)
                    .pattern("FBF")
                    .pattern("BFB")
                    .pattern("FBF")
                    .define('F', Blocks.OAK_FENCE)
                    .define('B', Blocks.BRICKS)
                    .unlockedBy("has_bricks", has.apply(Items.BRICK))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_ASBESTOS.get(), 2)
                    .pattern(" A ")
                    .pattern("ABA")
                    .pattern(" A ")
                    .define('B', ModBlocks.BRICK_LIGHT.get())
                    .define('A', ModItems.INGOT_ASBESTOS.get())
                    .unlockedBy("has_asbestos", has.apply(ModItems.INGOT_ASBESTOS.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CONCRETE.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.CONCRETE_SMOOTH.get())
                    .unlockedBy("has_concrete_smooth", has.apply(ModItems.CONCRETE_SMOOTH.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CONCRETE_PILLAR.get(), 6)
                    .pattern("CBC")
                    .pattern("CBC")
                    .pattern("CBC")
                    .define('C', ModBlocks.CONCRETE_SMOOTH.get())
                    .define('B', Blocks.IRON_BARS)
                    .unlockedBy("has_concrete_smooth", has.apply(ModItems.CONCRETE_SMOOTH.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_CONCRETE.get(), 4)
                    .pattern(" C ")
                    .pattern("CBC")
                    .pattern(" C ")
                    .define('C', ModBlocks.CONCRETE_SMOOTH.get())
                    .define('B', Items.CLAY_BALL)
                    .unlockedBy("has_concrete_smooth", has.apply(ModItems.CONCRETE_SMOOTH.get()))
                    .save(pWriter, MODID + ":brick_concrete_smooth");

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_CONCRETE.get(), 4)
                    .pattern(" C ")
                    .pattern("CBC")
                    .pattern(" C ")
                    .define('C', ModBlocks.CONCRETE.get())
                    .define('B', Items.CLAY_BALL)
                    .unlockedBy("has_concrete", has.apply(ModItems.CONCRETE.get()))
                    .save(pWriter, MODID + ":brick_concrete_regular");

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_CONCRETE_MOSSY.get(), 8)
                    .pattern("CCC")
                    .pattern("CVC")
                    .pattern("CCC")
                    .define('C', ModBlocks.BRICK_CONCRETE.get())
                    .define('V', Blocks.VINE)
                    .unlockedBy("has_concrete_bricks", has.apply(ModItems.BRICK_CONCRETE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_CONCRETE_CRACKED.get(), 6)
                    .pattern(" C ")
                    .pattern("C C")
                    .pattern(" C ")
                    .define('C', ModBlocks.BRICK_CONCRETE.get())
                    .unlockedBy("has_concrete_bricks", has.apply(ModItems.BRICK_CONCRETE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_CONCRETE_BROKEN.get(), 6)
                    .pattern(" C ")
                    .pattern("C C")
                    .pattern(" C ")
                    .define('C', ModBlocks.BRICK_CONCRETE_CRACKED.get())
                    .unlockedBy("has_cracked_concrete_bricks", has.apply(ModItems.BRICK_CONCRETE_CRACKED.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUCRETE.get(), 4)
                    .pattern("DD")
                    .pattern("DD")
                    .define('D', ModBlocks.DUCRETE_SMOOTH.get())
                    .unlockedBy("has_ducrete_smooth", has.apply(ModItems.DUCRETE_SMOOTH.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_DUCRETE.get(), 4)
                    .pattern("CDC")
                    .pattern("DLD")
                    .pattern("CDC")
                    .define('D', ModBlocks.DUCRETE_SMOOTH.get())
                    .define('C', Items.CLAY_BALL)
                    .define('L', ModItems.PLATE_LEAD.get())
                    .unlockedBy("has_ducrete_smooth", has.apply(ModItems.DUCRETE_SMOOTH.get()))
                    .save(pWriter, MODID + ":brick_ducrete_smooth");

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_DUCRETE.get(), 4)
                    .pattern("CDC")
                    .pattern("DLD")
                    .pattern("CDC")
                    .define('D', ModBlocks.DUCRETE.get())
                    .define('C', Items.CLAY_BALL)
                    .define('L', ModItems.PLATE_LEAD.get())
                    .unlockedBy("has_ducrete", has.apply(ModItems.DUCRETE.get()))
                    .save(pWriter, MODID + ":brick_ducrete_regular");

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_OBSIDIAN.get(), 4)
                    .pattern("FBF")
                    .pattern("BFB")
                    .pattern("FBF")
                    .define('F', Blocks.IRON_BARS)
                    .define('B', Blocks.OBSIDIAN)
                    .unlockedBy("has_obsidian", has.apply(Items.OBSIDIAN))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.METEOR_POLISHED.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.BLOCK_METEOR_BROKEN.get())
                    .unlockedBy("has_meteor", has.apply(ModItems.BLOCK_METEOR_BROKEN.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.METEOR_BRICK.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.METEOR_POLISHED.get())
                    .unlockedBy("has_meteor_polished", has.apply(ModItems.METEOR_POLISHED.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.METEOR_BRICK_MOSSY.get(), 8)
                    .pattern("CCC")
                    .pattern("CVC")
                    .pattern("CCC")
                    .define('C', ModBlocks.METEOR_BRICK.get())
                    .define('V', Blocks.VINE)
                    .unlockedBy("has_meteor_brick", has.apply(ModItems.METEOR_BRICK.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.METEOR_BRICK_CRACKED.get(), 6)
                    .pattern(" C ")
                    .pattern("C C")
                    .pattern(" C ")
                    .define('C', ModBlocks.METEOR_BRICK.get())
                    .unlockedBy("has_meteor_brick", has.apply(ModItems.METEOR_BRICK.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.METEOR_BATTERY.get(), 1)
                    .pattern("MSM")
                    .pattern("MWM")
                    .pattern("MSM")
                    .define('M', ModBlocks.METEOR_POLISHED.get())
                    .define('S', ModBlocks.BLOCK_STARMETAL.get())
                    .define('W', ModItems.WIRE_FINE_SCHRABIDIUM.get())
                    .unlockedBy("has_schrabidium_wire", has.apply(ModItems.WIRE_FINE_SCHRABIDIUM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TILE_LAB.get(), 4)
                    .pattern("CBC")
                    .pattern("CBC")
                    .pattern("CBC")
                    .define('C', Items.BRICK)
                    .define('B', ModItems.INGOT_ASBESTOS.get())
                    .unlockedBy("has_asbestos", has.apply(ModItems.INGOT_ASBESTOS.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TILE_LAB_CRACKED.get(), 6)
                    .pattern(" C ")
                    .pattern("C C")
                    .pattern(" C ")
                    .define('C', ModBlocks.TILE_LAB.get())
                    .unlockedBy("has_lab_tile", has.apply(ModItems.TILE_LAB.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TILE_LAB_BROKEN.get(), 6)
                    .pattern(" C ")
                    .pattern("C C")
                    .pattern(" C ")
                    .define('C', ModBlocks.TILE_LAB_CRACKED.get())
                    .unlockedBy("has_cracked_lab_tile", has.apply(ModItems.TILE_LAB_CRACKED.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ASPHALT_LIGHT.get(), 1)
                    .requires(ModBlocks.ASPHALT.get())
                    .requires(Items.GLOWSTONE_DUST)
                    .unlockedBy("has_asphalt", has.apply(ModItems.ASPHALT.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ASPHALT.get(), 1)
                    .requires(ModBlocks.ASPHALT_LIGHT.get())
                    .unlockedBy("has_asphalt_light", has.apply(ModItems.ASPHALT_LIGHT.get()))
                    .save(pWriter);

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            RegistryObject<Block>[] concreteColors = new RegistryObject[]{
                    ModBlocks.CONCRETE_COLORED_WHITE,
                    ModBlocks.CONCRETE_COLORED_ORANGE,
                    ModBlocks.CONCRETE_COLORED_MAGENTA,
                    ModBlocks.CONCRETE_COLORED_LIGHT_BLUE,
                    ModBlocks.CONCRETE_COLORED_YELLOW,
                    ModBlocks.CONCRETE_COLORED_LIME,
                    ModBlocks.CONCRETE_COLORED_PINK,
                    ModBlocks.CONCRETE_COLORED_GRAY,
                    ModBlocks.CONCRETE_COLORED_LIGHT_GRAY,
                    ModBlocks.CONCRETE_COLORED_CYAN,
                    ModBlocks.CONCRETE_COLORED_PURPLE,
                    ModBlocks.CONCRETE_COLORED_BLUE,
                    ModBlocks.CONCRETE_COLORED_BROWN,
                    ModBlocks.CONCRETE_COLORED_GREEN,
                    ModBlocks.CONCRETE_COLORED_RED,
                    ModBlocks.CONCRETE_COLORED_BLACK
            };

            DyeColor[] concreteDyes = {
                    DyeColor.WHITE,
                    DyeColor.ORANGE,
                    DyeColor.MAGENTA,
                    DyeColor.LIGHT_BLUE,
                    DyeColor.YELLOW,
                    DyeColor.LIME,
                    DyeColor.PINK,
                    DyeColor.GRAY,
                    DyeColor.LIGHT_GRAY,
                    DyeColor.CYAN,
                    DyeColor.PURPLE,
                    DyeColor.BLUE,
                    DyeColor.BROWN,
                    DyeColor.GREEN,
                    DyeColor.RED,
                    DyeColor.BLACK
            };

            for (int i = 0; i < concreteColors.length; i++) {
                DyeItem dye = DyeItem.byColor(concreteDyes[i]);

                ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, concreteColors[i].get(), 8)
                        .pattern("CCC")
                        .pattern("CDC")
                        .pattern("CCC")
                        .define('C', ModBlocks.CONCRETE_SMOOTH.get())
                        .define('D', dye)
                        .unlockedBy("has_concrete_smooth", has.apply(ModItems.CONCRETE_SMOOTH.get()))
                        .save(pWriter);
            }

            RegistryObject<Block>[] extendedConcreteColors = new RegistryObject[]{
                    ModBlocks.CONCRETE_COLORED_EXT_MACHINE,
                    ModBlocks.CONCRETE_COLORED_EXT_MACHINE_STRIPE,
                    ModBlocks.CONCRETE_COLORED_EXT_INDIGO,
                    ModBlocks.CONCRETE_COLORED_EXT_PURPLE,
                    ModBlocks.CONCRETE_COLORED_EXT_PINK,
                    ModBlocks.CONCRETE_COLORED_EXT_HAZARD,
                    ModBlocks.CONCRETE_COLORED_EXT_SAND,
                    ModBlocks.CONCRETE_COLORED_EXT_BRONZE
            };

            for (RegistryObject<Block> colored : concreteColors) {
                ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CONCRETE_SMOOTH.get(), 1)
                        .requires(colored.get())
                        .unlockedBy("has_colored_concrete", has.apply(colored.get().asItem()))
                        .save(pWriter, MODID + ":concrete_smooth_from_" + Objects.requireNonNull(colored.getId()).getPath());
            }

            for (RegistryObject<Block> colored : extendedConcreteColors) {
                ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CONCRETE_SMOOTH.get(), 1)
                        .requires(colored.get())
                        .unlockedBy("has_colored_concrete", has.apply(colored.get().asItem()))
                        .save(pWriter, MODID + ":concrete_smooth_from_" + Objects.requireNonNull(colored.getId()).getPath());
            }

            RegistryObject<Block>[] plateColors = new RegistryObject[]{
                    ModBlocks.PLATEMETAL_BLACK,
                    ModBlocks.PLATEMETAL_WHITE,
                    ModBlocks.PLATEMETAL_RED,
                    ModBlocks.PLATEMETAL_GREEN,
                    ModBlocks.PLATEMETAL_LIGHT_GRAY,
                    ModBlocks.PLATEMETAL_BLUE,
                    ModBlocks.PLATEMETAL_PURPLE,
                    ModBlocks.PLATEMETAL_CYAN,
                    ModBlocks.PLATEMETAL_PINK,
                    ModBlocks.PLATEMETAL_LIME,
                    ModBlocks.PLATEMETAL_YELLOW,
                    ModBlocks.PLATEMETAL_LIGHT_BLUE,
                    ModBlocks.PLATEMETAL_MAGENTA,
                    ModBlocks.PLATEMETAL_ORANGE
            };

            DyeColor[] plateDyes = {
                    DyeColor.BLACK,
                    DyeColor.WHITE,
                    DyeColor.RED,
                    DyeColor.GREEN,
                    DyeColor.LIGHT_GRAY,
                    DyeColor.BLUE,
                    DyeColor.PURPLE,
                    DyeColor.CYAN,
                    DyeColor.PINK,
                    DyeColor.LIME,
                    DyeColor.YELLOW,
                    DyeColor.LIGHT_BLUE,
                    DyeColor.MAGENTA,
                    DyeColor.ORANGE
            };

            for (int i = 0; i < plateColors.length; i++) {
                DyeItem dye = DyeItem.byColor(plateDyes[i]);

                ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, plateColors[i].get(), 8)
                        .pattern("PPP")
                        .pattern("PDP")
                        .pattern("PPP")
                        .define('P', ModBlocks.PLATEMETAL_BASE.get())
                        .define('D', dye)
                        .unlockedBy("has_platemetal", has.apply(ModBlocks.PLATEMETAL_BASE.get().asItem()))
                        .save(pWriter);
            }

            for (RegistryObject<Block> colored : plateColors) {
                ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.PLATEMETAL_BASE.get(), 1)
                        .requires(colored.get())
                        .unlockedBy("has_colored_platemetal", has.apply(colored.get().asItem()))
                        .save(pWriter, MODID + ":platemetal_base_from_" + Objects.requireNonNull(colored.getId()).getPath());
            }

            RegistryObject<Block>[] extendedConcrete = new RegistryObject[]{
                    ModBlocks.CONCRETE_COLORED_EXT_MACHINE,
                    ModBlocks.CONCRETE_COLORED_EXT_MACHINE_STRIPE,
                    ModBlocks.CONCRETE_COLORED_EXT_INDIGO,
                    ModBlocks.CONCRETE_COLORED_EXT_PURPLE,
                    ModBlocks.CONCRETE_COLORED_EXT_PINK,
                    ModBlocks.CONCRETE_COLORED_EXT_HAZARD,
                    ModBlocks.CONCRETE_COLORED_EXT_SAND,
                    ModBlocks.CONCRETE_COLORED_EXT_BRONZE
            };

            Item[][] dyePairs = {
                    {Items.BROWN_DYE, Items.GRAY_DYE},
                    {Items.BROWN_DYE, Items.BLACK_DYE},
                    {Items.BLUE_DYE, Items.PURPLE_DYE},
                    {Items.PURPLE_DYE, Items.PURPLE_DYE},
                    {Items.PINK_DYE, Items.RED_DYE},
                    {Items.YELLOW_DYE, Items.BLACK_DYE},
                    {Items.YELLOW_DYE, Items.GRAY_DYE},
                    {Items.ORANGE_DYE, Items.BROWN_DYE}
            };

            for (int i = 0; i < extendedConcrete.length; i++) {
                ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, extendedConcrete[i].get(), 6)
                        .pattern("CCC")
                        .pattern("1 2")
                        .pattern("CCC")
                        .define('C', ModBlocks.CONCRETE_SMOOTH.get())
                        .define('1', dyePairs[i][0])
                        .define('2', dyePairs[i][1])
                        .unlockedBy("has_concrete_smooth", has.apply(ModItems.CONCRETE_SMOOTH.get()))
                        .save(pWriter);
            }

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LIGHTSTONE_UNREFINED.get(), 4)
                    .requires(Blocks.STONE, 3)
                    .requires(ModItems.POWDER_LIMESTONE.get())
                    .unlockedBy("has_limestone", has.apply(ModItems.POWDER_LIMESTONE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LIGHTSTONE_TILE.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.LIGHTSTONE_UNREFINED.get())
                    .unlockedBy("has_lightstone", has.apply(ModItems.LIGHTSTONE_UNREFINED.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LIGHTSTONE_BRICKS.get(), 4)
                    .pattern("CC")
                    .pattern("CC")
                    .define('C', ModBlocks.LIGHTSTONE_TILE.get())
                    .unlockedBy("has_lightstone_tile", has.apply(ModItems.LIGHTSTONE_TILE.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LIGHTSTONE_BRICKS_CHISELED.get(), 1)
                    .requires(ModBlocks.LIGHTSTONE_BRICKS.get())
                    .unlockedBy("has_lightstone_bricks", has.apply(ModItems.LIGHTSTONE_BRICKS.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LIGHTSTONE_CHISELED.get(), 1)
                    .requires(ModBlocks.LIGHTSTONE_UNREFINED.get())
                    .unlockedBy("has_lightstone", has.apply(ModItems.LIGHTSTONE_UNREFINED.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_BRICK.get(), 4)
                    .pattern("FBF")
                    .pattern("BFB")
                    .pattern("FBF")
                    .define('F', Blocks.IRON_BARS)
                    .define('B', ModBlocks.BRICK_CONCRETE.get())
                    .unlockedBy("has_concrete_bricks", has.apply(ModItems.BRICK_CONCRETE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRICK_COMPOUND.get(), 4)
                    .pattern("FBF")
                    .pattern("BTB")
                    .pattern("FBF")
                    .define('F', ModItems.BOLT_STEEL.get())
                    .define('B', ModBlocks.REINFORCED_BRICK.get())
                    .define('T', ModItemTags.ANY_TAR)
                    .unlockedBy("has_reinforced_bricks", has.apply(ModItems.REINFORCED_BRICK.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_GLASS.get(), 4)
                    .pattern("FBF")
                    .pattern("BFB")
                    .pattern("FBF")
                    .define('F', Blocks.IRON_BARS)
                    .define('B', Blocks.GLASS)
                    .unlockedBy("has_glass", has.apply(Blocks.GLASS.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_GLASS_PANE.get(), 16)
                    .pattern("GGG")
                    .pattern("GGG")
                    .define('G', ModBlocks.REINFORCED_GLASS.get())
                    .unlockedBy("has_reinforced_glass", has.apply(ModItems.REINFORCED_GLASS.get()))
                    .save(pWriter);

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_LIGHT.get(), 1)
                    .pattern("FFF")
                    .pattern("FBF")
                    .pattern("FFF")
                    .define('F', Blocks.IRON_BARS)
                    .define('B', Blocks.GLOWSTONE)
                    .unlockedBy("has_glowstone", has.apply(Blocks.GLOWSTONE.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_LAMP.get(), 1)
                    .pattern("FFF")
                    .pattern("FBF")
                    .pattern("FFF")
                    .define('F', Blocks.IRON_BARS)
                    .define('B', Blocks.REDSTONE_LAMP)
                    .unlockedBy("has_redstone_lamp", has.apply(Blocks.REDSTONE_LAMP.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_SAND.get(), 4)
                    .pattern("FBF")
                    .pattern("BFB")
                    .pattern("FBF")
                    .define('F', Blocks.IRON_BARS)
                    .define('B', Blocks.SANDSTONE)
                    .unlockedBy("has_sandstone", has.apply(Blocks.SANDSTONE.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LANTERN.get(), 1)
                    .pattern("PGP")
                    .pattern(" S ")
                    .pattern(" S ")
                    .define('P', ModItemTags.ANY_GLASS_PANES)
                    .define('G', Items.GLOWSTONE_DUST)
                    .define('S', ModItems.STEEL_BEAM.get())
                    .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SPOTLIGHT_INCANDESCENT_ITEM.get(), 8)
                    .pattern("G")
                    .pattern("T")
                    .pattern("I")
                    .define('G', ModItemTags.ANY_GLASS_PANES)
                    .define('T', ModItems.WIRE_FINE_TUNGSTEN.get())
                    .define('I', Items.IRON_INGOT)
                    .unlockedBy("has_tungsten_wire", has.apply(ModItems.WIRE_FINE_TUNGSTEN.get()))
                    .save(pWriter);

            for (DyeColor color : DyeColor.values()) {
                var sources = new java.util.ArrayList<net.minecraft.world.level.ItemLike>();
                sources.add(ModItems.SPOTLIGHT_INCANDESCENT_ITEM.get());
                sources.add(ModItems.SPOTLIGHT_INCANDESCENT_OFF_ITEM.get());
                ModItems.COLORED_LAMP_ITEMS.forEach((other, lamp) -> {
                    if (other != color) sources.add(lamp.get());
                });
                ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.COLORED_LAMP_ITEMS.get(color).get())
                        .requires(Ingredient.of(sources.toArray(net.minecraft.world.level.ItemLike[]::new)))
                        .requires(DyeItem.byColor(color))
                        .unlockedBy("has_lamp", has.apply(ModItems.SPOTLIGHT_INCANDESCENT_ITEM.get()))
                        .save(pWriter);
            }

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SPOTLIGHT_FLUORO_ITEM.get(), 8)
                    .pattern("G")
                    .pattern("M")
                    .pattern("A")
                    .define('G', ModItemTags.ANY_GLASS_PANES)
                    .define('M', ModItems.INGOT_MERCURY.get())
                    .define('A', ModItems.PLATE_ALUMINIUM.get())
                    .unlockedBy("has_mercury", has.apply(ModItems.INGOT_MERCURY.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SPOTLIGHT_HALOGEN_ITEM.get(), 8)
                    .pattern("G")
                    .pattern("B")
                    .pattern("S")
                    .define('G', ModItemTags.ANY_GLASS_PANES)
                    .define('B', ModItems.POWDER_BROMINE.get())
                    .define('S', ModItems.PLATE_STEEL.get())
                    .unlockedBy("has_bromine", has.apply(ModItems.POWDER_BROMINE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.FLOODLIGHT_ITEM.get(), 2)
                    .pattern("CSC")
                    .pattern("TST")
                    .pattern("G G")
                    .define('C', ModItems.CIRCUIT_CAPACITOR.get())
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('T', ModItems.COIL_TUNGSTEN.get())
                    .define('G', ModItemTags.ANY_GLASS_PANES)
                    .unlockedBy("has_tungsten_coil", has.apply(ModItems.COIL_TUNGSTEN.get()))
                    .save(pWriter);

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE.get(), 16)
                    .pattern("AIA")
                    .pattern("I I")
                    .pattern("AIA")
                    .define('A', ModItems.WIRE_FINE_STEEL.get())
                    .define('I', Items.IRON_INGOT)
                    .unlockedBy("has_steel_wire", has.apply(ModItems.WIRE_FINE_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE_FIRE.get(), 8)
                    .pattern("BBB")
                    .pattern("BIB")
                    .pattern("BBB")
                    .define('B', ModItems.BARBED_WIRE.get())
                    .define('I', ModItems.POWDER_RED_PHOSPHORUS.get())
                    .unlockedBy("has_barbed_wire", has.apply(ModItems.BARBED_WIRE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE_POISON.get(), 8)
                    .pattern("BBB")
                    .pattern("BIB")
                    .pattern("BBB")
                    .define('B', ModItems.BARBED_WIRE.get())
                    .define('I', ModItems.POWDER_POISON.get())
                    .unlockedBy("has_barbed_wire", has.apply(ModItems.BARBED_WIRE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE_ACID.get(), 8)
                    .pattern("BBB")
                    .pattern("BIB")
                    .pattern("BBB")
                    .define('B', ModItems.BARBED_WIRE.get())
                    .define('I', FluidTankIngredient.of(Fluids.PEROXIDE.get()))
                    .unlockedBy("has_barbed_wire", has.apply(ModItems.BARBED_WIRE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE_WITHER.get(), 8)
                    .pattern("BBB")
                    .pattern("BIB")
                    .pattern("BBB")
                    .define('B', ModItems.BARBED_WIRE.get())
                    .define('I', Items.WITHER_SKELETON_SKULL)
                    .unlockedBy("has_barbed_wire", has.apply(ModItems.BARBED_WIRE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE_ULTRA_DEATH.get(), 4)
                    .pattern("BCB")
                    .pattern("CIC")
                    .pattern("BCB")
                    .define('B', ModItems.BARBED_WIRE.get())
                    .define('C', ModItems.POWDER_YELLOWCAKE.get())
                    .define('I', ModItems.NUCLEAR_WASTE.get())
                    .unlockedBy("has_barbed_wire", has.apply(ModItems.BARBED_WIRE.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.SANDBAGS.get(), 4)
                    .requires(ModItems.PLATE_POLYMER.get())
                    .requires(ModItemTags.ANY_SAND)
                    .requires(ModItemTags.ANY_SAND)
                    .requires(ModItemTags.ANY_SAND)
                    .unlockedBy("has_polymer_plate", has.apply(ModItems.PLATE_POLYMER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TAPE_RECORDER.get(), 4)
                    .pattern("TST")
                    .pattern("SSS")
                    .define('T', ModItems.INGOT_TUNGSTEN.get())
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_POLES.get(), 16)
                    .pattern("S S")
                    .pattern("SSS")
                    .pattern("S S")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.POLE_TOP.get(), 1)
                    .pattern("T T")
                    .pattern("TRT")
                    .pattern("BBB")
                    .define('T', ModItems.INGOT_TUNGSTEN.get())
                    .define('B', ModItems.INGOT_BERYLLIUM.get())
                    .define('R', ModItems.INGOT_RED_COPPER.get())
                    .unlockedBy("has_beryllium", has.apply(ModItems.INGOT_BERYLLIUM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.POLE_SATELLITE_RECEIVER.get(), 1)
                    .pattern("SS ")
                    .pattern("SCR")
                    .pattern("SS ")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                    .define('R', ModItems.WIRE_FINE_RED_COPPER.get())
                    .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_BEAM.get(), 8)
                    .pattern("S")
                    .pattern("S")
                    .pattern("S")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_WALL.get(), 4)
                    .pattern("SSS")
                    .pattern("SSS")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.STEEL_CORNER.get(), 1)
                    .requires(ModItems.STEEL_WALL.get())
                    .requires(ModItems.STEEL_WALL.get())
                    .unlockedBy("has_steel_wall", has.apply(ModItems.STEEL_WALL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_ROOF.get(), 2)
                    .pattern("SSS")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_SCAFFOLD_STEEL.get(), 8)
                    .pattern("SSS")
                    .pattern(" S ")
                    .pattern("SSS")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_BEAM.get(), 8)
                    .pattern("S")
                    .pattern("S")
                    .pattern("S")
                    .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                    .unlockedBy("has_steel_scaffold", has.apply(ModItems.STEEL_SCAFFOLD_STEEL.get()))
                    .save(pWriter, MODID + ":steel_beam_from_scaffold");

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_CHAIN.get(), 8)
                    .pattern("S")
                    .pattern("S")
                    .pattern("S")
                    .define('S', ModItems.STEEL_BEAM.get())
                    .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_GRATE.get(), 4)
                    .pattern("SS")
                    .pattern("SS")
                    .define('S', ModItems.STEEL_BEAM.get())
                    .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_GRATE_WIDE.get(), 4)
                    .pattern("SS")
                    .define('S', ModItems.STEEL_GRATE.get())
                    .unlockedBy("has_steel_grate", has.apply(ModItems.STEEL_GRATE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_GRATE.get(), 1)
                    .pattern("SS")
                    .define('S', ModItems.STEEL_GRATE_WIDE.get())
                    .unlockedBy("has_steel_grate_wide", has.apply(ModItems.STEEL_GRATE_WIDE.get()))
                    .save(pWriter, MODID + ":steel_grate_from_wide");

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.REBAR_ITEM.get(), 8)
                    .pattern("BB")
                    .pattern("BB")
                    .define('B', ModItems.BOLT_STEEL.get())
                    .unlockedBy("has_steel_bolt", has.apply(ModItems.BOLT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_SCAFFOLD_STEEL.get(), 8)
                    .pattern("SSS")
                    .pattern("SDS")
                    .pattern("SSS")
                    .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                    .define('D', Items.GRAY_DYE)
                    .unlockedBy("has_steel_scaffold", has.apply(ModItems.STEEL_SCAFFOLD_STEEL.get()))
                    .save(pWriter, MODID + ":steel_scaffold_gray");

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_SCAFFOLD_RED.get(), 8)
                    .pattern("SSS")
                    .pattern("SDS")
                    .pattern("SSS")
                    .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                    .define('D', Items.RED_DYE)
                    .unlockedBy("has_steel_scaffold", has.apply(ModItems.STEEL_SCAFFOLD_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_SCAFFOLD_WHITE.get(), 8)
                    .pattern("SSS")
                    .pattern("SDS")
                    .pattern("SSS")
                    .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                    .define('D', Items.WHITE_DYE)
                    .unlockedBy("has_steel_scaffold", has.apply(ModItems.STEEL_SCAFFOLD_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STEEL_SCAFFOLD_YELLOW.get(), 8)
                    .pattern("SSS")
                    .pattern("SDS")
                    .pattern("SSS")
                    .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                    .define('D', Items.YELLOW_DYE)
                    .unlockedBy("has_steel_scaffold", has.apply(ModItems.STEEL_SCAFFOLD_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.WOOD_BARRIER.get(), 8)
                    .pattern("SFS")
                    .pattern("SFS")
                    .define('S', ItemTags.WOODEN_SLABS)
                    .define('F', Blocks.OAK_FENCE)
                    .unlockedBy("has_oak_fence", has.apply(Blocks.OAK_FENCE.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.WOOD_STRUCTURE_ROOF.get(), 16)
                    .pattern("SSS")
                    .pattern("F F")
                    .define('S', ItemTags.WOODEN_SLABS)
                    .define('F', Blocks.OAK_FENCE)
                    .unlockedBy("has_oak_fence", has.apply(Blocks.OAK_FENCE.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.WOOD_STRUCTURE_CEILING.get(), 16)
                    .pattern("F F")
                    .pattern("SSS")
                    .define('S', ItemTags.WOODEN_SLABS)
                    .define('F', Blocks.OAK_FENCE)
                    .unlockedBy("has_oak_fence", has.apply(Blocks.OAK_FENCE.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.WOOD_STRUCTURE_SCAFFOLD.get(), 4)
                    .pattern("SSS")
                    .pattern("F F")
                    .pattern("F F")
                    .define('S', ItemTags.WOODEN_SLABS)
                    .define('F', Blocks.OAK_FENCE)
                    .unlockedBy("has_oak_fence", has.apply(Blocks.OAK_FENCE.asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SAT_DOCK.get(), 1)
                    .pattern("SSS")
                    .pattern("PCP")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                    .define('C', ModItems.CRATE_IRON_ITEM.get())
                    .unlockedBy("has_iron_crate", has.apply(ModItems.CRATE_IRON_ITEM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOOK_GUIDE.get(), 1)
                    .pattern("IBI")
                    .pattern("LBL")
                    .pattern("IBI")
                    .define('B', Items.BOOK)
                    .define('I', Items.BLACK_DYE)
                    .define('L', Items.BLUE_DYE)
                    .unlockedBy("has_book", has.apply(Items.BOOK))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.RAIL_WOOD.get(), 16)
                    .pattern("S S")
                    .pattern("SRS")
                    .pattern("S S")
                    .define('S', Items.STICK)
                    .define('R', ModItems.PLANT_ITEM_ROPE.get())
                    .unlockedBy("has_rope", has.apply(ModItems.PLANT_ITEM_ROPE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.RAIL_NARROW.get(), 64)
                    .pattern("S S")
                    .pattern("S S")
                    .pattern("S S")
                    .define('S', ModItems.STEEL_BEAM.get())
                    .unlockedBy("has_steel_beam", has.apply(ModItems.STEEL_BEAM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.RAIL_HIGHSPEED.get(), 16)
                    .pattern("S S")
                    .pattern("SIS")
                    .pattern("S S")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .define('I', ModItems.PLATE_IRON.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.BOMB_MULTI.get(), 1)
                    .pattern("AAD")
                    .pattern("CHF")
                    .pattern("AAD")
                    .define('A', ModItems.WIRE_FINE_ALUMINIUM.get())
                    .define('C', ModItems.CIRCUIT_BASIC.get())
                    .define('H', ModItems.SHELL_ALUMINIUM.get())
                    .define('F', ModItems.FINS_QUAD_TITANIUM.get())
                    .define('D', Items.WHITE_DYE)
                    .unlockedBy("has_aluminium_shell", has.apply(ModItems.SHELL_ALUMINIUM.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.POWDER_POISON.get(), 4)
                    .requires(Items.SPIDER_EYE)
                    .requires(Items.REDSTONE)
                    .requires(Items.QUARTZ)
                    .unlockedBy("has_spider_eye", has.apply(Items.SPIDER_EYE))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PELLET_GAS.get(), 2)
                    .requires(Items.WATER_BUCKET)
                    .requires(Items.GLOWSTONE_DUST)
                    .requires(ModItems.PLATE_STEEL.get())
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLAME_PONY.get(), 1)
                    .pattern(" O ")
                    .pattern("DPD")
                    .pattern(" O ")
                    .define('D', Items.PINK_DYE)
                    .define('O', Items.YELLOW_DYE)
                    .define('P', Items.PAPER)
                    .unlockedBy("has_paper", has.apply(Items.PAPER))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLAME_CONSPIRACY.get(), 1)
                    .pattern(" S ")
                    .pattern("STS")
                    .pattern(" S ")
                    .define('S', FluidTankIngredient.of(Fluids.KEROSENE.get()))
                    .define('T', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLAME_POLITICS.get(), 1)
                    .pattern(" I ")
                    .pattern("IPI")
                    .pattern(" I ")
                    .define('P', Items.PAPER)
                    .define('I', Items.BLACK_DYE)
                    .unlockedBy("has_paper", has.apply(Items.PAPER))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLAME_OPINION.get(), 1)
                    .pattern(" R ")
                    .pattern("RPR")
                    .pattern(" R ")
                    .define('P', Items.PAPER)
                    .define('R', Items.RED_DYE)
                    .unlockedBy("has_paper", has.apply(Items.PAPER))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SOLID_FUEL_PRESTO.get(), 1)
                    .pattern(" P ")
                    .pattern("SRS")
                    .pattern(" P ")
                    .define('P', Items.PAPER)
                    .define('S', ModItems.SOLID_FUEL.get())
                    .define('R', Items.REDSTONE)
                    .unlockedBy("has_solid_fuel", has.apply(ModItems.SOLID_FUEL.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SOLID_FUEL_PRESTO_TRIPLET.get(), 1)
                    .requires(ModItems.SOLID_FUEL_PRESTO.get())
                    .requires(ModItems.SOLID_FUEL_PRESTO.get())
                    .requires(ModItems.SOLID_FUEL_PRESTO.get())
                    .requires(ModItems.BALL_DYNAMITE.get())
                    .unlockedBy("has_solid_fuel_presto", has.apply(ModItems.SOLID_FUEL_PRESTO.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SOLID_FUEL_PRESTO_BF.get(), 1)
                    .pattern(" P ")
                    .pattern("SRS")
                    .pattern(" P ")
                    .define('P', Items.PAPER)
                    .define('S', ModItems.SOLID_FUEL_BF.get())
                    .define('R', Items.REDSTONE)
                    .unlockedBy("has_solid_fuel_bf", has.apply(ModItems.SOLID_FUEL_BF.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SOLID_FUEL_PRESTO_TRIPLET_BF.get(), 1)
                    .requires(ModItems.SOLID_FUEL_PRESTO_BF.get())
                    .requires(ModItems.SOLID_FUEL_PRESTO_BF.get())
                    .requires(ModItems.SOLID_FUEL_PRESTO_BF.get())
                    .requires(ModItems.INGOT_C4.get())
                    .unlockedBy("has_solid_fuel_presto_bf", has.apply(ModItems.SOLID_FUEL_PRESTO_BF.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.FLAME_WAR.get(), 1)
                    .pattern("WHW")
                    .pattern("CTP")
                    .pattern("WOW")
                    .define('W', ItemTags.PLANKS)
                    .define('T', Blocks.TNT)
                    .define('H', ModItems.FLAME_PONY.get())
                    .define('C', ModItems.FLAME_CONSPIRACY.get())
                    .define('P', ModItems.FLAME_POLITICS.get())
                    .define('O', ModItems.FLAME_OPINION.get())
                    .unlockedBy("has_flame_pony", has.apply(ModItems.FLAME_PONY.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.DET_CORD.get(), 4)
                    .pattern(" P ")
                    .pattern("PGP")
                    .pattern(" P ")
                    .define('P', Items.PAPER)
                    .define('G', Items.GUNPOWDER)
                    .unlockedBy("has_gunpowder", has.apply(Items.GUNPOWDER))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.TNT_NTM.get())
                    .pattern("DDD")
                    .pattern("DSD")
                    .pattern("DDD")
                    .define('D', ModItems.STICK_TNT.get())
                    .define('S', ModItems.SAFETY_FUSE.get())
                    .unlockedBy("has_stick_tnt", has.apply(ModItems.STICK_TNT.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.DET_CHARGE.get(), 1)
                    .pattern("PDP")
                    .pattern("DTD")
                    .pattern("PDP")
                    .define('P', ModItems.PLATE_STEEL.get())
                    .define('D', ModItems.DET_CORD.get())
                    .define('T', ModItemTags.ANY_PLASTIC_EXPLOSIVE)
                    .unlockedBy("has_det_cord", has.apply(ModItems.DET_CORD.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.DET_NUKE.get(), 1)
                    .pattern("PFP")
                    .pattern("DCD")
                    .pattern("PFP")
                    .define('P', ModItems.NEUTRON_REFLECTOR.get())
                    .define('D', ModItems.DET_CHARGE.get())
                    .define('C', ModItems.MAN_CORE.get())
                    .define('F', ModItems.CIRCUIT_CONTROLLER.get())
                    .unlockedBy("has_man_core", has.apply(ModItems.MAN_CORE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DET_MINER.get(), 4)
                    .pattern("FFF")
                    .pattern("ITI")
                    .pattern("ITI")
                    .define('F', Items.FLINT)
                    .define('I', ModItems.PLATE_IRON.get())
                    .define('T', ModItems.BALL_DYNAMITE.get())
                    .unlockedBy("has_dynamite", has.apply(ModItems.BALL_DYNAMITE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DET_MINER.get(), 12)
                    .pattern("FFF")
                    .pattern("ITI")
                    .pattern("ITI")
                    .define('F', Items.FLINT)
                    .define('I', ModItems.PLATE_STEEL.get())
                    .define('T', ModItemTags.ANY_PLASTIC_EXPLOSIVE)
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter, MODID + ":det_miner_steel");

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.EMP_BOMB.get(), 1)
                    .pattern("LML")
                    .pattern("LCL")
                    .pattern("LML")
                    .define('L', ModItems.PLATE_LEAD.get())
                    .define('M', ModItems.MAGNETRON.get())
                    .define('C', ModItems.CIRCUIT_ADVANCED.get())
                    .unlockedBy("has_magnetron", has.apply(ModItems.MAGNETRON.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.CHARGE_DYNAMITE.get(), 1)
                    .requires(ModItems.STICK_DYNAMITE.get())
                    .requires(ModItems.STICK_DYNAMITE.get())
                    .requires(ModItems.STICK_DYNAMITE.get())
                    .requires(ModItems.DUCTTAPE.get())
                    .unlockedBy("has_stick_dynamite", has.apply(ModItems.STICK_DYNAMITE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.CHARGE_MINER.get(), 1)
                    .pattern(" F ")
                    .pattern("FCF")
                    .pattern(" F ")
                    .define('F', Items.FLINT)
                    .define('C', ModItems.CHARGE_DYNAMITE.get())
                    .unlockedBy("has_charge_dynamite", has.apply(ModItems.CHARGE_DYNAMITE.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.CHARGE_SEMTEX.get(), 1)
                    .requires(ModItems.STICK_SEMTEX.get())
                    .requires(ModItems.STICK_SEMTEX.get())
                    .requires(ModItems.STICK_SEMTEX.get())
                    .requires(ModItems.DUCTTAPE.get())
                    .unlockedBy("has_stick_semtex", has.apply(ModItems.STICK_SEMTEX.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.CHARGE_C4.get(), 1)
                    .requires(ModItems.STICK_C4.get())
                    .requires(ModItems.STICK_C4.get())
                    .requires(ModItems.STICK_C4.get())
                    .requires(ModItems.DUCTTAPE.get())
                    .unlockedBy("has_stick_c4", has.apply(ModItems.STICK_C4.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HEV_BATTERY.get(), 4)
                    .pattern(" W ")
                    .pattern("IEI")
                    .pattern("ICI")
                    .define('W', ModItems.WIRE_FINE_GOLD.get())
                    .define('I', ModItems.PLATE_POLYMER.get())
                    .define('E', Items.REDSTONE)
                    .define('C', ModItems.POWDER_COBALT.get())
                    .unlockedBy("has_polymer_plate", has.apply(ModItems.PLATE_POLYMER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HEV_BATTERY.get(), 4)
                    .pattern(" W ")
                    .pattern("ICI")
                    .pattern("IEI")
                    .define('W', ModItems.WIRE_FINE_GOLD.get())
                    .define('I', ModItems.PLATE_POLYMER.get())
                    .define('E', Items.REDSTONE)
                    .define('C', ModItems.POWDER_COBALT.get())
                    .unlockedBy("has_polymer_plate", has.apply(ModItems.PLATE_POLYMER.get()))
                    .save(pWriter, MODID + ":hev_battery_alternate");

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HEV_BATTERY.get(), 1)
                    .requires(ModItems.HEV_BATTERY_BLOCK.get())
                    .unlockedBy("has_hev_battery_block", has.apply(ModItems.HEV_BATTERY_BLOCK.get()))
                    .save(pWriter, MODID + ":hev_battery_from_block");

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HEV_BATTERY_BLOCK.get(), 1)
                    .requires(ModItems.HEV_BATTERY.get())
                    .unlockedBy("has_hev_battery", has.apply(ModItems.HEV_BATTERY.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_POTATO.get(), 1)
                    .requires(Items.POTATO)
                    .requires(ModItems.WIRE_FINE_ALUMINIUM.get())
                    .requires(ModItems.WIRE_FINE_COPPER.get())
                    .unlockedBy("has_potato", has.apply(Items.POTATO))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BATTERY_POTATOS.get(), 1)
                    .requires(ModItems.BATTERY_POTATO.get())
                    .requires(ModItems.TURRET_CHIP.get())
                    .requires(Items.REDSTONE)
                    .unlockedBy("has_battery_potato", has.apply(ModItems.BATTERY_POTATO.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WIRING_RED_COPPER.get(), 1)
                    .pattern("PPP")
                    .pattern("PIP")
                    .pattern("PPP")
                    .define('P', ModItems.PLATE_STEEL.get())
                    .define('I', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.JETPACK_TANK.get(), 1)
                    .pattern(" S ")
                    .pattern("BKB")
                    .pattern(" S ")
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('B', ModItems.BOLT_STEEL.get())
                    .define('K', FluidTankIngredient.of(Fluids.KEROSENE.get()))
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GUN_KIT_1.get(), 1)
                    .requires(ModItemTags.ANY_RUBBER_INGOT)
                    .requires(FluidTankIngredient.of(Fluids.WOODOIL.get()))
                    .requires(Items.IRON_INGOT)
                    .unlockedBy("has_iron_ingot", has.apply(Items.IRON_INGOT))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GUN_KIT_2.get(), 1)
                    .requires(ModItems.GUN_KIT_1.get())
                    .requires(ModToolItems.WRENCH.get())
                    .requires(ModItems.DUCTTAPE.get())
                    .requires(FluidTankIngredient.of(Fluids.LUBRICANT.get()))
                    .unlockedBy("has_gun_kit_1", has.apply(ModItems.GUN_KIT_1.get()))
                    .save(pWriter);

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WATCH.get(), 1)
                    .pattern("LYL")
                    .pattern("EWE")
                    .pattern("LYL")
                    .define('E', ModItems.INGOT_EUPHEMIUM.get())
                    .define('L', Items.BLUE_DYE)
                    .define('W', Items.CLOCK)
                    .define('Y', ModItems.BILLET_YHARONITE.get())
                    .unlockedBy("has_yharonite_billet", has.apply(ModItems.BILLET_YHARONITE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.KEY.get(), 1)
                    .pattern("  B")
                    .pattern(" B ")
                    .pattern("P  ")
                    .define('P', ModItems.PLATE_STEEL.get())
                    .define('B', ModItems.BOLT_STEEL.get())
                    .unlockedBy("has_steel_bolt", has.apply(ModItems.BOLT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.KEY_KIT.get(), 1)
                    .pattern("PKP")
                    .pattern("DTD")
                    .pattern("PKP")
                    .define('P', ModItems.PLATE_GOLD.get())
                    .define('K', ModItems.KEY.get())
                    .define('D', ModItems.POWDER_DESH.get())
                    .define('T', ModItems.SCREWDRIVER.get())
                    .unlockedBy("has_key", has.apply(ModItems.KEY.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.KEY_RED.get(), 1)
                    .pattern("RCA")
                    .pattern("CIC")
                    .pattern("KCR")
                    .define('R', Items.RED_DYE)
                    .define('C', ModItems.WIRE_DENSE_STARMETAL.get())
                    .define('A', ModItems.GEM_ALEXANDRITE.get())
                    .define('I', ModItems.INGOT_CHAINSTEEL.get())
                    .define('K', ModItems.KEY.get())
                    .unlockedBy("has_key", has.apply(ModItems.KEY.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PIN.get(), 1)
                    .pattern("W ")
                    .pattern(" W")
                    .pattern(" W")
                    .define('W', ModItems.WIRE_FINE_COPPER.get())
                    .unlockedBy("has_copper_wire", has.apply(ModItems.WIRE_FINE_COPPER.get()))
                    .save(pWriter);

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RECORD_LC.get(), 1)
                    .pattern(" S ")
                    .pattern("SDS")
                    .pattern(" S ")
                    .define('S', ModItemTags.ANY_PLASTIC_INGOT)
                    .define('D', ModItems.POWDER_LAPIS.get())
                    .unlockedBy("has_lapis_powder", has.apply(ModItems.POWDER_LAPIS.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RECORD_SS.get(), 1)
                    .pattern(" S ")
                    .pattern("SDS")
                    .pattern(" S ")
                    .define('S', ModItemTags.ANY_PLASTIC_INGOT)
                    .define('D', ModItems.POWDER_RED_COPPER.get())
                    .unlockedBy("has_red_copper_powder", has.apply(ModItems.POWDER_RED_COPPER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RECORD_VC.get(), 1)
                    .pattern(" S ")
                    .pattern("SDS")
                    .pattern(" S ")
                    .define('S', ModItemTags.ANY_PLASTIC_INGOT)
                    .define('D', ModItems.POWDER_COMBINE_STEEL.get())
                    .unlockedBy("has_combine_steel_powder", has.apply(ModItems.POWDER_COMBINE_STEEL.get()))
                    .save(pWriter);

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CRYSTAL_HORN.get(), 1)
                    .requires(ModItems.POWDER_NEPTUNIUM.get())
                    .requires(ModItems.POWDER_IODINE.get())
                    .requires(ModItems.POWDER_THORIUM.get())
                    .requires(ModItems.POWDER_ASTATINE.get())
                    .requires(ModItems.POWDER_NEODYMIUM.get())
                    .requires(ModItems.POWDER_CAESIUM.get())
                    .requires(ModItems.BLOCK_METEOR.get())
                    .requires(ModItems.GRAVEL_OBSIDIAN.get())
                    .requires(Items.WATER_BUCKET)
                    .unlockedBy("has_meteor_block", has.apply(ModItems.BLOCK_METEOR.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CRYSTAL_CHARRED.get(), 1)
                    .requires(ModItems.POWDER_STRONTIUM.get())
                    .requires(ModItems.POWDER_COBALT.get())
                    .requires(ModItems.POWDER_BROMINE.get())
                    .requires(ModItems.POWDER_NIOBIUM.get())
                    .requires(ModItems.POWDER_TENNESSINE.get())
                    .requires(ModItems.POWDER_CERIUM.get())
                    .requires(ModItems.BLOCK_METEOR.get())
                    .requires(ModItems.BLOCK_ALUMINIUM.get())
                    .requires(Items.WATER_BUCKET)
                    .unlockedBy("has_meteor_block", has.apply(ModItems.BLOCK_METEOR.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRYSTAL_VIRUS.get(), 1)
                    .pattern("STS")
                    .pattern("THT")
                    .pattern("STS")
                    .define('S', ModItems.PARTICLE_STRANGE.get())
                    .define('T', ModItems.POWDER_TUNGSTEN.get())
                    .define('H', ModItems.CRYSTAL_HORN.get())
                    .unlockedBy("has_crystal_horn", has.apply(ModItems.CRYSTAL_HORN.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRYSTAL_PULSAR.get(), 32)
                    .pattern("STS")
                    .pattern("THT")
                    .pattern("STS")
                    .define('S', ModItems.CELL_UF6.get())
                    .define('T', ModItems.POWDER_ALUMINIUM.get())
                    .define('H', ModItems.CRYSTAL_CHARRED.get())
                    .unlockedBy("has_crystal_charred", has.apply(ModItems.CRYSTAL_CHARRED.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_DUCT.get(), 8)
                    .pattern("SAS")
                    .pattern("   ")
                    .pattern("SAS")
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('A', ModItems.PLATE_ALUMINIUM.get())
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_DUCT_SILVER.get(), 8)
                    .pattern("IAI")
                    .pattern("   ")
                    .pattern("IAI")
                    .define('I', ModItems.PLATE_IRON.get())
                    .define('A', ModItems.PLATE_ALUMINIUM.get())
                    .unlockedBy("has_iron_plate", has.apply(ModItems.PLATE_IRON.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_DUCT_COLORED.get(), 8)
                    .pattern("ASA")
                    .pattern("   ")
                    .pattern("ASA")
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('A', ModItems.PLATE_ALUMINIUM.get())
                    .unlockedBy("has_aluminium_plate", has.apply(ModItems.PLATE_ALUMINIUM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_DUCT_BOX_SILVER.get(), 8)
                    .pattern("SAS")
                    .pattern("A A")
                    .pattern("SAS")
                    .define('S', ModItems.INGOT_STEEL.get())
                    .define('A', ModItems.PLATE_ALUMINIUM.get())
                    .unlockedBy("has_steel_ingot", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_DUCT_EXHAUST.get(), 8)
                    .pattern("SAS")
                    .pattern("A A")
                    .pattern("SAS")
                    .define('S', Items.IRON_INGOT)
                    .define('A', ModItems.PLATE_POLYMER.get())
                    .unlockedBy("has_polymer_plate", has.apply(ModItems.PLATE_POLYMER.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FLUID_DUCT_GAUGE.get(), 1)
                    .requires(ModItems.FLUID_DUCT_BOX_SILVER.get())
                    .requires(ModItems.INGOT_STEEL.get())
                    .requires(ModItems.CIRCUIT_BASIC.get())
                    .unlockedBy("has_fluid_duct", has.apply(ModItems.FLUID_DUCT_BOX_SILVER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FLUID_VALVE.get(), 1)
                    .pattern("S")
                    .pattern("W")
                    .define('S', Blocks.LEVER)
                    .define('W', ModItems.FLUID_DUCT_BOX_SILVER.get())
                    .unlockedBy("has_fluid_duct", has.apply(ModItems.FLUID_DUCT_BOX_SILVER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FLUID_SWITCH.get(), 1)
                    .pattern("S")
                    .pattern("W")
                    .define('S', ModItemTags.DUSTS_REDSTONE)
                    .define('W', ModItems.FLUID_DUCT_BOX_SILVER.get())
                    .unlockedBy("has_fluid_duct", has.apply(ModItems.FLUID_DUCT_BOX_SILVER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FLUID_COUNTER_VALVE.get(), 1)
                    .pattern("S")
                    .pattern("W")
                    .define('S', ModItems.CIRCUIT_CHIP.get())
                    .define('W', ModBlocks.FLUID_SWITCH.get())
                    .unlockedBy("has_circuit_chip", has.apply(ModItems.CIRCUIT_CHIP.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FLOW_CONTROL_PUMP.get())
                    .pattern(" G ")
                    .pattern("SMS")
                    .pattern(" G ")
                    .define('S', ModItems.SHELL_STEEL.get())
                    .define('G', ModItems.INGOT_GRAPHITE.get())
                    .define('M', ModItems.MOTOR.get())
                    .unlockedBy("has_motor", has.apply(ModItems.MOTOR.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PIPE_ANCHOR.get(), 2)
                    .pattern("P")
                    .pattern("P")
                    .pattern("S")
                    .define('P', ModItems.PIPE_STEEL.get())
                    .define('S', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel_pipe", has.apply(ModItems.PIPE_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PIPE_ANCHOR_EXHAUST.get(), 2)
                    .pattern("P")
                    .pattern("P")
                    .pattern("S")
                    .define('P', ModItems.PIPE_IRON.get())
                    .define('S', ModItems.PLATE_POLYMER.get())
                    .unlockedBy("has_iron_pipe", has.apply(ModItems.PIPE_IRON.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PELLET_ANTIMATTER.get(), 1)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .define('#', ModItems.CELL_ANTIMATTER.get())
                    .unlockedBy("has_antimatter_cell", has.apply(ModItems.CELL_ANTIMATTER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_TANK.get(), 8)
                    .pattern("121")
                    .pattern("1G1")
                    .pattern("121")
                    .define('1', ModItems.PLATE_ALUMINIUM.get())
                    .define('2', ModItems.PLATE_IRON.get())
                    .define('G', ModItemTags.ANY_GLASS_PANES)
                    .unlockedBy("has_aluminium_plate", has.apply(ModItems.PLATE_ALUMINIUM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_TANK_LEAD.get(), 4)
                    .pattern("LUL")
                    .pattern("LTL")
                    .pattern("LUL")
                    .define('L', ModItems.PLATE_LEAD.get())
                    .define('U', ModItems.BILLET_U238.get())
                    .define('T', ModItems.FLUID_TANK.get())
                    .unlockedBy("has_fluid_tank", has.apply(ModItems.FLUID_TANK.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_BARREL.get(), 2)
                    .pattern("121")
                    .pattern("1G1")
                    .pattern("121")
                    .define('1', ModItems.PLATE_STEEL.get())
                    .define('2', ModItems.PLATE_ALUMINIUM.get())
                    .define('G', ModItemTags.ANY_GLASS_PANES)
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter);

            // Бесконечная вода: рецепты и условие ENABLE_528 перенесены в WorkbenchWaveOneRecipes.

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PISTON_SELENIUM.get(), 1)
                    .pattern("SSS")
                    .pattern("STS")
                    .pattern(" D ")
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('T', ModItems.INGOT_TUNGSTEN.get())
                    .define('D', ModItems.BOLT_DURA_STEEL.get())
                    .unlockedBy("has_tungsten", has.apply(ModItems.INGOT_TUNGSTEN.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CATALYST_CLAY.get(), 1)
                    .requires(ModItems.POWDER_IRON.get())
                    .requires(Items.CLAY_BALL)
                    .unlockedBy("has_iron_powder", has.apply(ModItems.POWDER_IRON.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_SPARK.get(), 1)
                    .pattern("XAX")
                    .pattern("BCB")
                    .pattern("XAX")
                    .define('X', ModItems.PLATE_DINEUTRONIUM.get())
                    .define('A', ModItems.SINGULARITY_COUNTER_RESONANT.get())
                    .define('B', ModItems.SINGULARITY_SUPER_HEATED.get())
                    .define('C', ModItems.BLACK_HOLE.get())
                    .unlockedBy("has_black_hole", has.apply(ModItems.BLACK_HOLE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_SPARK.get(), 1)
                    .pattern("XBX")
                    .pattern("ACA")
                    .pattern("XBX")
                    .define('X', ModItems.PLATE_DINEUTRONIUM.get())
                    .define('A', ModItems.SINGULARITY_COUNTER_RESONANT.get())
                    .define('B', ModItems.SINGULARITY_SUPER_HEATED.get())
                    .define('C', ModItems.BLACK_HOLE.get())
                    .unlockedBy("has_black_hole", has.apply(ModItems.BLACK_HOLE.get()))
                    .save(pWriter, MODID + ":singularity_spark_alternate");

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

            // Рецепт с возвратом тары перенесён в WorkbenchWaveOneRecipes.

            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PHOTO_PANEL.get(), 1)
                    .pattern(" G ")
                    .pattern("IPI")
                    .pattern(" C ")
                    .define('G', ModItemTags.ANY_GLASS_PANES)
                    .define('I', ModItems.PLATE_POLYMER.get())
                    .define('P', ModItems.BILLET_SILICON.get())
                    .define('C', ModItems.CIRCUIT_PCB.get())
                    .unlockedBy("has_pcb", has.apply(ModItems.CIRCUIT_PCB.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_SATLINKER.get(), 1)
                    .pattern("PSP")
                    .pattern("SCS")
                    .pattern("PSP")
                    .define('P', ModItemTags.ANY_RESISTANTALLOY_INGOT)
                    .define('S', ModItemTags.ANY_PLASTIC_INGOT)
                    .define('C', ModItems.SAT_CHIP.get())
                    .unlockedBy("has_sat_chip", has.apply(ModItems.SAT_CHIP.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_TAPE_DRIVE.get(), 1)
                    .pattern("PPP")
                    .pattern("CCC")
                    .pattern("PPP")
                    .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                    .define('C', ModItems.CIRCUIT_PCB.get())
                    .unlockedBy("has_pcb", has.apply(ModItems.CIRCUIT_PCB.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SAT_COORD.get(), 1)
                    .pattern("SII")
                    .pattern("SCA")
                    .pattern("SPP")
                    .define('I', ModItems.INGOT_STEEL.get())
                    .define('S', ModItems.INGOT_STARMETAL.get())
                    .define('P', ModItems.PLATE_POLYMER.get())
                    .define('C', ModItems.SAT_CHIP.get())
                    .define('A', ModItems.CIRCUIT_ADVANCED.get())
                    .unlockedBy("has_sat_chip", has.apply(ModItems.SAT_CHIP.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_TRANSFORMER.get(), 1)
                    .pattern("SCS")
                    .pattern("MDM")
                    .pattern("SCS")
                    .define('S', Items.IRON_INGOT)
                    .define('D', ModItems.INGOT_RED_COPPER.get())
                    .define('M', ModItems.COIL_COPPER.get())
                    .define('C', ModItems.CIRCUIT_CAPACITOR.get())
                    .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RADIOBOX.get(), 1)
                    .pattern("PLP")
                    .pattern("PSP")
                    .pattern("PLP")
                    .define('P', ModItems.PLATE_STEEL.get())
                    .define('S', ModItems.RING_STARMETAL.get())
                    .define('L', ModItems.PLATE_DURA_STEEL.get())
                    .unlockedBy("has_starmetal_ring", has.apply(ModItems.RING_STARMETAL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RADIOREC.get(), 1)
                    .pattern("  W")
                    .pattern("PCP")
                    .pattern("PIP")
                    .define('W', ModItems.WIRE_FINE_COPPER.get())
                    .define('P', ModItems.PLATE_STEEL.get())
                    .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                    .define('I', ModItemTags.ANY_PLASTIC_INGOT)
                    .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModArmorItems.JACKET.get(), 1)
                    .pattern("S S")
                    .pattern("LIL")
                    .pattern("LIL")
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('L', Items.LEATHER)
                    .define('I', ModItemTags.ANY_RUBBER_INGOT)
                    .unlockedBy("has_leather", has.apply(Items.LEATHER))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModArmorItems.JACKET_2.get(), 1)
                    .pattern("S S")
                    .pattern("LIL")
                    .pattern("III")
                    .define('S', ModItems.PLATE_STEEL.get())
                    .define('L', Items.LEATHER)
                    .define('I', ModItemTags.ANY_RUBBER_INGOT)
                    .unlockedBy("has_leather", has.apply(Items.LEATHER))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.VENT_CHLORINE.get(), 1)
                    .pattern("IGI")
                    .pattern("ICI")
                    .pattern("IDI")
                    .define('I', ModItems.PLATE_IRON.get())
                    .define('G', Blocks.IRON_BARS)
                    .define('C', ModItems.PELLET_GAS.get())
                    .define('D', Blocks.DISPENSER)
                    .unlockedBy("has_gas_pellet", has.apply(ModItems.PELLET_GAS.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.VENT_CHLORINE_SEAL.get(), 1)
                    .pattern("ISI")
                    .pattern("SCS")
                    .pattern("ISI")
                    .define('I', ModItems.INGOT_SATURNITE.get())
                    .define('S', ModItems.INGOT_STARMETAL.get())
                    .define('C', ModItems.CHLORINE_PINWHEEL.get())
                    .unlockedBy("has_chlorine_pinwheel", has.apply(ModItems.CHLORINE_PINWHEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SPIKES.get(), 4)
                    .pattern("BBB")
                    .pattern("BBB")
                    .pattern("TTT")
                    .define('B', ModItems.BOLT_STEEL.get())
                    .define('T', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel_bolt", has.apply(ModItems.BOLT_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CUSTOM_FALL.get(), 1)
                    .pattern("IIP")
                    .pattern("CHW")
                    .pattern("IIP")
                    .define('I', ModItemTags.ANY_RUBBER_INGOT)
                    .define('P', ModItems.PLATE_SATURNITE.get())
                    .define('C', ModItems.CIRCUIT_ADVANCED.get())
                    .define('H', ModItems.SHELL_STEEL.get())
                    .define('W', ModItems.COIL_COPPER.get())
                    .unlockedBy("has_advanced_circuit", has.apply(ModItems.CIRCUIT_ADVANCED.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONTAINMENT_BOX.get(), 1)
                    .pattern("LUL")
                    .pattern("UCU")
                    .pattern("LUL")
                    .define('L', ModItems.PLATE_LEAD.get())
                    .define('U', ModItems.INGOT_FERROURANIUM.get())
                    .define('C', StrictNBTIngredient.of(ModItems.CRATE_STEEL_ITEM.get().getDefaultInstance()))
                    .unlockedBy("has_steel_crate", has.apply(ModItems.CRATE_STEEL_ITEM.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CASING_BAG.get(), 1)
                    .pattern(" L ")
                    .pattern("LGL")
                    .pattern(" L ")
                    .define('L', Items.LEATHER)
                    .define('G', ModItems.PLATE_GUNMETAL.get())
                    .unlockedBy("has_gunmetal_plate", has.apply(ModItems.PLATE_GUNMETAL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CASING_BAG.get(), 1)
                    .pattern(" L ")
                    .pattern("LGL")
                    .pattern(" L ")
                    .define('L', ModItemTags.ANY_RUBBER_INGOT)
                    .define('G', ModItems.PLATE_GUNMETAL.get())
                    .unlockedBy("has_gunmetal_plate", has.apply(ModItems.PLATE_GUNMETAL.get()))
                    .save(pWriter, MODID + ":casing_bag_rubber");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AMMO_BAG.get(), 1)
                    .pattern("LLL")
                    .pattern("MGM")
                    .pattern("LLL")
                    .define('L', Items.LEATHER)
                    .define('G', ModItems.PLATE_WEAPON_STEEL.get())
                    .define('M', ModItems.GUN_MECHANISM_WEAPON_STEEL.get())
                    .unlockedBy("has_weapon_steel_plate", has.apply(ModItems.PLATE_WEAPON_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AMMO_BAG.get(), 1)
                    .pattern("LLL")
                    .pattern("MGM")
                    .pattern("LLL")
                    .define('L', ModItemTags.ANY_RUBBER_INGOT)
                    .define('G', ModItems.PLATE_WEAPON_STEEL.get())
                    .define('M', ModItems.GUN_MECHANISM_WEAPON_STEEL.get())
                    .unlockedBy("has_weapon_steel_plate", has.apply(ModItems.PLATE_WEAPON_STEEL.get()))
                    .save(pWriter, MODID + ":ammo_bag_rubber");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DECON.get(), 1)
                    .pattern("BGB")
                    .pattern("SAS")
                    .pattern("BSB")
                    .define('B', ModItems.INGOT_BERYLLIUM.get())
                    .define('G', Blocks.IRON_BARS)
                    .define('S', ModItems.INGOT_STEEL.get())
                    .define('A', ModBlocks.RAD_ABSORBER_BASE.get())
                    .unlockedBy("has_rad_absorber_base", has.apply(ModBlocks.RAD_ABSORBER_BASE.get().asItem()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CARGO_ELEVATOR.get(), 3)
                    .pattern("GGG")
                    .pattern("SPS")
                    .define('G', ModItems.STEEL_GRATE.get())
                    .define('S', ModItems.INGOT_STEEL.get())
                    .define('P', ModItems.PART_GENERIC_PISTON_HYDRAULIC.get())
                    .unlockedBy("has_hydraulic_piston", has.apply(ModItems.PART_GENERIC_PISTON_HYDRAULIC.get()))
                    .save(pWriter);


            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.DOOR_METAL_ITEM.get(), 1)
                    .pattern("II")
                    .pattern("SS")
                    .pattern("II")
                    .define('I', ModItems.PLATE_IRON.get())
                    .define('S', ModItems.PLATE_STEEL.get())
                    .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.DOOR_OFFICE_ITEM.get(), 1)
                    .pattern("II")
                    .pattern("SS")
                    .pattern("II")
                    .define('I', ItemTags.PLANKS)
                    .define('S', ModItems.PLATE_IRON.get())
                    .unlockedBy("has_iron_plate", has.apply(ModItems.PLATE_IRON.get()))
                    .save(pWriter);

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.DOOR_BUNKER_ITEM.get(), 1)
                    .pattern("II")
                    .pattern("SS")
                    .pattern("II")
                    .define('I', ModItems.PLATE_STEEL.get())
                    .define('S', ModItems.PLATE_LEAD.get())
                    .unlockedBy("has_lead_plate", has.apply(ModItems.PLATE_LEAD.get()))
                    .save(pWriter);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.SLIME_BALL, 16)
                    .requires(Items.BONE_MEAL)
                    .requires(Items.BONE_MEAL)
                    .requires(Items.BONE_MEAL)
                    .requires(Items.BONE_MEAL)
                    .requires(FluidTankIngredient.of(Fluids.SULFURIC_ACID.get()))
                    .unlockedBy("has_bone_meal", has.apply(Items.BONE_MEAL))
                    .save(pWriter, MODID + ":slime_ball_from_sulfuric_acid");



        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.TORCH, 3)
                .pattern("L")
                .pattern("S")
                .define('L', ModItems.LIGNITE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_lignite", has.apply(ModItems.LIGNITE.get()))
                .save(pWriter, MODID + ":torch_from_lignite");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.TORCH, 8)
                .pattern("L")
                .pattern("S")
                .define('L', ModItemTags.ANY_COKE)
                .define('S', Items.STICK)
                .unlockedBy("has_coke", has.apply(ModItems.COKE_COAL.get()))
                .save(pWriter, MODID + ":torch_from_coke");


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_MISSILE_ASSEMBLY.get(), 1)
                .pattern("PWP")
                .pattern("SSS")
                .pattern("CCC")
                .define('P', ModItems.PEDESTAL_STEEL.get())
                .define('W', ModToolItems.WRENCH.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .define('C', ModItems.STEEL_SCAFFOLD_STEEL.get())
                .unlockedBy("has_steel_scaffold", has.apply(ModItems.STEEL_SCAFFOLD_STEEL.get()))
                .save(pWriter);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STRUCT_LAUNCHER.get(), 8)
                .pattern("PPP")
                .pattern("SDS")
                .pattern("CCC")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                .define('D', ModItems.PIPE_STEEL.get())
                .define('C', ModItemTags.ANY_CONCRETE)
                .unlockedBy("has_steel_scaffold", has.apply(ModItems.STEEL_SCAFFOLD_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STRUCT_SCAFFOLD.get(), 8)
                .pattern("SSS")
                .pattern("DCD")
                .pattern("SSS")
                .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                .define('D', ModItems.FLUID_DUCT.get())
                .define('C', ModItems.RED_CABLE.get())
                .unlockedBy("has_red_cable", has.apply(ModItems.RED_CABLE.get()))
                .save(pWriter);

        /*
        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.



        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.OBJ_TESTER.get(), 1)
                .pattern("P")
                .pattern("I")
                .pattern("S")
                .define('P', ModItems.POLAROID.get())
                .define('I', ModItems.FLAME_PONY.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .unlockedBy("has_flame_pony", has.apply(ModItems.FLAME_PONY.get()))
                .save(pWriter);

         */

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.FENCE_METAL.get(), 6)
                .pattern("BIB")
                .pattern("BIB")
                .define('B', Blocks.IRON_BARS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_bars", has.apply(Blocks.IRON_BARS.asItem()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.FENCE_METAL_POST.get(), 1)
                .requires(ModItems.FENCE_METAL.get())
                .unlockedBy("has_metal_fence", has.apply(ModItems.FENCE_METAL.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.FENCE_METAL.get(), 1)
                .requires(ModItems.FENCE_METAL_POST.get())
                .unlockedBy("has_metal_fence_post", has.apply(ModItems.FENCE_METAL_POST.get()))
                .save(pWriter, MODID + ":fence_metal_from_post");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.WASTE_TRINITITE.get(), 1)
                .requires(Blocks.SAND)
                .requires(ModItems.TRINITITE.get())
                .unlockedBy("has_trinitite", has.apply(ModItems.TRINITITE.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.WASTE_TRINITITE_RED.get(), 1)
                .requires(Blocks.RED_SAND)
                .requires(ModItems.TRINITITE.get())
                .unlockedBy("has_trinitite", has.apply(ModItems.TRINITITE.get()))
                .save(pWriter);

        /*
        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

         */

        generateAmsRecipes(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BARREL_PLASTIC.get())
                .pattern("IPI")
                .pattern("I I")
                .pattern("IPI")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('P', ModItems.PLATE_ALUMINIUM.get())
                .unlockedBy("has_polymer_plate", has.apply(ModItems.PLATE_POLYMER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BARREL_STEEL.get())
                .pattern("IPI")
                .pattern("I I")
                .pattern("IPI")
                .define('I', ModItems.PLATE_STEEL.get())
                .define('P', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BARREL_TCALLOY.get())
                .pattern("IPI")
                .pattern("I I")
                .pattern("IPI")
                .define('I', ModItems.INGOT_TCALLOY.get())
                .define('P', ModItems.PLATE_TITANIUM.get())
                .unlockedBy("has_tcalloy", has.apply(ModItems.INGOT_TCALLOY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BARREL_ANTIMATTER.get())
                .pattern("IPI")
                .pattern("I I")
                .pattern("IPI")
                .define('I', ModItems.PLATE_SATURNITE.get())
                .define('P', ModItems.WIRE_DENSE_BSCCO.get())
                .unlockedBy("has_saturnite_plate", has.apply(ModItems.PLATE_SATURNITE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TESLA.get())
                .pattern("CCC")
                .pattern("PIP")
                .pattern("WTW")
                .define('C', ModItems.COIL_COPPER.get())
                .define('I', Items.IRON_INGOT)
                .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                .define('T', ModItems.MACHINE_TRANSFORMER.get())
                .define('W', ItemTags.PLANKS)
                .unlockedBy("has_transformer", has.apply(ModItems.MACHINE_TRANSFORMER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CATALYTIC_CONVERTER.get())
                .pattern("PCP")
                .pattern("PBP")
                .pattern("PCP")
                .define('P', ModItemTags.ANY_HARDPLASTIC_INGOT)
                .define('C', ModItems.POWDER_COBALT.get())
                .define('B', ModItemTags.ANY_BISMOID_INGOT)
                .unlockedBy("has_cobalt_powder", has.apply(ModItems.POWDER_COBALT.get()))
                .save(pWriter);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STRUCT_WATZ_CORE.get())
                .pattern("CBC")
                .pattern("BHB")
                .pattern("CBC")
                .define('C', ModItems.CIRCUIT_ADVANCED.get())
                .define('B', ModItemTags.ANY_RESISTANTALLOY_PLATE_CAST)
                .define('H', ModBlocks.WATZ_COOLER.get())
                .unlockedBy("has_advanced_circuit", has.apply(ModItems.CIRCUIT_ADVANCED.get()))
                .save(pWriter);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_NULLIFIER.get())
                .pattern("SPS")
                .pattern("PUP")
                .pattern("SPS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('P', ModItems.POWDER_RED_PHOSPHORUS.get())
                .define('U', ModItems.UPGRADE_TEMPLATE.get())
                .unlockedBy("has_upgrade_template", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_SMELTER.get())
                .pattern("PHP")
                .pattern("CUC")
                .pattern("DTD")
                .define('P', ModItems.PLATE_COPPER.get())
                .define('H', Blocks.HOPPER)
                .define('C', ModItems.COIL_TUNGSTEN.get())
                .define('U', ModItems.UPGRADE_TEMPLATE.get())
                .define('D', ModItems.COIL_COPPER.get())
                .define('T', ModItems.MACHINE_TRANSFORMER.get())
                .unlockedBy("has_upgrade_template", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_SHREDDER.get())
                .pattern("PHP")
                .pattern("CUC")
                .pattern("DTD")
                .define('P', ModItems.MOTOR.get())
                .define('H', Blocks.HOPPER)
                .define('C', ModItems.BLADES_TITANIUM.get())
                .define('U', ModItems.UPGRADE_SMELTER.get())
                .define('D', ModItems.PLATE_TITANIUM.get())
                .define('T', ModItems.MACHINE_TRANSFORMER.get())
                .unlockedBy("has_upgrade_smelter", has.apply(ModItems.UPGRADE_SMELTER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_CENTRIFUGE.get())
                .pattern("PHP")
                .pattern("PUP")
                .pattern("DTD")
                .define('P', ModItems.CENTRIFUGE_ELEMENT.get())
                .define('H', Blocks.HOPPER)
                .define('U', ModItems.UPGRADE_SHREDDER.get())
                .define('D', ModItemTags.ANY_PLASTIC_INGOT)
                .define('T', ModItems.MACHINE_TRANSFORMER.get())
                .unlockedBy("has_upgrade_shredder", has.apply(ModItems.UPGRADE_SHREDDER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_STORAGE.get())
                .pattern(" P ")
                .pattern("PUP")
                .pattern(" P ")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('U', ModItems.UPGRADE_TEMPLATE.get())
                .unlockedBy("has_upgrade_template", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_SCREM.get())
                .pattern("SUS")
                .pattern("SCS")
                .pattern("SUS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('U', ModItems.UPGRADE_TEMPLATE.get())
                .define('C', ModItems.CRYSTAL_XEN.get())
                .unlockedBy("has_upgrade_template", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.UPGRADE_GC_SPEED.get())
                .pattern("GNG")
                .pattern("RUR")
                .pattern("GMG")
                .define('R', ModItems.INGOT_RUBBER.get())
                .define('M', ModItems.MOTOR.get())
                .define('G', ModItems.COIL_GOLD.get())
                .define('N', ModItems.INGOT_NIOBIUM.get())
                .define('U', ModItems.UPGRADE_TEMPLATE.get())
                .unlockedBy("has_upgrade_template", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SPAWN_UFO.get())
                .pattern("MMM")
                .pattern("DCD")
                .pattern("MMM")
                .define('M', ModItems.INGOT_METEORITE.get())
                .define('D', ModItems.INGOT_DINEUTRONIUM.get())
                .define('C', ModItems.COIN_WORM.get())
                .unlockedBy("has_coin_worm", has.apply(ModItems.COIN_WORM.get()))
                .save(pWriter);









        /*
        // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

         */
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SAFETY_FUSE.get(), 8)
                .pattern("SSS")
                .pattern("SGS")
                .pattern("SSS")
                .define('S', Items.STRING)
                .define('G', Items.GUNPOWDER)
                .unlockedBy("has_gunpowder", has.apply(Items.GUNPOWDER))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FIREWORKS.get())
                .pattern("PPP")
                .pattern("PPP")
                .pattern("WIW")
                .define('P', Items.PAPER)
                .define('W', ItemTags.PLANKS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_paper", has.apply(Items.PAPER))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.RTTY_PAGER.get())
                .pattern("R")
                .pattern("C")
                .pattern("S")
                .define('R', ModItems.RADIO_TORCH_RECEIVER_ITEM.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .unlockedBy("has_radio_receiver", has.apply(ModItems.RADIO_TORCH_RECEIVER_ITEM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.RTTY_DESIGNATOR.get())
                .pattern("R")
                .pattern("C")
                .pattern("T")
                .define('R', ModItems.RADIO_TORCH_READER_ITEM.get())
                .define('C', ModItems.CIRCUIT_ANALOG.get())
                .define('T', ModItems.RANGEFINDER.get())
                .unlockedBy("has_radio_reader", has.apply(ModItems.RADIO_TORCH_READER_ITEM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_CONTROL.get())
                .pattern(" B ")
                .pattern("GRG")
                .pattern(" B ")
                .define('G', ModItems.INGOT_GRAPHITE.get())
                .define('B', ModItems.MOTOR.get())
                .define('R', ModBlocks.RBMK_ABSORBER.get())
                .unlockedBy("has_rbmk_absorber", has.apply(ModItems.RBMK_ABSORBER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_CONTROL_MOD.get())
                .pattern("BGB")
                .pattern("GRG")
                .pattern("BGB")
                .define('G', ModBlocks.BLOCK_GRAPHITE.get())
                .define('R', ModBlocks.RBMK_CONTROL.get())
                .define('B', ModItems.NUGGET_BISMUTH.get())
                .unlockedBy("has_rbmk_control", has.apply(ModItems.RBMK_CONTROL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_ROD.get())
                .pattern("C")
                .pattern("R")
                .pattern("C")
                .define('C', ModItems.SHELL_STEEL.get())
                .define('R', ModItems.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModItems.RBMK_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_ROD_MOD.get())
                .pattern("BGB")
                .pattern("GRG")
                .pattern("BGB")
                .define('B', ModItems.NUGGET_BISMUTH.get())
                .define('G', ModBlocks.BLOCK_GRAPHITE.get())
                .define('R', ModItems.RBMK_ROD.get())
                .unlockedBy("has_rbmk_rod", has.apply(ModItems.RBMK_ROD.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_BOILER.get())
                .pattern("CPC")
                .pattern("CRC")
                .pattern("CPC")
                .define('C', ModItems.PIPE_COPPER.get())
                .define('P', ModItems.SHELL_COPPER.get())
                .define('R', ModItems.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModItems.RBMK_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_COOLER.get())
                .pattern("IGI")
                .pattern("GCG")
                .pattern("IGI")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('G', ModItems.STEEL_GRATE.get())
                .define('C', ModItems.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModItems.RBMK_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_STEAM_INLET.get())
                .pattern("SCS")
                .pattern("CBC")
                .pattern("SCS")
                .define('S', ModItems.INGOT_STEEL.get())
                .define('C', ModItems.PLATE_IRON.get())
                .define('B', ModItems.TANK_STEEL.get())
                .unlockedBy("has_steel_tank", has.apply(ModItems.TANK_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_STEAM_OUTLET.get())
                .pattern("SCS")
                .pattern("CBC")
                .pattern("SCS")
                .define('S', ModItems.INGOT_STEEL.get())
                .define('C', ModItems.PLATE_COPPER.get())
                .define('B', ModItems.TANK_STEEL.get())
                .unlockedBy("has_steel_tank", has.apply(ModItems.TANK_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_STORAGE.get())
                .pattern("C")
                .pattern("R")
                .pattern("C")
                .define('C', ModItems.CRATE_STEEL_ITEM.get())
                .define('R', ModBlocks.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModBlocks.RBMK_BLANK.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_LOADER.get())
                .pattern("SCS")
                .pattern("CBC")
                .pattern("SCS")
                .define('S', ModItems.PLATE_STEEL.get())
                .define('C', Items.COPPER_INGOT)
                .define('B', ModItems.TANK_STEEL.get())
                .unlockedBy("has_steel_tank", has.apply(ModItems.TANK_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_CONTROL_AUTO.get())
                .pattern("C")
                .pattern("R")
                .pattern("D")
                .define('C', ModItems.CIRCUIT_ADVANCED.get())
                .define('R', ModBlocks.RBMK_CONTROL.get())
                .define('D', ModItems.CRT_DISPLAY.get())
                .unlockedBy("has_rbmk_control", has.apply(ModItems.RBMK_CONTROL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_DISPLAY_BLANK.get(), 8)
                .pattern("B")
                .pattern("D")
                .define('B', ModItems.INGOT_BORON.get())
                .define('D', ModItems.CONCRETE_ASBESTOS.get())
                .unlockedBy("has_concrete_asbestos", has.apply(ModItems.CONCRETE_ASBESTOS.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_DISPLAY.get())
                .pattern("C")
                .pattern("B")
                .define('C', ModItems.CRT_DISPLAY.get())
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_KEY_PAD.get())
                .pattern("R")
                .pattern("C")
                .pattern("B")
                .define('R', ModItems.RADIO_TORCH_SENDER_ITEM.get())
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_LEVER.get())
                .pattern("R")
                .pattern("C")
                .pattern("B")
                .define('R', ModItems.RADIO_TORCH_SENDER_ITEM.get())
                .define('C', net.minecraft.world.item.Items.COPPER_INGOT)
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_INDICATOR.get())
                .pattern("R")
                .pattern("C")
                .pattern("B")
                .define('R', ModItems.RADIO_TORCH_RECEIVER_ITEM.get())
                .define('C', ModItems.COIL_TUNGSTEN.get())
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_GAUGE.get())
                .pattern("R")
                .pattern("C")
                .pattern("B")
                .define('R', ModItems.RADIO_TORCH_RECEIVER_ITEM.get())
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_NUMITRON.get())
                .pattern(" R ")
                .pattern("CCC")
                .pattern(" B ")
                .define('R', ModItems.RADIO_TORCH_RECEIVER_ITEM.get())
                .define('C', ModItems.CIRCUIT_NUMITRON.get())
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_GRAPH.get())
                .pattern("R")
                .pattern("C")
                .pattern("B")
                .define('R', ModItems.RADIO_TORCH_RECEIVER_ITEM.get())
                .define('C', ModItems.CRT_DISPLAY.get())
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_TERMINAL.get())
                .pattern("R ")
                .pattern("CD")
                .pattern("B ")
                .define('R', ModItems.RADIO_TORCH_SENDER_ITEM.get())
                .define('C', ModItems.CIRCUIT_ANALOG.get())
                .define('D', ModItems.CRT_DISPLAY.get())
                .define('B', ModItems.RBMK_DISPLAY_BLANK.get())
                .unlockedBy("has_rbmk_display_blank", has.apply(ModItems.RBMK_DISPLAY_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_CRANE.get())
                .pattern("BCD")
                .pattern("DDD")
                .define('B', ModItems.INGOT_BORON.get())
                .define('C', ModItems.CIRCUIT_ANALOG.get())
                .define('D', ModItems.DECO_RBMK.get())
                .unlockedBy("has_deco_rbmk", has.apply(ModItems.DECO_RBMK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_CONSOLE.get())
                .pattern("BBB")
                .pattern("DGD")
                .pattern("DCD")
                .define('B', ModItems.INGOT_BORON.get())
                .define('D', ModItems.DECO_RBMK.get())
                .define('G', ModItemTags.ANY_GLASS_PANES)
                .define('C', ModItems.CIRCUIT_ANALOG.get())
                .unlockedBy("has_analog_circuit", has.apply(ModItems.CIRCUIT_ANALOG.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_HEATER.get())
                .pattern("CIC")
                .pattern("PRP")
                .pattern("CIC")
                .define('C', ModItems.PIPE_COPPER.get())
                .define('I', ModItemTags.ANY_PLASTIC_INGOT)
                .define('P', ModItems.SHELL_STEEL.get())
                .define('R', ModItems.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModItems.RBMK_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_OUTGASSER.get())
                .pattern("GHG")
                .pattern("GRG")
                .pattern("GTG")
                .define('G', ModItems.STEEL_GRATE.get())
                .define('H', Blocks.HOPPER)
                .define('T', ModItems.TANK_STEEL.get())
                .define('R', ModBlocks.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModBlocks.RBMK_BLANK.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_ROD_REASIM.get())
                .pattern("ZCZ")
                .pattern("ZRZ")
                .pattern("ZCZ")
                .define('C', ModItems.SHELL_STEEL.get())
                .define('R', ModBlocks.RBMK_BLANK.get())
                .define('Z', ModItems.INGOT_ZIRCONIUM.get())
                .unlockedBy("has_zirconium", has.apply(ModItems.INGOT_ZIRCONIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_ROD_REASIM_MOD.get())
                .pattern("BGB")
                .pattern("GRG")
                .pattern("BGB")
                .define('G', ModItems.BLOCK_GRAPHITE.get())
                .define('R', ModBlocks.RBMK_ROD_REASIM.get())
                .define('B', ModItemTags.ANY_RESISTANTALLOY_INGOT)
                .unlockedBy("has_rbmk_rod", has.apply(ModBlocks.RBMK_ROD_REASIM.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_CONTROL_REASIM_AUTO.get())
                .pattern("C")
                .pattern("R")
                .pattern("D")
                .define('C', ModItems.CIRCUIT_ADVANCED.get())
                .define('R', ModBlocks.RBMK_CONTROL_REASIM.get())
                .define('D', ModItems.CRT_DISPLAY.get())
                .unlockedBy("has_rbmk_control", has.apply(ModItems.RBMK_CONTROL_REASIM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RBMK_CONTROL_REASIM.get())
                .requires(ModItems.RBMK_CONTROL.get())
                .requires(ModItems.INGOT_ZIRCONIUM.get())
                .unlockedBy("has_rbmk_control", has.apply(ModItems.RBMK_CONTROL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_LID.get(), 4)
                .pattern("PPP")
                .pattern("CCC")
                .pattern("PPP")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('C', ModBlocks.CONCRETE_ASBESTOS.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_LID_GLASS.get(), 4)
                .pattern("LLL")
                .pattern("BBB")
                .pattern("P P")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('L', ModBlocks.GLASS_LEAD.get())
                .define('B', ModBlocks.GLASS_BORON.get())
                .unlockedBy("has_lead_glass", has.apply(ModItems.GLASS_LEAD.get()))
                .save(pWriter, MODID + ":rbmk_lid_glass_lead_top");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_LID_GLASS.get(), 4)
                .pattern("BBB")
                .pattern("LLL")
                .pattern("P P")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('L', ModBlocks.GLASS_LEAD.get())
                .define('B', ModBlocks.GLASS_BORON.get())
                .unlockedBy("has_boron_glass", has.apply(ModItems.GLASS_BORON.get()))
                .save(pWriter, MODID + ":rbmk_lid_glass_boron_top");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_MODERATOR.get())
                .pattern(" G ")
                .pattern("GRG")
                .pattern(" G ")
                .define('G', ModBlocks.BLOCK_GRAPHITE.get())
                .define('R', ModBlocks.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModItems.RBMK_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_ABSORBER.get())
                .pattern("GGG")
                .pattern("GRG")
                .pattern("GGG")
                .define('G', ModItems.INGOT_BORON.get())
                .define('R', ModBlocks.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModItems.RBMK_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RBMK_REFLECTOR.get())
                .pattern("GGG")
                .pattern("GRG")
                .pattern("GGG")
                .define('G', ModItems.NEUTRON_REFLECTOR.get())
                .define('R', ModBlocks.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModItems.RBMK_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DECO_RBMK.get(), 8)
                .requires(ModBlocks.RBMK_BLANK.get())
                .unlockedBy("has_rbmk_blank", has.apply(ModBlocks.RBMK_BLANK.get().asItem()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RBMK_BLANK.get())
                .pattern("RRR")
                .pattern("R R")
                .pattern("RRR")
                .define('R', ModBlocks.DECO_RBMK.get())
                .unlockedBy("has_deco_rbmk", has.apply(ModBlocks.DECO_RBMK.get().asItem()))
                .save(pWriter, MODID + ":rbmk_blank_from_deco");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RBMK_BLANK.get())
                .pattern("RRR")
                .pattern("R R")
                .pattern("RRR")
                .define('R', ModBlocks.DECO_RBMK_SMOOTH.get())
                .unlockedBy("has_deco_rbmk_smooth", has.apply(ModBlocks.DECO_RBMK_SMOOTH.get().asItem()))
                .save(pWriter, MODID + ":rbmk_blank_from_smooth");

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LADDER_STURDY.get(), 8)
                .pattern("LLL")
                .pattern("L#L")
                .pattern("LLL")
                .define('L', Blocks.LADDER)
                .define('#', ItemTags.PLANKS)
                .unlockedBy("has_ladder", has.apply(Items.LADDER))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LADDER_GOLD.get(), 8)
                .pattern("LLL")
                .pattern("L#L")
                .pattern("LLL")
                .define('L', Blocks.LADDER)
                .define('#', Items.GOLD_INGOT)
                .unlockedBy("has_ladder", has.apply(Items.LADDER))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LADDER_COPPER.get(), 8)
                .pattern("LLL")
                .pattern("L#L")
                .pattern("LLL")
                .define('L', Blocks.LADDER)
                .define('#', Items.COPPER_INGOT)
                .unlockedBy("has_ladder", has.apply(Items.LADDER))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LADDER_TITANIUM.get(), 8)
                .pattern("LLL")
                .pattern("L#L")
                .pattern("LLL")
                .define('L', Blocks.LADDER)
                .define('#', ModItems.INGOT_TITANIUM.get())
                .unlockedBy("has_titanium", has.apply(ModItems.INGOT_TITANIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LADDER_STEEL.get(), 8)
                .pattern("LLL")
                .pattern("L#L")
                .pattern("LLL")
                .define('L', Blocks.LADDER)
                .define('#', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter);


        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.TRAPDOOR_STEEL.get())
                .requires(Blocks.OAK_TRAPDOOR)
                .requires(ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_STORAGE_DRUM.get())
                .pattern("LLL")
                .pattern("L#L")
                .pattern("LLL")
                .define('L', ModItems.PLATE_LEAD.get())
                .define('#', ModItems.TANK_STEEL.get())
                .unlockedBy("has_steel_tank", has.apply(ModItems.TANK_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE.get(), 6)
                .pattern("PP")
                .define('P', ModItems.PIPE_STEEL.get())
                .unlockedBy("has_steel_pipe", has.apply(ModItems.PIPE_STEEL.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE.get())
                .requires(ModItems.DECO_PIPE_RIM.get())
                .unlockedBy("has_pipe_rim", has.apply(ModItems.DECO_PIPE_RIM.get()))
                .save(pWriter, MODID + ":deco_pipe_from_rim");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE.get())
                .requires(ModItems.DECO_PIPE_FRAMED.get())
                .unlockedBy("has_pipe_framed", has.apply(ModItems.DECO_PIPE_FRAMED.get()))
                .save(pWriter, MODID + ":deco_pipe_from_framed");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE.get())
                .requires(ModItems.DECO_PIPE_QUAD.get())
                .unlockedBy("has_pipe_quad", has.apply(ModItems.DECO_PIPE_QUAD.get()))
                .save(pWriter, MODID + ":deco_pipe_from_quad");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RIM.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE.get())
                .define('C', ModItems.PLATE_STEEL.get())
                .unlockedBy("has_deco_pipe", has.apply(ModItems.DECO_PIPE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_QUAD.get(), 4)
                .pattern("PP")
                .pattern("PP")
                .define('P', ModItems.DECO_PIPE.get())
                .unlockedBy("has_deco_pipe", has.apply(ModItems.DECO_PIPE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_FRAMED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE.get())
                .define('C', Blocks.IRON_BARS)
                .unlockedBy("has_deco_pipe", has.apply(ModItems.DECO_PIPE.get()))
                .save(pWriter, MODID + ":deco_pipe_framed_from_pipe");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_FRAMED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_RIM.get())
                .define('C', Blocks.IRON_BARS)
                .unlockedBy("has_deco_pipe_rim", has.apply(ModItems.DECO_PIPE_RIM.get()))
                .save(pWriter, MODID + ":deco_pipe_framed_from_rim");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe", has.apply(ModItems.DECO_PIPE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RIM_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_RIM.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe_rim", has.apply(ModItems.DECO_PIPE_RIM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_QUAD_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_QUAD.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe_quad", has.apply(ModItems.DECO_PIPE_QUAD.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_FRAMED_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_FRAMED.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe_framed", has.apply(ModItems.DECO_PIPE_FRAMED.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_GREEN.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe", has.apply(ModItems.DECO_PIPE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RIM_GREEN.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_RIM.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe_rim", has.apply(ModItems.DECO_PIPE_RIM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_QUAD_GREEN.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_QUAD.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe_quad", has.apply(ModItems.DECO_PIPE_QUAD.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_FRAMED_GREEN.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_FRAMED.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe_framed", has.apply(ModItems.DECO_PIPE_FRAMED.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_GREEN_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_GREEN.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe_green", has.apply(ModItems.DECO_PIPE_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RIM_GREEN_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_RIM_GREEN.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe_rim_green", has.apply(ModItems.DECO_PIPE_RIM_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_QUAD_GREEN_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_QUAD_GREEN.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe_quad_green", has.apply(ModItems.DECO_PIPE_QUAD_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_FRAMED_GREEN_RUSTED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_FRAMED_GREEN.get())
                .define('C', ModItems.POWDER_IRON.get())
                .unlockedBy("has_deco_pipe_framed_green", has.apply(ModItems.DECO_PIPE_FRAMED_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE.get())
                .define('C', Items.RED_DYE)
                .unlockedBy("has_deco_pipe", has.apply(ModItems.DECO_PIPE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RIM_RED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_RIM.get())
                .define('C', Items.RED_DYE)
                .unlockedBy("has_deco_pipe_rim", has.apply(ModItems.DECO_PIPE_RIM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_QUAD_RED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_QUAD.get())
                .define('C', Items.RED_DYE)
                .unlockedBy("has_deco_pipe_quad", has.apply(ModItems.DECO_PIPE_QUAD.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_FRAMED_RED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_FRAMED.get())
                .define('C', Items.RED_DYE)
                .unlockedBy("has_deco_pipe_framed", has.apply(ModItems.DECO_PIPE_FRAMED.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_MARKED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_GREEN.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe_green", has.apply(ModItems.DECO_PIPE_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_RIM_MARKED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_RIM_GREEN.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe_rim_green", has.apply(ModItems.DECO_PIPE_RIM_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_QUAD_MARKED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_QUAD_GREEN.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe_quad_green", has.apply(ModItems.DECO_PIPE_QUAD_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DECO_PIPE_FRAMED_MARKED.get(), 8)
                .pattern("PPP")
                .pattern("PCP")
                .pattern("PPP")
                .define('P', ModItems.DECO_PIPE_FRAMED_GREEN.get())
                .define('C', Items.GREEN_DYE)
                .unlockedBy("has_deco_pipe_framed_green", has.apply(ModItems.DECO_PIPE_FRAMED_GREEN.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.NAME_TAG)
                .pattern("SB ")
                .pattern("BPB")
                .pattern(" BP")
                .define('S', Items.STRING)
                .define('B', Items.SLIME_BALL)
                .define('P', Items.PAPER)
                .unlockedBy("has_slime_ball", has.apply(Items.SLIME_BALL))
                .save(pWriter, MODID + ":name_tag_slime");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.NAME_TAG)
                .pattern("SB ")
                .pattern("BPB")
                .pattern(" BP")
                .define('S', Items.STRING)
                .define('B', ModItemTags.ANY_TAR)
                .define('P', Items.PAPER)
                .unlockedBy("has_paper", has.apply(Items.PAPER))
                .save(pWriter, MODID + ":name_tag_tar");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.LEAD, 4)
                .pattern("RSR")
                .define('R', ModItems.PLANT_ITEM_ROPE.get())
                .define('S', Items.SLIME_BALL)
                .unlockedBy("has_rope", has.apply(ModItems.PLANT_ITEM_ROPE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RAG.get(), 4)
                .pattern("SW")
                .pattern("WS")
                .define('S', Items.STRING)
                .define('W', ItemTags.WOOL)
                .unlockedBy("has_string", has.apply(Items.STRING))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DECO_EMITTER.get())
                .pattern("IDI")
                .pattern("DRD")
                .pattern("IDI")
                .define('I', Items.IRON_INGOT)
                .define('D', Items.DIAMOND)
                .define('R', Blocks.REDSTONE_BLOCK)
                .unlockedBy("has_diamond", has.apply(Items.DIAMOND))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_CONDENSER_ITEM.get())
                .pattern("SIS")
                .pattern("ICI")
                .pattern("SIS")
                .define('S', ModItems.INGOT_STEEL.get())
                .define('I', ModItems.PLATE_IRON.get())
                .define('C', ModItems.PLATE_CAST_COPPER.get())
                .unlockedBy("has_steel_ingot", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BOOK_GUIDE_RBMK.get())
                .requires(Items.BOOK)
                .requires(Items.POTATO)
                .unlockedBy("has_potato", has.apply(Items.POTATO))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BOOK_GUIDE_STARTER.get())
                .requires(Items.BOOK)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has.apply(Items.IRON_INGOT))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CHARGER.get())
                .pattern("G")
                .pattern("S")
                .pattern("C")
                .define('G', Items.GLOWSTONE_DUST)
                .define('S', ModItems.INGOT_STEEL.get())
                .define('C', ModItems.COIL_COPPER.get())
                .unlockedBy("has_copper_coil", has.apply(ModItems.COIL_COPPER.get()))
                .save(pWriter, MODID + ":charger");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CHARGER.get(), 16)
                .pattern("G")
                .pattern("S")
                .pattern("C")
                .define('G', Blocks.GLOWSTONE)
                .define('S', ModBlocks.BLOCK_STEEL.get())
                .define('C', ModItems.COIL_COPPER_TORUS.get())
                .unlockedBy("has_copper_torus", has.apply(ModItems.COIL_COPPER_TORUS.get()))
                .save(pWriter, MODID + ":charger_bulk");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.REFUELER.get())
                .pattern("SS")
                .pattern("HC")
                .pattern("SS")
                .define('S', ModItems.PLATE_TITANIUM.get())
                .define('H', ModItems.PART_GENERIC_PISTON_HYDRAULIC.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .unlockedBy("has_hydraulic_piston", has.apply(ModItems.PART_GENERIC_PISTON_HYDRAULIC.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_IDENTIFIER.get())
                .pattern("D")
                .pattern("C")
                .pattern("P")
                .define('D', net.minecraftforge.common.Tags.Items.DYES)
                .define('C', ModItems.CIRCUIT_VACUUM_TUBE.get())
                .define('P', ModItems.PLATE_IRON.get())
                .unlockedBy("has_vacuum_tube", has.apply(ModItems.CIRCUIT_VACUUM_TUBE.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PART_GENERIC_PISTON_PNEUMATIC.get(), 4)
                .pattern(" I ")
                .pattern("CPC")
                .pattern(" I ")
                .define('I', Items.IRON_INGOT)
                .define('C', Items.COPPER_INGOT)
                .define('P', ModItems.PLATE_IRON.get())
                .unlockedBy("has_iron_plate", has.apply(ModItems.PLATE_IRON.get()))
                .save(pWriter);


        /*
// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

*/

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.HOLOTAPE_IMAGE_RESTORED.get())
                .requires(WorkbenchItems.HOLOTAPE_IMAGE_DIGAMMA.get())
                .requires(Ingredient.of(ModItems.SCREWDRIVER.get(), ModItems.SCREWDRIVER_DESH.get()))
                .requires(ModItems.DUCTTAPE.get())
                .requires(ModItems.ARMOR_POLISH.get())
                .unlockedBy("has_holotape", has.apply(WorkbenchItems.HOLOTAPE_IMAGE_DIGAMMA.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HOLOTAPE_DAMAGED.get())
                .requires(WorkbenchItems.HOLOTAPE_IMAGE_RESTORED.get())
                .requires(ModItems.UPGRADE_MUFFLER.get())
                .requires(ModItems.CRT_DISPLAY.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .unlockedBy("has_holotape", has.apply(WorkbenchItems.HOLOTAPE_IMAGE_RESTORED.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RADAR_SCREEN.get())
                .pattern("PCP")
                .pattern("SRS")
                .pattern("PCP")
                .define('P', ModItemTags.ANY_PLASTIC_INGOT)
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .define('S', ModItems.PLATE_STEEL.get())
                .define('R', ModItems.CRT_DISPLAY.get())
                .unlockedBy("has_crt_display", has.apply(ModItems.CRT_DISPLAY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RADAR_LINKER.get())
                .pattern("S")
                .pattern("C")
                .pattern("P")
                .define('S', ModItems.CRT_DISPLAY.get())
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .define('P', ModItems.PLATE_STEEL.get())
                .unlockedBy("has_crt_display", has.apply(ModItems.CRT_DISPLAY.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACHINE_CONVEYOR_PRESS.get())
                .pattern("CPC")
                .pattern("CBC")
                .pattern("CCC")
                .define('C', ModItems.PLATE_COPPER.get())
                .define('P', ModItems.MACHINE_EPRESS_ITEM.get())
                .define('B', ModItems.CONVEYOR_REGULAR.get())
                .unlockedBy("has_epress", has.apply(ModItems.MACHINE_EPRESS_ITEM.get()))
                .save(pWriter);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BALL_RESIN.get())
                .pattern("DD")
                .pattern("DD")
                .define('D', Blocks.DANDELION)
                .unlockedBy("has_dandelion", has.apply(Blocks.DANDELION.asItem()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PARTS_LEGENDARY_T1.get())
                .requires(ModItems.INGOT_CHAINSTEEL.get())
                .requires(ModItems.INGOT_ASBESTOS.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .unlockedBy("has_chainsteel", has.apply(ModItems.INGOT_CHAINSTEEL.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PARTS_LEGENDARY_T1.get(), 3)
                .requires(ModItems.PARTS_LEGENDARY_T2.get())
                .unlockedBy("has_legendary_t2", has.apply(ModItems.PARTS_LEGENDARY_T2.get()))
                .save(pWriter, MODID + ":parts_legendary_t1_from_t2");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PARTS_LEGENDARY_T2.get())
                .requires(ModItems.INGOT_CHAINSTEEL.get())
                .requires(ModItems.INGOT_BISMUTH.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .unlockedBy("has_chainsteel", has.apply(ModItems.INGOT_CHAINSTEEL.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PARTS_LEGENDARY_T2.get(), 3)
                .requires(ModItems.PARTS_LEGENDARY_T3.get())
                .unlockedBy("has_legendary_t3", has.apply(ModItems.PARTS_LEGENDARY_T3.get()))
                .save(pWriter, MODID + ":parts_legendary_t2_from_t3");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PARTS_LEGENDARY_T3.get())
                .requires(ModItems.INGOT_CHAINSTEEL.get())
                .requires(ModItems.INGOT_SMORE.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .unlockedBy("has_chainsteel", has.apply(ModItems.INGOT_CHAINSTEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SAWBLADE.get())
                .pattern("III")
                .pattern("ICI")
                .pattern("III")
                .define('I', ModItems.PLATE_STEEL.get())
                .define('C', Items.IRON_INGOT)
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        /*
// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.
*/

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FOUNDRY_BASIN.get())
                .pattern("B B")
                .pattern("B B")
                .pattern("BSB")
                .define('B', ModItems.INGOT_FIREBRICK.get())
                .define('S', Blocks.STONE_SLAB)
                .unlockedBy("has_firebrick", has.apply(ModItems.INGOT_FIREBRICK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FOUNDRY_MOLD.get())
                .pattern("B B")
                .pattern("BSB")
                .define('B', ModItems.INGOT_FIREBRICK.get())
                .define('S', Blocks.STONE_SLAB)
                .unlockedBy("has_firebrick", has.apply(ModItems.INGOT_FIREBRICK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FOUNDRY_CHANNEL.get(), 4)
                .pattern("B B")
                .pattern(" S ")
                .define('B', ModItems.INGOT_FIREBRICK.get())
                .define('S', Blocks.STONE_SLAB)
                .unlockedBy("has_firebrick", has.apply(ModItems.INGOT_FIREBRICK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FOUNDRY_OUTLET.get())
                .requires(ModItems.FOUNDRY_CHANNEL.get())
                .requires(ModItems.PLATE_STEEL.get())
                .unlockedBy("has_foundry_channel", has.apply(ModItems.FOUNDRY_CHANNEL.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FOUNDRY_SLAGTAP.get())
                .requires(ModItems.FOUNDRY_CHANNEL.get())
                .requires(Blocks.STONE_BRICKS)
                .unlockedBy("has_foundry_channel", has.apply(ModItems.FOUNDRY_CHANNEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOLD_BASE.get())
                .pattern(" B ")
                .pattern("BIB")
                .pattern(" B ")
                .define('B', ModItems.INGOT_FIREBRICK.get())
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_firebrick", has.apply(ModItems.INGOT_FIREBRICK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.BRICK_FIRE.get())
                .pattern("BB")
                .pattern("BB")
                .define('B', ModItems.INGOT_FIREBRICK.get())
                .unlockedBy("has_firebrick", has.apply(ModItems.INGOT_FIREBRICK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.INGOT_FIREBRICK.get(), 4)
                .requires(ModItems.BRICK_FIRE.get())
                .unlockedBy("has_firebrick_block", has.apply(ModItems.BRICK_FIRE.get()))
                .save(pWriter);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FOUNDRY_TANK.get())
                .pattern("B B")
                .pattern("I I")
                .pattern("BSB")
                .define('B', ModItems.INGOT_FIREBRICK.get())
                .define('I', ModItems.INGOT_STEEL.get())
                .define('S', Blocks.STONE_SLAB)
                .unlockedBy("has_firebrick", has.apply(ModItems.INGOT_FIREBRICK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FILING_CABINET_STEEL_ITEM.get())
                .pattern(" P ")
                .pattern("PIP")
                .pattern(" P ")
                .define('P', ModItems.PLATE_STEEL.get())
                .define('I', ModItems.PLATE_POLYMER.get())
                .unlockedBy("has_steel_plate", has.apply(ModItems.PLATE_STEEL.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.VINYL_TILE_LARGE_ITEM.get(), 4)
                .pattern(" I ")
                .pattern("IBI")
                .pattern(" I ")
                .define('I', ModItems.PLATE_POLYMER.get())
                .define('B', ModItems.BRICK_LIGHT.get())
                .unlockedBy("has_polymer_plate", has.apply(ModItems.PLATE_POLYMER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.VINYL_TILE_SMALL_ITEM.get(), 4)
                .pattern("BB")
                .pattern("BB")
                .define('B', ModItems.VINYL_TILE_LARGE_ITEM.get())
                .unlockedBy("has_vinyl_tile_large", has.apply(ModItems.VINYL_TILE_LARGE_ITEM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.VINYL_TILE_LARGE_ITEM.get())
                .requires(ModItems.VINYL_TILE_SMALL_ITEM.get())
                .unlockedBy("has_vinyl_tile_small", has.apply(ModItems.VINYL_TILE_SMALL_ITEM.get()))
                .save(pWriter, MODID + ":vinyl_tile_large_from_small");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.UPGRADE_5G.get())
                .requires(ModItems.UPGRADE_TEMPLATE.get())
                .requires(ModItems.GEM_ALEXANDRITE.get())
                .unlockedBy("has_upgrade_template", has.apply(ModItems.UPGRADE_TEMPLATE.get()))
                .save(pWriter);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_INTAKE.get())
                .pattern("GGG")
                .pattern("PMP")
                .pattern("PTP")
                .define('G', ModItems.STEEL_GRATE.get())
                .define('P', ModItems.PLATE_STEEL.get())
                .define('M', ModItems.MOTOR.get())
                .define('T', ModItems.TANK_STEEL.get())
                .unlockedBy("has_motor", has.apply(ModItems.MOTOR.get()))
                .save(pWriter);


        if (GeneralConfig.ENABLE_LBSM && GeneralConfig.ENABLE_LBSM_SIMPLE_CRAFTING) {

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CORDITE.get(), 3)
                    .requires(ModItems.BALLISTITE.get())
                    .requires(Items.GUNPOWDER)
                    .requires(ItemTags.WOOL)
                    .unlockedBy("has_ballistite", has.apply(ModItems.BALLISTITE.get()))
                    .save(pWriter);

            /*
            // Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

             */

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ORE_URANIUM.get())
                    .requires(ModItems.ORE_URANIUM_SCORCHED.get())
                    .requires(Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_uranium", has.apply(ModItems.ORE_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_uranium_ore_clean");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ORE_URANIUM.get(), 8)
                    .pattern("OOO")
                    .pattern("OBO")
                    .pattern("OOO")
                    .define('O', ModItems.ORE_URANIUM_SCORCHED.get())
                    .define('B', Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_uranium", has.apply(ModItems.ORE_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_uranium_ore_clean_bulk");

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ORE_NETHER_URANIUM.get())
                    .requires(ModItems.ORE_NETHER_URANIUM_SCORCHED.get())
                    .requires(Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_nether_uranium", has.apply(ModItems.ORE_NETHER_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_nether_uranium_ore_clean");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ORE_NETHER_URANIUM.get(), 8)
                    .pattern("OOO")
                    .pattern("OBO")
                    .pattern("OOO")
                    .define('O', ModItems.ORE_NETHER_URANIUM_SCORCHED.get())
                    .define('B', Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_nether_uranium", has.apply(ModItems.ORE_NETHER_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_nether_uranium_ore_clean_bulk");

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ORE_GNEISS_URANIUM.get())
                    .requires(ModItems.ORE_GNEISS_URANIUM_SCORCHED.get())
                    .requires(Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_gneiss_uranium", has.apply(ModItems.ORE_GNEISS_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_gneiss_uranium_ore_clean");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ORE_GNEISS_URANIUM.get(), 8)
                    .pattern("OOO")
                    .pattern("OBO")
                    .pattern("OOO")
                    .define('O', ModItems.ORE_GNEISS_URANIUM_SCORCHED.get())
                    .define('B', Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_gneiss_uranium", has.apply(ModItems.ORE_GNEISS_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_gneiss_uranium_ore_clean_bulk");

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ORE_URANIUM.get())
                    .requires(ModItems.ORE_SELLAFIELD_URANIUM_SCORCHED.get())
                    .requires(Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_sellafield_uranium", has.apply(ModItems.ORE_SELLAFIELD_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_sellafield_uranium_ore_clean");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ORE_URANIUM.get(), 8)
                    .pattern("OOO")
                    .pattern("OBO")
                    .pattern("OOO")
                    .define('O', ModItems.ORE_SELLAFIELD_URANIUM_SCORCHED.get())
                    .define('B', Items.WATER_BUCKET)
                    .unlockedBy("has_scorched_sellafield_uranium", has.apply(ModItems.ORE_SELLAFIELD_URANIUM_SCORCHED.get()))
                    .save(pWriter, MODID + ":lbsm_sellafield_uranium_ore_clean_bulk");
        }

        if (GeneralConfig.ENABLE_LBSM && GeneralConfig.ENABLE_LBSM_SIMPLE_CRAFTING) {

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_IRON.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', Items.IRON_INGOT)
                    .unlockedBy("has_iron", has.apply(Items.IRON_INGOT))
                    .save(pWriter, MODID + ":lbsm_plate_iron");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_GOLD.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', Items.GOLD_INGOT)
                    .unlockedBy("has_gold", has.apply(Items.GOLD_INGOT))
                    .save(pWriter, MODID + ":lbsm_plate_gold");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_ALUMINIUM.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_ALUMINIUM.get())
                    .unlockedBy("has_aluminium", has.apply(ModItems.INGOT_ALUMINIUM.get()))
                    .save(pWriter, MODID + ":lbsm_plate_aluminium");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_TITANIUM.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_TITANIUM.get())
                    .unlockedBy("has_titanium", has.apply(ModItems.INGOT_TITANIUM.get()))
                    .save(pWriter, MODID + ":lbsm_plate_titanium");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_COPPER.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', Items.COPPER_INGOT)
                    .unlockedBy("has_copper", has.apply(Items.COPPER_INGOT))
                    .save(pWriter, MODID + ":lbsm_plate_copper");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_LEAD.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_LEAD.get())
                    .unlockedBy("has_lead", has.apply(ModItems.INGOT_LEAD.get()))
                    .save(pWriter, MODID + ":lbsm_plate_lead");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_STEEL.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_STEEL.get())
                    .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                    .save(pWriter, MODID + ":lbsm_plate_steel");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_SCHRABIDIUM.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_SCHRABIDIUM.get())
                    .unlockedBy("has_schrabidium", has.apply(ModItems.INGOT_SCHRABIDIUM.get()))
                    .save(pWriter, MODID + ":lbsm_plate_schrabidium");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_SATURNITE.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_SATURNITE.get())
                    .unlockedBy("has_saturnite", has.apply(ModItems.INGOT_SATURNITE.get()))
                    .save(pWriter, MODID + ":lbsm_plate_saturnite");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLATE_COMBINE_STEEL.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_COMBINE_STEEL.get())
                    .unlockedBy("has_combine_steel", has.apply(ModItems.INGOT_COMBINE_STEEL.get()))
                    .save(pWriter, MODID + ":lbsm_plate_combine_steel");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.NEUTRON_REFLECTOR.get(), 4)
                    .pattern("##")
                    .pattern("##")
                    .define('#', ModItems.INGOT_TUNGSTEN.get())
                    .unlockedBy("has_tungsten", has.apply(ModItems.INGOT_TUNGSTEN.get()))
                    .save(pWriter, MODID + ":lbsm_neutron_reflector");

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOOK_OF_.get())
                    .pattern("BGB")
                    .pattern("GAG")
                    .pattern("BGB")
                    .define('B', ModItems.EGG_BALEFIRE_SHARD.get())
                    .define('G', Items.GOLD_INGOT)
                    .define('A', Items.BOOK)
                    .unlockedBy("has_balefire_shard", has.apply(ModItems.EGG_BALEFIRE_SHARD.get()))
                    .save(pWriter, MODID + ":lbsm_book_of");
        }


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOLT_STEEL.get(), 16)
                .pattern("#")
                .pattern("#")
                .define('#', ModItems.INGOT_STEEL.get())
                .unlockedBy("has_steel", has.apply(ModItems.INGOT_STEEL.get()))
                .save(pWriter, MODID + ":lbsm_bolt_steel");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOLT_LEAD.get(), 16)
                .pattern("#")
                .pattern("#")
                .define('#', ModItems.INGOT_LEAD.get())
                .unlockedBy("has_lead", has.apply(ModItems.INGOT_LEAD.get()))
                .save(pWriter, MODID + ":lbsm_bolt_lead");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOLT_TUNGSTEN.get(), 16)
                .pattern("#")
                .pattern("#")
                .define('#', ModItems.INGOT_TUNGSTEN.get())
                .unlockedBy("has_tungsten", has.apply(ModItems.INGOT_TUNGSTEN.get()))
                .save(pWriter, MODID + ":lbsm_bolt_tungsten");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOLT_DURA_STEEL.get(), 16)
                .pattern("#")
                .pattern("#")
                .define('#', ModItems.INGOT_DURA_STEEL.get())
                .unlockedBy("has_dura_steel", has.apply(ModItems.INGOT_DURA_STEEL.get()))
                .save(pWriter, MODID + ":lbsm_bolt_dura_steel");


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STRUCT_LAUNCHER_CORE.get())
                .pattern("SCS")
                .pattern("SIS")
                .pattern("BEB")
                .define('S', ModItems.STEEL_SCAFFOLD_STEEL.get())
                .define('I', Blocks.IRON_BARS)
                .define('C', ModItems.CIRCUIT_BASIC.get())
                .define('B', ModItems.STRUCT_LAUNCHER.get())
                .define('E', ModItems.BATTERY_PACK_BATTERY_LEAD.get())
                .unlockedBy("has_struct_launcher", has.apply(ModItems.STRUCT_LAUNCHER.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STRUCT_LAUNCHER_CORE_LARGE.get())
                .pattern("SIS")
                .pattern("ICI")
                .pattern("BEB")
                .define('S', ModItems.CIRCUIT_ADVANCED.get())
                .define('I', Blocks.IRON_BARS)
                .define('C', ModItems.CIRCUIT_ADVANCED.get())
                .define('B', ModItems.STRUCT_LAUNCHER.get())
                .define('E', ModItems.BATTERY_PACK_BATTERY_LEAD.get())
                .unlockedBy("has_advanced_circuit", has.apply(ModItems.CIRCUIT_ADVANCED.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LAUNCH_CODE.get())
                .requires(ModItems.LAUNCH_CODE_PIECE.get(), 8)
                .requires(ModItems.CIRCUIT_ADVANCED.get())
                .unlockedBy("has_launch_code_piece", has.apply(ModItems.LAUNCH_CODE_PIECE.get()))
                .save(pWriter);


        /*
if (!GeneralConfig.enable528) {

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RBMK_CRANE_CONSOLE.get())
            .pattern("BCD")
            .pattern("DDD")
            .define('B', ModItems.INGOT_BORON.get())
            .define('C', ModItems.CIRCUIT_ANALOG.get())
            .define('D', ModItems.DECO_RBMK.get())
            .unlockedBy("has_analog_circuit", has.apply(ModItems.CIRCUIT_ANALOG.get()))
            .save(pWriter);


}
*/

        /*
// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.
*/

        /*
// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.
*/

        // Сборочные рецепты компонентов CM перенесены в WorkbenchWaveOneRecipes.

        // Сборочные рецепты компонентов CM перенесены в WorkbenchWaveOneRecipes.

        /*
// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.

// Рецепт перенесён в WorkbenchWaveOneRecipes: #319.
*/

    }

    private static void generateAmsRecipes(Consumer<FinishedRecipe> pWriter) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.RUNE_BLANK.get())
                .pattern("PSP")
                .pattern("SDS")
                .pattern("PSP")
                .define('P', ModItems.POWDER_MAGIC.get())
                .define('S', ModItemTags.INGOTS_STARMETAL)
                .define('D', ModItems.CIRCUIT_BISMOID.get())
                .unlockedBy("has_circuit_bismoid", has.apply(ModItems.CIRCUIT_BISMOID.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.RUNE_ISA.get())
                .requires(WorkbenchItems.RUNE_BLANK.get())
                .requires(ModItems.POWDER_SPARK_MIX.get())
                .requires(ModItems.SINGULARITY_COUNTER_RESONANT.get())
                .unlockedBy("has_rune_blank", has.apply(WorkbenchItems.RUNE_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.RUNE_DAGAZ.get())
                .requires(WorkbenchItems.RUNE_BLANK.get())
                .requires(ModItems.POWDER_SPARK_MIX.get())
                .requires(ModItems.SINGULARITY.get())
                .unlockedBy("has_rune_blank", has.apply(WorkbenchItems.RUNE_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.RUNE_HAGALAZ.get())
                .requires(WorkbenchItems.RUNE_BLANK.get())
                .requires(ModItems.POWDER_SPARK_MIX.get())
                .requires(ModItems.SINGULARITY_SUPER_HEATED.get())
                .unlockedBy("has_rune_blank", has.apply(WorkbenchItems.RUNE_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.RUNE_JERA.get())
                .requires(WorkbenchItems.RUNE_BLANK.get())
                .requires(ModItems.POWDER_SPARK_MIX.get())
                .requires(ModItems.SINGULARITY_SPARK.get())
                .unlockedBy("has_rune_blank", has.apply(WorkbenchItems.RUNE_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.RUNE_THURISAZ.get())
                .requires(WorkbenchItems.RUNE_BLANK.get())
                .requires(ModItems.POWDER_SPARK_MIX.get())
                .requires(ModItems.BLACK_HOLE.get())
                .unlockedBy("has_rune_blank", has.apply(WorkbenchItems.RUNE_BLANK.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.AMS_LENS.get())
                .pattern("PDP")
                .pattern("GDG")
                .pattern("PDP")
                .define('P', ModItems.PLATE_DINEUTRONIUM.get())
                .define('G', ModItems.REINFORCED_GLASS.get())
                .define('D', Items.DIAMOND_BLOCK)
                .unlockedBy("has_plate_dineutronium", has.apply(ModItems.PLATE_DINEUTRONIUM.get()))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_BLANK.get())
                .pattern("TET")
                .pattern("ETE")
                .pattern("TET")
                .define('T', ModItems.POWDER_TENNESSINE.get())
                .define('E', ModItems.INGOT_EUPHEMIUM.get())
                .unlockedBy("has_ingot_euphemium", has.apply(ModItems.INGOT_EUPHEMIUM.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_LITHIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_ISA.get(), 2)
                .requires(WorkbenchItems.RUNE_JERA.get(), 2)
                .requires(Ingredient.of(ModItemTags.DUSTS_LITHIUM), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_BERYLLIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_ISA.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get())
                .requires(WorkbenchItems.RUNE_JERA.get(), 2)
                .requires(Ingredient.of(ModItemTags.DUSTS_BERYLLIUM), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_COPPER.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get(), 2)
                .requires(WorkbenchItems.RUNE_JERA.get(), 2)
                .requires(Ingredient.of(ModItemTags.DUSTS_COPPER), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_COBALT.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get())
                .requires(WorkbenchItems.RUNE_HAGALAZ.get())
                .requires(WorkbenchItems.RUNE_JERA.get(), 2)
                .requires(Ingredient.of(ModItemTags.DUSTS_COBALT), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_TUNGSTEN.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_HAGALAZ.get(), 2)
                .requires(WorkbenchItems.RUNE_JERA.get(), 2)
                .requires(ModItems.POWDER_TUNGSTEN.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_ALUMINIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_ISA.get(), 2)
                .requires(WorkbenchItems.RUNE_JERA.get())
                .requires(WorkbenchItems.RUNE_THURISAZ.get())
                .requires(ModItems.POWDER_ALUMINIUM.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_IRON.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_ISA.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get())
                .requires(WorkbenchItems.RUNE_JERA.get())
                .requires(WorkbenchItems.RUNE_THURISAZ.get())
                .requires(Ingredient.of(ModItemTags.DUSTS_IRON), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_STRONTIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get(), 2)
                .requires(WorkbenchItems.RUNE_JERA.get())
                .requires(WorkbenchItems.RUNE_THURISAZ.get())
                .requires(ModItems.POWDER_STRONTIUM.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_NIOBIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get())
                .requires(WorkbenchItems.RUNE_HAGALAZ.get())
                .requires(WorkbenchItems.RUNE_JERA.get())
                .requires(WorkbenchItems.RUNE_THURISAZ.get())
                .requires(Ingredient.of(ModItemTags.DUSTS_NIOBIUM), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_CERIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_HAGALAZ.get(), 2)
                .requires(WorkbenchItems.RUNE_JERA.get())
                .requires(WorkbenchItems.RUNE_THURISAZ.get())
                .requires(ModItems.POWDER_CERIUM.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_CAESIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_ISA.get(), 2)
                .requires(WorkbenchItems.RUNE_THURISAZ.get(), 2)
                .requires(ModItems.POWDER_CAESIUM.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_THORIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_ISA.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get())
                .requires(WorkbenchItems.RUNE_THURISAZ.get(), 2)
                .requires(Ingredient.of(ModItemTags.DUSTS_THORIUM), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_EUPHEMIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get(), 2)
                .requires(WorkbenchItems.RUNE_THURISAZ.get(), 2)
                .requires(ModItems.POWDER_EUPHEMIUM.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_SCHRABIDIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_DAGAZ.get())
                .requires(WorkbenchItems.RUNE_HAGALAZ.get())
                .requires(WorkbenchItems.RUNE_THURISAZ.get(), 2)
                .requires(ModItems.POWDER_SCHRABIDIUM.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WorkbenchItems.AMS_CATALYST_DINEUTRONIUM.get())
                .requires(WorkbenchItems.AMS_CATALYST_BLANK.get())
                .requires(WorkbenchItems.RUNE_HAGALAZ.get(), 2)
                .requires(WorkbenchItems.RUNE_THURISAZ.get(), 2)
                .requires(ModItems.POWDER_DINEUTRONIUM.get(), 4)
                .unlockedBy("has_ams_catalyst_blank", has.apply(WorkbenchItems.AMS_CATALYST_BLANK.get()))
                .save(pWriter);
    }

    private static void generateBiomassRecipes(Consumer<FinishedRecipe> pWriter) {
        biomassRecipe(pWriter, "sawdust", Ingredient.of(ModItems.POWDER_SAWDUST.get()), 5, 0);

        biomassRecipe(pWriter, "apple", Ingredient.of(Items.APPLE), 2, 3);
        biomassRecipe(pWriter, "sugar_cane", Ingredient.of(Items.SUGAR_CANE), 2, 3);
        biomassRecipe(pWriter, "rotten_flesh", Ingredient.of(Items.ROTTEN_FLESH), 2, 3);
        biomassRecipe(pWriter, "carrot", Ingredient.of(Items.CARROT), 2, 6);
        biomassRecipe(pWriter, "potato", Ingredient.of(Items.POTATO), 2, 6);
        biomassRecipe(pWriter, "saplings", Ingredient.of(ItemTags.SAPLINGS), 2, 6);
        biomassRecipe(pWriter, "leaves", Ingredient.of(ItemTags.LEAVES), 2, 6);
        biomassRecipe(pWriter, "pumpkin", Ingredient.of(Items.PUMPKIN), 2, 1);
        biomassRecipe(pWriter, "melon", Ingredient.of(Items.MELON), 2, 1);
        biomassRecipe(pWriter, "cactus", Ingredient.of(Items.CACTUS), 2, 3);
        biomassRecipe(pWriter, "wheat", Ingredient.of(Items.WHEAT), 2, 6);

        biomassRecipe(pWriter, "beetroot", Ingredient.of(Items.BEETROOT), 2, 6);
        biomassRecipe(pWriter, "sweet_berries", Ingredient.of(Items.SWEET_BERRIES), 2, 6);
        biomassRecipe(pWriter, "glow_berries", Ingredient.of(Items.GLOW_BERRIES), 2, 6);
        biomassRecipe(pWriter, "kelp", Ingredient.of(Items.KELP), 2, 6);
        biomassRecipe(pWriter, "bamboo", Ingredient.of(Items.BAMBOO), 2, 6);
        biomassRecipe(pWriter, "nether_wart", Ingredient.of(Items.NETHER_WART), 2, 6);
        biomassRecipe(pWriter, "chorus_fruit", Ingredient.of(Items.CHORUS_FRUIT), 2, 3);
        biomassRecipe(pWriter, "cocoa_beans", Ingredient.of(Items.COCOA_BEANS), 2, 6);

        biomassRecipe(pWriter, "vine", Ingredient.of(Items.VINE), 2, 6);
        biomassRecipe(pWriter, "glow_lichen", Ingredient.of(Items.GLOW_LICHEN), 2, 6);
        biomassRecipe(pWriter, "moss_block", Ingredient.of(Items.MOSS_BLOCK), 2, 1);
        biomassRecipe(pWriter, "moss_carpet", Ingredient.of(Items.MOSS_CARPET), 2, 6);
        biomassRecipe(pWriter, "azalea", Ingredient.of(Items.AZALEA), 2, 3);
        biomassRecipe(pWriter, "flowering_azalea", Ingredient.of(Items.FLOWERING_AZALEA), 2, 3);
        biomassRecipe(pWriter, "mangrove_propagule", Ingredient.of(Items.MANGROVE_PROPAGULE), 2, 6);
        biomassRecipe(pWriter, "hanging_roots", Ingredient.of(Items.HANGING_ROOTS), 2, 6);
        biomassRecipe(pWriter, "big_dripleaf", Ingredient.of(Items.BIG_DRIPLEAF), 2, 3);
        biomassRecipe(pWriter, "small_dripleaf", Ingredient.of(Items.SMALL_DRIPLEAF), 2, 6);
        biomassRecipe(pWriter, "spore_blossom", Ingredient.of(Items.SPORE_BLOSSOM), 2, 3);
        biomassRecipe(pWriter, "torchflower", Ingredient.of(Items.TORCHFLOWER), 2, 3);
        biomassRecipe(pWriter, "pitcher_plant", Ingredient.of(Items.PITCHER_PLANT), 2, 3);
        biomassRecipe(pWriter, "pink_petals", Ingredient.of(Items.PINK_PETALS), 2, 6);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BIOMASS.get(), 4)
                .requires(ModItems.PLANT_FLOWER_WEED.get(), 6)
                .unlockedBy("has_weed", has.apply(ModItems.PLANT_FLOWER_WEED.get()))
                .save(pWriter, MODID + ":biomass_from_weed");
    }

    private static void biomassRecipe(
            Consumer<FinishedRecipe> pWriter,
            String name,
            Ingredient ingredient,
            int sawdustCount,
            int ingredientCount
    ) {
        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, ModItems.BIOMASS.get(), 4)
                .requires(Items.SUGAR)
                .requires(ModItems.POWDER_SAWDUST.get(), sawdustCount)
                .unlockedBy("has_sawdust", has.apply(ModItems.POWDER_SAWDUST.get()));

        if (ingredientCount > 0) {
            builder.requires(ingredient, ingredientCount);
        }

        builder.save(pWriter, MODID + ":biomass_from_" + name);
    }

    private record BlockShape(
            RegistryObject<Block> source,
            RegistryObject<Block> result
    ) {}

    private static final List<BlockShape> SLABS = List.of(
            new BlockShape(ModBlocks.CONCRETE_SMOOTH, ModBlocks.CONCRETE_SLAB_CONCRETE_SMOOTH),
            new BlockShape(ModBlocks.CONCRETE, ModBlocks.CONCRETE_SLAB_CONCRETE),
            new BlockShape(ModBlocks.CONCRETE_ASBESTOS, ModBlocks.CONCRETE_SLAB_CONCRETE_ASBESTOS),
            new BlockShape(ModBlocks.DUCRETE_SMOOTH, ModBlocks.CONCRETE_SLAB_DUCRETE_SMOOTH),
            new BlockShape(ModBlocks.DUCRETE, ModBlocks.CONCRETE_SLAB_DUCRETE),
            new BlockShape(ModBlocks.ASPHALT, ModBlocks.CONCRETE_SLAB_ASPHALT),

            new BlockShape(ModBlocks.BRICK_CONCRETE, ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE),
            new BlockShape(ModBlocks.BRICK_CONCRETE_MOSSY, ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE_MOSSY),
            new BlockShape(ModBlocks.BRICK_CONCRETE_CRACKED, ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE_CRACKED),
            new BlockShape(ModBlocks.BRICK_CONCRETE_BROKEN, ModBlocks.CONCRETE_BRICK_SLAB_BRICK_CONCRETE_BROKEN),
            new BlockShape(ModBlocks.BRICK_DUCRETE, ModBlocks.CONCRETE_BRICK_SLAB_BRICK_DUCRETE),

            new BlockShape(ModBlocks.REINFORCED_STONE, ModBlocks.BRICK_SLAB_REINFORCED_STONE),
            new BlockShape(ModBlocks.REINFORCED_BRICK, ModBlocks.BRICK_SLAB_REINFORCED_BRICK),
            new BlockShape(ModBlocks.BRICK_OBSIDIAN, ModBlocks.BRICK_SLAB_BRICK_OBSIDIAN),
            new BlockShape(ModBlocks.BRICK_LIGHT, ModBlocks.BRICK_SLAB_BRICK_LIGHT),
            new BlockShape(ModBlocks.BRICK_COMPOUND, ModBlocks.BRICK_SLAB_BRICK_COMPOUND),
            new BlockShape(ModBlocks.BRICK_ASBESTOS, ModBlocks.BRICK_SLAB_BRICK_ASBESTOS),
            new BlockShape(ModBlocks.BRICK_FIRE, ModBlocks.BRICK_SLAB_BRICK_FIRE)
    );

    private static final List<BlockShape> STAIRS = List.of(
            new BlockShape(ModBlocks.CONCRETE_SMOOTH, ModBlocks.CONCRETE_SMOOTH_STAIRS),
            new BlockShape(ModBlocks.CONCRETE, ModBlocks.CONCRETE_STAIRS),
            new BlockShape(ModBlocks.CONCRETE_ASBESTOS, ModBlocks.CONCRETE_ASBESTOS_STAIRS),
            new BlockShape(ModBlocks.DUCRETE_SMOOTH, ModBlocks.DUCRETE_SMOOTH_STAIRS),
            new BlockShape(ModBlocks.DUCRETE, ModBlocks.DUCRETE_STAIRS),

            new BlockShape(ModBlocks.BRICK_CONCRETE, ModBlocks.BRICK_CONCRETE_STAIRS),
            new BlockShape(ModBlocks.BRICK_CONCRETE_MOSSY, ModBlocks.BRICK_CONCRETE_MOSSY_STAIRS),
            new BlockShape(ModBlocks.BRICK_CONCRETE_CRACKED, ModBlocks.BRICK_CONCRETE_CRACKED_STAIRS),
            new BlockShape(ModBlocks.BRICK_CONCRETE_BROKEN, ModBlocks.BRICK_CONCRETE_BROKEN_STAIRS),
            new BlockShape(ModBlocks.BRICK_DUCRETE, ModBlocks.BRICK_DUCRETE_STAIRS),

            new BlockShape(ModBlocks.REINFORCED_STONE, ModBlocks.REINFORCED_STONE_STAIRS),
            new BlockShape(ModBlocks.REINFORCED_BRICK, ModBlocks.REINFORCED_BRICK_STAIRS),
            new BlockShape(ModBlocks.BRICK_OBSIDIAN, ModBlocks.BRICK_OBSIDIAN_STAIRS),
            new BlockShape(ModBlocks.BRICK_LIGHT, ModBlocks.BRICK_LIGHT_STAIRS),
            new BlockShape(ModBlocks.BRICK_COMPOUND, ModBlocks.BRICK_COMPOUND_STAIRS),
            new BlockShape(ModBlocks.BRICK_ASBESTOS, ModBlocks.BRICK_ASBESTOS_STAIRS),
            new BlockShape(ModBlocks.BRICK_FIRE, ModBlocks.BRICK_FIRE_STAIRS),
            new BlockShape(ModBlocks.ASPHALT, ModBlocks.ASPHALT_STAIRS),
            new BlockShape(ModBlocks.LIGHTSTONE_TILE, ModBlocks.LIGHTSTONE_TILE_STAIRS),
            new BlockShape(ModBlocks.LIGHTSTONE_BRICKS, ModBlocks.LIGHTSTONE_BRICKS_STAIRS)
    );
}
