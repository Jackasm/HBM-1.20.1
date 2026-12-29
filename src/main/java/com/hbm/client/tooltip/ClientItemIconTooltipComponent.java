package com.hbm.client.tooltip;

import com.hbm.inventory.tooltip.ItemIconTooltipComponent;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "hbm", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientItemIconTooltipComponent implements ClientTooltipComponent {
    private static final int ICON_SIZE = 12;
    private static final int GAP = 3;
    private final ItemIconTooltipComponent data;

    public ClientItemIconTooltipComponent(ItemIconTooltipComponent data) {
        this.data = data;
    }

    @SubscribeEvent
    public static void register(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ItemIconTooltipComponent.class, ClientItemIconTooltipComponent::new);
    }

    @Override public int getHeight() { return ICON_SIZE + 2; }

    @Override public int getWidth(Font font) {
        return ICON_SIZE + GAP + font.width(data.label());
    }

    @Override public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(x, y, 0);
            graphics.pose().scale(ICON_SIZE / 16F, ICON_SIZE / 16F, 1F);
            graphics.renderItem(data.icon(), 0, 0);
        } finally {
            graphics.pose().popPose();
        }
        graphics.drawString(font, data.label(), x + ICON_SIZE + GAP,
                y + (ICON_SIZE - font.lineHeight) / 2, 0xFFFFFF, true);
    }
}
