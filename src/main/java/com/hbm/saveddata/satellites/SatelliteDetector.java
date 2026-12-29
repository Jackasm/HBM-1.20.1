package com.hbm.saveddata.satellites;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class SatelliteDetector extends Satellite {
    private static final int SIGNAL_DURATION = 10;
    private static final int POSITION_UNCERTAINTY = 2_500;
    private static final Map<ServerLevel, ArrayDeque<Burst>> BURSTS = new WeakHashMap<>();

    private record Burst(long expiresAt, int x, int z) {}

    private List<Burst> survey = List.of();

    @Override
    public String getType() {
        return "UWB_EMISSION_DETECTOR";
    }

    public static void reportEmission(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        var bursts = BURSTS.computeIfAbsent(serverLevel, key -> new ArrayDeque<>());
        expire(bursts, serverLevel.getGameTime());
        int offsetX = (int) (Mth.clamp(level.random.nextGaussian(), -1, 1) * POSITION_UNCERTAINTY);
        int offsetZ = (int) (Mth.clamp(level.random.nextGaussian(), -1, 1) * POSITION_UNCERTAINTY);
        bursts.addLast(new Burst(serverLevel.getGameTime() + SIGNAL_DURATION, pos.getX() + offsetX, pos.getZ() + offsetZ));
    }

    @Override
    public void onCommandImpl(Level level, String... cmd) {
        if (!(level instanceof ServerLevel serverLevel) || cmd.length == 0) return;
        switch (cmd[0]) {
            case "survey" -> {
                var bursts = BURSTS.get(serverLevel);
                if (bursts == null) {
                    survey = List.of();
                } else {
                    expire(bursts, serverLevel.getGameTime());
                    survey = List.copyOf(bursts);
                }
            }
            case "count" -> tx = Integer.toString(survey.size());
            case "gettype", "getposition" -> {
                if (cmd.length != 2) return;
                if (survey.isEmpty()) {
                    tx = "";
                    return;
                }
                int index = IRORInteractive.parseInt(cmd[1], 1, survey.size()) - 1;
                Burst burst = survey.get(index);
                tx = cmd[0].equals("gettype") ? "MEDIUM" : burst.x() + ";" + burst.z();
            }
            default -> { }
        }
    }

    private static void expire(ArrayDeque<Burst> bursts, long tick) {
        while (!bursts.isEmpty() && bursts.getFirst().expiresAt() < tick) bursts.removeFirst();
    }
}
