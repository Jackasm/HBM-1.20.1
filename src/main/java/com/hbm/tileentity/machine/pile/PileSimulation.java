package com.hbm.tileentity.machine.pile;

import com.hbm.blocks.machine.pile.PileBounds;
import com.hbm.blocks.machine.pile.PileChannelType;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** Игровая симуляция поленницы, отделённая от операций над миром. */
final class PileSimulation {
    private final int depth;
    private final List<PileChannel> fuel = new ArrayList<>();
    private final List<PileChannel> vents = new ArrayList<>();
    private final Slice[] slices;

    private static final class Slice {
        final PileChannelType type;
        final List<PileChannel> channels = new ArrayList<>();
        Slice(PileChannelType type) { this.type = type; }

        double output() {
            double sum = 0;
            for (PileChannel channel : channels) sum += channel.outgoingNeutrons();
            return sum;
        }

        void receive(double flux) {
            for (PileChannel channel : channels) channel.addIncomingNeutrons(flux);
        }

        double transmission(int depth) {
            if (type != PileChannelType.CONTROL) return 1;
            if (depth - 1 < 3) return 0;
            double sum = 0;
            for (PileChannel channel : channels) sum += channel.control();
            return Mth.clamp(sum / (depth - 1), 0, 0.5);
        }
    }

    private static void addSlice(Slice[] slices, PileBounds bounds, PileChannel channel) {
        int index = bounds.localWidth(channel.path().entry()) + bounds.left();
        if (index < 1 || index >= slices.length - 1) return;
        PileChannelType type = channel.path().type();
        if (slices[index] == null) slices[index] = new Slice(type);
        if (slices[index].type == type) slices[index].channels.add(channel);
    }

    /** Топология сохраняется до следующего изменения состава каналов. */
    PileSimulation(PileBounds bounds, List<PileChannel> channels) {
        depth = bounds.depth();
        slices = new Slice[bounds.width()];
        // Как в оригинале, топливные каналы имеют приоритет над управляющими в общем срезе.
        for (PileChannel channel : channels) {
            switch (channel.path().type()) {
                case FUEL -> {
                    fuel.add(channel);
                    addSlice(slices, bounds, channel);
                }
                case VENTILATION -> vents.add(channel);
                case CONTROL -> { }
            }
        }
        for (PileChannel channel : channels)
            if (channel.path().type() == PileChannelType.CONTROL) addSlice(slices, bounds, channel);
    }

    double tick(BiConsumer<PileChannel, Double> ventEffect) {
        // Сначала все каналы реагируют на поток предыдущего тика, затем получают новый.
        for (PileChannel channel : fuel) channel.react();

        for (int i = 1; i < slices.length - 1; i++) {
            Slice source = slices[i];
            if (source == null || source.type != PileChannelType.FUEL) continue;
            double output = source.output();
            source.receive(output);
            for (int direction = -1; direction <= 1; direction += 2) {
                double multiplier = 1;
                for (int j = i + direction; j >= 1 && j < slices.length - 1; j += direction) {
                    Slice neighbor = slices[j];
                    if (neighbor == null) continue;
                    multiplier *= neighbor.transmission(depth);
                    if (neighbor.type == PileChannelType.FUEL) neighbor.receive(output * multiplier);
                }
            }
        }

        // Вентиляционный канал охлаждает топливные каналы на своей высоте и соседних уровнях.
        for (PileChannel vent : vents) {
            if (vent.air() <= 0) continue;
            double capacity = (double) vent.air() / PileChannel.MAX_AIR;
            int height = vent.path().entry().getY();
            for (PileChannel channel : fuel) {
                if (Math.abs(channel.path().entry().getY() - height) <= 1)
                    channel.setHeat(channel.heat() * (1 - capacity * 0.05));
            }
            vent.consumeAir((int) Math.ceil(capacity * 5));
            ventEffect.accept(vent, capacity);
        }

        double highest = 0;
        for (PileChannel channel : fuel) {
            channel.setHeat(Math.max(20, channel.heat() * 0.999));
            highest = Math.max(highest, channel.heat());
        }
        return highest;
    }
}
