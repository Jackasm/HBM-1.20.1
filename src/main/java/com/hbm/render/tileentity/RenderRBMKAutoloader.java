package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKFuelInventory;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public final class RenderRBMKAutoloader implements BlockEntityRenderer<TileEntityRBMKColumn> {
    public RenderRBMKAutoloader(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(@NotNull TileEntityRBMKColumn column, float partialTick, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (!(column instanceof TileEntityRBMKFuelInventory loader) || !loader.isAutoloader()) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        HBMResourceManager.rbmk_autoloader.renderPart(pose, buffer, "Base",
                HBMResourceManager.rbmk_autoloader_tex, light, overlay);
        pose.translate(0, 4 * (1 - loader.pistonPosition(partialTick)), 0);
        HBMResourceManager.rbmk_autoloader.renderPart(pose, buffer, "Piston",
                HBMResourceManager.rbmk_autoloader_tex, light, overlay);
        pose.popPose();
    }
}
