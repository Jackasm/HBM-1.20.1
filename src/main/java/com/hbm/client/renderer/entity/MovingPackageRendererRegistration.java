package com.hbm.client.renderer.entity;

import com.hbm.entity.ModEntities;
import com.hbm.util.RefStrings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only renderer registration for transported multi-stack packages. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MovingPackageRendererRegistration {
    private MovingPackageRendererRegistration() {}

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MOVING_PACKAGE.get(), RenderMovingPackage::new);
    }
}
