package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Safety мультиблоков (аудит PR #250): проверка, заливка и снос идут по одному
 * манифесту, установка при занятой позиции не меняет мир, снос ядра убирает
 * все блоки машины.
 */
public class MultiblockSafetyTestRunner extends TestRunner {

    private record Target(String name, Block block, net.minecraft.world.level.block.entity.BlockEntityType<?> type, int x, int z) {}

    private static final Target[] TARGETS = {
            new Target("pumpjack", ModBlocks.MACHINE_PUMPJACK.get(), com.hbm.tileentity.ModTileEntity.MACHINE_PUMPJACK.get(), 8, 8),
            new Target("oil_well", ModBlocks.MACHINE_OIL_WELL.get(), com.hbm.tileentity.ModTileEntity.MACHINE_OIL_WELL.get(), 40, 8),
            new Target("cracker", ModBlocks.MACHINE_CATALYTIC_CRACKER.get(), com.hbm.tileentity.ModTileEntity.MACHINE_CATALYTIC_CRACKER.get(), 72, 8),
            new Target("hephaestus", ModBlocks.MACHINE_HEPHAESTUS.get(), com.hbm.tileentity.ModTileEntity.MACHINE_HEPHAESTUS.get(), 104, 8),
            new Target("vacuum", ModBlocks.MACHINE_VACUUM_DISTILL.get(), com.hbm.tileentity.ModTileEntity.MACHINE_VACUUM_DISTILL.get(), 136, 8),
            new Target("hydrotreater", ModBlocks.MACHINE_HYDROTREATER.get(), com.hbm.tileentity.ModTileEntity.MACHINE_HYDROTREATER.get(), 168, 8),
            new Target("reformer", ModBlocks.MACHINE_CATALYTIC_REFORMER.get(), com.hbm.tileentity.ModTileEntity.MACHINE_CATALYTIC_REFORMER.get(), 200, 8),
    };

    private static final Direction[] FACINGS = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    private int facingIndex;
    private int index;
    private int phase;

    public MultiblockSafetyTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (index >= TARGETS.length) {
            finish(checks.stream().allMatch(c -> c.pass));
            return true;
        }

        Target target = TARGETS[index];
        Direction facing = FACINGS[facingIndex];
        String caseName = target.name() + "_" + facing.getName();
        BlockPos core = new BlockPos(target.x(), 200, target.z());
        BlockDummyable block = (BlockDummyable) target.block();

        if (phase == 0) {
            clearArea(core, 6, 16, 6);
            BlockState state = block.defaultBlockState()
                    .setValue(BlockDummyable.DUMMY_STATE, 2)
                    .setValue(BlockDummyable.FACING, facing);
            placeCore(core, state);
            boolean placed = block.placeMultiblock(level, core, facing);
            check(caseName + "_placed", placed && level.getBlockEntity(core) != null);
            check(caseName + "_correct_be_type",
                    level.getBlockEntity(core) != null && level.getBlockEntity(core).getType() == target.type());

            List<BlockPos> manifest = block.getPlacementPositions(core, facing);
            check(caseName + "_manifest_not_empty", !manifest.isEmpty());

            int missing = 0;
            int lost = 0;
            for (BlockPos pos : manifest) {
                BlockState st = level.getBlockState(pos);
                if (!st.is(block)) missing++;
                if (!core.equals(block.findCore(level, pos))) lost++;
            }
            check(caseName + "_manifest_all_placed", missing == 0);
            check(caseName + "_manifest_knows_core", lost == 0);

            if (target.name().equals("pumpjack")) {
                // Фиксируем исходную форму: 35 клеток тела, 3 слева и 5 справа.
                Set<BlockPos> expectedShape = new HashSet<>();
                for (int y = 0; y < 5; y++) {
                    for (int z = 0; z < 7; z++) expectedShape.add(rotate(core, facing, 0, y, z));
                }
                for (int z = 2; z <= 4; z++) expectedShape.add(rotate(core, facing, -1, 0, z));
                for (int z = 1; z <= 5; z++) expectedShape.add(rotate(core, facing, 1, 0, z));
                expectedShape.remove(core);
                check(caseName + "_unchanged_shape", expectedShape.equals(new HashSet<>(manifest)));
                Set<BlockPos> expectedPorts = Set.of(rotate(core, facing, -1, 0, 2),
                        rotate(core, facing, -1, 0, 4), rotate(core, facing, 1, 0, 2),
                        rotate(core, facing, 1, 0, 4));
                check(caseName + "_unchanged_ports", expectedPorts.equals(new HashSet<>(block.getPortPositions(core, facing))));
                for (BlockPos port : expectedPorts) {
                    check(caseName + "_port_core_" + port.toShortString(),
                            level.getBlockState(port).getValue(BlockDummyable.DUMMY_STATE) == 1
                                    && core.equals(block.findCore(level, port)));
                }
            }

            Set<BlockPos> expected = new HashSet<>(manifest);
            int orphans = 0;
            for (int dx = -6; dx <= 6; dx++) {
                for (int dy = -2; dy <= 16; dy++) {
                    for (int dz = -6; dz <= 6; dz++) {
                        BlockPos pos = core.offset(dx, dy, dz);
                        if (level.getBlockState(pos).is(block) && !pos.equals(core) && !expected.contains(pos)) {
                            orphans++;
                        }
                    }
                }
            }
            check(caseName + "_no_orphans_outside_manifest", orphans == 0);

            BlockPos removal = target.name().equals("pumpjack")
                    ? rotate(core, facing, -1, 0, 3) : core;
            level.destroyBlock(removal, false);
            check(caseName + "_removal_clears_core", !level.getBlockState(core).is(block));
            int left = 0;
            for (BlockPos pos : manifest) {
                if (level.getBlockState(pos).is(block)) left++;
            }
            check(caseName + "_removal_complete", left == 0);

            phase = 1;
            return false;
        }

        if (phase == 1) {
            clearArea(core, 6, 16, 6);
            BlockState state = block.defaultBlockState()
                    .setValue(BlockDummyable.DUMMY_STATE, 2)
                    .setValue(BlockDummyable.FACING, facing);
            List<BlockPos> manifest = block.getPlacementPositions(core, facing);
            BlockPos far = manifest.get(manifest.size() - 1);
            level.setBlock(far, Blocks.STONE.defaultBlockState(), 3);
            placeCore(core, state);
            boolean placed = block.placeMultiblock(level, core, facing);
            check(caseName + "_occupied_blocks_placement", !placed);
            check(caseName + "_occupied_keeps_foreign_block",
                    level.getBlockState(far).is(Blocks.STONE));
            check(caseName + "_occupied_world_untouched",
                    level.getBlockState(core).is(block) && level.getBlockState(manifest.get(0)).isAir());
            clearArea(core, 6, 16, 6);
            phase = 0;
            if (++facingIndex == FACINGS.length) {
                facingIndex = 0;
                index++;
            }
            return false;
        }

        return false;
    }
    private static BlockPos rotate(BlockPos core, Direction facing, int x, int y, int z) {
        return switch (facing) {
            case NORTH -> core.offset(-x, y, -z);
            case EAST -> core.offset(z, y, -x);
            case WEST -> core.offset(-z, y, x);
            default -> core.offset(x, y, z);
        };
    }

}
