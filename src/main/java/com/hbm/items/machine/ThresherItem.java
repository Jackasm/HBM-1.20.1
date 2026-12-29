package com.hbm.items.machine;

import com.hbm.render.tileentity.ThresherRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public final class ThresherItem extends BlockItem {
    public ThresherItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    Minecraft client = Minecraft.getInstance();
                    renderer = new BlockEntityWithoutLevelRenderer(client.getBlockEntityRenderDispatcher(), client.getEntityModels()) {
                        @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                                           MultiBufferSource buffer, int light, int overlay) {
                            pose.pushPose();
                            pose.translate(0.28, 0.26, 0.5);
                            float scale = context == ItemDisplayContext.GUI ? 0.16F : 0.23F;
                            pose.scale(scale, scale, scale);
                            pose.mulPose(Axis.XP.rotationDegrees(18));
                            pose.mulPose(Axis.YN.rotationDegrees(70));
                            pose.translate(0, -1, 1);
                            ThresherRenderer.renderModel(pose, buffer, 82.5F, 0, 0, light, overlay);
                            pose.popPose();
                        }
                    };
                }
                return renderer;
            }
        });
    }
}
