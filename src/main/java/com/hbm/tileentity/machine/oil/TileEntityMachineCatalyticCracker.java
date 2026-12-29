package com.hbm.tileentity.machine.oil;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.CrackingRecipes;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Каталитический крекер Oil 2: жидкость + пар → две жидкости и отработанный пар.
 *
 * <p>Питания нет — только жидкости. Раз в 5 тиков машина делает до двух
 * операций: 100 мБ входа + 200 мБ пара, на выходе объёмы из
 * {@link CrackingRecipes} и 2 мБ отработанного пара. Эталон: 1.7.10
 * {@code TileEntityMachineCatalyticCracker}.</p>
 */
public class TileEntityMachineCatalyticCracker extends TileEntityMachineBase
        implements IFluidStandardTransceiver {

    /** 0 — вход, 1 — пар, 2..3 — выходы, 4 — отработанный пар. */
    public final FluidTankHBM[] tanks = new FluidTankHBM[5];

    public TileEntityMachineCatalyticCracker(BlockPos pos, BlockState state) {
        this(ModTileEntity.MACHINE_CATALYTIC_CRACKER.get(), pos, state);
    }

    public TileEntityMachineCatalyticCracker(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                             BlockPos pos, BlockState state) {
        super(type, pos, state);
        tanks[0] = new FluidTankHBM(Fluids.BITUMEN.get(), 4_000);
        tanks[1] = new FluidTankHBM(Fluids.STEAM.get(), 8_000);
        tanks[2] = new FluidTankHBM(Fluids.OIL.get(), 4_000);
        tanks[3] = new FluidTankHBM(Fluids.PETROLEUM.get(), 4_000);
        tanks[4] = new FluidTankHBM(Fluids.SPENTSTEAM.get(), 800);
    }

    public void tick() {
        if (level == null || level.isClientSide) return;

        setupTanks();

        if (level.getGameTime() % 5 == 0) {
            crack();
        }

        updateConnections();
        networkPackNT(25);
    }

    private void updateConnections() {
        for (var port : getPortConnections()) {
            BlockPos pos = port.pos();
            Direction dir = port.dir();

            // Два входных резервуара.
            for (int i = 0; i < 2; i++) {
                FluidTankHBM tank = tanks[i];

                if (tank.getTankType() != Fluids.NONE.get()) {
                    trySubscribe(tank.getTankType(), level, pos, dir);
                }
            }

            // Три выходных резервуара.
            for (int i = 2; i < tanks.length; i++) {
                FluidTankHBM tank = tanks[i];

                if (tank.getFill() > 0
                        && tank.getTankType() != Fluids.NONE.get()) {
                    sendFluid(tank, level, pos, dir);
                }
            }
        }
    }

    private void crack() {
        CrackingRecipes.CrackingRecipe recipe = CrackingRecipes.getCracking(tanks[0].getTankType());
        if (recipe == null) return;

        // Эталон делает две операции за вызов, если хватает и места, и пара.
        for (int i = 0; i < 2; i++) {
            if (tanks[0].getFill() < 100 || tanks[1].getFill() < 200 || !hasSpace(recipe)) return;
            tanks[0].setFill(tanks[0].getFill() - 100);
            tanks[1].setFill(tanks[1].getFill() - 200);
            tanks[2].setFill(tanks[2].getFill() + recipe.fill1());
            tanks[3].setFill(tanks[3].getFill() + recipe.fill2());
            tanks[4].setFill(tanks[4].getFill() + 2);
            setChanged();
        }
    }

    private boolean hasSpace(CrackingRecipes.CrackingRecipe recipe) {
        return tanks[2].getFill() + recipe.fill1() <= tanks[2].getMaxFill()
                && tanks[3].getFill() + recipe.fill2() <= tanks[3].getMaxFill()
                && tanks[4].getFill() + 2 <= tanks[4].getMaxFill();
    }

    private void setupTanks() {
        CrackingRecipes.CrackingRecipe recipe = CrackingRecipes.getCracking(tanks[0].getTankType());
        if (recipe == null) {
            tanks[2].setType(Fluids.NONE.get());
            tanks[3].setType(Fluids.NONE.get());
            tanks[4].setType(Fluids.NONE.get());
            return;
        }
        tanks[1].setType(Fluids.STEAM.get());
        tanks[2].setType(recipe.out1());
        tanks[3].setType(recipe.out2());
        tanks[4].setType(Fluids.SPENTSTEAM.get());
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        for (FluidTankHBM tank : tanks) tank.serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        for (FluidTankHBM tank : tanks) tank.deserialize(buf);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "t" + i);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        for (int i = 0; i < tanks.length; i++) tanks[i].readFromNBT(tag, "t" + i);
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{tanks[0], tanks[1]};
    }

    @Override
    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{tanks[2], tanks[3], tanks[4]};
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        if (dir == null) return false;
        for (FluidTankHBM tank : tanks) {
            if (tank.getTankType() == type) return true;
        }
        return false;
    }
}
