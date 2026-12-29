package com.hbm.items.special;

import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import com.hbm.items.tool.ItemOreDensityScanner;
import net.minecraft.network.chat.Component;
import com.hbm.datagen.worldgen.feature.noise.PerlinNoise2D;
import java.util.Random;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class ItemBedrockOreBase extends Item {

    private static final PerlinNoise2D[] ores = new PerlinNoise2D[BedrockOreType.values().length];
    private static PerlinNoise2D levelNoise;
    private static final java.util.Map<String, PerlinNoise2D> specialOres = new java.util.HashMap<>();

    public static double getSpecialOreLevel(int x, int z, String key) {
        if (levelNoise == null) levelNoise = new PerlinNoise2D(new Random(2114043), 4);
        PerlinNoise2D ore = specialOres.computeIfAbsent(key, name -> new PerlinNoise2D(new Random(2082127L + 6 + switch (name) {
            case "glowstone" -> 0;
            case "phosphorus" -> 1;
            case "quartz" -> 2;
            default -> 3;
        }), 4));
        x = ((x >> 4) << 4) + 8;
        z = ((z >> 4) << 4) + 8;
        return Math.min(Math.max(Math.abs(levelNoise.sample(x * 0.01D, z * 0.01D) * ore.sample(x * 0.01D, z * 0.01D)) * 0.05D, 0), 2);
    }

    public ItemBedrockOreBase(Properties properties) {
        super(properties);
    }

    public static double getOreAmount(ItemStack stack, BedrockOreType type) {
        if (!stack.hasTag()) return 0;
        return Objects.requireNonNull(stack.getTag()).getDouble(type.suffix);
    }

    public static void setOreAmount(ItemStack stack, int x, int z) {
        if (!stack.hasTag()) {
            stack.setTag(new net.minecraft.nbt.CompoundTag());
        }
        var data = stack.getTag();

        for (BedrockOreType type : BedrockOreType.values()) {
            Objects.requireNonNull(data).putDouble(type.suffix, getOreLevel(x, z, type));
        }
    }

    /** Увеличивает состав добытой бедроковой руды по бонусу буровой головки. */
    public static void applyFortune(ItemStack stack, int fortune) {
        if (fortune <= 0) return;
        var tag = stack.getOrCreateTag();
        double multiplier = 1D + fortune * 0.1D;
        for (String key : tag.getAllKeys()) {
            if (tag.contains(key, net.minecraft.nbt.Tag.TAG_DOUBLE)) {
                tag.putDouble(key, tag.getDouble(key) * multiplier);
            }
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        for (String key : stack.hasTag() ? stack.getTag().getAllKeys() : java.util.Collections.<String>emptySet()) {
            if (!stack.getTag().contains(key, net.minecraft.nbt.Tag.TAG_DOUBLE)) continue;
            double amount = stack.getTag().getDouble(key);
            String typeName = Component.translatable("item.hbm.bedrock_ore.type." + key + ".name").getString();
            String densityKey = ItemOreDensityScanner.translateDensity(amount);
            int densityColor = ItemOreDensityScanner.getColor(amount);
            String densityText = Component.translatable(densityKey).getString();

            tooltip.add(Component.literal(typeName + ": " + ((int) (amount * 100)) / 100D + " (")
                    .append(Component.literal(densityText).withStyle(style -> style.withColor(densityColor)))
                    .append(Component.literal(")")));
        }
    }

    public static double getOreLevel(int x, int z, BedrockOreType type) {
        if (levelNoise == null) {
            levelNoise = new PerlinNoise2D(new Random(2114043), 4);
        }
        if (ores[type.ordinal()] == null) {
            ores[type.ordinal()] = new PerlinNoise2D(new Random(2082127 + type.ordinal()), 4);
        }

        // В оригинале плотность определяется для центра чанка 16×16.
        x = (x >> 4 << 4) + 8;
        z = (z >> 4 << 4) + 8;
        double scale = 0.01D;

        double noise1 = levelNoise.sample(x * scale, z * scale);
        double noise2 = ores[type.ordinal()].sample(x * scale, z * scale);

        return Math.min(Math.max(Math.abs(noise1 * noise2) * 0.05, 0), 2);
    }
}