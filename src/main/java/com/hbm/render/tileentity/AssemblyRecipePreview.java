package com.hbm.render.tileentity;

import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Shared assembly chamber recipe preview, matching the legacy renderer. */
final class AssemblyRecipePreview {
    private AssemblyRecipePreview() {}
    static void render(BlockEntity machine, GenericRecipe recipe, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (recipe != null && mc.player != null && mc.player.distanceToSqr(
                machine.getBlockPos().getX() + 0.5, machine.getBlockPos().getY() + 1,
                machine.getBlockPos().getZ() + 0.5) < 35 * 35) {
            var stack = recipe.getIcon().copy();
            if (!stack.isEmpty()) {
                stack.setCount(1);
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(90));
                pose.translate(0, 1.0625, 0);
                var renderer = mc.getItemRenderer();
                var model = renderer.getModel(stack, machine.getLevel(), null, 0);
                if (stack.getItem() instanceof net.minecraft.world.item.BlockItem && model.isGui3d()) {
                    pose.translate(0, -0.0625, 0);
                } else if (stack.getItem() instanceof net.minecraft.world.item.BlockItem) {
                    pose.translate(0, -0.125, 0);
                    pose.scale(0.5F, 0.5F, 0.5F);
                } else {
                    pose.mulPose(Axis.XP.rotationDegrees(-90));
                    pose.translate(0, -0.25, 0);
                }
                pose.scale(1.25F, 1.25F, 1.25F);
                renderer.renderStatic(stack, net.minecraft.world.item.ItemDisplayContext.FIXED,
                        light, overlay, pose, buffers, machine.getLevel(), 0);
                pose.popPose();
            }
        }
    }
}
