package com.hbm.render.tileentity;

import com.hbm.tileentity.network.TileEntityCraneRouter;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;

/** Грани роутера: база крана плюс crane_in вместо направленных вариантов. */
public class RenderCraneRouter extends RenderCraneDirectional<TileEntityCraneRouter> {

    public RenderCraneRouter(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override protected String top() { return "crane_top"; }
    @Override protected String side() { return "crane_side"; }
    @Override protected String in() { return "crane_in"; }
    @Override protected String sideIn() { return "crane_side_in"; }
    @Override protected String out() { return "crane_out"; }
    @Override protected String sideOut() { return "crane_side_out"; }
    @Override protected String directional() { return "crane_in"; }
    @Override protected String directionalUp() { return "crane_side_in"; }
    @Override protected String directionalDown() { return "crane_side_in"; }
    @Override protected String directionalTurnLeft() { return "crane_in"; }
    @Override protected String directionalTurnRight() { return "crane_in"; }
    @Override protected String sideLeftTurnUp() { return "crane_side_in"; }
    @Override protected String sideRightTurnUp() { return "crane_side_in"; }
    @Override protected String sideLeftTurnDown() { return "crane_side_in"; }
    @Override protected String sideRightTurnDown() { return "crane_side_in"; }
    @Override protected String sideUpTurnLeft() { return "crane_side_in"; }
    @Override protected String sideUpTurnRight() { return "crane_side_in"; }
    @Override protected String sideDownTurnLeft() { return "crane_side_in"; }
    @Override protected String sideDownTurnRight() { return "crane_side_in"; }

    /** Original multipass router overlay: one tinted direction per face. */
    @Override
    public void render(@NotNull TileEntityCraneRouter tile, float partialTicks, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        // Original CraneRouter uses crane_in on every base face, independent of direction.
        VertexConsumer base = buffer.getBuffer(RenderType.entityCutout(ResLocation.ResLocation("textures/block/crane_in.png")));
        for (Direction face : Direction.values()) {
            quad(pose, base, face, light, overlay);
        }

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(
                ResLocation.ResLocation("textures/block/crane_router_overlay.png")));
        // Inflate slightly around the block centre to prevent z-fighting with base faces.
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.scale(1.002f, 1.002f, 1.002f);
        pose.translate(-0.5, -0.5, -0.5);
        int[][] colors = {
                {255, 0, 0}, {255, 128, 0}, {255, 255, 0},
                {0, 255, 0}, {0, 128, 255}, {128, 0, 255}
        };
        for (Direction face : Direction.values()) {
            int[] rgb = colors[face.get3DDataValue()];
            quad(pose, consumer, face, light, overlay, rgb[0], rgb[1], rgb[2]);
        }
        pose.popPose();
    }
}
