package com.hbm.blocks.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.material.PushReaction;

/**
 * Невидимая клетка луча прожектора: только свет 15 и нулевая непрозрачность.
 *
 * Обрезка луча держится на событиях блока, как в 1.7.10 у {@code SpotlightBeam}:
 * замена клетки на твёрдый блок гасит хвост, снятие блока рядом — просит лампу
 * пересобрать луч. Битовой маски направлений здесь нет: принадлежность клетки
 * источнику определяется сканом в {@link BlockSpotlight#hasOtherSource}.
 */
public class BlockSpotlightBeam extends Block {

    public BlockSpotlightBeam() {
        super(Properties.of()
                .mapColor(MapColor.NONE)
                .noCollission()
                .noOcclusion()
                .replaceable()
                .randomTicks()
                .instabreak()
                .noLootTable()
                .lightLevel(state -> 15)
                .pushReaction(PushReaction.DESTROY));
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !newState.is(this)) {
            // Клетку занял твёрдый блок: хвост за ним больше не освещён.
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                while (level.getBlockState(next).is(this)) {
                    if (!BlockSpotlight.hasOtherSource(level, next, null)) {
                        level.removeBlock(next, false);
                    }
                    next = next.relative(direction);
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide) return;
        // Луч рядом — это наша же пересборка, каскад не нужен.
        if (block instanceof BlockSpotlightBeam) return;
        // Препятствие убрали: лампа должна добрать луч до прежней длины.
        BlockSpotlight.restoreFromLamps(level, pos);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Страховка от осиротевших клеток: если источник не находится, клетка уходит.
        if (!BlockSpotlight.hasOtherSource(level, pos, null)) {
            level.removeBlock(pos, false);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
}
