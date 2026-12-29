package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityCloudSolinium;
import com.hbm.main.HBMResourceManager;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderCloudSolinium extends EntityRenderer<EntityCloudSolinium> {

    private static final ResourceLocation CORE = ResLocation(RefStrings.MODID, "textures/entity/blast_solinium.png");
    private static final ResourceLocation HALO = ResLocation(RefStrings.MODID, "textures/entity/blast_solinium_halo.png");

    public RenderCloudSolinium(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EntityCloudSolinium cloud, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float radius = Math.max(0.01F, cloud.age + partialTick);
        poseStack.pushPose();
        poseStack.scale(radius, radius, radius);
        HBMResourceManager.sphere.renderAll(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(CORE)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        var halo = buffer.getBuffer(RenderType.entityTranslucentCull(HALO));
        for (int layer = 0; layer < 3; layer++) {
            poseStack.scale(1.025F, 1.025F, 1.025F);
            HBMResourceManager.sphere.renderAll(poseStack, halo, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EntityCloudSolinium cloud) {
        return CORE;
    }

    @Override
    public boolean shouldRender(EntityCloudSolinium cloud, Frustum frustum, double x, double y, double z) {
        return true;
    }
}
