package com.hbm.blocks.machine;

import com.hbm.api.fluid.IFluidConnectorBlock;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityFurnaceCombination;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FurnaceCombination extends BlockDummyable implements ITooltipProvider, IFluidConnectorBlock {

    public FurnaceCombination(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntityFurnaceCombination(pos, state);
        } else if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setInventory().setFluid();
        } else {
            return null;
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.FURNACE_COMBINATION.get()) {
            return (level1, pos, state1, blockEntity) -> {
                if (blockEntity instanceof TileEntityFurnaceCombination furnace) {
                    furnace.tick();
                }
            };
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;

        BlockEntity be = level.getBlockEntity(core);
        if (be instanceof TileEntityFurnaceCombination furnace) {
            NetworkHooks.openScreen((ServerPlayer) player, furnace, core);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, BlockGetter level, BlockPos pos, Direction dir) {
        // The oven exports fluid through its outer side walls and roof, including
        // ordinary dummy blocks which have no block entity.
        BlockPos core = pos;
        for (int step = 0; step <= 3; step++) {
            BlockState state = level.getBlockState(core);
            if (!state.is(this)) return false;
            if (isCore(state)) {
                return switch (dir.getAxis()) {
                    case X -> Math.abs(pos.getX() - core.getX()) == 1;
                    case Z -> Math.abs(pos.getZ() - core.getZ()) == 1;
                    case Y -> pos.getY() == core.getY() + 1;
                };
            }
            core = core.relative(getDummyFacing(state));
        }
        return false;
    }

    @Override
    public int[] getDimensions() {
        return new int[] {1, 0, 1, 1, 1, 1}; // up, down, north, south, west, east
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    public static Block.Properties createProperties() {
        return Block.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .sound(SoundType.STONE)
                .pushReaction(PushReaction.DESTROY)
                .requiresCorrectToolForDrops();
    }

}