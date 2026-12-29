package com.hbm.render.item;

import com.hbm.blocks.machine.pile.PileDeviceKind;
import com.hbm.render.tileentity.PileDeviceVisuals;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PileDeviceItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final PileDeviceKind kind;

    public PileDeviceItemRenderer(PileDeviceKind kind) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.kind = kind;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context,
                             PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        if (!PileDeviceVisuals.hasAssets(kind)) {
            PileDeviceVisuals.renderFallback(pose, buffer, light, overlay);
        } else {
            switch (context) {
                case GUI -> {
                    pose.translate(0.5, 0.24, 0.5);
                    pose.scale(0.75F, 0.75F, 0.75F);
                    pose.mulPose(Axis.XP.rotationDegrees(25));
                    pose.mulPose(Axis.YP.rotationDegrees(-135));
                }
                case GROUND -> {
                    pose.translate(0.5, 0.15, 0.5);
                    pose.scale(0.45F, 0.45F, 0.45F);
                }
                case FIXED -> {
                    pose.translate(0.5, 0.25, 0.5);
                    pose.scale(0.65F, 0.65F, 0.65F);
                }
                default -> {
                    pose.translate(0.5, 0.25, 0.5);
                    pose.scale(0.6F, 0.6F, 0.6F);
                    pose.mulPose(Axis.YP.rotationDegrees(45));
                }
            }
            PileDeviceVisuals.renderItem(kind, pose, buffer, light, overlay);
        }
        pose.popPose();
    }
}
