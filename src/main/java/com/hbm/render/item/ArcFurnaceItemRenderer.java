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

/** Предмет большой дуговой печи: собранная модель, как в 1.7.10 inventory-рендере. */
public class ArcFurnaceItemRenderer extends BlockEntityWithoutLevelRenderer {

    public ArcFurnaceItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (HBMResourceManager.arc_furnace == null) return;

        var model = HBMResourceManager.arc_furnace;
        var texture = HBMResourceManager.arc_furnace_tex;

        pose.pushPose();
        pose.translate(0.5, 0.2, 0.5);
        pose.scale(0.12F, 0.12F, 0.12F);
        pose.mulPose(Axis.XP.rotationDegrees(15F));
        pose.mulPose(Axis.YP.rotationDegrees(45F));

        model.renderPart(pose, buffer, "Furnace", texture, light, overlay);
        model.renderPart(pose, buffer, "Lid", texture, light, overlay);
        for (int i = 1; i <= 3; i++) {
            model.renderPart(pose, buffer, "Ring" + i, texture, light, overlay);
            model.renderPart(pose, buffer, "Electrode" + i, texture, light, overlay);
            model.renderPart(pose, buffer, "Cable" + i, texture, light, overlay);
        }
        pose.popPose();
    }
}
