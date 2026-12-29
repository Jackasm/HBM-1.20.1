package com.hbm.blocks.machine.pile;

import net.minecraft.util.StringRepresentable;
import java.util.Locale;

/** Named block states replacing the original metadata values. */
public enum PilePart implements StringRepresentable {
    DUMMY, CORE, CHANNEL, FUEL_IN, FUEL_OUT, AIR_IN, AIR_OUT, CONTROL, EDGE, CONTROL_END;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
