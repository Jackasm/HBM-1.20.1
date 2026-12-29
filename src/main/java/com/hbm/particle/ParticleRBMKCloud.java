package com.hbm.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class ParticleRBMKCloud extends Particle {
    private static final int FRAMES = 30;
    private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/particles/rbmk_mush.png");
    private static final ParticleRenderType RENDER_TYPE = new ParticleRenderType() {
        @Override
        public void begin(BufferBuilder builder, TextureManager textures) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionColorTexLightmapShader);
            RenderSystem.setShaderTexture(0, TEXTURE);
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
        }

        @Override
        public void end(Tesselator tesselator) {
            tesselator.end();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
        }
    };

    private final float scale;

    public ParticleRBMKCloud(ClientLevel level, double x, double y, double z, float scale) {
        super(level, x, y, z);
        this.scale = Float.isFinite(scale) ? Math.max(1, scale) : 1;
        lifetime = 50;
        hasPhysics = false;
    }

    @Override
    public void tick() {
        if (++age >= lifetime) remove();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        int frame = Math.min(FRAMES - 1, age * FRAMES / lifetime);
        float top = frame / (float) FRAMES;
        float bottom = (frame + 1) / (float) FRAMES;
        Vec3 offset = new Vec3(x, y + scale, z).subtract(camera.getPosition());
        vertex(buffer, camera, offset, -scale, -scale, 1, bottom);
        vertex(buffer, camera, offset, -scale, scale, 1, top);
        vertex(buffer, camera, offset, scale, scale, 0, top);
        vertex(buffer, camera, offset, scale, -scale, 0, bottom);
    }

    private static void vertex(VertexConsumer buffer, Camera camera, Vec3 offset,
                               float x, float y, float u, float v) {
        Vector3f vertex = new Vector3f(x, y, 0).rotate(camera.rotation());
        buffer.vertex(vertex.x + offset.x, vertex.y + offset.y, vertex.z + offset.z)
                .color(255, 255, 255, 255).uv(u, v).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return RENDER_TYPE;
    }
}
