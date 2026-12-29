package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import static com.hbm.util.ResLocation.ResLocation;

@OnlyIn(Dist.CLIENT)
public class PumpjackRenderer implements BlockEntityRenderer<BlockEntity> {

    private static final ResourceLocation WHITE_TEX = ResLocation("textures/misc/white.png");

    public PumpjackRenderer(BlockEntityRendererProvider.Context ignoredContext) {
    }

    @Override
    public void render(@NotNull BlockEntity tileEntity, float partialTicks, @NotNull PoseStack stack,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (!(tileEntity instanceof TileEntityMachinePumpjack pumpjack)) return;

        stack.pushPose();
        stack.translate(0.5D, 0, 0.5D);

        BlockState state = tileEntity.getBlockState();
        if (state.hasProperty(BlockDummyable.FACING)) {
            Direction facing = state.getValue(BlockDummyable.FACING);
            switch (facing) {
                case EAST -> stack.mulPose(Axis.YP.rotationDegrees(270));
                case SOUTH -> stack.mulPose(Axis.YP.rotationDegrees(180));
                case WEST -> stack.mulPose(Axis.YP.rotationDegrees(90));
                default -> {}
            }
        }

        float rotation = pumpjack.prevRot + (pumpjack.rot - pumpjack.prevRot) * partialTicks;
        var texture = HBMResourceManager.pumpjack_tex;

        HBMResourceManager.pumpjack.renderPart(stack, buffer, "Base", texture, light, overlay);

        stack.pushPose();
        stack.translate(0, 1.5, -5.5);
        stack.mulPose(Axis.XP.rotationDegrees(rotation - 90F));
        stack.translate(0, -1.5, 5.5);
        HBMResourceManager.pumpjack.renderPart(stack, buffer, "Rotor", texture, light, overlay);
        stack.popPose();

        stack.pushPose();
        stack.translate(0, 3.5, -3.5);
        stack.mulPose(Axis.XP.rotationDegrees((float) (Math.toDegrees(Math.sin(Math.toRadians(rotation))) * 0.25D)));
        stack.translate(0, -3.5, 3.5);
        HBMResourceManager.pumpjack.renderPart(stack, buffer, "Head", texture, light, overlay);
        stack.popPose();

        stack.pushPose();
        double height = -Math.sin(Math.toRadians(rotation));
        stack.translate(0, height, 0);
        HBMResourceManager.pumpjack.renderPart(stack, buffer, "Carriage", texture, light, overlay);
        stack.popPose();

        stack.pushPose();
        VertexConsumer wireConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEX));
        Matrix4f matrix = stack.last().pose();

        float pRot = -(float)(Math.sin(Math.toRadians(rotation)) * 0.25);

        double backY = -2.0 * Math.sin(pRot);
        double backZ = -2.0 * Math.cos(pRot);

        double rotRad = Math.toRadians(rotation - 90);
        double rotY = 0.5 * Math.cos(rotRad);
        double rotZ = 0.5 * Math.sin(rotRad);

        for (int i = -1; i <= 1; i += 2) {
            float xPos = 0.53125F * i;

            addWireVertex(matrix, wireConsumer, xPos, 1.5 + rotY, -5.5 + rotZ - 0.0625, 0.5F, light, overlay);
            addWireVertex(matrix, wireConsumer, xPos, 1.5 + rotY, -5.5 + rotZ + 0.0625, 0.5F, light, overlay);
            addWireVertex(matrix, wireConsumer, xPos, 3.5 + backY, -3.5 + backZ + 0.0625, 0.5F, light, overlay);
            addWireVertex(matrix, wireConsumer, xPos, 3.5 + backY, -3.5 + backZ - 0.0625, 0.5F, light, overlay);
        }

        double pd = 0.03125D;
        double width = 0.25D;
        double cutlet = 360D / 32D;

        double frontPosY = Math.sin(pRot);
        double frontPosZ = Math.cos(pRot);

        for (int i = -1; i <= 1; i += 2) {
            double dist = 0.03125D;
            double radLen = 2.5 + dist;

            double initialAngle = pRot - Math.toRadians(cutlet * -3);
            double frontRadY = radLen * Math.sin(initialAngle);
            double frontRadZ = radLen * Math.cos(initialAngle);

            for (int j = 0; j < 4; j++) {
                double sumY = frontPosY + frontRadY;
                double sumZ = frontPosZ + frontRadZ;
                if (frontRadY < 0) sumZ = 3.5 + dist * 0.5;

                addWireVertex(matrix, wireConsumer, (float) (width - pd) * i, 3.5 + sumY, -3.5 + sumZ, 0.2F, light, overlay);
                addWireVertex(matrix, wireConsumer, (float) (width + pd) * i, 3.5 + sumY, -3.5 + sumZ, 0.2F, light, overlay);

                initialAngle -= Math.toRadians(cutlet);
                frontRadY = radLen * Math.sin(initialAngle);
                frontRadZ = radLen * Math.cos(initialAngle);

                sumY = frontPosY + frontRadY;
                sumZ = frontPosZ + frontRadZ;
                if (frontRadY < 0) sumZ = 3.5 + dist * 0.5;

                addWireVertex(matrix, wireConsumer, (float) (width + pd) * i, 3.5 + sumY, -3.5 + sumZ, 0.2F, light, overlay);
                addWireVertex(matrix, wireConsumer, (float) (width - pd) * i, 3.5 + sumY, -3.5 + sumZ, 0.2F, light, overlay);
            }

            double sumY = frontPosY + frontRadY;
            double sumZ = frontPosZ + frontRadZ;
            if (frontRadY < 0) sumZ = 3.5 + dist * 0.5;

            addWireVertex(matrix, wireConsumer, (float) (width + pd) * i, 3.5 + sumY, -3.5 + sumZ, 0.2F, light, overlay);
            addWireVertex(matrix, wireConsumer, (float) (width - pd) * i, 3.5 + sumY, -3.5 + sumZ, 0.2F, light, overlay);
            addWireVertex(matrix, wireConsumer, (float) (width - pd) * i, 2 + height, 0, 0.2F, light, overlay);
            addWireVertex(matrix, wireConsumer, (float) (width + pd) * i, 2 + height, 0, 0.2F, light, overlay);
        }

        double p = 0.03125D;
        addWireVertex(matrix, wireConsumer, (float) p, (float) (height + 1.5), (float) p, 0.2F, light, overlay);
        addWireVertex(matrix, wireConsumer, (float) -p, (float) (height + 1.5), (float) -p, 0.2F, light, overlay);
        addWireVertex(matrix, wireConsumer, (float) -p, 0.75F, (float) -p, 0.2F, light, overlay);
        addWireVertex(matrix, wireConsumer, (float) p, 0.75F, (float) p, 0.2F, light, overlay);

        addWireVertex(matrix, wireConsumer, (float) -p, (float) (height + 1.5), (float) p, 0.2F, light, overlay);
        addWireVertex(matrix, wireConsumer, (float) p, (float) (height + 1.5), (float) -p, 0.2F, light, overlay);
        addWireVertex(matrix, wireConsumer, (float) p, 0.75F, (float) -p, 0.2F, light, overlay);
        addWireVertex(matrix, wireConsumer, (float) -p, 0.75F, (float) p, 0.2F, light, overlay);

        stack.popPose();
        stack.popPose();
    }

    private static void addWireVertex(Matrix4f matrix, VertexConsumer consumer,
                                      float x, double y, double z, float color, int light, int overlay) {

        consumer.vertex(matrix, x, (float) y, (float) z)
                .color(color, color, color, 1.0F)
                .uv(0, 0)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(0, 1, 0)
                .endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull BlockEntity tileEntity) {
        return false;
    }
}