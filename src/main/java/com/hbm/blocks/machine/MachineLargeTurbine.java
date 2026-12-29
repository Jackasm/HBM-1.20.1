package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Большая паровая турбина, мультиблок с продольной осью X и смещением формы на один блок влево. */
public class MachineLargeTurbine extends BlockDummyable {

    public MachineLargeTurbine(Properties properties) {
        super(properties);
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineLargeTurbine(pos, state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_LARGE_TURBINE.get()) {
            return (lvl, pos, st, tile) -> ((TileEntityMachineLargeTurbine) tile).tick();
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;
        BlockEntity be = level.getBlockEntity(core);
        if (be instanceof TileEntityMachineLargeTurbine turbine) {
            NetworkHooks.openScreen((ServerPlayer) player, turbine, core);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public net.minecraft.world.level.block.@NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    // Обводка и коллизия: по занятой клетке мультиблока, независимо
    // от невидимого OBJ. В отличие от формы модели, это надёжно
    // выделяет и ядро, и каждую dummy-часть при наведении.
    @Override
    public @NotNull net.minecraft.world.phys.shapes.VoxelShape getShape(
            @NotNull BlockState state, @NotNull net.minecraft.world.level.BlockGetter level,
            @NotNull BlockPos pos, @NotNull net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override
    public @NotNull net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(
            @NotNull BlockState state, @NotNull net.minecraft.world.level.BlockGetter level,
            @NotNull BlockPos pos, @NotNull net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override public int[] getDimensions() { return new int[]{1, 0, 1, 1, 2, 2}; }
    @Override public int getZOffset() { return -1; }
    // Сдвиг на один блок вправо задаётся асимметрией запад/восток,
    // а не смещением якоря: якорь должен оставаться на ядре.
    // MultiblockUtil.regionPositions исключает якорь из dummy-клеток.

    /**
     * Четыре доступных снаружи порта на нижнем уровне корпуса.
     * Продольные порты расположены на торцах, поперечные — по бокам.
     * Координаты заданы для SOUTH; BlockDummyable поворачивает их вместе с блоком.
     */
    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][]{
                {1, 0, -1, Direction.NORTH.get3DDataValue()},
                {1, 0, 1, Direction.SOUTH.get3DDataValue()},
                {-2, 0, 0, Direction.WEST.get3DDataValue()},
                {2, 0, 0, Direction.EAST.get3DDataValue()}
        };
    }
}
