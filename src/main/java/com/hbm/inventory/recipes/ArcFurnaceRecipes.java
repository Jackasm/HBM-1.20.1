package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.NTMMaterial.SmeltingBehavior;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemScraps;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import com.hbm.util.ResLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.block.Blocks;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.material.NTMMaterial.SmeltingBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Рецепты большой дуговой печи: твёрдый выход (обычный режим) и/или расплав
 * (жидкий режим). Таблица плоская, поиск идёт по кешу на предмет.
 *
 * <p>Рецепты перенесены из 1.7.10 {@code ArcFurnaceRecipes.registerDefaults()}:
 * явный список и залежи бедроковой руды. Автоген по формам материалов и
 * плавильным рецептам — отдельный шаг, ему нужен адаптер к реестру 1.20.</p>
 *
 * <p>Вход-коллизия отбрасывается, как в оригинале: второй рецепт на тот же вход
 * в том же режиме не регистрируется, иначе результат зависел бы от порядка.</p>
 */
public final class ArcFurnaceRecipes {

    /** Один рецепт: либо предмет на выходе, либо расплав, либо и то и другое. */
    public record ArcFurnaceRecipe(ItemStack solidOutput, List<MaterialStack> fluidOutput) {

        public static ArcFurnaceRecipe solid(ItemStack output) {
            return new ArcFurnaceRecipe(output, List.of());
        }

        public static ArcFurnaceRecipe fluid(MaterialStack... stacks) {
            // У залежей часть побочных выходов отсутствует — null просто пропускаем,
            // как делал оригинальный fluidNull().
            List<MaterialStack> list = new ArrayList<>();
            for (MaterialStack stack : stacks) {
                if (stack != null) list.add(stack);
            }
            return new ArcFurnaceRecipe(ItemStack.EMPTY, List.copyOf(list));
        }

        public static ArcFurnaceRecipe both(ItemStack output, MaterialStack... stacks) {
            return new ArcFurnaceRecipe(output, List.of(stacks));
        }

        public boolean hasSolid() {
            return solidOutput != null && !solidOutput.isEmpty();
        }

        public boolean hasFluid() {
            return !fluidOutput.isEmpty();
        }
    }

    public record Entry(AStack input, ArcFurnaceRecipe recipe) {
    }

    private static final List<Entry> RECIPES = new ArrayList<>();
    private static final Map<Item, List<Entry>> SOLID_CACHE = new HashMap<>();
    private static final Map<Item, List<Entry>> LIQUID_CACHE = new HashMap<>();
    private static final Set<ComparableStack> OCCUPIED_SOLID = new HashSet<>();
    private static final Set<ComparableStack> OCCUPIED_LIQUID = new HashSet<>();
    /** Ванильные руды, блоки и слитки: в 1.7.10 их добавляли вручную из-за порядка регистрации. */
    private static final Set<Item> VANILLA_ARC_SMELTABLE = Set.of(
            Items.IRON_INGOT, Items.GOLD_INGOT, Items.BRICK, Items.NETHER_BRICK,
            Blocks.IRON_ORE.asItem(), Blocks.GOLD_ORE.asItem(), Blocks.LAPIS_ORE.asItem(),
            Blocks.DIAMOND_ORE.asItem(), Blocks.REDSTONE_ORE.asItem(), Blocks.EMERALD_ORE.asItem(),
            Blocks.NETHER_QUARTZ_ORE.asItem(),
            Blocks.IRON_BLOCK.asItem(), Blocks.GOLD_BLOCK.asItem(), Blocks.LAPIS_BLOCK.asItem(),
            Blocks.DIAMOND_BLOCK.asItem(), Blocks.REDSTONE_BLOCK.asItem(), Blocks.EMERALD_BLOCK.asItem(),
            Blocks.QUARTZ_BLOCK.asItem());

    private static boolean initialized;

    private ArcFurnaceRecipes() {
    }

    /**
     * Регистрирует рецепт, если вход в этом режиме ещё не занят.
     *
     * @return {@code true}, если рецепт добавлен
     */
    public static boolean register(AStack input, ArcFurnaceRecipe recipe) {
        if (!recipe.hasSolid() && !recipe.hasFluid()) return false;
        List<ItemStack> variants = input.extractForNEI();
        Set<ComparableStack> solidKeys = new HashSet<>();
        Set<ComparableStack> liquidKeys = new HashSet<>();
        for (ItemStack stack : variants) {
            ComparableStack key = new ComparableStack(stack).makeSingular();
            if (recipe.hasSolid()) solidKeys.add(key);
            if (recipe.hasFluid()) liquidKeys.add(key);
        }

        for (ComparableStack key : solidKeys) {
            if (OCCUPIED_SOLID.contains(key)) return false;
        }
        for (ComparableStack key : liquidKeys) {
            if (OCCUPIED_LIQUID.contains(key)) return false;
        }

        RECIPES.add(new Entry(input, recipe));
        OCCUPIED_SOLID.addAll(solidKeys);
        OCCUPIED_LIQUID.addAll(liquidKeys);
        SOLID_CACHE.clear();
        LIQUID_CACHE.clear();
        return true;
    }

    public static void clear() {
        RECIPES.clear();
        OCCUPIED_SOLID.clear();
        OCCUPIED_LIQUID.clear();
        SOLID_CACHE.clear();
        LIQUID_CACHE.clear();
    }

    /** Snapshot of explicit and automatically registered recipes for JEI. */
    public static List<Entry> getDisplayEntries() {
        ensureInitialized();
        return List.copyOf(RECIPES);
    }

    public static int size() {
        ensureInitialized();
        return RECIPES.size();
    }

    /**
     * Рецепт для входа в нужном режиме. В жидком режиме нужен расплав, в обычном —
     * твёрдый выход; рецепт с обоими подходит в оба режима.
     */
    public static ArcFurnaceRecipe getOutput(ItemStack stack, boolean liquidMode) {
        if (stack == null || stack.isEmpty()) return null;

        // Скрап плавится в свой материал, отдельным рецептом он не записан.
        if (liquidMode && stack.getItem() instanceof ItemScraps) {
            MaterialStack mats = ItemScraps.getMats(stack);
            if (mats != null && mats.material != null && mats.material.smeltable == SmeltingBehavior.SMELTABLE) {
                return ArcFurnaceRecipe.fluid(mats);
            }
            return null;
        }

        // Fragments share one item ID; their actual material is stored in NBT.
        // Resolve each stack dynamically rather than registering a single item recipe.
        if (liquidMode && stack.getItem() instanceof com.hbm.items.special.ItemBedrockOreFragment fragment) {
            MaterialStack raw = fragment.getMaterialStack(stack);
            if (raw == null || raw.material == null || raw.material.smeltsInto == null
                    || raw.material.smeltsInto.smeltable != SmeltingBehavior.SMELTABLE
                    || raw.material.convIn <= 0) return null;
            int amount = (int) ((long) raw.amount * raw.material.convOut / raw.material.convIn);
            if (amount <= 0) return null;
            return ArcFurnaceRecipe.fluid(new MaterialStack(raw.material.smeltsInto, amount));
        }

        ensureInitialized();

        Map<Item, List<Entry>> cache = liquidMode ? LIQUID_CACHE : SOLID_CACHE;
        List<Entry> candidates = cache.get(stack.getItem());
        if (candidates == null) {
            candidates = new ArrayList<>();
            for (Entry entry : RECIPES) {
                if (liquidMode ? entry.recipe().hasFluid() : entry.recipe().hasSolid()) {
                    candidates.add(entry);
                }
            }
            cache.put(stack.getItem(), candidates);
        }

        for (Entry entry : candidates) {
            if (entry.input().matchesRecipe(stack, false)) {
                return entry.recipe();
            }
        }
        return null;
    }

    /** Регистрирует наборы один раз; вызывается из commonSetup. */
    public static void init() {
        if (initialized) return;
        initialized = true;
        registerDefaults();
    }

    /** Очистка для стендов: после неё наборы по умолчанию не восстанавливаются. */
    public static void clearForTest() {
        initialized = true;
        clear();
    }

    private static void ensureInitialized() {
        init();
    }

    /** Явный список и залежи бедроковой руды из 1.7.10. */
    public static void registerDefaults() {
        // Явный список.
        register(new ComparableStack(net.minecraft.world.level.block.Blocks.SAND.asItem(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get()),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(1))));
        register(new ComparableStack(Items.FLINT, 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 4),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2))));
        register(new ComparableStack(Items.QUARTZ, 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 3),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(3))));
        register(new ComparableStack(ModItems.POWDER_QUARTZ.get(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 3),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(3))));
        register(new ComparableStack(net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK.asItem(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 12),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(12))));
        register(new ComparableStack(ModItems.INGOT_FIBERGLASS.get(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 4),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2))));
        register(new ComparableStack(ModBlocks.BLOCK_FIBERGLASS.get().asItem(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 40),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(9, 2))));
        register(new ComparableStack(ModItems.INGOT_ASBESTOS.get(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 4),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2))));
        register(new ComparableStack(ModItems.POWDER_ASBESTOS.get(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 4),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2))));
        register(new ComparableStack(ModBlocks.BLOCK_ASBESTOS.get().asItem(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 40),
                        new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(9, 2))));
        register(new ComparableStack(ModItems.CHUNK_ORE_ILMENITE.get(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.INGOT_TITANIUM.get(), 3),
                        new MaterialStack(Mats.MAT_TITANIUM, MaterialShapes.INGOT.q(3)),
                        new MaterialStack(Mats.MAT_IRON, MaterialShapes.INGOT.q(2))));

        register(new ComparableStack(ModBlocks.SAND_MIX_QUARTZ.get().asItem(), 1),
                ArcFurnaceRecipe.solid(new ItemStack(ModBlocks.GLASS_QUARTZ.get().asItem())));
        register(new ComparableStack(ModItems.POWDER_BORAX.get(), 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.POWDER_BORON_TINY.get(), 3),
                        new MaterialStack(Mats.MAT_BORON, MaterialShapes.NUGGET.q(3))));

        // Залежи бедроковой руды: 6 твёрдых и 6 жидкостных рецептов на тип.
        for (BedrockOreType type : BedrockOreType.values()) {
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_BYPRODUCT, type)),
                    ArcFurnaceRecipe.solid(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_ARC, type, 2)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_ROASTED, type)),
                    ArcFurnaceRecipe.solid(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_ARC, type, 4)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_BYPRODUCT, type)),
                    ArcFurnaceRecipe.solid(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_ARC, type, 2)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_ROASTED, type)),
                    ArcFurnaceRecipe.solid(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_ARC, type, 4)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.RAD_BYPRODUCT, type)),
                    ArcFurnaceRecipe.solid(ItemBedrockOreNew.make(BedrockOreGrade.RAD_ARC, type, 2)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.RAD_ROASTED, type)),
                    ArcFurnaceRecipe.solid(ItemBedrockOreNew.make(BedrockOreGrade.RAD_ARC, type, 4)));

            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_FIRST, type)),
                    ArcFurnaceRecipe.fluid(ItemBedrockOreNew.toFluid(type.primary1, 5),
                            ItemBedrockOreNew.toFluid(type.primary2, 2)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_SECOND, type)),
                    ArcFurnaceRecipe.fluid(ItemBedrockOreNew.toFluid(type.primary1, 2),
                            ItemBedrockOreNew.toFluid(type.primary2, 5)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)),
                    ArcFurnaceRecipe.fluid(ItemBedrockOreNew.toFluid(type.primary1, 1),
                            ItemBedrockOreNew.toFluid(type.primary2, 1)));

            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_WASHED, type)),
                    ArcFurnaceRecipe.fluid(ItemBedrockOreNew.toFluid(type.byproductAcid1, 3),
                            ItemBedrockOreNew.toFluid(type.byproductAcid2, 3),
                            ItemBedrockOreNew.toFluid(type.byproductAcid3, 3)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_WASHED, type)),
                    ArcFurnaceRecipe.fluid(ItemBedrockOreNew.toFluid(type.byproductSolvent1, 3),
                            ItemBedrockOreNew.toFluid(type.byproductSolvent2, 3),
                            ItemBedrockOreNew.toFluid(type.byproductSolvent3, 3)));
            register(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.RAD_WASHED, type)),
                    ArcFurnaceRecipe.fluid(ItemBedrockOreNew.toFluid(type.byproductRad1, 3),
                            ItemBedrockOreNew.toFluid(type.byproductRad2, 3),
                            ItemBedrockOreNew.toFluid(type.byproductRad3, 3)));
        }

        registerAutogen();
    }

    /**
     * Автоген по формам материалов: всё, что плавится в сметаемый материал,
     * получает жидкостный рецепт. В 1.7.10 это шло через ore dictionary, здесь —
     * через реестр предметов: порт регистрирует формы путями {@code shape_material}.
     */
    private static void registerAutogen() {
        for (NTMMaterial material : Mats.orderedList) {
            NTMMaterial convert = material.smeltsInto;
            if (convert == null || convert.smeltable != SmeltingBehavior.SMELTABLE) continue;
            if (material.convIn <= 0) continue;

            for (MaterialShapes shape : MaterialShapes.allShapes) {
                if (shape.noAutogen) continue;
                int amount = (int) ((long) shape.q(1) * material.convOut / material.convIn);
                if (amount <= 0) continue;

                for (String matName : material.names) {
                    Item item = findItem(shape.name() + "_" + matName, shape.name() + "s_" + matName);
                    if (item == null) continue;
                    register(new ComparableStack(item), ArcFurnaceRecipe.fluid(new MaterialStack(convert, amount)));
                    break;
                }
            }
        }
    }

    /**
     * Автоген из плавильных рецептов, как {@code registerFurnaceSmeltables()} в 1.7.10:
     * если вход (или выход) — руда/слиток/плита/блок материала, то в обычном режиме
     * печь повторяет плавильный рецепт. Вызывается после старта сервера, когда
     * {@code RecipeManager} уже загружен.
     */
    public static int registerFurnaceSmeltables(RecipeManager manager, RegistryAccess registries) {
        int added = 0;
        for (Recipe<?> candidate : manager.getRecipes()) {
            if (!(candidate instanceof SmeltingRecipe recipe)) continue;
            ItemStack output = recipe.getResultItem(registries);
            if (output.isEmpty()) continue;
            boolean outputInteresting = isArcSmeltable(output);

            for (Ingredient ingredient : recipe.getIngredients()) {
                if (ingredient.isEmpty()) continue;
                ItemStack[] variants = ingredient.getItems();
                int perIngredient = 0;
                for (ItemStack input : variants) {
                    if (!outputInteresting && !isArcSmeltable(input)) continue;
                    if (register(new ComparableStack(input), ArcFurnaceRecipe.solid(output.copy()))) added++;
                    if (++perIngredient >= 4) break;
                }
            }
        }
        return added;
    }

    /** Руда, слиток, плита или блок материала — то, что 1.7.10 держал в arcSmeltable. */
    private static boolean isArcSmeltable(ItemStack stack) {
        if (VANILLA_ARC_SMELTABLE.contains(stack.getItem())) return true;
        return !Mats.getSmeltingMaterialsFromItem(stack).isEmpty();
    }

    private static Item findItem(String... paths) {
        for (String path : paths) {
            Item item = BuiltInRegistries.ITEM.get(ResLocation.ResLocation(path));
            if (item != null && item != Items.AIR) return item;
        }
        return null;
    }
}
