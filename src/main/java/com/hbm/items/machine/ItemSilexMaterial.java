package com.hbm.items.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.Locale;

/** Материалы переработки; CustomModelData заменяет старый metadata без расхода прочности. */
public class ItemSilexMaterial extends com.hbm.items.special.ItemNuclearWaste {
    private final int variants;
    private final boolean pellet;

    public ItemSilexMaterial(Properties properties, int variants, boolean pellet) {
        super(properties);
        this.variants = variants;
        this.pellet = pellet;
    }

    @Override public boolean hasCustomEntity(ItemStack stack) { return pellet || variants == 5; }
    @Override public int getEntityLifespan(ItemStack stack, Level level) {
        return hasCustomEntity(stack) ? Integer.MAX_VALUE : 6000;
    }

    public int variants() { return variants; }

    public static int variant(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0;
    }

    public static ItemStack stack(Item item, int count, int variant) {
        ItemStack stack = new ItemStack(item, count);
        if (variant != 0) stack.getOrCreateTag().putInt("CustomModelData", variant);
        return stack;
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level level,
                                          List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        int variant = variant(stack);
        if (variant < 0 || variant >= variants) return;
        if (pellet) {
            lines.add(Component.translatable("item.hbm.silex_material.recycling").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("item.hbm.silex_material.burnup", variant % 5).withStyle(ChatFormatting.GOLD));
            if (variant >= 5) lines.add(Component.translatable("item.hbm.silex_material.xenon").withStyle(ChatFormatting.DARK_PURPLE));
        } else {
            Enum<?> source = variants == 5 ? SilexMaterials.LongWaste.values()[variant]
                    : SilexMaterials.ShortWaste.values()[variant];
            lines.add(Component.translatable("item.hbm.silex_material.source." + source.name().toLowerCase(Locale.ROOT))
                    .withStyle(ChatFormatting.ITALIC));
        }
    }
}
