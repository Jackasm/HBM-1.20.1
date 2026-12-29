package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.util.DiamondPronter;
import com.hbm.tileentity.storage.TileEntityMachineBigAssTank;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class RenderBigAssTank implements BlockEntityRenderer<TileEntityMachineBigAssTank> {
    public RenderBigAssTank(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityMachineBigAssTank tile, float partial, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        if (tile.tilted) {
            pose.translate(0, -1, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(10));
            pose.mulPose(Axis.YP.rotationDegrees(5));
        }
        pose.mulPose(Axis.YP.rotationDegrees(switch (tile.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> 270;
            case SOUTH -> 90;
            case EAST -> 180;
            default -> 0;
        }));
        HBMResourceManager.bigasstank.renderAll(pose, buffer, HBMResourceManager.bigasstank_tex, light, overlay);
        var type = tile.tank.getTankType();
        if (type != null && type != Fluids.NONE.get()) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(22.5F));
            for (int j = 0; j < 2; j++) {
                pose.pushPose();
                pose.translate(5.5, 2, 0);
                DiamondPronter.renderNFPA(pose, buffer, type.getPoison(), type.getFlammability(),
                        type.getReactivity(), type.getSymbol(), light, overlay);
                pose.popPose();
                pose.mulPose(Axis.YP.rotationDegrees(180));
            }
            pose.popPose();
            if (tile.getLevel() != null && tile.tank.getFill() > 0) {
                float height = 1.5F * tile.tank.getFill() / tile.tank.getMaxFill();
                float u = -(tile.getLevel().getGameTime() % 250 + partial) / 250F;
                VertexConsumer v = buffer.getBuffer(RenderType.entityTranslucent(type.getTexture()));
                for (int side : new int[]{-1, 1}) {
                    float x = side * 5.9375F;
                    float a = side < 0 ? u : u + 0.5F;
                    float b = side < 0 ? u + 0.5F : u;
                    vertex(v, pose, x, 1.75F, -0.25F, a, 0, side, light, overlay);
                    vertex(v, pose, x, 1.75F + height, -0.25F, a, -height, side, light, overlay);
                    vertex(v, pose, x, 1.75F + height, 0.25F, b, -height, side, light, overlay);
                    vertex(v, pose, x, 1.75F, 0.25F, b, 0, side, light, overlay);
                }
            }
        }
        pose.popPose();
    }

    private static void vertex(VertexConsumer v, PoseStack pose, float x, float y, float z,
                               float u, float w, int side, int light, int overlay) {
        v.vertex(pose.last().pose(), x, y, z).color(255,255,255,255).uv(u,w)
                .overlayCoords(overlay).uv2(light).normal(pose.last().normal(), side,0,0).endVertex();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityMachineBigAssTank tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
