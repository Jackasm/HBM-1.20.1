package com.hbm.saveddata.satellites;

import com.hbm.items.ModItems;
import com.hbm.saveddata.SatelliteSavedData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Arrays;

public class SatelliteASAT extends Satellite {
    private static final int CAPACITY = 4;
    private static final int MISSILES_PER_PAYLOAD = 2;

    private int missilesLoaded;

    @Override
    public String getType() {
        return "ORBITAL_MISSILE_PLATFORM";
    }

    @Override
    public Component[] getInfo(Level level) {
        Component[] info = super.getInfo(level);
        info = Arrays.copyOf(info, info.length + 1);
        info[info.length - 1] = Component.translatable("satellite.asat.missiles_loaded", missilesLoaded);
        return info;
    }

    @Override
    protected boolean acceptPayload(ServerLevel level, ItemStack payload) {
        if (!payload.is(ModItems.SAT_ASAT_AMMO.get()) || missilesLoaded >= CAPACITY) return false;
        missilesLoaded = Math.min(CAPACITY, missilesLoaded + MISSILES_PER_PAYLOAD);
        return true;
    }

    @Override
    public void onCommandImpl(Level level, String... args) {
        if (!(level instanceof ServerLevel server) || args.length == 0) return;
        if ("getmissilecount".equals(args[0])) {
            tx = Integer.toString(missilesLoaded);
        } else if ("fire".equals(args[0]) && args.length == 2) {
            fire(server, args[1]);
        }
    }

    private void fire(ServerLevel level, String positionData) {
        if (missilesLoaded == 0) {
            tx = "NO AMMO";
            return;
        }

        missilesLoaded--;
        var data = SatelliteSavedData.getData(level);
        var targetFrequency = data.sats.entrySet().stream()
                .filter(entry -> entry.getValue().getPositionData().equals(positionData))
                .map(java.util.Map.Entry::getKey).min(Integer::compareTo);
        if (targetFrequency.isPresent() && level.random.nextBoolean()) {
            data.sats.remove(targetFrequency.get());
            showImpact(level);
            tx = "TARGET DESTROYED";
        } else {
            tx = "TARGET MISSED";
        }
        data.setDirty();
    }

    private void showImpact(ServerLevel level) {
        for (var player : level.players()) {
            double x = player.getX() + level.random.nextGaussian() * 40;
            double y = Math.max(player.getY() + 24, level.getMaxBuildHeight() - 64);
            double z = player.getZ() + level.random.nextGaussian() * 40;
            level.sendParticles(player, ParticleTypes.EXPLOSION_EMITTER, true, x, y, z, 1, 0, 0, 0, 0);
            level.sendParticles(player, ParticleTypes.END_ROD, true, x, y, z, 16, 1.5, 1.5, 1.5, 0.1);
        }
    }

    @Override
    public void writeToNBT(CompoundTag tag) {
        super.writeToNBT(tag);
        tag.putInt("missilesLoaded", missilesLoaded);
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        super.readFromNBT(tag);
        missilesLoaded = Mth.clamp(tag.getInt("missilesLoaded"), 0, CAPACITY);
    }
}
