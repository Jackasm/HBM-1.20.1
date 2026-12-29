package com.hbm.items.machine;

import com.hbm.render.item.MachinePrecAssItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

/** Precision assembler block item with its dedicated OBJ texture. */
public class MachinePrecAssItem extends BlockItem {
    public MachinePrecAssItem(Block block, Properties properties) { super(block, properties); }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MachinePrecAssItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new MachinePrecAssItemRenderer();
                return renderer;
            }
        });
    }
}
