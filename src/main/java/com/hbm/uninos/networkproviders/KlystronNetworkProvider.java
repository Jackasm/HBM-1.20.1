package com.hbm.uninos.networkproviders;

import com.hbm.uninos.INetworkProvider;

public final class KlystronNetworkProvider implements INetworkProvider<KlystronNetwork> {
    public static final KlystronNetworkProvider INSTANCE = new KlystronNetworkProvider();
    private KlystronNetworkProvider() {}

    @Override public KlystronNetwork provideNetwork() {
        return new KlystronNetwork();
    }
}
