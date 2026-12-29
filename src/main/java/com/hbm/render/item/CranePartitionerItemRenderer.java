package com.hbm.render.item;

import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class CranePartitionerItemRenderer extends BlockEntityWithoutLevelRenderer {
    
    public CranePartitionerItemRenderer() {super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());}

    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/crane_buffer.obj"));
    
    private static void part(PoseStack pose, MultiBufferSource buffer, String group,
                             String texture, int light, int overlay) {
        MODEL.renderPart(pose, buffer, group,
                ResLocation.ResLocation("textures/block/" + texture + ".png"), light, overlay);
    }
    
    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {
        
        pose.pushPose();

        switch (context) {
            case GUI -> {
                pose.translate(0.5, 0.3, 0.5);
                pose.scale(0.6f, 0.6f, 0.6f);
                pose.mulPose(Axis.XP.rotationDegrees(15));
                pose.mulPose(Axis.YP.rotationDegrees(-135));
            }
            case GROUND -> {
                pose.translate(0.5, 0.25, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
            }
            case FIXED -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.4f, 0.4f, 0.4f);
            }
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.35f, 0.35f, 0.35f);
                pose.mulPose(Axis.YP.rotationDegrees(180));
            }
            default -> {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.5f, 0.5f, 0.5f);
            }
        }

        part(pose, buffer, "Side", "crane_partitioner_side", light, overlay);
        part(pose, buffer, "Back", "crane_partitioner_back", light, overlay);
        part(pose, buffer, "Top_Top.001", "crane_top", light, overlay);
        part(pose, buffer, "Inner", "crane_splitter_inner", light, overlay);
        part(pose, buffer, "InnerSide", "crane_splitter_inner_side", light, overlay);
        part(pose, buffer, "Belt", "crane_splitter_belt", light, overlay);
        pose.popPose();
    }
}
