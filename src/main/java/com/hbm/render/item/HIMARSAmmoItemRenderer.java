package com.hbm.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Original HIMARS rocket OBJ preview in inventory, hands and item frames. */
public class HIMARSAmmoItemRenderer extends BlockEntityWithoutLevelRenderer {
    public HIMARSAmmoItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(.5, .5, .5);
        float scale;
        switch (context) {
            case GUI -> {
                scale = .29F;
                pose.mulPose(Axis.YP.rotationDegrees(40));
                pose.mulPose(Axis.XP.rotationDegrees(25));
            }
            case GROUND -> {
                scale = .19F;
                pose.translate(0, -.22, 0);
            }
            case FIXED -> {
                scale = .22F;
                pose.mulPose(Axis.YP.rotationDegrees(35));
                pose.mulPose(Axis.XP.rotationDegrees(25));
            }
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> {
                scale = .20F;
                pose.mulPose(Axis.YP.rotationDegrees(35));
                pose.mulPose(Axis.XP.rotationDegrees(25));
            }
            default -> {
                scale = .19F;
                pose.mulPose(Axis.YP.rotationDegrees(35));
                pose.mulPose(Axis.XP.rotationDegrees(25));
            }
        }
        pose.scale(scale, scale, scale);
        HIMARSRocketModel.render(stack, pose, buffers, light, overlay);
        pose.popPose();
    }
}
