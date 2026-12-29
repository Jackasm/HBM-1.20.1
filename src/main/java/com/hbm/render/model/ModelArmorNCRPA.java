package com.hbm.render.model;

import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.ModelRendererObj;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

@OnlyIn(Dist.CLIENT)
public class ModelArmorNCRPA extends ModelArmorBase {

    public static final ModelLayerLocation[] NCRPA_LAYERS = new ModelLayerLocation[]{
            new ModelLayerLocation(ResLocation(RefStrings.MODID, "ncrpa_helmet"), "main"),
            new ModelLayerLocation(ResLocation(RefStrings.MODID, "ncrpa_chest"), "main"),
            new ModelLayerLocation(ResLocation(RefStrings.MODID, "ncrpa_legs"), "main"),
            new ModelLayerLocation(ResLocation(RefStrings.MODID, "ncrpa_boots"), "main")
    };

    private ModelRendererObj eyes;

    public ModelArmorNCRPA(ModelPart root, int type) {
        super(type, root);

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
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {

        if (this.entity != null) {
            this.setupAnim(this.entity, 0, 0, 0, 0, 0);
        }
        poseStack.pushPose();
        float scale = 0.0625f;


        if (this.type == 3) {
            VertexConsumer consumer = Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(RenderType.entityCutoutNoCull(ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_helmet.png")));
            this.head.render(poseStack, consumer, packedLight, packedOverlay, scale);
            this.eyes.rotationPointX = this.head.rotationPointX;
            this.eyes.rotationPointY = this.head.rotationPointY;
            this.eyes.rotationPointZ = this.head.rotationPointZ;
            this.eyes.rotateAngleX = this.head.rotateAngleX;
            this.eyes.rotateAngleY = this.head.rotateAngleY;
            this.eyes.rotateAngleZ = this.head.rotateAngleZ;
            this.eyes.render(poseStack, consumer, 0xF000F0, packedOverlay, scale);
        }
        if (this.type == 2) {
            // Руки
            VertexConsumer consumer = Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(RenderType.entityCutoutNoCull(ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_arm.png")));
            this.leftArm.render(poseStack, consumer, packedLight, packedOverlay, scale);
            this.rightArm.render(poseStack, consumer, packedLight, packedOverlay, scale);

            // Тело
            consumer = Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(RenderType.entityCutoutNoCull(ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_chest.png")));
            this.body.render(poseStack, consumer, packedLight, packedOverlay, scale);

        }
        if (this.type == 1) {
            VertexConsumer consumer = Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(RenderType.entityCutoutNoCull(ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_leg.png")));
            this.leftLeg.render(poseStack, consumer, packedLight, packedOverlay, scale);
            this.rightLeg.render(poseStack, consumer, packedLight, packedOverlay, scale);
        }
        if (this.type == 0) {
            VertexConsumer consumer = Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(RenderType.entityCutoutNoCull(ResLocation(RefStrings.MODID, "textures/models/armor/ncrpa_leg.png")));
            this.leftFoot.render(poseStack, consumer, packedLight, packedOverlay, scale);
            this.rightFoot.render(poseStack, consumer, packedLight, packedOverlay, scale);
        }

        poseStack.popPose();
    }
}