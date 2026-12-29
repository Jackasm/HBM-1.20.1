package com.hbm.items.machine;

import com.hbm.render.item.FrackingTowerItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

public class MachineFrackingTowerItem extends BlockItem {
    public MachineFrackingTowerItem(Block block, Properties properties) { super(block, properties); }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private final FrackingTowerItemRenderer renderer = new FrackingTowerItemRenderer();
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return renderer; }
        });
    }
}
