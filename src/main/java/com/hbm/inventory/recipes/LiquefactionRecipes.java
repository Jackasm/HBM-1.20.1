package com.hbm.inventory.recipes;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import static com.hbm.util.ResLocation.ResLocation;
import com.hbm.items.ModItems;
import com.hbm.items.fluid.ItemDisperserGland;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import java.util.ArrayList;
import java.util.List;

/**
 * Рецепты сжижителя HBM 1.7.10. Недостающие специальные блоки и
 * предметы не подменяются другими: они добавляются при переносе зависимостей.
 */
public final class LiquefactionRecipes {
    public record Output(FluidTypeHBM type, int fill) {}
    private record Entry(net.minecraft.world.item.Item item, Output output) {}
    private record Tagged(TagKey<Item> ingredient, Output output) {}
    private static final List<Entry> ITEMS = new ArrayList<>();
    private static final List<Tagged> TAGS = new ArrayList<>();

    private LiquefactionRecipes() {}

    public static void register() {
        ITEMS.clear();
        TAGS.clear();

        // Нефтепереработка: один предмет за цикл.
        item(Items.COAL, Fluids.COALOIL.get(), 250);
        tag(ItemTags.create(ResLocation("forge", "dusts/coal")), Fluids.COALOIL.get(), 250);
        tag(ItemTags.create(ResLocation("forge", "gems/coal")), Fluids.COALOIL.get(), 250);
        item(ModItems.POWDER_COAL.get(), Fluids.COALOIL.get(), 250);
        item(ModItems.LIGNITE.get(), Fluids.COALOIL.get(), 150);
        item(ModItems.POWDER_LIGNITE.get(), Fluids.COALOIL.get(), 150);
        tag(ItemTags.create(ResLocation("forge", "gems/lignite")), Fluids.COALOIL.get(), 150);
        tag(ItemTags.create(ResLocation("forge", "dusts/lignite")), Fluids.COALOIL.get(), 150);
        item(ModItems.OIL_TAR_CRUDE.get(), Fluids.BITUMEN.get(), 75);
        item(ModItems.OIL_TAR_CRACK.get(), Fluids.BITUMEN.get(), 100);
        item(ModItems.OIL_TAR_COAL.get(), Fluids.BITUMEN.get(), 50);
        tag(ItemTags.create(ResLocation("forge", "tar/oil")), Fluids.BITUMEN.get(), 75);
        tag(ItemTags.create(ResLocation("forge", "tar/crack")), Fluids.BITUMEN.get(), 100);
        tag(ItemTags.create(ResLocation("forge", "tar/coal")), Fluids.BITUMEN.get(), 50);
        tag(ItemTags.LOGS, Fluids.MUG.get(), 100);
        item(ModItems.POWDER_SODIUM.get(), Fluids.SODIUM.get(), 100);
        item(ModItems.INGOT_LEAD.get(), Fluids.LEAD.get(), 100);
        item(ModItems.POWDER_LEAD.get(), Fluids.LEAD.get(), 100);
        item(ModItems.BLOCK_LEAD.get(), Fluids.LEAD.get(), 900);
        tag(ItemTags.create(ResLocation("forge", "dusts/sodium")), Fluids.SODIUM.get(), 100);
        tag(ItemTags.create(ResLocation("forge", "ingots/lead")), Fluids.LEAD.get(), 100);
        tag(ItemTags.create(ResLocation("forge", "dusts/lead")), Fluids.LEAD.get(), 100);
        tag(ItemTags.create(ResLocation("forge", "storage_blocks/lead")), Fluids.LEAD.get(), 900);

        item(Blocks.NETHERRACK.asItem(), Fluids.LAVA.get(), 250);
        item(Blocks.COBBLESTONE.asItem(), Fluids.LAVA.get(), 250);
        item(Blocks.STONE.asItem(), Fluids.LAVA.get(), 250);
        item(Blocks.OBSIDIAN.asItem(), Fluids.LAVA.get(), 500);
        item(Items.SNOWBALL, Fluids.WATER.get(), 125);
        item(Blocks.SNOW_BLOCK.asItem(), Fluids.WATER.get(), 500);
        item(Blocks.ICE.asItem(), Fluids.WATER.get(), 1000);
        item(Blocks.PACKED_ICE.asItem(), Fluids.WATER.get(), 1000);
        item(Items.ENDER_PEARL, Fluids.ENDERJUICE.get(), 100);

        item(ModItems.ORE_OIL_SAND.get(), Fluids.BITUMEN.get(), 100);
        item(ModItems.PLANT_FLOWER_WEED.get(), Fluids.ETHANOL.get(), 100);
        item(ModItems.PLANT_FLOWER_CD0.get(), Fluids.ETHANOL.get(), 50);
        item(Items.SUGAR, Fluids.ETHANOL.get(), 100);
        item(Items.MELON_SLICE, Fluids.ETHANOL.get(), 100);
        item(ModItems.BIOMASS.get(), Fluids.BIOGAS.get(), 125);
        item(Items.COD, Fluids.FISHOIL.get(), 100);
        item(Items.SALMON, Fluids.FISHOIL.get(), 100);
        item(Items.TROPICAL_FISH, Fluids.FISHOIL.get(), 100);
        item(Items.PUFFERFISH, Fluids.FISHOIL.get(), 100);
        item(Blocks.SUNFLOWER.asItem(), Fluids.SUNFLOWEROIL.get(), 100);

        item(Items.WHEAT_SEEDS, Fluids.SEEDSLURRY.get(), 50);
        item(Blocks.GRASS.asItem(), Fluids.SEEDSLURRY.get(), 100);
        item(Blocks.FERN.asItem(), Fluids.SEEDSLURRY.get(), 100);
        item(Blocks.VINE.asItem(), Fluids.SEEDSLURRY.get(), 100);
    }

    private static void item(net.minecraft.world.item.Item item, FluidTypeHBM fluid, int amount) {
        ITEMS.add(new Entry(item, new Output(fluid, amount)));
    }

    private static void tag(TagKey<Item> ingredient, FluidTypeHBM fluid, int amount) {
        TAGS.add(new Tagged(ingredient, new Output(fluid, amount)));
    }

    public record DisplayRecipe(List<ItemStack> inputs, Output output) {}

    /** Каталог JEI использует те же результаты, что и машина. */
    public static List<DisplayRecipe> getDisplayRecipes() {
        List<DisplayRecipe> result = new ArrayList<>();
        java.util.Set<net.minecraft.world.item.Item> seen = new java.util.HashSet<>();
        for (Entry entry : ITEMS) {
            if (seen.add(entry.item())) result.add(new DisplayRecipe(List.of(new ItemStack(entry.item())), entry.output()));
        }
        for (Tagged entry : TAGS) {
            for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(entry.ingredient())) {
                ItemStack stack = new ItemStack(holder.value());
                if (seen.add(stack.getItem())) result.add(new DisplayRecipe(List.of(stack), getOutput(stack)));
            }
        }
        ItemStack gland = ItemDisperserGland.createEmpty();
        seen.add(gland.getItem());
        result.add(new DisplayRecipe(List.of(gland), getOutput(gland)));
        for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
            if (seen.contains(item)) continue;
            ItemStack stack = new ItemStack(item);
            if (stack.getFoodProperties(null) == null) continue;
            Output output = getOutput(stack);
            if (output != null && output.fill() > 0) result.add(new DisplayRecipe(List.of(stack), output));
        }
        return List.copyOf(result);
    }

    public static Output getOutput(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        // В 1.20.1 пустая и заполненная железы используют один предмет.
        if (stack.is(ModItems.GLYPHID_GLAND.get())) {
            return ItemDisperserGland.isEmpty(stack) ? new Output(Fluids.BIOGAS.get(), 2000) : null;
        }
        // В оригинале точное совпадение имеет приоритет перед словарём.
        for (Entry entry : ITEMS) if (stack.is(entry.item())) return entry.output();
        for (Tagged entry : TAGS) if (stack.is(entry.ingredient())) return entry.output();

        // Оригинальный запасной рецепт: пищевая ценность * насыщение * 20.
        FoodProperties food = stack.getFoodProperties(null);
        if (food != null) {
            int volume = (int) (food.getNutrition() * food.getSaturationModifier() * 20);
            return new Output(Fluids.SALIENT.get(), volume);
        }
        return null;
    }
}
