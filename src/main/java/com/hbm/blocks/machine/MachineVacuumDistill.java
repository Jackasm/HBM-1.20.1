package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.IPersistentNBT;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.items.ItemStackHandler;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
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

public class MachineVacuumDistill extends BlockDummyable {

    public MachineVacuumDistill(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineVacuumDistill(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Override
    public int[] getDimensions() {
        return new int[]{8, 0, 1, 1, 1, 1};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][]{
                {1, 0, -1, Direction.NORTH.ordinal()},
                {-1, 0, -1, Direction.NORTH.ordinal()},
                {1, 0, -1, Direction.EAST.ordinal()},
                {-1, 0, -1, Direction.WEST.ordinal()},
                {1, 0, 1, Direction.SOUTH.ordinal()},
                {-1, 0, 1, Direction.SOUTH.ordinal()},
                {1, 0, 1, Direction.EAST.ordinal()},
                {-1, 0, 1, Direction.WEST.ordinal()},
        };
    }

    /** Идентификатор жидкости в руке задаёт тип входа (ГУИ появится отдельно). */
    @Override
    public @NotNull net.minecraft.world.InteractionResult use(@NotNull BlockState state, @NotNull Level level,
                                                              @NotNull BlockPos pos, @NotNull net.minecraft.world.entity.player.Player player,
                                                              @NotNull net.minecraft.world.InteractionHand hand,
                                                              @NotNull net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide) return net.minecraft.world.InteractionResult.SUCCESS;
        var held = player.getItemInHand(hand);
        if (held.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier identifier) {
            BlockPos core = findCore(level, pos);
            if (core != null && level.getBlockEntity(core) instanceof TileEntityMachineVacuumDistill vacuum) {
                vacuum.tanks[0].setType(identifier.getType(level, core, held));
                vacuum.setChanged();
                return net.minecraft.world.InteractionResult.CONSUME;
            }
        }
        return super.use(state, level, pos, player, hand, hit);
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
        if (!(level.getBlockEntity(pos) instanceof TileEntityMachineVacuumDistill machine)) return;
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
        if (type == ModTileEntity.MACHINE_VACUUM_DISTILL.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineVacuumDistill vacuum) vacuum.tick();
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