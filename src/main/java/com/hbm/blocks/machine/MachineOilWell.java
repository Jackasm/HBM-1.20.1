package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.oil.TileEntityMachineOilWell;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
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
 * Нефтяная вышка: мультиблок 3×3×10 (ядро + 9 полных слоёв 3×3 над ним), как
 * 1.7.10 {@code MachineOilWell}.
 *
 * <p>Нижний слой — крест: ядро и четыре угловые опоры, четыре боковые клетки
 * остаются свободными. Это и есть четыре физических порта: жидкость и питание
 * подходят к граням самого ядра, как в эталоне
 * ({@code TilePortShapes.horizontal} — один порт в ядре и четыре связи по
 * горизонтали). Заглушки портов не перекрывают: в форме их просто нет.</p>
 *
 * <p>Форма — шесть регионов эталона, а не одна коробка 3×3×10: коробка закрыла
 * бы боковые клетки нижнего слоя и не пустила трубы к ядру. Набор позиций один
 * и тот же для проверки места, заливки и разборки
 * ({@link #getFilledPositions}).</p>
 *
 * <p>Разрушение: предмет вышки уходит с NBT (питание и оба танка,
 * {@link IPersistentNBT}), содержимое слотов — отдельными стаками. Взрыв при
 * заполненных танках — как в эталоне: 15F без дропа и без урона блокам
 * взрыва.</p>
 */
public class MachineOilWell extends BlockDummyable {

    public MachineOilWell(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        // Заглушки и «extra» вышке не нужны: порты — четыре свободные клетки у ядра.
        if (isCore(state)) return new TileEntityMachineOilWell(pos, state);
        return null;
    }

    /** Порядок в порте: U D N S W E. 10 слоёв в высоту, 3×3 в основании. */
    @Override
    public int[] getDimensions() {
        return new int[]{9, 0, 1, 1, 1, 1};
    }

    /**
     * Шесть регионов эталона {@code MultiblockHandlerXR}:
     * <ol>
     *   <li>над ядром — клетка на y+1 (ей накрывается центр второго слоя);</li>
     *   <li>башня 3×3 от y+1 до y+9 (9 полных слоёв);</li>
     *   <li>четыре угловые опоры в слое ядра y.</li>
     * </ol>
     * Итого 85 заглушек + ядро = 86 клеток. Боковые клетки слоя ядра
     * {@code (±1, 0, 0)} и {@code (0, 0, ±1)} не заняты ни одним регионом —
     * туда и встают трубы и кабели.
     */
    @Override
    public int[][] getAllDimensions() {
        return new int[][]{
                {1, -1, 0, 0, 0, 0},
                {8, 0, 1, 1, 1, 1, 0, 1, 0},
                {-1, 1, 0, 0, 0, 0, 1, 1, 1},
                {-1, 1, 0, 0, 0, 0, -1, 1, 1},
                {-1, 1, 0, 0, 0, 0, 1, 1, -1},
                {-1, 1, 0, 0, 0, 0, -1, 1, -1},
        };
    }

    @Override
    public int getZOffset() {
        return 0;
    }

    /**
     * Общий обработчик мультиблоков выдаёт ровно один предмет при демонтаже.
     * Питание и жидкости сохраняются в NBT, слоты выпадают отдельно.
     */
    @Override
    public java.util.List<ItemStack> getMachineDrops(Level level, BlockPos corePos, BlockState coreState,
                                                      @Nullable BlockEntity coreBe) {
        if (coreBe instanceof IPersistentNBT persistent) return persistent.getDrops(this);
        return super.getMachineDrops(level, corePos, coreState, coreBe);
    }

    /** Слоты (батарея и улучшения) при разрушении ядра — отдельными стаками. */
    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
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

    /**
     * Взрыв заполненных танков — эталон {@code MachineOilWell.onBlockExploded}:
     * танки обнуляются, затем blast 15F без дропа и с эффектом
     * {@code composeEffectSmall}. Повторный вызов от соседней заглушки того же
     * взрыва уже не срабатывает — танки пусты.
     */
    @Override
    public void wasExploded(@NotNull Level level, @NotNull BlockPos pos, @NotNull Explosion explosion) {
        if (level.isClientSide) return;

        BlockPos core = findCore(level, pos);
        if (core == null) return;
        if (!(level.getBlockEntity(core) instanceof TileEntityMachineOilWell well)) return;
        if (well.tanks[0].getFill() <= 0 && well.tanks[1].getFill() <= 0) return;

        well.tanks[0].setFill(0);
        well.tanks[1].setFill(0);

        ExplosionVNT blast = new ExplosionVNT(level, core.getX() + 0.5, core.getY() + 0.5, core.getZ() + 0.5, 15F);
        blast.setBlockAllocator(new BlockAllocatorStandard(24));
        blast.setBlockProcessor(new BlockProcessorStandard().setNoDrop());
        blast.setEntityProcessor(new EntityProcessorStandard());
        blast.setPlayerProcessor(new PlayerProcessorStandard());
        blast.explode();

        ExplosionCreator.composeEffectSmall(level, core.getX() + 0.5, core.getY() + 0.5, core.getZ() + 0.5);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_OIL_WELL.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineOilWell well) {
                    well.tick();
                }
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
