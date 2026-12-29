package com.hbm.util;

import net.minecraft.resources.ResourceLocation;

/** Централизует конструкторы, которые доступны и при подмене ResourceLocation в OptiFine. */
@SuppressWarnings("removal")
public class ResLocation {
    public static ResourceLocation ResLocation(String path) {
        return ResLocation(RefStrings.MODID, path);
    }

    public static ResourceLocation ResLocation(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    /** Разбирает полный идентификатор. Без двоеточия применяется пространство minecraft. */
    public static ResourceLocation parse(String id) {
        return new ResourceLocation(id);
    }
}
