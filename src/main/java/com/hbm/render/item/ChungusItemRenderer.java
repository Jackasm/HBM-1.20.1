package com.hbm.render.item;

import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Inventory/hand renderer for the original Leviathan OBJ. */
public class ChungusItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final HFRWavefrontObject MODEL =
            new HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/machine_chungus.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/machines/machine_chungus.png");

    public ChungusItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        switch (context) {
            case GUI -> {
                pose.translate(0.7, 0.25, 0.5);
                pose.scale(0.08F, 0.08F, 0.08F);
                pose.mulPose(Axis.XP.rotationDegrees(20));
                pose.mulPose(Axis.YP.rotationDegrees(45));
            }
            case GROUND -> {
                pose.translate(0.5, 0.2, 0.5);
                pose.scale(0.09F, 0.09F, 0.09F);
            }
            case FIXED -> {
                pose.translate(0.5, 0.4, 0.5);
                pose.scale(0.10F, 0.10F, 0.10F);
            }
            default -> {
                pose.translate(0.5, 0.35, 0.5);
                pose.scale(0.10F, 0.10F, 0.10F);
                pose.mulPose(Axis.YP.rotationDegrees(45));
            }
        }
        pose.translate(0, 0, -3);
        MODEL.renderPart(pose, buffer, "Body", TEXTURE, light, overlay);
        MODEL.renderPart(pose, buffer, "Lever", TEXTURE, light, overlay);
        MODEL.renderPart(pose, buffer, "Blades", TEXTURE, light, overlay);
        pose.popPose();
    }
}
