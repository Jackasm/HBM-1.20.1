package com.hbm.render.item;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class PyroOvenItemRenderer extends BlockEntityWithoutLevelRenderer {

    public PyroOvenItemRenderer() {super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());}

    private static final HFRWavefrontObject MODEL =
            new HFRWavefrontObject(ResLocation(RefStrings.MODID, "models/machines/pyrooven.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/models/machines/pyrooven.png");

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {

        pose.pushPose();
        pose.translate(0.5, 0.2, 0.5);
        pose.scale(0.1F, 0.1F, 0.1F);
        pose.mulPose(Axis.XP.rotationDegrees(15F));
        pose.mulPose(Axis.YP.rotationDegrees(45F));
        MODEL.renderAll(pose, buffer, TEXTURE, light, overlay);
        pose.popPose();
    }
}
