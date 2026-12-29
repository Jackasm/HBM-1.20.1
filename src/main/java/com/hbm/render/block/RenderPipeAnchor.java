package com.hbm.render.block;

import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.PipeAnchor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class RenderPipeAnchor<T extends net.minecraft.world.level.block.entity.BlockEntity & PipeAnchor> implements BlockEntityRenderer<T> {
    public static ResourceLocation texture(net.minecraft.world.level.block.Block block) {
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
        return new ResourceLocation("hbm", "textures/models/network/" + path.substring(path.lastIndexOf('/') + 1) + ".png");
    }
    public RenderPipeAnchor(BlockEntityRendererProvider.Context context) {}

    @Override public void render(T anchor, float partialTick, @NotNull PoseStack pose,
                                 @NotNull MultiBufferSource buffer, int light, int overlay) {
        ResourceLocation texture = texture(anchor.getBlockState().getBlock());
        Level world = anchor.getLevel();
        if (world == null) return;
        HFRWavefrontObject model = HBMResourceManager.getModel("models/network/pipe_anchor.obj");
        if (model == null) return;
        pose.pushPose();
        pose.translate(.5, .5, .5);
        pose.pushPose();
        // Локальная ось Y модели направлена от крепления к центру анкера.
        switch (anchor.getTubeSide().getOpposite()) {
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(180));
            case NORTH -> pose.mulPose(Axis.XP.rotationDegrees(-90));
            case SOUTH -> pose.mulPose(Axis.XP.rotationDegrees(90));
            case WEST -> pose.mulPose(Axis.ZP.rotationDegrees(90));
            case EAST -> pose.mulPose(Axis.ZP.rotationDegrees(-90));
            case UP -> {}
        }
        pose.translate(0, -.5, 0);
        model.renderPart(pose, buffer, "Anchor", texture, light, overlay);
        pose.popPose();

        BlockPos origin = anchor.getBlockPos();
        for (BlockPos target : anchor.getConnected()) {
            // Отрисовываем только взаимную связь и только с одного конца.
            if (!dominant(origin, target) || !world.hasChunkAt(target)
                    || !(world.getBlockEntity(target) instanceof PipeAnchor other)
                    || !other.getConnected().contains(origin)) continue;
            double dx = target.getX() - origin.getX(), dy = target.getY() - origin.getY(), dz = target.getZ() - origin.getZ();
            double horizontal = Math.hypot(dx, dz), length = Math.hypot(horizontal, dy);
            if (length <= 0 || length > PipeAnchor.MAX_RANGE) continue;
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees((float)Math.toDegrees(Math.atan2(dx, dz))));
            pose.mulPose(Axis.XP.rotationDegrees((float)(90 - Math.toDegrees(Math.atan2(dy, horizontal)))));
            pose.pushPose();
            pose.scale(1, (float)length, 1);
            pose.translate(0, -.5, 0);
            if (anchor instanceof com.hbm.tileentity.network.TileEntityFluidPipeAnchor pipe
                    && anchor.getBlockState().is(com.hbm.blocks.ModBlocks.PIPE_ANCHOR.get())) {
                int rgb = com.hbm.util.ColorUtil.lightenColor(pipe.getFluidType().getColor(), 0.25);
                model.renderPartColored(pose, buffer, "Pipe", texture, light, overlay,
                        (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1F);
            } else {
                model.renderPart(pose, buffer, "Pipe", texture, light, overlay);
            }
            pose.popPose();
            pose.translate(0, length / 2 - 1.5, 0);
            model.renderPart(pose, buffer, "Ring", texture, light, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    private static boolean dominant(BlockPos a, BlockPos b) {
        if (a.getX() != b.getX()) return a.getX() < b.getX();
        if (a.getY() != b.getY()) return a.getY() < b.getY();
        return a.getZ() < b.getZ();
    }

    @Override public boolean shouldRenderOffScreen(T anchor) { return !anchor.getConnected().isEmpty(); }
}
