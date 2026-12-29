package com.hbm.items.machine;

import com.hbm.render.item.CraneDirectionalItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/** Placeable crane with a fixed-orientation inventory renderer. */
public class ItemCraneExtractor extends BlockItem {
    public ItemCraneExtractor(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CraneDirectionalItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new CraneDirectionalItemRenderer(CraneDirectionalItemRenderer.Kind.EXTRACTOR);
                return renderer;
            }
        });
    }
}
