package com.hbm.render.item;

import com.hbm.items.machine.OilMachineBlockItem;
import com.hbm.main.HBMResourceManager;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

/**
 * Inventory/hand/ground renderer of the actual oil-industry OBJ models.
 *
 * In-world BlockEntityRenderers cannot render a BlockItem stack: they
 * require a placed block entity. Instead, the item JSON uses builtin/entity
 * and OilMachineBlockItem supplies this shared BEWLR.
 */
@OnlyIn(Dist.CLIENT)
public class OilMachineItemRenderer extends BlockEntityWithoutLevelRenderer {

    public OilMachineItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {
        if (!(stack.getItem() instanceof OilMachineBlockItem item)) return;

        OilMachineBlockItem.Type type = item.machineType();
        HFRWavefrontObject model;
        ResourceLocation texture;
        switch (type) {
            case OIL_WELL -> {
                model = HBMResourceManager.derrick;
                texture = HBMResourceManager.derrick_tex;
            }
            case PUMPJACK -> {
                model = HBMResourceManager.pumpjack;
                texture = HBMResourceManager.pumpjack_tex;
            }
            case REFINERY -> {
                model = HBMResourceManager.refinery;
                texture = HBMResourceManager.refinery_tex;
            }
            case HEPHAESTUS -> {
                model = HBMResourceManager.hephaestus;
                texture = HBMResourceManager.hephaestus_tex;
            }
            case CATALYTIC_CRACKER -> {
                model = HBMResourceManager.cracker;
                texture = HBMResourceManager.cracker_tex;
            }
            case VACUUM_DISTILL -> {
                model = HBMResourceManager.vacuum_distill;
                texture = HBMResourceManager.vacuum_distill_tex;
            }
            case HYDROTREATER -> {
                model = HBMResourceManager.hydrotreater;
                texture = HBMResourceManager.hydrotreater_tex;
            }
            case CATALYTIC_REFORMER -> {
                model = HBMResourceManager.catalytic_reformer;
                texture = HBMResourceManager.catalytic_reformer_tex;
            }
            case COMPRESSOR -> {
                model = HBMResourceManager.compressor;
                texture = HBMResourceManager.compressor_tex;
            }
            default -> {
                return;
            }
        }
        if (model == null || texture == null) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);

        // Scale to the largest OBJ dimension. The tall cracker/derrick
        // and the long pumpjack now share a consistent item-slot footprint.
        float extent = switch (context) {
            case GUI -> 0.95F;
            case GROUND -> 0.55F;
            case FIXED -> 0.85F;
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> 1.05F;
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> 0.85F;
            default -> 0.8F;
        };
        switch (context) {
            case GUI -> {
                poseStack.mulPose(Axis.XP.rotationDegrees(17));
                poseStack.mulPose(Axis.YP.rotationDegrees(40));
            }
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, FIXED,
                    THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND ->
                    poseStack.mulPose(Axis.YP.rotationDegrees(45));
            default -> {
            }
        }

        float scale = extent / type.largestSpan;
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-type.centerX, -type.centerY, -type.centerZ);

        if (type == OilMachineBlockItem.Type.HEPHAESTUS) {
            // Как RenderHephaestus в инвентаре: Main + три ротора + Core
            // из булыжника, а не одна текстура на весь OBJ.
            com.mojang.blaze3d.vertex.VertexConsumer machine = buffer.getBuffer(
                    net.minecraft.client.renderer.RenderType.entityCutoutNoCull(texture));
            model.renderPart(poseStack, machine, "Main", packedLight, packedOverlay);
            poseStack.pushPose();
            for (int i = 0; i < 3; i++) {
                model.renderPart(poseStack, machine, "Rotor", packedLight, packedOverlay);
                poseStack.mulPose(Axis.YP.rotationDegrees(120));
            }
            poseStack.popPose();
            com.mojang.blaze3d.vertex.VertexConsumer core = buffer.getBuffer(
                    net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
                            ResLocation.ResLocation("minecraft", "textures/block/cobblestone.png")));
            model.renderPart(poseStack, core, "Core", packedLight, packedOverlay);
            poseStack.popPose();
            return;
        }

        if (type == OilMachineBlockItem.Type.COMPRESSOR) {
            var vertex = buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(texture));
            model.renderPart(poseStack, vertex, "Compressor", packedLight, packedOverlay);
            double lift = (System.currentTimeMillis() * 0.005) % 9;
            if (lift > 3) lift = 3 - (lift - 3) / 2;
            poseStack.pushPose();
            poseStack.translate(0, -lift, 0);
            model.renderPart(poseStack, vertex, "Pump", packedLight, packedOverlay);
            poseStack.popPose();
            poseStack.pushPose();
            poseStack.translate(0, 1.5, 0);
            poseStack.mulPose(Axis.XP.rotationDegrees((float)((System.currentTimeMillis() * 0.25) % 360)));
            poseStack.translate(0, -1.5, 0);
            model.renderPart(poseStack, vertex, "Fan", packedLight, packedOverlay);
            poseStack.popPose();
            poseStack.popPose();
            return;
        }

        // The installed machines use these exact loaded OBJ assets/textures.
        // No temporary BlockEntity or world is created for inventory display.
        model.renderAll(poseStack, buffer, texture, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
