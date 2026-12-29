package com.hbm.items.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class ItemPACoil extends Item {
    public enum CoilType {
        GOLD(0, 2200, 15),
        NIOBIUM(1500, 8400, 21),
        BSCCO(7500, 15000, 27),
        CHLOROPHYTE(14500, 75000, 51);

        public final int quadMin, quadMax, diMin, diMax, diDistMin;
        CoilType(int min, int max, int distance) {
            quadMin = diMin = min;
            quadMax = diMax = max;
            diDistMin = distance;
        }
    }

    private final CoilType type;
    public ItemPACoil(Properties properties, CoilType type) {
        super(properties.stacksTo(1));
        this.type = type;
    }

    public CoilType getCoilType() { return type; }
    @Nullable public static CoilType getType(ItemStack stack) {
        return stack.getItem() instanceof ItemPACoil coil ? coil.type : null;
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level level,
                                           List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hbm.pa_coil.quadrupole", type.quadMin, type.quadMax).withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("tooltip.hbm.pa_coil.dipole", type.diMin, type.diMax).withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("tooltip.hbm.pa_coil.distance", type.diDistMin).withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("tooltip.hbm.pa_coil.minimum").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.hbm.pa_coil.maximum").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.hbm.pa_coil.double_penalty").withStyle(ChatFormatting.RED));
    }
}
