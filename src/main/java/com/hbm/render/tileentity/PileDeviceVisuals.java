package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.pile.PileDeviceKind;
import com.hbm.main.MainRegistry;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** Общая OBJ-геометрия устройств поленницы для BER и BEWLR. */
@OnlyIn(Dist.CLIENT)
public final class PileDeviceVisuals {
    private PileDeviceVisuals() {}

    private record Assets(HFRWavefrontObject model, ResourceLocation texture) {}
    private static final Map<PileDeviceKind, Optional<Assets>> CACHE = new EnumMap<>(PileDeviceKind.class);

    /** Вызывается при перезагрузке ресурсов; модель загружается лениво на клиенте. */
    public static void clearCache() {
        CACHE.clear();
    }

    private static Optional<Assets> load(PileDeviceKind kind) {
        String name = "pile_" + kind.getSerializedName();
        ResourceLocation obj = ResLocation.ResLocation("models/block/pile/" + name + ".obj");
        ResourceLocation texture = ResLocation.ResLocation("textures/models/pile/" + name + ".png");
        var resources = Minecraft.getInstance().getResourceManager();
        if (resources.getResource(obj).isEmpty() || resources.getResource(texture).isEmpty()) {
            MainRegistry.logger.warn("Отсутствуют ресурсы устройства поленницы: {} / {}", obj, texture);
            return Optional.empty();
        }
        try {
            HFRWavefrontObject model = new HFRWavefrontObject(obj);
            String[] groups = switch (kind) {
                case LOADER -> new String[]{"Loader", "Lever", "Slider", "Rod"};
                case VENT -> new String[]{"Pipe", "Fan"};
                case CONTROL -> new String[]{"Base", "Rod"};
            };
            for (String group : groups) {
                if (!model.groupMap.containsKey(group)) {
                    MainRegistry.logger.warn("В модели {} отсутствует группа {}", obj, group);
                    return Optional.empty();
                }
            }
            return Optional.of(new Assets(model, texture));
        } catch (RuntimeException error) {
            MainRegistry.logger.warn("Не удалось загрузить модель {}", obj, error);
            return Optional.empty();
        }
    }

    public static boolean hasAssets(PileDeviceKind kind) {
        return CACHE.computeIfAbsent(kind, PileDeviceVisuals::load).isPresent();
    }

    public static float rotation(Direction facing) {
        return switch (facing) {
            case NORTH -> 90;
            case SOUTH -> 270;
            case WEST -> 180;
            default -> 0;
        };
    }

    public static void renderFallback(PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                ModBlocks.BLOCK_GRAPHITE.get().defaultBlockState(), pose, buffer, light, overlay);
    }

    public static void renderItem(PileDeviceKind kind, PoseStack pose, MultiBufferSource buffer,
                                  int light, int overlay) {
        Assets assets = CACHE.getOrDefault(kind, Optional.empty()).orElse(null);
        if (assets != null) assets.model().renderAll(pose, buffer, assets.texture(), light, overlay);
    }

    public static void renderWorld(PileDeviceKind kind, PoseStack pose, MultiBufferSource buffer,
                                   int light, int overlay, float progress, boolean rodPresent) {
        Assets assets = CACHE.getOrDefault(kind, Optional.empty()).orElse(null);
        if (assets == null) return;
        HFRWavefrontObject model = assets.model();
        ResourceLocation texture = assets.texture();
        switch (kind) {
            case LOADER -> {
                model.renderPart(pose, buffer, "Loader", texture, light, overlay);
                pose.pushPose();
                // Ось вращения рычага проходит через его крепление.
                pose.translate(-0.1875, 0.5, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(progress * 90));
                pose.translate(0.1875, -0.5, 0);
                model.renderPart(pose, buffer, "Lever", texture, light, overlay);
                pose.popPose();

                pose.pushPose();
                pose.translate(-progress * 0.5, 0, 0);
                model.renderPart(pose, buffer, "Slider", texture, light, overlay);
                if (rodPresent) model.renderPart(pose, buffer, "Rod", texture, light, overlay);
                pose.popPose();
            }
            case VENT -> {
                model.renderPart(pose, buffer, "Pipe", texture, light, overlay);
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(progress));
                model.renderPart(pose, buffer, "Fan", texture, light, overlay);
                pose.popPose();
            }
            case CONTROL -> {
                model.renderPart(pose, buffer, "Base", texture, light, overlay);
                pose.pushPose();
                pose.translate(0, progress * 0.75, 0);
                model.renderPart(pose, buffer, "Rod", texture, light, overlay);
                pose.popPose();
            }
        }
    }
}
