package com.hbm.render.entity.item;

import static com.hbm.util.ResLocation.ResLocation;

import com.hbm.entity.item.EntityDeliveryDrone;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class RenderDeliveryDrone extends EntityRenderer<EntityDeliveryDrone> {
    private final HFRWavefrontObject model =
            new HFRWavefrontObject(ResLocation("models/block/machines/drone.obj"));

    public RenderDeliveryDrone(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    public ResourceLocation getTextureLocation(EntityDeliveryDrone drone) {
        return ResLocation(
                "textures/block/machines/"
                        + (drone instanceof com.hbm.entity.item.EntityRequestDrone
                                ? "drone_request"
                                : drone.express() ? "drone_express" : "drone")
                        + ".png");
    }

    @Override
    public void render(
            EntityDeliveryDrone drone,
            float yaw,
            float partial,
            PoseStack pose,
            MultiBufferSource buffers,
            int light) {
        var builder = buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(drone)));
        model.renderPart(pose, builder, "Drone", light, OverlayTexture.NO_OVERLAY);
        if (drone.appearance() != 0)
            model.renderPart(
                    pose,
                    builder,
                    drone.appearance() == 1 ? "Crate" : "Barrel",
                    light,
                    OverlayTexture.NO_OVERLAY);
        super.render(drone, yaw, partial, pose, buffers, light);
    }
}
