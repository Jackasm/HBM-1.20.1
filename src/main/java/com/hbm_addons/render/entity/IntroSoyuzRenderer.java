package com.hbm_addons.render.entity;

import com.hbm.main.HBMResourceManager;
import com.hbm_addons.intro.IntroSoyuzEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** Порт оригинального RenderSoyuzCapsule: Capsule + Chute из общей модели. */
public final class IntroSoyuzRenderer extends EntityRenderer<IntroSoyuzEntity> {
    public IntroSoyuzRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(@NotNull IntroSoyuzEntity entity, float yaw, float partialTick,
                       @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light) {
        pose.pushPose();
        double time = (entity.level().getGameTime() + partialTick) * 0.05D;
        pose.translate(0.0D, 7.0D, 0.0D);
        pose.mulPose(Axis.ZP.rotationDegrees((float) (Math.sin(time) * 5.0D)));
        pose.mulPose(Axis.XP.rotationDegrees((float) (Math.cos(time) * 5.0D)));
        pose.translate(0.0D, -7.0D, 0.0D);

        var capsule = buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.soyuz_lander_tex));
        HBMResourceManager.soyuz_lander.renderPart(pose, capsule, "Capsule", light, OverlayTexture.NO_OVERLAY);
        var chute = buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.soyuz_chute_tex));
        HBMResourceManager.soyuz_lander.renderPart(pose, chute, "Chute", light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffer, light);
    }

    /** Модель с парашютом значительно выше bounding box самой entity. */
    @Override
    public boolean shouldRender(@NotNull IntroSoyuzEntity entity, @NotNull Frustum frustum,
                                double cameraX, double cameraY, double cameraZ) {
        return true;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull IntroSoyuzEntity entity) {
        return HBMResourceManager.soyuz_lander_tex;
    }
}
