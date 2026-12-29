package com.hbm_addons.test;

import com.hbm.uninos.EnergyNode;
import com.hbm.uninos.UniNodespace;
import com.sun.management.ThreadMXBean;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Измеряет стоимость серверного тика UniNodespace на связной линии многопозиционных узлов. */
public final class NetworkTopologyBenchRunner extends TestRunner {
    private static final int WARMUP_TICKS = 300;
    private static final int SAMPLES = 300;

    public NetworkTopologyBenchRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        ThreadMXBean memory = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);
        if (memory != null && memory.isThreadAllocatedMemorySupported()) {
            memory.setThreadAllocatedMemoryEnabled(true);
        } else {
            memory = null;
        }

        measure(1_000, memory);
        measure(10_000, memory);
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private void measure(int size, ThreadMXBean memory) {
        List<EnergyNode> line = new ArrayList<>(size);
        BlockPos first = level.getSharedSpawnPos().above(300);
        try {
            for (int i = 0; i < size; i++) {
                BlockPos pos = first.east(i * 2);
                EnergyNode node = new EnergyNode(pos, pos.east());
                if (i > 0) node.addConnection(pos.west(), Direction.WEST);
                if (i < size - 1) node.addConnection(pos.east(2), Direction.EAST);
                UniNodespace.createNode(level, node);
                line.add(node);
            }
            for (int i = 0; i < WARMUP_TICKS; i++) UniNodespace.tick();
            var net = line.get(0).getNet();
            check("connected_" + size, net != null && net.getLinks().size() == size);

            long[] times = new long[SAMPLES];
            long thread = Thread.currentThread().getId();
            long bytesBefore = memory == null ? 0 : memory.getThreadAllocatedBytes(thread);
            for (int i = 0; i < times.length; i++) {
                long t = System.nanoTime();
                UniNodespace.tick();
                times[i] = System.nanoTime() - t;
            }
            if (memory != null) {
                metric("bytes_per_tick_" + size, (memory.getThreadAllocatedBytes(thread) - bytesBefore) / SAMPLES);
            }
            Arrays.sort(times);
            metric("median_us_" + size, times[times.length / 2] / 1_000.0);
            metric("p95_us_" + size, times[times.length * 95 / 100] / 1_000.0);

            int middleIndex = size / 2;
            var middle = line.get(middleIndex);
            UniNodespace.destroyNode(level, middle);
            long start = System.nanoTime();
            UniNodespace.tick();
            metric("split_us_" + size, (System.nanoTime() - start) / 1_000.0);
            check("split_" + size, line.get(0).hasValidNet() && line.get(size - 1).hasValidNet()
                    && line.get(0).getNet() != line.get(size - 1).getNet());
        } finally {
            for (EnergyNode node : line) UniNodespace.destroyNode(level, node);
        }
    }
}
