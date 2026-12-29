package com.hbm.blocks.network;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PowerCableBox extends BlockCableClassic {
    private final int size;

    public PowerCableBox(Properties properties, int size) {
        super(properties);
        this.size = size;
    }

    public int getSize() {
        return size;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        double min = 2 + size;
        double max = 16 - min;
        Direction.Axis axis = null;
        for (Direction direction : Direction.values()) {
            if (!state.getValue(CONNECTIONS[direction.ordinal()])) continue;
            if (axis == null) axis = direction.getAxis();
            else if (axis != direction.getAxis()) { axis = null; break; }
        }
        if (axis != null) return switch (axis) {
            case X -> box(0, min, min, 16, max, max);
            case Y -> box(min, 0, min, max, 16, max);
            case Z -> box(min, min, 0, max, max, 16);
        };
        VoxelShape shape = box(min, min, min, max, max, max);
        for (Direction direction : Direction.values()) {
            if (state.getValue(CONNECTIONS[direction.ordinal()])) {
                shape = Shapes.or(shape, box(
                        direction.getStepX() < 0 ? 0 : min,
                        direction.getStepY() < 0 ? 0 : min,
                        direction.getStepZ() < 0 ? 0 : min,
                        direction.getStepX() > 0 ? 16 : max,
                        direction.getStepY() > 0 ? 16 : max,
                        direction.getStepZ() > 0 ? 16 : max));
            }
        }
        return shape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }
}
