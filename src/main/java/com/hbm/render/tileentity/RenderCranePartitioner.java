package com.hbm.render.tileentity;

import com.hbm.blocks.network.CranePartitioner;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntityCranePartitioner;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** Original crane_buffer OBJ groups and HBM texture assignments. */
public class RenderCranePartitioner implements BlockEntityRenderer<TileEntityCranePartitioner> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/crane_buffer.obj"));

    public RenderCranePartitioner(BlockEntityRendererProvider.Context context) {}

    private static void part(PoseStack pose, MultiBufferSource buffer, String group,
                             String texture, int light, int overlay) {
        MODEL.renderPart(pose, buffer, group,
                ResLocation.ResLocation("textures/block/" + texture + ".png"), light, overlay);
    }

    @Override
    public void render(TileEntityCranePartitioner tile, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        Direction facing = tile.getBlockState().getValue(CranePartitioner.FACING);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case NORTH -> 0; case EAST -> 90; case SOUTH -> 180; case WEST -> 270;
            default -> 0;
        }));
        part(pose, buffer, "Side", "crane_partitioner_side", light, overlay);
        part(pose, buffer, "Back", "crane_partitioner_back", light, overlay);
        part(pose, buffer, "Top_Top.001", "crane_top", light, overlay);
        part(pose, buffer, "Inner", "crane_splitter_inner", light, overlay);
        part(pose, buffer, "InnerSide", "crane_splitter_inner_side", light, overlay);
        part(pose, buffer, "Belt", "crane_splitter_belt", light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityCranePartitioner tile) { return true; }
}
