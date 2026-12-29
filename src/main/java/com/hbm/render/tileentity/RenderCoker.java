package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachineCoker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class RenderCoker implements BlockEntityRenderer<TileEntityMachineCoker> {
    public RenderCoker(BlockEntityRendererProvider.Context ignored) {}

    @Override public void render(@NotNull TileEntityMachineCoker tile, float partialTicks,
            @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        HBMResourceManager.coker.renderAll(pose,
                buffer.getBuffer(RenderType.entityCutoutNoCull(HBMResourceManager.coker_tex)), light, overlay);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineCoker tile) { return true; }
    @Override public int getViewDistance() { return 256; }
}
