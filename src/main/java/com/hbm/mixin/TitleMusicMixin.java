package com.hbm.mixin;

import com.hbm.config.ClientConfig;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MusicManager.class)
public abstract class TitleMusicMixin {
    @Unique private static final ResourceLocation HBM_TITLE_SOUND = ResLocation.ResLocation("music.title");
    @Unique private static final Music HBM_TITLE_MUSIC =
            new Music(Holder.direct(SoundEvent.createVariableRangeEvent(HBM_TITLE_SOUND)), 0, 0, true);

    @Shadow public abstract void stopPlaying(Music music);

    @ModifyVariable(method = "tick", at = @At("STORE"), ordinal = 0)
    private Music hbm$selectTitleMusic(Music music) {
        Minecraft minecraft = Minecraft.getInstance();
        if (music == Musics.MENU && minecraft.level == null
                && minecraft.screen instanceof TitleScreen && minecraft.getOverlay() == null
                && ClientConfig.menuMusic.get()
                && minecraft.options.getSoundSourceVolume(SoundSource.MUSIC) > 0
                && minecraft.options.getSoundSourceVolume(SoundSource.MASTER) > 0
                && minecraft.getSoundManager().getSoundEvent(HBM_TITLE_SOUND) != null) {
            return HBM_TITLE_MUSIC;
        }

        // Некоторые игровые треки не прерывают текущую музыку сами.
        stopPlaying(HBM_TITLE_MUSIC);
        return music;
    }
}
