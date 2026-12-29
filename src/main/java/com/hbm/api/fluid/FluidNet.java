package com.hbm.api.fluid;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.uninos.NodeNet;
import com.hbm.util.HBMEnums;
import com.hbm.util.Tuple.Pair;

import java.util.ArrayList;
import java.util.List;

public class FluidNet extends NodeNet<IFluidReceiver, IFluidProvider, FluidNode> {

    private static final int PRIORITY_COUNT = HBMEnums.ConnectionPriority.values().length;

    protected final FluidTypeHBM type;

    private record Port<T>(T participant, int minPressure, int maxPressure) {
        boolean supports(int pressure) {
            return minPressure <= pressure && pressure <= maxPressure;
        }
    }

    public long fluidTracker = 0L;

    public FluidNet(FluidTypeHBM type) {
        this.type = type;
    }

    @Override
    public void resetTrackers() {
        this.fluidTracker = 0L;
    }

    @Override
    public void tick() {
        cleanupExpiredParticipants();
        if (getReceivers().isEmpty() || getProviders().isEmpty()) return;

        List<Port<IFluidProvider>> providers = new ArrayList<>();
        List<Port<IFluidReceiver>> receivers = new ArrayList<>();
        for (IFluidProvider provider : getProviders().keySet()) {
            int[] range = provider.getProvidingPressureRange(type);
            providers.add(new Port<>(provider, range[0], range[1]));
        }
        for (IFluidReceiver receiver : getReceivers().keySet()) {
            int[] range = receiver.getReceivingPressureRange(type);
            receivers.add(new Port<>(receiver, range[0], range[1]));
        }

        // Заканчиваем списание на одном давлении до расчёта остатков на следующем.
        for (int pressure = 0; pressure <= IFluidUser.HIGHEST_VALID_PRESSURE; pressure++) {
            transferAtPressure(pressure, providers, receivers);
        }
    }

    private void transferAtPressure(int pressure, List<Port<IFluidProvider>> providers,
                                    List<Port<IFluidReceiver>> receivers) {
        List<Pair<IFluidProvider, Long>> activeProviders = new ArrayList<>();
        long available = 0;
        for (Port<IFluidProvider> port : providers) {
            if (!port.supports(pressure)) continue;
            IFluidProvider provider = port.participant();
            long limit = Math.min(provider.getFluidAvailable(type, pressure), provider.getProviderSpeed(type, pressure));
            if (limit <= 0) continue;
            activeProviders.add(new Pair<>(provider, limit));
            available = addCapacity(available, limit);
        }
        if (available == 0) return;

        List<List<Pair<IFluidReceiver, Long>>> groups = new ArrayList<>(PRIORITY_COUNT);
        long[] demands = new long[PRIORITY_COUNT];
        for (int i = 0; i < PRIORITY_COUNT; i++) groups.add(new ArrayList<>());
        for (Port<IFluidReceiver> port : receivers) {
            if (!port.supports(pressure)) continue;
            IFluidReceiver receiver = port.participant();
            long demand = Math.min(receiver.getDemand(type, pressure), receiver.getReceiverSpeed(type, pressure));
            if (demand <= 0) continue;
            int priority = receiver.getFluidPriority().ordinal();
            groups.get(priority).add(new Pair<>(receiver, demand));
            demands[priority] = addCapacity(demands[priority], demand);
        }

        long remaining = available;
        for (int priority = PRIORITY_COUNT - 1; priority >= 0 && remaining > 0; priority--) {
            long demand = demands[priority];
            long groupBudget = Math.min(remaining, demand);
            for (Pair<IFluidReceiver, Long> entry : groups.get(priority)) {
                if (groupBudget == 0) break;
                long offered = share(groupBudget, entry.value(), demand);
                if (offered > 0) {
                    long accepted = offered - entry.key().transferFluid(type, pressure, offered);
                    groupBudget -= accepted;
                    remaining -= accepted;
                }
                demand = Math.max(0, demand - entry.value());
            }
        }

        long received = available - remaining;
        long remainingCapacity = available;
        long toDebit = received;
        for (Pair<IFluidProvider, Long> entry : activeProviders) {
            if (toDebit == 0) break;
            long debit = share(toDebit, entry.value(), remainingCapacity);
            if (debit > 0) entry.key().useUpFluid(type, pressure, debit);
            toDebit -= debit;
            remainingCapacity = Math.max(0, remainingCapacity - entry.value());
        }

        fluidTracker += received;
    }
}
