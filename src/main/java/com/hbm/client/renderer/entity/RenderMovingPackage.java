package com.hbm.client.renderer.entity;

import com.hbm.entity.item.EntityMovingPackage;
import com.hbm.blocks.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Original HBM package appearance: rendered crate block item on the conveyor. */
public class RenderMovingPackage extends EntityRenderer<EntityMovingPackage> {
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/storage/crate.png");

    public RenderMovingPackage(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(EntityMovingPackage entity, float yaw, float partialTick,
            PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, -0.0125, 0);
        pose.scale(2.0F, 2.0F, 2.0F);
        Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(ModBlocks.CRATE.get()),
                ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, entity.level(), entity.getId());
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override public ResourceLocation getTextureLocation(EntityMovingPackage entity) { return TEXTURE; }
}
