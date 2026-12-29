package com.hbm.items.machine;

import com.hbm.inventory.fluid.trait.FT_Combustible.FuelGrade;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public class ItemPistons extends Item {
    public enum EnumPistonType {
        STEEL(1, .75, .25, 0, 0),
        DURA(.5, 1, .9, .5, 0),
        DESH(0, .5, 1, .75, 0),
        STARMETAL(.5, .75, 1, .9, .5);
        public final double[] eff;
        EnumPistonType(double... eff) { this.eff = eff; }
    }

    private final EnumPistonType type;
    public ItemPistons(Properties properties, EnumPistonType type) {
        super(properties);
        this.type = type;
    }
    public EnumPistonType getPistonType() { return type; }
    public double efficiency(FuelGrade grade) { return type.eff[grade.ordinal()]; }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.hbm.piston.efficiency").withStyle(ChatFormatting.YELLOW));
        for (FuelGrade grade : FuelGrade.values()) {
            tooltip.add(Component.translatable("tooltip.hbm.fuel_grade." + grade.name().toLowerCase(java.util.Locale.ROOT))
                    .append(": ").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal((int)(efficiency(grade)*100) + "%").withStyle(ChatFormatting.RED)));
        }
    }
}
