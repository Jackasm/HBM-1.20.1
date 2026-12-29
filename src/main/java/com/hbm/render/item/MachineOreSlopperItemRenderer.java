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

/** Static original OBJ assembly used for Ore Slopper's item form. */
public class MachineOreSlopperItemRenderer extends BlockEntityWithoutLevelRenderer {
    public MachineOreSlopperItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                             int light, int overlay) {
        pose.pushPose();
        switch (context) {
            case GUI -> {
                pose.translate(0.5D, 0.2D, 0.5D);
                pose.scale(0.13F, 0.13F, 0.13F);
                pose.mulPose(Axis.XP.rotationDegrees(15F));
                pose.mulPose(Axis.YP.rotationDegrees(45F));
            }
            case GROUND -> {
                pose.translate(0.5D, 0.3D, 0.5D);
                pose.scale(0.35F, 0.35F, 0.35F);
            }
            case FIXED -> {
                pose.translate(0.5D, 0.5D, 0.5D);
                pose.scale(0.35F, 0.35F, 0.35F);
            }
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND,
                    THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
                pose.translate(0.5D, 0.5D, 0.5D);
                pose.scale(0.18F, 0.18F, 0.18F);
                pose.mulPose(Axis.YP.rotationDegrees(45F));
            }
            default -> {
                pose.translate(0.5D, 0.5D, 0.5D);
                pose.scale(0.35F, 0.35F, 0.35F);
            }
        }

        for (String part : new String[]{"Base", "Slider", "Hydraulics", "Bucket",
                "BladesLeft", "BladesRight", "Fan"}) {
            HBMResourceManager.ore_slopper.renderPart(pose, buffer, part,
                    HBMResourceManager.ore_slopper_tex, light, overlay);
        }
        pose.popPose();
    }
}
