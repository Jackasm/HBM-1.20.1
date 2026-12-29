package com.hbm.tileentity.machine.oil;

import com.hbm.blocks.ModBlockTags;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.gas.BlockGasBase;
import com.hbm.blocks.generic.BlockOreBasalt;
import com.hbm.inventory.container.ContainerMachineOilWell;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Нефтяная вышка (derrick): первая машина на бурильной основе.
 *
 * <p>Числа эталона 1.7.10: буфер 100 000 HE, 100 HE за попытку, попытка раз
 * в 50 тиков, с пятна — 500 мБ нефти и 100..500 мБ газа, шанс истощения 5 %.
 * Побочные газы при бурении урановой и асбестовой руды определяются по
 * Forge block tags, а не по старому OreDictionary предметов.</p>
 */
public class TileEntityMachineOilWell extends TileEntityOilDrillBase {

    protected static final long MAX_POWER = 100_000;
    protected static final int CONSUMPTION = 100;
    protected static final int DELAY = 50;
    protected static final int OIL_PER_DEPOSIT = 500;
    protected static final int GAS_PER_DEPOSIT_MIN = 100;
    protected static final int GAS_PER_DEPOSIT_MAX = 500;
    protected static final double DRAIN_CHANCE = 0.05D;

    public TileEntityMachineOilWell(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_OIL_WELL.get(), pos, state);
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
    public void onSuck(int x, int y, int z) {
        if (level == null) return;

        level.playSound(null,
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5,
                SoundEvents.GENERIC_SPLASH,
                SoundSource.NEUTRAL,
                2.0F, 0.5F);

        tanks[0].setFill(Math.min(tanks[0].getFill() + OIL_PER_DEPOSIT, tanks[0].getMaxFill()));
        int gas = GAS_PER_DEPOSIT_MIN + level.random.nextInt(GAS_PER_DEPOSIT_MAX - GAS_PER_DEPOSIT_MIN + 1);
        tanks[1].setFill(Math.min(tanks[1].getFill() + gas, tanks[1].getMaxFill()));

        if (level.random.nextDouble() < DRAIN_CHANCE) {
            level.setBlock(new BlockPos(x, y, z),
                    com.hbm.blocks.ModBlocks.ORE_OIL_EMPTY.get().defaultBlockState(), 3);
        }
        setChanged();
    }

    /**
     * Legacy 1.7.10 onDrill(int y): uranium ore emits dense radon, asbestos
     * ore emits airborne asbestos above the 10-block-tall derrick.
     *
     * Called by TileEntityOilDrillBase.tryDrill BEFORE it replaces the
     * drilled block with an oil pipe, so the original ore can be classified.
     */
    @Override
    public void onDrill(BlockPos drillPos) {
        if (level == null || level.isClientSide || !level.hasChunkAt(drillPos)) return;

        BlockState drilled = level.getBlockState(drillPos);
        BlockState gas;

        if (drilled.is(ModBlockTags.ORE_URANIUM)) {
            gas = ModBlocks.GAS_RADON_DENSE.get().defaultBlockState();
        } else if (drilled.is(ModBlockTags.ORE_ASBESTOS)
                || (drilled.getBlock() instanceof BlockOreBasalt
                    && drilled.getValue(BlockOreBasalt.TYPE) == BlockOreBasalt.EnumBasaltOreType.ASBESTOS)) {
            // Basalt uses one block with a TYPE property for every mineral,
            // so it cannot be classified correctly by a block tag alone.
            gas = ModBlocks.GAS_ASBESTOS.get().defaultBlockState();
        } else {
            return;
        }

        // The original code mixed j/k in both the checked and written
        // positions. Use the SAME destination for replaceability and set.
        // The derrick occupies y=coreY..coreY+9; exhaust is at coreY+10.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos exhaustPos = worldPosition.offset(dx, 10, dz);
                if (!level.isInWorldBounds(exhaustPos) || !level.hasChunkAt(exhaustPos)) continue;

                BlockState existing = level.getBlockState(exhaustPos);
                // Do not displace a different gas, water, machinery or BE.
                if (existing.getBlock() instanceof BlockGasBase
                        || !existing.getFluidState().isEmpty()
                        || !existing.canBeReplaced()
                        || level.getBlockEntity(exhaustPos) != null) continue;

                level.setBlock(exhaustPos, gas, 3);
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.oilWell");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory inventory, @NotNull Player player) {
        return new ContainerMachineOilWell(windowId, inventory, this);
    }

    public static Production production() {
        return new Production(OIL_PER_DEPOSIT, GAS_PER_DEPOSIT_MIN, GAS_PER_DEPOSIT_MAX, 0);
    }
}
