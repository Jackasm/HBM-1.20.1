package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm_addons.config.AddonConfig;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityCargoContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CargoContainer extends BlockDummyable {

    public CargoContainer(Properties properties) {
        super(properties);
    }

    public boolean tryPlace(ServerLevel level, BlockPos pos, Direction facing, Player player) {
        if (!AddonConfig.enableCargoContainers) return false;
        int offset = -getZOffset();
        BlockPos corePos = pos.relative(facing, offset);

        if (!checkRequirement(level, pos, corePos, facing)) return false;

        BlockState coreState = getCoreState(facing);
        level.setBlock(corePos, coreState, 3);
        fillSpace(level, pos, corePos, facing);

        return true;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntityCargoContainer(pos, state);
        } else if (isExtra(state)) {
            return ModTileEntity.PROXY_COMBO.get().create(pos, state);
        }
        return null;
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.CARGO_CONTAINER.get()) {
            return (level1, pos, state1, blockEntity) -> {
                if (blockEntity instanceof TileEntityCargoContainer container) {
                    container.tick();
                }
            };
        }
        return null;
    }

    @Override
    public int[] getDimensions() {
        // up, down, north, south, west, east
        // Размеры как у цистерны: 2 вверх, 0 вниз, 1 север, 1 юг, 2 запад, 2 восток
        return new int[] {2, 0, 1, 1, 2, 2};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 20.0F)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY);
    }

    @Override
    protected void fillSpace(LevelAccessor level, BlockPos pos, BlockPos corePos, Direction dir) {
        super.fillSpace(level, pos, corePos, dir);

        int y = corePos.getY();

        // Устанавливаем extra-блоки по углам (как у цистерны)
        for (int dx : new int[]{-1, 1}) {
            for (int dz : new int[]{-1, 1}) {
                BlockPos extraPos = new BlockPos(
                        corePos.getX() + dx,
                        y,
                        corePos.getZ() + dz
                );

                if (level.getBlockState(extraPos).is(this)) {
                    this.makeExtra(level, extraPos);
                }
            }
        }
    }

}