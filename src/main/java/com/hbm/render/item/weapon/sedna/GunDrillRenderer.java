package com.hbm.render.item.weapon.sedna;

import com.hbm.main.HBMResourceManager;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class GunDrillRenderer extends BaseGunRenderer {
    @Override protected ResourceLocation getWeaponTexture() { return HBMResourceManager.drill_tex; }
    @Override protected HFRWavefrontObject getWeaponModel() { return HBMResourceManager.drill; }

    @Override protected void setupGUITransforms(PoseStack pose, ItemStack stack) {
        // ItemRenderer shifts the custom item origin by half a block.
        pose.translate(0.5D, 0.5D, 0.5D);
        pose.scale(0.075F, 0.075F, 0.075F);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        pose.translate(-0.672335D, -0.75D, -0.375D);
    }

    @Override protected void setupFirstPersonTransforms(PoseStack pose, ItemStack stack, float partialTick) {
        pose.translate(0, 0, 0.875D);
        float aim = getAimingProgress(partialTick);
        double x = -1.0D + 0.2D * aim;
        double y = -1.4D;
        double z = 1.4D - 0.4D * aim;
        float handOffset = currentHandContext == net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? 1.0F : 0F;
        applyFirstPersonTransforms(pose, x, y, z, handOffset, 0.375F);
    }

    @Override protected void setupThirdPersonTransforms(PoseStack pose, ItemStack stack) {
        super.setupThirdPersonTransforms(pose, stack);
        pose.scale(2.25F, 2.25F, 2.25F);
        pose.translate(1, -2, 6);
    }

    @Override protected void setupModTableTransforms(PoseStack pose, ItemStack stack) {
        pose.scale(-8.75F, -8.75F, -8.75F);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        pose.translate(-0.672335D, -0.75D, -0.375D);
    }

    @Override protected void renderFirstPersonWeapon(ItemStack stack, PoseStack pose,
                         MultiBufferSource buffers, int light, int overlay, float partialTick) {
        var model = getWeaponModel();
        if (model == null || getWeaponTexture() == null) return;
        var builder = buffers.getBuffer(RenderType.entityCutout(getWeaponTexture()));
        pose.pushPose();
        HbmAnimations.applyRelevantTransformation(pose, "EQUIP", 0);
        pose.mulPose(Axis.XP.rotationDegrees((float) HbmAnimations.getRelevantTransformation("LIFT", 0)[0]));
        model.renderAllExcept(pose, builder, List.of("Piston1", "Piston2", "Piston3", "DrillBack", "DrillFront"), light, overlay);
        double deploy = HbmAnimations.getRelevantTransformation("DEPLOY", 0)[0];
        float spin = (float) HbmAnimations.getRelevantTransformation("SPIN", 0)[0];
        pose.pushPose();
        pose.translate(0, 0, deploy * 0.25);
        for (String part : List.of("Piston1", "Piston2", "Piston3", "DrillBack"))
            model.renderPart(pose, builder, part, light, overlay);
        pose.mulPose(Axis.ZP.rotationDegrees(spin));
        model.renderPart(pose, builder, "DrillFront", light, overlay);
        pose.popPose();
        pose.popPose();
    }

    private void renderStatic(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var model = getWeaponModel();
        if (model != null && getWeaponTexture() != null)
            model.renderAll(pose, buffers.getBuffer(RenderType.entityCutout(getWeaponTexture())), light, overlay);
    }
    @Override protected void renderThirdPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        renderStatic(pose, buffers, light, overlay);
    }
    @Override protected void renderGUIWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        renderStatic(pose, buffers, light, overlay);
    }
    @Override protected void renderGroundWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        renderStatic(pose, buffers, light, overlay);
    }
}
