package com.hbm.items.weapon;

import com.hbm.render.item.HIMARSAmmoItemRenderer;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

/** Sixfold standard rocket or single large HIMARS rocket. */
public class ItemAmmoHIMARS extends Item {
    private final ResourceLocation rocketTexture;
    private final boolean single;

    public ItemAmmoHIMARS(Properties properties, String textureName, boolean single) {
        super(properties.stacksTo(1));
        rocketTexture = ResLocation.ResLocation("textures/models/projectiles/" + textureName + ".png");
        this.single = single;
    }

    public ResourceLocation getRocketTexture() { return rocketTexture; }
    public boolean isSingle() { return single; }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private HIMARSAmmoItemRenderer renderer;
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new HIMARSAmmoItemRenderer();
                return renderer;
            }
        });
    }
}
