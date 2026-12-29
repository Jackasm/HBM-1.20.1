package com.hbm.blocks.turret;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.turret.TileEntityTurretHowardDamaged;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TurretHowardDamaged extends TurretBaseNT {

    public TurretHowardDamaged(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntityTurretHowardDamaged(pos, state);
        }

        return null;
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.TURRET_HOWARD_DAMAGED.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityTurretHowardDamaged turret) {
                    turret.tick();
                }
            };
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    @Override
    public int[] getDimensions() {
        return new int[] {2, 0, 1, 0, 1, 0};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

}