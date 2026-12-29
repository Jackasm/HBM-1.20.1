package com.hbm_addons.inventory.gui;

import com.hbm_addons.client.IntroClientState;
import com.hbm.util.ResLocation;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Бумажное представление общих заданий при отсутствии или недоступности устройства.
 */
public final class IntroNoteScreen extends Screen {
    private static final ResourceLocation NOTE = ResLocation.ResLocation("textures/gui/addons/intro_note.png");

    public IntroNoteScreen() {
        super(Component.translatable("hbm.intro.quest.title"));
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        renderNote(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderNote(GuiGraphics graphics) {
        int scale = Math.max(1, Math.min(3, Math.min(width / 64, height / 96)));
        int paperWidth = 64 * scale;
        int paperHeight = 96 * scale;
        int left = (width - paperWidth) / 2;
        int top = (height - paperHeight) / 2;

        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.blit(NOTE, 0, 0, 0, 0, 64, 96, 64, 96);
        graphics.pose().popPose();

        int x = left + 10 * scale;
        int y = top + 13 * scale;
        int textWidth = paperWidth - 20 * scale;
        graphics.drawString(font, Component.translatable("hbm.intro.note.title").withStyle(ChatFormatting.DARK_GRAY),
                x, y, 0x4C3929, false);
        y += 15;
        List<FormattedCharSequence> lines = font.split(IntroClientState.objective().copy()
                .withStyle(ChatFormatting.ITALIC), textWidth);
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, x, y, 0x493526, false);
            y += 11;
        }

        BlockPos landing = IntroClientState.landing();
        if (landing != null && !IntroClientState.isLost() && !IntroClientState.found()) {
            y += 6;
            graphics.drawString(font, Component.translatable("hbm.intro.note.coordinates"),
                    x, y, 0x4C3929, false);
            y += 13;
            graphics.drawString(font, landing.getX() + " / " + landing.getY() + " / " + landing.getZ(),
                    x, y, 0x53361F, false);
        }
        graphics.drawString(font, Component.translatable("hbm.intro.note.dimension"),
                x, top + paperHeight - 27, 0x493526, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
