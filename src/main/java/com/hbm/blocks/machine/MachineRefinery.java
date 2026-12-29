package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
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

/**
 * Нефтеперерабатывающая установка Oil 1: мультиблок 3×3×9, как в 1.7.10
 * {@code MachineRefinery}.
 *
 * <p>Портов восемь, как в эталоне: по два на каждом из четырёх углов нижнего
 * слоя — угол обслуживает две грани (например, {@code (1,0,1)} смотрит на
 * восток и на юг). Клетки портов — углы формы, {@link #getAllPorts} даёт их в
 * локальных координатах, база сама делает из них extra-заглушки и считает
 * внешние подключения.</p>
 *
 * <p>При разборке предмет уходит с NBT (питание и все пять танков), слоты —
 * отдельными стаками, лут-таблицы нет — как у вышки и качалки.</p>
 */
public class MachineRefinery extends BlockDummyable {

    public MachineRefinery(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineRefinery(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    /** U D N S W E: 9 в высоту (эталон 8+1), 3×3 в основании. */
    @Override
    public int[] getDimensions() {
        return new int[]{8, 0, 1, 1, 1, 1};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    /** Восемь портовых граней эталона: четыре угла нижнего слоя по две грани. */
    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][]{
                {1, 0, 1, Direction.EAST.ordinal()},
                {1, 0, 1, Direction.SOUTH.ordinal()},
                {1, 0, -1, Direction.EAST.ordinal()},
                {1, 0, -1, Direction.NORTH.ordinal()},
                {-1, 0, 1, Direction.WEST.ordinal()},
                {-1, 0, 1, Direction.SOUTH.ordinal()},
                {-1, 0, -1, Direction.WEST.ordinal()},
                {-1, 0, -1, Direction.NORTH.ordinal()},
        };
    }

    /** Предмет с пятью танками и питанием; слоты выгружает {@link #handleDrops}. */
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

    /** Слоты (батарея и твёрдый остаток) при разрушении ядра — отдельными стаками. */
    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityMachineRefinery refinery)) return;

        ItemStackHandler inventory = refinery.getItemHandler();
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
        if (type == ModTileEntity.MACHINE_REFINERY.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineRefinery refinery) refinery.tick();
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
