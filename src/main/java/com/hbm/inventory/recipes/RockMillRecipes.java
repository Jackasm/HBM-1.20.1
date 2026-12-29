package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockResourceStone.EnumStoneType;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.items.ItemEnumMulti;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockResourceStone;
import com.hbm.util.HBMEnums;
import com.hbm.util.ResLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public final class RockMillRecipes extends GenericRecipes<GenericRecipe> {
    public static final RockMillRecipes INSTANCE = new RockMillRecipes();

    private RockMillRecipes() {}

    @Override public int inputItemLimit() { return 3; }
    @Override public int inputFluidLimit() { return 1; }
    @Override public int outputItemLimit() { return 3; }
    @Override public int outputFluidLimit() { return 1; }
    @Override public String getFileName() { return "hbmRockMill.json"; }
    @Override public GenericRecipe instantiateRecipe(String name) { return new GenericRecipe(name); }

    @Override public void registerDefaults() {
        if (!recipeOrderedList.isEmpty()) return;
        FluidTypeHBM colloid = Fluids.COLLOID.get();
        FluidTypeHBM lava = Fluids.LAVA.get();

        crush("rock.cobble", 100, new TagStack(ItemTags.create(ResLocation.ResLocation("forge", "cobblestone"))), colloid, 250,
                weighted(Blocks.GRAVEL, 95), weighted(ModItems.POWDER_QUARTZ.get(), 5));
        crush("rock.gravel", 100, new ComparableStack(Blocks.GRAVEL), colloid, 250,
                weighted(Blocks.SAND, 75), weighted(Items.FLINT, 20), weighted(ModItems.POWDER_BORON.get(), 5));
        crush("rock.sand", 100, new TagStack(ItemTags.SAND), colloid, 250,
                weighted(ModItems.DUST.get(), 90), weighted(ModItems.POWDER_CALCIUM.get(), 5),
                weighted(ModItems.FLUORITE.get(), 5));
        crush("rock.netherrack", 100, new ComparableStack(Blocks.NETHERRACK), lava, 100,
                weighted(Blocks.GRAVEL, 50), weighted(Blocks.SOUL_SAND, 25),
                weighted(Items.GLOWSTONE_DUST, 15), weighted(ModItems.POWDER_QUARTZ.get(), 10));
        crush("rock.soulsand", 100, new ComparableStack(Blocks.SOUL_SAND), lava, 100,
                weighted(Blocks.SAND, 50), weighted(ModItems.POWDER_RED_PHOSPHORUS.get(), 25),
                weighted(ModItems.POWDER_URANIUM.get(), 15), weighted(Items.BLAZE_POWDER, 5),
                weighted(Items.NETHER_WART, 5));
        crush("rock.schist", 200, new ComparableStack(ModBlocks.STONE_GNEISS.get()), colloid, 250,
                weighted(Blocks.GRAVEL, 50), weighted(Blocks.SAND, 10), weighted(ModItems.POWDER_LITHIUM.get(), 25),
                weighted(ModItems.POWDER_NIOBIUM.get(), 5), weighted(ModItems.POWDER_URANIUM.get(), 5),
                weighted(ModItems.POWDER_GOLD.get(), 5));
        crush("rock.basalt", 200, new ComparableStack(ModBlocks.BASALT.get()), colloid, 250,
                weighted(Blocks.GRAVEL, 50),
                new ChanceOutput(ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), HBMEnums.EnumAshType.MISC), 25),
                weighted(ModItems.POWDER_QUARTZ.get(), 15), weighted(ModBlocks.GRAVEL_OBSIDIAN.get(), 10));
        ItemStack hematite = ItemBlockResourceStone.withType(EnumStoneType.HEMATITE);
        crush("rock.hematite", 200, new ComparableStack(hematite), colloid, 250,
                weighted(Blocks.GRAVEL, 65), weighted(ModItems.POWDER_IRON.get(), 25),
                weighted(ModItems.POWDER_TITANIUM.get(), 10));
        crush("rock.bauxite", 200, new ComparableStack(ItemBlockResourceStone.withType(EnumStoneType.BAUXITE)), colloid, 250,
                weighted(Blocks.GRAVEL, 25), weighted(Items.CLAY_BALL, 25), new ChanceOutput(hematite, 25),
                weighted(ModBlocks.ORE_TITANIUM.get(), 25));

        // В 1.20 болота дают ванильную грязь вместо варианта земли HBM.
        ChanceOutputMulti swamp = new ChanceOutputMulti();
        swamp.pool.add(new ChanceOutput(new ItemStack(ModItems.BRIQUETTE_PEAT.get(), 4), 150));
        swamp.pool.add(weighted(Blocks.DIRT, 49));
        swamp.pool.add(new ChanceOutput(ItemEnumMulti.stackFromEnum(ModItems.BACTERIA.get(),
                HBMEnums.EnumBacteriaType.ANTHRAX_INERT), 1));
        register(new GenericRecipe("rock.swamp").setup(100, 25).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Blocks.MUD))
                .outputItems(swamp).setIconToFirstIngredient().setGroup("autoswitch.crushing", this));

        register(new GenericRecipe("rock.clay").setup(200, 25)
                .inputItems(new TagStack(ItemTags.SAND, 2))
                .inputFluids(new FluidStackHBM(colloid, 2_500))
                .outputItems(new ItemStack(Items.CLAY_BALL, 4)));
        register(new GenericRecipe("rock.colloid").setup(100, 25)
                .inputFluids(new FluidStackHBM(colloid, 1_000))
                .outputItems(new ItemStack(Blocks.SAND)));
    }

    private void crush(String id, int duration, AStack input, FluidTypeHBM output, int amount,
                       ChanceOutput... choices) {
        ChanceOutputMulti pool = new ChanceOutputMulti();
        pool.pool.addAll(List.of(choices));
        register(new GenericRecipe(id).setup(duration, 25).setNameWrapper("rock.crushing")
                .inputItems(input)
                .inputFluids(new FluidStackHBM(Fluids.WATER.get(), 250))
                .outputFluids(new FluidStackHBM(output, amount))
                .outputItems(pool)
                .setIconToFirstIngredient()
                .setGroup("autoswitch.crushing", this));
    }

    private static ChanceOutput weighted(ItemLike item, int weight) {
        return new ChanceOutput(new ItemStack(item), weight);
    }
}
