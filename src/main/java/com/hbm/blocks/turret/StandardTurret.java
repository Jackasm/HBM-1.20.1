package com.hbm.blocks.turret;

import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import com.hbm.sound.ModSounds;
import net.minecraft.sounds.SoundEvent;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public enum StandardTurret {
    CHEKHOV("Chekhov", 10, 2, 20, 32, 3, 4.5, 3, 45, 30, 3.5, 15, 10000, 20, 0,
            ModSounds.TURRET_CHEKHOV_FIRE,
            BulletConfigRegistry.bmg50_sp, BulletConfigRegistry.bmg50_fmj, BulletConfigRegistry.bmg50_jhp,
            BulletConfigRegistry.bmg50_ap, BulletConfigRegistry.bmg50_du),
    FRIENDLY("Friendly", 5, 5, 20, 32, 3, 4.5, 3, 45, 30, 3.5, 15, 10000, 20, 0,
            ModSounds.TURRET_CHEKHOV_FIRE,
            BulletConfigRegistry.r556_sp, BulletConfigRegistry.r556_fmj, BulletConfigRegistry.r556_jhp, BulletConfigRegistry.r556_ap),
    JEREMY("Jeremy", 50, 40, 0, 80, 16, 4.5, 3, 30, 45, 4.25, 5, 10000, 20, 22,
            ModSounds.TURRET_JEREMY_FIRE,
            BulletConfigRegistry.SHELL_240_NORMAL, BulletConfigRegistry.SHELL_240_EXPLOSIVE, BulletConfigRegistry.SHELL_240_AP,
            BulletConfigRegistry.SHELL_240_DU, BulletConfigRegistry.SHELL_240_W9),
    TAUON("Tauon", 30, 5, 0, 128, 3, 9, 6, 35, 35, 1.9375, 5, 100000, 1000, -1,
            ModSounds.WEAPON_FIRE_TAU, BulletConfigRegistry.tau_uranium),
    RICHARD("Richard", 30, 10, 0, 64, 8, 4.5, 3, 25, 25, 1.25, 5, 10000, 20, -1,
            ModSounds.TURRET_RICHARD_FIRE,
            BulletConfigRegistry.rocket_ml_he, BulletConfigRegistry.rocket_ml_heat, BulletConfigRegistry.rocket_ml_demo,
            BulletConfigRegistry.rocket_ml_inc, BulletConfigRegistry.rocket_ml_phosphorus),
    MAXWELL("Maxwell", 0.25F, 1, 0, 64, 5, 9, 6, 40, 35, 2.125, 2, 10000000, 10000, -1,
            ModSounds.MINING_LASER_SCREM),
    FRITZ("Fritz", 1F, 1, 0, 48, 2, 4.5, 3, 45, 30, 2.25, 15, 10000, 20, -1,
            ModSounds.FLAMETHROWER_SHOOT, BulletConfigRegistry.flame_diesel),
    ARTY("Arty", 0F, 1, 0, 3000, 250, 1, 0.5, 90, 30, 9, 0, 100000, 20, -1,
            ModSounds.TURRET_JEREMY_FIRE),
    HIMARS("HIMARS", 0F, 1, 0, 5000, 250, 1, 0.5, 90, 30, 0.5, 5, 1000000, 20, -1,
            ModSounds.ROCKET_FLAME);

    public final String nameKey;
    public final float damage;
    public final int shotInterval, spinUp, casingDelay;
    public final double range, grace, yawSpeed, pitchSpeed, elevation, depression, barrel, accuracy;
    public final long capacity, consumption;
    public final Supplier<SoundEvent> fireSound;
    public final List<Integer> ammo;

    StandardTurret(String name, float damage, int shotInterval, int spinUp, double range, double grace,
                   double yawSpeed, double pitchSpeed, double elevation, double depression, double barrel, double accuracy,
                   long capacity, long consumption, int casingDelay, Supplier<SoundEvent> fireSound, BulletConfig... ammo) {
        this.nameKey = "container.turret" + name;
        this.damage = damage;
        this.shotInterval = shotInterval;
        this.spinUp = spinUp;
        this.range = range;
        this.grace = grace;
        this.yawSpeed = yawSpeed;
        this.pitchSpeed = pitchSpeed;
        this.elevation = elevation;
        this.depression = depression;
        this.barrel = barrel;
        this.accuracy = accuracy;
        this.capacity = capacity;
        this.consumption = consumption;
        this.casingDelay = casingDelay;
        this.fireSound = fireSound;
        this.ammo = java.util.Arrays.stream(ammo).map(config -> config.id).toList();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
