package com.hbm.items.machine;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

public class ItemCassette extends Item {

    private enum Mode {
        LOOP,
        PASS,
        SOUND
    }

    public enum Track {
        HATCH(0x334077, 250),
        AUTOPILOT(0xB5B5B5, 50),
        AMS_SIREN(0xE5BB52, 50),
        BLAST_DOOR(0xB20000, 50),
        APC_LOOP(0x3666A0, 50),
        KLAXON(0x808080, 50),
        KLAXON_A(0x8C810B, 50),
        KLAXON_B(0x76818E, 50),
        SIREN(0x660000, 100),
        CLASSIC(0xC0CFE8, 100),
        BANK_ALARM(0x3684E2, 100),
        BEEP_SIREN(0xD3D3D3, 100),
        CONTAINER_ALARM(0xE0BA9F, 100),
        SWEEP_SIREN(0xEDEA5A, 500),
        STRIDER_SIREN(0xABAB9A, 500),
        AIR_RAID(0xDF3795, 500),
        NOSTROMO_SIREN(0x5DD800, 100),
        EAS_ALARM(0xB3A8C1, 50),
        APC_PASS(0x3437D3, 50, Mode.PASS),
        RAZORTRAIN(0x7750ED, 250, Mode.SOUND);

        private final int color;
        private final int volume;
        private final Mode mode;

        Track(int color, int volume) {
            this(color, volume, Mode.LOOP);
        }

        Track(int color, int volume, Mode mode) {
            this.mode = mode;
            this.color = color;
            this.volume = volume;
        }

        public boolean loops() { return mode == Mode.LOOP; }
        public int range() { return volume; }
        public Component modeLabel() {
            return Component.translatable("item.hbm.siren_track." + mode.name().toLowerCase(Locale.ROOT));
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private final Track track;

    public ItemCassette(Track track) {
        super(new Item.Properties().stacksTo(1));
        this.track = track;
    }

    public Track track() { return track; }

    public int getLabelColor() {
        return track.color;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Level level, List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(track.modeLabel());
        tooltip.add(Component.translatable("item.hbm.siren_track.volume", track.volume));
    }
}
