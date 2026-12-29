package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import static com.hbm.util.ResLocation.ResLocation;

/** Original Pyro Oven groups: Oven, reciprocating Slider and rotating Fan. */
public class RenderPyroOven implements BlockEntityRenderer<TileEntityMachinePyroOven> {
    private static final HFRWavefrontObject MODEL =
            new HFRWavefrontObject(ResLocation(RefStrings.MODID, "models/machines/pyrooven.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/models/machines/pyrooven.png");

    public RenderPyroOven(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(@NotNull TileEntityMachinePyroOven pyro, float partialTick,
                       @NotNull PoseStack pose, @NotNull MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        Direction facing = pyro.getBlockState().getValue(BlockDummyable.FACING);
        float rotation = switch (facing) {
            case NORTH -> 180F;
            case WEST -> 270F;
            case EAST -> 90F;
            default -> 0F;
        };
        pose.mulPose(Axis.YP.rotationDegrees(rotation + 180));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        MODEL.renderPart(pose, consumer, "Oven", packedLight, packedOverlay);

        float anim = pyro.prevAnim + (pyro.anim - pyro.prevAnim) * partialTick;
        pose.pushPose();
        pose.translate(Math.sin(Math.PI / 2D * Math.cos(anim * 0.125D)) * 0.5D - 0.5D, 0, 0);
        MODEL.renderPart(pose, consumer, "Slider", packedLight, packedOverlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(1.5D, 0D, 1.5D);
        pose.mulPose(Axis.YP.rotationDegrees((anim * 45F) % 360F));
        pose.translate(-1.5D, 0D, -1.5D);
        MODEL.renderPart(pose, consumer, "Fan", packedLight, packedOverlay);
        pose.popPose();
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachinePyroOven tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
