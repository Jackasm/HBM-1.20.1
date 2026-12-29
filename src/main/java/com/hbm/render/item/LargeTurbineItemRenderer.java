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

/** OBJ-представление турбины в инвентаре, руке и рамке. */
public class LargeTurbineItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final HFRWavefrontObject MODEL =
            new HFRWavefrontObject(ResLocation.ResLocation("models/block/turbine.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/turbine.png");

    public LargeTurbineItemRenderer() {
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
                pose.translate(0.5, 0.20, 0.5);
                pose.scale(0.18F, 0.18F, 0.18F);
                pose.mulPose(Axis.XP.rotationDegrees(20));
                pose.mulPose(Axis.YP.rotationDegrees(45));
            }
            case GROUND -> {
                pose.translate(0.5, 0.22, 0.5);
                pose.scale(0.18F, 0.18F, 0.18F);
            }
            case FIXED -> {
                pose.translate(0.5, 0.40, 0.5);
                pose.scale(0.20F, 0.20F, 0.20F);
            }
            default -> {
                pose.translate(0.5, 0.35, 0.5);
                pose.scale(0.20F, 0.20F, 0.20F);
                pose.mulPose(Axis.YP.rotationDegrees(45));
            }
        }

        MODEL.renderPart(pose, buffer, "Body", TEXTURE, light, overlay);
        MODEL.renderPart(pose, buffer, "Glass_Glaass", TEXTURE, light, overlay);
        MODEL.renderPart(pose, buffer, "Blades", TEXTURE, light, overlay);
        pose.popPose();
    }
}
