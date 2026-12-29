package com.hbm.blocks.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityRadioAutocal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class RadioAutocal extends BlockDummyable {
    public RadioAutocal(Properties properties) {
        super(properties);
    }

    @Override public int[] getDimensions() { return new int[] {1, 0, 0, 0, 0, 0}; }
    @Override public int getZOffset() { return 0; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityRadioAutocal(pos, state);
        return null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || !isCore(state) ? null
                : createTickerHelper(type, ModTileEntity.RADIO_AUTOCAL.get(), (world, pos, block, tile) -> tile.tick());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityRadioAutocal tile)) return InteractionResult.PASS;
        if (level.isClientSide) com.hbm.inventory.gui.RadioAutocalScreen.open(tile);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
