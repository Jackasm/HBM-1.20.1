package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.items.machine.ItemScraps;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Original large arc furnace: two regions, six inventory/power ports and a five-block-tall body. */
public class MachineArcFurnaceLarge extends BlockDummyable {

    public MachineArcFurnaceLarge(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineArcFurnaceLarge(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower();
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_ARC_FURNACE_LARGE.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineArcFurnaceLarge furnace) furnace.tick();
            };
        }
        return null;
    }

    /** Rotate the entire multiblock, including ports and FACING-based rendering, by 180 degrees. */
    @Override
    protected Direction getDirModified(Direction direction) {
        return direction.getOpposite();
    }

    @Override
    public int[] getDimensions() {
        return new int[]{4, 0, 2, 2, 2, 2};
    }

    @Override
    public int[][] getAllDimensions() {
        // Unlike a bounding box, this preserves the narrower extra region of the original.
        return new int[][] {
                {4, 0, 2, 2, 2, 2},
                {4, 0, 3, -2, 1, 1}
        };
    }

    /** Center the clicked near-edge cell on the five-wide main body. */
    @Override
    protected int getPlacementLateralOffset() {
        return 0;
    }

    @Override
    public int getZOffset() {
        return 2;
    }

    @Override
    public int[][] getAllPorts(Direction direction) {
        return new int[][] {
                {1, 0, 2, Direction.SOUTH.get3DDataValue()},
                {-1, 0, 2, Direction.SOUTH.get3DDataValue()},
                {2, 0, 1, Direction.EAST.get3DDataValue()},
                {2, 0, -1, Direction.EAST.get3DDataValue()},
                {-2, 0, 1, Direction.WEST.get3DDataValue()},
                {-2, 0, -1, Direction.WEST.get3DDataValue()}
        };
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand,
            @NotNull BlockHitResult hit) {
        if (!player.isShiftKeyDown() && player.getItemInHand(hand).getItem() instanceof ShovelItem) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            BlockPos core = findCore(level, pos);
            if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineArcFurnaceLarge furnace))
                return InteractionResult.PASS;
            for (MaterialStack material : furnace.liquids) {
                ItemStack scrap = ItemScraps.create(material.copy());
                if (!player.getInventory().add(scrap)) player.drop(scrap, false);
            }
            furnace.liquids.clear();
            furnace.setChanged();
            return InteractionResult.CONSUME;
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    public static Properties createProperties() {
        return BlockDummyable.createProperties().strength(5.0F, 10.0F).noOcclusion();
    }
}
