package com.hbm.render.item;

import com.hbm.items.block.EnergyNetworkItem.Shape;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class EnergyNetworkItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final HFRWavefrontObject model;
    private final Shape shape;
    private final ResourceLocation texture;
    private final float scale;

    public EnergyNetworkItemRenderer(Shape shape) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.shape = shape;
        model = new HFRWavefrontObject(ResLocation.ResLocation(RefStrings.MODID, (shape == Shape.SOCKET ? "models/item/" : "models/block/") + shape.asset + ".obj"));
        texture = ResLocation.ResLocation(RefStrings.MODID, "textures/block/" + shape.asset + ".png");
        scale = shape.scale;
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, PoseStack pose, @NotNull MultiBufferSource buffers, int light, int overlay) {
        if (shape == Shape.PYLON || shape == Shape.MEDIUM_PYLON) {
            var pylon = (com.hbm.blocks.network.PowerPylon) net.minecraft.world.level.block.Block.byItem(stack.getItem());
            pose.pushPose();
            pose.translate(0.5, 0.5, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(60));
            pose.scale(scale, scale, scale);
            pose.translate(0, pylon.medium() ? -3.75 : -2.75, pylon.medium() ? -1 : 0);
            com.hbm.render.tileentity.RenderPowerPylon.draw(pylon, model, pose, buffers, light, overlay);
            pose.popPose();
            return;
        }
        pose.pushPose();
        pose.translate(0.5, context == ItemDisplayContext.GUI ? 0.12 : 0.1, 0.5);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(22.5F));
            pose.mulPose(Axis.YP.rotationDegrees(35));
        }
        pose.scale(scale, scale, scale);
        if (shape == Shape.CONVEYOR_PRESS) {
            com.hbm.render.tileentity.RenderConveyorPress.draw(pose, buffers, light, overlay, 0, 0);
        } else if (shape == Shape.DRAIN) {
            pose.translate(0.8, 0.1, 0);
            pose.scale(0.8f, 0.8f, 0.8f);
            model.renderAll(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay);
        } else if (shape == Shape.REFUELER) {
            pose.translate(0.375, 0, 0);
            model.renderPart(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), "Fueler", light, overlay);
        } else if (shape == Shape.SOCKET) model.renderPart(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), "Socket", light, overlay);
        else model.renderAll(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay);
        pose.popPose();
    }
}
