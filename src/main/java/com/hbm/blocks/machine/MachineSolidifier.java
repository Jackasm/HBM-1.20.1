package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineSolidifier extends BlockDummyable {
    public MachineSolidifier(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{3, 0, 1, 1, 1, 1}; }

    @Override public int getZOffset() { return -1; }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][] {
            {0, 3, 0, Direction.UP.ordinal()},
            {0, 0, 0, Direction.DOWN.ordinal()},
            {1, 1, 0, Direction.EAST.ordinal()},
            {-1, 1, 0, Direction.WEST.ordinal()},
            {0, 1, 1, Direction.SOUTH.ordinal()},
            {0, 1, -1, Direction.NORTH.ordinal()}
        };
    }

    @Override public @NotNull InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos,
            @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        return standardOpenBehavior(level, pos, player, getGuiID()) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Nullable @Override public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineSolidifier(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return null;
    }

    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (level.isClientSide || type != ModTileEntity.MACHINE_SOLIDIFIER.get()) return null;
        return (lvl, pos, st, tile) -> { if (tile instanceof TileEntityMachineSolidifier machine) machine.tick(); };
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 100.0F).noOcclusion().noLootTable();
    }
}
