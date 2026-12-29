package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.items.ModItems;
import com.hbm.items.machine.SpentFuelVariants;
import com.hbm.items.machine.SpentFuelVariants.Pwr;
import com.hbm.items.machine.SpentFuelVariants.Watz;
import com.hbm.items.machine.ItemFluidIcon;
import net.minecraft.world.item.ItemStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;

/** Встроенные рецепты PUREX в порядке оригинала. */
public final class PUREXRecipes extends GenericRecipes<GenericRecipe> {
    public static final PUREXRecipes INSTANCE = new PUREXRecipes();
    private PUREXRecipes() {}
    private static final String WATZ_GROUP = "autoswitch.watz";

    /** Пересобирает встроенный каталог, очищая ранее зарегистрированные группы. */
    public void initializeBuiltins() {
        for (String id : recipeNameMap.keySet()) {
            pooledBlueprints.remove(id);
            blueprintPools.values().forEach(ids -> ids.removeIf(id::equals));
        }
        blueprintPools.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        deleteRecipes();
        registerDefaults();
    }

    @Override public int inputItemLimit() { return 3; }
    @Override public int inputFluidLimit() { return 3; }
    @Override public int outputItemLimit() { return 6; }
    @Override public int outputFluidLimit() { return 1; }
    @Override public String getFileName() { return "hbmPUREX.json"; }
    @Override public GenericRecipe instantiateRecipe(String name) { return new GenericRecipe(name); }

    @Override public void registerDefaults() {
        long pilePower = 100;
        long zirnoxPower = 1_000;
        long pwrPower = 2_500;
        long watzPower = 10_000;
        long vitrification = 1_000;

        this.register(new GenericRecipe("purex.uzh").setup(600, 1_000)
                .inputItems(new ComparableStack(ModItems.BILLET_URANIUM_FUEL.get()),
                        new ComparableStack(ModItems.BILLET_ZIRCONIUM.get(), 3))
                .inputFluids(new FluidStackHBM(Fluids.NITRIC_ACID.get(), 1_000), new FluidStackHBM(Fluids.HYDROGEN.get(), 4000))
                .outputItems(new ItemStack(ModItems.BILLET_UZH.get(), 4)));

        this.register(new GenericRecipe("purex.flashgold").setup(600, 1_000)
                .inputItems(new ComparableStack(ModItems.BILLET_AU198.get()),
                        new ComparableStack(ModItems.PELLET_CHARGED.get()))
                .inputFluids(new FluidStackHBM(Fluids.AMAT.get(), 1_000))
                .outputItems(new ItemStack(ModItems.BILLET_BALEFIRE_GOLD.get(), 2)));

        this.register(new GenericRecipe("purex.flashlead").setup(600, 1_000)
                .inputItems(new ComparableStack(ModItems.BILLET_PB209.get()),
                        new ComparableStack(ModItems.BILLET_BALEFIRE_GOLD.get()))
                .inputFluids(new FluidStackHBM(Fluids.AMAT.get(), 1_000))
                .outputItems(new ItemStack(ModItems.BILLET_FLASHLEAD.get(), 1)));

		//CP-1
		String autoPile = "autoswitch.pile";





        // Переработка стержней Mk2.
        this.register(new GenericRecipe("purex.pilemk2pu239").setup(40, pilePower).setNameWrapper("purex.recycle").setGroup(autoPile, this)
                .inputItems(new ComparableStack(ModItems.PILE_MK2_ROD_PU239.get()))
                .inputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 100))
                .outputItems(new ItemStack(ModItems.BILLET_PU239.get(), 2),
                        new ItemStack(ModItems.BILLET_URANIUM.get(), 1))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pilemk2rgp").setup(40, pilePower).setNameWrapper("purex.recycle").setGroup(autoPile, this)
                .inputItems(new ComparableStack(ModItems.PILE_MK2_ROD_RGP.get()))
                .inputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 100))
                .outputItems(new ItemStack(ModItems.BILLET_PU_MIX.get(), 2),
                        new ItemStack(ModItems.BILLET_NUCLEAR_WASTE.get(), 1))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pilemk2thorium").setup(40, pilePower).setNameWrapper("purex.recycle").setGroup(autoPile, this)
                .inputItems(new ComparableStack(ModItems.PILE_MK2_ROD_THORIUM_FUEL.get()))
                .inputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 100))
                .outputItems(new ItemStack(ModItems.BILLET_THORIUM_FUEL.get(), 2),
                        new ItemStack(ModItems.BILLET_NUCLEAR_WASTE.get(), 1))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pilemk2waste").setup(40, pilePower).setNameWrapper("purex.recycle").setGroup(autoPile, this)
                .inputItems(new ComparableStack(ModItems.PILE_MK2_ROD_WASTE.get()))
                .inputFluids(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 100))
                .outputItems(new ItemStack(ModItems.BILLET_NUCLEAR_WASTE.get(), 2),
                        new ItemStack(ModItems.BILLET_POLONIUM.get(), 1))
                .setIconToFirstIngredient());

		// ZIRNOX
		String autoZirnox = "autoswitch.zirnox";

        this.register(new GenericRecipe("purex.zirnoxnu").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_NATURAL_URANIUM.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_U238.get(), 1),
                        new ItemStack(ModItems.NUGGET_PU_MIX.get(), 2),
                        new ItemStack(ModItems.NUGGET_PU239.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 2))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxmeu").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_URANIUM.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU_MIX.get(), 1),
                        new ItemStack(ModItems.NUGGET_PLUTONIUM.get(), 2),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 2))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxthmeu").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_THORIUM.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_U238.get(), 1),
                        new ItemStack(ModItems.NUGGET_TH232.get(), 1),
                        new ItemStack(ModItems.NUGGET_U233.get(), 2),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 2))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxmox").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_MOX.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU_MIX.get(), 1),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUGGET_U238.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxmep").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_PLUTONIUM.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU_MIX.get(), 2),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxheu233").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_U233.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_U235.get(), 1),
                        new ItemStack(ModItems.NUGGET_NEPTUNIUM.get(), 1),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxheu235").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_U235.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU238.get(), 1),
                        new ItemStack(ModItems.NUGGET_NEPTUNIUM.get(), 1),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxles").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_SCHRABIDIUM.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_BERYLLIUM.get(), 2),
                        new ItemStack(ModItems.NUGGET_PU239.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 2))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.zirnoxzfbmox").setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, this)
                .inputItems(new ComparableStack(ModItems.WASTE_ZFB_MOX.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 3),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUGGET_PU_MIX.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 1))
                .setIconToFirstIngredient());

		// PWR
		String autoPWR = "autoswitch.pwr";

        this.register(new GenericRecipe("purex.pwrmeu").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.MEU))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_U238.get(), 3),
                        new ItemStack(ModItems.NUGGET_PLUTONIUM.get(), 4),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 2),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrheu233").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HEU233))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_U235.get(), 3),
                        new ItemStack(ModItems.NUGGET_PU238.get(), 3),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 5))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrheu235").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HEU235))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_NEPTUNIUM.get(), 3),
                        new ItemStack(ModItems.NUGGET_PU238.get(), 3),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 5))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrmen").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.MEN))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_U238.get(), 3),
                        new ItemStack(ModItems.NUGGET_PU239.get(), 4),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 2),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrhen237").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HEN237))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU238.get(), 2),
                        new ItemStack(ModItems.NUGGET_PU239.get(), 4),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 5))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrmox").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.MOX))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_U238.get(), 3),
                        new ItemStack(ModItems.NUGGET_PU240.get(), 4),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 2),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrmep").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.MEP))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_LEAD.get(), 2),
                        new ItemStack(ModItems.NUGGET_PU_MIX.get(), 4),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 2),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 3))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrhep239").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HEP239))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU_MIX.get(), 2),
                        new ItemStack(ModItems.NUGGET_PU240.get(), 4),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 5))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrhep241").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HEP241))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_LEAD.get(), 3),
                        new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 2),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 6))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrmea").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.MEA))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_LEAD.get(), 3),
                        new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 2),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 6))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrhea242").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HEA242))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_LEAD.get(), 3),
                        new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 2),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 6))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrhes326").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HES326))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_SOLINIUM.get(), 3),
                        new ItemStack(ModItems.NUGGET_LEAD.get(), 2),
                        new ItemStack(ModItems.NUGGET_EUPHEMIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 6))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrhes327").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.HES327))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_AUSTRALIUM.get(), 4),
                        new ItemStack(ModItems.NUGGET_LEAD.get(), 1),
                        new ItemStack(ModItems.NUGGET_EUPHEMIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 6))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrbfbam").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.BFB_AM_MIX))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_AM_MIX.get(), 9),
                        new ItemStack(ModItems.NUGGET_PU_MIX.get(), 2),
                        new ItemStack(ModItems.NUGGET_BISMUTH.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 1))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.pwrbfpu241").setup(100, pwrPower).setNameWrapper("purex.recycle").setGroup(autoPWR, this)
                .inputItems(spentPwr(Pwr.BFB_PU241))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU241.get(), 9),
                        new ItemStack(ModItems.NUGGET_PU_MIX.get(), 2),
                        new ItemStack(ModItems.NUGGET_BISMUTH.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 1))
                .setIconToFirstIngredient());

		// Molten Salt

        this.register(new GenericRecipe("purex.thoriumsalt").setup(20, 10_000)
                .setIcon(ItemFluidIcon.make(Fluids.THORIUM_SALT.get(), 1))
                .inputFluids(new FluidStackHBM(Fluids.THORIUM_SALT_DEPLETED.get(), 16_000))
                .inputItems(new ComparableStack(ModItems.NUGGET_TH232.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.THORIUM_SALT.get(), 16_000))
                .outputItems(
        new ChanceOutput(new ItemStack(ModItems.NUGGET_U233.get(), 1), 0.5F),
        new ChanceOutput(new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 1), 0.25F)));

		// Watz
		String autoWatz = WATZ_GROUP;

        this.register(new GenericRecipe("purex.watzschrab").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.SCHRABIDIUM))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_SOLINIUM.get(), 15),
                        new ItemStack(ModItems.NUGGET_EUPHEMIUM.get(), 3),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzhes").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.HES))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_SOLINIUM.get(), 17),
                        new ItemStack(ModItems.NUGGET_EUPHEMIUM.get(), 1),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzmes").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.MES))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_SOLINIUM.get(), 12),
                        new ItemStack(ModItems.NUGGET_TANTALIUM.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzles").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.LES))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_SOLINIUM.get(), 9),
                        new ItemStack(ModItems.NUGGET_TANTALIUM.get(), 9),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzhen").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.HEN))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU239.get(), 12),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzmeu").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.MEU))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU239.get(), 12),
                        new ItemStack(ModItems.NUGGET_BISMUTH.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzmep").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.MEP))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_PU241.get(), 12),
                        new ItemStack(ModItems.NUGGET_BISMUTH.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzlead").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.LEAD))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_LEAD.get(), 6),
                        new ItemStack(ModItems.NUGGET_BISMUTH.get(), 12),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzboron").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.BORON))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.POWDER_COAL_TINY.get(), 12),
                        new ItemStack(ModItems.NUGGET_CO60.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.watzdu").setup(60, watzPower).setNameWrapper("purex.recycle").setGroup(autoWatz, this)
                .inputItems(spentWatz(Watz.DU))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 500), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250))
                .outputItems(new ItemStack(ModItems.NUGGET_POLONIUM.get(), 12),
                        new ItemStack(ModItems.NUGGET_PU238.get(), 6),
                        new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2))
                .outputFluids(new FluidStackHBM(Fluids.WATZ.get(), 1_000))
                .setIconToFirstIngredient());


        // ICF
        this.register(new GenericRecipe("purex.icf").setup(300, 10_000).setNameWrapper("purex.recycle")
                .inputItems(new ComparableStack(ModItems.ICF_PELLET_DEPLETED.get()))
                .outputItems(new ItemStack(ModItems.ICF_PELLET_EMPTY.get()),
                        new ItemStack(ModItems.PELLET_CHARGED.get()), new ItemStack(ModItems.POWDER_IRON.get()))
                .outputFluids(new FluidStackHBM(Fluids.HELIUM4.get(), 1_250))
                .setIconToFirstIngredient());

		/// Vitrification

        this.register(new GenericRecipe("purex.vitliquid").setup(100, vitrification)
                .inputItems(new ComparableStack(ModItems.SAND_MIX_LEAD.get()))
                .inputFluids(new FluidStackHBM(Fluids.WASTEFLUID.get(), 1_000))
                .outputItems(new ItemStack(ModItems.NUCLEAR_WASTE_VITRIFIED.get())));

        this.register(new GenericRecipe("purex.vitgaseous").setup(100, vitrification)
                .inputItems(new ComparableStack(ModItems.SAND_MIX_LEAD.get()))
                .inputFluids(new FluidStackHBM(Fluids.WASTEGAS.get(), 1_000))
                .outputItems(new ItemStack(ModItems.NUCLEAR_WASTE_VITRIFIED.get())));

        this.register(new GenericRecipe("purex.vitsolid").setup(300, vitrification)
                .inputItems(new ComparableStack(ModItems.SAND_MIX_LEAD.get()), new ComparableStack(ModItems.NUCLEAR_WASTE.get(), 4))
                .outputItems(new ItemStack(ModItems.NUCLEAR_WASTE_VITRIFIED.get(), 4)));

		// Schrabidium

        this.register(new GenericRecipe("purex.schraranium").setup(200, 1_000).setNameWrapper("purex.schrab")
                .inputItems(new ComparableStack(ModItems.INGOT_SCHRARANIUM.get()))
                .inputFluids(new FluidStackHBM(Fluids.KEROSENE.get(), 2_000), new FluidStackHBM(Fluids.NITRIC_ACID.get(), 1_000))
                .outputItems(new ItemStack(ModItems.NUGGET_SCHRABIDIUM.get(), 3),
                        new ItemStack(ModItems.NUGGET_URANIUM.get(), 3),
                        new ItemStack(ModItems.NUGGET_NEPTUNIUM.get(), 2))
                .setIconToFirstIngredient());

		String autoSchrab = "autoswitch.schrab";

        this.register(new GenericRecipe("purex.schrabzirnox").setup(200, 50_000).setNameWrapper("purex.schrab").setGroup(autoSchrab, this)
                .inputItems(new ComparableStack(ModItems.WASTE_PLUTONIUM.get()))
                .inputFluids(new FluidStackHBM(Fluids.SOLVENT.get(), 4_000), new FluidStackHBM(Fluids.SCHRABIDIC.get(), 250))
                .outputItems(new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 1),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 3),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 4))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.schrabpwr").setup(200, 50_000).setNameWrapper("purex.schrab").setGroup(autoSchrab, this)
                .inputItems(spentPwr(Pwr.MEP))
                .inputFluids(new FluidStackHBM(Fluids.SOLVENT.get(), 4_000), new FluidStackHBM(Fluids.SCHRABIDIC.get(), 250))
                .outputItems(new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 1),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 3),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 4))
                .setIconToFirstIngredient());

        this.register(new GenericRecipe("purex.schrabmen").setup(200, 50_000).setNameWrapper("purex.schrab").setGroup(autoSchrab, this)
                .inputItems(spentPwr(Pwr.MEN))
                .inputFluids(new FluidStackHBM(Fluids.SOLVENT.get(), 4_000), new FluidStackHBM(Fluids.SCHRABIDIC.get(), 250))
                .outputItems(new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 1),
                        new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 3),
                        new ItemStack(ModItems.NUCLEAR_WASTE_TINY.get(), 4))
                .setIconToFirstIngredient());
    }

    private static ComparableStack spentPwr(Pwr type) {
        return new ComparableStack(SpentFuelVariants.stack(type));
    }

    private static ComparableStack spentWatz(Watz type) {
        return new ComparableStack(SpentFuelVariants.stack(type));
    }

}
