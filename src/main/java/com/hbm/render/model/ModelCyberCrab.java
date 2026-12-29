// Геометрия взята из ModelCrab мода HBM 1.7.10.
// Исходная модель создана в Minecraft-SMP Modelling Toolbox, Copyright (C) 2017 Minecraft-SMP.de.
package com.hbm.render.model;

import com.hbm.entity.mob.EntityCyberCrab;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import static com.hbm.util.ResLocation.ResLocation;

public final class ModelCyberCrab extends EntityModel<EntityCyberCrab> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(ResLocation("cyber_crab"), "main");

    private static final int[] SEGMENTS = {5, 6, 7, 8};
    private static final int[] FEET = {10, 9, 11, 12};
    private static final float[] SWING_SIGN = {1, -1, -1, 1};

    private final ModelPart geometry;

    public ModelCyberCrab(ModelPart root) {
        this.geometry = root.getChild("geometry");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition geometry = mesh.getRoot().addOrReplaceChild("geometry", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0, 24, 0, 0, -Mth.HALF_PI, 0));
        geometry.addOrReplaceChild("part_0", CubeListBuilder.create().texOffs(1, 1).mirror().addBox(0F, 0F, 0F, 4, 1, 4),
                PartPose.offsetAndRotation(-2F, -3F, -2F, 0F, 0F, 0F));
        geometry.addOrReplaceChild("part_1", CubeListBuilder.create().texOffs(17, 1).mirror().addBox(0F, 0F, 0F, 4, 1, 6),
                PartPose.offsetAndRotation(-2F, -4F, -3F, 0F, 0F, 0F));
        geometry.addOrReplaceChild("part_2", CubeListBuilder.create().texOffs(33, 1).mirror().addBox(0F, 0F, 0F, 3, 1, 3),
                PartPose.offsetAndRotation(-1.5F, -5F, -1.5F, 0F, 0F, 0F));
        geometry.addOrReplaceChild("part_3", CubeListBuilder.create().texOffs(49, 1).mirror().addBox(0F, 0F, 0F, 4, 1, 2),
                PartPose.offsetAndRotation(-2F, -4.5F, -1F, 0F, 0F, 0F));
        geometry.addOrReplaceChild("part_4", CubeListBuilder.create().texOffs(1, 9).mirror().addBox(0F, 0F, 0F, 6, 1, 4),
                PartPose.offsetAndRotation(-3F, -4F, -2F, 0F, 0F, 0F));
        geometry.addOrReplaceChild("part_5", CubeListBuilder.create().texOffs(25, 9).mirror().addBox(-0.5F, 0F, 2F, 1, 1, 3),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.17453293F, 0.78539816F, 0F));
        geometry.addOrReplaceChild("part_6", CubeListBuilder.create().texOffs(41, 9).mirror().addBox(-0.5F, 0F, 2F, 1, 1, 3),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.17453293F, -0.78539816F, 0F));
        geometry.addOrReplaceChild("part_7", CubeListBuilder.create().texOffs(1, 17).mirror().addBox(-0.5F, 0F, 2F, 1, 1, 3),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.17453293F, -2.35619449F, 0F));
        geometry.addOrReplaceChild("part_8", CubeListBuilder.create().texOffs(17, 17).mirror().addBox(-0.5F, 0F, 2F, 1, 1, 3),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.17453293F, 2.35619449F, 0F));
        geometry.addOrReplaceChild("part_9", CubeListBuilder.create().texOffs(57, 9).mirror().addBox(-0.5F, 1F, 4F, 1, 3, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0.17453293F, -0.78539816F, 0F));
        geometry.addOrReplaceChild("part_10", CubeListBuilder.create().texOffs(33, 17).mirror().addBox(-0.5F, 1F, 4F, 1, 3, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0.17453293F, 0.78539816F, 0F));
        geometry.addOrReplaceChild("part_11", CubeListBuilder.create().texOffs(41, 17).mirror().addBox(-0.5F, 1F, 4F, 1, 3, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0.17453293F, -2.35619449F, 0F));
        geometry.addOrReplaceChild("part_12", CubeListBuilder.create().texOffs(49, 17).mirror().addBox(-0.5F, 1F, 4F, 1, 3, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0.17453293F, 2.35619449F, 0F));
        geometry.addOrReplaceChild("part_13", CubeListBuilder.create().texOffs(17, 1).mirror().addBox(-0.5F, 0F, 1.5F, 1, 1, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.43633231F, -0.6981317F, 0F));
        geometry.addOrReplaceChild("part_14", CubeListBuilder.create().texOffs(33, 9).mirror().addBox(-0.5F, 0F, 1.5F, 1, 1, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.43633231F, 0.87266463F, 0F));
        geometry.addOrReplaceChild("part_15", CubeListBuilder.create().texOffs(49, 9).mirror().addBox(-0.5F, 0F, 1.5F, 1, 1, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.43633231F, -2.26892803F, 0F));
        geometry.addOrReplaceChild("part_16", CubeListBuilder.create().texOffs(9, 17).mirror().addBox(-0.5F, 0F, 1.5F, 1, 1, 1),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.43633231F, 2.44346095F, 0F));
        geometry.addOrReplaceChild("part_17", CubeListBuilder.create().texOffs(1, 25).mirror().addBox(0F, 0F, 0F, 2, 1, 4),
                PartPose.offsetAndRotation(-1F, -4.5F, -2F, 0F, 0F, 0F));
        geometry.addOrReplaceChild("part_18", CubeListBuilder.create().texOffs(17, 25).mirror().addBox(0F, 0F, 0F, 5, 1, 3),
                PartPose.offsetAndRotation(-2.5F, -3.5F, -1.5F, 0F, 0F, 0F));
        geometry.addOrReplaceChild("part_19", CubeListBuilder.create().texOffs(33, 25).mirror().addBox(0F, 0F, 0F, 3, 1, 5),
                PartPose.offsetAndRotation(-1.5F, -3.5F, -2.5F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(EntityCyberCrab crab, float limbSwing, float swingAmount, float age, float yaw, float pitch) {
        float swing = -Mth.cos(limbSwing * 1.3324F) * 0.6F * swingAmount;
        for (int i = 0; i < FEET.length; i++) {
            ModelPart foot = geometry.getChild("part_" + FEET[i]);
            foot.yRot = foot.getInitialPose().yRot + swing * SWING_SIGN[i];
            geometry.getChild("part_" + SEGMENTS[i]).yRot = foot.yRot;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer consumer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        geometry.render(pose, consumer, light, overlay, red, green, blue, alpha);
    }
}
