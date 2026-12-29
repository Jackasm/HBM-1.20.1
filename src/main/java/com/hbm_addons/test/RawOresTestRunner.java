package com.hbm_addons.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbm.items.ModItems;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.util.ResLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Raw-руды: предмет, лут и плавка (#213).
 *
 * <p>Проверяет, что у четырёх «самодропающих» руд появился raw-предмет, что лут
 * отдаёт его без шёлкового касания и блок с шёлковым, и что плавка raw даёт тот же
 * результат, что и плавка блока. Данные читаются из ресурсов сервера, поэтому
 * стенд ловит и правку кода, и регресс датагена.</p>
 */
public class RawOresTestRunner extends TestRunner {

    private record OreCase(String material, Supplier<Item> raw, String smeltResult, String... blocks) {}

    private static final List<OreCase> CASES = List.of(
            new OreCase("australium", ModItems.RAW_AUSTRALIUM, "nugget_australium", "ore_australium"),
            new OreCase("schrabidium", ModItems.RAW_SCHRABIDIUM, "ingot_schrabidium",
                    "ore_schrabidium", "ore_gneiss_schrabidium", "ore_sellafield_schrabidium",
                    "ore_nether_schrabidium"),
            new OreCase("tikite", ModItems.RAW_TIKITE, null, "ore_tikite"),
            new OreCase("osmiridium", ModItems.RAW_OSMIRIDIUM, null, "ore_tektite_osmiridium")
    );

    public RawOresTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        int lootTables = 0;
        int smelted = 0;
        int fortune = 0;

        for (OreCase ore : CASES) {
            Item raw = ore.raw().get();
            check("raw_" + ore.material() + "_registered", raw != null);

            for (String block : ore.blocks()) {
                LootShape shape = readLoot(server, ResLocation.ResLocation("loot_tables/blocks/" + block + ".json"));
                if (shape == null) {
                    check("loot_" + block + "_present", false);
                    continue;
                }
                lootTables++;
                check("loot_" + block + "_raw", shape.plain.contains("hbm:raw_" + ore.material()));
                check("loot_" + block + "_silk_block", shape.silk.contains("hbm:" + block));
                check("loot_" + block + "_fortune", shape.bonus);
                if (shape.bonus) fortune++;
            }

            if (ore.smeltResult() != null) {
                ResourceLocation result = smelt(server, raw);
                boolean ok = result != null && result.equals(ResLocation.ResLocation(ore.smeltResult()));
                check("smelt_raw_" + ore.material(), ok);
                if (ok) smelted++;
                metric("smelt_" + ore.material(), result == null ? "none" : result.toString());
            }
        }

        // Полезные выходы совпадают, а порода блока заменяется пылью для raw.
        for (var pair : Map.ofEntries(
                Map.entry(net.minecraft.world.item.Items.IRON_ORE, net.minecraft.world.item.Items.RAW_IRON),
                Map.entry(net.minecraft.world.item.Items.GOLD_ORE, net.minecraft.world.item.Items.RAW_GOLD),
                Map.entry(net.minecraft.world.item.Items.COPPER_ORE, net.minecraft.world.item.Items.RAW_COPPER),
                Map.entry(ModItems.ORE_ALUMINIUM.get(), ModItems.RAW_ALUMINIUM.get()),
                Map.entry(ModItems.ORE_BERYLLIUM.get(), ModItems.RAW_BERYLLIUM.get()),
                Map.entry(ModItems.ORE_COBALT.get(), ModItems.RAW_COBALT.get()),
                Map.entry(ModItems.ORE_LEAD.get(), ModItems.RAW_LEAD.get()),
                Map.entry(ModItems.ORE_PLUTONIUM.get(), ModItems.RAW_PLUTONIUM.get()),
                Map.entry(ModItems.ORE_THORIUM.get(), ModItems.RAW_THORIUM.get()),
                Map.entry(ModItems.ORE_TITANIUM.get(), ModItems.RAW_TITANIUM.get()),
                Map.entry(ModItems.ORE_TUNGSTEN.get(), ModItems.RAW_TUNGSTEN.get()),
                Map.entry(ModItems.ORE_URANIUM.get(), ModItems.RAW_URANIUM.get()),
                Map.entry(ModItems.ORE_SCHRABIDIUM.get(), ModItems.RAW_SCHRABIDIUM.get()),
                Map.entry(ModBlocks.ORE_TIKITE.get().asItem(), ModItems.RAW_TIKITE.get())).entrySet()) {
            var oreOutput = CentrifugeRecipes.getOutput(new ItemStack(pair.getKey()));
            var rawOutput = CentrifugeRecipes.getOutput(new ItemStack(pair.getValue()));
            check("centrifuge_raw_parity_" + ForgeRegistries.ITEMS.getKey(pair.getValue()),
                    sameOreProducts(oreOutput, rawOutput));
        }

        ItemStack[] aluminiumProducts = {
                new ItemStack(ModItems.CHUNK_ORE_CRYOLITE.get(), 3),
                new ItemStack(ModItems.POWDER_TITANIUM.get()),
                new ItemStack(ModItems.POWDER_IRON.get()),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get())
        };
        for (Item input : List.of(ModItems.CRYSTAL_ALUMINIUM.get(), ModItems.CLUSTER_ALUMINIUM.get())) {
            check("centrifuge_aluminium_" + ForgeRegistries.ITEMS.getKey(input),
                    sameStacks(aluminiumProducts, CentrifugeRecipes.getOutput(new ItemStack(input))));
        }

        // Тикит: блок сохраняет эндерняк, raw даёт пыль.
        ItemStack[] fromBlock = CentrifugeRecipes.getOutput(new ItemStack(ModBlocks.ORE_TIKITE.get()));
        ItemStack[] fromRaw = CentrifugeRecipes.getOutput(new ItemStack(ModItems.RAW_TIKITE.get()));
        check("centrifuge_tikite_block", fromBlock != null && fromBlock.length > 0);
        check("centrifuge_tikite_raw", fromRaw != null && fromRaw.length > 0);
        check("centrifuge_tikite_products", sameOreProducts(fromBlock, fromRaw));
        check("centrifuge_deepslate_iron_gravel", sameStacks(
                CentrifugeRecipes.getOutput(new ItemStack(net.minecraft.world.item.Items.IRON_ORE)),
                CentrifugeRecipes.getOutput(new ItemStack(net.minecraft.world.item.Items.DEEPSLATE_IRON_ORE))));
        metric("centrifuge_tikite", describe(fromRaw));

        // Осмиридий: дробление в powder_tektite, как в эталоне — и для руды, и для raw.
        ResourceLocation orePowder = shred(ModBlocks.ORE_TEKTITE_OSMIRIDIUM.get().asItem());
        ResourceLocation rawPowder = shred(ModItems.RAW_OSMIRIDIUM.get());
        check("shredder_osmiridium_ore", isTektite(orePowder));
        check("shredder_osmiridium_raw", isTektite(rawPowder));
        metric("shredder_osmiridium_raw", rawPowder == null ? "none" : rawPowder.toString());

        // Все фрагменты конгломерата должны присутствовать и в каталоге для JEI.
        var shredderDisplay = ShredderRecipes.getDisplayRecipes();
        for (var pair : Map.of(
                ModItems.FRAGMENT_BORON.get(), ModItems.POWDER_BORON_TINY.get(),
                ModItems.FRAGMENT_COBALT.get(), ModItems.POWDER_COBALT_TINY.get(),
                ModItems.FRAGMENT_LANTHANIUM.get(), ModItems.POWDER_LANTHANIUM_TINY.get(),
                ModItems.FRAGMENT_CERIUM.get(), ModItems.POWDER_CERIUM_TINY.get(),
                ModItems.FRAGMENT_NEODYMIUM.get(), ModItems.POWDER_NEODYMIUM_TINY.get(),
                ModItems.FRAGMENT_NIOBIUM.get(), ModItems.POWDER_NIOBIUM_TINY.get()).entrySet()) {
            var input = new ItemStack(pair.getKey());
            var output = ShredderRecipes.getShredderResult(input);
            check("shredder_fragment_" + ForgeRegistries.ITEMS.getKey(pair.getKey()),
                    output.is(pair.getValue()) && output.getCount() == 1
                            && shredderDisplay.stream().anyMatch(recipe -> recipe.input().is(pair.getKey())
                            && recipe.output().is(pair.getValue()) && recipe.output().getCount() == 1));
        }

        // Колтан: собственный BlockItem, лут с Удачей/шёлком, шредер и химический завод.
        check("coltan_block_item", ModBlocks.ORE_COLTAN.get().asItem() == ModItems.ORE_COLTAN.get());
        check("mystic_brick_block_item", ModBlocks.BRICK_JUNGLE_MYSTIC.get().asItem() == ModItems.BRICK_JUNGLE_MYSTIC.get());
        LootShape coltan = readLoot(server, ResLocation.ResLocation("loot_tables/blocks/ore_coltan.json"));
        check("coltan_loot", coltan != null && coltan.plain.equals(List.of("hbm:fragment_coltan"))
                && coltan.silk.equals(List.of("hbm:ore_coltan")) && coltan.bonus
                && coltan.plainMin == 1 && coltan.plainMax == 1);
        LootShape brick = readLoot(server, ResLocation.ResLocation("loot_tables/blocks/brick_jungle_mystic.json"));
        check("mystic_brick_loot", brick != null && brick.plain.equals(List.of("hbm:brick_jungle_mystic")));
        for (var pair : Map.of(ModItems.ORE_COLTAN.get(), 2, ModItems.FRAGMENT_COLTAN.get(), 1,
                ModBlocks.BLOCK_COLTAN.get().asItem(), 9).entrySet()) {
            var crushed = ShredderRecipes.getShredderResult(new ItemStack(pair.getKey()));
            check("crushed_coltan_" + ForgeRegistries.ITEMS.getKey(pair.getKey()),
                    crushed.is(ModItems.POWDER_COLTAN_ORE.get()) && crushed.getCount() == pair.getValue()
                    && shredderDisplay.stream().anyMatch(recipe -> recipe.input().is(pair.getKey())
                        && ItemStack.matches(recipe.output(), crushed)));
        }
        var cleaning = com.hbm.inventory.recipes.ChemicalPlantRecipes.INSTANCE.recipeNameMap.get("chem.coltancleaning");
        check("cleaning_accepts_crushed_coltan", cleaning != null && cleaning.inputItem.length == 2
                && cleaning.inputItem[0].matchesRecipe(new ItemStack(ModItems.POWDER_COLTAN_ORE.get(), 2), false)
                && !cleaning.inputItem[0].matchesRecipe(new ItemStack(ModItems.POWDER_COLTAN.get(), 2), false));
        check("cleaning_outputs_niobium_and_tantalite", cleaning != null && cleaning.outputItem.length == 3
                && cleaning.outputItem[0].getSingle().is(ModItems.POWDER_COLTAN.get())
                && cleaning.outputItem[1].getSingle().is(ModItems.POWDER_NIOBIUM.get()));
        check("niobium_powder_smelts", ResLocation.ResLocation("ingot_niobium").equals(smelt(server, ModItems.POWDER_NIOBIUM.get())));

        metric("loot_tables", lootTables);
        metric("smelt_recipes", smelted);
        metric("fortune_tables", fortune);

        // Удача не должна расползтись на руды без raw-дропа.
        LootShape cinnabar = readLoot(server, ResLocation.ResLocation("loot_tables/blocks/ore_cinnabar.json"));
        check("fortune_not_on_plain_ores", cinnabar != null && !cinnabar.bonus);

        // Оба пути датагена: руда из старых девяти (silk + raw) и метеоритная медь (без silk).
        LootShape uranium = readLoot(server, ResLocation.ResLocation("loot_tables/blocks/ore_uranium.json"));
        check("fortune_ore_uranium", uranium != null && uranium.bonus && uranium.plain.contains("hbm:raw_uranium"));
        LootShape meteor = readLoot(server, ResLocation.ResLocation("loot_tables/blocks/ore_meteor_copper.json"));
        check("fortune_ore_meteor_copper",
                meteor != null && meteor.bonus && meteor.plain.contains("minecraft:raw_copper"));

        // Ванильная медь: переопределение из мода, один предмет и удача.
        for (String block : new String[]{"copper_ore", "deepslate_copper_ore"}) {
            LootShape copper = readLoot(server, ResLocation.ResLocation("minecraft", "loot_tables/blocks/" + block + ".json"));
            String tag = block;
            check("vanilla_" + tag + "_present", copper != null);
            if (copper == null) continue;
            check("vanilla_" + tag + "_raw", copper.plain.contains("minecraft:raw_copper"));
            check("vanilla_" + tag + "_silk_block", copper.silk.contains("minecraft:" + block));
            check("vanilla_" + tag + "_fortune", copper.bonus);
            check("vanilla_" + tag + "_single", copper.plainMin == 1 && copper.plainMax == 1);
            metric("vanilla_" + tag, copper.plainMin + ".." + copper.plainMax + (copper.bonus ? "+fortune" : ""));
        }

        boolean pass = checks.stream().allMatch(c -> c.pass);
        finish(pass);
        return true;
    }

    private boolean isTektite(ResourceLocation id) {
        return id != null && id.equals(ResLocation.ResLocation("powder_tektite"));
    }

    private ResourceLocation shred(Item item) {
        ItemStack result = ShredderRecipes.getShredderResult(new ItemStack(item));
        return result == null || result.isEmpty() ? null : ForgeRegistries.ITEMS.getKey(result.getItem());
    }

    private static boolean sameOreProducts(ItemStack[] ore, ItemStack[] raw) {
        if (ore == null || raw == null || ore.length != raw.length) return false;
        int replaced = 0;
        for (int i = 0; i < ore.length; i++) {
            if (ore[i].getCount() != raw[i].getCount()) return false;
            if (ore[i].is(net.minecraft.world.item.Items.GRAVEL)
                    || ore[i].is(net.minecraft.world.item.Items.END_STONE)) {
                if (!raw[i].is(ModItems.DUST.get())) return false;
                replaced++;
            } else if (!ItemStack.isSameItemSameTags(ore[i], raw[i])) return false;
        }
        return replaced == 1;
    }

    private static boolean sameStacks(ItemStack[] a, ItemStack[] b) {
        if (a == null || b == null || a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (!ItemStack.isSameItemSameTags(a[i], b[i]) || a[i].getCount() != b[i].getCount()) return false;
        }
        return true;
    }

    private static String describe(ItemStack[] stacks) {
        if (stacks == null) return "none";
        StringBuilder sb = new StringBuilder();
        for (ItemStack stack : stacks) {
            if (sb.length() > 0) sb.append(',');
            sb.append(ForgeRegistries.ITEMS.getKey(stack.getItem())).append('x').append(stack.getCount());
        }
        return sb.toString();
    }

    private record LootShape(List<String> plain, List<String> silk, boolean bonus, int plainMin, int plainMax) {}

    /** Разбирает лут-таблицу: что падает с шёлковым касанием и без, есть ли удача и сколько предметов. */
    private LootShape readLoot(MinecraftServer server, ResourceLocation id) {
        Optional<Resource> resource = server.getResourceManager().getResource(id);
        if (resource.isEmpty()) return null;
        try (var reader = new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            List<String> plain = new ArrayList<>();
            List<String> silk = new ArrayList<>();
            boolean bonus = false;
            int min = 1;
            int max = 1;
            for (JsonElement poolElement : root.getAsJsonArray("pools")) {
                JsonObject pool = poolElement.getAsJsonObject();
                String json = pool.toString();
                boolean isPlain = json.contains("minecraft:inverted") || !json.contains("silk_touch");
                collectItems(pool, isPlain ? plain : silk);
                if (isPlain) {
                    if (json.contains("apply_bonus") && json.contains("ore_drops")) bonus = true;
                    int[] count = readCount(pool);
                    if (count != null) {
                        min = count[0];
                        max = count[1];
                    }
                }
            }
            return new LootShape(plain, silk, bonus, min, max);
        } catch (Exception e) {
            info("loot_error_" + id, e.toString());
            return null;
        }
    }

    /** Достаёт min/max из функции set_count, если она есть в пуле. */
    private int[] readCount(JsonElement element) {
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("function") && "minecraft:set_count".equals(object.get("function").getAsString())
                    && object.has("count") && object.get("count").isJsonObject()) {
                JsonObject count = object.getAsJsonObject("count");
                return new int[]{count.get("min").getAsInt(), count.get("max").getAsInt()};
            }
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                int[] found = readCount(entry.getValue());
                if (found != null) return found;
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                int[] found = readCount(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void collectItems(JsonElement element, List<String> out) {
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("type") && object.get("type").getAsString().endsWith(":item")
                    && object.has("name")) {
                out.add(object.get("name").getAsString());
            }
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                if ("name".equals(entry.getKey())) continue;
                collectItems(entry.getValue(), out);
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collectItems(child, out);
        }
    }

    private ResourceLocation smelt(MinecraftServer server, Item raw) {
        Optional<SmeltingRecipe> recipe = server.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SimpleContainer(new ItemStack(raw)), level);
        return recipe
                .map(r -> r.getResultItem(level.registryAccess()))
                .filter(stack -> !stack.isEmpty())
                .map(stack -> ForgeRegistries.ITEMS.getKey(stack.getItem()))
                .orElse(null);
    }
}
