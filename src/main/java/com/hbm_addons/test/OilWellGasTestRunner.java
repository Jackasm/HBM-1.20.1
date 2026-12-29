package com.hbm_addons.test;

import com.hbm.blocks.ModBlockTags;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockOreBasalt;
import com.hbm.tileentity.machine.oil.TileEntityMachineOilWell;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Oil derrick 1.7.10 onDrill parity (radon/asbestos exhaust).
 *
 * Isolated server-side source-hook test: tests real tryDrill -> onDrill ->
 * oil pipe transition and the resulting 3x3 gas cloud at coreY + 10.
 * Does not power or place the full multiblock. Run in a disposable world.
 */
public final class OilWellGasTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(12, 240, 12);
    private static final BlockPos DRILL = CORE.below();

    private TileEntityMachineOilWell well;

    public OilWellGasTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        try {
            well = new TileEntityMachineOilWell(CORE, ModBlocks.MACHINE_OIL_WELL.get().defaultBlockState());
            well.setLevel(level);

            // Tag files must be available in the active server datapack,
            // not just generated in source control.
            check("tag_uranium", ModBlocks.ORE_URANIUM.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));
            check("tag_uranium_deepslate",
                    ModBlocks.ORE_URANIUM_DEEPSLATE.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));
            check("tag_uranium_gneiss",
                    ModBlocks.ORE_GNEISS_URANIUM.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));
            check("tag_uranium_nether",
                    ModBlocks.ORE_NETHER_URANIUM.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));
            check("tag_uranium_scorched",
                    ModBlocks.ORE_URANIUM_SCORCHED.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));
            check("tag_uranium_gneiss_scorched",
                    ModBlocks.ORE_GNEISS_URANIUM_SCORCHED.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));
            check("tag_uranium_nether_scorched",
                    ModBlocks.ORE_NETHER_URANIUM_SCORCHED.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));
            check("tag_uranium_sellafield",
                    ModBlocks.ORE_SELLAFIELD_URANIUM_SCORCHED.get().defaultBlockState().is(ModBlockTags.ORE_URANIUM));

            check("tag_asbestos", ModBlocks.ORE_ASBESTOS.get().defaultBlockState().is(ModBlockTags.ORE_ASBESTOS));
            check("tag_asbestos_deepslate",
                    ModBlocks.ORE_ASBESTOS_DEEPSLATE.get().defaultBlockState().is(ModBlockTags.ORE_ASBESTOS));
            check("tag_asbestos_gneiss",
                    ModBlocks.ORE_GNEISS_ASBESTOS.get().defaultBlockState().is(ModBlockTags.ORE_ASBESTOS));
            check("basalt_not_all_asbestos",
                    !ModBlocks.ORE_BASALT.get().defaultBlockState().is(ModBlockTags.ORE_ASBESTOS));

            verify("uranium", ModBlocks.ORE_URANIUM.get().defaultBlockState(), ModBlocks.GAS_RADON_DENSE.get());
            verify("uranium_deepslate", ModBlocks.ORE_URANIUM_DEEPSLATE.get().defaultBlockState(),
                    ModBlocks.GAS_RADON_DENSE.get());
            verify("uranium_scorched", ModBlocks.ORE_URANIUM_SCORCHED.get().defaultBlockState(),
                    ModBlocks.GAS_RADON_DENSE.get());
            verify("asbestos", ModBlocks.ORE_ASBESTOS.get().defaultBlockState(), ModBlocks.GAS_ASBESTOS.get());
            verify("asbestos_deepslate", ModBlocks.ORE_ASBESTOS_DEEPSLATE.get().defaultBlockState(),
                    ModBlocks.GAS_ASBESTOS.get());

            verify("basalt_asbestos",
                    ModBlocks.ORE_BASALT.get().defaultBlockState()
                            .setValue(BlockOreBasalt.TYPE, BlockOreBasalt.EnumBasaltOreType.ASBESTOS),
                    ModBlocks.GAS_ASBESTOS.get());
            verify("basalt_sulfur",
                    ModBlocks.ORE_BASALT.get().defaultBlockState()
                            .setValue(BlockOreBasalt.TYPE, BlockOreBasalt.EnumBasaltOreType.SULFUR),
                    null);
            verify("stone", Blocks.STONE.defaultBlockState(), null);
            verifyProtectedCell("water", Blocks.WATER.defaultBlockState());
            verifyProtectedCell("existing_asbestos", ModBlocks.GAS_ASBESTOS.get().defaultBlockState());

        } finally {
            cleanup();
            if (well != null) well.setRemoved();
        }

        metric("drilling_cases", 10);
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private void verify(String scenario, BlockState ore, Block expectedGas) {
        prepare();
        level.setBlock(DRILL, ore, 3);

        // Exact production path: hook runs before the drilled ore becomes
        // a pipe, and no extra unrelated excavation operation is needed.
        well.tryDrill(DRILL);

        check(scenario + "_pipe", level.getBlockState(DRILL).is(ModBlocks.OIL_PIPE.get()));

        int matching = 0;
        int unexpected = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = CORE.offset(dx, 10, dz);
                BlockState state = level.getBlockState(pos);
                if (dx == 0 && dz == 0) {
                    check(scenario + "_protected_stone", state.is(Blocks.STONE));
                } else if (expectedGas != null && state.is(expectedGas)) {
                    matching++;
                } else if (!state.isAir()) {
                    unexpected++;
                }
            }
        }

        if (expectedGas != null) {
            check(scenario + "_eight_gas_cells", matching == 8);
            check(scenario + "_no_wrong_gas", unexpected == 0);
        } else {
            check(scenario + "_no_gas", matching == 0 && unexpected == 0
                    && exhaustIsClearExceptCenter());
        }
        info("gas_case_" + scenario, "matching=" + matching + " unexpected=" + unexpected);
    }

    private void verifyProtectedCell(String name, BlockState occupied) {
        prepare();
        BlockPos protectedPos = CORE.offset(1, 10, 0);
        level.setBlock(protectedPos, occupied, 3);
        level.setBlock(DRILL, ModBlocks.ORE_URANIUM.get().defaultBlockState(), 3);
        well.tryDrill(DRILL);

        check(name + "_preserved", level.getBlockState(protectedPos).is(occupied.getBlock()));
        int radon = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(CORE.offset(dx, 10, dz)).is(ModBlocks.GAS_RADON_DENSE.get())) radon++;
            }
        }
        check(name + "_seven_radon", radon == 7);
    }

    private boolean exhaustIsClearExceptCenter() {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockState state = level.getBlockState(CORE.offset(dx, 10, dz));
                if (!state.is(Blocks.AIR)) return false;
            }
        }
        return true;
    }

    private void prepare() {
        cleanup();
        level.setBlock(CORE.above(10), Blocks.STONE.defaultBlockState(), 3);
    }

    private void cleanup() {
        level.setBlock(DRILL, Blocks.AIR.defaultBlockState(), 3);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(CORE.offset(dx, 10, dz), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }
}
