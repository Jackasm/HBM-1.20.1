package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.IPersistentNBT;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.items.ItemStackHandler;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Catalytic reformer: 5x3 base and two upper regions (y=3..6), six original ports. */
public class MachineCatalyticReformer extends BlockDummyable {

    public MachineCatalyticReformer(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineCatalyticReformer(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Override
    public int[] getDimensions() {
        // Render/highlight bounds enclose all three real regions.
        return new int[]{6, 0, 1, 1, 2, 2};
    }

    @Override
    public int[][] getAllDimensions() {
        // Два верхних региона развёрнуты на 180° вместе с моделью вокруг ядра.
        // Основание симметрично; якорь установки и общий габарит сохраняются.
        return new int[][]{
                {2, 0, 1, 1, 2, 2},
                {3, -3, 0, 1, 2, -1},
                {6, -3, 1, 1, 0, 2},
        };
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    @Override
    public int[][] getAllPorts(Direction dir) {
        // Шесть граней попарно симметричны относительно ядра: разворот сохраняет их набор.
        return new int[][]{
                {2, 0, 0, Direction.EAST.ordinal()},
                {-2, 0, 0, Direction.WEST.ordinal()},
                {1, 0, 1, Direction.SOUTH.ordinal()},
                {-1, 0, 1, Direction.SOUTH.ordinal()},
                {1, 0, -1, Direction.NORTH.ordinal()},
                {-1, 0, -1, Direction.NORTH.ordinal()},
        };
    }


    /**
     * Break one multiblock part -> one machine item carrying tanks and power.
     * Loot tables are deliberately disabled to prevent extra machine items.
     */
    @Override
    public void playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos,
                                  @NotNull BlockState state, @NotNull Player player) {
        if (!level.isClientSide && !player.isCreative()) {
            BlockPos core = findCore(level, pos);
            ItemStack drop = null;
            if (core != null && level.getBlockEntity(core) instanceof IPersistentNBT persistent) {
                for (ItemStack stack : persistent.getDrops(this)) drop = stack;
            }
            if (drop == null) drop = new ItemStack(this);
            Containers.dropItemStack(level, pos.getX() + 0.5,
                    pos.getY() + 0.5, pos.getZ() + 0.5, drop);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    /** Remove battery, catalysts and containers as separate, nonduplicated drops. */
    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityMachineCatalyticReformer machine)) return;
        ItemStackHandler inventory = machine.getItemHandler();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5,
                        pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_CATALYTIC_REFORMER.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineCatalyticReformer reformer) reformer.tick();
            };
        }
        return null;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .noLootTable();
    }
}
