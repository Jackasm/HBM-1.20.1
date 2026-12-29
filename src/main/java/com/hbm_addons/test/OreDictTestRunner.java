package com.hbm_addons.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.recipes.*;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityFurnaceSteel;
import com.hbm.tileentity.machine.TileEntitySawmill;
import com.hbm.tileentity.network.CraneFilterState;
import com.hbm.util.ResLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Приёмка #473: отказ от OreDictionary в пользу тегов предметов.
 *
 * Покрывает: отсутствие удалённых классов, чтение старых dict-рецептов и
 * сериализацию в tag, наполнение тегов, частичную загрузку и расход,
 * рецепты машин, NBT-варианты и путь отображения JEI.
 */
public final class OreDictTestRunner extends TestRunner {


    public OreDictTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    private static boolean classMissing(String name) {
        try {
            Class.forName(name);
            return false;
        } catch (ClassNotFoundException | LinkageError expected) {
            return true;
        }
    }

    private static TagStack tag(AStack stack) {
        return stack instanceof TagStack t ? t : null;
    }

    private void runChecks() {
        // 1. Удалённые классы не должны грузиться.
        check("removed_OreDictManager", classMissing("com.hbm.inventory.OreDictManager"));
        check("removed_OreDictStack", classMissing("com.hbm.inventory.recipes.common.OreDictStack"));
        check("removed_DictFrame", classMissing("com.hbm.items.DictFrame"));

        // 2. Старый JSON вида ["dict", "ingots/steel", 2] читается как тег forge.
        AStack legacyForge = SerializableRecipe.readAStack(json("[\"dict\",\"ingots/steel\",2]"));
        TagStack legacyForgeTag = tag(legacyForge);
        check("legacy_dict_forge_namespace", legacyForgeTag != null
                && legacyForgeTag.tag.location().equals(ResLocation.ResLocation("forge", "ingots/steel"))
                && legacyForgeTag.getStackSize() == 2);
        AStack legacyNs = SerializableRecipe.readAStack(json("[\"dict\",\"hbm:powders/uranium\",3]"));
        TagStack legacyNsTag = tag(legacyNs);
        check("legacy_dict_explicit_namespace", legacyNsTag != null
                && legacyNsTag.tag.location().equals(ResLocation.ResLocation("powders/uranium"))
                && legacyNsTag.getStackSize() == 3);
        AStack nativeTag = SerializableRecipe.readAStack(json("[\"tag\",\"forge:ingots/steel\",4]"));
        TagStack nativeTagStack = tag(nativeTag);
        check("native_tag_read", nativeTagStack != null
                && nativeTagStack.tag.location().equals(ResLocation.ResLocation("forge", "ingots/steel"))
                && nativeTagStack.getStackSize() == 4);

        // 3. Запись идёт как tag, а не dict, и перечитывается без потерь.
        try {
            StringWriter out = new StringWriter();
            JsonWriter writer = new JsonWriter(out);
            SerializableRecipe.writeAStack(legacyForgeTag, writer);
            writer.close();
            JsonArray written = json(out.toString());
            check("write_uses_tag_type", "tag".equals(written.get(0).getAsString())
                    && written.get(1).getAsString().equals("forge:ingots/steel")
                    && written.get(2).getAsInt() == 2);
            AStack back = SerializableRecipe.readAStack(written);
            TagStack backTag = tag(back);
            check("tag_roundtrip", backTag != null
                    && backTag.tag.equals(legacyForgeTag.tag)
                    && backTag.getStackSize() == legacyForgeTag.getStackSize());
        } catch (Exception ex) {
            check("write_uses_tag_type", false);
            check("tag_roundtrip", false);
        }

        // 4. Собираем все теги, на которые ссылаются рецепты машин.
        Map<String, TagKey<Item>> tags = new LinkedHashMap<>();
        for (GenericRecipes<?> manager : List.of(AssemblyMachineRecipes.INSTANCE,
                ChemicalPlantRecipes.INSTANCE, RockMillRecipes.INSTANCE)) {
            for (GenericRecipe recipe : manager.recipeOrderedList) {
                if (recipe.inputItem == null) continue;
                for (AStack stack : recipe.inputItem) {
                    TagStack t = tag(stack);
                    if (t != null) tags.putIfAbsent(t.tag.location().toString(), t.tag);
                }
            }
        }
        for (MixerRecipes.MixerRecipe recipe : MixerRecipes.getRecipes().values().stream()
                .flatMap(java.util.Arrays::stream).toList()) {
            TagStack t = tag(recipe.solidInput);
            if (t != null) tags.putIfAbsent(t.tag.location().toString(), t.tag);
        }
        for (RotaryFurnaceRecipes.RotaryFurnaceRecipe recipe : RotaryFurnaceRecipes.recipes) {
            for (AStack input : recipe.ingredients) {
                TagStack t = tag(input);
                if (t != null) tags.putIfAbsent(t.tag.location().toString(), t.tag);
            }
        }
        for (String[] pair : new String[][]{
                {"minecraft", "logs"}, {"minecraft", "planks"}, {"forge", "rods/wooden"},
                {"forge", "ingots/steel"}, {"forge", "ingots/iron"}, {"forge", "dusts/iron"},
                {"forge", "ores/iron"}, {"forge", "ingots/copper"}, {"forge", "dusts/copper"},
                {"forge", "ores/copper"}, {"forge", "ingots/gold"}, {"forge", "dusts/redstone"},
                {"forge", "powders/niter"}, {"forge", "gems/coal"},
                {"forge", "gems/lignite"}, {"forge", "dusts/lignite"}, {"forge", "tar/oil"},
                {"forge", "tar/crack"}, {"forge", "tar/coal"}}) {
            ResourceLocation location = ResLocation.ResLocation(pair[0], pair[1]);
            tags.putIfAbsent(location.toString(), net.minecraft.tags.ItemTags.create(location));
        }
        tags.putIfAbsent(ModItemTags.ANY_COKE.location().toString(), ModItemTags.ANY_COKE);
        metric("tags_total", tags.size());

        int populated = 0;
        List<String> emptyTags = new ArrayList<>();
        List<String> displayFailures = new ArrayList<>();
        for (Map.Entry<String, TagKey<Item>> entry : tags.entrySet()) {
            TagKey<Item> tag = entry.getValue();
            var members = BuiltInRegistries.ITEM.getTag(tag);
            if (members.isPresent() && members.get().size() > 0) populated++;
            else emptyTags.add(entry.getKey());
            if (RecipeDisplayUtil.getStacksFromAStack(new TagStack(tag, 1)).isEmpty()) {
                displayFailures.add(entry.getKey());
            }
        }
        info("empty_tags", emptyTags);
        info("jei_display_failures", displayFailures);
        check("all_referenced_tags_populated", emptyTags.isEmpty());
        check("jei_display_all_tags", displayFailures.isEmpty());
        metric("tags_populated", populated);
        metric("tags_empty", emptyTags.size());

        // 5. Сопоставление по тегу и частичное количество.
        TagKey<Item> steel = ItemTags.create(ResLocation.ResLocation("forge", "ingots/steel"));
        List<Item> steelItems = BuiltInRegistries.ITEM.getTag(steel).stream()
                .flatMap(set -> set.stream()).map(holder -> holder.value()).toList();
        if (!steelItems.isEmpty()) {
            ItemStack one = new ItemStack(steelItems.get(0), 1);
            ItemStack two = new ItemStack(steelItems.get(0), 2);
            TagStack requireOne = new TagStack(steel, 1);
            TagStack requireTwo = new TagStack(steel, 2);
            check("tag_matches_member", requireOne.matchesRecipe(one, false));
            check("tag_partial_rejected", !requireTwo.matchesRecipe(one, false) && requireTwo.matchesRecipe(two, false));
            check("tag_display_for_jei", !RecipeDisplayUtil.getStacksFromAStack(requireOne).isEmpty());
        } else {
            check("tag_matches_member", false);
            check("tag_partial_rejected", false);
            check("tag_display_for_jei", false);
        }

        // 6. Общий матчинг рецептов: частичный набор не проходит, полный проходит.
        GenericRecipe assemblyWithTag = null;
        for (GenericRecipe recipe : AssemblyMachineRecipes.INSTANCE.recipeOrderedList) {
            if (recipe.inputItem == null) continue;
            for (AStack input : recipe.inputItem) {
                if (input instanceof TagStack) { assemblyWithTag = recipe; break; }
            }
            if (assemblyWithTag != null) break;
        }
        check("assembly_has_tag_recipe", assemblyWithTag != null);
        if (assemblyWithTag != null) {
            ItemStack[] full = new ItemStack[assemblyWithTag.inputItem.length];
            ItemStack[] partial = new ItemStack[full.length];
            boolean feasible = true;
            for (int i = 0; i < full.length; i++) {
                AStack req = assemblyWithTag.inputItem[i];
                ItemStack sample = req.extractForNEI().stream().findFirst().orElse(ItemStack.EMPTY);
                if (sample.isEmpty() || sample.getCount() < req.getStackSize()) feasible = false;
                full[i] = sample.copy();
                full[i].setCount(req.getStackSize());
                partial[i] = full[i].copy();
                if (i == 0) partial[i].setCount(Math.max(0, req.getStackSize() - 1));
            }
            if (feasible) {
                check("matches_partial_rejected",
                        !SerializableRecipe.matchesIngredients(partial, assemblyWithTag.inputItem));
                check("matches_full_accepted",
                        SerializableRecipe.matchesIngredients(full, assemblyWithTag.inputItem));
            } else {
                check("matches_partial_rejected", false);
                check("matches_full_accepted", false);
            }
        }

        // 7. Другие машины: у каждой должен быть рецепт с тегом и рабочий матчинг.
        check("chemical_has_tag_recipe", hasTagInput(ChemicalPlantRecipes.INSTANCE));
        check("rockmill_has_tag_recipe", hasTagInput(RockMillRecipes.INSTANCE));

        boolean mixerTag = false;
        for (var recipes : MixerRecipes.getRecipes().values()) {
            for (var recipe : recipes) {
                if (!(recipe.solidInput instanceof TagStack t)) continue;
                mixerTag = true;
                var members = BuiltInRegistries.ITEM.getTag(t.tag);
                if (members.isPresent() && members.get().size() > 0) {
                    ItemStack sample = new ItemStack(members.get().get(0).value(), t.getStackSize());
                    check("mixer_tag_solid_matches", t.matchesRecipe(sample, false));
                }
            }
        }
        check("mixer_has_tag_recipe", mixerTag);

        ItemStack log = new ItemStack(Items.OAK_LOG);
        check("liquefaction_log_tag", LiquefactionRecipes.getOutput(log) != null);
        ItemStack coke = ModItemTags.ANY_COKE == null ? ItemStack.EMPTY
                : BuiltInRegistries.ITEM.getTag(ModItemTags.ANY_COKE).stream()
                .flatMap(set -> set.stream()).map(holder -> new ItemStack(holder.value()))
                .findFirst().orElse(ItemStack.EMPTY);
        check("rotary_coke_tag", !coke.isEmpty()
                && RotaryFurnaceRecipes.getRecipe(new ItemStack(Items.IRON_INGOT), coke) != null);

        var blast = BlastFurnaceRecipes.getRecipes().get(0);
        ItemStack iron = new ItemStack(Items.IRON_INGOT, 2);
        ItemStack sand = new ItemStack(Items.SAND, 2);
        check("blast_tag_match", blast.matches(iron, sand));
        check("blast_partial_reject", !blast.matches(new ItemStack(Items.IRON_INGOT, 1), sand));

        // 8. Лесопилка: рецепт по тегу бревна и по доскам.
        try {
            TileEntitySawmill sawmill = new TileEntitySawmill(new net.minecraft.core.BlockPos(8, 200, 8),
                    ModBlocks.MACHINE_SAWMILL.get().defaultBlockState());
            sawmill.setLevel(level);
            ItemStack planks = sawmill.getOutput(new ItemStack(Items.OAK_LOG));
            check("sawmill_log_output", planks != null && planks.is(Items.OAK_PLANKS) && planks.getCount() == 6);
            ItemStack sticks = sawmill.getOutput(new ItemStack(Items.OAK_PLANKS));
            check("sawmill_planks_output", sticks != null && sticks.is(Items.STICK) && sticks.getCount() == 6);
        } catch (Throwable ex) {
            info("sawmill_error", ex.getClass().getSimpleName() + ": " + ex.getMessage());
            check("sawmill_log_output", false);
            check("sawmill_planks_output", false);
        }

        // 9. Сталеплавильная печь: принимает железо, отвергает мусор.
        try {
            TileEntityFurnaceSteel furnace = new TileEntityFurnaceSteel(new net.minecraft.core.BlockPos(10, 200, 8),
                    ModBlocks.FURNACE_STEEL.get().defaultBlockState());
            furnace.setLevel(level);
            furnace.heat = TileEntityFurnaceSteel.maxHeat;
            ((net.minecraftforge.items.IItemHandlerModifiable) furnace.getItemHandler())
                    .setStackInSlot(0, new ItemStack(Items.RAW_IRON, 1));
            check("steel_furnace_accepts_iron", furnace.canSmelt(0));
            ((net.minecraftforge.items.IItemHandlerModifiable) furnace.getItemHandler())
                    .setStackInSlot(0, new ItemStack(Items.DIRT, 1));
            check("steel_furnace_rejects_dirt", !furnace.canSmelt(0));
        } catch (Throwable ex) {
            info("furnace_error", ex.getClass().getSimpleName() + ": " + ex.getMessage());
            check("steel_furnace_accepts_iron", false);
            check("steel_furnace_rejects_dirt", false);
        }

        // 10. Фильтры предметов (кран): точный режим, wildcard и режим тега.
        try {
            CraneFilterState filter = new CraneFilterState();
            filter.setWhitelist(true);
            ItemStack steelStack = steelItems.isEmpty() ? ItemStack.EMPTY : new ItemStack(steelItems.get(0));
            filter.setFilter(0, steelStack);
            check("filter_exact_match", filter.allows(steelStack.copy()));
            filter.nextMode(0); // wildcard
            check("filter_wildcard_match", filter.allows(steelStack.copy()));
            filter.nextMode(0); // первый тег предмета
            ItemStack otherInTag = steelItems.size() > 1 ? new ItemStack(steelItems.get(1)) : steelStack;
            check("filter_tag_match", filter.allows(otherInTag) && !filter.allows(new ItemStack(Items.DIRT)));
        } catch (Throwable ex) {
            info("filter_error", ex.getClass().getSimpleName() + ": " + ex.getMessage());
            check("filter_exact_match", false);
            check("filter_wildcard_match", false);
            check("filter_tag_match", false);
        }

        // 11. NBT-варианты после удаления DictFrame.
        ItemStack circuit0 = ItemEnumMulti.createStackWithMeta(ModItems.FUEL_ADDITIVE, 1, 0);
        ItemStack circuit1 = ItemEnumMulti.createStackWithMeta(ModItems.FUEL_ADDITIVE, 1, 1);
        int model0 = circuit0.getOrCreateTag().getInt("CustomModelData");
        int model1 = circuit1.getOrCreateTag().getInt("CustomModelData");
        check("enum_nbt_distinct", circuit0.is(circuit1.getItem())
                && !ItemStack.isSameItemSameTags(circuit0, circuit1)
                && model0 == 0 && model1 == 1);

        ItemStack fragmentA = new ItemStack(ModItems.BEDROCK_ORE_FRAGMENT.get());
        fragmentA.getOrCreateTag().putInt("material", 1);
        ItemStack fragmentB = fragmentA.copy();
        fragmentB.getOrCreateTag().putInt("material", 2);
        ComparableStack compA = new ComparableStack(fragmentA);
        check("nbt_variant_matching", compA.matchesRecipe(fragmentA, false) && !compA.matchesRecipe(fragmentB, false));

        ItemStack scrap = new ItemStack(ModItems.SCRAP.get());
        scrap.getOrCreateTag().putInt("material", 1);
        ItemStack scrapOther = scrap.copy();
        scrapOther.getOrCreateTag().putInt("material", 2);
        check("scrap_nbt_variants", !ItemStack.isSameItemSameTags(scrap, scrapOther));

        info("tag_count", tags.size());
        info("steel_tag_items", steelItems.size());
        metric("checks_total", checks.size());
        finish(checks.stream().allMatch(c -> c.pass));
    }

    private boolean hasTagInput(GenericRecipes<?> manager) {
        for (GenericRecipe recipe : manager.recipeOrderedList) {
            if (recipe.inputItem == null) continue;
            for (AStack stack : recipe.inputItem) if (stack instanceof TagStack) return true;
        }
        return false;
    }

    private static JsonArray json(String value) {
        return JsonParser.parseString(value).getAsJsonArray();
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            runChecks();
            return true;
        }
        return false;
    }
}
