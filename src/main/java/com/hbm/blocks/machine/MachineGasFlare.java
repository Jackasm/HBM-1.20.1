package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineGasFlare extends BlockDummyable {
    public MachineGasFlare(Properties properties) {
        super(properties);
        bounding.add(new AABB(-1.5, 0, -1.5, 1.5, 3.875, 1.5));
        bounding.add(new AABB(-0.75, 3.875, -0.75, 0.75, 9, 0.75));
        bounding.add(new AABB(-1.5, 9, -1.5, 1.5, 9.375, 1.5));
        bounding.add(new AABB(-0.75, 9.375, -0.75, 0.75, 12, 0.75));
    }

    // Форма задана относительно центра ядра, а не каждой заглушки.
    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
            BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        if (!(level instanceof net.minecraft.world.level.LevelAccessor accessor)) return net.minecraft.world.phys.shapes.Shapes.block();
        BlockPos core = findCore(accessor, pos);
        if (core == null) return net.minecraft.world.phys.shapes.Shapes.block();
        var shape = net.minecraft.world.phys.shapes.Shapes.empty();
        for (AABB box : bounding) {
            AABB local = box.move(core.getX() - pos.getX() + 0.5, core.getY() - pos.getY(), core.getZ() - pos.getZ() + 0.5);
            shape = net.minecraft.world.phys.shapes.Shapes.or(shape, net.minecraft.world.phys.shapes.Shapes.create(local));
        }
        return net.minecraft.world.phys.shapes.Shapes.join(shape, net.minecraft.world.phys.shapes.Shapes.block(),
                net.minecraft.world.phys.shapes.BooleanOp.AND).optimize();
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level,
            BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override public int[] getDimensions() { return new int[]{11, 0, 1, 1, 1, 1}; }
    @Override public int getZOffset() { return -1; }

    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][]{
            {1, 0, 0, Direction.EAST.ordinal()},
            {-1, 0, 0, Direction.WEST.ordinal()},
            {0, 0, 1, Direction.SOUTH.ordinal()},
            {0, 0, -1, Direction.NORTH.ordinal()}
        };
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineGasFlare(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type != ModTileEntity.MACHINE_FLARE.get()) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineGasFlare flare) flare.tick();
        };
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 100.0F).noOcclusion().noLootTable();
    }
}
