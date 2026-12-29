package com.hbm.uninos.networkproviders;

import com.hbm.tileentity.machine.fusion.IKlystronReceiver;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.NodeNet;

public class KlystronNetwork extends NodeNet<IKlystronReceiver, Object, GenNode<KlystronNetwork>> {
    @Override public void tick() {
        cleanup();
    }

    /** Один источник возбуждает только один подключённый реактор. */
    public boolean provide(long power) {
        if (!isValid() || power < 0) return false;
        for (IKlystronReceiver receiver : getReceivers().keySet()) {
            if (NodeNet.isInvalid(receiver)) continue;
            if (power > 0) receiver.receiveKlystronPower(power);
            return true;
        }
        return false;
    }
}
