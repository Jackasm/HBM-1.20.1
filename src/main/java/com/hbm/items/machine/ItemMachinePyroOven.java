package com.hbm.items.machine;

import com.hbm.render.item.PyroOvenItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class ItemMachinePyroOven  extends BlockItem {
    public ItemMachinePyroOven(Block block, Properties properties) {super(block, properties);}

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private PyroOvenItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new PyroOvenItemRenderer();
                return renderer;
            }
        });
    }
}
