package com.hbm.items.machine;

import com.hbm.render.item.PipeAnchorItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import java.util.function.Consumer;

/** Предмет анкера использует отдельный рендер без связей с миром. */
public class ItemPipeAnchor extends BlockItem {
    public ItemPipeAnchor(Block block, Properties properties) { super(block, properties); }

    @Override public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private PipeAnchorItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new PipeAnchorItemRenderer();
                return renderer;
            }
        });
    }
}
