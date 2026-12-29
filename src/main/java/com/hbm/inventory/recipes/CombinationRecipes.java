package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import com.hbm.util.HBMEnums;
import com.hbm.util.Tuple;
import com.hbm.util.Tuple.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CombinationRecipes {

    public static HashMap<Object, Tuple.Pair<ItemStack, FluidStackHBM>> recipes = new HashMap<>();

    public static void register() {

        recipes.put(new ComparableStack(Items.COAL), new Pair<>(new ItemStack(ModItems.COKE_COAL.get()),
                new FluidStackHBM(Fluids.COALCREOSOTE.get(), 100)));
        recipes.put(new ComparableStack(ModItems.POWDER_COAL.get()), new Pair<>(new ItemStack(ModItems.COKE_COAL.get()),
                new FluidStackHBM(Fluids.COALCREOSOTE.get(), 100)));
        recipes.put(new ComparableStack(ModItems.BRIQUETTE_COAL.get()),
                new Pair<>(new ItemStack(ModItems.COKE_COAL.get()), new FluidStackHBM(Fluids.COALCREOSOTE.get(), 150)));

        recipes.put(new ComparableStack(ModItems.LIGNITE.get()), new Pair<>(new ItemStack(ModItems.COKE_LIGNITE.get()),
                new FluidStackHBM(Fluids.COALCREOSOTE.get(), 50)));
        recipes.put(new ComparableStack(ModItems.POWDER_LIGNITE.get()), new Pair<>(new ItemStack(ModItems.COKE_LIGNITE.get()),
                new FluidStackHBM(Fluids.COALCREOSOTE.get(), 50)));
        recipes.put(new ComparableStack(ModItems.BRIQUETTE_LIGNITE.get()), new Pair<>(new ItemStack(ModItems.COKE_LIGNITE.get()),
                new FluidStackHBM(Fluids.COALCREOSOTE.get(), 100)));


        recipes.put(new ComparableStack(ModItems.POWDER_CHLOROCALCITE.get()), new Pair<>(new ItemStack(ModItems.POWDER_CALCIUM.get()), new FluidStackHBM(Fluids.CHLORINE.get(), 250)));
        recipes.put(new ComparableStack(ModItems.POWDER_MOLYSITE.get()), new Pair<>(new ItemStack(Items.IRON_INGOT), new FluidStackHBM(Fluids.CHLORINE.get(), 250)));
        recipes.put(new ComparableStack(ModItems.CRYSTAL_CINNABAR.get()), new Pair<>(new ItemStack(ModItems.SULFUR.get()), new FluidStackHBM(Fluids.MERCURY.get(), 100)));
        recipes.put(new ComparableStack(Items.GLOWSTONE_DUST), new Pair<>(new ItemStack(ModItems.SULFUR.get()), new FluidStackHBM(Fluids.CHLORINE.get(), 100)));
        recipes.put(new ComparableStack(ModItems.GEM_SODALITE.get()), new Pair<>(new ItemStack(ModItems.POWDER_SODIUM.get()), new FluidStackHBM(Fluids.CHLORINE.get(), 100)));
        recipes.put(new ComparableStack(ModItems.CHUNK_ORE_CRYOLITE.get()), new Pair<>(new ItemStack(ModItems.POWDER_ALUMINIUM.get(), 1), new FluidStackHBM(Fluids.LYE.get(), 150)));
        recipes.put(new ComparableStack(ModItems.POWDER_SODIUM.get()), new Pair<>(null, new FluidStackHBM(Fluids.SODIUM.get(), 100)));
        recipes.put(new ComparableStack(ModItems.POWDER_LIMESTONE.get()), new Pair<>(new ItemStack(ModItems.POWDER_CALCIUM.get()), new FluidStackHBM(Fluids.CARBONDIOXIDE.get(), 50)));

        recipes.put(ModItemTags.ANY_LOG, new Pair<>(new ItemStack(Items.CHARCOAL), new FluidStackHBM(Fluids.WOODOIL.get(), 250)));
        recipes.put(ModItemTags.ANY_SAPLING, new Pair<>(ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), HBMEnums.EnumAshType.WOOD), new FluidStackHBM(Fluids.WOODOIL.get(), 50)));
        recipes.put(new ComparableStack(ModItems.BRIQUETTE_WOOD.get()),
                new Pair<>(new ItemStack(Items.CHARCOAL), new FluidStackHBM(Fluids.WOODOIL.get(), 500)));

        recipes.put(new ComparableStack(ModItems.OIL_TAR_CRUDE.get()),
                new Pair<>(new ItemStack(ModItems.COKE_PETROLEUM.get()), null));
        recipes.put(new ComparableStack(ModItems.OIL_TAR_CRACK.get()),
                new Pair<>(new ItemStack(ModItems.COKE_PETROLEUM.get()), null));
        recipes.put(new ComparableStack(ModItems.OIL_TAR_COAL.get()),
                new Pair<>(new ItemStack(ModItems.COKE_PETROLEUM.get()), null));
        recipes.put(new ComparableStack(ModItems.OIL_TAR_WOOD.get()),
                new Pair<>(new ItemStack(ModItems.COKE_PETROLEUM.get()), null));

        recipes.put(new ComparableStack(Items.SUGAR_CANE), new Pair<>(new ItemStack(Items.SUGAR, 2), new FluidStackHBM(Fluids.ETHANOL.get(), 50)));
        recipes.put(new ComparableStack(Items.CLAY_BALL), new Pair<>(new ItemStack(Items.BRICK, 1), null));

        // Original HBM combination furnace: roasting of all six new bedrock ore families.
        // Every roasting operation yields 50 mB vitriol.
        for (BedrockOreType type : BedrockOreType.values()) {
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.BASE, type)),
                    new Pair<>(ItemBedrockOreNew.make(BedrockOreGrade.BASE_ROASTED, type),
                            new FluidStackHBM(Fluids.VITRIOL.get(), 50)));
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY, type)),
                    new Pair<>(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_ROASTED, type),
                            new FluidStackHBM(Fluids.VITRIOL.get(), 50)));
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_BYPRODUCT, type)),
                    new Pair<>(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_ROASTED, type),
                            new FluidStackHBM(Fluids.VITRIOL.get(), 50)));
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_BYPRODUCT, type)),
                    new Pair<>(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_ROASTED, type),
                            new FluidStackHBM(Fluids.VITRIOL.get(), 50)));
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.RAD_BYPRODUCT, type)),
                    new Pair<>(ItemBedrockOreNew.make(BedrockOreGrade.RAD_ROASTED, type),
                            new FluidStackHBM(Fluids.VITRIOL.get(), 50)));
        }


    }

    public static List<CombinationRecipeWrapper> getAllRecipes() {
        List<CombinationRecipeWrapper> list = new ArrayList<>();
        for (Map.Entry<Object, Tuple.Pair<ItemStack, FluidStackHBM>> entry : recipes.entrySet()) {
            list.add(new CombinationRecipeWrapper(entry.getKey(), entry.getValue()));
        }
        return list;
    }

    public static class CombinationRecipeWrapper {
        private final Object input;
        private final Tuple.Pair<ItemStack, FluidStackHBM> output;

        public CombinationRecipeWrapper(Object input, Tuple.Pair<ItemStack, FluidStackHBM> output) {
            this.input = input;
            this.output = output;
        }

        public Object getInput() { return input; }
        public ItemStack getOutputItem() { return output.key() == null ? null : output.key().copy(); }
        public FluidStackHBM getOutputFluid() { return output.value() == null ? null : output.value().copy(); }
    }

    public static Tuple.Pair<ItemStack, FluidStackHBM> getOutput(ItemStack stack) {

        if (stack == null || stack.isEmpty())
            return null;

        // 1. Проверка по ComparableStack
        ComparableStack comp = new ComparableStack(stack);
        comp.makeSingular();

        if (recipes.containsKey(comp)) {
            Tuple.Pair<ItemStack, FluidStackHBM> out = recipes.get(comp);
            return new Tuple.Pair<>(
                    out.key() == null ? null : out.key().copy(),
                    out.value() == null ? null : out.value().copy()
            );
        }

        // 2. Проверка по TagKey (НОВОЕ!)
        for (Map.Entry<Object, Tuple.Pair<ItemStack, FluidStackHBM>> entry : recipes.entrySet()) {
            Object key = entry.getKey();
            if (key instanceof TagKey) {
                // Пытаемся получить TagKey<Item>
                @SuppressWarnings("unchecked")
                TagKey<Item> itemTag = (TagKey<Item>) key;
                if (stack.is(itemTag)) {
                    Tuple.Pair<ItemStack, FluidStackHBM> out = entry.getValue();
                    return new Tuple.Pair<>(
                            out.key() == null ? null : out.key().copy(),
                            out.value() == null ? null : out.value().copy()
                    );
                }
            }
        }

        // 3. Проверка по строковым ключам (старая логика)
        String[] dictKeys = getItemTagKeys(stack);
        for (String key : dictKeys) {
            if (recipes.containsKey(key)) {
                Tuple.Pair<ItemStack, FluidStackHBM> out = recipes.get(key);
                return new Tuple.Pair<>(
                        out.key() == null ? null : out.key().copy(),
                        out.value() == null ? null : out.value().copy()
                );
            }
        }

        // 4. Проверка по путям тегов без namespace
        List<String> tags = new ArrayList<>();
        stack.getTags().forEach(tag -> {
            String fullTag = tag.location().toString();
            String pathOnly = fullTag.substring(fullTag.indexOf(':') + 1);
            tags.add(pathOnly);
        });

        for (String tag : tags) {
            if (recipes.containsKey(tag)) {
                Tuple.Pair<ItemStack, FluidStackHBM> out = recipes.get(tag);
                return new Tuple.Pair<>(
                        out.key() == null ? null : out.key().copy(),
                        out.value() == null ? null : out.value().copy()
                );
            }
        }

        return null;
    }

    private static String[] getItemTagKeys(ItemStack stack) {
        List<String> keys = new ArrayList<>();

        stack.getTags().forEach(tag -> keys.add(tag.location().toString()));

        return keys.toArray(new String[0]);
    }
}
