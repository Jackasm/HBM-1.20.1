package com.hbm.integration.jei;

import com.hbm.integration.jei.assembly.AssemblyRecipeCard;
import mezz.jei.api.recipe.RecipeType;

import static com.hbm.util.RefStrings.MODID;

public class HBMJeiRecipeTypes {
    public static final RecipeType<com.hbm.inventory.recipes.CyclotronRecipes.Entry> CYCLOTRON =
            RecipeType.create(MODID, "cyclotron", com.hbm.inventory.recipes.CyclotronRecipes.Entry.class);
    public static final RecipeType<com.hbm.inventory.recipes.ParticleAcceleratorRecipes.Recipe> PARTICLE_ACCELERATOR =
            RecipeType.create(MODID, "particle_accelerator", com.hbm.inventory.recipes.ParticleAcceleratorRecipes.Recipe.class);
    public static final RecipeType<com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper> PUREX =
            RecipeType.create(MODID, "purex", com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper.class);
    public static final RecipeType<com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper> CHEMICAL_PLANT =
            RecipeType.create(MODID, "chemical_plant", com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper.class);
    public static final RecipeType<AssemblyRecipeCard> ASSEMBLY_MACHINE =
            RecipeType.create(MODID, "assembly_machine", AssemblyRecipeCard.class);
    public static final RecipeType<HBMRecipeWrapper> ANVIL =
            RecipeType.create(MODID, "anvil_ntm", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> ANVIL_CONSTRUCTION =
            RecipeType.create(MODID, "anvil_construction", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> PRESS =
            RecipeType.create(MODID, "press", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> BLAST_FURNACE =
            RecipeType.create(MODID, "blast_furnace", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> COMBINATION_FURNACE =
            RecipeType.create(MODID, "combination_furnace", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> ROTARY_FURNACE =
            RecipeType.create(MODID, "rotary_furnace", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> CRUCIBLE =
            RecipeType.create(MODID, "crucible", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> CASTING =
            RecipeType.create(MODID, "casting", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> SOLDERING_STATION =
            RecipeType.create(MODID, "soldering_station", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> ARC_FURNACE =
            RecipeType.create(MODID, "arc_furnace", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> ARC_WELDER =
            RecipeType.create(MODID, "arc_welder", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> GAS_CENTRIFUGE =
            RecipeType.create(MODID, "gas_centrifuge", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> LIQUEFACTOR =
            RecipeType.create(MODID, "liquefactor", HBMRecipeWrapper.class);
    public static final RecipeType<HBMRecipeWrapper> MIXER =
            RecipeType.create(MODID, "mixer", HBMRecipeWrapper.class);
    public static final RecipeType<HBMRecipeWrapper> SOLIDIFIER =
            RecipeType.create(MODID, "solidifier", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> CRYSTALLIZER =
            RecipeType.create(MODID, "crystallizer", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> CENTRIFUGE =
            RecipeType.create(MODID, "centrifuge", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> REFINERY =
            RecipeType.create(MODID, "refinery", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> FRACTION_TOWER =
            RecipeType.create(MODID, "fraction_tower", HBMRecipeWrapper.class);
    public static final RecipeType<HBMRecipeWrapper> CATALYTIC_CRACKER =
            RecipeType.create(MODID, "catalytic_cracker", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> CATALYTIC_REFORMER =
            RecipeType.create(MODID, "catalytic_reformer", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> VACUUM_DISTILL =
            RecipeType.create(MODID, "vacuum_distill", HBMRecipeWrapper.class);
    public static final RecipeType<HBMRecipeWrapper> COKER =
            RecipeType.create(MODID, "coker", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> HYDROTREATER =
            RecipeType.create(MODID, "hydrotreater", HBMRecipeWrapper.class);
    public static final RecipeType<HBMRecipeWrapper> RADIOLYSIS =
            RecipeType.create(MODID, "radiolysis", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> BOILER =
            RecipeType.create(MODID, "boiler", HBMRecipeWrapper.class);
    public static final RecipeType<HBMRecipeWrapper> SOLAR_BOILER =
            RecipeType.create(MODID, "solar_boiler", HBMRecipeWrapper.class);
    public static final RecipeType<HBMRecipeWrapper> INTAKE =
            RecipeType.create(MODID, "intake", HBMRecipeWrapper.class);

    public static final RecipeType<com.hbm.inventory.recipes.RockMillRecipeView> ROCK_MILL =
            RecipeType.create(MODID, "rock_mill", com.hbm.inventory.recipes.RockMillRecipeView.class);

    public static final RecipeType<HBMRecipeWrapper> SHREDDER =
            RecipeType.create(MODID, "shredder", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> COMPRESSOR =
            RecipeType.create(MODID, "compressor", HBMRecipeWrapper.class);

    public static final RecipeType<HBMRecipeWrapper> AMMO_PRESS =
            RecipeType.create(MODID, "ammo_press", HBMRecipeWrapper.class);

}
