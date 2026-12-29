package com.hbm.blocks.machine.pile;

import net.minecraft.core.Direction;

/** Тип канала определяется его осью относительно контроллера. */
public enum PileChannelType {
    FUEL, VENTILATION, CONTROL;

    public static PileChannelType forDirection(Direction inward, Direction direction) {
        if (direction.getAxis().isVertical()) return CONTROL;
        return inward.getAxis() == direction.getAxis() ? FUEL : VENTILATION;
    }

    public PilePart entryPart() {
        return switch (this) {
            case FUEL -> PilePart.FUEL_IN;
            case VENTILATION -> PilePart.AIR_IN;
            case CONTROL -> PilePart.CONTROL;
        };
    }

    public PilePart exitPart() {
        return switch (this) {
            case FUEL -> PilePart.FUEL_OUT;
            case VENTILATION -> PilePart.AIR_OUT;
            case CONTROL -> PilePart.CONTROL;
        };
    }
}
