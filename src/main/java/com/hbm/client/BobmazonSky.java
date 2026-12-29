package com.hbm.client;

import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Декоративный орбитальный спутник: не сущность и не источник заказов. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID, value = Dist.CLIENT)
public final class BobmazonSky {
    private BobmazonSky() {}

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        var level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().equals(Level.OVERWORLD)) return;
        float visibility = 1F - level.getRainLevel(event.getPartialTick());
        if (visibility <= 0.01F) return;

        // Два периода вращения: 36 и 360 секунд при 20 TPS.
        double ticks = level.getGameTime() % 7200L + event.getPartialTick();
        float orbit = (float) (ticks % 720D * 0.5D);
        float precession = (float) (ticks * 0.05D);
        var pose = event.getPoseStack();
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(-40F));
        pose.mulPose(Axis.YP.rotationDegrees(precession));
        pose.mulPose(Axis.XP.rotationDegrees(orbit));
        var matrix = pose.last().pose();

        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        try {
            var buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
            buffer.vertex(matrix, 0F, 100F, 0F).color(1F, 0.72F, 0.25F, visibility).endVertex();
            for (int i = 0; i <= 16; i++) {
                double angle = i * Math.PI * 2D / 16D;
                buffer.vertex(matrix, (float) Math.cos(angle) * 0.65F, 100F,
                        (float) Math.sin(angle) * 0.65F).color(1F, 0.12F, 0.02F, 0F).endVertex();
            }
            BufferUploader.drawWithShader(buffer.end());
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            pose.popPose();
        }
    }
}
