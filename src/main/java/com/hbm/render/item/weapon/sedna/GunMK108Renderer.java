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

public final class GunMK108Renderer extends BaseGunRenderer {
    @Override protected ResourceLocation getWeaponTexture() { return HBMResourceManager.mk108_tex; }
    @Override protected HFRWavefrontObject getWeaponModel() { return HBMResourceManager.mk108; }

    private int ammo(ItemStack stack) {
        if (!(stack.getItem() instanceof GunItem gun)) return 0;
        var magazine = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack);
        return magazine == null ? 0 : Math.max(0, magazine.getAmount(stack, null));
    }
    private double[] motion(String bus) { return HbmAnimations.getRelevantTransformation(bus, 0); }
    private void part(PoseStack pose, VertexConsumer out, String name, int light, int overlay) {
        getWeaponModel().renderPart(pose, out, name, light, overlay);
    }
    private void movePart(PoseStack pose, VertexConsumer out, String name, String bus, int light, int overlay) {
        pose.pushPose();
        double[] pos = motion(bus);
        if (pos != null && pos.length >= 3) pose.translate(pos[0], pos[1], pos[2]);
        part(pose, out, name, light, overlay);
        pose.popPose();
    }
    private void belt(PoseStack pose, VertexConsumer out, int count, double movement, int light, int overlay) {
        // Model contract: a single link and grenade, centered at the feed entrance.
        for (int i = 0; i < Math.min(7, count); i++) {
            pose.pushPose();
            pose.translate((i - movement) * .55, 0, 0);
            part(pose, out, "Belt", light, overlay);
            part(pose, out, "Grenade", light, overlay);
            pose.popPose();
        }
    }
    @Override protected void renderFirstPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer,
                                                     int light, int overlay, float partialTick) {
        if (getWeaponModel() == null) return;
        pose.pushPose();
        try {
            for (String bus : new String[]{"EQUIP", "LIFT"}) {
                double[] angle = motion(bus);
                if (angle != null && angle.length > 0) pose.mulPose(Axis.XP.rotationDegrees((float) angle[0]));
            }
            double[] recoil = motion("RECOIL");
            if (recoil != null && recoil.length >= 3) pose.translate(0, 0, recoil[2]);
            VertexConsumer out = buffer.getBuffer(RenderType.entityCutout(getWeaponTexture()));
            part(pose, out, "Gun", light, overlay);
            movePart(pose, out, "Barrel", "BARREL", light, overlay);
            movePart(pose, out, "Drum", "DRUM", light, overlay);
            pose.pushPose();
            double[] lid = motion("LID");
            if (lid != null && lid.length > 0) pose.mulPose(Axis.XP.rotationDegrees((float) lid[0]));
            part(pose, out, "Lid", light, overlay);
            pose.popPose();
            double[] cycle = motion("CYCLE");
            double[] feed = motion("BELT");
            int count = ammo(stack);
            double offset = cycle == null || cycle.length == 0 ? 0 : cycle[0];
            if (feed != null && feed.length > 0) count = (int) Math.round(count * Math.max(0, Math.min(1, feed[0])));
            belt(pose, out, count, offset, light, overlay);
            if (stack.getItem() instanceof GunItem gun) {
                pose.pushPose();
                pose.translate(0, 1, 8);
                pose.mulPose(Axis.YP.rotationDegrees(90));
                renderMuzzleFlash(pose, gun.lastShot[0], 8D, partialTick);
                pose.popPose();
            }
        } finally { pose.popPose(); }
    }
    private void standard(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (getWeaponModel() == null) return;
        VertexConsumer out = buffer.getBuffer(RenderType.entityCutout(getWeaponTexture()));
        for (String name : new String[]{"Gun", "Barrel", "Lid", "Drum"}) part(pose, out, name, light, overlay);
        belt(pose, out, ammo(stack), 0, light, overlay);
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
        applyFirstPersonTransforms(pose, -1.6 + 1.6 * aim, -1.5 + .85 * aim, 2.8 - aim, hand, .25F);
    }
    @Override protected void setupGUITransforms(PoseStack pose, ItemStack stack) {
        pose.scale(.065F, .065F, .065F);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(45));
        pose.translate(8, 4, 0);
    }
    @Override protected void setupModTableTransforms(PoseStack pose, ItemStack stack) {
        pose.scale(-5F, -5F, -5F);
        pose.mulPose(Axis.YP.rotationDegrees(90));
    }
}
