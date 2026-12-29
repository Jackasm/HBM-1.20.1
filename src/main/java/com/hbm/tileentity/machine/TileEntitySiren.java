package com.hbm.tileentity.machine;

import com.hbm.inventory.container.ContainerSiren;
import com.hbm.items.machine.ItemCassette;
import com.hbm.items.machine.ItemCassette.Track;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SirenSound;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public final class TileEntitySiren extends BlockEntity implements MenuProvider {
    public final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof ItemCassette;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private Track active;
    private Runnable updateSound;

    public TileEntitySiren(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_SIREN.get(), pos, state);
    }

    public Track activeTrack() { return active; }

    public void tick() {
        if (level.isClientSide) {
            if (updateSound == null && active != null) updateSound = SirenSound.controller(this);
            if (updateSound != null) updateSound.run();
            return;
        }
        Track next = inventory.getStackInSlot(0).getItem() instanceof ItemCassette tape
                && level.hasNeighborSignal(worldPosition) ? tape.track() : null;
        if (next == active) return;
        active = next;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        if (active != null && !active.loops()) {
            level.playSound(null, worldPosition, ModSounds.SIRENS.get(active).get(),
                    SoundSource.RECORDS, active.range() / 16F, 1F);
        }
    }

    @Override public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        if (active != null && active.loops()) tag.putString("loop", active.id());
        else tag.putString("loop", "");
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        if (active != null) tag.putString("active", active.id());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        String id = tag.getString(tag.contains("loop") ? "loop" : "active");
        active = null;
        for (Track track : Track.values()) if (track.id().equals(id)) active = track;
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerSiren(id, inv, this);
    }
}
