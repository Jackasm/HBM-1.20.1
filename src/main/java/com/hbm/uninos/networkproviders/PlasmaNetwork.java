package com.hbm.uninos.networkproviders;

import com.hbm.tileentity.machine.fusion.IFusionPowerReceiver;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.NodeNet;

public class PlasmaNetwork extends NodeNet<IFusionPowerReceiver, Object, GenNode<PlasmaNetwork>> {
    @Override public void tick() {
        cleanup();
    }

    /** Снимок активных получателей для расчёта мощности всего реактора. */
    public java.util.List<IFusionPowerReceiver> activeReceivers() {
        if (!isValid()) return java.util.List.of();
        return getReceivers().keySet().stream()
                .filter(receiver -> !NodeNet.isInvalid(receiver))
                .toList();
    }
}
