package com.hbm.items.block;

import com.hbm.render.item.LaunchPadLargeItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/**
 * Предмет большой пусковой площадки: в инвентаре рисуется собственной OBJ-моделью,
 * а не плоской иконкой.
 */
public class ItemLaunchPadLarge extends BlockItem {

    public ItemLaunchPadLarge(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private LaunchPadLargeItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new LaunchPadLargeItemRenderer();
                }
                return this.renderer;
            }
        });
    }
}
