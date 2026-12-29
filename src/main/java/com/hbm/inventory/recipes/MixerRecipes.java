package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.*;
import com.hbm.inventory.recipes.common.*;
import com.hbm.items.ModItems;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.HBMEnums;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import com.hbm.items.ModItemTags;

import static com.hbm.util.ResLocation.ResLocation;
import java.util.*;

public final class MixerRecipes {
    private static final Map<FluidTypeHBM, MixerRecipe[]> RECIPES = new LinkedHashMap<>();
    private MixerRecipes() {}
	public static void registerDefaults() {
        RECIPES.clear();
        // По 5 000 HE за цикл, как у соответствующих рецептов химзавода.
        register(Fluids.ETHANOL.get(), new MixerRecipe(1_000, 100)
                .setStack1(new FluidStackHBM(Fluids.WATER.get(), 500))
                .setSolid(new ComparableStack(Items.SUGAR, 10)));
        register(Fluids.PEROXIDE.get(), new MixerRecipe(1_000, 100)
                .setStack1(new FluidStackHBM(Fluids.WATER.get(), 1_000)));
		register(Fluids.COOLANT.get(), new MixerRecipe(2_000, 50).setStack1(new FluidStackHBM(Fluids.WATER.get(), 1_800)).setSolid(new TagStack(ItemTags.create(ResLocation("forge", "powders/niter")))));
		register(Fluids.CRYOGEL.get(), new MixerRecipe(2_000, 50).setStack1(new FluidStackHBM(Fluids.COOLANT.get(), 1_800)).setSolid(new ComparableStack(ModItems.POWDER_ICE.get())));
		register(Fluids.NITAN.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.KEROSENE.get(), 600)).setStack2(new FluidStackHBM(Fluids.MERCURY.get(), 200)).setSolid(new ComparableStack(ModItems.POWDER_NITAN_MIX.get())));
		register(Fluids.FRACKSOL.get(),
				new MixerRecipe(1_000, 20).setStack1(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 900)).setStack2(new FluidStackHBM(Fluids.PETROLEUM.get(), 100)),
				new MixerRecipe(1_000, 20).setStack1(new FluidStackHBM(Fluids.WATER.get(), 1000)).setStack2(new FluidStackHBM(Fluids.PETROLEUM.get(), 100)).setSolid(new ComparableStack(ModItems.SULFUR.get())));
		register(Fluids.ENDERJUICE.get(), new MixerRecipe(100, 100).setStack1(new FluidStackHBM(Fluids.XPJUICE.get(), 500)).setSolid(new ComparableStack(ModItems.POWDER_DIAMOND.get())));
		register(Fluids.SALIENT.get(), new MixerRecipe(1000, 20).setStack1(new FluidStackHBM(Fluids.SEEDSLURRY.get(), 500)).setStack2(new FluidStackHBM(Fluids.BLOOD.get(), 500)));
		register(Fluids.COLLOID.get(), new MixerRecipe(500, 20).setStack1(new FluidStackHBM(Fluids.WATER.get(), 500)).setSolid(new ComparableStack(ModItems.DUST.get())));
		register(Fluids.PHOSGENE.get(), new MixerRecipe(1000, 20).setStack1(new FluidStackHBM(Fluids.UNSATURATEDS.get(), 500)).setStack2(new FluidStackHBM(Fluids.CHLORINE.get(), 500)));
		register(Fluids.MUSTARDGAS.get(), new MixerRecipe(1000, 20).setStack1(new FluidStackHBM(Fluids.REFORMGAS.get(), 750)).setStack2(new FluidStackHBM(Fluids.CHLORINE.get(), 250)).setSolid(new ComparableStack(ModItems.SULFUR.get())));
		register(Fluids.IONGEL.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.WATER.get(), 1000)).setStack2(new FluidStackHBM(Fluids.HYDROGEN.get(), 200)).setSolid(new ComparableStack(ModItems.PELLET_CHARGED.get())));
		register(Fluids.EGG.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.RADIOSOLVENT.get(), 500)).setSolid(new ComparableStack(Items.EGG)));
		register(Fluids.FISHOIL.get(), new MixerRecipe(100, 50).setSolid(new TagStack(ItemTags.FISHES)));
		register(Fluids.SUNFLOWEROIL.get(), new MixerRecipe(100, 50).setSolid(new ComparableStack(Items.SUNFLOWER)));
		register(Fluids.FULLERENE.get(), new MixerRecipe(250, 50).setStack1(new FluidStackHBM(Fluids.RADIOSOLVENT.get(), 500)).setSolid(new ComparableStack(ItemEnumMulti.createStackWithMeta(ModItems.POWDER_ASH, 1, HBMEnums.EnumAshType.SOOT.ordinal()))));

		register(Fluids.SOLVENT.get(),
				new MixerRecipe(1000, 50).setStack1(new FluidStackHBM(Fluids.NAPHTHA.get(), 500)).setStack2(new FluidStackHBM(Fluids.AROMATICS.get(), 500)),
				new MixerRecipe(1000, 50).setStack1(new FluidStackHBM(Fluids.NAPHTHA_CRACK.get(), 500)).setStack2(new FluidStackHBM(Fluids.AROMATICS.get(), 500)),
				new MixerRecipe(1000, 50).setStack1(new FluidStackHBM(Fluids.NAPHTHA_DS.get(), 500)).setStack2(new FluidStackHBM(Fluids.AROMATICS.get(), 500)),
				new MixerRecipe(1000, 50).setStack1(new FluidStackHBM(Fluids.NAPHTHA_COKER.get(), 500)).setStack2(new FluidStackHBM(Fluids.AROMATICS.get(), 500)));
		register(Fluids.SULFURIC_ACID.get(), new MixerRecipe(500, 50).setStack1(new FluidStackHBM(Fluids.PEROXIDE.get(), 800)).setSolid(new ComparableStack(ModItems.SULFUR.get())));
		register(Fluids.NITRIC_ACID.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 500)).setSolid(new TagStack(ItemTags.create(ResLocation("forge", "powders/niter")))));
		register(Fluids.RADIOSOLVENT.get(), new MixerRecipe(1000, 50).setStack1(new FluidStackHBM(Fluids.REFORMGAS.get(), 750)).setStack2(new FluidStackHBM(Fluids.CHLORINE.get(), 250)));
		register(Fluids.SCHRABIDIC.get(), new MixerRecipe(16_000, 100).setStack1(new FluidStackHBM(Fluids.SAS3.get(), 8_000)).setStack2(new FluidStackHBM(Fluids.PEROXIDE.get(), 6_000)).setSolid(new ComparableStack(ModItems.PELLET_CHARGED.get())));

		register(Fluids.PETROIL.get(), new MixerRecipe(1_000, 30).setStack1(new FluidStackHBM(Fluids.RECLAIMED.get(), 800)).setStack2(new FluidStackHBM(Fluids.LUBRICANT.get(), 200)));
		register(Fluids.LUBRICANT.get(),
				new MixerRecipe(1_000, 20).setStack1(new FluidStackHBM(Fluids.HEATINGOIL.get(), 500)).setStack2(new FluidStackHBM(Fluids.UNSATURATEDS.get(), 500)),
				new MixerRecipe(1_000, 20).setStack1(new FluidStackHBM(Fluids.FISHOIL.get(), 800)).setStack2(new FluidStackHBM(Fluids.ETHANOL.get(), 200)),
				new MixerRecipe(1_000, 20).setStack1(new FluidStackHBM(Fluids.SUNFLOWEROIL.get(), 800)).setStack2(new FluidStackHBM(Fluids.ETHANOL.get(), 200)));
		register(Fluids.BIOFUEL.get(),
				new MixerRecipe(250, 20).setStack1(new FluidStackHBM(Fluids.FISHOIL.get(), 500)).setStack2(new FluidStackHBM(Fluids.WOODOIL.get(), 500)),
				new MixerRecipe(200, 20).setStack1(new FluidStackHBM(Fluids.SUNFLOWEROIL.get(), 500)).setStack2(new FluidStackHBM(Fluids.WOODOIL.get(), 500)));
		register(Fluids.NITROGLYCERIN.get(),
				new MixerRecipe(1000, 20).setStack1(new FluidStackHBM(Fluids.PETROLEUM.get(), 1_000)).setStack2(new FluidStackHBM(Fluids.NITRIC_ACID.get(), 1_000)),
				new MixerRecipe(1000, 20).setStack1(new FluidStackHBM(Fluids.FISHOIL.get(), 500)).setStack2(new FluidStackHBM(Fluids.NITRIC_ACID.get(), 500)));

		register(Fluids.THORIUM_SALT.get(), new MixerRecipe(1_000, 30).setStack1(new FluidStackHBM(Fluids.CHLORINE.get(), 1000)).setSolid(new TagStack(ModItemTags.DUSTS_THORIUM)));

		register(Fluids.SYNGAS.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.COALOIL.get(), 500)).setStack2(new FluidStackHBM(Fluids.STEAM.get(), 500)));
		register(Fluids.OXYHYDROGEN.get(),
				new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.HYDROGEN.get(), 500)).setStack2(new FluidStackHBM(Fluids.AIR.get(), 2_000)),
				new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.HYDROGEN.get(), 500)).setStack2(new FluidStackHBM(Fluids.OXYGEN.get(), 500)));


        register(Fluids.PETROIL_LEADED.get(), new MixerRecipe(12_000, 40).setStack1(new FluidStackHBM(Fluids.PETROIL.get(), 10_000)).setSolid(antiknock()));
        register(Fluids.GASOLINE_LEADED.get(), new MixerRecipe(12_000, 40).setStack1(new FluidStackHBM(Fluids.GASOLINE.get(), 10_000)).setSolid(antiknock()));
        register(Fluids.COALGAS_LEADED.get(), new MixerRecipe(12_000, 40).setStack1(new FluidStackHBM(Fluids.COALGAS.get(), 10_000)).setSolid(antiknock()));

		register(Fluids.DIESEL_REFORM.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.DIESEL.get(), 900)).setStack2(new FluidStackHBM(Fluids.REFORMATE.get(), 100)));
		register(Fluids.DIESEL_CRACK_REFORM.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.DIESEL_CRACK.get(), 900)).setStack2(new FluidStackHBM(Fluids.REFORMATE.get(), 100)));
		register(Fluids.KEROSENE_REFORM.get(), new MixerRecipe(1_000, 50).setStack1(new FluidStackHBM(Fluids.KEROSENE.get(), 900)).setStack2(new FluidStackHBM(Fluids.REFORMATE.get(), 100)));

		register(Fluids.CHLOROCALCITE_SOLUTION.get(), new MixerRecipe(500, 50).setStack1(new FluidStackHBM(Fluids.WATER.get(), 250)).setStack2(new FluidStackHBM(Fluids.NITRIC_ACID.get(), 250)).setSolid(new ComparableStack(ModItems.POWDER_CHLOROCALCITE.get())));
		register(Fluids.CHLOROCALCITE_MIX.get(), new MixerRecipe(1000, 50).setStack1(new FluidStackHBM(Fluids.CHLOROCALCITE_SOLUTION.get(), 500)).setStack2(new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 500)).setSolid(new ComparableStack(ModItems.POWDER_FLUX.get())));
		register(Fluids.PHEROMONE_M.get(), new MixerRecipe(2000, 10).setStack1(new FluidStackHBM(Fluids.PHEROMONE.get(), 1500)).setStack2(new FluidStackHBM(Fluids.BLOOD.get(), 500)).setSolid(new ComparableStack(ModItems.PILL_HERBAL.get())));

		register(Fluids.BAUXITE_SOLUTION.get(), new MixerRecipe(300, 80).setStack1(new FluidStackHBM(Fluids.LYE.get(), 50)).setSolid(new ComparableStack(com.hbm.items.block.ItemBlockResourceStone.withType(com.hbm.blocks.generic.BlockResourceStone.EnumStoneType.BAUXITE))));
        register(Fluids.LYE.get(), new MixerRecipe(100, 100).setStack1(new FluidStackHBM(Fluids.WATER.get(), 100)).setSolid(woodAsh()));
		register(Fluids.ALUMINA.get(), new MixerRecipe(200, 40).setStack1(new FluidStackHBM(Fluids.SODIUM_ALUMINATE.get(), 150)).setSolid(new ComparableStack(ModItems.POWDER_FLUORITE.get(), 3)),
								 new MixerRecipe(300, 40).setStack1(new FluidStackHBM(Fluids.SODIUM_ALUMINATE.get(), 150)).setSolid(new ComparableStack(ModItems.CHUNK_ORE_CRYOLITE.get())));

		register(Fluids.PERFLUOROMETHYL.get(), new MixerRecipe(1000, 20).setStack1(new FluidStackHBM(Fluids.PETROLEUM.get(), 1000)).setStack2(new FluidStackHBM(Fluids.UNSATURATEDS.get(), 500)).setSolid(new ComparableStack(ModItems.POWDER_FLUORITE.get())));

		register(Fluids.BITUMEN.get(), new MixerRecipe(50, 20).setSolid(new TagStack(ItemTags.create(ResLocation("forge", "tar")))));
	}

    private static AStack antiknock() {
        return new ComparableStack(ModItems.FUEL_ADDITIVE.get()) {
            @Override public boolean matchesRecipe(net.minecraft.world.item.ItemStack stack, boolean ignoreSize) {
                return super.matchesRecipe(stack, ignoreSize) &&
                    ((ItemEnumMulti<?>) stack.getItem()).getType(stack) == HBMEnums.EnumFuelAdditive.ANTIKNOCK;
            }
        };
    }

    private static AStack woodAsh() {
        return new ComparableStack(ModItems.POWDER_ASH.get()) {
            @Override public boolean matchesRecipe(net.minecraft.world.item.ItemStack stack, boolean ignoreSize) {
                return super.matchesRecipe(stack, ignoreSize) &&
                    ((ItemEnumMulti<?>) stack.getItem()).getType(stack) == HBMEnums.EnumAshType.WOOD;
            }
        };
    }

    public static void register(FluidTypeHBM type, MixerRecipe... recipes) { RECIPES.put(type, recipes); }
    public static MixerRecipe[] getOutput(FluidTypeHBM type) { return RECIPES.getOrDefault(type, new MixerRecipe[0]); }
    public static Map<FluidTypeHBM, MixerRecipe[]> getRecipes() { return Collections.unmodifiableMap(RECIPES); }
    public static final class MixerRecipe {
        public FluidStackHBM input1, input2;
        public AStack solidInput;
        public final int output, processTime;
        public MixerRecipe(int output, int processTime) { this.output = output; this.processTime = processTime; }
        public MixerRecipe setStack1(FluidStackHBM input) { input1 = input; return this; }
        public MixerRecipe setStack2(FluidStackHBM input) { input2 = input; return this; }
        public MixerRecipe setSolid(AStack input) { solidInput = input; return this; }
    }
}
