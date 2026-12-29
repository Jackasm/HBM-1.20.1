package com.hbm.items.machine;

import com.hbm.render.item.RadarLargeItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/** Собственный блок-предмет большого радара с OBJ-рендером в инвентаре и в руках. */
public class MachineRadarLargeItem extends BlockItem {
    public MachineRadarLargeItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private RadarLargeItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new RadarLargeItemRenderer();
                return renderer;
            }
        });
    }
}
