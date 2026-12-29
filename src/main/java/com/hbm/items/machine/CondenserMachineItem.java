package com.hbm.items.machine;

import com.hbm.render.item.CondenserMachineItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import java.util.function.Consumer;

/** BlockItem with its own OBJ model in inventory, hand and item frames. */
public class CondenserMachineItem extends BlockItem {
    private final String modelName;

    public CondenserMachineItem(Block block, Properties properties, String modelName) {
        super(block, properties);
        this.modelName = modelName;
    }

    @Override public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CondenserMachineItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new CondenserMachineItemRenderer(modelName);
                return renderer;
            }
        });
    }
}
