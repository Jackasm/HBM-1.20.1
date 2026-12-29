package com.hbm.items.machine;

import com.hbm.render.item.CompressorCompactItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

public class MachineCompressorCompactItem extends BlockItem {
    public MachineCompressorCompactItem(Block block, Properties properties) { super(block, properties); }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private final CompressorCompactItemRenderer renderer = new CompressorCompactItemRenderer();
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return renderer; }
        });
    }
}
