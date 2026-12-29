package com.hbm.blocks.network;

import com.hbm.items.tool.*;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityDroneCrate;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class DroneCrate extends BaseEntityBlock {
    public DroneCrate() {
        super(Properties.of().strength(3).requiresCorrectToolForDrops().sound(SoundType.METAL));
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityDroneCrate(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModTileEntity.DRONE_CRATE.get(), (l, p, s, t) -> t.tick());
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        var item = player.getItemInHand(hand).getItem();
        if (item instanceof ItemDroneLinker || item instanceof ItemDrone)
            return InteractionResult.PASS;
        if (player instanceof ServerPlayer server
                && level.getBlockEntity(pos) instanceof TileEntityDroneCrate tile)
            NetworkHooks.openScreen(server, tile, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(
            BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide
                && !state.is(next.getBlock())
                && level.getBlockEntity(pos) instanceof TileEntityDroneCrate tile)
            for (int i = 0; i < tile.inventory.getSlots(); i++)
                Containers.dropItemStack(
                        level,
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        tile.inventory.getStackInSlot(i));
        super.onRemove(state, level, pos, next, moving);
    }
}
