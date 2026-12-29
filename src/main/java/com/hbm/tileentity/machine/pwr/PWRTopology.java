package com.hbm.tileentity.machine.pwr;

import com.hbm.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Рассчитывает статистику игровой многоблочной машины один раз на поколение сборки. */
public record PWRTopology(List<BlockPos> rods, List<BlockPos> ports,
                          int connections, int controlledConnections, int exchangers,
                          int sinks, int channels, int sources) {
    public PWRTopology {
        rods = List.copyOf(rods);
        ports = List.copyOf(ports);
    }

    public int rodCount() { return rods.size(); }

    public static PWRTopology of(Map<BlockPos, BlockState> original) {
        List<BlockPos> rods = new ArrayList<>();
        List<BlockPos> ports = new ArrayList<>();
        int exchangers = 0, sinks = 0, channels = 0, sources = 0;
        for (var entry : original.entrySet()) {
            BlockState state = entry.getValue();
            if (state.is(ModBlocks.PWR_FUEL.get())) rods.add(entry.getKey());
            else if (state.is(ModBlocks.PWR_PORT.get())) ports.add(entry.getKey());
            else if (state.is(ModBlocks.PWR_HEATEX.get())) exchangers++;
            else if (state.is(ModBlocks.PWR_HEATSINK.get())) sinks++;
            else if (state.is(ModBlocks.PWR_CHANNEL.get())) channels++;
            else if (state.is(ModBlocks.PWR_NEUTRON_SOURCE.get())) sources++;
        }
        int connections = 0, controlledConnections = 0;
        for (BlockPos rod : rods) {
            for (Direction direction : Direction.values()) {
                boolean controlled = false;
                for (int i = 1; i < 16; i++) {
                    BlockState state = original.get(rod.relative(direction, i));
                    if (state == null || state.is(ModBlocks.PWR_CASING.get())) break;
                    if (state.is(ModBlocks.PWR_CONTROL.get())) controlled = true;
                    int weight = state.is(ModBlocks.PWR_FUEL.get()) ? 1
                            : state.is(ModBlocks.PWR_REFLECTOR.get()) ? 2 : 0;
                    if (weight == 0) continue;
                    if (controlled) controlledConnections += weight;
                    else connections += weight;
                    break;
                }
            }
        }
        return new PWRTopology(rods, ports, connections / 2, controlledConnections / 2,
                exchangers, Math.min(sinks, 80), channels, sources);
    }
}
