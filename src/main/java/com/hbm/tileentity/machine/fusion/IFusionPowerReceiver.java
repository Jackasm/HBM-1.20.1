package com.hbm.tileentity.machine.fusion;

public interface IFusionPowerReceiver {
    /** Учитывается ли потребитель при делении мощности плазмы. */
    boolean receivesFusionPower();

    /** Нейтронный поток не делится между потребителями. */
    void receiveFusionPower(long fusionPower, double neutronPower, float red, float green, float blue);
}
