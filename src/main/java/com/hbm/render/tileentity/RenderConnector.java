package com.hbm.render.tileentity;

import com.hbm.blocks.network.ConnectorRedWire;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.network.TileEntityConnector;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderConnector extends RenderPylonBase<TileEntityConnector> {

    private static final ResourceLocation SUPER_TEX =
            ResLocation(RefStrings.MODID, "textures/block/network/connector_super.png");
    private static final ResourceLocation CONNECTOR_TEX =
            ResLocation(RefStrings.MODID, "textures/block/network/red_connector.png");

    // Each end renders half the span, including the end up to 100 blocks away.
    @Override public int getViewDistance() { return 160; }

    public RenderConnector(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TileEntityConnector entity, float partialTicks, @NotNull PoseStack stack,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        stack.pushPose();

        stack.translate(0.5, 0.5, 0.5);

        Direction facing = entity.getBlockState().getValue(ConnectorRedWire.FACING);

        if (entity.isHeavyDuty()) stack.mulPose(facing.getRotation());
        else switch (facing) {
            case DOWN:
                stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(180));
                break;
            case UP:
                break;
            case NORTH:
                stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180));
                break;
            case SOUTH:
                stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                break;
            case WEST:
                stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90));
                break;
            case EAST:
                stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(270));
                break;
        }

        stack.translate(0, -0.5, 0);

        VertexConsumer vertices = buffer.getBuffer(RenderType.entitySolid(entity.isHeavyDuty() ? SUPER_TEX : CONNECTOR_TEX));
        var model = entity.isHeavyDuty() ? HBMResourceManager.connectorSuper : HBMResourceManager.connector;
        model.renderAll(stack, vertices, light, overlay);

        stack.popPose();

        // Рендер линий соединения
        renderLinesGeneric(entity, partialTicks, stack, buffer, light, overlay);
    }
}