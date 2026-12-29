package com.hbm.items.machine;

import com.hbm.render.item.ChungusItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import java.util.function.Consumer;

/** Block item with Leviathan OBJ renderer. */
public class MachineChungusItem extends BlockItem {
    public MachineChungusItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ChungusItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ChungusItemRenderer();
                return renderer;
            }
        });
    }
}
