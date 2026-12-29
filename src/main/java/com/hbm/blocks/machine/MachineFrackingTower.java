package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineFrackingTower;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineFrackingTower extends BlockDummyable {

    public MachineFrackingTower(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineFrackingTower(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Override public int[] getDimensions() { return new int[]{3,0,0,0,0,0}; }
    @Override public int[][] getAllDimensions() {
        return new int[][]{
            getDimensions(), {1,0,3,3,3,3,0,2,0},
            {-1,2,0,1,0,1,-3,2,-2}, {-1,2,0,1,0,1,2,2,-2},
            {-1,2,0,1,0,1,-3,2,3}, {-1,2,0,1,0,1,2,2,3},
            {10,-4,2,2,2,2}, {24,-9,1,1,1,1},
            {1,0,-2,3,1,1,0,15,0}
        };
    }
    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][]{
            {0,0,0,Direction.EAST.ordinal()}, {0,0,0,Direction.WEST.ordinal()},
            {0,0,0,Direction.SOUTH.ordinal()}, {0,0,0,Direction.NORTH.ordinal()}
        };
    }
    @Override public int getZOffset() { return 0; }

    /**
     * Предмет выходит здесь, с NBT (питание и оба танка), как у эталонной
     * качалки: лут-таблицы у блока нет. Содержимое слотов выгружает
     * {@link #handleDrops} при удалении ядра, поэтому дубля нет.
     */
    @Override
    public void playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
                                  @NotNull Player player) {
        if (!level.isClientSide && !player.isCreative()) {
            BlockPos core = findCore(level, pos);
            ItemStack drop = null;
            if (core != null && level.getBlockEntity(core) instanceof IPersistentNBT persistent) {
                for (ItemStack stack : persistent.getDrops(this)) drop = stack;
            }
            if (drop == null) drop = new ItemStack(this);
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    /** Слоты (батарея и улучшения) при разрушении ядра — отдельными стаками. */
    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityOilDrillBase drill)) return;

        ItemStackHandler inventory = drill.getItemHandler();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_FRACKING_TOWER.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineFrackingTower pumpjack) {
                    if (!lvl.isClientSide) pumpjack.tick();
                }
            };
        }
        return null;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 20.0F)
                .noOcclusion()
                .noLootTable();
    }
}
