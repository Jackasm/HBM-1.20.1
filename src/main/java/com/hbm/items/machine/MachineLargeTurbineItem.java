package com.hbm.items.machine;

import com.hbm.render.item.LargeTurbineItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/** Собственный блок-предмет турбины с OBJ-рендером в инвентаре и в руках. */
public class MachineLargeTurbineItem extends BlockItem {
    public MachineLargeTurbineItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private LargeTurbineItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new LargeTurbineItemRenderer();
                return renderer;
            }
        });
    }
}
