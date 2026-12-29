package com.hbm.blocks.bomb;

import com.hbm.blocks.BlockDummyable;
import com.hbm.interfaces.IBomb;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.bomb.TileEntityLaunchPadLarge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class LaunchPadLarge extends BlockDummyable implements IBomb {

    private static final VoxelShape SHAPE = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    public static final DirectionProperty FACING = DirectionalBlock.FACING;

    public LaunchPadLarge(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return Properties.of()
                .strength(5.0F, 10.0F)
                .noOcclusion();
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    /**
     * Площадка не занимает весь куб: без пустого отсечения соседние блоки
     * прячут грани, будто рядом сплошной куб.
     */
    @Override
    public @NotNull VoxelShape getOcclusionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return Shapes.empty();
    }

    /**
     * Без тикера {@code tick()} не вызывается вовсе: не заряжался аккумулятор,
     * не переключались баки под топливо ракеты и не уезжала ракета на клиент.
     */
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (isCore(state) && type == com.hbm.tileentity.ModTileEntity.LAUNCH_PAD_LARGE.get()) {
            return (level1, pos, state1, blockEntity) -> {
                if (blockEntity instanceof TileEntityLaunchPadLarge launchPad) {
                    launchPad.tick();
                }
            };
        }
        return null;
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntityLaunchPadLarge(pos, state);
        } else if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;

        BlockEntity te = level.getBlockEntity(core);
        if (te instanceof TileEntityLaunchPadLarge launchPad) {
            NetworkHooks.openScreen((ServerPlayer) player, launchPad, core);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getMachineItem() {
        return new ItemStack(this);
    }

    @Override
    public int[] getDimensions() {
        return new int[]{0, 0, 4, 4, 4, 4};
    }

    @Override
    public int getZOffset() {
        return -4;
    }

    @Override
    public BombReturnCode explode(Level level, BlockPos pos) {
        if (level.isClientSide) return BombReturnCode.UNDEFINED;

        BlockPos corePos = findCore(level, pos);
        if (corePos != null) {
            BlockEntity te = level.getBlockEntity(corePos);
            if (te instanceof TileEntityLaunchPadLarge launchPad) {
                return launchPad.launchFromDesignator();
            }
        }
        return BombReturnCode.UNDEFINED;
    }

    @Override
    public void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            BlockPos corePos = findCore(level, pos);
            if (corePos != null) {
                BlockEntity te = level.getBlockEntity(corePos);
                if (te instanceof TileEntityLaunchPadLarge launchPad) {
                    launchPad.updateRedstonePower(pos);
                }
            }
        }
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    }

    @Override
    protected void fillSpace(LevelAccessor level, BlockPos pos, BlockPos corePos, Direction dir) {
        super.fillSpace(level, pos, corePos, dir);

        Direction left = dir.getCounterClockWise();
        Direction right = dir.getClockWise();
        Direction forward = dir.getOpposite();
        Direction backward = dir;

        // 8 extra блоков по углам платформы
        BlockPos extra1 = corePos.relative(forward, 4).relative(left, 2);
        BlockPos extra2 = corePos.relative(forward, 4).relative(right, 2);
        BlockPos extra3 = corePos.relative(backward, 4).relative(left, 2);
        BlockPos extra4 = corePos.relative(backward, 4).relative(right, 2);
        BlockPos extra5 = corePos.relative(left, 4).relative(forward, 2);
        BlockPos extra6 = corePos.relative(left, 4).relative(backward, 2);
        BlockPos extra7 = corePos.relative(right, 4).relative(forward, 2);
        BlockPos extra8 = corePos.relative(right, 4).relative(backward, 2);

        makeExtra(level, extra1);
        makeExtra(level, extra2);
        makeExtra(level, extra3);
        makeExtra(level, extra4);
        makeExtra(level, extra5);
        makeExtra(level, extra6);
        makeExtra(level, extra7);
        makeExtra(level, extra8);
    }

}