package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import static com.hbm.util.ResLocation.ResLocation;

public final class RenderCloudFleijaRainbow extends EntityRenderer<EntityCloudFleijaRainbow> {
    private static final ResourceLocation TEXTURE = ResLocation("textures/misc/white.png");

    public RenderCloudFleijaRainbow(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EntityCloudFleijaRainbow cloud, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        if (HBMResourceManager.sphere == null) return;
        var buffer = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        float age = cloud.age + partialTick;
        float alpha = Mth.clamp(1 - age / cloud.getMaxAge(), 0, 1);
        for (int layer = 0; layer < 3; layer++) {
            float scale = age * (0.52F + layer * 0.18F);
            int color = Mth.hsvToRgb((age * 0.035F + layer * 0.25F) % 1F, 0.72F, 1F);
            pose.pushPose();
            pose.scale(scale, scale, scale);
            HBMResourceManager.sphere.renderAllColored(pose, buffer, LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, ((color >> 16) & 255) / 255F,
                    ((color >> 8) & 255) / 255F, (color & 255) / 255F, alpha * 0.55F);
            pose.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(EntityCloudFleijaRainbow cloud) {
        return TEXTURE;
    }
}
