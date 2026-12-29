package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** Невидимый свет: проверяет источник, поэтому пересекающиеся лучи не гасят друг друга. */
public final class TritiumLampBeam extends Block {
    public TritiumLampBeam(Properties properties) { super(properties); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) { if (!level.isClientSide) level.scheduleTick(pos, this, 4); }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (level.isClientSide) return;
        // Снятое препятствие должно восстановить луч без повторного включения лампы.
        for (Direction direction : Direction.values()) for (int i=1; i<=8; i++) {
            BlockPos sourcePos=pos.relative(direction,i);
            BlockState source=level.getBlockState(sourcePos);
            if (source.getBlock() instanceof TritiumLamp lamp && source.getValue(TritiumLamp.POWERED)) {
                lamp.propagate(level,sourcePos);
                return;
            }
            if (!source.isAir() && !source.is(ModBlocks.TRITIUM_LAMP_BEAM.get())) break;
        }
        level.scheduleTick(pos,this,4);
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.values()) for (int i = 1; i <= 8; i++) {
            BlockState source = level.getBlockState(pos.relative(direction, i));
            if (source.getBlock() instanceof TritiumLamp && source.getValue(TritiumLamp.POWERED)) { level.scheduleTick(pos, this, 4); return; }
            if (!source.is(ModBlocks.TRITIUM_LAMP_BEAM.get())) break;
        }
        level.removeBlock(pos, false);
    }
}
