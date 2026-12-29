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

/** Отдельный OBJ-рендер предмета экскаватора, как у остальных крупных машин. */
public class ExcavatorItemRenderer extends BlockEntityWithoutLevelRenderer {
    public ExcavatorItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (HBMResourceManager.excavator == null) return;
        pose.pushPose();
        pose.translate(0.5, 0.2, 0.5);
        pose.scale(0.1f, 0.1f, 0.1f);
        pose.mulPose(Axis.XP.rotationDegrees(15F));
        pose.mulPose(Axis.YP.rotationDegrees(45F));
        HBMResourceManager.excavator.renderAll(pose, buffer, HBMResourceManager.excavator_tex, light, overlay);
        pose.popPose();
    }
}
