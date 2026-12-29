package com.hbm.inventory.recipes;

import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreOutput;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Металлический режим электролизёра: кристалл (или залежь) разлагается на два
 * расплава и твёрдые побочные. В отличие от жидкостного режима, рецепт выбирается
 * по предмету в слоте кристалла.
 */
public final class ElectrolyserMetalRecipes {

    public record ElectrolysisMetalRecipe(MaterialStack output1, MaterialStack output2,
                                          int duration, ItemStack[] byproducts) {
    }

    public record Entry(AStack input, ElectrolysisMetalRecipe recipe) {
    }

    private static final List<Entry> RECIPES = new ArrayList<>();

    private ElectrolyserMetalRecipes() {
    }

    public static List<Entry> recipes() {
        return RECIPES;
    }

    public static ElectrolysisMetalRecipe getRecipe(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        for (Entry entry : RECIPES) {
            if (entry.input().matchesRecipe(stack, false)) return entry.recipe();
        }
        return null;
    }

    public static void registerDefaults() {
        RECIPES.clear();

        add(ModItems.CRYSTAL_IRON.get(), new MaterialStack(Mats.MAT_IRON, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_TITANIUM, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_GOLD.get(), new MaterialStack(Mats.MAT_GOLD, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_LEAD, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3),
                new ItemStack(ModItems.INGOT_MERCURY.get(), 2));
        add(ModItems.CRYSTAL_URANIUM.get(), new MaterialStack(Mats.MAT_URANIUM, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_RADIUM, MaterialShapes.NUGGET.q(4)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_THORIUM.get(), new MaterialStack(Mats.MAT_THORIUM, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_URANIUM, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_PLUTONIUM.get(), new MaterialStack(Mats.MAT_PLUTONIUM, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_POLONIUM, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_TITANIUM.get(), new MaterialStack(Mats.MAT_TITANIUM, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_IRON, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_COPPER.get(), new MaterialStack(Mats.MAT_COPPER, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_LEAD, MaterialShapes.NUGGET.q(4)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3),
                new ItemStack(ModItems.SULFUR.get(), 2));
        add(ModItems.CRYSTAL_TUNGSTEN.get(), new MaterialStack(Mats.MAT_TUNGSTEN, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_IRON, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_ALUMINIUM.get(), new MaterialStack(Mats.MAT_ALUMINIUM, MaterialShapes.INGOT.q(2)),
                new MaterialStack(Mats.MAT_IRON, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.CHUNK_ORE_CRYOLITE.get(), 4),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_BERYLLIUM.get(), new MaterialStack(Mats.MAT_BERYLLIUM, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_LEAD, MaterialShapes.NUGGET.q(4)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3),
                new ItemStack(ModItems.POWDER_QUARTZ.get(), 2));
        add(ModItems.CRYSTAL_LEAD.get(), new MaterialStack(Mats.MAT_LEAD, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_GOLD, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_SCHRARANIUM.get(), new MaterialStack(Mats.MAT_SCHRABIDIUM, MaterialShapes.NUGGET.q(5)),
                new MaterialStack(Mats.MAT_URANIUM, MaterialShapes.NUGGET.q(2)),
                new ItemStack(ModItems.NUGGET_NEPTUNIUM.get(), 2));
        add(ModItems.CRYSTAL_SCHRABIDIUM.get(), new MaterialStack(Mats.MAT_SCHRABIDIUM, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_PLUTONIUM, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));
        add(ModItems.CRYSTAL_RARE.get(), new MaterialStack(Mats.MAT_ZIRCONIUM, MaterialShapes.NUGGET.q(6)),
                new MaterialStack(Mats.MAT_BORON, MaterialShapes.NUGGET.q(2)),
                new ItemStack(ModItems.POWDER_DESH_MIX.get(), 3));
        add(ModItems.CRYSTAL_TRIXITE.get(), new MaterialStack(Mats.MAT_PLUTONIUM, MaterialShapes.INGOT.q(3)),
                new MaterialStack(Mats.MAT_COBALT, MaterialShapes.INGOT.q(4)),
                new ItemStack(ModItems.POWDER_NIOBIUM.get(), 4),
                new ItemStack(ModItems.POWDER_NITAN_MIX.get(), 2));
        add(ModItems.CRYSTAL_LITHIUM.get(), new MaterialStack(Mats.MAT_LITHIUM, MaterialShapes.INGOT.q(6)),
                new MaterialStack(Mats.MAT_BORON, MaterialShapes.INGOT.q(2)),
                new ItemStack(ModItems.POWDER_QUARTZ.get(), 2),
                new ItemStack(ModItems.FLUORITE.get(), 2));
        add(ModItems.CRYSTAL_STARMETAL.get(), new MaterialStack(Mats.MAT_DURA, MaterialShapes.INGOT.q(4)),
                new MaterialStack(Mats.MAT_COBALT, MaterialShapes.INGOT.q(4)),
                new ItemStack(ModItems.POWDER_ASTATINE.get(), 3),
                new ItemStack(ModItems.INGOT_MERCURY.get(), 8));
        add(ModItems.CRYSTAL_COBALT.get(), new MaterialStack(Mats.MAT_COBALT, MaterialShapes.INGOT.q(3)),
                new MaterialStack(Mats.MAT_IRON, MaterialShapes.INGOT.q(4)),
                new ItemStack(ModItems.POWDER_COPPER.get(), 4),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 3));

        OreClusterRecipes.forEachAlias((crystal, cluster) -> {
            var recipe = getRecipe(new ItemStack(crystal));
            if (recipe != null) RECIPES.add(new Entry(new ComparableStack(cluster), recipe));
        });

        for (BedrockOreType type : BedrockOreType.values()) {
            RECIPES.add(new Entry(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_FIRST, type)),
                    bedrockProduct(type, 8, 4)));
            RECIPES.add(new Entry(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_SECOND, type)),
                    bedrockProduct(type, 4, 8)));
            RECIPES.add(new Entry(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)),
                    bedrockProduct(type, 2, 2)));
        }
    }

    private static void add(net.minecraft.world.item.Item input, MaterialStack output1,
                            MaterialStack output2, ItemStack... byproducts) {
        RECIPES.add(new Entry(new ComparableStack(input), new ElectrolysisMetalRecipe(
                output1, output2, 20, byproducts == null ? new ItemStack[0] : byproducts)));
    }

    /**
     * Залежь даёт два расплава, если материал сметаемый; иначе — твёрдые фрагменты.
     * Если расплавов не набралось, оригинал подставлял шлак.
     */
    private static ElectrolysisMetalRecipe bedrockProduct(BedrockOreType type, int first, int second) {
        List<MaterialStack> molten = new ArrayList<>();
        List<ItemStack> solid = new ArrayList<>();

        addBedrockProduct(type.primary1, first, molten, solid);
        addBedrockProduct(type.primary2, second, molten, solid);

        if (molten.isEmpty()) molten.add(new MaterialStack(Mats.MAT_SLAG, MaterialShapes.INGOT.q(2)));
        return new ElectrolysisMetalRecipe(molten.get(0), molten.size() > 1 ? molten.get(1) : null, 20,
                solid.toArray(new ItemStack[0]));
    }

    private static void addBedrockProduct(BedrockOreOutput output, int amount,
                                          List<MaterialStack> molten, List<ItemStack> solid) {
        if (output == null) return;
        if (molten.size() < 2) {
            MaterialStack melt = ItemBedrockOreNew.toFluid(output, amount);
            if (melt != null) {
                molten.add(melt);
                return;
            }
        }
        ItemStack extracted = ItemBedrockOreNew.extract(output, amount);
        if (extracted != null && !extracted.isEmpty()) solid.add(extracted);
    }
}
