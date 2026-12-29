package com.hbm.render.projectile;

import com.hbm.entity.missile.EntityRocketLambda;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderRocketLambda extends EntityRenderer<EntityRocketLambda> {
    private static final ResourceLocation TEXTURE = ResLocation("textures/models/lambda_rocket.png");
    private final HFRWavefrontObject model;

    public RenderRocketLambda(EntityRendererProvider.Context context) {
        super(context);
        model = HBMResourceManager.getModel("models/lambda_rocket.obj");
    }

    @Override
    public void render(EntityRocketLambda rocket, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        model.renderAll(pose, buffer.getBuffer(RenderType.entityCutout(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        super.render(rocket, yaw, partialTick, pose, buffer, light);
    }

    @Override public ResourceLocation getTextureLocation(EntityRocketLambda rocket) { return TEXTURE; }
}
