package com.hbm.render.projectile;

import com.hbm.entity.missile.EntityRocketSoyuz;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderRocketSoyuz extends EntityRenderer<EntityRocketSoyuz> {

    private record Part(ResourceLocation texture, String... groups) { }

    private static Part part(String texture, String... groups) {
        return new Part(ResLocation("textures/models/soyuz/" + texture + ".png"), groups);
    }

    private static final List<Part> PARTS = List.of(
            part("engineblock", "EngineBlock"),
            part("bottomstage", "BottomStage"),
            part("topstage", "TopStage"),
            part("payload", "Payload"),
            part("payloadblocks", "PayloadBlocks"),
            part("les", "LES"),
            part("lesthrusters", "LESThrusters"),
            part("mainengines", "MainEngines", "BoosterEngines.000", "BoosterEngines.001", "BoosterEngines.002", "BoosterEngines.003"),
            part("sideengines", "SideEngines"),
            part("booster", "Booster.000", "Booster.001", "Booster.002", "Booster.003"),
            part("boosterside", "BoosterSide.000", "BoosterSide.001", "BoosterSide.002", "BoosterSide.003"),
            new Part(ResLocation("textures/item/polaroid_memento.png"), "Memento")
    );

    private final HFRWavefrontObject model;

    public RenderRocketSoyuz(EntityRendererProvider.Context context) {
        super(context);
        model = HBMResourceManager.getModel("models/soyuz/soyuz.obj");
    }

    @Override
    public void render(EntityRocketSoyuz rocket, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        for (Part part : PARTS) {
            var consumer = buffer.getBuffer(RenderType.entityCutout(part.texture()));
            for (String group : part.groups()) model.renderPart(pose, consumer, group, light, OverlayTexture.NO_OVERLAY);
        }
        super.render(rocket, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityRocketSoyuz rocket) {
        return PARTS.get(0).texture();
    }
}
