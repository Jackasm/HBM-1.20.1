package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityChungus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Leviathan / Chungus turbine. Dimensions and ports match HBM 1.7.10. */
public class MachineChungus extends BlockDummyable implements com.hbm.blocks.ILookOverlay {
    public MachineChungus(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[] {3, 0, 0, 3, 2, 2}; }
    @Override public int getZOffset() { return -3; }

    @Override
    protected int getPlacementLateralOffset() {
        return -1;
    }

    /**
     * ADR-0035: the player's placement direction is rotated clockwise by
     * 90 degrees before calculating the core and all rotated casing/ports.
     * Keeping this at the block-facing layer also aligns the OBJ renderer,
     * lever hit area and fluid/energy connections with the actual structure.
     */
    @Override
    protected Direction getDirModified(Direction dir) {
        return dir.getClockWise();
    }
    @Override public int[][] getAllDimensions() {
        return new int[][] {
                {3, 0, 0, 3, 2, 2},
                {4, -4, 0, 3, 1, 1},
                {3, 0, 6, -1, 1, 1},
                {2, 0, 10, -7, 1, 1}
        };
    }
    /** The original adds one separate casing cell above the forward side. */
    private BlockPos getCompressorCasing(BlockPos core, Direction facing) {
        return core.relative(facing).above(2);
    }

    @Override public java.util.Set<BlockPos> getFilledPositions(BlockPos core, Direction facing) {
        java.util.Set<BlockPos> positions = super.getFilledPositions(core, facing);
        positions.add(getCompressorCasing(core, facing));
        // The forward steam port sits one block beyond the main casing.
        positions.addAll(getPortPositions(core, facing));
        return positions;
    }

    /**
     * Highlight the isolated nose/casing cells as well as the four main
     * regions. These cells are part of the actual placement footprint but
     * are not represented by getAllDimensions().
     */
    @Override
    public java.util.List<net.minecraft.world.phys.AABB> getHighlightBoxes(
            Level level, BlockPos core, Direction facing) {
        java.util.List<net.minecraft.world.phys.AABB> boxes =
                new java.util.ArrayList<>(super.getHighlightBoxes(level, core, facing));
        java.util.Set<BlockPos> regionCells = new java.util.HashSet<>();
        for (int[] dim : getAllDimensions()) {
            regionCells.addAll(com.hbm.blocks.MultiblockUtil.regionPositions(
                    regionOrigin(core, facing, dim), dim, facing));
        }
        regionCells.add(core);
        java.util.Set<BlockPos> noseCells = new java.util.LinkedHashSet<>();
        noseCells.add(getCompressorCasing(core, facing));
        noseCells.addAll(getPortPositions(core, facing));
        for (BlockPos cell : noseCells) {
            if (!regionCells.contains(cell)) {
                boxes.add(new net.minecraft.world.phys.AABB(cell));
            }
        }
        return boxes;
    }

    @Override protected void fillSpace(net.minecraft.world.level.LevelAccessor level,
            BlockPos originalPos, BlockPos corePos, Direction facing) {
        super.fillSpace(level, originalPos, corePos, facing);
        BlockPos casing = getCompressorCasing(corePos, facing);
        if (!level.getBlockState(casing).is(this)) {
            level.setBlock(casing, getDummyState(facing), 3);
        }
        // The front steam connector is outside all four rectangular regions.
        // Place its dummy before promoting it to an extra/proxy port.
        BlockPos frontPort = getPortPositions(corePos, facing).get(0);
        if (!level.getBlockState(frontPort).is(this)) {
            level.setBlock(frontPort, getDummyState(facing), 3);
        }
        makeExtra(level, frontPort);
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][] {
                {0, 2, 4, Direction.SOUTH.get3DDataValue()},
                {0, 0, -10, Direction.NORTH.get3DDataValue()},
                {2, 0, 0, Direction.EAST.get3DDataValue()},
                {-2, 0, 0, Direction.WEST.get3DDataValue()}
        };
    }

    public java.util.List<com.hbm.util.Library.PosDir> getFluidPortConnections(BlockPos core, Direction facing) {
        var ports = getPortConnections(core, facing);
        return java.util.List.of(ports.get(0), ports.get(2), ports.get(3));
    }
    public com.hbm.util.Library.PosDir getPowerPortConnection(BlockPos core, Direction facing) {
        return getPortConnections(core, facing).get(1);
    }

    /**
     * Leviathan has long, disconnected-looking casing sections. The generic
     * one-step dummy chain can miss the core, so resolve membership against
     * the exact rotated footprint of a nearby core.
     */
    @Override public BlockPos findCore(net.minecraft.world.level.LevelAccessor world, BlockPos pos) {
        BlockState clicked = world.getBlockState(pos);
        if (clicked.is(this) && isCore(clicked)) return pos;

        // The source dummy may already have been replaced when onRemove runs.
        for (int dx = -12; dx <= 12; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -12; dz <= 12; dz++) {
                    BlockPos candidate = pos.offset(dx, dy, dz);
                    BlockState candidateState = world.getBlockState(candidate);
                    if (!candidateState.is(this) || !isCore(candidateState)) continue;
                    Direction facing = candidateState.getValue(FACING);
                    if (getFilledPositions(candidate, facing).contains(pos)) return candidate;
                }
            }
        }
        return null;
    }

    @Override public void onRemove(BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, BlockState replacement, boolean moving) {
        if (state.is(replacement.getBlock()) || safeRem || isCore(state)) {
            super.onRemove(state, level, pos, replacement, moving);
            return;
        }
        BlockPos core = findCore(level, pos);
        if (core != null && !core.equals(pos)) {
            level.removeBlock(core, false);
        }
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public java.util.List<com.hbm.render.overlay.OverlaySection> getSections(
            Level level, BlockPos pos, com.hbm.render.overlay.OverlayContext context) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityChungus turbine)) {
            return java.util.List.of();
        }
        var section = new com.hbm.render.overlay.OverlaySection(
                com.hbm.render.overlay.OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new net.minecraft.world.item.ItemStack(asItem()));
        section.addLine(net.minecraft.network.chat.Component.translatable(getDescriptionId()));
        section.addLine(net.minecraft.network.chat.Component.translatable(
                "hbm.overlay.chungus.status." + (turbine.operational ? "running" : "idle")));
        section.addLine(net.minecraft.network.chat.Component.translatable(
                "hbm.overlay.chungus.steam", turbine.tanks[0].getTankType().getLocalizedName(),
                turbine.tanks[0].getFill(), turbine.tanks[0].getMaxFill()));
        section.addLine(net.minecraft.network.chat.Component.translatable(
                "hbm.overlay.chungus.exhaust", turbine.tanks[1].getFill(),
                turbine.tanks[1].getMaxFill()));
        section.addLine(net.minecraft.network.chat.Component.translatable(
                "hbm.overlay.chungus.energy", turbine.getPower(), turbine.getMaxPower()));
        return java.util.List.of(section);
    }

    @Override @Nullable public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityChungus(pos, state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Override @Nullable public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_CHUNGUS.get()) {
            return (lvl, pos, st, tile) -> ((TileEntityChungus) tile).tick();
        }
        return null;
    }

    @Override public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand,
            @NotNull BlockHitResult hit) {
        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;
        if (level.getBlockEntity(core) instanceof TileEntityChungus turbine) {
            // Original HBM lever: only the two cells beside the compressor,
            // at the first two blocks in front of the core and below y+2.
            Direction facing = level.getBlockState(core).getValue(FACING);
            Direction side = facing.getCounterClockWise();
            BlockPos leverA = core.relative(facing).relative(side, 2);
            BlockPos leverB = core.relative(facing, 2).relative(side, 2);
            boolean leverHit = pos.getY() < core.getY() + 2
                    && (pos.getX() == leverA.getX() || pos.getX() == leverB.getX())
                    && (pos.getZ() == leverA.getZ() || pos.getZ() == leverB.getZ());
            if (!leverHit || player.isShiftKeyDown()) return InteractionResult.PASS;
            if (!level.isClientSide) {
                if (turbine.operational) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            "Cannot change compressor setting while operational!"), true);
                } else {
                    if (turbine.onLeverPull()) {
                        level.playSound(null, pos, com.hbm.sound.ModSounds.CHUNGUS_LEVER.get(),
                                net.minecraft.sounds.SoundSource.BLOCKS, 1.5F, 1.0F);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
