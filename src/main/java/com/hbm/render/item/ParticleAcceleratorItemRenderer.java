package com.hbm.render.item;

import com.hbm.blocks.machine.albion.BlockParticleAccelerator;
import com.hbm.render.tileentity.RenderParticleAccelerator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ParticleAcceleratorItemRenderer extends BlockEntityWithoutLevelRenderer {
    public ParticleAcceleratorItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                             @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                             int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem item)
                || !(item.getBlock() instanceof BlockParticleAccelerator block)) return;
        var module = block.getModule();
        float scale = switch (module) {
            case BEAMLINE -> 0.30F;
            case SOURCE, RFC -> 0.12F;
            case QUADRUPOLE, DIPOLE -> 0.26F;
            case DETECTOR -> 0.10F;
        };
        pose.pushPose();
        try {
            pose.translate(0.5D, 0.5D, 0.5D);
            switch (context) {
                case GUI -> {
                    pose.mulPose(Axis.XP.rotationDegrees(25F));
                    pose.mulPose(Axis.YP.rotationDegrees(45F));
                }
                case GROUND -> scale *= 0.8F;
                case FIXED -> {}
                default -> {
                    pose.mulPose(Axis.YP.rotationDegrees(45F));
                    scale *= 0.85F;
                }
            }
            pose.scale(scale, scale, scale);
            if (module != BlockParticleAccelerator.Module.DIPOLE)
                pose.mulPose(Axis.YP.rotationDegrees(90F));
            pose.translate(0D, -block.getHeightOffset() - 0.5D, 0D);
            RenderParticleAccelerator.renderModel(module, false, 0F, pose, buffer, light, overlay);
        } finally {
            pose.popPose();
        }
    }
}
