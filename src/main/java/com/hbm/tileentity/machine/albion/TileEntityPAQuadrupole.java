package com.hbm.tileentity.machine.albion;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.blocks.BlockDummyable;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityPAQuadrupole extends TileEntityCooledBase implements IParticleUser {
    public static final long USAGE = 100_000L;
    public static final long MAX_POWER = 2_500_000L;
    public static final int FOCUS_GAIN = 100;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0 ? stack.getItem() instanceof IBatteryItem
                    : slot == 1 && stack.getItem() instanceof ItemPACoil;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityPAQuadrupole(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        return direction == beam && worldPosition.relative(beam, -1).equals(entry);
    }

    @Override public void onEnter(PAParticle particle, Direction direction) {
        ItemPACoil.CoilType coil = ItemPACoil.getType(inventory.getStackInSlot(1));
        long cost = USAGE * (coil != null && coil.quadMin > particle.momentum ? 10 : 1);
        if (!isCool()) particle.crash(PAState.CRASH_NOCOOL);
        if (power < cost) particle.crash(PAState.CRASH_NOPOWER);
        if (coil == null) particle.crash(PAState.CRASH_NOCOIL);
        if (coil != null && coil.quadMax < particle.momentum) particle.crash(PAState.CRASH_OVERSPEED);
        if (particle.invalid) return;

        particle.addDistance(3);
        particle.focus(FOCUS_GAIN);
        setPower(power - cost);
    }

    @Override public BlockPos getExitPos(PAParticle particle) {
        return worldPosition.relative(beamDirection(), 2);
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        CompoundTag inv = tag.getCompound("inventory").copy();
        inv.putInt("Size", 2);
        inventory.deserializeNBT(inv);
    }
}
