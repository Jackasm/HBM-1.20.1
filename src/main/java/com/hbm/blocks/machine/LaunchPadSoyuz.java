package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.MultiblockUtil;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityLaunchPadSoyuz;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import java.util.ArrayDeque;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;

public class LaunchPadSoyuz extends BlockDummyable {
    private static final int[][] SHAPE = {
            {2, 0, 2, 2, 2, 2}, {3, 0, 2, 1, 1, 2},
            {2, -2, 2, 2, -2, 10}, {2, -2, 10, -2, 2, 10}, {3, -3, 9, 1, 1, 9},
            {1, 0, 2, 2, -6, 10}, {1, 0, 10, -6, 2, 2}, {1, 0, 10, -6, -6, 10},
            {0, 0, 0, 0, -10, 58, 2, 0, 0}, {1, -1, 0, 0, -56, 58, 2, 0, 0},
            {0, 0, 0, 0, -10, 58, -10, 0, 0}, {1, -1, 0, 0, -56, 58, -10, 0, 0},
            {2, 0, 2, 1, 7, -3}, {2, 0, 2, 1, 7, -3, -6, 0, 0},
            {0, 0, 1, 1, 7, -3, -4, 2, 0}, {1, -1, 5, 5, 7, -3, -4, 2, 0},
            {3, -2, 4, 4, 7, -3, -4, 2, 0}, {6, -4, 3, 3, 7, -3, -4, 2, 0},
            {51, -7, 2, 2, 7, -3, -4, 2, 0}, {7, 0, -2, 3, 2, 2, 0, 0, 5}
    };

    public LaunchPadSoyuz(Properties properties) { super(properties); }

    @Override public int getZOffset() { return -2; }
    @Override public int[] getDimensions() { return SHAPE[0]; }
    @Override public int[][] getAllDimensions() { return SHAPE; }

    @Override
    public boolean checkRequirement(Level level, BlockPos original, BlockPos core, Direction facing) {
        if (level.isOutsideBuildHeight(core) || !level.hasChunkAt(core)) return false;
        if (!core.equals(original) && !MultiblockUtil.canReplaceForMultiblock(level.getBlockState(core))) return false;
        // Геометрия площадки больше стандартного лимита в 2000 клеток.
        for (BlockPos pos : getFilledPositions(core, facing)) {
            if (pos.equals(original)) continue;
            if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos)
                    || !MultiblockUtil.canReplaceForMultiblock(level.getBlockState(pos))) return false;
        }
        return true;
    }

    @Override
    protected void fillSpace(LevelAccessor level, BlockPos original, BlockPos core, Direction facing) {
        var remaining = getFilledPositions(core, facing);
        var frontier = new ArrayDeque<BlockPos>();
        frontier.add(core);
        boolean previous = safeRem;
        setSafeRem(true);
        try {
            // Все части указывают на соседнюю клетку по пути к единому ядру.
            while (!frontier.isEmpty()) {
                BlockPos parent = frontier.removeFirst();
                for (Direction side : Direction.values()) {
                    BlockPos child = parent.relative(side);
                    if (remaining.remove(child)) {
                        level.setBlock(child, getDummyState(side), 3);
                        level.getChunk(child).removeBlockEntity(child);
                        frontier.addLast(child);
                    }
                }
            }
            for (BlockPos port : getPortPositions(core, facing)) makeExtra(level, port);
        } finally {
            setSafeRem(previous);
        }
    }

    @Override
    protected void removeAllDummies(Level level, BlockPos core, Direction facing) {
        boolean previous = safeRem;
        setSafeRem(true);
        try {
            super.removeAllDummies(level, core, facing);
        } finally {
            setSafeRem(previous);
        }
    }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][] {{2, 1, 0, Direction.EAST.ordinal()}, {2, 1, 1, Direction.EAST.ordinal()}};
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return createPad(pos, state);
        return isExtra(state) ? new TileEntityProxyCombo(pos, state).setFluid().setPower() : null;
    }

    protected TileEntityLaunchPadSoyuz createPad(BlockPos pos, BlockState state) {
        return new TileEntityLaunchPadSoyuz(pos, state);
    }

    protected BlockEntityType<?> padType() {
        return ModTileEntity.LAUNCH_PAD_SOYUZ.get();
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || !isCore(state) || type != padType()) return null;
        return (world, pos, block, tile) -> ((TileEntityLaunchPadSoyuz) tile).tick();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        var held = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityLaunchPadSoyuz pad)) return InteractionResult.PASS;
        if (!held.isEmpty() && !held.is(ModItems.SAT_CHIP.get()) && !pad.acceptsItem(held)) return InteractionResult.PASS;

        if (!level.isClientSide) {
            if (held.is(ModItems.SAT_CHIP.get())) {
                pad.setFrequency(ISatChip.getFreq(held));
            } else if (held.isEmpty() && player.isShiftKeyDown()) {
                for (var item : pad.unload()) ItemHandlerHelper.giveItemToPlayer(player, item);
            } else if (held.isEmpty()) {
                pad.requestLaunch();
            } else if (pad.loadItem(held) && !player.getAbilities().instabuild) {
                held.shrink(1);
            }
            player.displayClientMessage(pad.status(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        super.handleDrops(level, pos, state);
        if (!level.isClientSide && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)
                && level.getBlockEntity(pos) instanceof TileEntityLaunchPadSoyuz pad) {
            for (var stack : pad.unload()) popResource(level, pos, stack);
        }
    }
}
