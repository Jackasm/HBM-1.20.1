package com.hbm.render.tileentity;

import com.hbm.blocks.generic.MassStorage;
import com.hbm.tileentity.storage.TileEntityMassStorage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;

public final class RenderMassStorage implements BlockEntityRenderer<TileEntityMassStorage> {
    private final ItemRenderer items;
    private final Font font;

    public RenderMassStorage(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
        font = context.getFont();
    }

    @Override public void render(TileEntityMassStorage tile, float partial, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        var sample = tile.filter();
        if (sample.isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-tile.getBlockState().getValue(MassStorage.FACING).toYRot()));
        pose.translate(0, 0.07, 0.505);
        pose.pushPose();
        pose.scale(0.48F, 0.48F, 0.02F);
        items.renderStatic(sample, ItemDisplayContext.GUI, light, overlay, pose, buffer, tile.getLevel(), 0);
        pose.popPose();
        pose.translate(0, -0.29, 0.01);
        pose.scale(0.014F, -0.014F, 0.014F);
        String count = Integer.toString(tile.count());
        font.drawInBatch(count, -font.width(count) / 2F, 0, 0xFFFFFFFF, true, pose.last().pose(),
                buffer, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
    }
}
