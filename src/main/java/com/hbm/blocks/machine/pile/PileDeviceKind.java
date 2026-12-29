package com.hbm.blocks.machine.pile;

import net.minecraft.util.StringRepresentable;
import java.util.Locale;

public enum PileDeviceKind implements StringRepresentable {
    LOADER, VENT, CONTROL;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
