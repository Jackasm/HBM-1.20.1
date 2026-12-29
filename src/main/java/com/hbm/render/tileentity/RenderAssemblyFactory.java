package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

/** Геометрия кареток и шарниров перенесена из эталона. */
public class RenderAssemblyFactory implements BlockEntityRenderer<TileEntityMachineAssemblyFactory> {
    public RenderAssemblyFactory(BlockEntityRendererProvider.Context context) {}

    @Override public void render(@NotNull TileEntityMachineAssemblyFactory machine, float partialTick,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch (machine.getBlockState().getValue(BlockDummyable.FACING)) {
            case NORTH -> 90;
            case SOUTH -> 270;
            case WEST -> 180;
            default -> 0;
        }));
        var buffer = buffers.getBuffer(RenderType.entityCutout(HBMResourceManager.assembly_factory_tex));
        var model = HBMResourceManager.assembly_factory;
        model.renderPart(pose, buffer, "Base", light, overlay);
        if (machine.frame) model.renderPart(pose, buffer, "Frame", light, overlay);
        for (int i = 0; i < 4; i++) {
            int sign = i == 0 || i == 3 ? -1 : 1;
            var animation = machine.animations[i / 2];
            double slide = animation.getSlider(partialTick);
            double[] arm = (i % 2 == 0 ? animation.striker : animation.saw).getPositions(partialTick);
            String suffix = Integer.toString(i + 1);
            pose.pushPose();
            pose.translate(sign * (slide - 0.5), 0, 0);
            model.renderPart(pose, buffer, "Slider" + suffix, light, overlay);
            pivot(pose, 1.625, sign * 0.9375, sign * arm[0]);
            model.renderPart(pose, buffer, "ArmLower" + suffix, light, overlay);
            pivot(pose, 2.375, sign * 0.9375, sign * arm[1]);
            model.renderPart(pose, buffer, "ArmUpper" + suffix, light, overlay);
            pivot(pose, 2.375, sign * 0.4375, sign * arm[2]);
            model.renderPart(pose, buffer, "Head" + suffix, light, overlay);
            pose.translate(0, arm[3], 0);
            model.renderPart(pose, buffer, "Striker" + suffix, light, overlay);
            if (i % 2 == 1) {
                pivot(pose, 1.625, sign * 0.3125, -sign * arm[4]);
                model.renderPart(pose, buffer, "Blade" + suffix, light, overlay);
            }
            pose.popPose();
        }
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && player.distanceToSqr(machine.getBlockPos().getX() + 0.5,
                machine.getBlockPos().getY() + 1, machine.getBlockPos().getZ() + 0.5) < 35 * 35) {
            for (int i = 0; i < 4; i++) {
                pose.pushPose();
                pose.translate(1.5 - i, 0, 0);
                AssemblyRecipePreview.render(machine, machine.core.lines[i].getRecipe(), pose, buffers, light, overlay);
                pose.popPose();
            }
            if (machine.getLevel() != null) {
                double u = (machine.getLevel().getGameTime() / 10D + partialTick) % 10;
                for (int i = 0; i < 2; i++) {
                    var animation = machine.animations[i];
                    double[] arm = animation.saw.getPositions(partialTick);
                    if (arm[3] > -0.375D) continue;
                    int sign = i == 0 ? 1 : -1;
                    pose.pushPose();
                    pose.translate(sign * (0.5 + animation.getSlider(partialTick)), 1.0625, -sign * arm[2] / 45D);
                    renderSparks(pose, buffers, overlay, u, sign);
                    pose.popPose();
                }
            }
        }
        pose.popPose();
    }

    private static void renderSparks(PoseStack pose, MultiBufferSource buffers, int overlay, double u, int sign) {
        var buffer = buffers.getBuffer(RenderType.entityTranslucent(HBMResourceManager.assembly_factory_sparks_tex));
        for (int layer = 0; layer < 2; layer++) {
            float x = layer == 0 ? -0.01F : 0.01F;
            float start = (float) (u + (layer == 0 ? 0.5 : 0));
            float end = start + 1;
            float v = layer == 0 ? 0 : 1;
            sparkVertex(pose, buffer, x, -0.1875F, sign * 1.25F, start, v, 0, overlay);
            sparkVertex(pose, buffer, x, 0.1875F, sign * 1.25F, start, 1-v, 0, overlay);
            sparkVertex(pose, buffer, x, 0, 0, end, 1-v, 255, overlay);
            sparkVertex(pose, buffer, x, 0, 0, end, v, 255, overlay);
        }
    }

    private static void sparkVertex(PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer,
            float x, float y, float z, float u, float v, int alpha, int overlay) {
        buffer.vertex(pose.last().pose(), x, y, z).color(255, 255, 255, alpha).uv(u, v)
                .overlayCoords(overlay).uv2(15728880).normal(pose.last().normal(), 1, 0, 0).endVertex();
    }

    private static void pivot(PoseStack pose, double y, double z, double angle) {
        pose.translate(0, y, z);
        pose.mulPose(Axis.XP.rotationDegrees((float) angle));
        pose.translate(0, -y, -z);
    }

    @Override public int getViewDistance() { return 256; }
}
