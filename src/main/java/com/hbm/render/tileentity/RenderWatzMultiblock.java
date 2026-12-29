package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.WatzStructure;
import com.hbm.tileentity.machine.TileEntityWatzStruct;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;

public final class RenderWatzMultiblock implements BlockEntityRenderer<TileEntityWatzStruct> {
    private final BlockRenderDispatcher blocks;
    private static final double SIZE = 5D / 16D;
    private static final double OFFSET = (1D - SIZE) / 2D;

    public RenderWatzMultiblock(BlockEntityRendererProvider.Context context) {
        blocks = context.getBlockRenderDispatcher();
    }

    @Override public void render(TileEntityWatzStruct tile, float partial, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (tile.getLevel() == null) return;
        BlockPos origin = tile.getBlockPos();
        for (var entry : WatzStructure.layout(origin).entrySet()) {
            if (entry.getValue() == WatzStructure.Part.CORE) continue;
            var block = switch (entry.getValue()) {
                case CHAMBER -> ModBlocks.WATZ_ELEMENT.get();
                case COOLER -> ModBlocks.WATZ_COOLER.get();
                case RIVETED_CASING -> ModBlocks.WATZ_END_BOLTED.get();
                default -> throw new IllegalStateException();
            };
            BlockPos pos = entry.getKey();
            if (!tile.getLevel().hasChunkAt(pos) || !tile.getLevel().getBlockState(pos).isAir()) continue;
            pose.pushPose();
            pose.translate(pos.getX() - origin.getX() + OFFSET, pos.getY() - origin.getY() + OFFSET, pos.getZ() - origin.getZ() + OFFSET);
            pose.scale((float) SIZE, (float) SIZE, (float) SIZE);
            blocks.renderSingleBlock(block.defaultBlockState(), pose, buffer, light, overlay);
            pose.popPose();
        }
    }

    @Override public int getViewDistance() { return 64; }
    @Override public boolean shouldRenderOffScreen(TileEntityWatzStruct tile) { return true; }
}
