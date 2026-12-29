package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockUberConcrete;
import com.hbm.datagen.worldgen.feature.MeteorCrater;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * #144: deterministic block-depth, 7-wood penetration, debris and rim tests.
 * This synthetic fixture complements, but does not replace, a live meteor
 * /summon test or the worldgen_bench chunk-generation comparison.
 */
public class MeteorCraterTestRunner extends TestRunner {
    private static final int Y = 200;
    private static final BlockPos[] SITES = {
            new BlockPos(-24, Y, -24), new BlockPos(-8, Y, -24),
            new BlockPos(8, Y, -24), new BlockPos(24, Y, -24)
    };

    public MeteorCraterTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        BlockState[] materials = {
                Blocks.DIRT.defaultBlockState(),
                Blocks.STONE.defaultBlockState(),
                Blocks.WHITE_CONCRETE.defaultBlockState(),
                Blocks.OAK_PLANKS.defaultBlockState()
        };
        int[] expectedDepths = {3, 2, 1, 7};
        String[] labels = {"soil", "stone", "concrete", "wood"};

        for (int i = 0; i < SITES.length; i++) {
            BlockPos c = SITES[i];
            prepare(c, materials[i]);
            check(labels[i] + "_material_depth",
                    MeteorCrater.materialDepth(materials[i]) == expectedDepths[i]);

            if (i == 3) {
                // Exactly seven wooden layers may be crossed; eight must
                // refuse to treat the canopy as a legitimate impact.
                level.setBlock(c, Blocks.STONE.defaultBlockState(), 2);
                for (int dy = 1; dy <= 7; dy++) {
                    level.setBlock(c.above(dy), Blocks.OAK_LEAVES.defaultBlockState(), 2);
                }
                check("seven_wood_layers_reach_terrain",
                        MeteorCrater.groundBelow(level, c.getX(), c.getY() + 7, c.getZ())
                                == c.getY());
                level.setBlock(c.above(8), Blocks.OAK_LEAVES.defaultBlockState(), 2);
                check("eight_wood_layers_refuse",
                        MeteorCrater.groundBelow(level, c.getX(), c.getY() + 8, c.getZ())
                                == Integer.MIN_VALUE);
                // Restore the independent wooden-floor excavation fixture.
                for (int dy = 1; dy <= 8; dy++) {
                    level.setBlock(c.above(dy), Blocks.AIR.defaultBlockState(), 2);
                }
                level.setBlock(c, materials[i], 2);
            }

            MeteorCrater.Result result = MeteorCrater.carve(level,
                    RandomSource.create(144L + i), c.getX(), c.getY(), c.getZ());
            boolean expectedRemoved = true;
            for (int d = 0; d < expectedDepths[i]; d++) {
                if (!level.getBlockState(c.below(d)).isAir()) expectedRemoved = false;
            }
            check(labels[i] + "_center_layers_removed", expectedRemoved);
            check(labels[i] + "_next_layer_kept",
                    level.getBlockState(c.below(expectedDepths[i])).is(materials[i].getBlock()));
            check(labels[i] + "_nonzero_excavation", result.excavated() > 0);
            // #144: soil and stone are retained, concrete is transformed
            // into unstable super-concrete fragments, while wood burns away.
            if (i < 3) {
                check(labels[i] + "_debris_displaced", result.debrisPlaced() > 0);
            } else {
                check("wood_burns_without_debris", result.debrisPlaced() == 0);
            }
            if (i == 2) {
                check("vanilla_concrete_scattered_as_damaged_super",
                        countDamagedSuper(c) > 0
                                && countDamagedSuper(c) == result.debrisPlaced());
            }
            info(labels[i] + "_checked", result.checked());
            info(labels[i] + "_excavated", result.excavated());
            info(labels[i] + "_debris", result.debrisPlaced());
            metric(labels[i] + "_elapsed_us", result.nanos() / 1000);

            if (i == 0) {
                BlockPos rim = c.offset(4, 0, 0);
                MeteorCrater.finishRim(level, c.getX(), c.getY(), c.getZ(), true);
                check("old_crater_grass_rim", level.getBlockState(rim).is(Blocks.GRASS_BLOCK));
                MeteorCrater.finishRim(level, c.getX(), c.getY(), c.getZ(), false);
                check("fresh_crater_scorched_rim",
                        level.getBlockState(rim).is(ModBlocks.DIRT_DEAD.get()));
            }
        }

        // NTM's own concrete should follow the same conversion rule as
        // vanilla concrete. Reusing a fixture avoids another forced chunk.
        BlockPos industrial = SITES[2];
        prepare(industrial, ModBlocks.CONCRETE.get().defaultBlockState());
        MeteorCrater.Result modConcrete = MeteorCrater.carve(level,
                RandomSource.create(144_201L),
                industrial.getX(), industrial.getY(), industrial.getZ());
        check("hbm_concrete_scattered_as_damaged_super",
                modConcrete.debrisPlaced() > 0
                        && countDamagedSuper(industrial) == modConcrete.debrisPlaced());
        info("hbm_concrete_debris", modConcrete.debrisPlaced());

        // An already damaged BlockUberConcrete must not be excavated or
        // reset into a new super-concrete fragment (anti-dupe regression).
        BlockState wornSuper = ModBlocks.CONCRETE_SUPER.get().defaultBlockState()
                .setValue(BlockUberConcrete.DAMAGE, 13);
        prepare(industrial, wornSuper);
        MeteorCrater.Result protectedSuper = MeteorCrater.carve(level,
                RandomSource.create(144_202L),
                industrial.getX(), industrial.getY(), industrial.getZ());
        check("preexisting_super_concrete_not_excavated",
                protectedSuper.excavated() == 0 && protectedSuper.debrisPlaced() == 0);
        check("super_concrete_damage_not_refreshed",
                level.getBlockState(industrial).is(ModBlocks.CONCRETE_SUPER.get())
                        && level.getBlockState(industrial).getValue(BlockUberConcrete.DAMAGE) == 13);

        // Foliage is combustible too: it must not become item/block debris.
        BlockPos leaves = SITES[3];
        prepare(leaves, Blocks.OAK_LEAVES.defaultBlockState());
        MeteorCrater.Result burntLeaves = MeteorCrater.carve(level,
                RandomSource.create(144_203L),
                leaves.getX(), leaves.getY(), leaves.getZ());
        check("leaves_burn_without_debris",
                burntLeaves.excavated() > 0 && burntLeaves.debrisPlaced() == 0
                        && level.getBlockState(leaves).isAir());

        metric("craters_tested", SITES.length + 3);
        for (BlockPos c : SITES) clearArea(c.below(9), 9, 17, 9);
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private int countDamagedSuper(BlockPos c) {
        int found = 0;
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                int squared = dx * dx + dz * dz;
                if (squared < 25 || squared > 49) continue;
                BlockState block = level.getBlockState(c.offset(dx, 1, dz));
                if (block.is(ModBlocks.CONCRETE_SUPER.get())
                        && block.getValue(BlockUberConcrete.DAMAGE) == 15) found++;
            }
        }
        return found;
    }

    private void prepare(BlockPos c, BlockState material) {
        // Clear both above and below the synthetic impact surface.
        clearArea(c.below(9), 9, 17, 9);
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                BlockPos at = c.offset(dx, 0, dz);
                level.setBlock(at, material, 2);
                if (dx * dx + dz * dz <= 9) {
                    for (int down = 1; down <= 7; down++) {
                        level.setBlock(at.below(down), material, 2);
                    }
                }
            }
        }
    }
}
