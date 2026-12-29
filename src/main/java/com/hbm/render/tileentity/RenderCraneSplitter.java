package com.hbm.render.tileentity;

import com.hbm.blocks.network.CraneSplitter;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntityCraneSplitter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Renders the two original OBJ halves from the single core block entity. */
public class RenderCraneSplitter implements BlockEntityRenderer<TileEntityCraneSplitter> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/splitter.obj"));

    public RenderCraneSplitter(BlockEntityRendererProvider.Context context) {}

    private static ResourceLocation texture(String name) {
        return ResLocation.ResLocation("textures/block/crane_splitter_" + name + ".png");
    }

    private static void part(PoseStack pose, MultiBufferSource buffer, String group,
                             String texture, int light, int overlay) {
        MODEL.renderPart(pose, buffer, group, texture(texture), light, overlay);
    }

    private static void half(PoseStack pose, MultiBufferSource buffer, boolean left, int light, int overlay) {
        part(pose, buffer, "Top", left ? "top_left" : "top_right", light, overlay);
        part(pose, buffer, "Bottom", left ? "top_right" : "top_left", light, overlay);
        if (left) part(pose, buffer, "Left", "left", light, overlay);
        else part(pose, buffer, "Right", "right", light, overlay);
        part(pose, buffer, "Back", left ? "back_left" : "back_right", light, overlay);
        part(pose, buffer, "Front", left ? "front_left" : "front_right", light, overlay);
        part(pose, buffer, "Inner", "inner", light, overlay);
        for (String group : new String[]{"InnerLeft", "InnerRight", "InnerTop"}) {
            part(pose, buffer, group, "inner_side", light, overlay);
        }
        part(pose, buffer, "InnerBottom", "belt", light, overlay);
    }

    @Override
    public void render(TileEntityCraneSplitter tile, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        Direction facing = tile.getBlockState().getValue(CraneSplitter.FACING);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case NORTH -> 180; case EAST -> 90; case SOUTH -> 0; case WEST -> 270;
            default -> 0;
        }));

        pose.translate(-1, 0, 0);

        pose.pushPose();
        pose.mulPose(Axis.YN.rotationDegrees(90));
        half(pose, buffer, true, light, overlay);
        pose.popPose();

        pose.translate(1, 0, 0);

        pose.pushPose();
        pose.mulPose(Axis.YN.rotationDegrees(90));
        half(pose, buffer, false, light, overlay);
        pose.popPose();
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityCraneSplitter tile) { return true; }
}
