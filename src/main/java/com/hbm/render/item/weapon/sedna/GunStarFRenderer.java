package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.mods.WeaponModManager;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;

public final class GunStarFRenderer extends BaseGunRenderer {
    @Override protected ResourceLocation getWeaponTexture() { return HBMResourceManager.star_f_tex; }
    @Override protected HFRWavefrontObject getWeaponModel() { return HBMResourceManager.star_f; }

    private boolean suppressed(ItemStack stack) {
        return WeaponModManager.hasUpgrade(stack, 0, WeaponModManager.SILENCER);
    }

    private void part(PoseStack pose, VertexConsumer out, String name, int light, int overlay) {
        getWeaponModel().renderPart(pose, out, name, light, overlay);
    }

    private void moving(PoseStack pose, VertexConsumer out, String name, String bus, int light, int overlay) {
        pose.pushPose();
        double[] movement = HbmAnimations.getRelevantTransformation(bus, 0);
        if (movement != null && movement.length >= 3) pose.translate(movement[0], movement[1], movement[2]);
        part(pose, out, name, light, overlay);
        pose.popPose();
    }

    @Override protected void renderFirstPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer,
                                                     int light, int overlay, float partialTick) {
        if (getWeaponModel() == null) return;
        pose.pushPose();
        try {
            for (String bus : new String[]{"EQUIP", "TILT"}) {
                double[] angles = HbmAnimations.getRelevantTransformation(bus, 0);
                if (angles != null && angles.length >= 1) pose.mulPose(Axis.XP.rotationDegrees((float) angles[0]));
            }
            double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL", 0);
            if (recoil != null && recoil.length >= 3) pose.translate(0, 0, recoil[2]);
            VertexConsumer out = buffer.getBuffer(RenderType.entityCutout(getWeaponTexture()));
            part(pose, out, "Gun", light, overlay);
            moving(pose, out, "Slide", "SLIDE", light, overlay);
            pose.pushPose();
            double[] mag = HbmAnimations.getRelevantTransformation("MAG", 0);
            if (mag != null && mag.length >= 3) pose.translate(mag[0], mag[1], mag[2]);
            part(pose, out, "Mag", light, overlay);
            moving(pose, out, "Bullet", "BULLET", light, overlay);
            pose.popPose();
            pose.pushPose();
            double[] hammer = HbmAnimations.getRelevantTransformation("HAMMER", 0);
            if (hammer != null && hammer.length >= 1) pose.mulPose(Axis.XP.rotationDegrees((float) hammer[0] * 25F));
            part(pose, out, "Hammer", light, overlay);
            pose.popPose();
            if (suppressed(stack)) silencer(pose, buffer, light, overlay);
            else if (stack.getItem() instanceof GunItem gun) {
                pose.pushPose();
                pose.translate(0, .8, 4);
                pose.mulPose(Axis.YP.rotationDegrees(90));
                renderSmokeNodes(pose, buffer, gun.getConfig(stack, 0).smokeNodes, .3D, light, overlay);
                renderMuzzleFlash(pose, gun.lastShot[0], 4D, partialTick);
                pose.popPose();
            }
        } finally { pose.popPose(); }
    }

    private void silencer(PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (HBMResourceManager.uzi == null) return;
        pose.pushPose();
        try {
            pose.translate(0, 2.375, -.25);
            HBMResourceManager.uzi.renderPart(pose, buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.uzi_tex)), "Silencer", light, overlay);
        } finally { pose.popPose(); }
    }

    private void standard(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (getWeaponModel() == null) return;
        VertexConsumer out = buffer.getBuffer(RenderType.entityCutout(getWeaponTexture()));
        for (String name : new String[]{"Gun", "Slide", "Mag", "Hammer"}) part(pose, out, name, light, overlay);
        if (suppressed(stack)) silencer(pose, buffer, light, overlay);
    }

    @Override protected void renderGUIWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        standard(stack, pose, buffer, light, overlay);
    }
    @Override protected void renderGroundWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        standard(stack, pose, buffer, light, overlay);
    }
    @Override protected void renderThirdPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        standard(stack, pose, buffer, light, overlay);
    }

    @Override protected void setupFirstPersonTransforms(PoseStack pose, ItemStack stack, float partialTick) {
        float aim = getAimingProgress(partialTick);
        float hand = currentHandContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? 1.5F : 0F;
        applyFirstPersonTransforms(pose, -1.35 + 1.4 * aim, -1.15 + .65 * aim, 2.0 - aim, hand, .32F);
    }
    @Override protected void setupGUITransforms(PoseStack pose, ItemStack stack) {
        float scale = suppressed(stack) ? .075F : .11F;
        pose.scale(scale, scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        pose.translate(5, 3, 0);
    }
    @Override protected void setupModTableTransforms(PoseStack pose, ItemStack stack) {
        pose.scale(-6F, -6F, -6F);
        pose.mulPose(Axis.YP.rotationDegrees(90));
    }
}
