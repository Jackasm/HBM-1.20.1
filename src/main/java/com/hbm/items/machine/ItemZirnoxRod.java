package com.hbm.items.machine;

import com.hbm.items.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** Per-stack gameplay progress for ZIRNOX cartridges; registry IDs stay unchanged. */
public final class ItemZirnoxRod extends Item {
    private static final String LEGACY_PROGRESS = "depletion";

    private static final String LIFE = "life";

    public enum RodType {
        NATURAL_URANIUM(250_000, 30, false),
        URANIUM(200_000, 50, false),
        TH232(20_000, 0, true),
        THORIUM(200_000, 40, false),
        MOX(165_000, 75, false),
        PLUTONIUM(175_000, 65, false),
        U233(150_000, 100, false),
        U235(165_000, 85, false),
        LES(150_000, 150, false),
        LITHIUM(20_000, 0, true),
        ZFB_MOX(50_000, 35, false);

        public final int maxLife;
        public final int heat;
        public final boolean breeding;

        RodType(int maxLife, int heat, boolean breeding) {
            this.maxLife = maxLife;
            this.heat = heat;
            this.breeding = breeding;
        }
    }

    @Nullable
    public static RodType getRodType(ItemStack stack) {
        if (stack.isEmpty()) return null;
        Item item = stack.getItem();
        if (item == ModItems.ROD_ZIRNOX_NATURAL_URANIUM.get()) return RodType.NATURAL_URANIUM;
        if (item == ModItems.ROD_ZIRNOX_URANIUM.get()) return RodType.URANIUM;
        if (item == ModItems.ROD_ZIRNOX_TH232.get()) return RodType.TH232;
        if (item == ModItems.ROD_ZIRNOX_THORIUM.get()) return RodType.THORIUM;
        if (item == ModItems.ROD_ZIRNOX_MOX.get()) return RodType.MOX;
        if (item == ModItems.ROD_ZIRNOX_PLUTONIUM.get()) return RodType.PLUTONIUM;
        if (item == ModItems.ROD_ZIRNOX_U233.get()) return RodType.U233;
        if (item == ModItems.ROD_ZIRNOX_U235.get()) return RodType.U235;
        if (item == ModItems.ROD_ZIRNOX_LES.get()) return RodType.LES;
        if (item == ModItems.ROD_ZIRNOX_LITHIUM.get()) return RodType.LITHIUM;
        if (item == ModItems.ROD_ZIRNOX_ZFB_MOX.get()) return RodType.ZFB_MOX;
        return null;
    }

    public static boolean isFuel(ItemStack stack) {
        RodType type = getRodType(stack);
        return type != null && !type.breeding;
    }

    public static boolean isBreedingRod(ItemStack stack) {
        RodType type = getRodType(stack);
        return type != null && type.breeding;
    }

    public static int getMaxLife(ItemStack stack) {
        RodType type = getRodType(stack);
        return type == null ? 0 : type.maxLife;
    }

    public static int getLifeTime(ItemStack stack) {
        RodType type = getRodType(stack);
        if (type == null || !stack.hasTag()) return 0;
        var tag = stack.getTag();
        if (tag.contains(LIFE, Tag.TAG_ANY_NUMERIC))
            return Math.max(0, Math.min(type.maxLife, tag.getInt(LIFE)));
        return (int) Math.round(clamp(tag.getDouble(LEGACY_PROGRESS)) * type.maxLife);
    }

    public static void setLifeTime(ItemStack stack, int time) {
        RodType type = getRodType(stack);
        if (type == null) return;
        int value = Math.max(0, Math.min(type.maxLife, time));
        var tag = stack.getOrCreateTag();
        tag.putInt(LIFE, value);
        tag.remove(LEGACY_PROGRESS);
    }

    public static void incrementLifeTime(ItemStack stack) {
        incrementLifeTime(stack, 1);
    }

    public static void incrementLifeTime(ItemStack stack, int amount) {
        RodType type = getRodType(stack);
        if (type == null || amount <= 0) return;
        setLifeTime(stack, (int) Math.min(type.maxLife, (long) getLifeTime(stack) + amount));
    }

    public static boolean isDepleted(ItemStack stack) {
        RodType type = getRodType(stack);
        return type != null && getLifeTime(stack) >= type.maxLife;
    }

    public ItemZirnoxRod(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static double getDepletion(ItemStack stack) {
        RodType type = getRodType(stack);
        return type == null ? 0 : (double) getLifeTime(stack) / type.maxLife;
    }

    public static void setDepletion(ItemStack stack, double progress) {
        RodType type = getRodType(stack);
        if (type != null) setLifeTime(stack, (int) Math.round(clamp(progress) * type.maxLife));
    }

    /** Resolves the matching registered game item when a cartridge's progress is complete. */
    public static ItemStack getCompletedStack(ItemStack stack) {
        if (!isDepleted(stack)) return ItemStack.EMPTY;
        return getGameResult(stack);
    }

    public static ItemStack getGameResult(ItemStack stack) {
        RodType type = getRodType(stack);
        if (type == null) return ItemStack.EMPTY;
        return switch (type) {
            case NATURAL_URANIUM -> new ItemStack(ModItems.ROD_ZIRNOX_NATURAL_URANIUM_FUEL_DEPLETED.get());
            case URANIUM -> new ItemStack(ModItems.ROD_ZIRNOX_URANIUM_FUEL_DEPLETED.get());
            case TH232 -> new ItemStack(ModItems.ROD_ZIRNOX_THORIUM.get());
            case THORIUM -> new ItemStack(ModItems.ROD_ZIRNOX_THORIUM_FUEL_DEPLETED.get());
            case MOX -> new ItemStack(ModItems.ROD_ZIRNOX_MOX_FUEL_DEPLETED.get());
            case PLUTONIUM -> new ItemStack(ModItems.ROD_ZIRNOX_PLUTONIUM_FUEL_DEPLETED.get());
            case U233 -> new ItemStack(ModItems.ROD_ZIRNOX_U233_FUEL_DEPLETED.get());
            case U235 -> new ItemStack(ModItems.ROD_ZIRNOX_U235_FUEL_DEPLETED.get());
            case LES -> new ItemStack(ModItems.ROD_ZIRNOX_LES_FUEL_DEPLETED.get());
            case LITHIUM -> new ItemStack(ModItems.ROD_ZIRNOX_TRITIUM.get());
            case ZFB_MOX -> new ItemStack(ModItems.ROD_ZIRNOX_ZFB_MOX_DEPLETED.get());
        };
    }

    private static double clamp(double value) {
        return Double.isFinite(value) ? Math.max(0, Math.min(1, value)) : 0;
    }

    @Override public boolean isBarVisible(ItemStack stack) {
        return getDepletion(stack) > 0;
    }

    @Override public int getBarWidth(ItemStack stack) {
        return (int) Math.round(13 * (1 - getDepletion(stack)));
    }

    @Override public int getBarColor(ItemStack stack) {
        return net.minecraft.util.Mth.hsvToRgb((float) (1 - getDepletion(stack)) / 3F, 1F, 1F);
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level level,
                                          List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        RodType type = getRodType(stack);
        if (type == null) return;
        tooltip.add(Component.translatable("hbm.pile.depletion",
                String.format(Locale.ROOT, "%.2f", getDepletion(stack) * 100))
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal(getLifeTime(stack) + " / " + type.maxLife).withStyle(ChatFormatting.GRAY));
    }
}
