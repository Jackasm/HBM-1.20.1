package com.hbm.render.block;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Recolors the warm glass pixels, leaving the metal cage unchanged. Client render thread only. */
public final class ColoredLampTextures {
    private record Key(DyeColor color, boolean on) {}
    private static final Map<Key, ResourceLocation> CACHE = new HashMap<>();

    private ColoredLampTextures() {}

    public static ResourceLocation get(DyeColor color, boolean on) {
        ResourceLocation base = on ? HBMResourceManager.spotlight_incandescent_tex
                : HBMResourceManager.spotlight_incandescent_off_tex;
        if (color == null) return base;
        return CACHE.computeIfAbsent(new Key(color, on), key -> create(key, base));
    }

    private static ResourceLocation create(Key key, ResourceLocation base) {
        Minecraft client = Minecraft.getInstance();
        try (var input = client.getResourceManager().getResourceOrThrow(base).open();
             var maskInput = client.getResourceManager().getResourceOrThrow(HBMResourceManager.spotlight_incandescent_tex).open();
             NativeImage source = NativeImage.read(input);
             NativeImage mask = NativeImage.read(maskInput)) {
            if (source.getWidth() != mask.getWidth() || source.getHeight() != mask.getHeight()) return base;
            NativeImage result = new NativeImage(source.getWidth(), source.getHeight(), false);
            float[] rgb = key.color().getTextureDiffuseColors();
            for (int y = 0; y < source.getHeight(); y++) {
                for (int x = 0; x < source.getWidth(); x++) {
                    int pixel = source.getPixelRGBA(x, y);
                    int marker = mask.getPixelRGBA(x, y);
                    int r = marker & 255, b = (marker >>> 16) & 255;
                    // Warm glass in the original on texture is the mask for BOTH states.
                    if (r - b >= 20) {
                        int brightness = Math.max(pixel & 255, (pixel >>> 8) & 255);
                        int red = Math.round(brightness * rgb[0]);
                        int green = Math.round(brightness * rgb[1]);
                        int blue = Math.round(brightness * rgb[2]);
                        pixel = (pixel & 0xFF000000) | (blue << 16) | (green << 8) | red;
                    }
                    result.setPixelRGBA(x, y, pixel);
                }
            }
            return client.getTextureManager().register("hbm_colored_lamp", new DynamicTexture(result));
        } catch (IOException e) {
            return base;
        }
    }

    public static void clearCache() {
        var manager = Minecraft.getInstance().getTextureManager();
        for (ResourceLocation location : CACHE.values()) {
            if (location.getPath().startsWith("dynamic/hbm_colored_lamp_")) manager.release(location);
        }
        CACHE.clear();
    }
}
