package com.hbm.blocks.network;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityPowerPylon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SoundType;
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

public class PowerPylon extends BlockDummyable implements ITooltipProvider {
    public enum Kind { SMALL, MEDIUM, MEDIUM_TRANSFORMER }

    private final Kind kind;
    private final boolean steel;

    public PowerPylon(Kind kind, boolean steel) {
        super(Properties.of().strength(5F, 10F).sound(steel ? SoundType.METAL : SoundType.WOOD)
                .requiresCorrectToolForDrops().noOcclusion().noLootTable());
        this.kind = kind;
        this.steel = steel;
    }

    public boolean steel() { return steel; }
    public boolean medium() { return kind != Kind.SMALL; }
    public boolean transformer() { return kind == Kind.MEDIUM_TRANSFORMER; }

    @Override public int[] getDimensions() { return new int[]{medium() ? 6 : 4, 0, 0, 0, 0, 0}; }
    @Override public int getZOffset() { return 0; }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityPowerPylon(pos, state) : null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || !isCore(state) ? null : createTickerHelper(type, ModTileEntity.POWER_PYLON.get(),
                (world, pos, current, pylon) -> pylon.tick());
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !state.is(next.getBlock())
                && level.getBlockEntity(pos) instanceof TileEntityPowerPylon pylon) {
            pylon.disconnectAll();
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || com.hbm.util.ColorUtil.getColorFromDye(held) == 0) return InteractionResult.PASS;
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityPowerPylon pylon)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return pylon.setColor(held, player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override public String[] getTooltipKeys(ItemStack stack) {
        if (!medium()) return new String[]{"tooltip.hbm.connection.type.single", "hbm.pylon.range25"};
        return new String[]{"hbm.pylon.triple", "hbm.pylon.range45",
                transformer() ? "hbm.pylon.transformer" : "hbm.pylon.overhead"};
    }
}
