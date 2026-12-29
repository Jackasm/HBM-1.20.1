package com.hbm.tileentity.machine.oil;

import com.hbm.blocks.ModBlockTags;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.gas.BlockGasBase;
import com.hbm.blocks.generic.BlockOreBasalt;
import com.hbm.inventory.container.ContainerMachineOilWell;
import com.hbm.tileentity.ModTileEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Качалка: та же бурильная основа, но быстрее и жирнее.
 *
 * <p>Числа эталона 1.7.10: буфер 250 000 HE, 200 HE за попытку, попытка раз
 * в 25 тиков, с пятна 750 мБ нефти и 50..250 мБ газа, шанс истощения 2,5 %.
 * Внешний вид — вращающийся ротор: {@code rot}/{@code prevRot}/{@code speed}
 * для рендерера, скорость приходит пакетом с сервера.</p>
 */
public class TileEntityMachinePumpjack extends TileEntityOilDrillBase {

    protected static final long MAX_POWER = 250_000;
    protected static final int CONSUMPTION = 200;
    protected static final int DELAY = 25;
    protected static final int OIL_PER_DEPOSIT = 750;
    protected static final int GAS_PER_DEPOSIT_MIN = 50;
    protected static final int GAS_PER_DEPOSIT_MAX = 250;
    protected static final double DRAIN_CHANCE = 0.025D;

    public float rot;
    public float prevRot;
    public float speed;

    public TileEntityMachinePumpjack(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileEntityMachinePumpjack(BlockPos pos, BlockState state) {
        this(ModTileEntity.MACHINE_PUMPJACK.get(), pos, state);
    }

    /**
     * Подключения через порты-заглушки: труба и кабель стоят снаружи порта,
     * прокси в порту пробрасывает их к ядру. Без этого качалка получала бы
     * питание и отдавала нефть только через грани ядра, закрытые телом.
     */
    @Override
    protected java.util.List<com.hbm.util.Library.PosDir> getPortConnections() {
        if (level == null) return java.util.List.of();
        BlockState state = level.getBlockState(worldPosition);
        if (state.getBlock() instanceof com.hbm.blocks.machine.MachinePumpjack pumpjack) {
            return pumpjack.getPortConnections(worldPosition,
                    state.getValue(com.hbm.blocks.BlockDummyable.FACING));
        }
        return java.util.List.of();
    }

    /** Клиентская анимация: сервер только сообщает скорость. */
    public void clientTick() {
        if (level == null || !level.isClientSide) return;
        prevRot = rot;
        if (indicator == INDICATOR_WORKING) rot += speed;
        if (rot >= 360) {
            prevRot -= 360;
            rot -= 360;
        }
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    @Override
    public int getPowerReq() {
        return CONSUMPTION;
    }

    @Override
    public int getDelay() {
        return DELAY;
    }

    @Override
    public void onDrill(BlockPos drillPos) {
        if (level == null || level.isClientSide
                || !level.isInWorldBounds(drillPos)
                || !level.hasChunkAt(drillPos)) {
            return;
        }

        BlockState drilled = level.getBlockState(drillPos);
        BlockState gas;

        if (drilled.is(ModBlockTags.ORE_URANIUM)) {
            gas = ModBlocks.GAS_RADON_DENSE.get()
                    .defaultBlockState();

        } else if (drilled.is(ModBlockTags.ORE_ASBESTOS)
                || (drilled.getBlock() instanceof BlockOreBasalt
                && drilled.getValue(BlockOreBasalt.TYPE)
                == BlockOreBasalt.EnumBasaltOreType.ASBESTOS)) {

            gas = ModBlocks.GAS_ASBESTOS.get()
                    .defaultBlockState();

        } else {
            return;
        }

        // Четыре горизонтальные стороны ядра.
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos gasPos = worldPosition.relative(dir);

            if (!level.isInWorldBounds(gasPos)
                    || !level.hasChunkAt(gasPos)) {
                continue;
            }

            BlockState existing = level.getBlockState(gasPos);

            // Не заменяем части машины, жидкости,
            // другие газы и блоки с BlockEntity.
            if (existing.getBlock() instanceof BlockGasBase
                    || !existing.getFluidState().isEmpty()
                    || !existing.canBeReplaced()
                    || level.getBlockEntity(gasPos) != null) {
                continue;
            }

            level.setBlock(gasPos, gas, 3);
        }
    }

    @Override
    public void onSuck(int x, int y, int z) {
        if (level == null) return;

        tanks[0].setFill(Math.min(tanks[0].getFill() + OIL_PER_DEPOSIT, tanks[0].getMaxFill()));
        int gas = GAS_PER_DEPOSIT_MIN + level.random.nextInt(GAS_PER_DEPOSIT_MAX - GAS_PER_DEPOSIT_MIN + 1);
        tanks[1].setFill(Math.min(tanks[1].getFill() + gas, tanks[1].getMaxFill()));

        if (level.random.nextDouble() < DRAIN_CHANCE) {
            level.setBlock(new BlockPos(x, y, z),
                    com.hbm.blocks.ModBlocks.ORE_OIL_EMPTY.get().defaultBlockState(), 3);
        }
        setChanged();
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeFloat(indicator == INDICATOR_WORKING ? (5F + 2F * speedLevel) + (overLevel - 1F) * 10 : 0F);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        speed = buf.readFloat();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.pumpjack");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory inventory, @NotNull Player player) {
        return new ContainerMachineOilWell(windowId, inventory, this);
    }

    public static Production production() {
        return new Production(OIL_PER_DEPOSIT, GAS_PER_DEPOSIT_MIN, GAS_PER_DEPOSIT_MAX, 0);
    }
}
