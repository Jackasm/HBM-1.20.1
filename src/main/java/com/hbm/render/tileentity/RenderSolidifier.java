package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class RenderSolidifier implements BlockEntityRenderer<TileEntityMachineSolidifier> {
    private static final ResourceLocation WHITE = ResLocation.ResLocation("textures/misc/white.png");
    public RenderSolidifier(BlockEntityRendererProvider.Context ignored) {}

    public static void renderModel(PoseStack pose, MultiBufferSource buffer, int light, int overlay, float fill, int color) {
        var model = HBMResourceManager.solidifier;
        model.renderPart(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(HBMResourceManager.solidifier_tex)), "Main", light, overlay);
        if (fill > 0) {
            pose.pushPose();
            pose.translate(0, 1.25, 0);
            pose.scale(1, Math.min(1, fill), 1);
            pose.translate(0, -1.25, 0);
            model.renderPartColored(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE)), "Fluid",
                    LightTexture.FULL_BRIGHT, overlay, ((color >> 16) & 255) / 255F,
                    ((color >> 8) & 255) / 255F, (color & 255) / 255F, 1F);
            pose.popPose();
        }
        model.renderPartColored(pose, buffer.getBuffer(RenderType.entityTranslucent(WHITE)), "Glass",
                LightTexture.FULL_BRIGHT, overlay, 0.75F, 1F, 1F, 0.15F);
    }

    @Override public void render(@NotNull TileEntityMachineSolidifier tile, float partialTick,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        var facing = tile.getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
        float angle = switch (facing) {
            case NORTH -> 90F;
            case WEST -> 180F;
            case SOUTH -> 270F;
            default -> 0F;
        };
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(angle));
        renderModel(pose, buffer, light, overlay, (float) tile.tank.getFill() / tile.tank.getMaxFill(),
                tile.tank.getTankType().getColor());
        pose.popPose();
    }

    @Override public int getViewDistance() { return 256; }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineSolidifier tile) { return true; }
}
