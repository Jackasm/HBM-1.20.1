package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class GunFliegerfaustRenderer extends BaseGunRenderer {
    @Override protected ResourceLocation getWeaponTexture() { return HBMResourceManager.fliegerfaust_tex; }
    @Override protected HFRWavefrontObject getWeaponModel() { return HBMResourceManager.fliegerfaust; }

    private int ammo(ItemStack stack) {
        if (!(stack.getItem() instanceof GunItem gun)) return 0;
        var mag = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack);
        return mag == null ? 0 : Math.max(0, Math.min(9, mag.getAmount(stack, null)));
    }
    private double[] motion(String bus) { return HbmAnimations.getRelevantTransformation(bus, 0); }
    private void part(PoseStack pose, VertexConsumer out, String name, int light, int overlay) {
        getWeaponModel().renderPart(pose, out, name, light, overlay);
    }
    private void drum(PoseStack pose, VertexConsumer out, int count, int light, int overlay) {
        part(pose, out, "Drum", light, overlay);
        for (int i = 1; i <= count; i++) part(pose, out, "Rocket" + i, light, overlay);
    }
    @Override protected void renderFirstPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer,
                                                     int light, int overlay, float partialTick) {
        if (getWeaponModel() == null) return;
        pose.pushPose();
        try {
            for (String bus : new String[]{"EQUIP", "RELOAD"}) {
                double[] angle = motion(bus);
                if (angle != null && angle.length > 0) pose.mulPose(Axis.XP.rotationDegrees((float) angle[0]));
            }
            double[] recoil = motion("RECOIL");
            if (recoil != null && recoil.length >= 3) pose.translate(0, 0, recoil[2]);
            VertexConsumer out = buffer.getBuffer(RenderType.entityCutout(getWeaponTexture()));
            part(pose, out, "Launcher", light, overlay);
            pose.pushPose();
            pose.translate(0, 0, 2);
            double[] offset = motion("DRUM");
            if (offset != null && offset.length >= 3) pose.translate(offset[0], offset[1], offset[2]);
            double[] rotation = motion("DRUMROT");
            if (rotation != null && rotation.length > 0) {
                pose.translate(0, 0, -8.5);
                pose.mulPose(Axis.XP.rotationDegrees((float) rotation[0]));
                pose.translate(0, 0, 8.5);
            }
            double[] fill = motion("ROCKET_FILL");
            int rocketCount = fill != null && fill.length > 0 && fill[0] > 0 ? 9 : ammo(stack);
            drum(pose, out, rocketCount, light, overlay);
            pose.popPose();
            if (stack.getItem() instanceof GunItem gun) {
                pose.pushPose();
                pose.translate(0, 1, 7);
                pose.mulPose(Axis.YP.rotationDegrees(90));
                renderMuzzleFlash(pose, gun.lastShot[0], 5D, partialTick);
                pose.popPose();
            }
        } finally { pose.popPose(); }
    }
    private void standard(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (getWeaponModel() == null) return;
        VertexConsumer out = buffer.getBuffer(RenderType.entityCutout(getWeaponTexture()));
        part(pose, out, "Launcher", light, overlay);
        pose.pushPose();
        pose.translate(0, 0, 2);
        drum(pose, out, ammo(stack), light, overlay);
        pose.popPose();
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
        applyFirstPersonTransforms(pose, -1.5 + 1.5 * aim, -1.3 + .7 * aim, 2.5 - aim, hand, .25F);
    }
    @Override protected void setupGUITransforms(PoseStack pose, ItemStack stack) {
        pose.scale(.07F, .07F, .07F);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        pose.translate(7, 4, 0);
    }
    @Override protected void setupModTableTransforms(PoseStack pose, ItemStack stack) {
        pose.scale(-5F, -5F, -5F);
        pose.mulPose(Axis.YP.rotationDegrees(90));
    }
}
