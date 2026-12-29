package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityTurretOrdnance;
import com.hbm.items.weapon.ItemAmmoHIMARS;
import com.hbm.render.item.HIMARSRocketModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/** OBJ HIMARS rockets; existing sprite renderer for artillery shells. */
public class RenderTurretOrdnance extends ThrownItemRenderer<EntityTurretOrdnance> {
    public RenderTurretOrdnance(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EntityTurretOrdnance entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        if (!(entity.getItem().getItem() instanceof ItemAmmoHIMARS)) {
            super.render(entity, entityYaw, partialTick, pose, buffers, light);
            return;
        }
        pose.pushPose();
        // Original RenderArtilleryRocket: yaw -90 about Y, pitch -90 about Z, Y90, X90.
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()) - 90F));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) - 90F));
        pose.mulPose(Axis.YP.rotationDegrees(90F));
        pose.mulPose(Axis.XP.rotationDegrees(90F));
        HIMARSRocketModel.render(entity.getItem(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
