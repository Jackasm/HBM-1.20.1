package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Газовая турбина, мультиблок {@code {2,0,1,1,4,5}} из 1.7.10. */
public class MachineTurbineGas extends BlockDummyable {

    public MachineTurbineGas(Properties properties) {
        super(properties);
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineTurbineGas(pos, state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_TURBINEGAS.get()) {
            return (lvl, pos, st, tile) -> ((TileEntityMachineTurbineGas) tile).tick();
        }
        return null;
    }

    // Вся геометрия мультиблока рисуется BlockEntityRenderer ядра.
    @Override
    public net.minecraft.world.level.block.@NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;
        BlockEntity be = level.getBlockEntity(core);
        if (be instanceof TileEntityMachineTurbineGas turbine) {
            NetworkHooks.openScreen((ServerPlayer) player, turbine, core);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override public int[] getDimensions() { return new int[]{2, 0, 1, 1, 4, 5}; }
    @Override public int getZOffset() { return -1; }

    /**
     * Original 1.7.10 gas turbine: five fluid ports and one separate HE port.
     * The original HE coordinate (-5, 1, 0) points outside the dummy shell;\n     * the proxy must be on the boundary (-4, 1, 0), with the cable outside.\n     * Coordinates and outward faces are defined for SOUTH and rotated by
     * BlockDummyable on placement.
     */
    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][] {
                {-1, 0, -1, Direction.NORTH.get3DDataValue()},
                {4, 0, -1, Direction.NORTH.get3DDataValue()},

                {-1, 0, 1, Direction.SOUTH.get3DDataValue()},
                {4, 0, 1, Direction.SOUTH.get3DDataValue()},

                {5, 1, 0, Direction.EAST.get3DDataValue()},
                {-4, 1, 0, Direction.WEST.get3DDataValue()}
        };
    }

    public java.util.List<com.hbm.util.Library.PosDir> getFluidPortConnections(BlockPos core, Direction facing) {
        return getPortConnections(core, facing).subList(0, 5);
    }

    public com.hbm.util.Library.PosDir getPowerPortConnection(BlockPos core, Direction facing) {
        return getPortConnections(core, facing).get(5);
    }
}
