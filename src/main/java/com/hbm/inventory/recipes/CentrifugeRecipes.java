package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.common.TagStack;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.util.HBMEnums;
import com.hbm.util.ItemStackUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

import static com.hbm.util.ResLocation.ResLocation;

public class CentrifugeRecipes {

    public static HashMap<AStack, ItemStack[]> recipes = new HashMap<>();

    public static void register() {

        boolean lbs = GeneralConfig.ENABLE_LBSM && GeneralConfig.enableLBSMSimpleCentrifugeValue;

        recipes.put(new ComparableStack(ModItems.RARE_EARTH_CHUNK.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_COBALT_TINY.get(), 2),
                new ItemStack(ModItems.POWDER_BORON_TINY.get(), 2),
                new ItemStack(ModItems.POWDER_NIOBIUM_TINY.get(), 2),
                new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 3) });

        recipes.put(new ComparableStack(Items.COAL_ORE), new ItemStack[] {
                new ItemStack(ModItems.POWDER_COAL.get(), 2),
                new ItemStack(ModItems.POWDER_COAL.get(), 2),
                new ItemStack(ModItems.POWDER_COAL.get(), 2),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModBlocks.ORE_LIGNITE.get().asItem()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_LIGNITE.get(), 2),
                new ItemStack(ModItems.POWDER_LIGNITE.get(), 2),
                new ItemStack(ModItems.POWDER_LIGNITE.get(), 2),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(Items.IRON_ORE), new ItemStack[] {
                new ItemStack(ModItems.POWDER_IRON.get(), 1),
                new ItemStack(ModItems.POWDER_IRON.get(), 1),
                new ItemStack(ModItems.POWDER_IRON.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(Items.GOLD_ORE), new ItemStack[] {
                lbs ? new ItemStack(ModItems.POWDER_GOLD.get(), 2) : new ItemStack(ModItems.POWDER_GOLD.get(), 1),
                new ItemStack(ModItems.POWDER_GOLD.get(), 1),
                lbs ? new ItemStack(ModItems.NUGGET_BISMUTH.get(), 1) : new ItemStack(ModItems.POWDER_GOLD.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(Items.DIAMOND_ORE), new ItemStack[] {
                new ItemStack(ModItems.POWDER_DIAMOND.get(), 1),
                new ItemStack(ModItems.POWDER_DIAMOND.get(), 1),
                new ItemStack(ModItems.POWDER_DIAMOND.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(Items.EMERALD_ORE), new ItemStack[] {
                new ItemStack(ModItems.POWDER_EMERALD.get(), 1),
                new ItemStack(ModItems.POWDER_EMERALD.get(), 1),
                new ItemStack(ModItems.POWDER_EMERALD.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_TITANIUM.get()), new ItemStack[] {
                lbs ? new ItemStack(ModItems.POWDER_TITANIUM.get(), 2) : new ItemStack(ModItems.POWDER_TITANIUM.get(), 1),
                lbs ? new ItemStack(ModItems.POWDER_TITANIUM.get(), 2) : new ItemStack(ModItems.POWDER_TITANIUM.get(), 1),
                new ItemStack(ModItems.POWDER_IRON.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(Items.NETHER_QUARTZ_ORE), new ItemStack[] {
                new ItemStack(ModItems.POWDER_QUARTZ.get(), 1),
                new ItemStack(ModItems.POWDER_QUARTZ.get(), 1),
                new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1),
                new ItemStack(Blocks.NETHERRACK, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_TUNGSTEN.get()), new ItemStack[] {
                lbs ? new ItemStack(ModItems.POWDER_TUNGSTEN.get(), 2) : new ItemStack(ModItems.POWDER_TUNGSTEN.get(), 1),
                new ItemStack(ModItems.POWDER_TUNGSTEN.get(), 1),
                new ItemStack(ModItems.POWDER_IRON.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(Items.COPPER_ORE), new ItemStack[] {
                lbs ? new ItemStack(ModItems.POWDER_COPPER.get(), 2) : new ItemStack(ModItems.POWDER_COPPER.get(), 1),
                new ItemStack(ModItems.POWDER_COPPER.get(), 1),
                new ItemStack(ModItems.POWDER_GOLD.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_ALUMINIUM.get()), new ItemStack[] {
                new ItemStack(ModItems.CHUNK_ORE_CRYOLITE.get(), 2),
                new ItemStack(ModItems.POWDER_TITANIUM.get(), 1),
                new ItemStack(ModItems.POWDER_IRON.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_LEAD.get()), new ItemStack[] {
                lbs ? new ItemStack(ModItems.POWDER_LEAD.get(), 2) : new ItemStack(ModItems.POWDER_LEAD.get(), 1),
                lbs ? new ItemStack(ModItems.NUGGET_BISMUTH.get(), 1) : new ItemStack(ModItems.POWDER_LEAD.get(), 1),
                new ItemStack(ModItems.POWDER_GOLD.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_SCHRABIDIUM.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 1),
                new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 1),
                new ItemStack(ModItems.NUGGET_SOLINIUM.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_RARE.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_DESH_MIX.get(), 1),
                new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 1),
                new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_PLUTONIUM.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_PLUTONIUM.get(), 1),
                new ItemStack(ModItems.POWDER_PLUTONIUM.get(), 1),
                new ItemStack(ModItems.NUGGET_POLONIUM.get(), 3),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_URANIUM.get()), new ItemStack[] {
                lbs ? new ItemStack(ModItems.POWDER_URANIUM.get(), 2) : new ItemStack(ModItems.POWDER_URANIUM.get(), 1),
                lbs ? new ItemStack(ModItems.NUGGET_TECHNETIUM.get(), 2) : new ItemStack(ModItems.POWDER_URANIUM.get(), 1),
                lbs ? new ItemStack(ModItems.NUGGET_RA226.get(), 2) : new ItemStack(ModItems.NUGGET_RA226.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_THORIUM.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_THORIUM.get(), 1),
                new ItemStack(ModItems.POWDER_THORIUM.get(), 1),
                new ItemStack(ModItems.POWDER_URANIUM.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_BERYLLIUM.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_BERYLLIUM.get(), 1),
                new ItemStack(ModItems.POWDER_BERYLLIUM.get(), 1),
                new ItemStack(ModItems.POWDER_EMERALD.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.ORE_FLUORITE.get()), new ItemStack[] {
                new ItemStack(ModItems.FLUORITE.get(), 3),
                new ItemStack(ModItems.FLUORITE.get(), 3),
                new ItemStack(ModItems.GEM_SODALITE.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(Items.REDSTONE_ORE), new ItemStack[] {
                new ItemStack(Items.REDSTONE, 3),
                new ItemStack(Items.REDSTONE, 3),
                lbs ? new ItemStack(ModItems.INGOT_MERCURY.get(), 3) : new ItemStack(ModItems.INGOT_MERCURY.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModBlocks.ORE_TIKITE.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_PLUTONIUM.get(), 1),
                new ItemStack(ModItems.POWDER_COBALT.get(), 2),
                new ItemStack(ModItems.POWDER_NIOBIUM.get(), 2),
                new ItemStack(Blocks.END_STONE, 1) });

        recipes.put(new ComparableStack(Items.LAPIS_ORE), new ItemStack[] {
                new ItemStack(ModItems.POWDER_LAPIS.get(), 6),
                new ItemStack(ModItems.POWDER_COBALT_TINY.get(), 1),
                new ItemStack(ModItems.GEM_SODALITE.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModBlocks.BLOCK_EUPHEMIUM_CLUSTER.get()), new ItemStack[] {
                new ItemStack(ModItems.NUGGET_EUPHEMIUM.get(), 7),
                new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 4),
                new ItemStack(ModItems.INGOT_STARMETAL.get(), 2),
                new ItemStack(ModItems.NUGGET_SOLINIUM.get(), 2) });

        recipes.put(new ComparableStack(ModBlocks.ORE_NETHER_FIRE.get()), new ItemStack[] {
                new ItemStack(Items.BLAZE_POWDER, 2),
                new ItemStack(ModItems.POWDER_RED_PHOSPHORUS.get(), 2),
                new ItemStack(ModItems.INGOT_PHOSPHORUS.get()),
                new ItemStack(Blocks.NETHERRACK) });

        recipes.put(new ComparableStack(ModItems.ORE_COBALT.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_COBALT.get(), 2),
                new ItemStack(ModItems.POWDER_IRON.get(), 1),
                new ItemStack(ModItems.POWDER_COPPER.get(), 1),
                new ItemStack(Blocks.GRAVEL, 1) });

        recipes.put(new ComparableStack(ModItems.POWDER_TEKTITE.get()), new ItemStack[] {
                new ItemStack(ModItems.POWDER_METEORITE_TINY.get(), 1),
                new ItemStack(ModItems.POWDER_PALEOGENITE_TINY.get(), 1),
                new ItemStack(ModItems.POWDER_METEORITE_TINY.get(), 1),
                new ItemStack(ModItems.DUST.get(), 6) });

        recipes.put(new ComparableStack(ModBlocks.BLOCK_SLAG.get()), new ItemStack[] {
                new ItemStack(Blocks.GRAVEL, 1),
                new ItemStack(ModItems.POWDER_RED_PHOSPHORUS.get(), 1),
                new ItemStack(ModItems.POWDER_CALCIUM.get()),
                new ItemStack(ModItems.DUST.get()) });

        recipes.put(new ComparableStack(ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), HBMEnums.EnumAshType.COAL)), new ItemStack[] {
                new ItemStack(ModItems.POWDER_COAL_TINY.get(), 2),
                new ItemStack(ModItems.POWDER_BORON_TINY.get(), 1),
                new ItemStack(ModItems.DUST_TINY.get(), 6)});

        // Current HBM bedrock ore processing: six ore types and their new processing grades.
        for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.BASE, type)), new ItemStack[] {ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY, type), new ItemStack(Blocks.GRAVEL)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.BASE_ROASTED, type)), new ItemStack[] {ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY, type), new ItemStack(Blocks.GRAVEL)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.BASE_WASHED, type)), new ItemStack[] {ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY, type), ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY, type), new ItemStack(Blocks.GRAVEL)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_SULFURIC, type)), new ItemStack[] {ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_NOSULFURIC, type, 2), ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_BYPRODUCT, type, 2)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_SOLVENT, type)), new ItemStack[] {ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_NOSOLVENT, type, 2), ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_BYPRODUCT, type, 2), ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_BYPRODUCT, type, 2)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_RAD, type)), new ItemStack[] {ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_NORAD, type, 2), ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_BYPRODUCT, type, 2), ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_BYPRODUCT, type, 2), ItemBedrockOreNew.make(BedrockOreGrade.RAD_BYPRODUCT, type, 2)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary2, 1)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_ROASTED, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary2, 1)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_NOSULFURIC, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary2, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_NOSOLVENT, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary2, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_NORAD, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary2, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_FIRST, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary2, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.PRIMARY_SECOND, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.primary1, 1), ItemBedrockOreNew.extract(type.primary2, 1), ItemBedrockOreNew.extract(type.primary2, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SULFURIC_WASHED, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.byproductAcid1, 1), ItemBedrockOreNew.extract(type.byproductAcid2, 1), ItemBedrockOreNew.extract(type.byproductAcid3, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.SOLVENT_WASHED, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.byproductSolvent1, 1), ItemBedrockOreNew.extract(type.byproductSolvent2, 1), ItemBedrockOreNew.extract(type.byproductSolvent3, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
            recipes.put(new ComparableStack(ItemBedrockOreNew.make(BedrockOreGrade.RAD_WASHED, type)), new ItemStack[] {ItemBedrockOreNew.extract(type.byproductRad1, 1), ItemBedrockOreNew.extract(type.byproductRad2, 1), ItemBedrockOreNew.extract(type.byproductRad3, 1), ItemBedrockOreNew.make(BedrockOreGrade.CRUMBS, type)});
        }

        TagKey<Item> oreCertusQuartz = TagKey.create(Registries.ITEM, ResLocation("forge", "ores/certus_quartz"));
        TagKey<Item> crystalCertusQuartz = TagKey.create(Registries.ITEM, ResLocation("forge", "crystals/certus_quartz"));

        List<ItemStack> quartz = Objects.requireNonNull(ForgeRegistries.ITEMS.tags()).getTag(crystalCertusQuartz).stream()
                .map(ItemStack::new)
                .toList();

        if (!quartz.isEmpty()) {
            ItemStack qItem = quartz.get(0).copy();
            qItem.setCount(2);

            recipes.put(new TagStack(oreCertusQuartz, 1), new ItemStack[] {
                    qItem.copy(),
                    qItem.copy(),
                    qItem.copy(),
                    qItem.copy()
            });
        }

        recipes.put(new ComparableStack(Items.BLAZE_ROD), new ItemStack[] {new ItemStack(Items.BLAZE_POWDER, 1), new ItemStack(Items.BLAZE_POWDER, 1), new ItemStack(ModItems.POWDER_RED_PHOSPHORUS.get(), 1), new ItemStack(ModItems.POWDER_RED_PHOSPHORUS.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_COAL.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_COAL.get(), 3), new ItemStack(ModItems.POWDER_COAL.get(), 3), new ItemStack(ModItems.POWDER_COAL.get(), 3), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_IRON.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_IRON.get(), 2), new ItemStack(ModItems.POWDER_IRON.get(), 2), new ItemStack(ModItems.POWDER_TITANIUM.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_GOLD.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_GOLD.get(), 2), new ItemStack(ModItems.POWDER_GOLD.get(), 2), new ItemStack(ModItems.INGOT_MERCURY.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_REDSTONE.get()), new ItemStack[] { new ItemStack(Items.REDSTONE, 3), new ItemStack(Items.REDSTONE, 3), new ItemStack(Items.REDSTONE, 3), new ItemStack(ModItems.INGOT_MERCURY.get(), 3) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_LAPIS.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_LAPIS.get(), 4), new ItemStack(ModItems.POWDER_LAPIS.get(), 4), new ItemStack(ModItems.POWDER_COBALT.get(), 1), new ItemStack(ModItems.GEM_SODALITE.get(), 2) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_DIAMOND.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_DIAMOND.get(), 1), new ItemStack(ModItems.POWDER_DIAMOND.get(), 1), new ItemStack(ModItems.POWDER_DIAMOND.get(), 1), new ItemStack(ModItems.POWDER_DIAMOND.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_URANIUM.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_URANIUM.get(), 2), new ItemStack(ModItems.POWDER_URANIUM.get(), 2), new ItemStack(ModItems.NUGGET_RA226.get(), 2), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_THORIUM.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_THORIUM.get(), 2), new ItemStack(ModItems.POWDER_THORIUM.get(), 2), new ItemStack(ModItems.POWDER_URANIUM.get(), 1), new ItemStack(ModItems.NUGGET_RA226.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_PLUTONIUM.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_PLUTONIUM.get(), 2), new ItemStack(ModItems.POWDER_PLUTONIUM.get(), 2), new ItemStack(ModItems.POWDER_POLONIUM.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_TITANIUM.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_TITANIUM.get(), 2), new ItemStack(ModItems.POWDER_TITANIUM.get(), 2), new ItemStack(ModItems.POWDER_IRON.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_SULFUR.get()), new ItemStack[] { new ItemStack(ModItems.SULFUR.get(), 4), new ItemStack(ModItems.SULFUR.get(), 4), new ItemStack(ModItems.POWDER_IRON.get(), 1), new ItemStack(ModItems.INGOT_MERCURY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_NITER.get()), new ItemStack[] { new ItemStack(ModItems.NITER.get(), 3), new ItemStack(ModItems.NITER.get(), 3), new ItemStack(ModItems.NITER.get(), 3), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_COPPER.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_COPPER.get(), 2), new ItemStack(ModItems.POWDER_COPPER.get(), 2), new ItemStack(ModItems.SULFUR.get(), 1), new ItemStack(ModItems.POWDER_COBALT_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_TUNGSTEN.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_TUNGSTEN.get(), 2), new ItemStack(ModItems.POWDER_TUNGSTEN.get(), 2), new ItemStack(ModItems.POWDER_IRON.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_ALUMINIUM.get()), new ItemStack[] { new ItemStack(ModItems.CHUNK_ORE_CRYOLITE.get(), 3), new ItemStack(ModItems.POWDER_TITANIUM.get(), 1), new ItemStack(ModItems.POWDER_IRON.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_FLUORITE.get()), new ItemStack[] { new ItemStack(ModItems.FLUORITE.get(), 4), new ItemStack(ModItems.FLUORITE.get(), 4), new ItemStack(ModItems.GEM_SODALITE.get(), 2), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_BERYLLIUM.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_BERYLLIUM.get(), 2), new ItemStack(ModItems.POWDER_BERYLLIUM.get(), 2), new ItemStack(ModItems.POWDER_QUARTZ.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_LEAD.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_LEAD.get(), 2), new ItemStack(ModItems.POWDER_LEAD.get(), 2), new ItemStack(ModItems.POWDER_GOLD.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_SCHRARANIUM.get()), new ItemStack[] { new ItemStack(ModItems.NUGGET_SCHRABIDIUM.get(), 2), new ItemStack(ModItems.NUGGET_SCHRABIDIUM.get(), 2), new ItemStack(ModItems.NUGGET_URANIUM.get(), 2), new ItemStack(ModItems.NUGGET_NEPTUNIUM.get(), 2) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_SCHRABIDIUM.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 2), new ItemStack(ModItems.POWDER_SCHRABIDIUM.get(), 2), new ItemStack(ModItems.POWDER_PLUTONIUM.get(), 1), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_RARE.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_DESH_MIX.get(), 1), new ItemStack(ModItems.POWDER_DESH_MIX.get(), 1), new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 2), new ItemStack(ModItems.NUGGET_ZIRCONIUM.get(), 2) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_PHOSPHORUS.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_RED_PHOSPHORUS.get(), 3), new ItemStack(ModItems.POWDER_RED_PHOSPHORUS.get(), 3), new ItemStack(ModItems.INGOT_PHOSPHORUS.get(), 2), new ItemStack(Items.BLAZE_POWDER, 2) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_TRIXITE.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_PLUTONIUM.get(), 2), new ItemStack(ModItems.POWDER_COBALT.get(), 3), new ItemStack(ModItems.POWDER_NIOBIUM.get(), 2), new ItemStack(ModItems.POWDER_NITAN_MIX.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_LITHIUM.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_LITHIUM.get(), 2), new ItemStack(ModItems.POWDER_LITHIUM.get(), 2), new ItemStack(ModItems.POWDER_QUARTZ.get(), 1), new ItemStack(ModItems.FLUORITE.get(), 1) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_STARMETAL.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_DURA_STEEL.get(), 3), new ItemStack(ModItems.POWDER_COBALT.get(), 3), new ItemStack(ModItems.POWDER_ASTATINE.get(), 2), new ItemStack(ModItems.INGOT_MERCURY.get(), 5) });
        recipes.put(new ComparableStack(ModItems.CRYSTAL_COBALT.get()), new ItemStack[] { new ItemStack(ModItems.POWDER_COBALT.get(), 2), new ItemStack(ModItems.POWDER_IRON.get(), 3), new ItemStack(ModItems.POWDER_COPPER.get(), 3), new ItemStack(ModItems.POWDER_LITHIUM_TINY.get(), 1) });

        registerDeepslateOreAliases();
        registerRawOreAliases();
        OreClusterRecipes.forEachAlias(CentrifugeRecipes::addOreAlias);
    }

    // Сланцевые варианты наследуют зарегистрированный рецепт обычной руды.
    // Если обычная руда не перерабатывается, новый рецепт не создаём.
    private static void registerDeepslateOreAliases() {
        addOreAlias(Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE);
        addOreAlias(Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE);
        addOreAlias(Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE);
        addOreAlias(Items.DIAMOND_ORE, Items.DEEPSLATE_DIAMOND_ORE);
        addOreAlias(Items.EMERALD_ORE, Items.DEEPSLATE_EMERALD_ORE);
        addOreAlias(Items.REDSTONE_ORE, Items.DEEPSLATE_REDSTONE_ORE);
        addOreAlias(Items.LAPIS_ORE, Items.DEEPSLATE_LAPIS_ORE);
        addOreAlias(Items.COAL_ORE, Items.DEEPSLATE_COAL_ORE);
        addOreAlias(ModBlocks.ORE_ALUMINIUM.get().asItem(), ModBlocks.ORE_ALUMINIUM_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_TITANIUM.get().asItem(), ModBlocks.ORE_TITANIUM_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_SULFUR.get().asItem(), ModBlocks.ORE_SULFUR_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_ASBESTOS.get().asItem(), ModBlocks.ORE_ASBESTOS_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_FLUORITE.get().asItem(), ModBlocks.ORE_FLUORITE_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_NITER.get().asItem(), ModBlocks.ORE_NITER_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_TUNGSTEN.get().asItem(), ModBlocks.ORE_TUNGSTEN_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_LEAD.get().asItem(), ModBlocks.ORE_LEAD_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_LIGNITE.get().asItem(), ModBlocks.ORE_LIGNITE_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_BERYLLIUM.get().asItem(), ModBlocks.ORE_BERYLLIUM_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_RARE.get().asItem(), ModBlocks.ORE_RARE_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_CINNABAR.get().asItem(), ModBlocks.ORE_CINNABAR_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_COBALT.get().asItem(), ModBlocks.ORE_COBALT_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_URANIUM.get().asItem(), ModBlocks.ORE_URANIUM_DEEPSLATE.get().asItem());
        addOreAlias(ModBlocks.ORE_THORIUM.get().asItem(), ModBlocks.ORE_THORIUM_DEEPSLATE.get().asItem());
    }

    // Сырая руда сохраняет полезные выходы, но вместо породы даёт пыль.
    private static void registerRawOreAliases() {
        addRawOreAlias(Items.IRON_ORE, Items.RAW_IRON);
        addRawOreAlias(Items.GOLD_ORE, Items.RAW_GOLD);
        addRawOreAlias(Items.COPPER_ORE, Items.RAW_COPPER);
        addRawOreAlias(ModItems.ORE_ALUMINIUM.get(), ModItems.RAW_ALUMINIUM.get());
        addRawOreAlias(ModItems.ORE_BERYLLIUM.get(), ModItems.RAW_BERYLLIUM.get());
        addRawOreAlias(ModItems.ORE_COBALT.get(), ModItems.RAW_COBALT.get());
        addRawOreAlias(ModItems.ORE_LEAD.get(), ModItems.RAW_LEAD.get());
        addRawOreAlias(ModItems.ORE_PLUTONIUM.get(), ModItems.RAW_PLUTONIUM.get());
        addRawOreAlias(ModItems.ORE_THORIUM.get(), ModItems.RAW_THORIUM.get());
        addRawOreAlias(ModItems.ORE_TITANIUM.get(), ModItems.RAW_TITANIUM.get());
        addRawOreAlias(ModItems.ORE_TUNGSTEN.get(), ModItems.RAW_TUNGSTEN.get());
        addRawOreAlias(ModItems.ORE_URANIUM.get(), ModItems.RAW_URANIUM.get());
        addRawOreAlias(ModItems.ORE_SCHRABIDIUM.get(), ModItems.RAW_SCHRABIDIUM.get());
        addRawOreAlias(ModBlocks.ORE_TIKITE.get().asItem(), ModItems.RAW_TIKITE.get());
    }

    private static void addOreAlias(Item ore, Item alias) {
        ItemStack[] output = recipes.get(new ComparableStack(ore));
        if (output != null) recipes.put(new ComparableStack(alias), copyStackArray(output));
    }

    private static void addRawOreAlias(Item ore, Item raw) {
        ItemStack[] output = copyStackArray(recipes.get(new ComparableStack(ore)));
        if (output == null) return;
        for (int i = 0; i < output.length; i++) {
            ItemStack stack = output[i];
            if (stack != null && (stack.is(Blocks.GRAVEL.asItem()) || stack.is(Blocks.END_STONE.asItem()))) {
                output[i] = new ItemStack(ModItems.DUST.get(), stack.getCount());
            }
        }
        recipes.put(new ComparableStack(raw), output);
    }

    public static List<CentrifugeRecipeWrapper> getAllRecipes() {
        List<CentrifugeRecipeWrapper> list = new ArrayList<>();
        for (Map.Entry<AStack, ItemStack[]> entry : recipes.entrySet()) {
            list.add(new CentrifugeRecipeWrapper(entry.getKey(), entry.getValue()));
        }
        return list;
    }

    public static ItemStack[] getOutput(ItemStack stack) {
        if (stack == null) {
            return null;
        } else {
            stack.getItem();
        }

        ComparableStack comp = new ComparableStack(stack).makeSingular();

        if (recipes.containsKey(comp)) {
            return copyStackArray(recipes.get(comp));
        }

        for (Map.Entry<AStack, ItemStack[]> entry : recipes.entrySet()) {
            if (entry.getKey().matchesRecipe(stack, false)) {
                return copyStackArray(entry.getValue());
            }
        }

        return null;
    }

    private static ItemStack[] copyStackArray(ItemStack[] array) {
        if (array == null) return null;
        ItemStack[] copy = new ItemStack[array.length];
        for (int i = 0; i < array.length; i++) {
            if (array[i] != null) {
                copy[i] = array[i].copy();
            }
        }
        return copy;
    }

    /**
     * Обёртка для рецепта центрифуги (независимо от JEI)
     */
    public static class CentrifugeRecipeWrapper {
        private final AStack input;
        private final ItemStack[] outputs;

        public CentrifugeRecipeWrapper(AStack input, ItemStack[] outputs) {
            this.input = input;
            this.outputs = outputs;
        }

        public AStack getInput() { return input; }
        public List<ItemStack> getOutputs() {
            if (outputs == null) return Collections.emptyList();
            List<ItemStack> result = new ArrayList<>();
            for (ItemStack stack : outputs) {
                if (stack != null && !stack.isEmpty()) {
                    result.add(stack.copy());
                }
            }
            return result;
        }
    }
}
