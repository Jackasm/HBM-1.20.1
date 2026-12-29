package com.hbm.render.entity.mob;

import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.entity.mob.EntityTaintCrab;
import com.hbm.entity.mob.EntityTeslaCrab;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.util.BeamPronter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import static com.hbm.util.ResLocation.ResLocation;

public final class RenderTeslaCrab<T extends EntityCyberCrab> extends EntityRenderer<T> {
    private static final ResourceLocation TEXTURE = ResLocation("textures/entity/teslacrab.png");
    private static final ResourceLocation TAINT_TEXTURE = ResLocation("textures/entity/taintcrab.png");

    public RenderTeslaCrab(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(T crab, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        boolean tainted = crab instanceof EntityTaintCrab;
        double height = tainted ? 1.25 : 1;
        Iterable<Vec3> targets = tainted
                ? ((EntityTaintCrab) crab).targets.stream().map(p -> new Vec3(p[0], p[1], p[2])).toList()
                : ((EntityTeslaCrab) crab).getArcTargets();
        pose.pushPose();
        pose.translate(0, height, 0);
        Vec3 origin = crab.getPosition(partialTick).add(0, height, 0);
        for (Vec3 target : targets) {
            Vec3 offset = target.subtract(origin);
            BeamPronter.prontBeam(pose, buffer, offset, BeamPronter.EnumWaveType.RANDOM,
                    BeamPronter.EnumBeamType.SOLID, 0x404040, 0x404040,
                    (int) (crab.level().getGameTime() % 1000) + 1,
                    Math.max(1, (int) (offset.length() * 5)), 0.125F, 2, 0.03125F);
        }
        pose.popPose();

        float swing = -Mth.cos(crab.walkAnimation.position(partialTick) * 1.3324F)
                * 0.4F * crab.walkAnimation.speed(partialTick);
        var model = tainted ? HBMResourceManager.taintCrab : HBMResourceManager.teslaCrab;
        ResourceLocation texture = getTextureLocation(crab);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees((tainted ? 90 : 180)
                - Mth.rotLerp(partialTick, crab.yBodyRotO, crab.yBodyRot)));
        model.renderPart(pose, buffer, "Body", texture, light, OverlayTexture.NO_OVERLAY);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotation(swing));
        model.renderPart(pose, buffer, tainted ? "Legs1" : "Front", texture, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        pose.mulPose(Axis.YP.rotation(-swing));
        model.renderPart(pose, buffer, tainted ? "Legs2" : "Back", texture, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(crab, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T crab) {
        return crab instanceof EntityTaintCrab ? TAINT_TEXTURE : TEXTURE;
    }
}
