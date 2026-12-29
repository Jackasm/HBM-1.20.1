package com.hbm.blocks;

import com.hbm.items.armor.ArmorNo9;
import com.hbm_addons.handler.TorchLightHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class TemporaryLightBlock extends LightBlock {
    public TemporaryLightBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.LIGHT).noLootTable().lightLevel(state -> state.getValue(LEVEL)));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!level.isClientSide && !old.is(this)) level.scheduleTick(pos, this, 20);
    }

    public static void release(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || isClaimed(level, pos)) return;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof com.hbm.blocks.gas.BlockGasBase gas) {
            gas.setGlowing(level, pos, false);
        } else if (state.is(ModBlocks.TEMPORARY_LIGHT.get())) {
            level.removeBlock(pos, false);
        }
    }

    public static boolean isClaimed(Level level, BlockPos pos) {
        return TorchLightHandler.isTorchClaimed(level, pos) || ArmorNo9.lightCheck.keySet().stream()
                .anyMatch(light -> light.level == level && light.pos.equals(pos));
    }

    // Запланированный тик сохраняется в чанке, а список владельцев при перезапуске теряется.
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isClaimed(level, pos)) {
            level.scheduleTick(pos, this, 20);
        } else {
            level.removeBlock(pos, false);
        }
    }
}
