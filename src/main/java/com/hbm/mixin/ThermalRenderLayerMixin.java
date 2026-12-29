package com.hbm.mixin;

import com.hbm.client.ThermalVision;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderLayer.class)
public abstract class ThermalRenderLayerMixin {
    @Redirect(method = "renderColoredCutoutModel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static VertexConsumer hbm$thermalLayer(MultiBufferSource source, RenderType original,
            EntityModel<?> model, ResourceLocation texture, PoseStack pose, MultiBufferSource buffer,
            int light, LivingEntity entity, float red, float green, float blue) {
        RenderType thermal = ThermalVision.forEntity(entity, texture);
        return source.getBuffer(thermal != null ? thermal : original);
    }
}
