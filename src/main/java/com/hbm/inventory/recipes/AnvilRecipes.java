package com.hbm.inventory.recipes;

import com.hbm.config.GeneralConfig;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import com.hbm.items.special.ItemHot;
import com.hbm.items.special.ItemHotDusted;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.items.fluid.ItemFluidCanister;
import com.hbm.util.RefStrings;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.hbm.util.ResLocation.ResLocation;


public class AnvilRecipes{

    public static List<AnvilSmithingRecipe> smithingRecipes = new ArrayList<>();
    public static List<AnvilConstructionRecipe> constructionRecipes = new ArrayList<>();

    public static void register() {
        registerSmithing();
        registerConstruction();
    }

    // Форма на три литые пластины и обработка еды реализованы в registerSmithing.
    // ===== Ревизия #420: отключённые заготовки, не регистрируются =====
    // Позиции 10 и 35 реализованы ниже через ModArmorItems.
    // Дополнительные семейства: требуется сверка данных материалов, а не повторение уже активных SHELL/PIPE.
    // addMoldRecipe(ModItems.MOLD_PLATES_CAST.get(), new TagStack(ItemTags.create(ResLocation("forge", "plate_casts")), 3));
    // smithingRecipes.add(new AnvilSmithingCyanideRecipe()); // Блокер: специальная операция, не обычный статический рецепт.
    // 10: Блокеры (предполагаемые ID): WINGS_MURK, WINGS_LIMP
    // smithingRecipes.add(new AnvilSmithingRecipe(1916169, new ItemStack(ModItems.WINGS_MURK.get(), 1), new ComparableStack(ModItems.WINGS_LIMP.get()), new ComparableStack(ModItems.PARTICLE_TACHYON.get())));

    // 11: Рецепт перенесён.

    // 19: Блокеры (предполагаемые ID): MACHINE_ANNIHILATOR
    // constructionRecipes.add(new AnvilConstructionRecipe( new AStack[] {new ComparableStack(Blocks.STONE_BRICKS, 16), new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16), new TagStack(ItemTags.create(ResLocation("forge", "ingots/iron")), 8), new TagStack(ItemTags.create(ResLocation("forge", "ingots/copper")), 8)}, new AnvilOutput(new ItemStack(ModBlocks.MACHINE_ANNIHILATOR.get()))).setTier(2));
    // 19: Рецепт перенесён.

    // 35: Блокеры (предполагаемые ID): WINGS_LIMP
    // constructionRecipes.add(new AnvilConstructionRecipe( new AStack[] { new ComparableStack(Items.BONE, 16), new ComparableStack(Items.LEATHER, 4), new ComparableStack(Items.FEATHER, 24) }, new AnvilOutput(new ItemStack(ModItems.WINGS_LIMP.get()))).setTier(2));

    // 36: Рецепт перенесён.

    // 37: Рецепт перенесён.

    // 43: Рецепт перенесён.

    // 73: Кассеты сирены 1–10 перенесены. Варианты 11–20 ещё ожидают переноса.
    // 73: Все 20 кассет сирены регистрируются в registerSirenTrackRecipes.

    // 78: Рецепт перенесён.

    // 105: Блокеры (предполагаемые ID): REACTOR_RESEARCH
    // constructionRecipes.add(new AnvilConstructionRecipe( new ComparableStack(ModBlocks.REACTOR_RESEARCH.get()), new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.INGOT_STEEL.get(), 8)), new AnvilOutput(new ItemStack(ModItems.INGOT_TCALLOY.get(), 4)), new AnvilOutput(new ItemStack(ModItems.MOTOR_DESH.get(), 2)), new AnvilOutput(new ItemStack(ModItems.INGOT_BORON.get(), 5)), new AnvilOutput(new ItemStack(ModItems.PLATE_LEAD.get(), 8)), new AnvilOutput(new ItemStack(ModItems.CRT_DISPLAY.get(), 3)), new AnvilOutput(new ItemStack(ModItems.CIRCUIT_BASIC.get(), 1)), new AnvilOutput(new ItemStack(ModItems.CIRCUIT_BASIC.get(), 1), 0.5F), }).setTier(4));

    private static void addMoldRecipe(Item outputMold, AStack demo) {
        smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(outputMold),
                demo, new ComparableStack(ModItems.MOLD_BASE.get()), false, true));
    }

    public static void registerSmithing() {
        smithingRecipes.add(new AnvilSmithingRenameRecipe());
        smithingRecipes.add(new AnvilSmithingRecipe(1916169, new ItemStack(ModArmorItems.WINGS_MURK.get()),
                new ComparableStack(ModArmorItems.WINGS_LIMP.get()),
                new ComparableStack(ModItems.PARTICLE_TACHYON.get())));
        smithingRecipes.add(new AnvilSmithingRecipe(4, new ItemStack(ModItems.FLASK_INFUSION_SHIELD.get()),
                new ComparableStack(ModItems.GEM_ALEXANDRITE.get()),
                new ComparableStack(ModItems.BOTTLE_NUKA.get())));
        Item dustedSteel = ModItems.INGOT_STEEL_DUSTED.get();
        for (int stage = 0; stage <= 9; stage++) {
            ItemStack input = ItemHotDusted.createDusted(new ItemStack(dustedSteel), stage);
            ItemStack output = stage == 9
                    ? new ItemStack(ModItems.INGOT_CHAINSTEEL.get())
                    : ItemHotDusted.createDusted(new ItemStack(dustedSteel), stage + 1);
            smithingRecipes.add(new AnvilSmithingHotRecipe(3, output,
                    new ComparableStack(input), new ComparableStack(input)));
        }
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModItems.INGOT_METEORITE_FORGED.get(), 1),
                new ComparableStack(ModItems.INGOT_METEORITE.get()),
                new ComparableStack(ModItems.INGOT_METEORITE.get())));
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModItems.BLADE_METEORITE.get(), 1),
                new ComparableStack(ModItems.INGOT_METEORITE_FORGED.get()),
                new ComparableStack(ModItems.INGOT_METEORITE_FORGED.get())));
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModToolItems.METEORITE_SWORD_REFORGED.get(), 1),
                new ComparableStack(ModToolItems.METEORITE_SWORD_SEARED.get()),
                new ComparableStack(ModItems.INGOT_METEORITE_FORGED.get())));
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModToolItems.COBALT_DECORATED_SWORD.get(), 1),
                new ComparableStack(ModToolItems.COBALT_SWORD.get()),
                new ComparableStack(ModItems.INGOT_METEORITE.get())));
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModToolItems.COBALT_DECORATED_PICKAXE.get(), 1),
                new ComparableStack(ModToolItems.COBALT_PICKAXE.get()),
                new ComparableStack(ModItems.INGOT_METEORITE.get())));
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModToolItems.COBALT_DECORATED_AXE.get(), 1),
                new ComparableStack(ModToolItems.COBALT_AXE.get()),
                new ComparableStack(ModItems.INGOT_METEORITE.get())));
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModToolItems.COBALT_DECORATED_SHOVEL.get(), 1),
                new ComparableStack(ModToolItems.COBALT_SHOVEL.get()),
                new ComparableStack(ModItems.INGOT_METEORITE.get())));
        smithingRecipes.add(new AnvilSmithingHotRecipe(3,
                new ItemStack(ModToolItems.COBALT_DECORATED_HOE.get(), 1),
                new ComparableStack(ModToolItems.COBALT_HOE.get()),
                new ComparableStack(ModItems.INGOT_METEORITE.get())));

        smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModItems.INGOT_GUNMETAL.get(), 1),
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/copper"))),
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/aluminum")))));



        // Original HBM early-game gunmetal recipe.
        smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModItems.INGOT_GUNMETAL.get()),
                new TagStack(ModItemTags.INGOTS_COPPER), new ComparableStack(ModItems.INGOT_ALUMINIUM.get())));

        Block[] anvils = new Block[]{ModBlocks.ANVIL_IRON.get(), ModBlocks.ANVIL_LEAD.get()};

        for(Block anvil : anvils) {
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_STEEL.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_STEEL.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_DESH.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_DESH.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_SATURNITE.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_SATURNITE.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_FERROURANIUM.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_FERROURANIUM.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_BISMUTH_BRONZE.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_BISMUTH_BRONZE.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_ARSENIC_BRONZE.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_ARSENIC_BRONZE.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_SCHRABIDATE.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_SCHRABIDATE.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_DNT.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_DNT.get(), 10)).makeShapeless());
            smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModBlocks.ANVIL_OSMIRIDIUM.get(), 1),
                    new ComparableStack(anvil), new ComparableStack(ModItems.INGOT_OSMIRIDIUM.get(), 10)).makeShapeless());
        }

        // ===== ФОРМЫ (MOLDS) =====

        addMoldRecipe(ModItems.MOLD_NUGGET.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "nuggets"))));

        addMoldRecipe(ModItems.MOLD_BILLET.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "billets"))));

        addMoldRecipe(ModItems.MOLD_INGOT.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "ingots"))));

        addMoldRecipe(ModItems.MOLD_PLATE.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "plates"))));

        addMoldRecipe(ModItems.MOLD_PLATE_CAST.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "plate_casts"))));

        addMoldRecipe(ModItems.MOLD_WIRE.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "wires"))));

        addMoldRecipe(ModItems.MOLD_BLADE.get(),
                new MultiAStack(
                        new ComparableStack(ModItems.BLADE_TITANIUM.get()),
                        new ComparableStack(ModItems.BLADE_TUNGSTEN.get())
                ));

        addMoldRecipe(ModItems.MOLD_BLADES.get(),
                new MultiAStack(
                        new ComparableStack(ModItems.BLADES_STEEL.get()),
                        new ComparableStack(ModItems.BLADES_TITANIUM.get()),
                        new ComparableStack(ModItems.BLADES_ADVANCED_ALLOY.get()),
                        new ComparableStack(ModItems.BLADES_DESH.get())
                ));

        addMoldRecipe(ModItems.MOLD_STAMP.get(),
                new MultiAStack(
                        new ComparableStack(ModItems.STAMP_STONE_FLAT.get()),
                        new ComparableStack(ModItems.STAMP_IRON_FLAT.get()),
                        new ComparableStack(ModItems.STAMP_STEEL_FLAT.get()),
                        new ComparableStack(ModItems.STAMP_TITANIUM_FLAT.get()),
                        new ComparableStack(ModItems.STAMP_OBSIDIAN_FLAT.get()),
                        new ComparableStack(ModItems.STAMP_DESH_FLAT.get())
                ));

        addMoldRecipe(ModItems.MOLD_SHELL.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "shells"))));

        addMoldRecipe(ModItems.MOLD_PIPE.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "pipes"))));

        addMoldRecipe(ModItems.MOLD_PIPES.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "pipes")), 9));

        addMoldRecipe(ModItems.MOLD_INGOTS.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "ingots")), 9));

        addMoldRecipe(ModItems.MOLD_PLATES.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "plates")), 9));

        addMoldRecipe(ModItems.MOLD_BLOCK.get(),
                new MultiAStack(
                        new TagStack(ItemTags.create(ResLocation("forge", "storage_blocks"))),
                        new TagStack(ItemTags.create(ResLocation("forge", "blocks")))
                ));

        addMoldRecipe(ModItems.MOLD_WIRE_DENSE.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "wire_denses"))));

        smithingRecipes.add(new AnvilSmithingRecipe(1, new ItemStack(ModItems.MOLD_PLATES_CAST.get()),
                new TagStack(ItemTags.create(ResLocation("forge", "plate_casts")), 3),
                new ComparableStack(ModItems.MOLD_BASE.get()), false, true) {
            @Override
            public int matchesInt(ItemStack left, ItemStack right) {
                return left.getCount() == this.left.getStackSize() ? super.matchesInt(left, right) : -1;
            }
        });

        smithingRecipes.add(new AnvilSmithingCyanideRecipe(ModItems.PLAN_C.get(), "ntmCyanide"));
        smithingRecipes.add(new AnvilSmithingCyanideRecipe(ModItems.PILL_RED.get(), "ntmRedPill"));

        addMoldRecipe(ModItems.MOLD_WIRES_DENSE.get(),
                new TagStack(ItemTags.create(ResLocation("forge", "wire_denses")), 9));

    }

    public static void registerConstruction() {

        registerConstructionRecipes();
        registerThrowableTools();
        registerStampRecipes();
        registerSirenTrackRecipes();
        registerConstructionRecycling();
        registerMolds();
        registerShellAndPipeRecipes();
        registerRestoredConstructionRecipes();
    }

    private static void registerRestoredConstructionRecipes() {
        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new ComparableStack(Blocks.STONE_BRICKS, 16),
                new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16),
                new TagStack(ModItemTags.INGOTS_IRON, 8),
                new TagStack(ModItemTags.INGOTS_COPPER, 8)
        }, new AnvilOutput(new ItemStack(ModBlocks.MACHINE_ANNIHILATOR.get()))).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new ComparableStack(ModItems.DEUTERIUM_FILTER.get(), 2),
                new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 5),
                new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 12),
                new ComparableStack(ModBlocks.CONCRETE_ASBESTOS.get(), 8),
                new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 16),
                new ComparableStack(ItemFluidCanister.createForFluid(Fluids.SOURGAS.get()))
        }, new AnvilOutput(new ItemStack(ModBlocks.MACHINE_DEUTERIUM_TOWER.get()))).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new ComparableStack(ModItems.SULFUR.get(), 12),
                new TagStack(ItemTags.create(ResLocation("forge", "shells/steel")), 4),
                new TagStack(ItemTags.create(ResLocation("forge", "plate_casts/copper")), 6),
                new ComparableStack(ModItems.CIRCUIT_BASIC.get(), 2)
        }, new AnvilOutput(new ItemStack(ModBlocks.MACHINE_DEUTERIUM_EXTRACTOR.get()))).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new ComparableStack(Items.BONE, 16),
                new ComparableStack(Items.LEATHER, 4),
                new ComparableStack(Items.FEATHER, 24)
        }, new AnvilOutput(new ItemStack(ModArmorItems.WINGS_LIMP.get()))).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new ComparableStack(ModItems.MAN_CORE.get()),
                new ComparableStack(ModItems.INGOT_BERYLLIUM.get(), 4),
                new ComparableStack(ModItems.SCREWDRIVER.get())
        }, new AnvilOutput(new ItemStack(ModItems.DEMON_CORE_OPEN.get()))).setTier(3));
    }

    private static void registerSirenTrackRecipes() {
        for (var track : ModItems.SIREN_TRACKS) {
            constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                    new TagStack(ModItemTags.PLATES_STEEL),
                    new ComparableStack(ModItems.PLATE_POLYMER.get())
            }, new AnvilOutput(new ItemStack(track.get()))).setTier(2));
        }
    }

    private static void registerShellAndPipeRecipes() {
        for (NTMMaterial mat : Mats.orderedList) {
            if (mat.autogen == null) continue;

            // ===== SHELL (оболочки) =====
            if (mat.autogen.contains(MaterialShapes.SHELL)) {
                String shellName = "shell_" + mat.names[0];
                ResourceLocation shellId = ResLocation(RefStrings.MODID, shellName);
                if (ForgeRegistries.ITEMS.containsKey(shellId)) {
                    Item shellItem = ForgeRegistries.ITEMS.getValue(shellId);
                    if (shellItem != null) {
                        // Ищем пластину для этого материала
                        String plateName = "plate_" + mat.names[0];
                        ResourceLocation plateId = ResLocation(RefStrings.MODID, plateName);
                        if (ForgeRegistries.ITEMS.containsKey(plateId)) {
                            Item plateItem = ForgeRegistries.ITEMS.getValue(plateId);
                            if (plateItem != null) {
                                constructionRecipes.add(new AnvilConstructionRecipe(
                                        new ComparableStack(plateItem, 4),
                                        new AnvilOutput(new ItemStack(shellItem))
                                ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));
                            }
                        }
                    }
                }
            }

            // ===== PIPE (трубы) =====
            if (mat.autogen.contains(MaterialShapes.PIPE)) {
                String pipeName = "pipe_" + mat.names[0];
                ResourceLocation pipeId = ResLocation(RefStrings.MODID, pipeName);
                if (ForgeRegistries.ITEMS.containsKey(pipeId)) {
                    Item pipeItem = ForgeRegistries.ITEMS.getValue(pipeId);
                    if (pipeItem != null) {
                        // Ищем пластину для этого материала
                        String plateName = "plate_" + mat.names[0];
                        ResourceLocation plateId = ResLocation(RefStrings.MODID, plateName);
                        if (ForgeRegistries.ITEMS.containsKey(plateId)) {
                            Item plateItem = ForgeRegistries.ITEMS.getValue(plateId);
                            if (plateItem != null) {
                                constructionRecipes.add(new AnvilConstructionRecipe(
                                        new ComparableStack(plateItem, 3),
                                        new AnvilOutput(new ItemStack(pipeItem))
                                ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));
                            }
                        }
                    }
                }
            }
        }
    }

    private static void registerStampRecipes() {

        for (var stamp : List.of(ModItems.STAMP_9, ModItems.STAMP_50)) {
            constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                    new ComparableStack(ModItems.STAMP_IRON_FLAT.get()),
                    new TagStack(ItemTags.create(ResLocation("forge", "ingots/gunmetal")), 2)
            }, new AnvilOutput(new ItemStack(stamp.get()))).setTier(2).setOverlay(OverlayType.TOOLS));
        }
        for (var stamp : List.of(ModItems.STAMP_DESH_9, ModItems.STAMP_DESH_50)) {
            constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                    new ComparableStack(ModItems.STAMP_DESH_FLAT.get()),
                    new ComparableStack(ModItems.INGOT_WEAPON_STEEL.get(), 4)
            }, new AnvilOutput(new ItemStack(stamp.get()))).setTier(4).setOverlay(OverlayType.TOOLS));
        }

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_STONE_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_STONE_PLATE.get(), 1))
        ).setTier(1).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_STONE_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_STONE_CIRCUIT.get(), 1))
        ).setTier(1).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_STONE_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_STONE_WIRE.get(), 1))
        ).setTier(1).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_IRON_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_IRON_PLATE.get(), 1))
        ).setTier(1).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_IRON_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_IRON_CIRCUIT.get(), 1))
        ).setTier(1).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_IRON_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_IRON_WIRE.get(), 1))
        ).setTier(1).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_STEEL_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_STEEL_PLATE.get(), 1))
        ).setTier(2).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_STEEL_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_STEEL_CIRCUIT.get(), 1))
        ).setTier(2).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_STEEL_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_STEEL_WIRE.get(), 1))
        ).setTier(2).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_TITANIUM_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_TITANIUM_PLATE.get(), 1))
        ).setTier(2).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_TITANIUM_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_TITANIUM_CIRCUIT.get(), 1))
        ).setTier(2).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_TITANIUM_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_TITANIUM_WIRE.get(), 1))
        ).setTier(2).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_OBSIDIAN_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_OBSIDIAN_PLATE.get(), 1))
        ).setTier(3).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_OBSIDIAN_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_OBSIDIAN_CIRCUIT.get(), 1))
        ).setTier(3).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_OBSIDIAN_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_OBSIDIAN_WIRE.get(), 1))
        ).setTier(3).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_DESH_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_DESH_PLATE.get(), 1))
        ).setTier(3).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_DESH_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_DESH_CIRCUIT.get(), 1))
        ).setTier(3).setOverlay(OverlayType.TOOLS));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.STAMP_DESH_FLAT.get()),
                new AnvilOutput(new ItemStack(ModItems.STAMP_DESH_WIRE.get(), 1))
        ).setTier(3).setOverlay(OverlayType.TOOLS));

    }

    private static void registerWireRecipe(String ingotTag, Item wire) {
        registerWireRecipe(new TagStack(ItemTags.create(ResLocation("forge", "ingots/" + ingotTag))), wire);
    }

    private static void registerWireRecipe(AStack input, Item wire) {
        constructionRecipes.add(new AnvilConstructionRecipe(input,
                new AnvilOutput(new ItemStack(wire, 8))).setTier(4));
    }

    public static void registerConstructionRecipes() {
        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new TagStack(ItemTags.create(ResLocation("forge", "stone")), 16),
                new TagStack(ModItemTags.PLATES_STEEL, 4),
                new TagStack(ItemTags.create(ResLocation("forge", "pipes/copper"))),
                new ComparableStack(ModItems.MOTOR.get())
        }, new AnvilOutput(new ItemStack(ModBlocks.MACHINE_ROCKMILL.get()))).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new TagStack(ModItemTags.ANY_CONCRETE, 2),
                new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 8),
                new ComparableStack(ModItems.PLATE_POLYMER.get(), 8),
                new ComparableStack(ModItems.COIL_COPPER.get(), 4)
        }, new AnvilOutput(new ItemStack(ModBlocks.RED_PYLON_LARGE.get()))).setTier(2));


        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4),
                new TagStack(ModItemTags.INGOTS_COPPER, 8),
                new TagStack(ModItemTags.PLATES_STEEL, 8),
                new ComparableStack(ModItems.COIL_TUNGSTEN.get(), 8),
                new ComparableStack(ModItems.CIRCUIT_BASIC.get())
        }, new AnvilOutput(new ItemStack(ModBlocks.HEATER_ELECTRIC.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new TagStack(ModItemTags.PLATES_STEEL, 4),
                new ComparableStack(Blocks.BRICKS, 16),
                new ComparableStack(ModBlocks.STEEL_GRATE.get(), 2)
        }, new AnvilOutput(new ItemStack(ModBlocks.CHIMNEY_BRICK.get()))).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new TagStack(ModItemTags.PLATES_STEEL, 16),
                new TagStack(ModItemTags.ANY_CONCRETE, 64),
                new ComparableStack(ModBlocks.STEEL_GRATE.get(), 4),
                new ComparableStack(ModItems.FILTER_COAL.get(), 4)
        }, new AnvilOutput(new ItemStack(ModBlocks.CHIMNEY_INDUSTRIAL.get()))).setTier(3));

        registerWireRecipe("gold", ModItems.WIRE_FINE_GOLD.get());
        registerWireRecipe("copper", ModItems.WIRE_FINE_COPPER.get());
        registerWireRecipe("aluminum", ModItems.WIRE_FINE_ALUMINIUM.get());
        registerWireRecipe("lead", ModItems.WIRE_FINE_LEAD.get());
        registerWireRecipe("tungsten", ModItems.WIRE_FINE_TUNGSTEN.get());
        registerWireRecipe("steel", ModItems.WIRE_FINE_STEEL.get());
        registerWireRecipe("red_copper", ModItems.WIRE_FINE_RED_COPPER.get());
        registerWireRecipe("magnetized_tungsten", ModItems.WIRE_FINE_MAGNETIZED_TUNGSTEN.get());
        registerWireRecipe("schrabidium", ModItems.WIRE_FINE_SCHRABIDIUM.get());
        registerWireRecipe("zirconium", ModItems.WIRE_FINE_ZIRCONIUM.get());
        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new TagStack(ModItemTags.INGOTS_DINEUTRONIUM, 4),
                new ComparableStack(ModBlocks.DEPTH_BRICK.get())
        }, new AnvilOutput(new ItemStack(ModBlocks.DEPTH_DNT.get()))).setTier(1916169));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new ComparableStack(ModItems.MISSILE_DOOMSDAY_RUSTED.get()),
                new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 8),
                new ComparableStack(ModItems.PLATE_WELDED_ALUMINIUM.get(), 2),
                new TagStack(ItemTags.create(ResLocation("forge", "billets/plutonium239")), 3)
        }, new AnvilOutput(new ItemStack(ModItems.MISSILE_DOOMSDAY.get()))).setTier(5));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/gold"))),
                new AnvilOutput(new ItemStack(ModItems.PLATE_GOLD.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/gunmetal"))),
                new AnvilOutput(new ItemStack(ModItems.PLATE_GUNMETAL.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel"))),
                new AnvilOutput(new ItemStack(ModItems.PLATE_DURA_STEEL.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/schrabidium"))),
                new AnvilOutput(new ItemStack(ModItems.PLATE_SCHRABIDIUM.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModItems.INGOT_COMBINE_STEEL.get()),
                new AnvilOutput(new ItemStack(ModItems.PLATE_COMBINE_STEEL.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] { new ComparableStack(ModBlocks.BRICK_CONCRETE.get(), 64),
                new ComparableStack(Blocks.IRON_BARS, 128),
                new ComparableStack(ModBlocks.MACHINE_CONDENSER.get(), 4) },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_TOWER_SMALL.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] { new ComparableStack(ModBlocks.CONCRETE_SMOOTH.get(), 128),
                new ComparableStack(ModBlocks.STEEL_SCAFFOLD_STEEL.get(), 32),
                new ComparableStack(ModBlocks.MACHINE_CONDENSER.get(), 16),
                new TagStack(ItemTags.create(ResLocation("forge", "pipes/steel")), 8) },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_TOWER_LARGE.get()))).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] { new ComparableStack(ModItems.TANK_STEEL.get(), 1),
                new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 2),
                new ComparableStack(ModItems.NUCLEAR_WASTE.get(), 10) },
                new AnvilOutput(new ItemStack(ModBlocks.YELLOW_BARREL.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] { new ComparableStack(ModItems.TANK_STEEL.get(), 1),
                new TagStack(ItemTags.create(ResLocation("forge", "plates/lead")), 2),
                new ComparableStack(ModItems.NUCLEAR_WASTE_VITRIFIED.get(), 10) },
                new AnvilOutput(new ItemStack(ModBlocks.VITRIFIED_BARREL.get()))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {new ComparableStack(ModItems.NUGGET_BISMUTH.get(), 2),
                new TagStack(ItemTags.create(ResLocation("forge", "billets/uranium238")), 2),
                new TagStack(ModItemTags.DUSTS_NIOBIUM)},
                new AnvilOutput(new ItemStack(ModItems.PLATE_BISMUTH.get(), 1))).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                        new TagStack(ItemTags.create(ResLocation("forge", "plates/iron")), 6),
                        new TagStack(ItemTags.create(ResLocation("forge", "ingots/niobium")), 1),
                        new ComparableStack(ModItems.PLATE_ARMOR_TITANIUM.get(), 1)},
                new AnvilOutput(new ItemStack(ModItems.PLATE_ARMOR_AJR.get(), 2))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                        new TagStack(ItemTags.create(ResLocation("forge", "plates/dura_steel")), 4),
                        new ComparableStack(ModItems.PLATE_ARMOR_TITANIUM.get(), 1),
                        new TagStack(ItemTags.create(ResLocation("forge", "wires/tungsten")), 8)},
                new AnvilOutput(new ItemStack(ModItems.PLATE_ARMOR_HEV.get()))).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                        new TagStack(ModItemTags.PLATES_WEAPON_STEEL, 4),
                        new TagStack(ModItemTags.INGOTS_STARMETAL),
                        new TagStack(ItemTags.create(ResLocation("forge", "wires/magnetized_tungsten")), 8)},
                new AnvilOutput(new ItemStack(ModItems.PLATE_ARMOR_LUNAR.get()))).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                        new ComparableStack(ModItems.INGOT_METEORITE_FORGED.get(), 4),
                        new TagStack(ItemTags.create(ResLocation("forge", "ingots/desh")), 1),
                        new ComparableStack(ModItems.BILLET_YHARONITE.get(), 1)},
                new AnvilOutput(new ItemStack(ModItems.PLATE_ARMOR_FAU.get()))).setTier(6));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                        new ComparableStack(ModItems.PLATE_DINEUTRONIUM.get(), 4),
                        new ComparableStack(ModItems.PARTICLE_SPARKTICLE.get(), 1),
                        new ComparableStack(ModItems.PLATE_ARMOR_FAU.get(), 6)},
                new AnvilOutput(new ItemStack(ModItems.PLATE_ARMOR_DNT.get()))).setTier(7));

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/desh")), 4),
                new TagStack(ModItemTags.ANY_PLASTIC_DUST, 2),
                new TagStack(ItemTags.create(ResLocation("forge", "ingots/dura_steel")), 1)
        }, new AnvilOutput(new ItemStack(ModItems.PLATE_DESH.get(), 4))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new TagStack(ItemTags.create(ResLocation("forge", "dusts/emerald"))), new AnvilOutput(new ItemStack(Items.EMERALD))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new TagStack(ItemTags.create(ResLocation("forge", "plates/iron")), 1), new AnvilOutput(new ItemStack(ModBlocks.PLATEMETAL_BASE.get(), 4))).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModItems.COIL_COPPER.get(), 2), new AnvilOutput(new ItemStack(ModItems.COIL_COPPER_TORUS.get()))).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModItems.COIL_GOLD.get(), 2), new AnvilOutput(new ItemStack(ModItems.COIL_GOLD_TORUS.get()))).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(new TagStack(ItemTags.create(ResLocation("forge", "dusts/coal"))), new AnvilOutput(new ItemStack(Items.COAL))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new TagStack(ModItemTags.DUSTS_NETHER_QUARTZ), new AnvilOutput(new ItemStack(Items.QUARTZ))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new TagStack(ItemTags.create(ResLocation("forge", "dusts/lapis"))), new AnvilOutput(new ItemStack(Items.LAPIS_LAZULI, 1))).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new TagStack(ItemTags.create(ResLocation("forge", "dusts/diamond"))), new AnvilOutput(new ItemStack(Items.DIAMOND))).setTier(3));


        for (var cable : java.util.List.of(ModBlocks.RED_CABLE_BOX, ModBlocks.RED_CABLE_BOX_1, ModBlocks.RED_CABLE_BOX_2, ModBlocks.RED_CABLE_BOX_3, ModBlocks.RED_CABLE_BOX_4)) {
            constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                    new TagStack(ItemTags.create(ResLocation("forge", "ingots/red_copper")), 1),
                    new ComparableStack(ModItems.PLATE_POLYMER.get(), 1)
            }, new AnvilOutput(new ItemStack(cable.get(), 16))).setTier(2).setOverlay(OverlayType.CONSTRUCTION));
            constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(cable.get(), 16), new AnvilOutput[] {
                    new AnvilOutput(new ItemStack(ModItems.INGOT_RED_COPPER.get())),
                    new AnvilOutput(new ItemStack(ModItems.PLATE_POLYMER.get()))
            }).setTier(2));
        }

        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                new TagStack(ModItemTags.ANY_CONCRETE, 8),
                new ComparableStack(ModItems.INGOT_STEEL.get(), 8),
                new ComparableStack(ModItems.PLATE_POLYMER.get(), 12),
                new ComparableStack(ModItems.COIL_COPPER.get(), 8)
        }, new AnvilOutput(new ItemStack(ModBlocks.SUBSTATION.get(), 2))).setTier(2));


        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_TITANIUM.get(), 2),
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 1),
                        new ComparableStack(ModItems.BOLT_STEEL.get())
                },
                new AnvilOutput(new ItemStack(ModItems.PLATE_ARMOR_TITANIUM.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_IRON.get(), 2),
                        new ComparableStack(ModItems.COIL_COPPER.get(), 1),
                        new ComparableStack(ModItems.COIL_COPPER_TORUS.get(), 1)
                },
                new AnvilOutput(new ItemStack(ModItems.MOTOR.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(Blocks.STONE_BRICKS, 4),
                        new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 32),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 8)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_BLAST_FURNACE.get()))
        ).setTier(1));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(new ItemStack(Blocks.STONE_BRICKS, 8)),
                        new ComparableStack(new ItemStack(ModItems.INGOT_FIREBRICK.get(), 16)),
                        new ComparableStack(new ItemStack(Items.IRON_INGOT, 4)),
                        new ComparableStack(new ItemStack(ModItems.PLATE_COPPER.get(), 8)),
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_ROTARY_FURNACE.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(new ItemStack(ModItems.INGOT_FIREBRICK.get(), 20)),
                        new ComparableStack(new ItemStack(Items.COPPER_INGOT, 8)),
                        new ComparableStack(new ItemStack(ModItems.PLATE_STEEL.get(), 8)),
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_CRUCIBLE.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(Blocks.FURNACE),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 8),
                        new ComparableStack(Items.COPPER_INGOT, 8)
                },
                new AnvilOutput(new ItemStack(ModBlocks.HEATER_FIREBOX.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.INGOT_FIREBRICK.get(), 16),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 4),
                        new ComparableStack(Items.COPPER_INGOT, 8)
                },
                new AnvilOutput(new ItemStack(ModBlocks.HEATER_OVEN.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(Blocks.STONE, 8),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 2),
                        new ComparableStack(Items.IRON_INGOT, 4)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_ASHPIT.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.TANK_STEEL.get(), 4),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 8),
                        new ComparableStack(ModItems.INGOT_TITANIUM.get(), 12),
                        new ComparableStack(Items.COPPER_INGOT, 8)
                },
                new AnvilOutput(new ItemStack(ModBlocks.HEATER_OILBURNER.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.INGOT_RUBBER.get(), 4),
                        new ComparableStack(Items.COPPER_INGOT, 16),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new ComparableStack(ModItems.PIPE_STEEL.get(), 3)
                },
                new AnvilOutput(new ItemStack(ModBlocks.HEATER_HEATEX.get()))
        ).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(Blocks.COBBLESTONE, 8),
                        new TagStack(ItemTags.PLANKS, 16),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 8),
                        new ComparableStack(ModItems.PIPE_LEAD.get(), 2),
                },
                new AnvilOutput(new ItemStack(ModBlocks.PUMP_STEAM.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(Blocks.STONE_BRICKS, 8),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new ComparableStack(ModItems.PIPE_LEAD.get(), 4),
                        new ComparableStack(ModItems.MOTOR.get(), 2),
                        new ComparableStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 4)
                },
                new AnvilOutput(new ItemStack(ModBlocks.PUMP_ELECTRIC.get()))
        ).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(Blocks.STONE_BRICKS, 16),
                        new ComparableStack(Items.IRON_INGOT, 4),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new ComparableStack(Items.COPPER_INGOT, 8),
                        new ComparableStack(ModBlocks.STEEL_GRATE.get(), 16)
                },
                new AnvilOutput(new ItemStack(ModBlocks.FURNACE_STEEL.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(Blocks.STONE_BRICKS, 8),
                        new TagStack(ItemTags.LOGS, 16),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 2),
                        new ComparableStack(Items.BRICK, 16)
                },
                new AnvilOutput(new ItemStack(ModItems.FURNACE_COMBINATION.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new TagStack(ItemTags.PLANKS, 16),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 6),
                        new ComparableStack(Items.COPPER_INGOT, 8),
                        new ComparableStack(Items.IRON_INGOT, 4),
                        new ComparableStack(ModItems.SAWBLADE.get())
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_SAWMILL.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new TagStack(ModItemTags.INGOTS_STEEL, 4),
                        new TagStack(ModItemTags.PLATES_COPPER, 16),
                        new ComparableStack(ModItems.PLATE_POLYMER.get(), 8)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_HEAT_BOILER.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 8),
                        new ComparableStack(Items.COPPER_INGOT, 8),
                        new TagStack(ModItemTags.ANY_PLASTIC_INGOT, 4)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_INDUSTRIAL_BOILER.get()))
        ).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 4),
                        new ComparableStack(Items.IRON_INGOT, 12),
                        new ComparableStack(Items.COPPER_INGOT, 2),
                        new ComparableStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 2),
                        new ComparableStack(ModItems.SAWBLADE.get())
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_AUTOSAW.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 8),
                        new ComparableStack(Items.IRON_INGOT, 12),
                        new ComparableStack(Items.COPPER_INGOT, 2),
                        new ComparableStack(ModItems.CIRCUIT_VACUUM_TUBE.get())
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_THRESHER.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new TagStack(ItemTags.PLANKS, 16),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 6),
                        new ComparableStack(Items.COPPER_INGOT, 8),
                        new ComparableStack(ModItems.COIL_COPPER.get(), 4),
                        new ComparableStack(ModItems.GEAR_LARGE_IRON.get(), 1)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_STIRLING.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 16),
                        new ComparableStack(ModItems.INGOT_BERYLLIUM.get(), 6),
                        new ComparableStack(Items.COPPER_INGOT, 8),
                        new ComparableStack(ModItems.COIL_GOLD.get(), 16),
                        new ComparableStack(ModItems.GEAR_LARGE_STEEL.get(), 1)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_STIRLING_STEEL.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModBlocks.REINFORCED_STONE.get(), 16),
                        new ComparableStack(ModItems.PLATE_STEEL.get(), 12),
                        new ComparableStack(ModItems.SHELL_STEEL.get(), 2),
                        new ComparableStack(ModItems.COIL_COPPER.get(), 4),
                        new ComparableStack(ModItems.GEAR_LARGE_IRON.get(), 1)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_STEAM_ENGINE.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 2),
                        new ComparableStack(ModItems.COIL_COPPER.get(), 4),
                        new ComparableStack(ModItems.BOLT_TUNGSTEN.get(), 4),
                        new ComparableStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 2)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_SOLDERING_STATION.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.PLATE_CAST_STEEL.get(), 4),
                        new ComparableStack(ModItems.INGOT_TUNGSTEN.get(), 8),
                        new ComparableStack(ModBlocks.MACHINE_TRANSFORMER.get(), 1),
                        new TagStack(ModItemTags.ANY_ELECTRODE, 2)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_ARC_WELDER.get()))
        ).setTier(2));

        boolean exp = GeneralConfig.ENABLE_EXPENSIVE_MODE;

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.INGOT_STEEL.get(), 8),
                        new ComparableStack(ModItems.PLATE_COPPER.get(), 4),
                        new ComparableStack(ModItems.MOTOR.get(), 2),
                        exp ? new ComparableStack(ModItems.CIRCUIT_ANALOG.get(), 2) : new ComparableStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 4)
                },
                new AnvilOutput(new ItemStack(ModBlocks.MACHINE_ASSEMBLY_MACHINE.get()))
        ).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_ALUMINIUM.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_ALUMINIUM.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_BERYLLIUM.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_BERYLLIUM.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_LEAD.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_LEAD.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_RED_COPPER.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_RED_COPPER.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_STEEL.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_STEEL.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_TITANIUM.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_TITANIUM.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_TUNGSTEN.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_TUNGSTEN.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                AStack.of(ModItems.INGOT_STAINLESS.get()),
                new AnvilOutput(new ItemStack(ModBlocks.DECO_STAINLESS.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));


        constructionRecipes.add(new AnvilConstructionRecipe(
                new TagStack(ModItemTags.PLATES_IRON, 1),
                new AnvilOutput(new ItemStack(ModBlocks.FLUID_DUCT_BOX_SILVER.get(), 1))
        ).setTier(2).setOverlay(OverlayType.CONSTRUCTION));
        constructionRecipes.add(new AnvilConstructionRecipe(
                new TagStack(ModItemTags.PLATES_COPPER, 1),
                new AnvilOutput(new ItemStack(ModBlocks.FLUID_DUCT_BOX_COPPER.get(), 1 ))
        ).setTier(2).setOverlay(OverlayType.CONSTRUCTION));
        constructionRecipes.add(new AnvilConstructionRecipe(
                new TagStack(ItemTags.create(ResLocation("forge", "plates/aluminium")), 1),
                new AnvilOutput(new ItemStack(ModBlocks.FLUID_DUCT_BOX_WHITE.get(), 1 ))
        ).setTier(2).setOverlay(OverlayType.CONSTRUCTION));
        constructionRecipes.add(new AnvilConstructionRecipe(new AStack[] {
                new TagStack(ModItemTags.PLATES_IRON, 1),
                new ComparableStack(ModItems.PLATE_POLYMER.get())},
                new AnvilOutput(new ItemStack(ModBlocks.FLUID_DUCT_EXHAUST.get(), 8)))
                .setTier(2).setOverlay(OverlayType.CONSTRUCTION));

    }


    private static void registerThrowableTools() {
        // Nuclear Waste Pearl (1 шт) - жемчужина радиоактивных отходов
        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new ComparableStack(ModItems.NUCLEAR_WASTE_TINY.get(), 8),
                        new ComparableStack(ModBlocks.BLOCK_FALLOUT.get().asItem(), 1)
                },
                new AnvilOutput(new ItemStack(ModItems.NUCLEAR_WASTE_PEARL.get(), 1))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new AStack[] {
                        new TagStack(ModItemTags.ANY_HARDPLASTIC_INGOT, 4),
                        new ComparableStack(ModBlocks.GLASS_BORON.get().asItem(), 1)
                },
                new AnvilOutput(new ItemStack(ModItems.DISPERSER_CANISTER.get(), 4))
        ).setTier(1).setOverlay(OverlayType.CONSTRUCTION));


    }


    public static void registerConstructionRecycling() {
        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModItems.TURRET_SENTRY_DAMAGED.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 2)),
                        new AnvilOutput(new ItemStack(ModItems.GUN_MECHANISM_GUNMETAL.get()))
                }).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModItems.TURRET_HOWARD_DAMAGED.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.INGOT_STEEL.get(), 8)),
                        new AnvilOutput(new ItemStack(ModItems.PIPE_STEEL.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.MOTOR.get()))
                }).setTier(2).setOverlay(OverlayType.RECYCLING));


        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_MODERATOR.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModBlocks.BLOCK_GRAPHITE.get(), 4))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_ABSORBER.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.INGOT_BORON.get(), 8))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_REFLECTOR.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.NEUTRON_REFLECTOR.get(), 8))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_CONTROL.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_ABSORBER.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.INGOT_GRAPHITE.get(), 2)),
                        new AnvilOutput(new ItemStack(ModItems.MOTOR.get(), 2))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_CONTROL_MOD.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_CONTROL.get(), 1)),
                        new AnvilOutput(new ItemStack(ModBlocks.BLOCK_GRAPHITE.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.NUGGET_BISMUTH.get(), 4))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_CONTROL_AUTO.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_CONTROL.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.CIRCUIT_ADVANCED.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.CRT_DISPLAY.get(), 1))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_ROD_REASIM.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.INGOT_ZIRCONIUM.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.SHELL_STEEL.get(), 2))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_ROD_REASIM_MOD.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_ROD_REASIM.get(), 1)),
                        new AnvilOutput(new ItemStack(ModBlocks.BLOCK_GRAPHITE.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.INGOT_TCALLOY.get(), 4))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_OUTGASSER.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModBlocks.STEEL_GRATE.get(), 6)),
                        new AnvilOutput(new ItemStack(ModItems.TANK_STEEL.get(), 1)),
                        new AnvilOutput(new ItemStack(Blocks.HOPPER, 1))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_STORAGE.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModBlocks.CRATE_STEEL.get(), 2))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_ROD.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.SHELL_STEEL.get(), 2))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_ROD_MOD.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_ROD.get(), 1)),
                        new AnvilOutput(new ItemStack(ModBlocks.BLOCK_GRAPHITE.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.NUGGET_BISMUTH.get(), 4))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_BOILER.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.PIPE_COPPER.get(), 6)),
                        new AnvilOutput(new ItemStack(ModItems.SHELL_COPPER.get(), 2))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.RBMK_COOLER.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModBlocks.RBMK_BLANK.get(), 1)),
                        new AnvilOutput(new ItemStack(ModBlocks.STEEL_GRATE.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.PLATE_POLYMER.get(), 4))
                }).setTier(4));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.MACHINE_BAT9000.get()),
                new AnvilOutput[]{
                        new AnvilOutput(new ItemStack(ModItems.PLATE_WELDED_TECHNETIUM.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 16))
                }).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModItems.RARE_EARTH_CHUNK.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_BORON.get())),
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_BORON.get()), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_LANTHANIUM.get()), 0.1F),
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_COBALT.get())),
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_COBALT.get()), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_CERIUM.get()), 0.1F),
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_NEODYMIUM.get()), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.FRAGMENT_NIOBIUM.get()), 0.5F)
                }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.HEATER_FIREBOX.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 8)),
                        new AnvilOutput(new ItemStack(Items.COPPER_INGOT, 6))
                }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.RADIOREC.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 4)),
                new AnvilOutput(new ItemStack(ModItems.WIRE_FINE_COPPER.get(), 1)),
                new AnvilOutput(new ItemStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 1), 0.5F),
                new AnvilOutput(new ItemStack(ModItems.INGOT_POLYMER.get(), 1), 0.25F) }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.TAPE_RECORDER.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.INGOT_STEEL.get(), 1)),
                new AnvilOutput(new ItemStack(ModItems.INGOT_TUNGSTEN.get(), 1), 0.25F) }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.POLE_TOP.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.INGOT_TUNGSTEN.get(), 3)),
                new AnvilOutput(new ItemStack(ModItems.INGOT_RED_COPPER.get(), 1)),
                new AnvilOutput(new ItemStack(ModItems.INGOT_BERYLLIUM.get(), 2)),
                new AnvilOutput(new ItemStack(ModItems.INGOT_BERYLLIUM.get(), 1), 0.5F) }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.POLE_SATELLITE_RECEIVER.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.INGOT_STEEL.get(), 3)),
                new AnvilOutput(new ItemStack(ModItems.INGOT_STEEL.get(), 2), 0.5F),
                new AnvilOutput(new ItemStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 1), 0.5F),
                new AnvilOutput(new ItemStack(ModItems.WIRE_FINE_RED_COPPER.get(), 1)) }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.YELLOW_BARREL.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.TANK_STEEL.get(), 1)),
                new AnvilOutput(new ItemStack(ModItems.PLATE_LEAD.get(), 2)),
                new AnvilOutput(new ItemStack(ModItems.NUCLEAR_WASTE.get(), 10)) }).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.VITRIFIED_BARREL.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.TANK_STEEL.get(), 1)),
                new AnvilOutput(new ItemStack(ModItems.PLATE_LEAD.get(), 2)),
                new AnvilOutput(new ItemStack(ModItems.NUCLEAR_WASTE_VITRIFIED.get(), 10)) }).setTier(3));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.FUSION_HEATER.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.PIPE_STEEL.get(), 4)),
                new AnvilOutput(new ItemStack(ModItems.PIPE_COPPER.get(), 2)),
                new AnvilOutput(new ItemStack(ModItems.CIRCUIT_ANALOG.get(), 1), 0.5F) }).setTier(1));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.FUSION_HATCH.get()),
                new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.PIPE_STEEL.get(), 4)),
                new AnvilOutput(new ItemStack(ModItems.PIPE_COPPER.get(), 4)),
                new AnvilOutput(new ItemStack(ModItems.CIRCUIT_ANALOG.get(), 1), 0.75F) }).setTier(1));


        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_COMPUTER.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.CRT_DISPLAY.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.SCRAP.get(), 3)),
                        new AnvilOutput(new ItemStack(ModItems.WIRE_FINE_COPPER.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.CIRCUIT_PCB.get(), 2)),
                        new AnvilOutput(new ItemStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 1), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.CIRCUIT_CAPACITOR.get(), 1), 0.75F),
                        new AnvilOutput(new ItemStack(ModItems.CIRCUIT_CAPACITOR.get(), 1), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.CIRCUIT_ANALOG.get(), 1), 0.1F)
                }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_CRT.get(), 1),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.CRT_DISPLAY.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.SCRAP.get(), 2)),
                        new AnvilOutput(new ItemStack(ModItems.WIRE_FINE_COPPER.get(), 2)),
                        new AnvilOutput(new ItemStack(ModItems.WIRE_FINE_GOLD.get(), 2), 0.25F),
                        new AnvilOutput(new ItemStack(ModItems.CIRCUIT_VACUUM_TUBE.get(), 1), 0.25F)
                }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_TOASTER_IRON.get(), 1),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.PLATE_IRON.get(), 3)),
                        new AnvilOutput(new ItemStack(ModItems.SCRAP.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.COIL_TUNGSTEN.get(), 1)),
                        new AnvilOutput(new ItemStack(Items.BREAD, 1), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.FUSION_CORE.get(), 1), 0.01F)
                }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_TOASTER_STEEL.get(), 1),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 3)),
                        new AnvilOutput(new ItemStack(ModItems.SCRAP.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.COIL_TUNGSTEN.get(), 2)),
                        new AnvilOutput(new ItemStack(Items.BREAD, 1), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.BATTERY_SC_RADIUM.get(), 1), 0.1F),
                        new AnvilOutput(new ItemStack(ModItems.FUSION_CORE.get(), 1), 0.05F)
                }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_TOASTER_WOOD.get(), 1),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.POWDER_SAWDUST.get(), 4)),
                        new AnvilOutput(new ItemStack(ModItems.SCRAP.get(), 1)),
                        new AnvilOutput(new ItemStack(ModItems.COIL_TUNGSTEN.get(), 4)),
                        new AnvilOutput(new ItemStack(Items.BREAD, 1), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.FUSION_CORE.get(), 1), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.FUSION_CORE.get(), 1), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.GEM_ALEXANDRITE.get(), 1), 0.25F),
                        new AnvilOutput(new ItemStack(ModItems.FLAME_PONY.get(), 1), 0.01F)
                }).setTier(2));


        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.DECO_ASBESTOS.get(), 4), new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_ASBESTOS.get(), 1))}).setTier(1));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModItems.GEAR_LARGE_STEEL.get(), 1), new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 8)), new AnvilOutput(new ItemStack(ModItems.INGOT_TITANIUM.get(), 1)) }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModItems.GEAR_LARGE_IRON.get()), new AnvilOutput[] { new AnvilOutput(new ItemStack(ModItems.PLATE_IRON.get(), 8)), new AnvilOutput(new ItemStack(Items.COPPER_INGOT, 1)) }).setTier(2));

        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.PLATEMETAL_BASE.get(), 4), new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.PLATE_IRON.get(), 1))}).setTier(1));

        // Рециклинг
        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_TITANIUM.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_TITANIUM.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_RED_COPPER.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_RED_COPPER.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_TUNGSTEN.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_TUNGSTEN.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_ALUMINIUM.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_ALUMINIUM.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_STEEL.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_STEEL.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_LEAD.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_LEAD.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_BERYLLIUM.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_BERYLLIUM.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_STAINLESS.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_STAINLESS.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.DECO_RUSTY_STEEL.get().asItem(), 4),
                new AnvilOutput[] {new AnvilOutput(new ItemStack(ModItems.INGOT_STEEL.get(), 1))}
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModItems.FILING_CABINET_ITEM.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 2)),
                        new AnvilOutput(new ItemStack(ModItems.PLATE_STEEL.get(), 2), 0.5F),
                        new AnvilOutput(new ItemStack(ModItems.PLATE_POLYMER.get(), 2), 0.25F),
                        new AnvilOutput(new ItemStack(ModItems.SCRAP.get(), 1))

                }
        ).setTier(1));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModItems.EGG_GLYPHID.get()),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.GLYPHID_MEAT.get(), 2)),
                        new AnvilOutput(new ItemStack(ModItems.GLYPHID_MEAT.get(), 1), 0.5F),
                        new AnvilOutput(new ItemStack(Items.BONE, 1), 0.75F),
                        new AnvilOutput(new ItemStack(Items.EXPERIENCE_BOTTLE, 1), 0.5F)
                }
        ).setTier(1).setOverlay(OverlayType.RECYCLING));

        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.FLUID_DUCT_BOX_SILVER.get(), 1),
                new AnvilOutput(new ItemStack(ModItems.PLATE_IRON.get()))
        ).setTier(2).setOverlay(OverlayType.RECYCLING));
        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.FLUID_DUCT_BOX_COPPER.get(), 1),
                new AnvilOutput(new ItemStack(ModItems.PLATE_COPPER.get()))
        ).setTier(2).setOverlay(OverlayType.RECYCLING));
        constructionRecipes.add(new AnvilConstructionRecipe(
                new ComparableStack(ModBlocks.FLUID_DUCT_BOX_WHITE.get(), 1),
                new AnvilOutput(new ItemStack(ModItems.PLATE_ALUMINIUM.get()))
        ).setTier(2).setOverlay(OverlayType.RECYCLING));
        constructionRecipes.add(new AnvilConstructionRecipe(new ComparableStack(ModBlocks.FLUID_DUCT_EXHAUST.get(), 8),
                new AnvilOutput[] {
                        new AnvilOutput(new ItemStack(ModItems.PLATE_IRON.get())),
                        new AnvilOutput(new ItemStack(ModItems.PLATE_POLYMER.get()))
        }).setTier(2));
    }

    public static void registerMolds() {
        for (var mold : List.of(ModItems.MOLD_C9, ModItems.MOLD_C50)) {
            constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                    new ComparableStack(ModItems.MOLD_BASE.get()),
                    new TagStack(ModItemTags.INGOTS_IRON, 2)
            }, new AnvilOutput(new ItemStack(mold.get()))).setTier(1));
        }

        // Порядок соответствует вариантам 22–28 в ItemMold версии 1.7.10.
        for (var mold : List.of(ModItems.MOLD_BARREL_LIGHT, ModItems.MOLD_BARREL_HEAVY,
                ModItems.MOLD_RECEIVER_LIGHT, ModItems.MOLD_RECEIVER_HEAVY,
                ModItems.MOLD_MECHANISM, ModItems.MOLD_STOCK, ModItems.MOLD_GRIP)) {
            constructionRecipes.add(new AnvilConstructionRecipe(new AStack[]{
                    new ComparableStack(ModItems.MOLD_BASE.get()),
                    new TagStack(ModItemTags.INGOTS_STEEL, 4)
            }, new AnvilOutput(new ItemStack(mold.get()))).setTier(2));
        }
    }

    public static List<AnvilSmithingRecipe> getSmithing() {
        return smithingRecipes;
    }

    public static List<AnvilConstructionRecipe> getConstruction() {
        return new ArrayList<>(constructionRecipes);
    }
    public static void updateSmithingTiersFromConfig() {
        for(AnvilSmithingRecipe recipe : smithingRecipes) {
            recipe.updateTierFromConfig();
        }
    }
    // ========== ВНУТРЕННИЕ КЛАССЫ ==========

    public static class AnvilConstructionRecipe {
        public List<AStack> input = new ArrayList<>();
        public List<AnvilOutput> output = new ArrayList<>();
        public int tierLower = 0;
        public int tierUpper = -1;
        OverlayType overlay = OverlayType.NONE;

        public AnvilConstructionRecipe(AStack input, AnvilOutput output) {
            this.input.add(input);
            this.output.add(output);
            this.setOverlay(OverlayType.SMITHING);
        }

        public AnvilConstructionRecipe(AStack[] input, AnvilOutput output) {
            this.input.addAll(Arrays.asList(input));
            this.output.add(output);
            this.setOverlay(OverlayType.CONSTRUCTION);
        }

        public AnvilConstructionRecipe(AStack input, AnvilOutput[] output) {
            this.input.add(input);
            this.output.addAll(Arrays.asList(output));
            this.setOverlay(OverlayType.RECYCLING);
        }


        public AnvilConstructionRecipe setTier(int tier) {
            this.tierLower = tier;
            if(GeneralConfig.ENABLE_LBSM &&
                    GeneralConfig.enableLBSMUnlockAnvil != null && GeneralConfig.ENABLE_LBSM_UNLOCK_ANVIL) {
                this.tierLower = 1;
            }
            return this;
        }

        public boolean isTierValid(int tier) {
            if(this.tierUpper == -1)
                return tier >= this.tierLower;
            return tier >= this.tierLower && tier <= this.tierUpper;
        }

        public AnvilConstructionRecipe setOverlay(OverlayType overlay) {
            this.overlay = overlay;
            return this;
        }

        public OverlayType getOverlay() {
            return this.overlay;
        }

        public ItemStack getDisplay() {
            switch(this.overlay) {
                case NONE:
                case CONSTRUCTION:
                case SMITHING:
                    if(!this.output.isEmpty()) {
                        return this.output.get(0).stack.copy();
                    }
                    break;
                case RECYCLING:
                    for(AStack stack : this.input) {
                        if(stack instanceof ComparableStack)
                            return ((ComparableStack)stack).toStack();
                    }
                    break;
            }

            if(!this.output.isEmpty()) {
                return this.output.get(0).stack.copy();
            }
            return new ItemStack(Items.IRON_PICKAXE);
        }
    }

    public static class AnvilOutput {
        public ItemStack stack;
        public float chance;

        public AnvilOutput(ItemStack stack) {
            this(stack, 1F);
        }

        public AnvilOutput(ItemStack stack, float chance) {
            this.stack = stack;
            this.chance = chance;
        }

        public ItemStack getStack() {
            return stack;
        }

        public float getChance() {
            return chance;
        }
    }

    public enum OverlayType {
        NONE,
        CONSTRUCTION,
        RECYCLING,
        SMITHING,
        TOOLS
    }

    public static class AnvilSmithingRecipe {
        public int tier;
        protected ItemStack output;
        public AStack left;
        public AStack right;
        protected boolean shapeless = false;
        public boolean retainLeft = false;

        public AnvilSmithingRecipe(int tier, ItemStack out, AStack left, AStack right) {
            this.tier = tier;
            this.output = out;
            this.left = left;
            this.right = right;
            if(GeneralConfig.ENABLE_LBSM &&
                    GeneralConfig.enableLBSMUnlockAnvil != null && GeneralConfig.ENABLE_LBSM_UNLOCK_ANVIL) {
                this.tier = 1;
            }
        }

        public AnvilSmithingRecipe(int tier, ItemStack out, AStack left, AStack right, boolean shapeless, boolean retainLeft) {
            this(tier, out, left, right);
            this.shapeless = shapeless;
            this.retainLeft = retainLeft;
        }

        public void updateTierFromConfig() {
            if(GeneralConfig.ENABLE_LBSM &&
                    GeneralConfig.enableLBSMUnlockAnvil != null && GeneralConfig.ENABLE_LBSM_UNLOCK_ANVIL) {
                this.tier = 1;
            }
        }

        public AnvilSmithingRecipe makeShapeless() {
            this.shapeless = true;
            return this;
        }

        public boolean matches(ItemStack left, ItemStack right) {
            return matchesInt(left, right) != -1;
        }

        public int matchesInt(ItemStack left, ItemStack right) {
            if(doesStackMatch(left, this.left) && doesStackMatch(right, this.right))
                return 0;

            if(shapeless) {
                return doesStackMatch(right, this.left) && doesStackMatch(left, this.right) ? 1 : -1;
            }

            return -1;
        }

        public boolean doesStackMatch(ItemStack input, AStack recipe) {
            return recipe.matchesRecipe(input, false);
        }

        public List<ItemStack> getLeft() {
            return left.extractForNEI();
        }

        public List<ItemStack> getRight() {
            return right.extractForNEI();
        }

        public ItemStack getSimpleOutput() {
            return output.copy();
        }

        public ItemStack getOutput(ItemStack left, ItemStack right) {
            return getSimpleOutput();
        }

        public int amountConsumed(int index, boolean mirrored) {
            if (retainLeft) {
                if (index == 0) return 0;
                if (index == 1) return right.getStackSize();
            }
            if(index == 0)
                return mirrored ? right.getStackSize() : left.getStackSize();
            if(index == 1)
                return mirrored ? left.getStackSize() : right.getStackSize();
            return 0;
        }

        public int getTier() {
            return tier;
        }

    }

    private static class AnvilSmithingCyanideRecipe extends AnvilSmithingRecipe {
        private final String foodTag;

        AnvilSmithingCyanideRecipe(Item pill, String foodTag) {
            super(1, new ItemStack(Items.BREAD), new ComparableStack(Items.BREAD), new ComparableStack(pill));
            this.foodTag = foodTag;
            output.getOrCreateTag().putBoolean(foodTag, true);
        }

        @Override
        public int matchesInt(ItemStack left, ItemStack right) {
            return left.getItem().isEdible() && doesStackMatch(right, this.right) ? 0 : -1;
        }

        @Override
        public ItemStack getOutput(ItemStack left, ItemStack right) {
            ItemStack result = left.copyWithCount(1);
            result.getOrCreateTag().putBoolean(foodTag, true);
            return result;
        }
    }

    private static class AnvilSmithingRenameRecipe extends AnvilSmithingRecipe {
        AnvilSmithingRenameRecipe() {
            super(1, new ItemStack(Items.IRON_SWORD), new ComparableStack(Items.IRON_SWORD),
                    new ComparableStack(Items.NAME_TAG, 0));
        }

        @Override public int matchesInt(ItemStack left, ItemStack right) {
            return !left.isEmpty() && right.is(Items.NAME_TAG) && right.hasCustomHoverName() ? 0 : -1;
        }

        @Override public ItemStack getOutput(ItemStack left, ItemStack right) {
            ItemStack result = left.copyWithCount(1);
            Component name = right.getHoverName();
            String legacyName = name.getString();
            if (legacyName.contains("\\&")) {
                name = Component.literal(legacyName.replace("\\&", "§"));
            }
            return result.setHoverName(name.copy());
        }

        @Override public List<ItemStack> getRight() {
            return List.of(new ItemStack(Items.NAME_TAG).setHoverName(exampleName()));
        }

        @Override public ItemStack getSimpleOutput() {
            return super.getSimpleOutput().setHoverName(exampleName());
        }

        private Component exampleName() {
            return Component.translatable("hbm.anvil.rename_example");
        }
    }

    private static class AnvilSmithingHotRecipe extends AnvilSmithingRecipe {
        AnvilSmithingHotRecipe(int tier, ItemStack output, AStack left, AStack right) {
            super(tier, output, left, right);
        }

        @Override
        public boolean doesStackMatch(ItemStack input, AStack recipe) {
            if (input.getItem() instanceof ItemHot hot && hot.getHeat(input) < 0.5D) {
                return false;
            }
            if (input.getItem() instanceof ItemHotDusted
                    && recipe instanceof ComparableStack expected && input.is(expected.item)) {
                return input.getCount() >= expected.getStackSize()
                        && ItemHotDusted.getStage(input) == ItemHotDusted.getStage(expected.toStack());
            }
            return super.doesStackMatch(input, recipe);
        }

        @Override
        public ItemStack getOutput(ItemStack left, ItemStack right) {
            ItemStack result = getSimpleOutput();
            if (result.getItem() instanceof ItemHot hot
                    && left.getItem() instanceof ItemHot leftHot
                    && right.getItem() instanceof ItemHot rightHot) {
                hot.heatUp(result, (leftHot.getHeat(left) + rightHot.getHeat(right)) / 2.0D);
            }
            return result;
        }

        @Override
        public List<ItemStack> getLeft() {
            return heatedDisplay(super.getLeft());
        }

        @Override
        public List<ItemStack> getRight() {
            return heatedDisplay(super.getRight());
        }

        private List<ItemStack> heatedDisplay(List<ItemStack> stacks) {
            return stacks.stream().map(stack -> {
                ItemStack display = stack.copy();
                if (display.getItem() instanceof ItemHot hot) {
                    hot.heatUp(display);
                }
                return display;
            }).toList();
        }
    }

    public static class MultiAStack extends AStack {
        private final AStack[] variants;
        private final int stacksize;

        public MultiAStack(AStack... variants) {
            this.variants = variants;
            this.stacksize = variants.length > 0 ? variants[0].getStackSize() : 1;
        }

        public MultiAStack(int stacksize, AStack... variants) {
            this.variants = variants;
            this.stacksize = stacksize;
        }

        @Override
        public boolean matchesRecipe(ItemStack stack, boolean container) {
            for (AStack variant : variants) {
                if (variant.matchesRecipe(stack, container)) return true;
            }
            return false;
        }

        @Override
        public List<ItemStack> extractForNEI() {
            List<ItemStack> list = new ArrayList<>();
            for (AStack variant : variants) {
                list.addAll(variant.extractForNEI());
            }
            return list;
        }

        @Override
        public int getStackSize() {
            return stacksize;
        }

        @Override
        public AStack copy() {
            AStack[] copied = new AStack[variants.length];
            for (int i = 0; i < variants.length; i++) {
                copied[i] = variants[i].copy();
            }
            return new MultiAStack(stacksize, copied);
        }

        @Override
        public boolean isIngredientSame(AStack stack) {
            return false;
        }
    }


}