package com.hbm.render.tileentity;

import com.hbm.blocks.network.BlockSubstation;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntitySubstation;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public final class RenderSubstation extends RenderPylonBase<TileEntitySubstation> {
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation(RefStrings.MODID, "models/block/network/substation.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation(RefStrings.MODID, "textures/block/network/substation.png");

    public RenderSubstation(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TileEntitySubstation tile, float partialTicks, PoseStack pose, @NotNull MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        if (tile.getBlockState().getValue(BlockSubstation.FACING).getAxis() == Direction.Axis.Z) {
            pose.mulPose(Axis.YP.rotationDegrees(90));
        }
        MODEL.renderAll(pose, buffers.getBuffer(RenderType.entityCutout(TEXTURE)), light, overlay);
        pose.popPose();
        renderLinesGeneric(tile, partialTicks, pose, buffers, light, overlay);
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntitySubstation tile) {
        return true;
    }
}
