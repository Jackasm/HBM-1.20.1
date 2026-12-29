package com.hbm.client.tooltip;

import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.util.RefStrings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RefStrings.MODID, value = Dist.CLIENT)
public final class UpgradeSlotTooltips {
    private UpgradeSlotTooltips() {}

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || !(screen.getSlotUnderMouse() instanceof UpgradeTooltipSlot slot)
                || !slot.isActive() || slot.hasItem()) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        int maxWidth = Math.min(290, Math.max(1, screen.width - 30));
        var lines = slot.getEmptyTooltip(screen.getMenu().slots).stream()
                .flatMap(line -> font.split(line, maxWidth).stream())
                .toList();
        event.getGuiGraphics().renderTooltip(font, lines, event.getMouseX(), event.getMouseY());
    }
}
