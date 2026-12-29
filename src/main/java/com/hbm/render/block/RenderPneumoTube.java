package com.hbm.render.block;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.pneumatic.PneumoTube;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

public class RenderPneumoTube implements BlockEntityRenderer<TileEntityPneumoTube> {
    private static final float LO = 5f / 16, HI = 11f / 16;
    private static final ResourceLocation BASE = texture("");
    private static final ResourceLocation STRAIGHT = texture("_straight");
    private static final ResourceLocation IN = texture("_in");
    private static final ResourceLocation OUT = texture("_out");
    private static final ResourceLocation CONNECTOR = texture("_connector");
    private static final ResourceLocation PAINT = texture("_paintable");
    private static final ResourceLocation MARK = texture("_paintable_overlay");
    private static final ResourceLocation MARK_IN = texture("_paintable_overlay_in");
    private static final ResourceLocation MARK_OUT = texture("_paintable_overlay_out");

    public RenderPneumoTube(BlockEntityRendererProvider.Context context) {}

    private static ResourceLocation texture(String suffix) {
        return new ResourceLocation("hbm", "textures/block/storage/pneumatic_tube" + suffix + ".png");
    }

    @Override public void render(TileEntityPneumoTube tube, float partialTick, @NotNull PoseStack pose,
                                 @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (tube.getLevel() == null) return;
        if (tube.getBlockState().is(ModBlocks.PNEUMATIC_TUBE_PAINTABLE.get())) {
            if (tube.getPaint() != null) {
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(tube.getPaint(), pose, buffer, light, overlay);
            } else {
                box(pose, buffer, PAINT, 0, 0, 0, 1, 1, 1, EnumSet.noneOf(Direction.class), light, overlay);
            }
            if (!tube.isOverlayHidden()) {
                for (Direction side : Direction.values()) {
                    ResourceLocation mark = side == tube.getInsertionDir() ? MARK_IN : side == tube.getEjectionDir() ? MARK_OUT : MARK;
                    face(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(mark)), side,
                            -0.001f, -0.001f, -0.001f, 1.001f, 1.001f, 1.001f, light, overlay);
                }
            }
            return;
        }

        EnumSet<Direction> connections = EnumSet.noneOf(Direction.class);
        for (Direction side : Direction.values())
            if (PneumoTube.connects(tube.getLevel(), tube.getBlockPos(), side)) connections.add(side);

        if (connections.size() == 2 && !tube.isCompressor() && !tube.isEndpoint()) {
            Direction side = connections.iterator().next();
            if (connections.contains(side.getOpposite())) {
                float[] bounds = {LO, LO, LO, HI, HI, HI};
                int axis = axis(side);
                bounds[axis] = 0;
                bounds[axis + 3] = 1;
                box(pose, buffer, STRAIGHT, bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5], connections, light, overlay);
                return;
            }
        }

        box(pose, buffer, BASE, LO, LO, LO, HI, HI, HI, connections, light, overlay);
        for (Direction side : connections) {
            ResourceLocation fitting = side == tube.getInsertionDir() ? IN : side == tube.getEjectionDir() ? OUT : null;
            if (fitting == null && tube.getLevel().getBlockEntity(tube.getBlockPos().relative(side)) instanceof com.hbm.api.fluid.IFluidConnector
                    && !(tube.getLevel().getBlockEntity(tube.getBlockPos().relative(side)) instanceof TileEntityPneumoTube)) fitting = CONNECTOR;
            int axis = axis(side);
            boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
            EnumSet<Direction> ends = EnumSet.of(side, side.getOpposite());
            float[] bounds = {LO, LO, LO, HI, HI, HI};
            if (positive) { bounds[axis] = HI; bounds[axis + 3] = fitting == null ? 1 : .75f; }
            else { bounds[axis] = fitting == null ? 0 : .25f; bounds[axis + 3] = LO; }
            box(pose, buffer, BASE, bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5], ends, light, overlay);
            if (fitting != null) {
                bounds = new float[]{.25f,.25f,.25f,.75f,.75f,.75f};
                if (positive) { bounds[axis] = .75f; bounds[axis + 3] = 1; }
                else { bounds[axis] = 0; bounds[axis + 3] = .25f; }
                box(pose, buffer, fitting, bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5], EnumSet.noneOf(Direction.class), light, overlay);
            }
        }
    }

    private static int axis(Direction side) {
        return switch (side.getAxis()) { case X -> 0; case Y -> 1; case Z -> 2; };
    }

    private static void box(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture,
                            float x, float y, float z, float X, float Y, float Z, EnumSet<Direction> omitted, int light, int overlay) {
        VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        for (Direction side : Direction.values())
            if (!omitted.contains(side)) face(pose, vertices, side, x, y, z, X, Y, Z, light, overlay);
    }

    // UV берутся из координат блока: сохраняется масштаб исходных пиксельных текстур.
    private static void face(PoseStack pose, VertexConsumer v, Direction side,
                             float x, float y, float z, float X, float Y, float Z, int light, int overlay) {
        float[][] corners = switch (side) {
            case DOWN -> new float[][]{{x,y,z},{X,y,z},{X,y,Z},{x,y,Z}};
            case UP -> new float[][]{{x,Y,Z},{X,Y,Z},{X,Y,z},{x,Y,z}};
            case NORTH -> new float[][]{{X,y,z},{x,y,z},{x,Y,z},{X,Y,z}};
            case SOUTH -> new float[][]{{x,y,Z},{X,y,Z},{X,Y,Z},{x,Y,Z}};
            case WEST -> new float[][]{{x,y,z},{x,y,Z},{x,Y,Z},{x,Y,z}};
            case EAST -> new float[][]{{X,y,Z},{X,y,z},{X,Y,z},{X,Y,Z}};
        };
        PoseStack.Pose matrix = pose.last();
        for (float[] c : corners) {
            float u = switch (side) { case NORTH -> 1-c[0]; case EAST -> 1-c[2]; case WEST -> c[2]; default -> c[0]; };
            float t = switch (side) { case UP -> c[2]; case DOWN -> 1-c[2]; default -> 1-c[1]; };
            v.vertex(matrix.pose(), c[0], c[1], c[2]).color(255,255,255,255)
                    .uv(Math.max(0, Math.min(1,u)), Math.max(0,Math.min(1,t)))
                    .overlayCoords(overlay).uv2(light)
                    .normal(matrix.normal(), side.getStepX(), side.getStepY(), side.getStepZ()).endVertex();
        }
    }
}
