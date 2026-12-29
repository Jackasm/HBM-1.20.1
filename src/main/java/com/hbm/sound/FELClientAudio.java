package com.hbm.sound;

import com.hbm.tileentity.machine.TileEntityFEL;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import java.util.WeakHashMap;

public final class FELClientAudio {
    private static final WeakHashMap<TileEntityFEL, Loop> LOOPS = new WeakHashMap<>();
    private FELClientAudio() {}

    public static void tick(TileEntityFEL tile) {
        Loop previous = LOOPS.get(tile);
        if (previous != null && !Minecraft.getInstance().getSoundManager().isActive(previous)) {
            Minecraft.getInstance().getSoundManager().stop(previous);
            LOOPS.remove(tile);
        }
        if (!LOOPS.containsKey(tile) && tile.isOn && tile.mode != EnumWavelengths.NULL && tile.distance > 3
                && tile.power > TileEntityFEL.BASE_POWER * Math.pow(2, tile.mode.ordinal())) {
            Loop loop = new Loop(tile);
            LOOPS.put(tile, loop);
            Minecraft.getInstance().getSoundManager().play(loop);
        }
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final TileEntityFEL tile;
        private int duration;
        Loop(TileEntityFEL tile) {
            super(ModSounds.FEL.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            this.tile = tile;
            this.looping = true;
            this.delay = 0;
            this.x = tile.getBlockPos().getX() + .5;
            this.y = tile.getBlockPos().getY() + .5;
            this.z = tile.getBlockPos().getZ() + .5;
            this.volume = 0;
        }
        @Override public boolean canStartSilent() { return true; }
        @Override public void tick() {
            if (tile.isRemoved() || tile.getLevel() != Minecraft.getInstance().level || !tile.isLoaded()) {
                LOOPS.remove(tile);
                stop();
                return;
            }
            boolean active = tile.isOn && tile.mode != EnumWavelengths.NULL && tile.distance > 3
                    && tile.power > TileEntityFEL.BASE_POWER * Math.pow(2, tile.mode.ordinal());
            duration = Math.max(0, Math.min(60, duration + (active ? 2 : -3)));
            if (duration == 0 && !active) {
                LOOPS.remove(tile);
                stop();
                return;
            }
            volume = duration > 10 ? tile.getVolume(2F) : 0F;
            pitch = (duration - 10) / 100F + .5F;
        }
    }
}
