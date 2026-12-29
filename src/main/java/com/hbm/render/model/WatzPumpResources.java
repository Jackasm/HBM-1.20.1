package com.hbm.render.model;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import net.minecraft.resources.ResourceLocation;

/** Загружается только из клиентских рендереров. */
public final class WatzPumpResources {
    public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation.ResLocation(RefStrings.MODID, "models/block/watz_pump.obj"));
    public static final ResourceLocation TEXTURE = ResLocation.ResLocation(RefStrings.MODID, "textures/block/watz_pump.png");
}
