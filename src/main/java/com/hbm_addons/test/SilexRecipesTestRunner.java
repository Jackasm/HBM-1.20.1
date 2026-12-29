package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.SILEXRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.items.machine.ItemSilexMaterial;
import com.hbm.tileentity.machine.TileEntitySILEX;
import com.hbm.util.ResLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Сверка полного каталога оригинала и исполнения рецептов в SILEX. */
public class SilexRecipesTestRunner extends TestRunner {
    public SilexRecipesTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        try {
            int rows = 0;
            try (var stream = getClass().getResourceAsStream("/hbm-tests/silex-recipes.tsv");
                 var reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8))) {
                for (String line : reader.lines().filter(l -> !l.startsWith("#") && !l.isBlank()).toList()) {
                    String[] row = line.split("\t");
                    String label = "recipe_" + rows++;
                    SILEXRecipes.Recipe recipe;
                    if (row[0].startsWith("fluid:")) {
                        String id = row[0].substring(6).split(",")[0];
                        var type = Fluids.fromName(id.toUpperCase(Locale.ROOT));
                        recipe = SILEXRecipes.findFluid(type);
                    } else recipe = SILEXRecipes.findSolid(stack(row[0]));
                    check(label + "_present", recipe != null);
                    if (recipe == null) continue;
                    check(label + "_parameters", recipe.produced() == Integer.parseInt(row[1])
                            && recipe.consumed() == Integer.parseInt(row[2])
                            && recipe.wavelength().ordinal() == Integer.parseInt(row[3]));
                    String[] outputs = row[4].split(";");
                    boolean same = outputs.length == recipe.outputs().size();
                    int total = 0;
                    for (int i = 0; i < outputs.length && i < recipe.outputs().size(); i++) {
                        String[] fields = outputs[i].split(",");
                        var out = recipe.outputs().get(i);
                        same &= equivalent(out.stack(), stack(outputs[i])) && out.weight() == Integer.parseInt(fields[3]);
                        total += Integer.parseInt(fields[3]);
                    }
                    check(label + "_products_and_weights", same);
                    boolean selection = true;
                    int cursor = 0;
                    for (String out : outputs) {
                        int weight = Integer.parseInt(out.split(",")[3]);
                        for (int n = 0; n < weight; n++) selection &= equivalent(recipe.select(cursor++), stack(out));
                    }
                    check(label + "_weighted_selection", selection && cursor == total
                            && equivalent(recipe.select(-1), recipe.select(total - 1)));
                    if (!row[0].startsWith("fluid:")) {
                        ItemStack named = stack(row[0]);
                        named.setHoverName(net.minecraft.network.chat.Component.literal("SILEX test"));
                        check(label + "_extra_nbt_ignored", SILEXRecipes.findSolid(named) == recipe);
                    }
                }
            }
            check("full_catalog_count", rows == 295 && SILEXRecipes.recipes().size() == rows);
            assets();
            aliases();
            variants();
            processing();
            metric("reference_recipes", rows);
            metric("checks", checks.size());
            finish(checks.stream().allMatch(c -> c.pass));
        } catch (Exception e) {
            e.printStackTrace(); check("exception_" + e.getClass().getSimpleName(), false); finish(false);
        }
        return true;
    }

    private ItemStack stack(String definition) {
        String[] fields = definition.split(",");
        var id = ResLocation.parse(fields[0]);
        if (!ForgeRegistries.ITEMS.containsKey(id)) throw new IllegalArgumentException("Нет предмета " + id);
        return ItemSilexMaterial.stack(ForgeRegistries.ITEMS.getValue(id), Integer.parseInt(fields[1]), Integer.parseInt(fields[2]));
    }

    private boolean equivalent(ItemStack actual, ItemStack expected) {
        return actual.is(expected.getItem()) && actual.getCount() == expected.getCount()
                && ItemSilexMaterial.variant(actual) == ItemSilexMaterial.variant(expected);
    }

    private void assets() throws Exception {
        int count = 0;
        try (var input = getClass().getResourceAsStream("/hbm-tests/silex-assets.tsv");
             var reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(input), StandardCharsets.UTF_8))) {
            for (String line : reader.lines().filter(l -> !l.startsWith("#") && !l.isBlank()).toList()) {
                    String[] row = line.split("\t");
                try (var image = getClass().getResourceAsStream("/assets/hbm/" + row[0])) {
                    byte[] bytes = Objects.requireNonNull(image).readAllBytes();
                    String sha = HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
                    check("source_asset_" + count++, sha.equals(row[2]));
                }
            }
        }
        check("original_png_count", count == 45);
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            if (!(item instanceof ItemSilexMaterial material)) continue;
            String path = ForgeRegistries.ITEMS.getKey(item).getPath();
            try (var input = getClass().getResourceAsStream("/assets/hbm/models/item/" + path + ".json")) {
                var model = com.google.gson.JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(input), StandardCharsets.UTF_8)).getAsJsonObject();
                boolean valid = true;
                if (path.startsWith("rbmk_pellet_")) {
                    valid = model.getAsJsonArray("overrides").size() == material.variants();
                    for (int variant = 0; variant < material.variants(); variant++) {
                        try (var child = getClass().getResourceAsStream("/assets/hbm/models/item/" + path + "_stage_" + variant + ".json")) {
                            var childModel = com.google.gson.JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(child), StandardCharsets.UTF_8)).getAsJsonObject();
                            var textures = childModel.getAsJsonObject("textures");
                            valid &= textures.get("layer1").getAsString().endsWith("_e" + variant % 5);
                            valid &= textures.has("layer2") == (variant >= 5);
                        }
                    }
                }
                check("material_model_" + path, valid);
            }
            for (String lang : new String[]{"en_us", "ru_ru"}) {
                try (var input = getClass().getResourceAsStream("/assets/hbm/lang/" + lang + ".json")) {
                    var translations = com.google.gson.JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(input), StandardCharsets.UTF_8)).getAsJsonObject();
                    check("material_name_" + lang + "_" + path, translations.has(item.getDescriptionId())
                            && !translations.get(item.getDescriptionId()).getAsString().equals(path));
                }
            }
        }
        metric("original_png_assets", count);
    }

    private void aliases() {
        check("uranium_dust_alias", SILEXRecipes.findSolid(new ItemStack(ModItems.POWDER_URANIUM.get()))
                == SILEXRecipes.findSolid(new ItemStack(ModItems.INGOT_URANIUM.get())));
        check("plutonium_dust_alias", SILEXRecipes.findSolid(new ItemStack(ModItems.POWDER_PLUTONIUM.get()))
                == SILEXRecipes.findSolid(new ItemStack(ModItems.INGOT_PLUTONIUM.get())));
        check("australium_dust_alias", SILEXRecipes.findSolid(new ItemStack(ModItems.POWDER_AUSTRALIUM.get()))
                == SILEXRecipes.findSolid(new ItemStack(ModItems.INGOT_AUSTRALIUM.get())));
        check("lapis_dust_alias", SILEXRecipes.findSolid(new ItemStack(ModItems.POWDER_LAPIS.get()))
                == SILEXRecipes.findSolid(new ItemStack(Items.LAPIS_LAZULI)));
        check("uf6_alias", SILEXRecipes.findFluid(Fluids.UF6.get()) == SILEXRecipes.findSolid(new ItemStack(ModItems.INGOT_URANIUM.get())));
        check("puf6_alias", SILEXRecipes.findFluid(Fluids.PUF6.get()) == SILEXRecipes.findSolid(new ItemStack(ModItems.INGOT_PLUTONIUM.get())));
        check("fluid_types", SILEXRecipes.fluidTypes().size() == 6);
        check("peroxide_not_feedstock", SILEXRecipes.findFluid(Fluids.PEROXIDE.get()) == null);
        check("fluid_icon_not_solid", SILEXRecipes.findSolid(SILEXRecipes.findFluid(Fluids.DEATH.get()).input()) == null);
        check("non_recipe", SILEXRecipes.findSolid(new ItemStack(Items.DIRT)) == null);
        check("empty_input", SILEXRecipes.findSolid(ItemStack.EMPTY) == null);
        int tiny = 0;
        for (var recipe : SILEXRecipes.recipes()) {
            String path = ForgeRegistries.ITEMS.getKey(recipe.input().getItem()).getPath();
            if (!path.startsWith("nuclear_waste_") || path.endsWith("tiny")) continue;
            var small = ForgeRegistries.ITEMS.getValue(ResLocation.ResLocation(path + "_tiny"));
            var tinyRecipe = SILEXRecipes.findSolid(ItemSilexMaterial.stack(small, 1, ItemSilexMaterial.variant(recipe.input())));
            check("tiny_waste_" + tiny++, tinyRecipe != null && tinyRecipe.produced() == 100
                    && tinyRecipe.consumed() == recipe.consumed()
                    && tinyRecipe.wavelength() == recipe.wavelength() && tinyRecipe.outputs().equals(recipe.outputs()));
        }
        metric("tiny_waste_recipes", tiny);
    }

    private void variants() {
        int items = 0, variants = 0;
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            if (!(item instanceof ItemSilexMaterial material)) continue;
            items++;
            for (int meta = 0; meta < material.variants(); meta++) {
                ItemStack stack = ItemSilexMaterial.stack(item, 1, meta);
                check("variant_nbt_" + variants++, equivalent(stack, ItemStack.of(stack.save(new CompoundTag())))) ;
                if (SILEXRecipes.findSolid(stack) != null)
                    check("material_hazards_" + variants, !HazardSystem.getHazardsFromStack(stack).isEmpty());
            }
        }
        check("material_count", items == 36);
        check("persistent_pellet", ModItems.RBMK_PELLET_UEU.get().hasCustomEntity(new ItemStack(ModItems.RBMK_PELLET_UEU.get())));
        check("persistent_long_waste", ModItems.NUCLEAR_WASTE_LONG.get().getEntityLifespan(new ItemStack(ModItems.NUCLEAR_WASTE_LONG.get()), level) == Integer.MAX_VALUE);
        check("short_waste_vanilla_entity", !ModItems.NUCLEAR_WASTE_SHORT.get().hasCustomEntity(new ItemStack(ModItems.NUCLEAR_WASTE_SHORT.get())));
        check("invalid_variant_rejected", SILEXRecipes.findSolid(ItemSilexMaterial.stack(ModItems.RBMK_PELLET_UEU.get(), 1, 10)) == null);
        ItemStack fresh = ItemSilexMaterial.stack(ModItems.RBMK_PELLET_UEU.get(), 1, 0);
        ItemStack depleted = ItemSilexMaterial.stack(ModItems.RBMK_PELLET_UEU.get(), 1, 4);
        ItemStack poisoned = ItemSilexMaterial.stack(ModItems.RBMK_PELLET_UEU.get(), 1, 9);
        check("pellet_radiation_fresh", Math.abs(radiation(fresh) - com.hbm.hazard.HazardRegistration.u * com.hbm.hazard.HazardRegistration.billet) < 0.001F);
        check("pellet_radiation_depleted", radiation(depleted) > radiation(fresh));
        check("pellet_radiation_xenon", Math.abs(radiation(poisoned) - radiation(depleted)
                - com.hbm.hazard.HazardRegistration.xe135 * com.hbm.hazard.HazardRegistration.nugget) < 0.01F);
        metric("new_material_items", items); metric("material_variants", variants);
    }

    private float radiation(ItemStack stack) {
        return (float) HazardSystem.getHazardsFromStack(stack).stream().filter(e -> e.getType() == HazardRegistry.RADIATION)
                .mapToDouble(e -> HazardModifier.evalAllModifiers(stack, null, e.getBaseLevel(), e.getMods())).sum();
    }

    private TileEntitySILEX machine() {
        TileEntitySILEX tile = new TileEntitySILEX(new BlockPos(0, 200, 0), ModBlocks.MACHINE_SILEX.get().defaultBlockState());
        tile.setLevel(level);
        return tile;
    }

    private int outputCount(TileEntitySILEX tile) {
        int count = 0;
        for (int slot = 4; slot < 11; slot++) count += tile.inventory.getStackInSlot(slot).getCount();
        return count;
    }

    private void processing() {
        TileEntitySILEX tile = machine();
        tile.tank.setFill(900);
        tile.inventory.setStackInSlot(0, new ItemStack(ModItems.INGOT_URANIUM.get()));
        for (int i = 0; i < 30; i++) tile.tick();
        check("solid_dissolves_once", tile.inventory.getStackInSlot(0).isEmpty() && tile.tank.getFill() == 0 && tile.fill == 900);
        check("no_laser_no_output", outputCount(tile) == 0);
        tile.acceptLaser(EnumWavelengths.IR); tile.tick();
        check("weak_laser_no_output", tile.progress == 0 && tile.fill == 900);
        for (int i = 0; i < 10; i++) { tile.acceptLaser(EnumWavelengths.VISIBLE); tile.tick(); }
        CompoundTag saved = tile.saveWithFullMetadata();
        TileEntitySILEX restored = machine(); restored.load(saved);
        check("material_nbt_restored", restored.fill == tile.fill && restored.progress == tile.progress
                && ItemStack.isSameItemSameTags(restored.currentMaterial, tile.currentMaterial));
        for (int i = 0; i < 300; i++) { restored.acceptLaser(EnumWavelengths.GAMMA); restored.tick(); }
        check("solid_output_budget", restored.fill == 0 && outputCount(restored) == 9 && restored.currentMaterial.isEmpty());
        TileEntitySILEX full = machine();
        full.currentMaterial = new ItemStack(ModItems.INGOT_URANIUM.get()); full.fill = 100;
        full.inventory.setStackInSlot(4, new ItemStack(Items.COBBLESTONE, 64));
        for (int i = 5; i < 11; i++) full.inventory.setStackInSlot(i, new ItemStack(Items.COBBLESTONE, 64));
        full.acceptLaser(EnumWavelengths.GAMMA); full.tick();
        check("blocked_output_no_consumption", full.fill == 100 && full.progress == 0);
        TileEntitySILEX fluid = machine(); fluid.tank.setType(Fluids.FULLERENE.get()); fluid.tank.setFill(1000);
        for (int i = 0; i < 100; i++) { fluid.acceptLaser(EnumWavelengths.GAMMA); fluid.tick(); }
        check("fluid_output_budget", fluid.tank.getFill() == 0 && fluid.fill == 0 && outputCount(fluid) == 1);
        check("fullerene_product_variant", fluid.inventory.getStackInSlot(5).is(ModItems.POWDER_ASH.get())
                && ItemSilexMaterial.variant(fluid.inventory.getStackInSlot(5)) == 5);
        TileEntitySILEX mix = machine(); mix.currentMaterial = new ItemStack(ModItems.INGOT_URANIUM.get()); mix.fill = 100;
        mix.tank.setType(Fluids.DEATH.get()); mix.tank.setFill(1000); mix.tick();
        check("different_material_not_mixed", mix.fill == 100 && mix.tank.getFill() == 1000);
    }
}
