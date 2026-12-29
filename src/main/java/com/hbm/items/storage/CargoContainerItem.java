package com.hbm.items.storage;

import com.hbm.render.item.CargoContainerItemRenderer;
import com.hbm_addons.config.AddonConfig;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class CargoContainerItem extends BlockItem {

    public CargoContainerItem(Block block, Properties properties) {
        super(block, properties);
    }

    // При отключении не создаём новые контейнеры, но оставляем доступ к уже размещённым.
    @Override
    public InteractionResult place(BlockPlaceContext context) {
        if (!AddonConfig.enableCargoContainers) return InteractionResult.FAIL;
        return super.place(context);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CargoContainerItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new CargoContainerItemRenderer();
                }
                return this.renderer;
            }
        });
    }
}