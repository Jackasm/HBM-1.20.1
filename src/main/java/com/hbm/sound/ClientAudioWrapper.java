package com.hbm.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.lang.ref.WeakReference;

@OnlyIn(Dist.CLIENT)
public class ClientAudioWrapper implements AudioWrapper {
    private final SoundEvent sound;
    private LoopedSound instance;
    private WeakReference<ClientLevel> world;
    private boolean started;
    private boolean repeat = true;
    private int timeout = 10;
    private float x, y, z;
    private float volume, range, pitch;

    public ClientAudioWrapper(SoundEvent sound, float x, float y, float z, float volume, float range, float pitch) {
        this.sound = sound;
        updatePosition(x, y, z);
        updateVolume(volume);
        updateRange(range);
        updatePitch(pitch);
    }

    @Override
    public void setKeepAlive(int ticks) {
        timeout = ticks;
        if (instance != null) instance.remainingTicks = ticks;
    }

    @Override
    public void keepAlive() {
        if (started) {
            startSound();
            if (instance != null) instance.remainingTicks = timeout;
        }
    }

    @Override
    public void updatePosition(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override public void updateVolume(float volume) { this.volume = volume; }
    @Override public void updateRange(float range) { this.range = Math.max(0F, range); }
    @Override public void updatePitch(float pitch) { this.pitch = pitch; }
    @Override public float getVolume() { return instance == null ? volume : instance.getBaseVolume(); }
    @Override public float getRange() { return range; }
    @Override public float getPitch() { return instance == null ? pitch : instance.getPitch(); }

    @Override
    public void setDoesRepeat(boolean repeat) {
        this.repeat = repeat;
    }

    @Override
    public void startSound() {
        Minecraft client = Minecraft.getInstance();
        if (sound == null || client.level == null || isPlaying()) return;
        if (world == null) world = new WeakReference<>(client.level);
        if (world.get() != client.level) return;

        discardInstance();
        started = true;
        instance = new LoopedSound();
        client.getSoundManager().play(instance);
    }

    @Override
    public void stopSound() {
        started = false;
        discardInstance();
    }

    private void discardInstance() {
        if (instance != null) {
            instance.finish();
            Minecraft.getInstance().getSoundManager().stop(instance);
            instance = null;
        }
    }

    @Override
    public boolean isPlaying() {
        return instance != null && instance.canPlaySound()
                && Minecraft.getInstance().getSoundManager().isActive(instance);
    }

    private boolean isInCurrentWorld() {
        Minecraft client = Minecraft.getInstance();
        return client.level != null && world != null && world.get() == client.level;
    }

    static float attenuate(float volume, float range, double distance) {
        if (range <= 0F) return distance == 0D ? volume : 0F;
        return volume * Mth.clamp(1F - (float) (distance / range), 0F, 1F);
    }

    private final class LoopedSound extends AbstractTickableSoundInstance {
        private int remainingTicks = timeout;

        private LoopedSound() {
            super(ClientAudioWrapper.this.sound, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.x = ClientAudioWrapper.this.x;
            this.y = ClientAudioWrapper.this.y;
            this.z = ClientAudioWrapper.this.z;
            this.volume = ClientAudioWrapper.this.volume;
            this.pitch = ClientAudioWrapper.this.pitch;
            // Затухание рассчитывается в getVolume, чтобы дальность можно было менять на ходу.
            this.attenuation = Attenuation.NONE;
        }

        @Override
        public void tick() {
            if (!isInCurrentWorld()) {
                stop();
                return;
            }
            advancePlayback();
        }

        private void advancePlayback() {
            if (remainingTicks >= 0 && remainingTicks-- <= 1) {
                stop();
                return;
            }
            x = Mth.lerp(0.2D, x, ClientAudioWrapper.this.x);
            y = Mth.lerp(0.2D, y, ClientAudioWrapper.this.y);
            z = Mth.lerp(0.2D, z, ClientAudioWrapper.this.z);
            volume = Mth.lerp(0.2F, volume, ClientAudioWrapper.this.volume);
            pitch = Mth.lerp(0.2F, pitch, ClientAudioWrapper.this.pitch);
        }

        @Override
        public float getVolume() {
            var listener = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            return attenuate(volume, range, Math.sqrt(listener.distanceToSqr(x, y, z)));
        }

        private float getBaseVolume() { return volume; }
        @Override public float getPitch() { return pitch; }
        @Override public boolean isLooping() { return repeat && !isStopped(); }
        @Override public boolean canStartSilent() { return true; }
        @Override public boolean canPlaySound() { return !isStopped() && isInCurrentWorld(); }

        private void finish() {
            stop();
        }
    }
}
