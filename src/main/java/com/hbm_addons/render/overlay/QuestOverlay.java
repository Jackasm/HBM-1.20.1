package com.hbm_addons.render.overlay;

import com.hbm.render.overlay.*;
import com.hbm_addons.client.IntroClientState;
import com.hbm_addons.config.AddonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/** Пятисекундная подсказка единственного стартового задания. */
public final class QuestOverlay implements IOverlayProvider {
    private static boolean temporaryVisible;
    private static long startedAt;
    private static int duration;

    public static void showTemporary(int durationMs) {
        temporaryVisible = true;
        startedAt = System.currentTimeMillis();
        duration = durationMs;
    }

    private static boolean visible() {
        if (!temporaryVisible) return false;
        if (System.currentTimeMillis() - startedAt >= duration) {
            temporaryVisible = false;
            return false;
        }
        return true;
    }

    private static int opacity() {
        long remaining = duration - (System.currentTimeMillis() - startedAt);
        return (int) Math.min(255, Math.max(0, remaining * 255 / 1000));
    }

    @Override
    public boolean shouldRender(OverlayContext context) {
        return AddonConfig.enableQuests && AddonConfig.enableQuestOverlay
                && context.mc().player != null && visible();
    }

    @Override
    public List<OverlaySection> getSections(OverlayContext context) {
        Player player = context.mc().player;
        if (player == null || !visible()) return List.of();
        OverlaySection section = new OverlaySection(OverlaySection.Type.QUEST);
        section.setAlpha(opacity());
        if (IntroClientState.found()) {
            section.addLine(Component.translatable(IntroClientState.hasTerminal()
                    ? "hbm.intro.terminal.title" : "hbm.intro.note.title")
                    .withStyle(IntroClientState.hasTerminal() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
            section.addLine(IntroClientState.objective().copy()
                    .withStyle(IntroClientState.hasTerminal() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        } else if (IntroClientState.isActive()) {
            section.addLine(Component.translatable("hbm.intro.quest.title")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            section.addLine(Component.translatable("hbm.intro.quest.desc").withStyle(ChatFormatting.GRAY));
            BlockPos pos = IntroClientState.landing();
            if (pos != null) {
                section.addLine(Component.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ())
                        .withStyle(ChatFormatting.YELLOW));
            }
        } else if (IntroClientState.isLost()) {
            section.addLine(Component.translatable("hbm.intro.note.lost").withStyle(ChatFormatting.YELLOW));
        } else {
            section.addLine(Component.translatable("hbm.intro.quest.none").withStyle(ChatFormatting.GRAY));
        }
        List<OverlaySection> sections = new ArrayList<>();
        sections.add(section);
        return sections;
    }
}
