package com.hbm.render.item.weapon.sedna;

import com.hbm.items.armor.ArmorRPA;
import com.hbm.items.armor.ArmorNCRPA;
import com.hbm.items.armor.IPAWeaponsProvider;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class GunPAMeleeRenderer extends BaseGunRenderer {
    private static final ResourceLocation ARM = ResLocation.ResLocation("textures/models/armor/rpa_arm.png");
    @Override protected ResourceLocation getWeaponTexture() { return ARM; }
    @Override protected HFRWavefrontObject getWeaponModel() { return HBMResourceManager.armor_remnant; }
    private double value(String bus) {
        double[] transform = HbmAnimations.getRelevantTransformation(bus, 0);
        return transform == null || transform.length == 0 ? 0 : transform[0];
    }
    @Override public void renderFirstPerson(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                             MultiBufferSource buffer, int light, int overlay, float partialTick) {
        var player = Minecraft.getInstance().player;
        var provider = IPAWeaponsProvider.equipped(player);
        if (provider == null || provider.melee(player) == null) return;
        pose.pushPose();
        try {
            pose.translate(0, .52, 0);
            setupFirstPersonTransforms(pose, stack, partialTick);
            renderFirstPersonWeapon(stack, pose, buffer, light, overlay, partialTick);
        } finally { pose.popPose(); }
    }
    @Override protected void setupFirstPersonTransforms(PoseStack pose, ItemStack stack, float partialTick) {
        pose.translate(0, -.8, -.7);
        pose.scale(.125F, .125F, .125F);
    }
    @Override protected void renderFirstPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer,
                                                       int light, int overlay, float partialTick) {
        if (IPAWeaponsProvider.equipped(Minecraft.getInstance().player) instanceof ArmorNCRPA) {
            renderNcrpa(pose, buffer, light, overlay);
            return;
        }
        if (getWeaponModel() == null) return;
        var out = buffer.getBuffer(RenderType.entityCutoutNoCull(ARM));
        double equip = value("EQUIP"), slap = value("SLAP"), turn = value("SLAPTURN");
        double left = value("SWINGLEFT"), right = value("SWINGRIGHT");
        double tilt = 60 - 60 * equip;
        pose.pushPose();
        pose.translate(-12 * left + 2 * turn - 5 * slap, 6 * slap, 5 * left + 8 * slap);
        pose.mulPose(Axis.XP.rotationDegrees((float) (tilt - right * 20)));
        pose.translate(3, 0, 0);
        pose.translate(6, 8, 0);
        pose.mulPose(Axis.ZP.rotationDegrees((float) (60 * left + 45 * slap)));
        pose.mulPose(Axis.YP.rotationDegrees((float) (60 + 15 * left + 45 * turn)));
        pose.translate(-6, -8, 0);
        getWeaponModel().renderPart(pose, out, "LeftArm", light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(12 * right - 2 * turn + 5 * slap, 6 * slap, 5 * right + 8 * slap);
        pose.mulPose(Axis.XP.rotationDegrees((float) (tilt - left * 20)));
        pose.translate(-3, 0, 0);
        pose.translate(-6, 8, 0);
        pose.mulPose(Axis.ZP.rotationDegrees((float) (-60 * right - 45 * slap)));
        pose.mulPose(Axis.YP.rotationDegrees((float) (-60 - 15 * right - 45 * turn)));
        pose.translate(6, -8, 0);
        getWeaponModel().renderPart(pose, out, "RightArm", light, overlay);
        pose.popPose();
    }
    private void renderNcrpa(PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        var model = HBMResourceManager.armor_ncrpa;
        if (model == null) return;
        var out = buffer.getBuffer(RenderType.entityCutoutNoCull(ResLocation.ResLocation("textures/models/armor/ncrpa_arm.png")));
        double left = value("SWINGLEFT"), right = value("SWINGRIGHT");
        double turn = value("SWEEPTURN"), cut = value("SWEEPCUT");
        double tilt = 60 - 60 * value("EQUIP");
        for (int side : new int[]{-1, 1}) {
            double swing = side < 0 ? left : right;
            double opposite = side < 0 ? right : left;
            pose.pushPose();
            pose.translate(side * (14 * swing + 4 * turn), 6 * cut, 2 * swing + 8 * cut);
            pose.mulPose(Axis.XP.rotationDegrees((float)(tilt + opposite * 40 - 60 * cut)));
            pose.translate(-side * 3, 0, 0);
            pose.translate(-side * 6, 8, 0);
            pose.mulPose(Axis.ZP.rotationDegrees((float)(-side * 90 * swing)));
            pose.mulPose(Axis.YP.rotationDegrees((float)(-side * (60 + 30 * swing - 90 * turn))));
            pose.translate(side * 6, -8, 0);
            model.renderPart(pose, out, side < 0 ? "LeftArm" : "RightArm", light, overlay);
            pose.popPose();
        }
    }

    @Override protected void setupGUITransforms(PoseStack pose, ItemStack stack) {
        pose.translate(.5, .5, .5);
        pose.scale(.06F, .06F, .06F);
        pose.mulPose(Axis.YP.rotationDegrees(35));
    }
    @Override protected void renderGUIWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (getWeaponModel() != null)
            getWeaponModel().renderPart(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(ARM)), "RightArm", light, overlay);
    }
    @Override protected void renderGroundWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        renderGUIWeapon(stack, pose, buffer, light, overlay);
    }
    @Override protected void renderThirdPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        // The armor renderer already displays the arms in third person.
    }
}
