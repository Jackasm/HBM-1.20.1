package com.hbm.tileentity.machine.albion;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.blocks.BlockDummyable;
import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

/** Radio-frequency cavity: accelerates the beam at the cost of energy and focus. */
public class TileEntityPARFC extends TileEntityCooledBase implements IParticleUser {
    public static final long USAGE = 250_000L;
    public static final long MAX_POWER = 1_000_000L;
    public static final int MOMENTUM_GAIN = 100;
    public static final int DEFOCUS_GAIN = 100;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0 && stack.getItem() instanceof IBatteryItem;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityPARFC(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler getInventory() { return inventory; }
    @Override public long getMaxPower() { return MAX_POWER; }

    public void tick() {
        if (level == null || level.isClientSide) return;
        updateNetworks();
        setPower(Library.chargeTEFromItems(inventory, 0, power, MAX_POWER));
        tickCooling();
    }

    private Direction beamDirection() {
        return getBlockState().getValue(BlockDummyable.FACING).getClockWise();
    }

    @Override public boolean canParticleEnter(PAParticle particle, Direction direction, BlockPos entry) {
        Direction beam = beamDirection();
        return direction == beam && worldPosition.relative(beam, -4).equals(entry);
    }

    @Override public void onEnter(PAParticle particle, Direction direction) {
        if (!isCool()) particle.crash(PAState.CRASH_NOCOOL);
        if (power < USAGE) particle.crash(PAState.CRASH_NOPOWER);
        if (particle.invalid) return;

        particle.addDistance(9);
        particle.momentum += MOMENTUM_GAIN;
        particle.defocus(DEFOCUS_GAIN);
        setPower(power - USAGE);
    }

    @Override public BlockPos getExitPos(PAParticle particle) {
        return worldPosition.relative(beamDirection(), 5);
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        CompoundTag inv = tag.getCompound("inventory").copy();
        inv.putInt("Size", 1);
        inventory.deserializeNBT(inv);
    }
}
