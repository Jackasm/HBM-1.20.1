package com.hbm.items.machine;

import com.hbm.items.ModItems;
import com.hbm.util.BobMathUtil;
import net.minecraft.util.Mth;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Новый комплект стержней поленницы, отдельно от старых графитовых реакторов. */
public class ItemPileRodMK2 extends Item {
    public static final String KEY_NBT_DEPLETION = "depletion";

    public enum Kind {
        // Значения игровой симуляции оригинального Chicago Pile.
        RA226BE(1, 0, 0, 0),
        PO210BE(1, 0, 0, 0),
        ZR(0, 0, 0, 0),
        NU(0, 1, 25000, 0.25),
        PU239(0, 1, 500, 0.5),
        RGP(0, 1, 1000, 0.5),
        WASTE(0, 1, 0, 1.5),
        THORIUM(0, 1, 35000, 0.25),
        THORIUM_FUEL(0, 1, 2000, 0.5);

        public final double neutronSource, reactionMultiplier, lifetime, heatMultiplier;

        Kind(double neutronSource, double reactionMultiplier, double lifetime, double heatMultiplier) {
            this.neutronSource = neutronSource;
            this.reactionMultiplier = reactionMultiplier;
            this.lifetime = lifetime;
            this.heatMultiplier = heatMultiplier;
        }

        public Kind product() {
            return switch (this) {
                case NU -> PU239;
                case PU239 -> RGP;
                case RGP, THORIUM_FUEL -> WASTE;
                case THORIUM -> THORIUM_FUEL;
                default -> this;
            };
        }

        public Item item() {
            return switch (this) {
                case RA226BE -> ModItems.PILE_MK2_ROD_RA226BE.get();
                case PO210BE -> ModItems.PILE_MK2_ROD_PO210BE.get();
                case ZR -> ModItems.PILE_MK2_ROD_ZR.get();
                case NU -> ModItems.PILE_MK2_ROD_NU.get();
                case PU239 -> ModItems.PILE_MK2_ROD_PU239.get();
                case RGP -> ModItems.PILE_MK2_ROD_RGP.get();
                case WASTE -> ModItems.PILE_MK2_ROD_WASTE.get();
                case THORIUM -> ModItems.PILE_MK2_ROD_THORIUM.get();
                case THORIUM_FUEL -> ModItems.PILE_MK2_ROD_THORIUM_FUEL.get();
            };
        }
    }

    private final Kind kind;

    public ItemPileRodMK2(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind getKind() { return kind; }

    public static double getDepletion(ItemStack stack) {
        if (!stack.hasTag()) return 0;
        double value = stack.getTag().getDouble(KEY_NBT_DEPLETION);
        return Double.isFinite(value) ? Math.max(0, value) : 0;
    }

    public static double getDepletionPercent(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemPileRodMK2 rod) || rod.kind.lifetime <= 0) return 0;
        return Mth.clamp(getDepletion(stack) / rod.kind.lifetime * 100, 0, 100);
    }

    public static double getReactivity(ItemStack stack, double incoming) {
        if (!(stack.getItem() instanceof ItemPileRodMK2 rod)) return 0;
        double flux = Double.isFinite(incoming) ? Math.max(0, incoming) : 0;
        return rod.kind.neutronSource + BobMathUtil.squirt(flux) * rod.kind.reactionMultiplier;
    }

    public static double getHeatPerNeutron(ItemStack stack) {
        return stack.getItem() instanceof ItemPileRodMK2 rod ? rod.kind.heatMultiplier : 0;
    }

    public static ItemStack react(ItemStack stack, double flux) {
        if (!(stack.getItem() instanceof ItemPileRodMK2 rod) || rod.kind.lifetime <= 0
                || !Double.isFinite(flux) || flux <= 0) return stack;
        double depletion = getDepletion(stack) + flux;
        if (depletion >= rod.kind.lifetime)
            return new ItemStack(rod.kind.product().item());
        stack.getOrCreateTag().putDouble(KEY_NBT_DEPLETION, depletion);
        return stack;
    }

    public static String formatDepletion(double percent) {
        return String.format(java.util.Locale.ROOT, "%.2f", percent);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        if (kind.lifetime > 0) {
            lines.add(Component.translatable("hbm.pile.lifetime", Math.round(kind.lifetime)));
            double depletion = getDepletionPercent(stack);
            lines.add(Component.translatable("hbm.pile.depletion", formatDepletion(depletion)));
        }
        lines.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.YELLOW));
    }

    @Override public boolean isBarVisible(ItemStack stack) { return getDepletionPercent(stack) > 0; }

    @Override public int getBarWidth(ItemStack stack) {
        return Math.round(13 * (1 - (float) getDepletionPercent(stack) / 100));
    }

    @Override public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb((1 - (float) getDepletionPercent(stack) / 100) / 3, 1, 1);
    }
}
