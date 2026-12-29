package com.hbm.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;

public final class ParticleLetter extends Particle {
    private final String letter;
    private final int color;

    public ParticleLetter(ClientLevel level, double x, double y, double z, int color, int codePoint) {
        super(level, x, y, z);
        this.color = color & 0xffffff;
        letter = Character.toString(codePoint);
        lifetime = 30;
        setSize(12, 12);
        hasPhysics = false;
    }

    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.CUSTOM; }

    @Override public void render(VertexConsumer buffer, Camera camera, float partial) {
        var mc = Minecraft.getInstance();
        var eye = camera.getPosition();
        var pose = new PoseStack();
        pose.translate(x - eye.x, y - eye.y, z - eye.z);
        pose.mulPose(camera.rotation());
        float progress = (age + partial) / lifetime;
        float scale = (float) (1 - Math.exp(-4 * progress));
        pose.scale(-scale, -scale, scale);
        int alpha = Math.max(10, (int) (255 * (1 - progress)));
        var source = mc.renderBuffers().bufferSource();
        mc.font.drawInBatch(letter, -mc.font.width(letter) / 2F, -mc.font.lineHeight / 2F,
                color | (alpha << 24), false, pose.last().pose(), source, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        source.endBatch();
    }
}
