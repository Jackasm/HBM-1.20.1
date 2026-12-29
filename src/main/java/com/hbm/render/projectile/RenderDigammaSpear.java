package com.hbm.render.projectile;

import com.hbm.entity.effect.EntityDigammaSpear;
import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class RenderDigammaSpear extends EntityRenderer<EntityDigammaSpear> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/models/weapons/lance.png");

    public RenderDigammaSpear(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EntityDigammaSpear entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight) {
        pose.pushPose();
        pose.translate(0, 15, 0);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        pose.scale(2, 2, 2);
        HBMResourceManager.digammaSpear.renderPart(pose, buffer, "Spear", TEXTURE, 0xF000F0, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityDigammaSpear entity) {
        return TEXTURE;
    }
}