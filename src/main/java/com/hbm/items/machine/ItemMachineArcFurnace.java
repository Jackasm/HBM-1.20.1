package com.hbm.items.machine;

import com.hbm.render.item.ArcFurnaceItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/** Предмет большой дуговой печи с отдельным рендером OBJ-модели. */
public class ItemMachineArcFurnace extends BlockItem {

    public ItemMachineArcFurnace(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ArcFurnaceItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ArcFurnaceItemRenderer();
                return renderer;
            }
        });
    }
}
