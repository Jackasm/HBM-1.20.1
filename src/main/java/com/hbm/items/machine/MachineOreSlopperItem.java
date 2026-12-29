package com.hbm.items.machine;

import com.hbm.render.item.MachineOreSlopperItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Block item for the Ore Slopper multiblock with its OBJ inventory renderer. */
public class MachineOreSlopperItem extends BlockItem {
    public MachineOreSlopperItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MachineOreSlopperItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new MachineOreSlopperItemRenderer();
                return renderer;
            }
        });
    }
}
