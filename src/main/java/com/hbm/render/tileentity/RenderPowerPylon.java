package com.hbm.render.tileentity;

import com.hbm.blocks.network.PowerPylon;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.network.TileEntityPowerPylon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import static com.hbm.util.ResLocation.ResLocation;

public final class RenderPowerPylon extends RenderPylonBase<TileEntityPowerPylon> {
    private static final ResourceLocation WOOD = ResLocation("textures/block/network/pylon.png");
    private static final ResourceLocation STEEL = ResLocation("textures/block/network/pylon_steel.png");
    private static final ResourceLocation MEDIUM_WOOD = ResLocation("textures/block/network/pylon_medium.png");
    private static final ResourceLocation MEDIUM_STEEL = ResLocation("textures/block/network/pylon_medium_steel.png");

    public RenderPowerPylon(BlockEntityRendererProvider.Context context) { super(context); }

    public static void draw(PowerPylon block, HFRWavefrontObject model, PoseStack pose,
                            MultiBufferSource buffer, int light, int overlay) {
        ResourceLocation texture = block.medium() ? (block.steel() ? MEDIUM_STEEL : MEDIUM_WOOD)
                : (block.steel() ? STEEL : WOOD);
        var vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        model.renderPart(pose, vertices, !block.medium() && block.steel() ? "Pylon_steel" : "Pylon", light, overlay);
        if (block.transformer()) model.renderPart(pose, vertices, "Transformer", light, overlay);
    }

    @Override public int getViewDistance() { return 112; }

    @Override public void render(TileEntityPowerPylon pylon, float partialTick, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay) {
        PowerPylon block = pylon.pylon();
        var model = HBMResourceManager.getModel(block.medium() ? "models/block/network/pylon_medium.obj"
                : "models/block/network/pylon.obj");
        if (model == null) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        if (block.medium()) pose.mulPose(Axis.YP.rotationDegrees(-pylon.crossarm().toYRot()));
        draw(block, model, pose, buffer, light, overlay);
        pose.popPose();
        renderLinesGeneric(pylon, partialTick, pose, buffer, light, overlay);
    }
}
