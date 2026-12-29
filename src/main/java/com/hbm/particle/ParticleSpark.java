package com.hbm.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class ParticleSpark extends Particle {
    private static final ParticleRenderType RENDER_TYPE = new ParticleRenderType() {
        @Override public void begin(BufferBuilder builder, TextureManager textures) {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.lineWidth(3F);
            builder.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        }
        @Override public void end(Tesselator tessellator) {
            tessellator.end();
            RenderSystem.lineWidth(1F);
        }
        @Override public String toString() { return "hbm:tau_spark"; }
    };

    private final List<Vec3> steps = new ArrayList<>();
    private final int threshold;

    public ParticleSpark(ClientLevel level, double x, double y, double z,
                         double dx, double dy, double dz, boolean small) {
        super(level, x, y, z, dx, dy, dz);
        int normalThreshold = 4 + random.nextInt(3);
        lifetime = 20 + random.nextInt(10);
        gravity = 0.5F;
        hasPhysics = true;
        steps.add(new Vec3(xd, yd, zd));
        if (small) {
            setSize(0.01F, 0.01F);
            threshold = 3;
            lifetime = 2 + random.nextInt(3);
            yd = -Math.abs(yd);
        } else {
            threshold = normalThreshold;
        }
    }

    @Override public void tick() {
        xo = x; yo = y; zo = z;
        if (age++ >= lifetime) { remove(); return; }
        steps.add(new Vec3(xd, yd, zd));
        while (steps.size() > threshold) steps.remove(0);
        yd -= 0.04D * gravity;
        double lastY = yd;
        move(xd, yd, zd);
        if (onGround) {
            onGround = false;
            yd = -lastY * 0.8D;
        }
    }

    @Override public void render(VertexConsumer buffer, Camera camera, float partial) {
        if (steps.size() < 2) return;
        Vec3 cam = camera.getPosition();
        Vec3 prev = new Vec3(Mth.lerp(partial, xo, x), Mth.lerp(partial, yo, y),
                Mth.lerp(partial, zo, z)).subtract(cam);
        // The original draws a strip derived from the recent velocity samples.
        for (int i = 1; i < steps.size() - 1; i++) {
            Vec3 next = prev.add(steps.get(i));
            buffer.vertex(prev.x, prev.y, prev.z).color(255, 255, 255, 255).endVertex();
            buffer.vertex(next.x, next.y, next.z).color(255, 255, 255, 255).endVertex();
            prev = next;
        }
    }

    @Override public ParticleRenderType getRenderType() { return RENDER_TYPE; }
}
