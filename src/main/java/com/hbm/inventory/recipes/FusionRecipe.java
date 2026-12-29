package com.hbm.inventory.recipes;

import com.hbm.inventory.recipes.loader.GenericRecipe;

/** Дополнительные параметры игрового рецепта термоядерного тора. */
public final class FusionRecipe extends GenericRecipe {
    public long ignitionTemp;
    public long outputTemp;
    public double neutronFlux;
    public float r = 1F, g = 1F, b = 1F;

    public FusionRecipe(String name) { super(name); }

    public FusionRecipe parameters(long ignition, long output, double flux, float red, float green, float blue) {
        ignitionTemp = ignition;
        outputTemp = output;
        neutronFlux = flux;
        r = red;
        g = green;
        b = blue;
        return this;
    }
}
