package com.hbm.saveddata.satellites;

public class SatelliteMapper extends Satellite {

    @Override public String getType() { return "NOT_A_SPY_SATELLITE_:)"; }

    public SatelliteMapper() {
        this.ifaceAcs.add(InterfaceActions.HAS_MAP);
        this.satIface = Interfaces.SAT_PANEL;
    }
}