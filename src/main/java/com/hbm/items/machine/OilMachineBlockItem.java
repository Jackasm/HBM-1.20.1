package com.hbm.items.machine;

import com.hbm.render.item.OilMachineItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * One BlockItem implementation for the oil-industry OBJ multiblocks.
 * Models and textures are selected by machine type, not by creating one
 * almost-identical client renderer and item subclass for every machine.
 */
public class OilMachineBlockItem extends BlockItem {

    /**
     * Model-space bounds measured from the existing OBJ vertices. Keeping
     * the centers here allows tall machinery to fit into a 16x16 GUI slot
     * without editing the original models or their in-world rendering.
     */
    public enum Type {
        OIL_WELL(0, 4.875F, 0, 9.75F),
        PUMPJACK(0, 2.445F, -3, 7F),
        REFINERY(0, 4.75F, 0, 9.5F),
        HEPHAESTUS(-0.58F, 6, 0, 12F),
        CATALYTIC_CRACKER(0, 8, -0.5F, 16F),
        VACUUM_DISTILL(0, 4.5F, 0, 9F),
        HYDROTREATER(0, 3.5F, 0, 7F),
        CATALYTIC_REFORMER(0, 3.5F, 0, 7F),
        COMPRESSOR(0, 4.5F, 0, 9F);

        public final float centerX, centerY, centerZ, largestSpan;

        Type(float centerX, float centerY, float centerZ, float largestSpan) {
            this.centerX = centerX;
            this.centerY = centerY;
            this.centerZ = centerZ;
            this.largestSpan = largestSpan;
        }
    }

    private final Type type;

    public OilMachineBlockItem(Block block, Properties properties, Type type) {
        super(block, properties);
        this.type = type;
    }

    public Type machineType() {
        return type;
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private OilMachineItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new OilMachineItemRenderer();
                return renderer;
            }
        });
    }
}
