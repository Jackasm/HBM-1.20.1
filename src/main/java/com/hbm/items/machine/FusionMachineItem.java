package com.hbm.items.machine;
import com.hbm.render.item.FusionMachineItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;
public final class FusionMachineItem extends BlockItem {
    private final String model, texture;
    private final float scale;
    public FusionMachineItem(Block block, Properties properties,String model,String texture,float scale) {
        super(block,properties);this.model=model;this.texture=texture;this.scale=scale;
    }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private FusionMachineItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if(renderer==null)renderer=new FusionMachineItemRenderer(model,texture,scale);
                return renderer;
            }
        });
    }
}
