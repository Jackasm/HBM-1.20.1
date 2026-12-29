package com.hbm.mixin;

import com.hbm.client.ThermalVision;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class ThermalEntityRendererMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void hbm$thermalBody(LivingEntity entity, boolean bodyVisible, boolean translucent,
                                boolean glowing, CallbackInfoReturnable<RenderType> result) {
        if (!bodyVisible || translucent) return;
        EntityRenderer<LivingEntity> renderer = (EntityRenderer<LivingEntity>) (Object) this;
        ResourceLocation texture = renderer.getTextureLocation(entity);
        RenderType type = ThermalVision.forEntity(entity, texture);
        if (type != null) result.setReturnValue(type);
    }
}
