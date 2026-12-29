package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.B92Charge;
import com.hbm.items.weapon.GunB92;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import static com.hbm.util.ResLocation.ResLocation;

public final class GunB92Renderer extends BaseGunRenderer {
    private static final ResourceLocation TEXTURE = ResLocation("textures/item/weapon/b92.png");

    @Override protected ResourceLocation getWeaponTexture() { return TEXTURE; }
    @Override protected HFRWavefrontObject getWeaponModel() {
        return HBMResourceManager.getModel("models/item/weapon/gun_b92.obj");
    }

    @Override
    protected void setupFirstPersonTransforms(PoseStack pose, ItemStack stack, float partialTick) {
        applyFirstPersonTransforms(pose, -1.28, -1.27, 1.65, 0, 0.20F);
    }

    @Override
    protected void setupThirdPersonTransforms(PoseStack pose, ItemStack stack) {
        pose.translate(0.5, 0.44, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.scale(0.082F, 0.082F, 0.082F);
        pose.translate(0, 1.8, 2.6);
    }

    @Override
    protected void setupGUITransforms(PoseStack pose, ItemStack stack) {
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(20));
        pose.mulPose(Axis.YP.rotationDegrees(58));
        pose.scale(0.076F, 0.076F, 0.076F);
    }

    @Override
    protected void setupGroundTransforms(PoseStack pose, ItemStack stack) {
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        pose.scale(0.065F, 0.065F, 0.065F);
    }

    @Override
    protected void renderFirstPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer,
                                           int light, int overlay, float partialTick) {
        var gun = (GunB92) stack.getItem();
        int cycle = GunB92.cycle(stack);
        float rise = cycle == 0 ? 0 : Mth.clamp((cycle + partialTick - 8) / 6, 0, 1)
                * Mth.clamp((30 - cycle - partialTick) / 6, 0, 1);
        pose.mulPose(Axis.ZP.rotationDegrees(16 * rise));
        renderAssembly(stack, pose, buffer, light, overlay, rise);
        pose.translate(0, 0.49, 5.94);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        renderLaserFlash(pose, gun.lastShot[0], 95, 1, 0x7affec);
    }

    @Override
    protected void renderThirdPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer,
                                           int light, int overlay) {
        int cycle = GunB92.cycle(stack);
        float rise = Mth.clamp((cycle - 8) / 6F, 0, 1) * Mth.clamp((30 - cycle) / 6F, 0, 1);
        renderAssembly(stack, pose, buffer, light, overlay, rise);
    }

    @Override
    protected void renderGUIWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        renderAssembly(stack, pose, buffer, light, overlay, 0);
    }

    @Override
    protected void renderGroundWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        renderAssembly(stack, pose, buffer, light, overlay, 0);
    }

    private void renderAssembly(ItemStack stack, PoseStack pose, MultiBufferSource buffer,
                                int light, int overlay, float capacitorTravel) {
        var model = getWeaponModel();
        if (model == null) return;
        var vertices = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        model.renderPart(pose, vertices, "Body", light, overlay);
        pose.pushPose();
        pose.translate(0, 0.58F * capacitorTravel, -0.36F * capacitorTravel);
        model.renderPart(pose, vertices, "Capacitor", light, overlay);
        int charge = B92Charge.get(stack, B92Charge.BLASTER_CAPACITY);
        model.renderPart(pose, vertices, "Glow", charge > 0 ? LightTexture.FULL_BRIGHT : light, overlay);
        pose.popPose();
    }
}
