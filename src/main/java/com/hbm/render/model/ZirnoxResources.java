package com.hbm.render.model;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import net.minecraft.resources.ResourceLocation;

/** Client-only resources for the intact ZIRNOX casing. */
public final class ZirnoxResources {
    private ZirnoxResources() {}
    public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/reactor_zirnox.obj"));
    public static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/reactor_zirnox.png");
}
