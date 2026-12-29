package com.hbm.tileentity.machine.fusion;

public interface IKlystronReceiver {
    /** Принимает энергию возбуждения за текущий игровой тик. */
    void receiveKlystronPower(long power);
}
