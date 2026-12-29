package com.hbm.datagen.worldgen.feature;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.datagen.worldgen.feature.config.BedrockOreConfiguration;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import net.minecraft.world.item.ItemStack;
import com.hbm.tileentity.block.TileEntityBedrockOre;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;


public class BedrockOreFeature extends Feature<BedrockOreConfiguration> {

    public BedrockOreFeature(Codec<BedrockOreConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BedrockOreConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource rand = context.random();
        BedrockOreConfiguration config = context.config();

        java.util.List<? extends String> oreList = config.nether()
                ? WorldConfig.bedrockNetherOres.get()
                : WorldConfig.bedrockOverworldOres.get();
        if (oreList.isEmpty()) return false;

        // Шанс генерации
        if (rand.nextInt(config.chance()) != 0) return false;

        // Координата центра (в пределах чанка, но с отступом 3 блока от края)
        int x = origin.getX() + 3 + rand.nextInt(10);
        int z = origin.getZ() + 3 + rand.nextInt(10);

        // Ищем подходящий Y (только на уровне бедрока)
        int y = findBedrockY(level, x, z);
        if (y == -1) return false;

        BlockPos center = new BlockPos(x, y, z);

        ItemStack resource;
        FluidStackHBM boreFluid;
        int tier;
        int color;
        // One deposit generator for all dimensions. The configured list controls
        // which resources contribute to the deposit at these coordinates.
        resource = new ItemStack(ModItems.BEDROCK_ORE_BASE.get());
        net.minecraft.nbt.CompoundTag composition = resource.getOrCreateTag();
        double density = 0;
        int components = 0;
        for (String configured : oreList) {
            String key = configured.trim().toLowerCase(java.util.Locale.ROOT);
            BedrockOreType type = null;
            for (BedrockOreType candidate : BedrockOreType.values()) {
                if (candidate.suffix.equals(key) || candidate.name().equalsIgnoreCase(key)) {
                    type = candidate;
                    break;
                }
            }
            double amount;
            if (type != null) {
                amount = ItemBedrockOreBase.getOreLevel(x, z, type);
                composition.putDouble(type.suffix, amount);
            } else if (key.equals("glowstone") || key.equals("phosphorus") || key.equals("quartz")) {
                // Special Nether resources use the same coordinate-density model.
                // Their processing outputs still need to be wired to the ore chain.
                amount = ItemBedrockOreBase.getSpecialOreLevel(x, z, key);
                composition.putDouble(key, amount);
            } else {
                continue;
            }
            density += amount;
            components++;
        }
        if (components == 0) return false;
        density /= components;
        tier = density > 1.5 ? 4 : density > 1.0 ? 3 : density > 0.75 ? 2 : 1;
        boreFluid = drillingFluid(tier);
        color = 0xD78A16;

        // Эталон создаёт жилу размером до 3×3 на бедроковом слое.
        // Каждая ячейка хранит собственную копию состава и требований к бурению.
        boolean generated = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos orePos = center.offset(dx, 0, dz);
                if (!level.getBlockState(orePos).is(Blocks.BEDROCK)) continue;
                if ((dx != 0 || dz != 0) && !rand.nextBoolean()) continue;

                level.setBlock(orePos, ModBlocks.ORE_BEDROCK.get().defaultBlockState(), 3);
                if (level.getBlockEntity(orePos) instanceof TileEntityBedrockOre te) {
                    te.resource = resource.copy();
                    te.acidRequirement = boreFluid != null ? boreFluid.copy() : null;
                    te.tier = tier;
                    te.color = color;
                    te.shape = rand.nextInt(10);
                    te.setChanged();
                    generated = true;
                }
            }
        }
        if (!generated) return false;

        // Замена окружающих блоков на глубинный камень (только в пределах текущего чанка)
        int chunkMinX = origin.getX();
        int chunkMaxX = origin.getX() + 15;
        int chunkMinZ = origin.getZ();
        int chunkMaxZ = origin.getZ() + 15;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 1; dy <= 6; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);

                    // Проверяем, что блок в пределах текущего чанка
                    if (p.getX() < chunkMinX || p.getX() > chunkMaxX ||
                            p.getZ() < chunkMinZ || p.getZ() > chunkMaxZ) {
                        continue;
                    }

                    if (p.getY() < level.getMinBuildHeight() || p.getY() >= level.getMaxBuildHeight()) {
                        continue;
                    }

                    BlockState state = level.getBlockState(p);
                    if ((dy <= 2 || state.is(Blocks.BEDROCK))
                            && (state.is(Blocks.STONE) || state.is(Blocks.BEDROCK) || (config.nether() && state.is(Blocks.NETHERRACK)))) {
                        level.setBlock(p, (config.nether() ? ModBlocks.STONE_DEPTH_NETHER.get() : ModBlocks.STONE_DEPTH.get()).defaultBlockState(), 3);
                    }
                }
            }
        }
        return true;
    }

    private int findBedrockY(WorldGenLevel level, int x, int z) {
        // Ищем верхний блок бедрока (обычно на -60)
        int minY = level.getMinBuildHeight();
        int maxY = minY + 10;  // проверяем первые 10 блоков от дна
        for (int y = maxY; y >= minY; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos).is(Blocks.BEDROCK)) {
                return y;
            }
        }
        return -1;
    }

    public static FluidStackHBM drillingFluid(int tier) {
        return switch (tier) {
            case 4 -> new FluidStackHBM(Fluids.SOLVENT.get(), 2000);
            case 3 -> new FluidStackHBM(Fluids.SULFURIC_ACID.get(), 1000);
            case 2 -> new FluidStackHBM(Fluids.WATER.get(), 1000);
            default -> null;
        };
    }
}
