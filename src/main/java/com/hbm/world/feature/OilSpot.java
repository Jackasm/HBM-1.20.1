package com.hbm.world.feature;

import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.IPlantable;

public final class OilSpot {
    private OilSpot() {}

    public static void generateOilSpot(Level level, int x, int z, int width, int count) {
        if (level.isClientSide) return;
        for (int i = 0; i < count; i++) {
            int rx = x + (int)(level.random.nextGaussian() * width);
            int rz = z + (int)(level.random.nextGaussian() * width);
            int ry = level.getHeight(Heightmap.Types.WORLD_SURFACE, rx, rz);
            for (int y = ry; y > ry - 4 && y > level.getMinBuildHeight(); y--) {
                BlockPos pos = new BlockPos(rx, y, rz);
                BlockState ground = level.getBlockState(pos);
                Block block = ground.getBlock();
                if (ground.is(ModBlocks.PLANT_FLOWER_CD0.get()) || ground.is(ModBlocks.PLANT_FLOWER_CD1.get())
                        || ground.is(ModBlocks.PLANT_TALL_CD2.get()) || ground.is(ModBlocks.PLANT_TALL_CD3.get())
                        || ground.is(ModBlocks.PLANT_TALL_CD4.get())) continue;
                if (level.getBlockState(pos.below()).isSolidRender(level, pos.below())
                        && !ground.is(ModBlocks.PLANT_DEAD_GENERIC.get()) && !ground.is(ModBlocks.PLANT_DEAD_GRASS.get())
                        && !ground.is(ModBlocks.PLANT_DEAD_FLOWER.get()) && !ground.is(ModBlocks.PLANT_DEAD_BIGFLOWER.get())
                        && !ground.is(ModBlocks.PLANT_DEAD_FERN.get())) {
                    Block replacement = null;
                    if (ground.is(Blocks.GRASS) || ground.is(Blocks.FERN)) {
                        replacement = level.random.nextInt(10) == 0
                            ? (level.getBlockState(pos.above()).is(Blocks.FERN) ? ModBlocks.PLANT_DEAD_FERN.get() : ModBlocks.PLANT_DEAD_GRASS.get())
                            : Blocks.AIR;
                    } else if (block instanceof FlowerBlock) replacement = ModBlocks.PLANT_DEAD_FLOWER.get();
                    else if (block instanceof DoublePlantBlock || ground.is(ModBlocks.PLANT_TALL_WEED.get())) replacement = ModBlocks.PLANT_DEAD_BIGFLOWER.get();
                    else if (block instanceof BushBlock || block instanceof IPlantable) replacement = ModBlocks.PLANT_DEAD_GENERIC.get();
                    if (replacement != null) level.setBlock(pos, replacement.defaultBlockState(), 3);
                }
                Block replacement = null;
                if (ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT))
                    replacement = level.random.nextInt(10) == 0 ? ModBlocks.DIRT_OILY.get() : ModBlocks.DIRT_DEAD.get();
                else if (ground.is(Blocks.RED_SAND)) replacement = ModBlocks.SAND_DIRTY_RED.get();
                else if (ground.is(Blocks.SAND) || ground.is(ModBlocks.ORE_OIL_SAND.get())) replacement = ModBlocks.SAND_DIRTY.get();
                else if (ground.is(Blocks.STONE)) replacement = ModBlocks.STONE_CRACKED.get();
                else if (block instanceof LeavesBlock && !ground.getValue(LeavesBlock.PERSISTENT)
                        && ground.getValue(LeavesBlock.DISTANCE) == 7) replacement = Blocks.AIR;
                if (replacement != null) {
                    level.setBlock(pos, replacement.defaultBlockState(), 3);
                    break;
                }
            }
        }
    }
}
