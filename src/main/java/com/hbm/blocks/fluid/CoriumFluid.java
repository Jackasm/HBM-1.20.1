package com.hbm.blocks.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.ForgeFlowingFluid;

public abstract class CoriumFluid extends ForgeFlowingFluid {

    public static final int MAX_AMOUNT = 5;
    public static final int TICK_DELAY = 30;

    protected CoriumFluid(Properties properties) {
        super(properties);
    }

    @Override
    public void tick(Level rawLevel, BlockPos pos, FluidState state) {
        if (!(rawLevel instanceof ServerLevel level)) return;
        if (!isSame(level.getFluidState(pos).getType())) {
            return;
        }

        int amount = getAmountAt(level, pos);

        // Сначала пытаемся переместить жидкость вниз.
        amount = transfer(level, pos, pos.below(), amount, amount);
        if (amount <= 0) {
            return;
        }

        // Затем выравниваем уровень по горизонтали.
        int offset = level.random.nextInt(4);
        Direction[] directions = {
                Direction.NORTH, Direction.EAST,
                Direction.SOUTH, Direction.WEST
        };

        for (int i = 0; i < directions.length; i++) {
            Direction direction = directions[(i + offset) % 4];
            BlockPos target = pos.relative(direction);
            if (!level.hasChunkAt(target)) {
                continue;
            }
            int targetAmount = getAmountAt(level, target);
            int difference = amount - targetAmount;
            if (difference < 2) {
                continue;
            }
            amount = transfer(level, pos, target, amount, difference / 2);
            if (amount <= 0) {
                return;
            }
        }

        if (level.getBlockState(pos).getBlock() instanceof CoriumBlock corium
                && level.hasChunkAt(pos.below())
                && !level.getBlockState(pos.below()).is(corium)
                && level.random.nextInt(10) == 0) {
            corium.onSolidify(level, pos, level.random);
            return;
        }
        level.scheduleTick(pos, level.getFluidState(pos).getType(), TICK_DELAY);
    }

    private int transfer(ServerLevel level, BlockPos source, BlockPos target,
                         int sourceAmount, int requested) {
        if (level.isOutsideBuildHeight(target) || !level.hasChunkAt(target)) {
            return sourceAmount;
        }

        BlockState targetState = level.getBlockState(target);
        int targetAmount = getAmountAt(level, target);
        if (!canOccupy(level, target, targetState)) {
            return sourceAmount;
        }

        int moved = Math.min(requested, Math.min(sourceAmount, MAX_AMOUNT - targetAmount));
        if (moved <= 0) {
            return sourceAmount;
        }

        int remaining = sourceAmount - moved;
        if (!setAmountAt(level, target, targetAmount + moved)) return sourceAmount;
        if (!setAmountAt(level, source, remaining)) {
            level.setBlock(target, targetState, Block.UPDATE_ALL);
            return sourceAmount;
        }
        return remaining;
    }

    private boolean canOccupy(ServerLevel level, BlockPos pos, BlockState state) {
        if (isSame(state.getFluidState().getType())) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.isAir() || state.canBeReplaced()) return true;
        // Не заменяем неразрушаемые блоки и чужие блок-сущности.
        if (state.getDestroySpeed(level, pos) < 0 || state.hasBlockEntity()) return false;
        int resistance = (int) (Math.sqrt(state.getBlock().getExplosionResistance()) * 3);
        return resistance < 1 || level.random.nextInt(resistance) == 0;
    }

    private int getAmountAt(ServerLevel level, BlockPos pos) {
        FluidState state = level.getFluidState(pos);
        if (!isSame(state.getType())) {
            return 0;
        }
        return Math.min(MAX_AMOUNT, state.getAmount());
    }

    private boolean setAmountAt(ServerLevel level, BlockPos pos, int amount) {
        if (amount <= 0) {
            return level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }

        FluidState fluidState;
        if (amount >= MAX_AMOUNT) {
            fluidState = getSource(false);
        } else {
            fluidState = getFlowing(amount, false);
        }

        if (!level.setBlock(pos, fluidState.createLegacyBlock(), Block.UPDATE_ALL)) return false;
        level.scheduleTick(pos, fluidState.getType(), TICK_DELAY);
        return true;
    }

    public static class Source extends CoriumFluid {
        public Source(Properties properties) {
            super(properties);
        }
        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
        @Override
        public int getAmount(FluidState state) {
            return 8; // Кодировка полного источника LiquidBlock; игровой объём ограничен MAX_AMOUNT.
        }
    }

    public static class Flowing extends CoriumFluid {
        public Flowing(Properties properties) {
            super(properties);
            registerDefaultState(getStateDefinition().any().setValue(LEVEL, MAX_AMOUNT - 1));
        }
        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }
    }
}
