package com.hbm.blocks.machine;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityWasteDrum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class WasteDrum extends Block implements EntityBlock {
    public WasteDrum() {
        super(Properties.of().strength(5F, 10F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityWasteDrum(pos, state);
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModTileEntity.MACHINE_WASTE_DRUM.get()) return null;
        return (world, pos, current, tile) -> {
            if (tile instanceof TileEntityWasteDrum drum) drum.serverTick();
        };
    }
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof TileEntityWasteDrum drum)
            NetworkHooks.openScreen(serverPlayer, drum, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityWasteDrum drum) drum.dropInventory();
        super.onRemove(state, level, pos, replacement, moving);
    }
    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (Direction dir : Direction.values()) {
            if (dir == Direction.DOWN || !level.getBlockState(pos.relative(dir)).is(Blocks.WATER)) continue;
            double x = pos.getX() + (dir.getStepX() == 0 ? random.nextDouble() : 0.5 + dir.getStepX() * (0.5 + random.nextDouble() * 0.125));
            double y = pos.getY() + (dir.getStepY() == 0 ? random.nextDouble() : 0.5 + dir.getStepY() * (0.5 + random.nextDouble() * 0.125));
            double z = pos.getZ() + (dir.getStepZ() == 0 ? random.nextDouble() : 0.5 + dir.getStepZ() * (0.5 + random.nextDouble() * 0.125));
            level.addParticle(ParticleTypes.BUBBLE, x, y, z, 0, 0.2, 0);
        }
    }
}
