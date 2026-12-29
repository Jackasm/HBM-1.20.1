package com.hbm.blocks.network;

import com.hbm.api.block.IToolable;
import com.hbm.tileentity.network.PaintableCableEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class PaintableCable extends BaseEntityBlock implements IToolable {
    public static final BooleanProperty COVERED = BooleanProperty.create("covered");
    public static final BooleanProperty OVERLAY = BooleanProperty.create("overlay");

    public PaintableCable(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(COVERED, false).setValue(OVERLAY, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COVERED, OVERLAY);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PaintableCableEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, com.hbm.tileentity.ModTileEntity.PAINTABLE_CABLE.get(),
                (world, pos, current, cable) -> cable.tick());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(COVERED) || !(player.getItemInHand(hand).getItem() instanceof BlockItem item)
                || !(level.getBlockEntity(pos) instanceof PaintableCableEntity cable)) return InteractionResult.PASS;
        BlockState cover = item.getBlock().defaultBlockState();
        if (cover.is(Blocks.GRASS_BLOCK) || cover.hasBlockEntity() || cover.getRenderShape() != RenderShape.MODEL
                || !cover.isSolidRender(level, pos)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            cable.setCover(cover);
            level.setBlockAndUpdate(pos, state.setValue(COVERED, true));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side, float x, float y, float z, ToolType tool) {
        if (!(level.getBlockEntity(pos) instanceof PaintableCableEntity cable)) return false;
        BlockState state = cable.getBlockState();
        if (tool == ToolType.SCREWDRIVER && state.getValue(COVERED)) {
            if (!level.isClientSide) {
                cable.setCover(Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(pos, state.setValue(COVERED, false));
            }
            return true;
        }
        if (tool != ToolType.DEFUSER) return false;
        if (!level.isClientSide) level.setBlockAndUpdate(pos, state.cycle(OVERLAY));
        return true;
    }
}
