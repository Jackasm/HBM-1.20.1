package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.machine.TileEntityZirnox;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** ZIRNOX casing; regions and port locations follow the 1.7.10 block. */
public final class ReactorZirnox extends BlockDummyable {
    public ReactorZirnox(Properties properties) { super(properties); }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5F, 10F)
                .requiresCorrectToolForDrops().noOcclusion().noLootTable();
    }

    @Override public int[] getDimensions() { return new int[]{1, 0, 2, 2, 2, 2}; }
    @Override public int getZOffset() { return -2; }

    @Override public int[][] getAllDimensions() {
        return new int[][] {
                getDimensions(),
                {4, -2, 1, 1, 1, 1},
                {4, -2, 0, 0, 2, -2},
                {4, -2, 0, 0, -2, 2}
        };
    }

    @Override public int[][] getAllPorts(net.minecraft.core.Direction direction) {
        return new int[][] {
                {2, 1, 0, net.minecraft.core.Direction.EAST.get3DDataValue()},
                {2, 3, 0, net.minecraft.core.Direction.EAST.get3DDataValue()},
                {-2, 1, 0, net.minecraft.core.Direction.WEST.get3DDataValue()},
                {-2, 3, 0, net.minecraft.core.Direction.WEST.get3DDataValue()}
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityZirnox(pos, state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos, state).setInventory().setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            net.minecraft.world.level.Level level, BlockState state,
            net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide || !isCore(state) || type != com.hbm.tileentity.ModTileEntity.REACTOR_ZIRNOX.get()) return null;
        return (world, pos, placed, tile) -> {
            if (tile instanceof TileEntityZirnox reactor) reactor.tick();
        };
    }

    @Override public net.minecraft.world.InteractionResult use(BlockState state, net.minecraft.world.level.Level level,
            BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (player.isShiftKeyDown()) return net.minecraft.world.InteractionResult.PASS;
        if (level.isClientSide) return net.minecraft.world.InteractionResult.SUCCESS;
        BlockPos core = findCore(level, pos);
        if (core != null && level.getBlockEntity(core) instanceof TileEntityZirnox reactor
                && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, reactor, core);
            return net.minecraft.world.InteractionResult.CONSUME;
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }
}
