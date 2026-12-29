package com.hbm.api.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

/** Параметры транспорта по эталону HBM 1.7.10. */
public final class PneumaticTransport {
    public static final int AIR_COST = 50;
    public static final int TRANSFER_INTERVAL = 5;
    public static final int ITEMS_PER_TRANSFER = 64;
    public static final int AIR_CAPACITY = 4000;

    private PneumaticTransport() {}

    public static int range(int pressure) {
        return switch (pressure) {
            case 1 -> 10;
            case 2 -> 25;
            case 3 -> 100;
            case 4 -> 250;
            case 5 -> 1000;
            default -> 0;
        };
    }

    /** В оригинале дальность измеряется по прямой, а не длиной труб. */
    public static boolean withinRange(BlockPos source, BlockPos target, int pressure) {
        int range = range(pressure);
        if (range == 0) return false;
        double dx = (double) source.getX() - target.getX();
        double dy = (double) source.getY() - target.getY();
        double dz = (double) source.getZ() - target.getZ();
        return dx * dx + dy * dy + dz * dz <= (double) range * range;
    }

    public static int transferLimit(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return Math.min(stack.getCount(), Math.max(1, Math.min(ITEMS_PER_TRANSFER, stack.getMaxStackSize())));
    }
}
