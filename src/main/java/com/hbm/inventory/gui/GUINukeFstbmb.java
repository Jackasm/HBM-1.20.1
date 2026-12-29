package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeFstbmb;

import com.hbm.items.ModItems;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

public class GUINukeFstbmb extends AbstractContainerScreen<ContainerNukeFstbmb> {

    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/weapon/fstbmbSchematic.png");

    private EditBox seconds;
    private Button start;

    public GUINukeFstbmb(ContainerNukeFstbmb menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 222;
    }

    @Override
    protected void init() {
        super.init();
        seconds = new EditBox(font, leftPos + 94, topPos + 38, 29, 14,
                Component.translatable("gui.hbm.balefire.seconds"));
        seconds.setMaxLength(3);
        seconds.setFilter(value -> value.chars().allMatch(ch -> ch >= '0' && ch <= '9'));
        addRenderableWidget(seconds);
        start = addRenderableWidget(Button.builder(Component.translatable("gui.hbm.balefire.start"), button -> {
            String value = seconds.getValue();
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, value.isEmpty() ? 0 : Integer.parseInt(value));
            }
        }).bounds(leftPos + 127, topPos + 34, 43, 20).build());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        seconds.setEditable(!menu.isStarted());
        int duration = (menu.remainingTicks() + 19) / 20;
        seconds.setSuggestion(seconds.getValue().isEmpty() ? Integer.toString(duration) : null);
        start.active = menu.isReady() && !menu.isStarted()
                && (seconds.getValue().isEmpty() || Integer.parseInt(seconds.getValue()) > 0);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.getSlot(0).getItem().is(ModItems.EGG_BALEFIRE.get())) {
            graphics.blit(TEXTURE, leftPos + 19, topPos + 90, 176, 0, 30, 16);
        }
        var battery = menu.getSlot(1).getItem();
        if (battery.is(ModItems.BATTERY_SPARK.get()) || battery.is(ModItems.BATTERY_TRIXITE.get())) {
            int u = battery.is(ModItems.BATTERY_TRIXITE.get()) ? 194 : 176;
            graphics.blit(TEXTURE, leftPos + 88, topPos + 93, u, 16, 18, 10);
            int time = (menu.remainingTicks() + 19) / 20;
            String countdown = String.format(java.util.Locale.ROOT, "%02d:%02d", time / 60, time % 60);
            graphics.drawCenteredString(font, countdown, leftPos + 69, topPos + 95, 0xFF3333);
        }
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        String name = this.title.getString();
        graphics.drawString(this.font, name,
                this.imageWidth / 2 - this.font.width(name) / 2, 6, 4210752, false);
        graphics.drawString(this.font, Component.translatable("container.inventory"),
                8, this.imageHeight - 96 + 2, 4210752, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}