package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.items.machine.ItemStamp;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;

public final class TileEntityConveyorPress extends BlockEntity implements IEnergyReceiver {
    private static final int COST = 100;
    private static final int STROKE = 8;
    private long power, syncedPower;
    private int step, delay;
    private boolean retracting;
    private float previous, current;
    private final AABB workArea;
    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.getItem() instanceof ItemStamp; }
        @Override protected void onContentsChanged(int slot) { sync(); }
    };
    private LazyOptional<ItemStackHandler> capability = LazyOptional.of(() -> inventory);

    public TileEntityConveyorPress(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_CONVEYOR_PRESS.get(), pos, state);
        workArea = new AABB(pos.above()).contract(0, 0.5, 0);
    }

    public ItemStack stamp() { return inventory.getStackInSlot(0); }
    public void install(ItemStack stamp) { inventory.setStackInSlot(0, stamp); }
    public ItemStack removeStamp() { return inventory.extractItem(0, 1, false); }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? capability.cast() : super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); capability.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); capability = LazyOptional.of(() -> inventory); }
    @Override public boolean isLoaded() { return level != null && !isRemoved() && level.hasChunkAt(worldPosition); }
    @Override public boolean canConnect(Direction side) { return side != Direction.DOWN; }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return 50_000; }
    @Override public void setPower(long amount) { power = Math.max(0L, Math.min(amount, getMaxPower())); setChanged(); }

    public static void tick(Level level, BlockPos pos, BlockState state, TileEntityConveyorPress press) {
        if (level.isClientSide) {
            press.previous = press.current;
            press.current = (float) press.step / STROKE;
            return;
        }
        for (Direction side : Direction.values()) {
            if (press.canConnect(side)) press.trySubscribe(level, pos.relative(side), side);
        }
        int before = press.step;
        if (press.delay > 0) {
            press.delay--;
            press.setChanged();
        } else if (press.power >= COST) {
            if (press.retracting) {
                if (--press.step == 0) press.retracting = false;
            } else if (!press.stamp().isEmpty()) {
                press.extend();
            }
        }
        if (press.step != before) press.power -= COST;
        if (press.step != before || press.syncedPower != press.power) press.sync();
    }

    private void extend() {
        var items = level.getEntitiesOfClass(EntityConveyorItem.class, workArea,
                item -> item.isAlive() && item.getItem().getCount() == 1
                        && !PressRecipes.getOutput(item.getItem(), stamp()).isEmpty());
        if (items.isEmpty()) return;
        var first = items.get(0);
        double x = worldPosition.getX() + 0.5, z = worldPosition.getZ() + 0.5;
        if (Math.abs(first.getX() - x) < 0.15 && Math.abs(first.getZ() - z) < 0.15)
            first.setPos(x, first.getY(), z);
        if (++step < STROKE) return;
        retracting = true;
        delay = 5;
        for (var item : items) item.setItem(PressRecipes.getOutput(item.getItem(), stamp()));
        level.playSound(null, worldPosition, ModSounds.CONVEYOR_PRESS.get(), SoundSource.BLOCKS, 1.5F, 1);
        if (stamp().isDamageableItem()) {
            stamp().setDamageValue(stamp().getDamageValue() + 1);
            if (stamp().getDamageValue() >= stamp().getMaxDamage()) removeStamp();
        }
    }

    public float extension(float partial) { return Mth.lerp(partial, previous, current); }

    private void sync() {
        setChanged();
        syncedPower = power;
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("step", step);
        tag.putInt("delay", delay);
        tag.putBoolean("retracting", retracting);
        tag.put("stamp", stamp().serializeNBT());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        power = Math.max(0L, Math.min(tag.getLong("power"), getMaxPower()));
        step = Mth.clamp(tag.getInt("step"), 0, STROKE);
        delay = Mth.clamp(tag.getInt("delay"), 0, 5);
        retracting = step == STROKE || (step > 0 && tag.getBoolean("retracting"));
        inventory.setStackInSlot(0, ItemStack.of(tag.getCompound("stamp")));
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).expandTowards(0, 2, 0).inflate(1, 0, 1); }
}
