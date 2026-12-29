package com.hbm.render.model;

import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hbm.util.ResLocation.ResLocation;

@OnlyIn(Dist.CLIENT)
public class ModelArmorWings extends ModelArmorBase {

    private static final float PIXEL = 1F / 16F;
    private static final HFRWavefrontObject WINGS = new HFRWavefrontObject(
            ResLocation("models/armor/murk.obj"));

    private final boolean limp;

    public ModelArmorWings(boolean limp) {
        super(limp ? 1 : 0, createLayer().bakeRoot());
        this.limp = limp;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer consumer,
                               int light, int overlay, float red, float green, float blue, float alpha) {
        if (entity == null) {
            return;
        }
        setupAnim(entity, 0, 0, 0, 0, 0);
        float angle;
        float tipAngle;
        if (limp) {
            if (entity.onGround()) {
                angle = 30;
                tipAngle = -30;
            } else if (entity.getDeltaMovement().y < -0.1) {
                angle = 0;
                tipAngle = 10;
            } else {
                angle = 30;
                tipAngle = 20;
            }
        } else if (entity.onGround()) {
            angle = 20;
            tipAngle = 160;
        } else {
            double phase = entity.tickCount * 0.2;
            angle = (float) Math.sin(phase) * 20;
            tipAngle = (float) Math.sin(phase - Math.PI / 2) * 50 + 30;
        }

        pose.pushPose();
        pose.translate((body.offsetX + body.rotationPointX) * PIXEL,
                (body.offsetY + body.rotationPointY - 2) * PIXEL,
                (body.offsetZ + body.rotationPointZ) * PIXEL);
        pose.mulPose(Axis.ZP.rotation(body.rotateAngleZ));
        pose.mulPose(Axis.YP.rotation(body.rotateAngleY));
        pose.mulPose(Axis.XP.rotation(body.rotateAngleX));
        pose.scale(PIXEL, PIXEL, PIXEL);
        renderWing(pose, consumer, 1, "LeftBase", "LeftTip", angle, tipAngle, light, overlay);
        renderWing(pose, consumer, -1, "RightBase", "RightTip", angle, tipAngle, light, overlay);
        pose.popPose();
    }

    private void renderWing(PoseStack pose, VertexConsumer consumer, int sign, String base, String tip,
                            float angle, float tipAngle, int light, int overlay) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-10 * sign));
        pose.translate(sign, 5, 3);
        pose.mulPose(Axis.YP.rotationDegrees(angle * 0.5F * sign));
        pose.mulPose(Axis.ZP.rotationDegrees((angle + 5) * sign));
        pose.mulPose(Axis.XP.rotationDegrees(45));
        pose.mulPose(Axis.ZP.rotationDegrees(angle * sign));
        pose.translate(-sign, -5, -3);
        WINGS.renderPart(pose, consumer, base, light, overlay);

        pose.translate(16 * sign, 5, 2);
        pose.mulPose(Axis.YP.rotationDegrees(tipAngle * sign));
        pose.mulPose(Axis.ZP.rotationDegrees((tipAngle * 0.25F + 5) * sign));
        pose.translate(-16 * sign, -5, -2);
        WINGS.renderPart(pose, consumer, tip, light, overlay);
        pose.popPose();
    }
}
