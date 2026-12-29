package com.hbm.blocks.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityLargePylon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class LargePylon extends BlockDummyable implements ITooltipProvider {
    public LargePylon(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{13, 0, 1, 1, 1, 1}; }
    @Override public int getZOffset() { return 0; }

    @Override protected Direction getPlacementDirection(Player player) {
        return switch (Mth.floor(player.getYRot() / 45.0F + 0.5D) & 3) {
            case 1 -> Direction.EAST;
            case 2 -> Direction.SOUTH;
            case 3 -> Direction.WEST;
            default -> Direction.NORTH;
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityLargePylon(pos, state) : null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.LARGE_PYLON.get()) return null;
        return (world, pos, current, entity) -> ((TileEntityLargePylon) entity).tick();
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !state.is(next.getBlock())
                && level.getBlockEntity(pos) instanceof TileEntityLargePylon pylon) {
            pylon.disconnectAll();
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || com.hbm.util.ColorUtil.getColorFromDye(held) == 0) return InteractionResult.PASS;
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityLargePylon pylon)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return pylon.setColor(held, player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override public String[] getTooltipKeys(ItemStack stack) {
        return new String[]{"hbm.large_pylon.quad", "hbm.large_pylon.range", "hbm.large_pylon.substation"};
    }
}
