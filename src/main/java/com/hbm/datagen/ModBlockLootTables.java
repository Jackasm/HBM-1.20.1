package com.hbm.datagen;

import com.hbm.blocks.ModBlocks;
import net.minecraft.advancements.critereon.*;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ModBlockLootTables extends BlockLootSubProvider {
    public ModBlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {

        for (Map.Entry<RegistryObject<Block>, LootInfo> entry : ModBlocks.BLOCK_LOOT.entrySet()) {
            Block block = entry.getKey().get();
            LootInfo info = entry.getValue();

            // У конвейера нет BlockItem: и шёлк, и обычный инструмент возвращают секцию.
            if (block instanceof com.hbm.blocks.network.BlockConveyor conveyor) {
                add(block, createSingleItemTable(conveyor.material()));
                continue;
            }
            if (block == ModBlocks.PINK_SLAB.get()) {
                add(block, createSlabItemTable(block));
                continue;
            }
            if (block == ModBlocks.REINFORCED_GLASS.get() || block == ModBlocks.REINFORCED_GLASS_PANE.get()) {
                add(block, createSilkTouchOnlyTable(block));
                continue;
            }
            // Как у ванильных дверей: лут только из нижней половины.
            if (block instanceof net.minecraft.world.level.block.DoorBlock) {
                add(block, createDoorTable(block));
                continue;
            }
            switch (info.getType()) {
                case SELF -> dropSelf(block);
                case ITEM -> {
                    // Все добываемые руды должны отдавать собственный блок с Silk Touch.
                    var id = ForgeRegistries.BLOCKS.getKey(block);
                    if (id != null && id.getPath().startsWith("ore_")) {
                        add(block, createSilkTouchItemDrops(block, info.getDropItem(), info.getMinCount(), info.getMaxCount()));
                    } else {
                        add(block, createItemDrops(info.getDropItem(), info.getMinCount(), info.getMaxCount()));
                    }
                }
                case ITEM_SILK -> add(block, createSilkTouchItemDrops(block, info.getDropItem(), info.getMinCount(), info.getMaxCount()));
                case OTHER_BLOCK -> add(block, createOtherBlockDrops(info.getSelfDropBlock()));
                case CUSTOM -> {}
            }
        }

    }

    protected LootTable.Builder createItemDrops(Supplier<Item> itemSupplier, int min, int max) {
        Item item = itemSupplier.get();
        var drop = LootItem.lootTableItem(item)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
        if (isRawMaterial(item)) {
            drop.apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE));
        }
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(drop.when(hasNoSilkTouch())));
    }

    protected LootTable.Builder createSilkTouchItemDrops(Block block, Supplier<Item> itemSupplier, int min, int max) {
        Item item = itemSupplier.get();
        var plainDrop = LootItem.lootTableItem(item)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
        // Удача на raw-рудах: в 1.7.10 BlockOre считал quantityDroppedWithBonus, при порте это потерялось.
        // Формула ванильная — множитель 1..(fortune+1), как у руд с raw-дропом в 1.20.1.
        if (isRawMaterial(item)) {
            plainDrop.apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE));
        }
        return LootTable.lootTable()
                // Пул для шёлкового касания (дропает блок)
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(block)
                                .apply(ApplyExplosionDecay.explosionDecay())
                                .when(hasSilkTouch())))
                // Пул для обычного дропа (предмет)
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(plainDrop
                                .apply(ApplyExplosionDecay.explosionDecay())
                                .when(hasNoSilkTouch())));
    }

    /** Raw-материал — то, что в 1.20.1 падает из руды: на нём работает удача. */
    private boolean isRawMaterial(Item item) {
        net.minecraft.resources.ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        // Колтановый фрагмент — обычная добыча руды; в эталоне на неё действует Удача.
        return id != null && (id.getPath().startsWith("raw_")
                || item == com.hbm.items.ModItems.FRAGMENT_COLTAN.get());
    }

    protected LootTable.Builder createOtherBlockDrops(Block dropBlock) {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(dropBlock)
                                .apply(ApplyExplosionDecay.explosionDecay())));
    }

    // Условие: нет шелкового касания
    protected LootItemCondition.Builder hasNoSilkTouch() {
        return MatchTool.toolMatches(ItemPredicate.Builder.item()
                .hasEnchantment(new EnchantmentPredicate(Enchantments.SILK_TOUCH, MinMaxBounds.Ints.atLeast(1)))).invert();
    }

    protected LootItemCondition.Builder hasSilkTouch() {
        return MatchTool.toolMatches(ItemPredicate.Builder.item()
                .hasEnchantment(new EnchantmentPredicate(Enchantments.SILK_TOUCH, MinMaxBounds.Ints.atLeast(1))));
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream()
                .map(RegistryObject::get)
                .collect(Collectors.toList());
    }

}