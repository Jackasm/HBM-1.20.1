package com.hbm.uninos.networkproviders;

import com.hbm.uninos.INetworkProvider;

public final class PlasmaNetworkProvider implements INetworkProvider<PlasmaNetwork> {
    public static final PlasmaNetworkProvider INSTANCE = new PlasmaNetworkProvider();
    private PlasmaNetworkProvider() {}

    @Override public PlasmaNetwork provideNetwork() {
        return new PlasmaNetwork();
    }
}
