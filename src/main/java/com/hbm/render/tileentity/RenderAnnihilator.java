package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityAnnihilator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderAnnihilator implements BlockEntityRenderer<TileEntityAnnihilator> {

    public static final ResourceLocation BELT = ResLocation("textures/block/machines/annihilator_belt.png");
    private static final ResourceLocation TEXTURE = ResLocation("textures/block/machines/annihilator.png");
    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(ResLocation("models/block/machines/annihilator.obj"));

    public RenderAnnihilator(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityAnnihilator machine, float partialTick, PoseStack pose, MultiBufferSource buffer,
                       int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270 - machine.getBlockState().getValue(BlockDummyable.FACING).toYRot()));
        MODEL.renderPart(pose, buffer, "Annihilator", TEXTURE, light, overlay);
        MODEL.renderPart(pose, buffer, "Belt", BELT, light, overlay);
        pose.translate(0, 1.75, 0);
        if (machine.getLevel() != null) {
            pose.mulPose(Axis.ZN.rotationDegrees(((machine.getLevel().getGameTime() % 48) + partialTick) * 7.5F));
        }
        pose.translate(0, -1.75, 0);
        MODEL.renderPart(pose, buffer, "Roller", TEXTURE, light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(TileEntityAnnihilator machine) { return true; }
}
