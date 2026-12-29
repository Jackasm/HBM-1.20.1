package com.hbm.blocks.machine;

import net.minecraft.core.BlockPos;
import java.util.LinkedHashMap;
import java.util.Map;

/** Раскладка одного яруса WATZ по TileEntityWatzStruct из 1.7.10. */
public final class WatzStructure {
    private WatzStructure() {}

    public enum Part { CORE, CHAMBER, COOLER, RIVETED_CASING }

    public static Map<BlockPos, Part> layout(BlockPos core) {
        Map<BlockPos, Part> result = new LinkedHashMap<>();
        for (int y = 0; y < 3; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    int a = Math.abs(x), b = Math.abs(z);
                    Part part;
                    if (a == 0 && b == 0) part = y == 0 ? Part.CORE : Part.COOLER;
                    else if (a <= 2 && b <= 2 && (a == 0 || b == 0 || (a == 1 && b == 1))) part = Part.CHAMBER;
                    else if ((a == 2 && b == 1) || (a == 1 && b == 2)) part = Part.COOLER;
                    else if ((a == 3 && b <= 1) || (b == 3 && a <= 1) || (a == 2 && b == 2)) part = Part.RIVETED_CASING;
                    else continue;
                    result.put(core.offset(x, y, z), part);
                }
            }
        }
        return Map.copyOf(result);
    }
}
