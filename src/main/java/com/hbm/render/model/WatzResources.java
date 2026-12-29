package com.hbm.render.model;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import net.minecraft.resources.ResourceLocation;

/** Ресурсы сформированного яруса загружаются на клиенте. */
public final class WatzResources {
    private WatzResources() {}
    public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation.ResLocation(RefStrings.MODID, "models/block/watz.obj"));
    public static final ResourceLocation TEXTURE = ResLocation.ResLocation(RefStrings.MODID, "textures/block/watz.png");
}
