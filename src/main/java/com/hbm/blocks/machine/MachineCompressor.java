package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineCompressor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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

public class MachineCompressor extends BlockDummyable {

    public MachineCompressor(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineCompressor(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][] {
                {0, 0, -1, Direction.NORTH.get3DDataValue()},
                {1, 0, 0, Direction.EAST.get3DDataValue()},
                {-1, 0, 0, Direction.WEST.get3DDataValue()}
        };
    }

    @Override
    public int[] getDimensions() {
        return new int[]{2, 0, 1, 2, 1, 1};
    }

    @Override
    public int[][] getAllDimensions() {
        return new int[][]{
                {2, 0, 1, 2, 1, 1},
                {3, -3, 1, 1, 1, 1},
                {8, -4, 0, 0, 1, 1}
        };
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    /** Идентификатором жидкости задаём тип на входе; иначе — обычное открытие ГУИ. */
    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand,
                                          @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;

        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty() && held.getItem() instanceof IItemFluidIdentifier identifier
                && level.getBlockEntity(core) instanceof TileEntityMachineCompressor compressor) {
            FluidTypeHBM type = identifier.getType(level, core, held);
            compressor.tanks[0].setType(type);
            compressor.setChanged();
            player.displayClientMessage(
                    Component.translatable("hbm.text.changed_type_to")
                            .append(Component.literal(type.getLocalizedName()))
                            .append(Component.literal("!")), false);
            return InteractionResult.CONSUME;
        }

        return super.use(state, level, pos, player, hand, hit);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_COMPRESSOR.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineCompressor compressor) {
                    compressor.tick();
                }
            };
        }
        return null;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion();
    }
}
