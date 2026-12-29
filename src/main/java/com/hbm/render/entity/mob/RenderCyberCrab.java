package com.hbm.render.entity.mob;

import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.render.model.ModelCyberCrab;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static com.hbm.util.ResLocation.ResLocation;

public final class RenderCyberCrab extends MobRenderer<EntityCyberCrab, ModelCyberCrab> {
    private static final ResourceLocation TEXTURE = ResLocation("textures/entity/cyber_crab.png");

    public RenderCyberCrab(EntityRendererProvider.Context context) {
        super(context, new ModelCyberCrab(context.bakeLayer(ModelCyberCrab.LAYER)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityCyberCrab crab) {
        return TEXTURE;
    }
}
