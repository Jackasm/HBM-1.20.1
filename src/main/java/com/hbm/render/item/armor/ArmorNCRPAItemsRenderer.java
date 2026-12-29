package com.hbm.render.item.armor;

import com.hbm.items.ModArmorItems;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.ModelRendererObj;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

@OnlyIn(Dist.CLIENT)
public class ArmorNCRPAItemsRenderer extends BlockEntityWithoutLevelRenderer {

    public ModelRendererObj head;
    public ModelRendererObj body;
    public ModelRendererObj eyes;
    public ModelRendererObj leftArm;
    public ModelRendererObj rightArm;
    public ModelRendererObj leftLeg;
    public ModelRendererObj rightLeg;
    public ModelRendererObj leftFoot;
    public ModelRendererObj rightFoot;

    public ArmorNCRPAItemsRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.head = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "Helmet");
        this.body = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "Chest");
        this.eyes = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "Eyes");
        this.leftArm = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "LeftArm");
        this.rightArm = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "RightArm");
        this.leftLeg = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "LeftLeg");
        this.rightLeg = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "RightLeg");
        this.leftFoot = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "LeftBoot");
        this.rightFoot = new ModelRendererObj(HBMResourceManager.armor_ncrpa, "RightBoot");
    }

    @Override
    public void renderByItem(ItemStack stack, @NotNull ItemDisplayContext context, PoseStack poseStack,
                             @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

        poseStack.pushPose();
        float scale = 0.0625F;

        // Поворачиваем модель
        poseStack.mulPose(Axis.XP.rotationDegrees(180));

        Item item = stack.getItem();

        if (item == ModArmorItems.NCRPA_HELMET.get()) {
            poseStack.translate(0.5D, -0.2D, 0.0D);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(
                    ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_helmet.png")));
            this.head.render(poseStack, consumer, packedLight, packedOverlay, scale);
            this.eyes.render(poseStack, consumer, 0xF000F0, packedOverlay, scale);

        } else if (item == ModArmorItems.NCRPA_CHESTPLATE.get()) {
            poseStack.scale(0.8F, 0.8F, 0.8F);
            poseStack.translate(0.6D, -0.9D, 0.0D);

            VertexConsumer consumerArm = buffer.getBuffer(RenderType.entityCutoutNoCull(
                    ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_arm.png")));
            this.leftArm.render(poseStack, consumerArm, packedLight, packedOverlay, scale);
            this.rightArm.render(poseStack, consumerArm, packedLight, packedOverlay, scale);

            VertexConsumer consumerChest = buffer.getBuffer(RenderType.entityCutoutNoCull(
                    ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_chest.png")));
            this.body.render(poseStack, consumerChest, packedLight, packedOverlay, scale);

        } else if (item == ModArmorItems.NCRPA_LEGGINGS.get()) {
            poseStack.translate(0.5D, -1.45D, 0.0D);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(
                    ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_leg.png")));
            this.leftLeg.render(poseStack, consumer, packedLight, packedOverlay, scale);
            this.rightLeg.render(poseStack, consumer, packedLight, packedOverlay, scale);

        } else if (item == ModArmorItems.NCRPA_BOOTS.get()) {
            poseStack.translate(0.5D, -1.8D, 0.0D);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(
                    ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_leg.png")));
            this.leftFoot.render(poseStack, consumer, packedLight, packedOverlay, scale);
            this.rightFoot.render(poseStack, consumer, packedLight, packedOverlay, scale);
        }

        poseStack.popPose();
    }
}