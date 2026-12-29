package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;
import net.minecraft.world.item.ItemStack;

public class ItemChemicalDye extends ItemEnumMulti<ItemChemicalDye.EnumChemDye> {
    public ItemChemicalDye(Properties properties) {
        super(properties, EnumChemDye.class, true);
    }

    public int getColor(ItemStack stack, int tintIndex) {
        return tintIndex == 1 ? ((EnumChemDye) getType(stack)).color : 0xFFFFFF;
    }

    public enum EnumChemDye {
        BLACK(1973019),
        RED(11743532),
        GREEN(3887386),
        BROWN(5320730),
        BLUE(2437522),
        PURPLE(8073150),
        CYAN(2651799),
        SILVER(11250603),
        GRAY(4408131),
        PINK(14188952),
        LIME(4312372),
        YELLOW(14602026),
        LIGHTBLUE(6719955),
        MAGENTA(12801229),
        ORANGE(15435844),
        WHITE(15790320);

        public final int color;

        EnumChemDye(int color) {
            this.color = color;
        }
    }
}
