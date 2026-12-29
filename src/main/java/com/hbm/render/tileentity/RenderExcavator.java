package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineExcavator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import org.joml.Matrix4f;
import org.joml.Matrix3f;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/** Визуализация мультиблока и подвижных частей буровой машины. */
public class RenderExcavator implements BlockEntityRenderer<TileEntityMachineExcavator> {
    public RenderExcavator(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(@NotNull TileEntityMachineExcavator tile, float partialTicks, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (HBMResourceManager.excavator == null) return;
        pose.pushPose();
        pose.translate(0.5, -3, 0.5);
        BlockState state = tile.getBlockState();
        Direction facing = state.hasProperty(BlockDummyable.FACING) ? state.getValue(BlockDummyable.FACING) : Direction.NORTH;
        float angle = switch (facing) {
            case SOUTH -> 0f;
            case WEST -> 90f;
            case NORTH -> 180f;
            case EAST -> 270f;
            default -> 0f;
        };

        pose.mulPose(Axis.YP.rotationDegrees(angle));
        HBMResourceManager.excavator.renderPart(pose, buffer, "Main", HBMResourceManager.excavator_tex, light, overlay);

        pose.pushPose();
        pose.translate(0, 2, 2.8125);
        pose.mulPose(Axis.XP.rotationDegrees(-tile.crusherRotation));
        pose.translate(0, -2, -2.8125);
        HBMResourceManager.excavator.renderPart(pose, buffer, "Crusher1", HBMResourceManager.excavator_tex, light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(0, 2, 2.1875);
        pose.mulPose(Axis.XP.rotationDegrees(tile.crusherRotation));
        pose.translate(0, -2, -2.1875);
        HBMResourceManager.excavator.renderPart(pose, buffer, "Crusher2", HBMResourceManager.excavator_tex, light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-tile.drillRotation));
        float extension = Math.max(0F, tile.drillExtension);
        pose.translate(0, -extension, 0);
        HBMResourceManager.excavator.renderPart(pose, buffer, "Drillbit",
                HBMResourceManager.excavator_tex, light, overlay);

        // Each shaft segment is two blocks long. Keep adding segments upwards
        // until the drill reaches the stationary body (same as the original renderer).
        float remaining = extension;
        while (remaining >= -1.5F) {
            HBMResourceManager.excavator.renderPart(pose, buffer, "Shaft",
                    HBMResourceManager.excavator_tex, light, overlay);
            pose.translate(0, 2, 0);
            remaining -= 2F;
        }
        pose.popPose();
        if (tile.chuteTimer > 0) {
            // Original chute: two vertically stacked textured strips, cobble
            // above and gravel (crusher) or cobble below.
            renderChute(pose, buffer, light, overlay, 3F, 2F, 0.125F,
                    ResLocation.ResLocation("minecraft", "block/cobblestone"));
            renderChute(pose, buffer, light, overlay, 2F, 1F,
                    tile.enableCrusher ? 0.5F : 0.25F,
                    ResLocation.ResLocation("minecraft", tile.enableCrusher ? "block/gravel" : "block/cobblestone"));
        }
        pose.popPose();
    }

    private static void renderChute(PoseStack pose, MultiBufferSource buffer, int light, int overlay,
                                    float top, float bottom, float halfWidth, ResourceLocation texture) {
        var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        var sprite = atlas.apply(texture);
        VertexConsumer vertices = buffer.getBuffer(RenderType.cutout());
        Pose current = pose.last();
        Matrix4f matrix = current.pose();
        Matrix3f normal = current.normal();
        float phase = (System.currentTimeMillis() % 250L) / 250F;
        float u0 = sprite.getU0(), u1 = sprite.getU1();
        float v0 = sprite.getV(phase * 16F), v1 = sprite.getV((phase + 1F) * 16F);
        float z0 = 2.4375F, z1 = 2.5625F;
        quad(vertices, matrix, normal, -halfWidth, halfWidth, top, bottom, z1, u0, u1, v0, v1, light, overlay);
        quad(vertices, matrix, normal, halfWidth, -halfWidth, top, bottom, z0, u0, u1, v0, v1, light, overlay);
    }

    private static void quad(VertexConsumer v, Matrix4f pose, Matrix3f normal,
                             float left, float right, float top, float bottom, float z,
                             float u0, float u1, float v0, float v1, int light, int overlay) {
        v.vertex(pose, left, top, z).color(255, 255, 255, 255).uv(u0, v0)
                .overlayCoords(overlay).uv2(light).normal(normal, 0, 0, 1).endVertex();
        v.vertex(pose, right, top, z).color(255, 255, 255, 255).uv(u1, v0)
                .overlayCoords(overlay).uv2(light).normal(normal, 0, 0, 1).endVertex();
        v.vertex(pose, right, bottom, z).color(255, 255, 255, 255).uv(u1, v1)
                .overlayCoords(overlay).uv2(light).normal(normal, 0, 0, 1).endVertex();
        v.vertex(pose, left, bottom, z).color(255, 255, 255, 255).uv(u0, v1)
                .overlayCoords(overlay).uv2(light).normal(normal, 0, 0, 1).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityMachineExcavator tile) {
        return true;
    }
}
