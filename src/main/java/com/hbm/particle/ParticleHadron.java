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
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public final class ParticleHadron extends Particle {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/particles/hadron.png");
    private static final ParticleRenderType RENDER_TYPE = new ParticleRenderType() {
        @Override public void begin(BufferBuilder builder, TextureManager textures) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionColorTexLightmapShader);
            RenderSystem.setShaderTexture(0, TEXTURE);
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
        }
        @Override public void end(Tesselator tessellator) {
            tessellator.end();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
        }
        @Override public String toString() { return "hbm:tau_hadron"; }
    };

    private final float scale;

    public ParticleHadron(ClientLevel level, double x, double y, double z, boolean small) {
        super(level, x, y, z);
        lifetime = small ? 5 : 10;
        scale = small ? 0.5F : 1F;
        hasPhysics = false;
    }

    @Override public void tick() {
        if (++age >= lifetime) remove();
    }

    @Override public void render(VertexConsumer buffer, Camera camera, float partial) {
        Vec3 cam = camera.getPosition();
        float cx = (float)(x - cam.x), cy = (float)(y - cam.y), cz = (float)(z - cam.z);
        float progress = age + partial;
        float size = progress * 0.15F * scale;
        float alpha = Mth.clamp(1F - progress / lifetime, 0F, 1F);
        vertex(buffer, camera, cx, cy, cz, -size, -size, 1, 1, alpha);
        vertex(buffer, camera, cx, cy, cz, -size, size, 1, 0, alpha);
        vertex(buffer, camera, cx, cy, cz, size, size, 0, 0, alpha);
        vertex(buffer, camera, cx, cy, cz, size, -size, 0, 1, alpha);
    }

    private static void vertex(VertexConsumer buffer, Camera camera, float x, float y, float z,
                               float dx, float dy, float u, float v, float alpha) {
        Vector3f pos = new Vector3f(dx, dy, 0).rotate(camera.rotation()).add(x, y, z);
        buffer.vertex(pos.x(), pos.y(), pos.z()).color(1F, 1F, 1F, alpha)
                .uv(u, v).uv2(LightTexture.pack(15, 15)).endVertex();
    }

    @Override public ParticleRenderType getRenderType() { return RENDER_TYPE; }
}
