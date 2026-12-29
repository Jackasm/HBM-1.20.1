package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineTurbofan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class MachineTurbofan extends BlockDummyable {
    public MachineTurbofan(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{2, 0, 1, 1, 3, 3}; }
    @Override public int getZOffset() { return -1; }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][] {
            {0, 0, 1, Direction.SOUTH.ordinal()}, {1, 0, 1, Direction.SOUTH.ordinal()},
            {0, 0, -1, Direction.NORTH.ordinal()}, {1,0,-1,Direction.NORTH.ordinal()}
        };
    }

    @Override public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineTurbofan(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setPower().setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineTurbofan engine) engine.tick();
        };
    }

    @Override public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide) return net.minecraft.world.InteractionResult.SUCCESS;
        if (player.isShiftKeyDown()) return net.minecraft.world.InteractionResult.CONSUME;
        BlockPos core = findCore(level, pos);
        if (core != null && level.getBlockEntity(core) instanceof TileEntityMachineTurbofan turbine
                && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, turbine, core);
            return net.minecraft.world.InteractionResult.CONSUME;
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
            BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level,
            BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }
}
