package com.hbm.mixin;

import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Changes only the configured sizes of vanilla copper ore blobs.
 * Their placed features (frequency, heights and biomes) are untouched.
 * The separate vanilla copper ore-vein generator is not affected.
 */
@Mixin(OreFeatures.class)
public abstract class VanillaCopperOreSizeMixin {

    @Redirect(
            method = "bootstrap",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/data/worldgen/features/FeatureUtils;register(Lnet/minecraft/data/worldgen/BootstapContext;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/levelgen/feature/Feature;Lnet/minecraft/world/level/levelgen/feature/configurations/FeatureConfiguration;)V"
            )
    )
    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void hbm$registerCopperWithReducedSize(
            BootstapContext<ConfiguredFeature<?, ?>> context,
            ResourceKey<ConfiguredFeature<?, ?>> key,
            F feature,
            FC configuration
    ) {
        if (configuration instanceof OreConfiguration ore) {
            int size = OreFeatures.ORE_COPPPER_SMALL.equals(key) ? 3
                    : OreFeatures.ORE_COPPER_LARGE.equals(key) ? 5 : -1;
            if (size > 0) {
                @SuppressWarnings("unchecked")
                FC replacement = (FC) new OreConfiguration(
                        ore.targetStates,
                        size,
                        ore.discardChanceOnAirExposure
                );
                configuration = replacement;
            }
        }

        FeatureUtils.register(context, key, feature, configuration);
    }
}
