package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.*;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.*;
import com.hbm.tileentity.*;
import com.hbm.util.HBMEnums;

import io.netty.buffer.ByteBuf;

import net.minecraft.core.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

import org.joml.Vector3f;

public final class TileEntityMachineDrain extends TileEntityLoadedBase
        implements IFluidStandardReceiver, IFluidCopiable {
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), 2000);
    private final FluidTankHBM[] tanks = {tank};

    public TileEntityMachineDrain(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_DRAIN.get(), pos, state);
    }

    public static void tick(
            Level level, BlockPos pos, BlockState state, TileEntityMachineDrain drain) {
        var type = drain.tank.getTankType();
        if (type == Fluids.NONE.get()) return;
        Direction facing = state.getValue(BlockDummyable.FACING);
        Vec3 outlet = pos.getCenter().relative(facing, -2.5);
        if (level.isClientSide) {
            if (drain.tank.getFill() == 0) return;
            int color = type.getColor();
            var dust =
                    new DustParticleOptions(
                            new Vector3f(
                                    (color >> 16 & 255) / 255F,
                                    (color >> 8 & 255) / 255F,
                                    (color & 255) / 255F),
                            1.5F);
            for (int i = 0; i < 5; i++) {
                double offset = level.random.nextDouble();
                level.addParticle(
                        dust,
                        outlet.x + level.random.nextGaussian() * .1,
                        outlet.y + (type.hasTrait(FT_Gaseous.class) ? offset : -offset),
                        outlet.z + level.random.nextGaussian() * .1,
                        0,
                        0,
                        0);
            }
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL)
            if (side != facing.getOpposite())
                drain.trySubscribe(type, level, pos.relative(side), side);
        int fill = drain.tank.getFill();
        if (fill == 0) return;
        drain.networkPackNT(50);
        if (type.hasTrait(FT_Amat.class)) {
            drain.tank.setFill(0);
            level.explode(
                    null,
                    pos.getX() + .5,
                    pos.getY() + .5,
                    pos.getZ() + .5,
                    10,
                    true,
                    Level.ExplosionInteraction.BLOCK);
            return;
        }
        int amount = Math.max(fill / 2, 1);
        drain.tank.setFill(fill - amount);
        drain.setChanged();
        if (fill == amount) drain.networkPackNT(50);
        var released = new net.minecraftforge.fluids.capability.templates.FluidTank(2000);
        released.setFluid(drain.tank.getFluid());
        for (var trait : type.getTraits())
            trait.onFluidRelease(level, pos, released, amount, FluidTrait.FluidReleaseType.SPILL);
        if (amount < 100
                || !type.hasTrait(FT_Liquid.class)
                || !type.hasTrait(FT_Viscous.class)
                || !type.hasTrait(FT_Flammable.class)
                || level.random.nextInt(20) != 0) return;
        var start = outlet.relative(facing, -.5);
        var end = start.add(level.random.nextGaussian() * 5, -25, level.random.nextGaussian() * 5);
        var hit =
                level.clip(
                        new ClipContext(
                                start,
                                end,
                                ClipContext.Block.COLLIDER,
                                ClipContext.Fluid.NONE,
                                null));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP) return;
        var above = hit.getBlockPos().above();
        var oil = ModBlocks.OIL_SPILL.get().defaultBlockState();
        if (level.getFluidState(above).isEmpty()
                && level.getBlockState(above).canBeReplaced()
                && oil.canSurvive(level, above)) level.setBlockAndUpdate(above, oil);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag, "t");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tank.writeToNBT(tag, "t");
    }

    @Override
    public void serialize(ByteBuf buf) {
        tank.serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        tank.deserialize(buf);
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return tanks;
    }

    @Override
    public FluidTankHBM getTankToPaste() {
        return tank;
    }

    @Override
    public HBMEnums.ConnectionPriority getFluidPriority() {
        return HBMEnums.ConnectionPriority.LOW;
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction side) {
        return side.getAxis().isHorizontal()
                && side != getBlockState().getValue(BlockDummyable.FACING).getOpposite();
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2, 0, 2);
    }
}
