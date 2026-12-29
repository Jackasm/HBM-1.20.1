package com.hbm.inventory.recipes;

import com.hbm.inventory.recipes.loader.GenericRecipe;

public final class PlasmaForgeRecipe extends GenericRecipe {
    public long ignitionTemp;
    public PlasmaForgeRecipe(String name) { super(name); }
    public PlasmaForgeRecipe setInputEnergy(long energy) { ignitionTemp = energy; return this; }
}
