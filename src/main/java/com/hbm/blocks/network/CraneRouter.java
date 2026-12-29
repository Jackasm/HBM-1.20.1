package com.hbm.blocks.network;

import com.hbm.tileentity.network.TileEntityCraneRouter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Six-port item router. Its filter rules live in the block entity. */
public class CraneRouter extends net.minecraft.world.level.block.BaseEntityBlock {
    public CraneRouter() {
        super(Properties.of().strength(5.0F, 10.0F)
                .sound(net.minecraft.world.level.block.SoundType.METAL).noOcclusion());
    }

    @Override public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer server
                && level.getBlockEntity(pos) instanceof TileEntityCraneRouter router)
            NetworkHooks.openScreen(server, router, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityCraneRouter(pos, state);
    }
}
