package com.hbm.saveddata.satellites;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class SatelliteRayScan extends Satellite {
    public static final int SCAN_RANGE = 250;

    public enum Emission {
        RADAR_WAVES, HIGH_ENERGY_PARTICLES, RADIO_WAVES, NEUTRON_EMISSION
    }


    private record Signal(BlockPos pos, Emission emission, long expiresAt) {}

    private static final Map<ServerLevel, Map<BlockPos, Signal>> SIGNALS = new WeakHashMap<>();
    private List<Signal> survey = List.of();

    @Override
    public String getType() {
        return "NB_RAY_SCANNER";
    }

    public static void reportEmission(Level level, BlockPos pos, Emission emission, int lifetime) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        var signals = SIGNALS.computeIfAbsent(serverLevel, key -> new LinkedHashMap<>());
        long tick = serverLevel.getGameTime();
        expire(signals, tick);
        BlockPos source = pos.immutable();
        signals.put(source, new Signal(source, emission, tick + lifetime));
    }

    @Override
    public void onCommandImpl(Level level, String... cmd) {
        if (!(level instanceof ServerLevel serverLevel) || cmd.length == 0) return;
        switch (cmd[0]) {
            case "survey" -> {
                var signals = SIGNALS.get(serverLevel);
                if (signals == null) {
                    survey = List.of();
                } else {
                    expire(signals, serverLevel.getGameTime());
                    survey = signals.values().stream().filter(this::inRange).toList();
                }
            }
            case "count" -> tx = Integer.toString(survey.size());
            case "getinfo", "getposition" -> {
                if (cmd.length != 2) return;
                if (survey.isEmpty()) {
                    tx = "";
                    return;
                }
                int index = IRORInteractive.parseInt(cmd[1], 1, survey.size()) - 1;
                Signal signal = survey.get(index);
                tx = cmd[0].equals("getinfo") ? signal.emission().name()
                        : signal.pos().getX() + ";" + signal.pos().getZ();
            }
            default -> { }
        }
    }

    private boolean inRange(Signal signal) {
        double dx = (double) signal.pos().getX() - targetX;
        double dz = (double) signal.pos().getZ() - targetZ;
        return dx * dx + dz * dz <= SCAN_RANGE * SCAN_RANGE;
    }

    private static void expire(Map<BlockPos, Signal> signals, long tick) {
        signals.values().removeIf(signal -> signal.expiresAt() < tick);
    }
}
