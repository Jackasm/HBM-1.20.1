package com.hbm.render.item;

import com.hbm.items.weapon.ItemAmmoHIMARS;
import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

/** Original HIMARS OBJ parts, shared by item and projectile renderers. */
public final class HIMARSRocketModel {
    private HIMARSRocketModel() {}
    public static void render(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof ItemAmmoHIMARS ammo)) return;
        HBMResourceManager.turret_himars.renderPart(pose, buffers,
                ammo.isSingle() ? "RocketSingle" : "RocketStandard",
                ammo.getRocketTexture(), light, overlay);
    }
}
