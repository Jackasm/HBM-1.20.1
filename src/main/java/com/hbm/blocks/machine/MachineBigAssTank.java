package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.storage.TileEntityMachineBigAssTank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class MachineBigAssTank extends BlockDummyable {
    public MachineBigAssTank(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{5, 0, 4, 4, 4, 4}; }
    @Override public int getZOffset() { return -6; }

    @Override public int[][] getAllDimensions() {
        return new int[][] {
            getDimensions(), {4,0,5,-4,2,2}, {4,0,-4,5,2,2},
            {4,0,2,2,5,-4}, {4,0,2,2,-4,5},
            {3,0,6,-5,0,0}, {3,0,-5,6,0,0}
        };
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][] {{0,0,6,Direction.SOUTH.ordinal()}, {0,0,-6,Direction.NORTH.ordinal()}};
    }

    @Override public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineBigAssTank(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineBigAssTank tankEntity) tankEntity.tick();
        };
    }

    @Override public net.minecraft.world.@NotNull InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos,
                                                                        net.minecraft.world.entity.player.Player player, net.minecraft.world.@NotNull InteractionHand hand,
                                                                        net.minecraft.world.phys.@NotNull BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return super.use(state, level, pos, player, hand, hit);
        if (level.isClientSide) return net.minecraft.world.InteractionResult.SUCCESS;
        BlockPos core = findCore(level, pos);
        if (core == null) return net.minecraft.world.InteractionResult.PASS;
        var stack = player.getItemInHand(hand);
        if (level.getBlockEntity(core) instanceof TileEntityMachineBigAssTank tankEntity
                && stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier identifier) {
            var type = identifier.getType(level, core, stack);
            tankEntity.tank.setType(type);
            tankEntity.setChanged();
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Changed type to ")
                    .append(type.getDescription()).append("!")
                    .withStyle(net.minecraft.ChatFormatting.YELLOW));
        }
        return net.minecraft.world.InteractionResult.CONSUME;
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockPos core = findCore(level, pos);
        return core != null && level.getBlockEntity(core) instanceof TileEntityMachineBigAssTank tank
                ? tank.getComparatorPower() : 0;
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }
}
