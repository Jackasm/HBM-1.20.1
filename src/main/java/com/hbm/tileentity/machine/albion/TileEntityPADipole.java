package com.hbm.tileentity.machine.albion;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityPADipole extends TileEntityCooledBase implements IParticleUser, com.hbm.interfaces.IControlReceiver {
    public static final long USAGE = 100_000L;
    public static final long MAX_POWER = 2_500_000L;
    public static final int MAX_THRESHOLD = 999_999_999;
    public int dirLower, dirUpper, dirRedstone, threshold;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0 ? stack.getItem() instanceof IBatteryItem
                    : slot == 1 && stack.getItem() instanceof ItemPACoil;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityPADipole(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler getInventory() { return inventory; }
    @Override public long getMaxPower() { return MAX_POWER; }

    @Override public boolean canConnect(Direction direction) {
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) {
        return canConnect(direction) && super.canConnect(type, direction);
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        updateNetworks();
        setPower(Library.chargeTEFromItems(inventory, 0, power, MAX_POWER));
        tickCooling();
    }

    @Override public boolean canParticleEnter(PAParticle particle, Direction direction, BlockPos entry) {
        return worldPosition.getY() == entry.getY()
                && (worldPosition.getX() == entry.getX() || worldPosition.getZ() == entry.getZ());
    }

    @Override public void onEnter(PAParticle particle, Direction direction) {
        ItemPACoil.CoilType coil = ItemPACoil.getType(inventory.getStackInSlot(1));
        boolean inline = direction == getExitDir(particle);
        int multiplier = 1;
        if (coil != null && !inline) {
            if (coil.diMin > particle.momentum) multiplier *= 10;
            if (coil.diDistMin > particle.distanceTraveled) multiplier *= 10;
        }
        long cost = USAGE * multiplier;
        if (!isCool()) particle.crash(PAState.CRASH_NOCOOL);
        if (power < cost) particle.crash(PAState.CRASH_NOPOWER);
        if (coil == null) particle.crash(PAState.CRASH_NOCOIL);
        if (coil != null && !inline && coil.diMax < particle.momentum)
            particle.crash(PAState.CRASH_OVERSPEED);
        if (particle.invalid) return;

        if (inline) particle.addDistance(3);
        else particle.resetDistance();
        setPower(power - cost);
    }

    @Override public BlockPos getExitPos(PAParticle particle) {
        particle.dir = getExitDir(particle);
        return worldPosition.relative(particle.dir, 2);
    }

    public Direction getExitDir(PAParticle particle) {
        return ditToDirection(particle.momentum < threshold ? dirLower
                : checkRedstone() ? dirRedstone : dirUpper);
    }

    public boolean checkRedstone() {
        if (level == null) return false;
        for (Library.PosDir port : getPortConnections()) {
            if (level.hasChunkAt(port.pos()) && level.hasNeighborSignal(port.pos())) return true;
        }
        return false;
    }

    public static Direction ditToDirection(int direction) {
        return switch (direction) {
            case 1 -> Direction.EAST;
            case 2 -> Direction.SOUTH;
            case 3 -> Direction.WEST;
            default -> Direction.NORTH;
        };
    }

    public static String dirToName(int direction) { return ditToDirection(direction).getName(); }

    /** Server-side settings entry point; packet/menu callers must validate player access. */
    public void applyControl(CompoundTag data) {
        if (level == null || level.isClientSide) return;
        if (data.contains("lower")) dirLower = (dirLower + 1) & 3;
        if (data.contains("upper")) dirUpper = (dirUpper + 1) & 3;
        if (data.contains("redstone")) dirRedstone = (dirRedstone + 1) & 3;
        if (data.contains("threshold")) threshold = clampThreshold(data.getInt("threshold"));
        setChanged();
        networkPackNT(50);
    }

    @Override public boolean hasPermission(net.minecraft.world.entity.player.Player player) {
        return isUsableByPlayer(player)
                && player.containerMenu instanceof com.hbm.inventory.container.ContainerParticleAccelerator menu
                && menu.getMachine() == this;
    }

    @Override public void receiveControl(CompoundTag data) {
        if (data.size() == 1 && data.contains("threshold", net.minecraft.nbt.Tag.TAG_INT)) applyControl(data);
    }

    private static int clampThreshold(int value) {
        return Math.max(0, Math.min(MAX_THRESHOLD, value));
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeInt(dirLower);
        buf.writeInt(dirUpper);
        buf.writeInt(dirRedstone);
        buf.writeInt(threshold);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        dirLower = buf.readInt() & 3;
        dirUpper = buf.readInt() & 3;
        dirRedstone = buf.readInt() & 3;
        threshold = clampThreshold(buf.readInt());
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("dirLower", dirLower);
        tag.putInt("dirUpper", dirUpper);
        tag.putInt("dirRedstone", dirRedstone);
        tag.putInt("threshold", threshold);
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        CompoundTag inv = tag.getCompound("inventory").copy();
        inv.putInt("Size", 2);
        inventory.deserializeNBT(inv);
        dirLower = tag.getInt("dirLower") & 3;
        dirUpper = tag.getInt("dirUpper") & 3;
        dirRedstone = tag.getInt("dirRedstone") & 3;
        threshold = clampThreshold(tag.getInt("threshold"));
    }
}
