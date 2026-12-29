package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFillableItem;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.handler.ArmorModHandler;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public final class TileEntityRefueler extends BlockEntity implements IFluidStandardReceiver {
    private final FluidTankHBM tank = new FluidTankHBM(Fluids.KEROSENE.get(), 100);
    private final FluidTankHBM[] tanks = {tank};
    private boolean operating;
    private int operatingTicks, syncedFill;
    private float previous, fill;

    public TileEntityRefueler(BlockPos pos, BlockState state) {
        super(ModTileEntity.REFUELER.get(), pos, state);
    }

    @Override public boolean isLoaded() { return level != null && !isRemoved() && level.hasChunkAt(worldPosition); }
    @Override public FluidTankHBM[] getReceivingTanks() { return tanks; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTypeHBM getFluidType() { return tank.getTankType(); }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
        return side == getBlockState().getValue(FACING).getOpposite() && type == getFluidType() && type != Fluids.NONE.get();
    }

    @Override public boolean setFluidType(FluidTypeHBM type) {
        if (type == null) return false;
        if (type != getFluidType()) {
            tank.setType(type);
            operating = false;
            sync();
        }
        return true;
    }

    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0 || type == Fluids.NONE.get()) return amount;
        long remaining = IFluidStandardReceiver.super.transferFluid(type, pressure, amount);
        if (remaining != amount) setChanged();
        return remaining;
    }

    private boolean fillItem(ItemStack stack) {
        if (tank.getFill() <= 0 || stack.isEmpty() || !(stack.getItem() instanceof IFillableItem item)
                || !item.acceptsFluid(getFluidType(), stack)) return false;
        int available = tank.getFill();
        int remainder = item.tryFill(getFluidType(), available, stack);
        if (remainder >= available) return false;
        tank.setFill(Math.max(0, remainder));
        setChanged();
        return true;
    }

    private boolean fillEquipment(ItemStack stack) {
        boolean changed = fillItem(stack);
        if (stack.getItem() instanceof ArmorItem && ArmorModHandler.hasMods(stack)) {
            for (var mod : ArmorModHandler.pryMods(stack)) {
                if (mod != null && ArmorModHandler.isApplicable(stack, mod) && fillItem(mod)) {
                    ArmorModHandler.applyMod(stack, mod);
                    changed = true;
                }
            }
        }
        return changed;
    }

    public boolean refuel(Player player) {
        if (level == null || level.isClientSide || player.level() != level || player.isSpectator()
                || !player.getBoundingBox().intersects(area())) return false;
        boolean changed = fillEquipment(player.getMainHandItem());
        for (var armor : player.getArmorSlots()) changed |= fillEquipment(armor);
        if (changed) player.getInventory().setChanged();
        return changed;
    }

    private AABB area() {
        return new AABB(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                worldPosition.getX() + 1, worldPosition.getY() + 0.5, worldPosition.getZ() + 1);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileEntityRefueler station) {
        Direction back = state.getValue(FACING).getOpposite();
        if (level.isClientSide) {
            station.animate(back);
            return;
        }
        if (station.getFluidType() != Fluids.NONE.get())
            station.trySubscribe(station.getFluidType(), level, pos.relative(back), back);
        boolean active = false;
        if (station.tank.getFill() > 0) {
            for (var player : level.getEntitiesOfClass(Player.class, station.area())) {
                active |= station.refuel(player);
                if (station.tank.getFill() == 0) break;
            }
        }
        if (!active) station.operatingTicks = 0;
        else if (station.operatingTicks++ % 20 == 0)
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.2F, 0.5F);
        if (active != station.operating || station.syncedFill != station.tank.getFill()) {
            station.operating = active;
            station.sync();
        }
    }

    private void sync() {
        setChanged();
        syncedFill = tank.getFill();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    private void animate(Direction back) {
        previous = fill;
        float target = (float) tank.getFill() / tank.getMaxFill();
        fill = Mth.lerp(target > fill || !operating ? 0.1F : 0.01F, fill, target);
        if (!operating) return;
        var nozzle = Vec3.atCenterOf(worldPosition).relative(back, 0.5).relative(back.getCounterClockWise(), 0.25);
        var dust = new DustParticleOptions(Vec3.fromRGB24(getFluidType().getColor()).toVector3f(), 0.6F);
        level.addParticle(dust, nozzle.x, nozzle.y - 0.125, nozzle.z, -back.getStepX(), 0, -back.getStepZ());
    }

    public float fillLevel(float partial) { return Mth.lerp(partial, previous, fill); }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tank.writeToNBT(tag, "t");
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("t_type")) tank.readFromNBT(tag, "t");
        operating = tag.getBoolean("operating");
    }

    @Override public CompoundTag getUpdateTag() {
        var tag = saveWithoutMetadata();
        tag.putBoolean("operating", operating);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
