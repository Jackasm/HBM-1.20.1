package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachineFrackingTower;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class RenderFrackingTower implements BlockEntityRenderer<TileEntityMachineFrackingTower> {
    public RenderFrackingTower(BlockEntityRendererProvider.Context context) {}

    @Override public void render(@NotNull TileEntityMachineFrackingTower tile, float partialTicks,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        HBMResourceManager.fracking_tower.renderAll(pose, buffer,
                HBMResourceManager.fracking_tower_tex, light, overlay);
        pose.translate(0, 0.5, 0);
        for (String group : new String[]{"pX", "nX", "pZ", "nZ"})
            HBMResourceManager.fracking_pipe.renderPart(pose, buffer, group,
                    HBMResourceManager.fracking_pipe_tex, light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineFrackingTower tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
