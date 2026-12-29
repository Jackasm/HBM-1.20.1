package com.hbm.integration.jei;

import com.hbm.integration.jei.chemicalplant.ChemicalPlantRecipeWrapper;
import com.hbm.inventory.recipes.ChemicalPlantRecipeView;
import com.hbm.inventory.recipes.ExposureChamberRecipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.datagen.worldgen.feature.BedrockOreFeature;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.tileentity.machine.TileEntityDeuteriumExtractor;
import com.hbm.tileentity.machine.oil.TileEntityMachineFrackingTower;
import com.hbm.tileentity.machine.oil.TileEntityMachineOilWell;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.SILEXRecipes;
import com.hbm.inventory.recipes.PyroOvenRecipes;
import com.hbm.inventory.recipes.FluidBreederRecipes;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.recipes.FuelPoolRecipes;
import com.hbm.inventory.recipes.AnnihilatorRecipes;
import com.hbm.inventory.recipes.PedestalRecipes;
import com.hbm.items.machine.ItemBlueprints;
import net.minecraft.world.item.crafting.Ingredient;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityAshpit;
import com.hbm.tileentity.machine.TileEntityFurnaceBrick;
import com.hbm.util.HBMEnums.EnumAshType;
import com.hbm.itempool.ItemPool;
import com.hbm.itempool.ItemPoolsSatellite;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.machine.ItemSilexMaterial;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.items.machine.PWRFuel;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import com.hbm.tileentity.machine.TileEntityMachineRadGen;
import com.hbm.tileentity.machine.TileEntityMachineMiningLaser;
import com.hbm.tileentity.machine.TileEntityMachinePumpBase;
import com.hbm.tileentity.machine.TileEntityMachinePumpSteam;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import com.hbm.tileentity.machine.TileEntityMachineWoodBurner;
import net.minecraftforge.registries.ForgeRegistries;
import com.hbm.items.machine.SpentFuelVariants;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKFluidColumn;
import net.minecraft.network.chat.Component;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import com.hbm.inventory.recipes.ElectrolyserMetalRecipes;
import com.hbm.items.machine.ItemScraps;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class MachineProcessDisplays {
    private MachineProcessDisplays() {}

    static List<ChemicalPlantRecipeWrapper> exposure() {
        return ExposureChamberRecipes.getRecipes().stream().map(recipe -> new ChemicalPlantRecipeWrapper(
                new ChemicalPlantRecipeView("", recipe.output().getHoverName().getString(),
                        List.of(Arrays.asList(recipe.particle().getItems()), Arrays.asList(recipe.ingredient().getItems())),
                        List.of(new ChemicalPlantRecipeView.Output(List.of(recipe.output().copy()), List.of())),
                        List.of(), List.of(), List.of(), 0, 0))).toList();
    }

    static List<ChemicalPlantRecipeWrapper> electrolysis() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        ElectrolyserFluidRecipes.recipes().forEach((fluid, recipe) -> recipes.add(new ChemicalPlantRecipeWrapper(
                new ChemicalPlantRecipeView("", "", List.of(), outputs(recipe.byproducts()),
                        List.of(new FluidStackHBM(fluid, recipe.amount())),
                        List.of(recipe.output1().copy(), recipe.output2().copy()), List.of(), recipe.duration(), 0))));
        for (var entry : ElectrolyserMetalRecipes.recipes()) {
            var recipe = entry.recipe();
            var outputs = new ArrayList<>(outputs(recipe.byproducts()));
            if (recipe.output1() != null) outputs.add(output(ItemScraps.create(recipe.output1())));
            if (recipe.output2() != null) outputs.add(output(ItemScraps.create(recipe.output2())));
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "",
                    List.of(entry.input().extractForNEI().stream()
                            .map(stack -> stack.copyWithCount(entry.input().getStackSize())).toList()),
                    outputs, List.of(), List.of(), List.of(), recipe.duration(), 0)));
        }
        return recipes;
    }

    private static List<ChemicalPlantRecipeView.Output> outputs(ItemStack[] stacks) {
        return stacks == null ? List.of() : Arrays.stream(stacks).filter(stack -> !stack.isEmpty())
                .map(MachineProcessDisplays::output).toList();
    }

    private static ChemicalPlantRecipeView.Output output(ItemStack stack) {
        return new ChemicalPlantRecipeView.Output(List.of(stack.copy()), List.of());
    }

    static List<ChemicalPlantRecipeWrapper> silex() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var recipe : SILEXRecipes.recipes()) {
            if (SILEXRecipes.findSolid(recipe.input()) != recipe) continue;
            recipes.add(silexRecipe(recipe, List.of(List.of(recipe.input().copyWithCount(1))),
                    new FluidStackHBM(Fluids.PEROXIDE.get(), recipe.produced())));
        }
        for (var fluid : SILEXRecipes.fluidTypes()) {
            var recipe = SILEXRecipes.findFluid(fluid);
            recipes.add(silexRecipe(recipe, List.of(), new FluidStackHBM(fluid, recipe.consumed())));
        }
        return recipes;
    }

    private static ChemicalPlantRecipeWrapper silexRecipe(SILEXRecipes.Recipe recipe, List<List<ItemStack>> inputs,
                                                         FluidStackHBM fluid) {
        var stacks = recipe.outputs().stream().map(out -> out.stack().copy()).toList();
        var details = recipe.outputs().stream()
                .map(out -> out.stack().getHoverName().copy().append(" · " + out.weight()))
                .map(Component.class::cast).toList();
        return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", recipe.wavelength().name(), inputs,
                List.of(new ChemicalPlantRecipeView.Output(stacks, details)), List.of(fluid), List.of(), List.of(), 0, 0));
    }

    static List<ChemicalPlantRecipeWrapper> pyroOven() {
        return PyroOvenRecipes.displayInputs().stream().map(entry -> {
            var recipe = entry.recipe();
            return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(recipe.id(), "",
                    entry.item().isEmpty() ? List.of() : List.of(List.of(entry.item())),
                    recipe.outputItem().isEmpty() ? List.of() : List.of(output(recipe.outputItem())),
                    recipe.inputFluid() == null ? List.of() : List.of(new FluidStackHBM(recipe.inputFluid(), recipe.inputAmount())),
                    recipe.outputFluid() == null ? List.of() : List.of(new FluidStackHBM(recipe.outputFluid(), recipe.outputAmount())),
                    List.of(), recipe.duration(), 0));
        }).toList();
    }

    static List<ChemicalPlantRecipeWrapper> fusionBreeder() {
        return FluidBreederRecipes.INSTANCE.displayRecipes().entrySet().stream().map(entry -> {
            var recipe = entry.getValue();
            return fluidProcess(new FluidStackHBM(entry.getKey(), recipe.inputAmount()),
                    new FluidStackHBM(recipe.outputType(), recipe.outputAmount()));
        }).toList();
    }

    static List<ChemicalPlantRecipeWrapper> condenser() {
        return List.of(fluidProcess(new FluidStackHBM(Fluids.SPENTSTEAM.get(), 1),
                new FluidStackHBM(Fluids.WATER.get(), 1)));
    }

    private static ChemicalPlantRecipeWrapper fluidProcess(FluidStackHBM input, FluidStackHBM output) {
        return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "", List.of(), List.of(),
                List.of(input), List.of(output), List.of(), 0, 0));
    }

    static List<ChemicalPlantRecipeWrapper> fusionBoiler() {
        return List.of(fluidProcess(new FluidStackHBM(Fluids.WATER.get(), 1),
                new FluidStackHBM(Fluids.SUPERHOTSTEAM.get(), 1)));
    }

    static List<ChemicalPlantRecipeWrapper> fusionMhdt() {
        int coolant = com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT.COOLANT_USE;
        return List.of(fluidProcess(new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), coolant),
                new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), coolant)));
    }

    static List<ChemicalPlantRecipeWrapper> oreSlopper() {
        var ore = new ItemStack(com.hbm.items.ModItems.BEDROCK_ORE_BASE.get());
        int water = com.hbm.tileentity.machine.TileEntityMachineOreSlopper.WATER_PER_ORE;
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "", List.of(List.of(ore)),
                List.of(), List.of(new FluidStackHBM(Fluids.WATER.get(), water)),
                List.of(new FluidStackHBM(Fluids.SLOP.get(), water)), List.of(), 0, 0)));
        var keys = new ArrayList<>(List.of("glowstone", "phosphorus", "quartz"));
        for (var type : com.hbm.items.special.ItemBedrockOreNew.BedrockOreType.values()) keys.add(type.suffix);
        for (String key : keys) {
            var stack = com.hbm.tileentity.machine.TileEntityMachineOreSlopper.outputFor(key);
            var product = new ChemicalPlantRecipeView.Output(List.of(stack),
                    List.of(Component.translatable("jei.hbm.ore_slopper.accumulated")));
            var sample = ore.copy();
            sample.getOrCreateTag().putDouble(key, 1D);
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(key, "",
                    List.of(List.of(sample)), List.of(product), List.of(new FluidStackHBM(Fluids.WATER.get(), water)),
                    List.of(new FluidStackHBM(Fluids.SLOP.get(), water)), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> rbmkBoiler() {
        return TileEntityRBMKFluidColumn.boilerProcesses().stream()
                .map(process -> new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("" ,
                        Component.translatable("jei.hbm.rbmk.minimum_heat", (int) process.minimumHeat()).getString(),
                        List.of(), List.of(), List.of(new FluidStackHBM(Fluids.WATER.get(), process.waterAmount())),
                        List.of(new FluidStackHBM(process.steam(), process.steamAmount())), List.of(), 0, 0)))
                .toList();
    }

    static List<ChemicalPlantRecipeWrapper> rbmkHeater() {
        return Arrays.stream(Fluids.getAllFluids()).filter(TileEntityRBMKFluidColumn::canHeat)
                .map(fluid -> {
                    var step = fluid.getTrait(FT_Heatable.class).getFirstStep();
                    return fluidProcess(new FluidStackHBM(fluid, step.amountReq),
                            new FluidStackHBM(step.typeProduced, step.amountProduced));
                }).toList();
    }

    static List<ChemicalPlantRecipeWrapper> rbmkCooler() {
        int coolant = TileEntityRBMKFluidColumn.COOLANT_PER_TICK;
        return List.of(fluidProcess(new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), coolant),
                new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), coolant)));
    }

    static List<ChemicalPlantRecipeWrapper> fuelPool() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var type : SpentFuelVariants.Pwr.values()) {
            var hot = new ItemStack(ModItems.PWR_FUEL_HOT.get());
            hot.getOrCreateTag().putInt("CustomModelData", type.ordinal());
            var cooled = FuelPoolRecipes.cool(hot);
            var result = new ChemicalPlantRecipeView.Output(List.of(cooled),
                    List.of(Component.translatable("jei.hbm.fuel_pool.water")));
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(type.name(), "",
                    List.of(List.of(hot)), List.of(result), List.of(), List.of(), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> excavator() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (int tier = 1; tier <= 4; tier++) {
            var fluid = BedrockOreFeature.drillingFluid(tier);
            var product = new ChemicalPlantRecipeView.Output(List.of(new ItemStack(ModItems.BEDROCK_ORE_BASE.get())),
                    List.of(Component.translatable("jei.hbm.excavator.composition")));
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(Integer.toString(tier),
                    Component.translatable("jei.hbm.excavator.drill_tier", tier).getString(),
                    List.of(List.of(new ItemStack(ModBlocks.ORE_BEDROCK.get()))), List.of(product),
                    fluid == null ? List.of() : List.of(fluid), List.of(), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> oilWell() {
        return List.of(oilExtraction(false, TileEntityMachineOilWell.production()));
    }

    static List<ChemicalPlantRecipeWrapper> pumpjack() {
        return List.of(oilExtraction(false, TileEntityMachinePumpjack.production()));
    }

    static List<ChemicalPlantRecipeWrapper> fracking() {
        return List.of(oilExtraction(false, TileEntityMachineFrackingTower.production(false)),
                oilExtraction(true, TileEntityMachineFrackingTower.production(true)));
    }

    private static ChemicalPlantRecipeWrapper oilExtraction(boolean bedrock, TileEntityOilDrillBase.Production production) {
        var deposit = new ItemStack(bedrock ? ModBlocks.ORE_BEDROCK_OIL.get() : ModBlocks.ORE_OIL.get());
        return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                "jei.hbm.oil.gas_range", production.gasMin(), production.gasMax()).getString(),
                List.of(List.of(deposit)), List.of(),
                production.solution() > 0 ? List.of(new FluidStackHBM(Fluids.FRACKSOL.get(), production.solution())) : List.of(),
                List.of(new FluidStackHBM(Fluids.OIL.get(), production.oil()), new FluidStackHBM(Fluids.GAS.get(), production.gasMin())),
                List.of(), 0, 0));
    }

    static List<ChemicalPlantRecipeWrapper> deuterium() {
        int water = TileEntityDeuteriumExtractor.MIN_WATER;
        return List.of(fluidProcess(new FluidStackHBM(Fluids.WATER.get(), water),
                new FluidStackHBM(Fluids.HEAVYWATER.get(), water / TileEntityDeuteriumExtractor.WATER_PER_UNIT)));
    }

    static List<ChemicalPlantRecipeWrapper> radGen() {
        List<ItemStack> fuels = new ArrayList<>(List.of(new ItemStack(ModItems.GEM_RAD.get()), new ItemStack(ModItems.SCRAP_NUCLEAR.get())));
        for (var family : List.of(ModItems.NUCLEAR_WASTE_SHORT, ModItems.NUCLEAR_WASTE_SHORT_TINY,
                ModItems.NUCLEAR_WASTE_LONG, ModItems.NUCLEAR_WASTE_LONG_TINY)) {
            for (int variant = 0; ; variant++) {
                var stack = ItemSilexMaterial.stack(family.get(), 1, variant);
                if (TileEntityMachineRadGen.fuel(stack) == null) break;
                fuels.add(stack);
            }
        }
        return fuels.stream().map(stack -> {
            var fuel = TileEntityMachineRadGen.fuel(stack);
            return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                    "jei.hbm.generator.production", fuel.power()).getString(), List.of(List.of(stack)),
                    fuel.result().isEmpty() ? List.of() : List.of(output(fuel.result())),
                    List.of(), List.of(), List.of(), fuel.duration(), 0));
        }).toList();
    }

    static List<ChemicalPlantRecipeWrapper> woodBurner() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            var stack = item.getDefaultInstance();
            if (stack.isEmpty()) continue;
            int ticks = TileEntityMachineWoodBurner.getFuelTime(stack);
            if (ticks <= 0) continue;
            var ash = ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), TileEntityMachineWoodBurner.getAshType(stack));
            var details = Component.translatable("jei.hbm.wood_burner.ash", ticks, TileEntityMachineWoodBurner.TICKS_PER_ASH);
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "", List.of(List.of(stack)),
                    List.of(new ChemicalPlantRecipeView.Output(List.of(ash), List.of(details))),
                    List.of(), List.of(), List.of(), ticks, 0)));
        }
        var oil = Fluids.WOODOIL.get();
        var trait = oil.getTrait(com.hbm.inventory.fluid.trait.FT_Flammable.class);
        if (trait != null) {
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                    "jei.hbm.generator.production", Math.min(Integer.MAX_VALUE, trait.getHeatEnergy() / 1000L)).getString(),
                    List.of(), List.of(), List.of(new FluidStackHBM(oil, 2)), List.of(), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> miningLaser() {
        var world = Minecraft.getInstance().level;
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var block : ForgeRegistries.BLOCKS.getValues()) {
            var state = block.defaultBlockState();
            if (state.isAir() || block instanceof LiquidBlock || block instanceof com.hbm.blocks.gas.BlockGasBase
                    || state.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) < 0) continue;
            var input = new ItemStack(block);
            if (input.isEmpty()) continue;
            for (var mode : TileEntityMachineMiningLaser.ProcessingMode.values()) {
                var outputs = mode.outputs(input, world).stream().filter(stack -> !stack.isEmpty()).toList();
                if (outputs.isEmpty()) continue;
                recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "",
                        List.of(List.of(input)), outputs.stream().map(MachineProcessDisplays::output).toList(),
                        List.of(), List.of(), List.of(mode.upgrade()), 0, 0)));
            }
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> waterPump(boolean steam) {
        List<FluidStackHBM> inputs = steam
                ? List.of(new FluidStackHBM(Fluids.STEAM.get(), TileEntityMachinePumpSteam.STEAM_PER_OPERATION))
                : List.of();
        var outputs = new ArrayList<FluidStackHBM>();
        outputs.add(new FluidStackHBM(Fluids.WATER.get(),
                steam ? TileEntityMachinePumpBase.steamSpeed : TileEntityMachinePumpBase.electricSpeed));
        if (steam) outputs.add(new FluidStackHBM(Fluids.SPENTSTEAM.get(), TileEntityMachinePumpSteam.EXHAUST_PER_OPERATION));
        return List.of(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                "jei.hbm.water_pump.ground", TileEntityMachinePumpBase.groundHeight).getString(),
                List.of(), List.of(), inputs, outputs, List.of(), 0, 0)));
    }

    static List<ChemicalPlantRecipeWrapper> harvesting() {
        return List.of(
                harvest(Items.WHEAT_SEEDS, Items.WHEAT), harvest(Items.CARROT, Items.CARROT),
                harvest(Items.POTATO, Items.POTATO), harvest(Items.BEETROOT_SEEDS, Items.BEETROOT),
                harvest(Items.NETHER_WART, Items.NETHER_WART), harvest(Items.COCOA_BEANS, Items.COCOA_BEANS),
                harvest(Items.SWEET_BERRIES, Items.SWEET_BERRIES), harvest(Items.GLOW_BERRIES, Items.GLOW_BERRIES),
                harvest(Items.SUGAR_CANE, Items.SUGAR_CANE), harvest(Items.CACTUS, Items.CACTUS),
                harvest(Items.BAMBOO, Items.BAMBOO), harvest(Items.KELP, Items.KELP),
                harvest(Blocks.MELON, Items.MELON_SLICE), harvest(Blocks.PUMPKIN, Blocks.PUMPKIN),
                harvest(Items.PITCHER_POD, Items.PITCHER_PLANT), harvest(Items.TORCHFLOWER_SEEDS, Items.TORCHFLOWER),
                harvest(ModBlocks.PLANT_TALL_WEED.get(), ModBlocks.PLANT_TALL_WEED.get()),
                harvest(ModBlocks.PLANT_TALL_CD4.get(), ModBlocks.PLANT_TALL_CD4.get(), ModItems.PLANT_ITEM_MUSTARDWILLOW.get()));
    }

    private static ChemicalPlantRecipeWrapper harvest(net.minecraft.world.level.ItemLike crop,
                                                       net.minecraft.world.level.ItemLike... produce) {
        var results = Arrays.stream(produce).map(item -> new ChemicalPlantRecipeView.Output(List.of(new ItemStack(item)),
                List.of(Component.translatable("jei.hbm.harvest.example")))).toList();
        return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "",
                List.of(List.of(new ItemStack(crop))), results, List.of(), List.of(), List.of(), 0, 0));
    }

    static List<ChemicalPlantRecipeWrapper> watz() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            if (!(item instanceof ItemWatzPellet pellet)) continue;
            var spent = pellet.getSpentStack();
            if (spent.isEmpty()) continue;
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "",
                    List.of(List.of(item.getDefaultInstance())), List.of(output(spent)), List.of(),
                    List.of(), List.of(), 0, 0)));
        }
        var coolant = Fluids.COOLANT.get();
        var heatable = coolant.getTrait(FT_Heatable.class);
        if (heatable != null) {
            var step = heatable.getFirstStep();
            if (step.typeProduced == Fluids.COOLANT_HOT.get() && step.amountReq > 0 && step.amountProduced > 0) {
                recipes.add(fluidProcess(new FluidStackHBM(coolant, step.amountReq),
                        new FluidStackHBM(step.typeProduced, step.amountProduced)));
            }
        }
        var mudSources = ForgeRegistries.ITEMS.getValues().stream()
                .filter(item -> item instanceof ItemWatzPellet pellet && pellet.getMudFactor() > 0)
                .map(item -> item.getDefaultInstance()).toList();
        if (!mudSources.isEmpty()) {
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                    "jei.hbm.watz.mud").getString(), List.of(mudSources), List.of(), List.of(),
                    List.of(new FluidStackHBM(Fluids.WATZ.get(), 1)), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> zirnox() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            if (!(item instanceof ItemZirnoxRod)) continue;
            var input = item.getDefaultInstance();
            var result = ItemZirnoxRod.getGameResult(input);
            if (!result.isEmpty()) recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "",
                    List.of(List.of(input)), List.of(output(result)), List.of(), List.of(), List.of(), 0, 0)));
        }
        recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                "jei.hbm.zirnox.steam").getString(), List.of(), List.of(),
                List.of(new FluidStackHBM(Fluids.WATER.get(), 1)),
                List.of(new FluidStackHBM(Fluids.SUPERHOTSTEAM.get(), 1)), List.of(), 0, 0)));
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> pwrFuel() {
        return Arrays.stream(PWRFuel.values()).map(fuel -> new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(
                fuel.name(), "", List.of(List.of(fuel.fresh())), List.of(output(fuel.hot())),
                List.of(), List.of(), List.of(), 0, 0))).toList();
    }

    static List<ChemicalPlantRecipeWrapper> steamEngine() {
        return coolingProcess(Fluids.STEAM.get()).stream().toList();
    }

    static List<ChemicalPlantRecipeWrapper> industrialTurbine() {
        return java.util.stream.Stream.of(Fluids.STEAM.get(), Fluids.HOTSTEAM.get(),
                Fluids.SUPERHOTSTEAM.get(), Fluids.ULTRAHOTSTEAM.get())
                .flatMap(fluid -> coolingProcess(fluid).stream()).toList();
    }

    static List<ChemicalPlantRecipeWrapper> steamTurbines() {
        return Arrays.stream(Fluids.getAllFluids()).flatMap(fluid -> coolingProcess(fluid).stream()).toList();
    }

    private static java.util.Optional<ChemicalPlantRecipeWrapper> coolingProcess(FluidTypeHBM fluid) {
        var trait = fluid.getTrait(FT_Coolable.class);
        if (trait == null || trait.getEfficiency(FT_Coolable.CoolingType.TURBINE) <= 0
                || trait.amountReq <= 0 || trait.amountProduced <= 0) return java.util.Optional.empty();
        return java.util.Optional.of(fluidProcess(new FluidStackHBM(fluid, trait.amountReq),
                new FluidStackHBM(trait.coolsTo, trait.amountProduced)));
    }

    static List<ChemicalPlantRecipeWrapper> gasTurbine() {
        return List.of(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                "jei.hbm.gas_turbine.steam").getString(), List.of(), List.of(),
                List.of(new FluidStackHBM(Fluids.WATER.get(), 1)),
                List.of(new FluidStackHBM(Fluids.HOTSTEAM.get(), TileEntityMachineTurbineGas.STEAM_PER_WATER)),
                List.of(), 0, 0)));
    }

    static List<ChemicalPlantRecipeWrapper> autosawWood() {
        var recipes = new ArrayList<>(ForgeRegistries.BLOCKS.getValues().stream()
                .filter(block -> ForgeRegistries.BLOCKS.getKey(block) != null
                        && ForgeRegistries.BLOCKS.getKey(block).getNamespace().equals("minecraft"))
                .filter(block -> com.hbm.tileentity.machine.TileEntityMachineAutosaw.canSaw(block.defaultBlockState()))
                .filter(block -> !block.defaultBlockState().is(net.minecraft.tags.BlockTags.LEAVES))
                .filter(block -> !new ItemStack(block).isEmpty())
                .map(block -> new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "",
                        List.of(List.of(new ItemStack(block))), List.of(output(new ItemStack(block))),
                        List.of(), List.of(), List.of(), 0, 0))).toList());
        recipes.add(leafDrops(Blocks.OAK_LEAVES, Items.OAK_SAPLING, Items.STICK, Items.APPLE));
        recipes.add(leafDrops(Blocks.DARK_OAK_LEAVES, Items.DARK_OAK_SAPLING, Items.STICK, Items.APPLE));
        recipes.add(leafDrops(Blocks.SPRUCE_LEAVES, Items.SPRUCE_SAPLING, Items.STICK));
        recipes.add(leafDrops(Blocks.BIRCH_LEAVES, Items.BIRCH_SAPLING, Items.STICK));
        recipes.add(leafDrops(Blocks.JUNGLE_LEAVES, Items.JUNGLE_SAPLING, Items.STICK));
        recipes.add(leafDrops(Blocks.ACACIA_LEAVES, Items.ACACIA_SAPLING, Items.STICK));
        recipes.add(leafDrops(Blocks.CHERRY_LEAVES, Items.CHERRY_SAPLING, Items.STICK));
        recipes.add(leafDrops(Blocks.MANGROVE_LEAVES, Items.STICK));
        recipes.add(leafDrops(Blocks.AZALEA_LEAVES, Items.AZALEA, Items.STICK));
        recipes.add(leafDrops(Blocks.FLOWERING_AZALEA_LEAVES, Items.FLOWERING_AZALEA, Items.STICK));
        return recipes;
    }

    private static ChemicalPlantRecipeWrapper leafDrops(net.minecraft.world.level.block.Block leaves,
                                                        net.minecraft.world.item.Item... items) {
        var outputs = Arrays.stream(items).map(item -> new ChemicalPlantRecipeView.Output(List.of(new ItemStack(item)),
                List.of(Component.translatable("jei.hbm.autosaw.leaves")))).toList();
        return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "",
                List.of(List.of(new ItemStack(leaves))), outputs, List.of(), List.of(), List.of(), 0, 0));
    }

    static List<ChemicalPlantRecipeWrapper> annihilator() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var milestone : AnnihilatorRecipes.MILESTONES) {
            var inputs = milestone.tag() == null ? List.of(new ItemStack(milestone.item()))
                    : Arrays.asList(Ingredient.of(milestone.tag()).getItems());
            if (inputs.isEmpty()) continue;
            var blueprint = new ChemicalPlantRecipeView.Output(List.of(ItemBlueprints.make(milestone.blueprint())),
                    List.of(Component.translatable("jei.hbm.annihilator.condition")));
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(milestone.blueprint(),
                    Component.translatable("jei.hbm.annihilator.threshold", milestone.threshold()).getString(),
                    List.of(inputs), List.of(blueprint), List.of(), List.of(), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> heatExchanger() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var fluid : Fluids.getAllFluids()) {
            var trait = fluid.getTrait(FT_Coolable.class);
            if (trait == null || trait.coolsTo == null || trait.amountReq <= 0 || trait.amountProduced <= 0
                    || trait.getEfficiency(FT_Coolable.CoolingType.HEATEXCHANGER) <= 0) continue;
            recipes.add(fluidProcess(new FluidStackHBM(fluid, trait.amountReq),
                    new FluidStackHBM(trait.coolsTo, trait.amountProduced)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> satelliteMining() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        addSatellitePool(recipes, ModItems.SAT_MINER.get().getDefaultInstance(), ItemPoolsSatellite.POOL_SAT_MINER);
        addSatellitePool(recipes, ModItems.SAT_LUNAR_MINER.get().getDefaultInstance(), ItemPoolsSatellite.POOL_SAT_LUNAR);
        return recipes;
    }

    private static void addSatellitePool(List<ChemicalPlantRecipeWrapper> recipes, ItemStack satellite, String poolId) {
        var pool = ItemPool.pools.get(poolId);
        if (pool == null) return;
        var entries = pool.displayEntries();
        int total = entries.stream().mapToInt(entry -> entry.weight).sum();
        for (var entry : entries) {
            var details = Component.translatable("jei.hbm.satellite.roll", entry.minCount, entry.maxCount, entry.weight, total);
            var result = new ChemicalPlantRecipeView.Output(List.of(entry.stack.copyWithCount(entry.minCount)), List.of(details));
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(poolId, "",
                    List.of(), List.of(result), List.of(), List.of(), List.of(satellite), 0, 0)));
        }
    }

    static List<ChemicalPlantRecipeWrapper> pwrCooling() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var fluid : Fluids.getAllFluids()) {
            var trait = fluid.getTrait(FT_Heatable.class);
            if (trait == null || trait.getEfficiency(FT_Heatable.HeatingType.PWR) <= 0) continue;
            var step = trait.getFirstStep();
            if (step.typeProduced == null || step.amountReq <= 0 || step.amountProduced <= 0 || step.heatReq <= 0) continue;
            recipes.add(fluidProcess(new FluidStackHBM(fluid, step.amountReq),
                    new FluidStackHBM(step.typeProduced, step.amountProduced)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> microwave() {
        var world = Minecraft.getInstance().level;
        if (world == null) return List.of();
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var recipe : world.getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMELTING)) {
            var result = recipe.getResultItem(world.registryAccess());
            if (result.isEmpty() || recipe.getIngredients().isEmpty()) continue;
            var inputs = Arrays.stream(recipe.getIngredients().get(0).getItems())
                    .filter(stack -> result.getItem().isEdible() || stack.getItem().isEdible()).toList();
            if (inputs.isEmpty()) continue;
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView(recipe.getId().toString(), "",
                    List.of(inputs), List.of(output(result)), List.of(), List.of(), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> turbofan() {
        return List.of(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                "jei.hbm.turbofan.blood").getString(), List.of(), List.of(), List.of(),
                List.of(new FluidStackHBM(Fluids.BLOOD.get(),
                        com.hbm.tileentity.machine.TileEntityMachineTurbofan.BLOOD_PER_ENTITY)), List.of(), 0, 0)));
    }

    static List<ChemicalPlantRecipeWrapper> reasimSteam() {
        int boilingPoint = (int) com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn.REASIM_BOILING_POINT;
        return List.of(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                "jei.hbm.reasim.boiling", boilingPoint).getString(), List.of(), List.of(),
                List.of(new FluidStackHBM(Fluids.WATER.get(), 1)),
                List.of(new FluidStackHBM(Fluids.SUPERHOTSTEAM.get(), 1)), List.of(), 0, 0)));
    }

    static List<ChemicalPlantRecipeWrapper> acceleratorCooling() {
        return List.of(fluidProcess(new FluidStackHBM(Fluids.PERFLUOROMETHYL_COLD.get(), 1),
                new FluidStackHBM(Fluids.PERFLUOROMETHYL.get(), 1)));
    }

    static List<ChemicalPlantRecipeWrapper> pedestal() {
        return PedestalRecipes.recipes.stream().map(recipe -> {
            var inputs = Arrays.stream(recipe.input).map(ingredient -> ingredient == null ? List.<ItemStack>of() : ingredient.extractForNEI().stream()
                    .filter(stack -> !stack.isEmpty())
                    .map(stack -> stack.copyWithCount(ingredient.getStackSize())).toList()).toList();
            var condition = recipe.extra == PedestalRecipes.PedestalExtraCondition.NONE ? List.<Component>of()
                    : List.<Component>of(Component.translatable("jei.hbm.pedestal."
                            + recipe.extra.name().toLowerCase(java.util.Locale.ROOT)));
            return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "", inputs,
                    List.of(new ChemicalPlantRecipeView.Output(List.of(recipe.output.copy()), condition)),
                    List.of(), List.of(), List.of(), 0, 0));
        }).toList();
    }

    static List<ChemicalPlantRecipeWrapper> brickFurnaceAsh() {
        List<ChemicalPlantRecipeWrapper> recipes = new ArrayList<>();
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            var fuel = item.getDefaultInstance();
            if (fuel.isEmpty()) continue;
            int burnTime = net.minecraftforge.common.ForgeHooks.getBurnTime(fuel, net.minecraft.world.item.crafting.RecipeType.SMELTING);
            if (burnTime <= 0) continue;
            var ash = ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), TileEntityFurnaceBrick.getAshType(fuel));
            var details = Component.translatable("jei.hbm.wood_burner.ash", burnTime, TileEntityFurnaceBrick.ASH_THRESHOLD);
            var result = new ChemicalPlantRecipeView.Output(List.of(ash), List.of(details));
            recipes.add(new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", "", List.of(List.of(fuel)),
                    List.of(result), List.of(), List.of(), List.of(), 0, 0)));
        }
        return recipes;
    }

    static List<ChemicalPlantRecipeWrapper> ashpit() {
        return List.of(ashpitProcess(EnumAshType.WOOD, TileEntityAshpit.thresholdWood),
                ashpitProcess(EnumAshType.COAL, TileEntityAshpit.thresholdCoal),
                ashpitProcess(EnumAshType.MISC, TileEntityAshpit.thresholdMisc),
                ashpitProcess(EnumAshType.FLY, TileEntityAshpit.thresholdFly),
                ashpitProcess(EnumAshType.SOOT, TileEntityAshpit.thresholdSoot));
    }

    private static ChemicalPlantRecipeWrapper ashpitProcess(EnumAshType ash, int threshold) {
        var result = ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), ash);
        return new ChemicalPlantRecipeWrapper(new ChemicalPlantRecipeView("", Component.translatable(
                "jei.hbm.ashpit.threshold", threshold).getString(), List.of(), List.of(output(result)),
                List.of(), List.of(), List.of(), 0, 0));
    }
}
