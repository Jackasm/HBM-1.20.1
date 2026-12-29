package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockResourceStone.EnumStoneType;
import com.hbm.blocks.machine.MachineCrucible;
import com.hbm.integration.jei.MaterialIngredient;
import com.hbm.integration.jei.crucible.CrucibleRecipeHandler;
import com.hbm.inventory.container.ContainerCrucible;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockResourceStone;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import com.hbm.items.machine.ItemMold;
import com.hbm.tileentity.machine.TileEntityCrucible;
import com.hbm.tileentity.network.TileEntityFoundryBasin;
import com.hbm.tileentity.network.TileEntityFoundryCastingBase;
import com.hbm.tileentity.network.TileEntityFoundryMold;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static com.hbm.inventory.material.MaterialShapes.*;

public class CrucibleRecipesTestRunner extends TestRunner {
    public CrucibleRecipesTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        ItemStack ironOre = new ItemStack(Items.IRON_ORE);
        ItemStack rawIron = new ItemStack(Items.RAW_IRON);
        ItemStack rawIronBlock = new ItemStack(Items.RAW_IRON_BLOCK);
        ItemStack rawLead = new ItemStack(ModItems.RAW_LEAD.get());
        ItemStack rawAustralium = new ItemStack(ModItems.RAW_AUSTRALIUM.get());
        ItemStack ironFragment = ItemBedrockOreNew.extract(BedrockOreType.LIGHT_METAL.primary1, 1.0);
        ItemStack coalPowder = new ItemStack(ModItems.POWDER_COAL.get());
        var coalCarbon = List.of(new MaterialStack(Mats.MAT_CARBON, INGOT.q(1, 2)));
        ItemStack limestone = ItemBlockResourceStone.withType(EnumStoneType.LIMESTONE);
        ItemStack limestonePowder = new ItemStack(ModItems.POWDER_LIMESTONE.get());
        var powderFlux = List.of(new MaterialStack(Mats.MAT_FLUX, DUST.q(10) / 4));
        ItemStack hematite = ItemBlockResourceStone.withType(EnumStoneType.HEMATITE);
        ItemStack malachite = ItemBlockResourceStone.withType(EnumStoneType.MALACHITE);

        List<MaterialStack> oreOutputs = List.of(new MaterialStack(Mats.MAT_IRON, INGOT.q(2)),
                new MaterialStack(Mats.MAT_TITANIUM, NUGGET.q(3)), new MaterialStack(Mats.MAT_STONE, QUART.q(1)));
        checkSmelting("iron_ore", ironOre, oreOutputs);
        checkSmelting("raw_iron", rawIron, List.of(new MaterialStack(Mats.MAT_IRON, INGOT.q(1))));
        checkSmelting("raw_iron_block", rawIronBlock, List.of(new MaterialStack(Mats.MAT_IRON, BLOCK.q(1))));
        checkSmelting("raw_lead", rawLead, List.of(new MaterialStack(Mats.MAT_LEAD, INGOT.q(1))));
        checkSmelting("raw_australium", rawAustralium, List.of(new MaterialStack(Mats.MAT_AUSTRALIUM, NUGGET.q(1))));
        check("australium_casting", ItemMold.MoldType.NUGGET.getOutput(Mats.MAT_AUSTRALIUM).is(ModItems.NUGGET_AUSTRALIUM.get()));
        check("desh_composite_plates_cannot_be_cast",
                ItemMold.MoldType.PLATE.getOutput(Mats.MAT_DESH) == null
                        && ItemMold.MoldType.PLATES.getOutput(Mats.MAT_DESH) == null);
        check("desh_cast_plate_molds_still_work",
                ItemMold.MoldType.PLATE_CAST.getOutput(Mats.MAT_DESH).is(ModItems.PLATE_CAST_DESH.get())
                        && ItemMold.MoldType.PLATES_CAST.getOutput(Mats.MAT_DESH).is(ModItems.PLATE_CAST_DESH.get()));
        checkSmelting("coal", new ItemStack(Items.COAL), coalCarbon);
        checkSmelting("coal_powder", coalPowder, coalCarbon);
        checkSmelting("limestone", limestone, List.of(new MaterialStack(Mats.MAT_FLUX, DUST.q(10))));
        checkSmelting("limestone_powder", limestonePowder, powderFlux);
        checkSmelting("hematite", hematite, List.of(new MaterialStack(Mats.MAT_HEMATITE, INGOT.q(1))));
        checkSmelting("malachite", malachite, List.of(new MaterialStack(Mats.MAT_MALACHITE, INGOT.q(6))));

        ItemStack taggedAsh = com.hbm.items.ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(),
                com.hbm.util.HBMEnums.EnumAshType.WOOD);
        var carbon = List.of(new MaterialStack(Mats.MAT_CARBON, NUGGET.q(1)));
        checkSmelting("wood_ash", taggedAsh, carbon);
        check("wood_ash_canonical_nbt", taggedAsh.hasTag() && taggedAsh.getTag().contains("CustomModelData")
                && taggedAsh.getTag().getInt("CustomModelData") == 0);
        checkSmelting("coal_ash", com.hbm.items.ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(),
                com.hbm.util.HBMEnums.EnumAshType.COAL), List.of(new MaterialStack(Mats.MAT_CARBON, NUGGET.q(2))));
        checkSmelting("misc_ash", com.hbm.items.ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(),
                com.hbm.util.HBMEnums.EnumAshType.MISC), carbon);

        var steel = CrucibleRecipes.byName("crucible.steel");
        check("steel_frequency_and_flux", steel.frequency == 20 && steel.input.length == 3
                && steel.input[2].material == Mats.MAT_FLUX && steel.input[2].amount == NUGGET.q(1));

        List<Card> cards = CrucibleRecipeHandler.getRecipes().stream().map(recipe -> {
            Card card = new Card();
            recipe.setRecipe(card.layout(), null);
            return card;
        }).toList();
        checkJei("iron_ore", cards, ironOre, oreOutputs);
        checkJei("raw_iron", cards, rawIron, Mats.getSmeltingMaterialsFromItem(rawIron));
        checkJei("raw_iron_block", cards, rawIronBlock, Mats.getSmeltingMaterialsFromItem(rawIronBlock));
        checkJei("raw_lead", cards, rawLead, Mats.getSmeltingMaterialsFromItem(rawLead));
        checkJei("raw_australium", cards, rawAustralium, Mats.getSmeltingMaterialsFromItem(rawAustralium));
        checkJei("iron_fragment", cards, ironFragment, List.of(new MaterialStack(Mats.MAT_IRON, FRAGMENT.q(1))));
        checkJei("coal_powder", cards, coalPowder, coalCarbon);
        checkJei("limestone_powder", cards, limestonePowder, powderFlux);
        checkJei("hematite", cards, hematite, Mats.getSmeltingMaterialsFromItem(hematite));
        checkJei("malachite", cards, malachite, Mats.getSmeltingMaterialsFromItem(malachite));
        check("jei_all_alloys", cards.stream().filter(card -> !card.inputMaterials.isEmpty()).count() == CrucibleRecipes.recipes.size());
        check("jei_bscco_copper", cards.stream().anyMatch(card -> card.inputMaterials.size() == 4
                && card.inputMaterials.stream().anyMatch(material -> material.getMaterial() == Mats.MAT_COPPER)
                && card.outputs.stream().anyMatch(material -> material.getMaterial() == Mats.MAT_BSCCO)));
        checkRecipeSelection(steel);
        checkOutletPour();
        BlockPos castingPos = new BlockPos(4, 290, 0);
        var mold = new TileEntityFoundryMold(castingPos, ModBlocks.FOUNDRY_MOLD.get().defaultBlockState());
        var basin = new TileEntityFoundryBasin(castingPos, ModBlocks.FOUNDRY_BASIN.get().defaultBlockState());
        checkCooling("mold", mold, new ItemStack(ModItems.MOLD_INGOT.get()));
        checkCooling("basin", basin, new ItemStack(ModItems.MOLD_INGOTS.get()));
        metric("jei_cards", cards.size());
        finish(checks.stream().allMatch(result -> result.pass));
        return true;
    }

    private void checkOutletPour() {
        BlockPos core = new BlockPos(10, 290, 0);
        clearArea(core, 4, 5, 4);
        var block = (MachineCrucible) ModBlocks.MACHINE_CRUCIBLE.get();
        placeCore(core, block.getCoreState(Direction.NORTH));
        level.setBlock(core.above(), block.getDummyState(Direction.DOWN), 3);
        var tile = (TileEntityCrucible) level.getBlockEntity(core);
        BlockPos outletPos = core.above(3);
        var outletState = ModBlocks.FOUNDRY_OUTLET.get().defaultBlockState()
                .setValue(com.hbm.blocks.network.FoundryOutlet.FACING, Direction.EAST);
        level.setBlock(outletPos, outletState, 3);
        var outlet = (com.hbm.tileentity.network.TileEntityFoundryOutlet) level.getBlockEntity(outletPos);
        var silicon = new MaterialStack(Mats.MAT_SILICON, INGOT.q(1));
        check("crucible_outlet_accepts_upper_dummy", outlet.canAcceptPartialFlow(level, outletPos, Direction.WEST, silicon));
        var left = outlet.flow(level, outletPos, Direction.WEST, silicon);
        check("crucible_outlet_delivers_silicon", left == null && tile.wasteStack.stream()
                .anyMatch(stack -> stack.material == Mats.MAT_SILICON && stack.amount == silicon.amount));
    }

    private void checkCooling(String name, TileEntityFoundryCastingBase cast, ItemStack mold) {
        cast.inventory.setStackInSlot(0, mold);
        cast.type = Mats.MAT_IRON;
        cast.amount = cast.getCapacity();
        check(name + "_starts_at_ten_seconds", cast.getCoolingSeconds() == 10);

        for (int i = 0; i < 20; i++) {
            TileEntityFoundryCastingBase.serverTick(level, cast.getBlockPos(), cast.getBlockState(), cast);
        }
        check(name + "_countdown_and_save", cast.getCoolingSeconds() == 9
                && cast.getUpdateTag().getInt("cooloff") == 180 && cast.getCoolingSeconds() == 9);
        cast.load(cast.saveWithoutMetadata());
        check(name + "_countdown_restored", cast.getCoolingSeconds() == 9);
    }

    private void checkRecipeSelection(CrucibleRecipes.CrucibleRecipe steel) {
        BlockPos pos = new BlockPos(0, 290, 0);
        clearArea(pos, 1, 1, 1);
        var block = (MachineCrucible) ModBlocks.MACHINE_CRUCIBLE.get();
        var state = block.getCoreState(Direction.NORTH);
        placeCore(pos, state);
        var tile = (TileEntityCrucible) level.getBlockEntity(pos);
        var player = FakePlayerFactory.getMinecraft(level);
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        var menu = new ContainerCrucible(1, player.getInventory(), tile);
        int steelButton = CrucibleRecipes.recipes.indexOf(steel) + 1;
        var woodAsh = com.hbm.items.ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(),
                com.hbm.util.HBMEnums.EnumAshType.WOOD);
        check("crucible_wood_ash_slot", menu.slots.get(0).mayPlace(woodAsh)
                && tile.getItemHandler().isItemValid(0, woodAsh));
        check("crucible_nine_input_slots", menu.slots.size() == 45 && tile.getItemHandler().getSlots() == 9);
        check("crucible_menu_selects_recipe", menu.clickMenuButton(player, steelButton) && tile.getLoadedRecipe() == steel);
        check("crucible_invalid_button_ignored", !menu.clickMenuButton(player, CrucibleRecipes.recipes.size() + 1)
                && tile.getLoadedRecipe() == steel);
        menu.setData(0, steelButton);
        check("crucible_menu_displays_synced_recipe", menu.getSelectedRecipe() == steel);

        var restored = new TileEntityCrucible(pos, state);
        restored.load(tile.saveWithoutMetadata());
        check("crucible_selection_survives_reload", restored.getLoadedRecipe() == steel);
        check("crucible_menu_clears_recipe", menu.clickMenuButton(player, 0) && tile.getLoadedRecipe() == null);

        var hematite = CrucibleRecipes.byName("crucible.hematite");
        menu.clickMenuButton(player, CrucibleRecipes.recipes.indexOf(hematite) + 1);
        tile.recipeStack.add(new MaterialStack(Mats.MAT_HEMATITE, INGOT.q(4)));
        tile.recipeStack.add(new MaterialStack(Mats.MAT_FLUX, NUGGET.q(4)));

        var worldData = level.getServer().getWorldData().overworldData();
        long gameTime = worldData.getGameTime();
        try {
            worldData.setGameTime(gameTime - gameTime % hematite.frequency);
            tile.tick();
            check("hematite_consumed_once_per_batch",
                    tile.recipeStack.stream().anyMatch(stack -> stack.material == Mats.MAT_HEMATITE && stack.amount == INGOT.q(2))
                            && tile.recipeStack.stream().anyMatch(stack -> stack.material == Mats.MAT_FLUX && stack.amount == NUGGET.q(2)));
            tile.tick();
            check("four_hematite_yield_two_iron",
                    tile.recipeStack.stream().anyMatch(stack -> stack.material == Mats.MAT_IRON && stack.amount == INGOT.q(2))
                            && tile.recipeStack.stream().noneMatch(stack -> stack.material == Mats.MAT_HEMATITE || stack.material == Mats.MAT_FLUX));
        } finally {
            worldData.setGameTime(gameTime);
        }
    }

    private void checkSmelting(String name, ItemStack item, List<MaterialStack> expected) {
        List<MaterialIngredient> contents = Mats.getSmeltingMaterialsFromItem(item).stream()
                .map(stack -> new MaterialIngredient(stack.material, stack.amount)).toList();
        check(name, sameContents(contents, expected));
    }

    private void checkJei(String name, List<Card> cards, ItemStack input, List<MaterialStack> outputs) {
        check("jei_" + name, cards.stream().anyMatch(card -> sameContents(card.outputs, outputs)
                && card.inputItems.stream().anyMatch(item -> ItemStack.isSameItemSameTags(item, input))));
    }

    private static boolean sameContents(List<MaterialIngredient> actual, List<MaterialStack> expected) {
        return actual.size() == expected.size() && expected.stream().allMatch(stack -> actual.stream()
                .anyMatch(material -> material.getMaterial() == stack.material && material.getAmount() == stack.amount));
    }

    private static class Card {
        private final List<ItemStack> inputItems = new ArrayList<>();
        private final List<MaterialIngredient> inputMaterials = new ArrayList<>();
        private final List<MaterialIngredient> outputs = new ArrayList<>();

        private IRecipeLayoutBuilder layout() {
            return (IRecipeLayoutBuilder) Proxy.newProxyInstance(IRecipeLayoutBuilder.class.getClassLoader(),
                    new Class<?>[] {IRecipeLayoutBuilder.class}, (proxy, method, args) -> slot((RecipeIngredientRole) args[0]));
        }

        private IRecipeSlotBuilder slot(RecipeIngredientRole role) {
            return (IRecipeSlotBuilder) Proxy.newProxyInstance(IRecipeSlotBuilder.class.getClassLoader(),
                    new Class<?>[] {IRecipeSlotBuilder.class}, (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "addItemStacks" -> {
                                for (Object item : (List<?>) args[0]) inputItems.add((ItemStack) item);
                            }
                            case "addIngredient" -> (role == RecipeIngredientRole.INPUT ? inputMaterials : outputs)
                                    .add((MaterialIngredient) args[1]);
                            default -> throw new UnsupportedOperationException(method.getName());
                        }
                        return proxy;
                    });
        }
    }
}

