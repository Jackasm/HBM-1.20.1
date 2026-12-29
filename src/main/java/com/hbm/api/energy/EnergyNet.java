package com.hbm.api.energy;

import com.hbm.uninos.EnergyNode;
import com.hbm.uninos.NodeNet;

import java.util.ArrayList;
import java.util.List;

public class EnergyNet extends NodeNet<IEnergyReceiver, IEnergyProvider, EnergyNode> {

    private record ProviderEntry(IEnergyProvider provider, long available) {}
    private record ReceiverEntry(IEnergyReceiver receiver, long demand) {}

    private static final IEnergyReceiver.ConnectionPriority[] PRIORITIES = IEnergyReceiver.ConnectionPriority.values();

    public long energyTracker = 0L;

    @Override
    public void resetTrackers() {
        this.energyTracker = 0L;
    }

    @Override
    public void tick() {
        cleanupExpiredParticipants();
        if (getProviders().isEmpty() || getReceivers().isEmpty()) return;

        List<ProviderEntry> activeProviders = new ArrayList<>();
        long available = 0;
        for (IEnergyProvider provider : getProviders().keySet()) {
            long limit = Math.min(provider.getPower(), provider.getProviderSpeed());
            if (limit > 0) {
                activeProviders.add(new ProviderEntry(provider, limit));
                available = addCapacity(available, limit);
            }
        }

        long used = sendToReceivers(available);
        long remaining = used;
        long remainingCapacity = available;
        for (ProviderEntry entry : activeProviders) {
            if (remaining == 0) break;
            long debit = share(remaining, entry.available(), remainingCapacity);
            if (debit > 0) entry.provider().usePower(debit);
            remaining -= debit;
            remainingCapacity = Math.max(0, remainingCapacity - entry.available());
        }

        energyTracker += used;
    }

    /**
     * Передаёт энергию от диода. Возвращает невостребованный остаток.
     */
    public long sendPowerDiode(long power) {
        cleanupExpiredParticipants();
        long used = sendToReceivers(power);
        energyTracker += used;
        return power - used;
    }


    private long sendToReceivers(long budget) {
        if (budget <= 0 || getReceivers().isEmpty()) return 0;

        List<List<ReceiverEntry>> groups = new ArrayList<>(PRIORITIES.length);
        long[] demands = new long[PRIORITIES.length];
        for (int i = 0; i < PRIORITIES.length; i++) groups.add(new ArrayList<>());

        for (IEnergyReceiver receiver : getReceivers().keySet()) {
            long demand = Math.min(receiver.getMaxPower() - receiver.getPower(), receiver.getReceiverSpeed());
            if (demand <= 0) continue;
            int priority = receiver.getPriority().ordinal();
            groups.get(priority).add(new ReceiverEntry(receiver, demand));
            demands[priority] = addCapacity(demands[priority], demand);
        }

        long remaining = budget;
        for (int priority = PRIORITIES.length - 1; priority >= 0 && remaining > 0; priority--) {
            long demand = demands[priority];
            long groupBudget = Math.min(demand, remaining);
            for (ReceiverEntry entry : groups.get(priority)) {
                if (groupBudget == 0) break;
                long offered = share(groupBudget, entry.demand(), demand);
                if (offered > 0) {
                    long accepted = offered - entry.receiver().transferPower(offered);
                    groupBudget -= accepted;
                    remaining -= accepted;
                }
                demand = Math.max(0, demand - entry.demand());
            }
        }
        return budget - remaining;
    }

}
