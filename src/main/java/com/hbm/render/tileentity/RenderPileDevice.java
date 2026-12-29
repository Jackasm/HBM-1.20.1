package com.hbm.render.tileentity;

import com.hbm.blocks.machine.pile.BlockPileDevice;
import com.hbm.blocks.machine.pile.PileDeviceKind;
import com.hbm.tileentity.machine.pile.TileEntityPileControl;
import com.hbm.tileentity.machine.pile.TileEntityPileDeviceBase;
import com.hbm.tileentity.machine.pile.TileEntityPileLoader;
import com.hbm.tileentity.machine.pile.TileEntityPileVent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Общий рендер трёх устройств с их собственными анимациями. */
@OnlyIn(Dist.CLIENT)
public class RenderPileDevice<T extends TileEntityPileDeviceBase> implements BlockEntityRenderer<T> {
    private final PileDeviceKind kind;

    public RenderPileDevice(PileDeviceKind kind) {
        this.kind = kind;
    }

    @Override
    public void render(T tile, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        if (!PileDeviceVisuals.hasAssets(kind)) {
            PileDeviceVisuals.renderFallback(pose, buffer, light, overlay);
            return;
        }

        float progress = 0;
        boolean rodPresent = false;
        if (tile instanceof TileEntityPileLoader loader) {
            progress = loader.getPistonProgress(partialTick);
            rodPresent = !loader.getVisibleRod().isEmpty();
        } else if (tile instanceof TileEntityPileVent vent) {
            progress = Mth.lerp(partialTick, vent.lastFan, vent.fan);
        } else if (tile instanceof TileEntityPileControl control) {
            progress = (float) control.getExtraction(partialTick);
        }

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(PileDeviceVisuals.rotation(
                tile.getBlockState().getValue(BlockPileDevice.FACING))));
        PileDeviceVisuals.renderWorld(kind, pose, buffer, light, overlay, progress, rodPresent);
        pose.popPose();
    }

    // Выдвинутый стержень может выходить за пределы куба устройства.
    @Override
    public boolean shouldRenderOffScreen(T tile) { return kind == PileDeviceKind.CONTROL; }
}
