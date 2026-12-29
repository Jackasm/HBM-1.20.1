package com.hbm.tileentity.network;

import com.hbm.api.block.ICrucibleAcceptor;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.api.fluid.IFluidStandardSender;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.blocks.network.FoundryChannel;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

public class TileEntityFoundryTank extends TileEntityFoundryBase implements IFluidStandardSender, IFluidReceiver {

    // A quarter of one powder is the smallest exact batch for the two unit systems.
    public static final int SODIUM_Q = MaterialShapes.DUST.q(1) / 4;
    public static final int SODIUM_MB = 25;
    private int sodiumRemainder;

    public int getSodiumRemainder() {
        return sodiumRemainder;
    }

    @Override
    public boolean canConnect(FluidTypeHBM fluid, Direction side) {
        return side == Direction.UP && fluid == Fluids.SODIUM.get();
    }

    // The basin stores foundry material, not a second independently drainable tank.
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[0]; }
    @Override public FluidTankHBM[] getSendingTanks() { return getAllTanks(); }

    private boolean importing() {
        return level != null && level.hasNeighborSignal(worldPosition);
    }

    @Override
    public long getDemand(FluidTypeHBM fluid, int pressure) {
        if (fluid != Fluids.SODIUM.get() || pressure != 0 || !importing()) return 0;
        if (amount > 0 && type != Mats.MAT_SODIUM) return 0;
        return Math.max(0, (getCapacity() - amount) / SODIUM_Q * SODIUM_MB - sodiumRemainder);
    }

    @Override
    public long transferFluid(FluidTypeHBM fluid, int pressure, long offered) {
        if (offered <= 0) return offered;
        int accepted = (int) Math.min(offered, getDemand(fluid, pressure));
        if (accepted <= 0) return offered;
        sodiumRemainder += accepted;
        if (sodiumRemainder >= SODIUM_MB) {
            type = Mats.MAT_SODIUM;
            amount += sodiumRemainder / SODIUM_MB * SODIUM_Q;
            sodiumRemainder %= SODIUM_MB;
        }
        sodiumChanged();
        return offered - accepted;
    }

    @Override
    public long getFluidAvailable(FluidTypeHBM fluid, int pressure) {
        if (fluid != Fluids.SODIUM.get() || pressure != 0 || importing()) return 0;
        int batches = type == Mats.MAT_SODIUM ? amount / SODIUM_Q : 0;
        return batches * SODIUM_MB + sodiumRemainder;
    }

    @Override
    public void useUpFluid(FluidTypeHBM fluid, int pressure, long used) {
        if (used <= 0 || used > getFluidAvailable(fluid, pressure)) return;
        // Only convert material when a receiver actually accepts the fluid.
        int batches = ((int) used - sodiumRemainder + SODIUM_MB - 1) / SODIUM_MB;
        amount -= batches * SODIUM_Q;
        sodiumRemainder += batches * SODIUM_MB - (int) used;
        if (amount == 0) type = null;
        sodiumChanged();
    }

    private void sodiumChanged() {
        lastType = type;
        lastAmount = amount;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("sodiumRemainder", sodiumRemainder);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        sodiumRemainder = Math.max(0, Math.min(SODIUM_MB - 1, tag.getInt("sodiumRemainder")));
    }

    public int nextUpdate;

    public TileEntityFoundryTank(BlockPos pos, BlockState state) {
        super(ModTileEntity.FOUNDRY_TANK.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityFoundryTank te) {
        TileEntityFoundryBase.serverTick(level, pos, state, te);

        if (te.type == null && te.amount != 0) te.amount = 0;

        if (te.importing()) {
            te.trySubscribe(Fluids.SODIUM.get(), level, pos.above(), Direction.UP);
        } else if (te.sodiumRemainder > 0 || te.type == Mats.MAT_SODIUM) {
            te.tryProvide(Fluids.SODIUM.get(), level, pos.above(), Direction.UP);
        }

        te.nextUpdate--;
        if (te.nextUpdate <= 0 && te.amount > 0 && te.type != null) {
            boolean hasOp = false;
            te.nextUpdate = level.random.nextInt(6) + 5;

            // Сначала пытаемся слить в танк снизу
            BlockEntity teBelow = level.getBlockEntity(pos.below());
            if (teBelow instanceof TileEntityFoundryTank tank) {
                if ((tank.type == null || tank.type == te.type) && tank.amount < tank.getCapacity()) {
                    tank.type = te.type;
                    int toFill = Math.min(te.amount, tank.getCapacity() - tank.amount);
                    te.amount -= toFill;
                    tank.amount += toFill;
                    hasOp = true;
                }
            }

            List<Direction> dirs = new ArrayList<>(List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST));
            Collections.shuffle(dirs);

            if (!hasOp) {
                for (Direction dir : dirs) {
                    BlockPos neighborPos = pos.relative(dir);
                    Block block = level.getBlockState(neighborPos).getBlock();

                    if (block instanceof ICrucibleAcceptor acc && !(block instanceof FoundryChannel)) {
                        MaterialStack stack = new MaterialStack(te.type, te.amount);
                        if (acc.canAcceptPartialFlow(level, neighborPos, dir.getOpposite(), stack)) {
                            MaterialStack left = acc.flow(level, neighborPos, dir.getOpposite(), stack);
                            if (left == null) {
                                te.type = null;
                                te.amount = 0;
                            } else {
                                te.amount = left.amount;
                            }
                            hasOp = true;
                            break;
                        }
                    }
                }
            }

            if (!hasOp) {
                for (Direction dir : dirs) {
                    BlockPos neighborPos = pos.relative(dir);
                    BlockEntity neighbor = level.getBlockEntity(neighborPos);
                    if (neighbor instanceof TileEntityFoundryTank acc) {
                        if (acc.type == null || acc.type == te.type || acc.amount == 0) {
                            acc.type = te.type;
                            if (level.random.nextInt(5) == 0) {
                                int buf = te.amount;
                                te.amount = acc.amount;
                                acc.amount = buf;
                            } else {
                                int diff = te.amount - acc.amount;
                                if (diff > 0) {
                                    diff /= 2;
                                    te.amount -= diff;
                                    acc.amount += diff;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public int getCapacity() {
        return MaterialShapes.BLOCK.q(4);
    }
}