package com.hbm.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.hbm.util.ResLocation;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Анимированная вспышка пламени над разрушенными реакторами. */
@OnlyIn(Dist.CLIENT)
public final class ParticleRBMKFlame extends Particle {
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/particles/rbmk_fire.png");
    private static final ParticleRenderType RENDER_TYPE = new ParticleRenderType() {
        @Override public void begin(BufferBuilder builder, TextureManager textures) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorTexLightmapShader);
            RenderSystem.setShaderTexture(0, TEXTURE);
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
        }

        @Override public void end(Tesselator tesselator) {
            tesselator.end();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
        }

        @Override public String toString() { return "hbm:rbmk_flame"; }
    };

    private final float scale;

    public ParticleRBMKFlame(ClientLevel level, double x, double y, double z, int maxAge) {
        super(level, x, y, z);
        lifetime = Math.max(1, maxAge);
        scale = 1F + random.nextFloat();
        hasPhysics = false;
    }

    @Override public void tick() {
        if (++age >= lifetime) remove();
    }

    @Override public void render(VertexConsumer buffer, Camera camera, float partial) {
        Vec3 cam = camera.getPosition();
        float cx = (float) (x - cam.x);
        float cy = (float) (y - cam.y);
        float cz = (float) (z - cam.z);
        float yaw = camera.getYRot() * Mth.DEG_TO_RAD;
        float dx = Mth.cos(yaw);
        float dz = Mth.sin(yaw);
        float time = age + partial;
        float alpha = 0.5F * Mth.clamp(Math.min(time, lifetime - time) / 20F, 0F, 1F);
        int frame = (age * 5 % 14) % 5;
        float u0 = frame / 14F, u1 = (frame + 1) / 14F;
        // Центр плоскости должен совпадать с точкой поворота частицы.
        float left = -scale, right = scale;
        float bottom = -scale * 2F, top = scale * 2F;
        vertex(buffer, cx+left*dx, cy+bottom, cz+left*dz, u1, 1, alpha);
        vertex(buffer, cx+left*dx, cy+top, cz+left*dz, u1, 0, alpha);
        vertex(buffer, cx+right*dx, cy+top, cz+right*dz, u0, 0, alpha);
        vertex(buffer, cx+right*dx, cy+bottom, cz+right*dz, u0, 1, alpha);
    }

    private static void vertex(VertexConsumer buffer, float x, float y, float z, float u, float v, float alpha) {
        buffer.vertex(x, y, z).color(1F, 1F, 1F, alpha)
                .uv(u, v).uv2(LightTexture.pack(15, 15)).endVertex();
    }

    @Override public ParticleRenderType getRenderType() { return RENDER_TYPE; }
}
