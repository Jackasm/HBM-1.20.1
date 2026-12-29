package com.hbm.render.item;

import com.hbm.main.HBMResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** В отличие от BER, предмет рендерится целиком, но без установленных plug. */
public class MachineCyclotronItemRenderer extends BlockEntityWithoutLevelRenderer {
    public MachineCyclotronItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                             int light, int overlay) {
        if (HBMResourceManager.cyclotron == null) return;
        pose.pushPose();
        switch (context) {
            case GUI -> {
                pose.translate(0.5, 0.17, 0.5);
                pose.scale(0.16F, 0.16F, 0.16F);
                pose.mulPose(Axis.XP.rotationDegrees(20));
                pose.mulPose(Axis.YP.rotationDegrees(45));
            }
            case GROUND -> {
                pose.translate(0.5, 0.20, 0.5);
                pose.scale(0.18F, 0.18F, 0.18F);
            }
            case FIXED -> {
                pose.translate(0.5, 0.35, 0.5);
                pose.scale(0.20F, 0.20F, 0.20F);
            }
            default -> {
                pose.translate(0.5, 0.35, 0.5);
                pose.scale(0.19F, 0.19F, 0.19F);
                pose.mulPose(Axis.YP.rotationDegrees(45));
            }
        }
        HBMResourceManager.cyclotron.renderPart(pose, buffer, "Body",
                HBMResourceManager.cyclotron_tex, light, overlay);
        for (int i = 0; i < 4; i++) {
            HBMResourceManager.cyclotron.renderPart(pose, buffer, "B" + (i + 1),
                    HBMResourceManager.cyclotron_plug_tex[i][0], light, overlay);
        }
        pose.popPose();
    }
}
