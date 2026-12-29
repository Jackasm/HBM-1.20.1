package com.hbm.blocks.bomb;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class DigammaMatter extends Block {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 7);

    public DigammaMatter() {
        super(Properties.of().strength(-1F, 18000000F).noCollission().noOcclusion().noLootTable());
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
            net.minecraft.world.level.BlockGetter level, BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        RandomSource random = RandomSource.create(pos.asLong() ^ (long) state.getValue(AGE));
        return Block.box(random.nextInt(9), random.nextInt(9), random.nextInt(9),
                16 - random.nextInt(9), 16 - random.nextInt(9), 16 - random.nextInt(9));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && !oldState.is(this)) {
            level.scheduleTick(pos, this, 10 + level.random.nextInt(40));
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        if (age >= 7) return;
        // Как в оригинале: шесть соседей по граням и двенадцать по рёбрам.
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
                    if (distance == 0 || distance >= 3) continue;
                    BlockPos target = pos.offset(x, y, z);
                    if (level.hasChunkAt(target) && !level.getBlockState(target).is(this)) {
                        level.setBlockAndUpdate(target, defaultBlockState().setValue(AGE, age + 1));
                    }
                }
            }
        }
    }
}
