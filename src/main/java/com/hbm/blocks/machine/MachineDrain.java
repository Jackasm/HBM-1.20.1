package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityMachineDrain;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class MachineDrain extends BlockDummyable {
    public MachineDrain() {
        super(Properties.of().strength(5, 10).sound(SoundType.METAL).noOcclusion().noLootTable());
    }

    @Override
    public int[] getDimensions() {
        return new int[] {0, 0, 2, 0, 0, 0};
    }

    @Override
    public int getZOffset() {
        return 0;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityMachineDrain(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return isCore(state)
                ? createTickerHelper(
                        type, ModTileEntity.MACHINE_DRAIN.get(), TileEntityMachineDrain::tick)
                : null;
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        var core = findCore(level, pos);
        if (core == null
                || player.isShiftKeyDown()
                || !(level.getBlockEntity(core) instanceof TileEntityMachineDrain drain))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            if (stack.getItem() instanceof IItemFluidIdentifier id) {
                var type = id.getType(level, core, stack);
                if (type == null) return InteractionResult.FAIL;
                drain.tank.setType(type);
                drain.setChanged();
            }
            player.displayClientMessage(
                    Component.translatable(
                            "block.hbm.machine_drain.status",
                            drain.tank.getTankType().getDescription(),
                            drain.tank.getFill()),
                    true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
