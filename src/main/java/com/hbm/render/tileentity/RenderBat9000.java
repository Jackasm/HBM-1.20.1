package com.hbm.render.tileentity;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.DiamondPronter;
import com.hbm.tileentity.storage.TileEntityBat9000;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderBat9000 implements BlockEntityRenderer<TileEntityBat9000> {

    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation("models/block/machines/bat9000.obj"));
    private static final ResourceLocation TEXTURE = ResLocation("textures/block/machines/bat9000.png");

    public RenderBat9000(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityBat9000 tank, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        MODEL.renderAll(pose, buffer, TEXTURE, light, overlay);
        var fluid = tank.tank.getTankType();
        if (fluid != Fluids.NONE.get()) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(45));
            for (int i = 0; i < 4; i++) {
                pose.pushPose();
                pose.translate(2.5, 2.25, 0);
                pose.scale(1, 0.75F, 0.75F);
                DiamondPronter.renderNFPA(pose, buffer, fluid.getPoison(), fluid.getFlammability(),
                        fluid.getReactivity(), fluid.getSymbol(), light, overlay);
                pose.popPose();
                pose.mulPose(Axis.YP.rotationDegrees(90));
            }
            pose.popPose();

            if (tank.tank.getFill() > 0) {
                float height = 1.5F * tank.tank.getFill() / tank.tank.getMaxFill();
                VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(fluid.getTexture()));
                for (int i = 0; i < 4; i++) {
                    liquidVertex(vertices, pose, 1.5F, -0.5F, 0, 1, light, overlay);
                    liquidVertex(vertices, pose, 1.5F + height, -0.5F, 0, 1 - height / 1.5F, light, overlay);
                    liquidVertex(vertices, pose, 1.5F + height, 0.5F, 1, 1 - height / 1.5F, light, overlay);
                    liquidVertex(vertices, pose, 1.5F, 0.5F, 1, 1, light, overlay);
                    pose.mulPose(Axis.YP.rotationDegrees(90));
                }
            }
        }
        pose.popPose();
    }

    private static void liquidVertex(VertexConsumer consumer, PoseStack pose, float y, float z,
                                     float u, float v, int light, int overlay) {
        consumer.vertex(pose.last().pose(), 2.2F, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(pose.last().normal(), 1, 0, 0).endVertex();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityBat9000 tank) { return true; }
    @Override public int getViewDistance() { return 256; }
}
