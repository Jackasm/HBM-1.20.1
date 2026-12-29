package com.hbm.sound;

import com.hbm.items.machine.ItemCassette.Track;
import com.hbm.tileentity.machine.TileEntitySiren;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class SirenSound extends AbstractTickableSoundInstance {
    private final TileEntitySiren siren;
    private final Track track;

    private SirenSound(TileEntitySiren siren, Track track) {
        super(ModSounds.SIRENS.get(track).get(), SoundSource.RECORDS, RandomSource.create());
        this.siren = siren;
        this.track = track;
        var center = siren.getBlockPos().getCenter();
        x = center.x;
        y = center.y;
        z = center.z;
        looping = true;
        volume = track.range() / 16F;
    }

    @Override public void tick() {
        if (siren.isRemoved() || siren.activeTrack() != track || Minecraft.getInstance().level != siren.getLevel()) stop();
    }

    public static Runnable controller(TileEntitySiren siren) {
        return new Runnable() {
            private SirenSound sound;
            @Override public void run() {
                Track track = siren.activeTrack();
                if (track == null || !track.loops()) return;
                var manager = Minecraft.getInstance().getSoundManager();
                if (sound != null && sound.track == track && !sound.isStopped()
                        && (siren.getLevel().getGameTime() % 20 != 0 || manager.isActive(sound))) return;
                sound = new SirenSound(siren, track);
                manager.play(sound);
            }
        };
    }
}
