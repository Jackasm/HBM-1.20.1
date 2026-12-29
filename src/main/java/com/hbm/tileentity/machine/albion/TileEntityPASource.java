package com.hbm.tileentity.machine.albion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.albion.BlockParticleAccelerator;
import com.hbm.api.energy.IBatteryItem;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public class TileEntityPASource extends TileEntityCooledBase {
    public static final long USAGE = 100_000L;
    public static final long MAX_POWER = 10_000_000L;
    public PAParticle particle;
    public PAState state = PAState.IDLE;
    public int lastSpeed, debugSpeed;

    private final ItemStackHandler inventory = new ItemStackHandler(5) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0 ? stack.getItem() instanceof IBatteryItem : slot == 1 || slot == 2;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityPASource(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler getInventory() { return inventory; }

    private final PAItemPort redPort = new PAItemPort(inventory, 1, 3, 4);
    private final PAItemPort yellowPort = new PAItemPort(inventory, 2, 3, 4);
    private final PAItemPort outputPort = new PAItemPort(inventory, 3, 4);

    public PAItemPort itemHandlerAt(BlockPos port) {
        Direction facing = getBlockState().getValue(BlockDummyable.FACING);
        Direction rot = facing.getCounterClockWise();
        BlockPos redA = worldPosition.relative(facing).relative(rot, 2);
        BlockPos redB = worldPosition.relative(facing.getOpposite()).relative(rot, -2);
        BlockPos yellowA = worldPosition.relative(facing).relative(rot, -2);
        BlockPos yellowB = worldPosition.relative(facing.getOpposite()).relative(rot, 2);
        if (port.equals(redA) || port.equals(redB)) return redPort;
        if (port.equals(yellowA) || port.equals(yellowB)) return yellowPort;
        return outputPort;
    }

    @Override public long getMaxPower() { return MAX_POWER; }

    public void tick() {
        if (level == null || level.isClientSide) return;
        updateNetworks();
        setPower(Library.chargeTEFromItems(inventory, 0, power, MAX_POWER));
        int steps = particle == null ? 1 : 1 + Math.max(0, Math.min(9, particle.momentum / 1000));
        for (int i = 0; i < steps; i++) {
            if (particle == null) {
                tryRun();
                break;
            }
            state = PAState.RUNNING;
            particle.state = PAState.RUNNING;
            stepParticle();
            debugSpeed = particle.momentum;
            if (particle.invalid) {
                state = particle.state;
                particle = null;
                setChanged();
            } else if (state == PAState.PAUSE_UNLOADED) {
                break;
            }
        }
        tickCooling();
    }

    public boolean tryRun() {
        if (level == null || level.isClientSide || particle != null || power < USAGE || !isCool()) return false;
        ItemStack first = inventory.getStackInSlot(1);
        ItemStack second = inventory.getStackInSlot(2);
        if (first.isEmpty() || second.isEmpty()) return false;
        ItemStack a = first.copyWithCount(1);
        ItemStack b = second.copyWithCount(1);
        ItemStack returnA = a.getCraftingRemainingItem();
        ItemStack returnB = b.getCraftingRemainingItem();
        if ((!returnA.isEmpty() && !inventory.getStackInSlot(3).isEmpty())
                || (!returnB.isEmpty() && !inventory.getStackInSlot(4).isEmpty())) return false;

        Direction beam = getBlockState().getValue(BlockDummyable.FACING).getClockWise();
        setPower(power - USAGE);
        inventory.extractItem(1, 1, false);
        inventory.extractItem(2, 1, false);
        if (!returnA.isEmpty()) inventory.setStackInSlot(3, returnA);
        if (!returnB.isEmpty()) inventory.setStackInSlot(4, returnB);
        particle = new PAParticle(worldPosition.relative(beam, 5), beam, a, b);
        setChanged();
        return true;
    }

    /** Follow dummy pointers without requesting any unloaded chunks. */
    private void stepParticle() {
        BlockPos cursor = particle.pos;
        Set<BlockPos> visited = new HashSet<>();
        BlockParticleAccelerator module = null;
        while (visited.size() < 64 && visited.add(cursor)) {
            if (!level.hasChunkAt(cursor)) {
                state = PAState.PAUSE_UNLOADED;
                return;
            }
            BlockState block = level.getBlockState(cursor);
            if (!(block.getBlock() instanceof BlockParticleAccelerator accelerator)
                    || (module != null && module != accelerator)) break;
            module = accelerator;
            if (module.isCore(block)) {
                BlockEntity tile = level.getBlockEntity(cursor);
                if (!(tile instanceof IParticleUser user)) break;
                if (!user.canParticleEnter(particle, particle.dir, particle.pos)) {
                    particle.crash(PAState.CRASH_CANNOT_ENTER);
                    return;
                }
                user.onEnter(particle, particle.dir);
                if (!particle.invalid) {
                    BlockPos exit = user.getExitPos(particle);
                    if (exit != null) {
                        particle.move(exit);
                        lastSpeed = particle.momentum;
                    }
                }
                setChanged();
                return;
            }
            cursor = cursor.relative(block.getValue(BlockDummyable.FACING));
        }
        particle.crash(PAState.CRASH_DERAIL);
    }

    public void cancelOperation() {
        if (level == null || level.isClientSide) return;
        particle = null;
        state = PAState.IDLE;
        setChanged();
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeInt(debugSpeed);
        buf.writeByte(state.ordinal());
        buf.writeInt(lastSpeed);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        debugSpeed = buf.readInt();
        int ordinal = buf.readUnsignedByte();
        state = ordinal < PAState.values().length ? PAState.values()[ordinal] : PAState.IDLE;
        lastSpeed = buf.readInt();
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("state", state.ordinal());
        tag.putInt("lastSpeed", lastSpeed);
        tag.putInt("debugSpeed", debugSpeed);
        if (particle != null && !particle.invalid) tag.put("particle", particle.save());
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        CompoundTag inv = tag.getCompound("inventory").copy();
        inv.putInt("Size", 5);
        inventory.deserializeNBT(inv);
        int ordinal = tag.getInt("state");
        state = ordinal >= 0 && ordinal < PAState.values().length ? PAState.values()[ordinal] : PAState.IDLE;
        lastSpeed = tag.getInt("lastSpeed");
        debugSpeed = tag.getInt("debugSpeed");
        particle = tag.contains("particle") ? PAParticle.load(tag.getCompound("particle")) : null;
    }
}
