package com.hbm.tileentity.machine.fusion;

/**
 * Расчёты игрового термоядерного комплекса, не зависящие от мира и сетей.
 * Используются для согласования подачи энергии клистроном и распределения плазмы.
 */
public final class FusionPowerMath {
    private FusionPowerMath() {}

    /**
     * Линейное увеличение производительности до половины заполнения буфера.
     * Выше половины буфера производительность остаётся максимальной.
     */
    public static double speedFactor(double capacity, double stored) {
        if (!(capacity > 0) || !(stored > 0)) return 0D;
        return Math.min(1D, stored / capacity * 2D);
    }

    /**
     * Доля мощности на каждого активного получателя.
     * При отсутствии получателей плазма не передаётся.
     */
    public static double receiverShare(int receivers) {
        return switch (receivers) {
            case 1 -> 1D;
            case 2 -> 0.625D;
            case 3 -> 0.5D;
            case 4 -> 0.4375D;
            default -> 0D;
        };
    }
}
