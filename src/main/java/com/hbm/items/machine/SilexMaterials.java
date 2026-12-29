package com.hbm.items.machine;

/** Порядок классов отходов соответствует метаданным оригинала 1.7.10. */
public final class SilexMaterials {
    private SilexMaterials() {}

    public enum LongWaste { URANIUM235, URANIUM233, NEPTUNIUM, THORIUM, SCHRABIDIUM }
    public enum ShortWaste {
        URANIUM235, URANIUM233, NEPTUNIUM, PLUTONIUM239, PLUTONIUM240,
        PLUTONIUM241, AMERICIUM242, SCHRABIDIUM
    }
}
