package com.hbm.items.machine;

import com.hbm.blocks.turret.StandardTurretBlock;
import com.hbm.items.ModItems;
import com.hbm.render.tileentity.RenderStandardTurret;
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

public class StandardTurretItem extends BlockItem {
    public StandardTurretItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    var client = Minecraft.getInstance();
                    renderer = new BlockEntityWithoutLevelRenderer(client.getBlockEntityRenderDispatcher(), client.getEntityModels()) {
                        @Override
                        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                                 MultiBufferSource buffers, int light, int overlay) {
                            var type = ((StandardTurretBlock) getBlock()).turret;
                            pose.pushPose();
                            float scale = 0.22F;
                            if (stack.getItem() == ModItems.TURRET_ARTY.get().asItem() ||
                                    stack.getItem() == ModItems.TURRET_HIMARS.get().asItem()) scale *= 0.5F;
                            pose.translate(0.5, 0.25, 0.5);
                            pose.scale(scale, scale, scale);
                            pose.mulPose(Axis.XP.rotationDegrees(20));
                            pose.mulPose(Axis.YP.rotationDegrees(45));
                            RenderStandardTurret.renderModel(type, pose, buffers, light, overlay, 0, 0, 0, 17);
                            pose.popPose();
                        }
                    };
                }
                return renderer;
            }
        });
    }
}
