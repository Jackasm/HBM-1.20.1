package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRockMill;
import com.hbm.inventory.recipes.RockMillRecipes;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;

public class GUIRockMill extends AbstractContainerScreen<ContainerRockMill> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_rockmill.png");

    private ChemicalPlantRecipeSelector selector;

    public GUIRockMill(ContainerRockMill menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 220;
        inventoryLabelY = 126;
    }

    @Override protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        if (selector != null) selector.init(minecraft, width, height);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (selector != null) return selector.mouseClicked(x, y, button);
        if (button == 0 && isHovering(7, 89, 18, 18, x, y)) {
            var mill = menu.mill();
            selector = new ChemicalPlantRecipeSelector(RockMillRecipes.INSTANCE.recipeOrderedList, mill.recipeId(),
                    ItemBlueprints.grabPool(menu.getSlot(1).getItem()), chosen -> {
                        if (chosen != null && !chosen.equals(mill.recipeId())) {
                            CompoundTag tag = new CompoundTag();
                            tag.putString("recipe", chosen);
                            PacketHandler.sendToServer(new NBTControlPacket(tag, mill.getBlockPos()));
                        }
                        selector = null;
                    });
            selector.init(minecraft, width, height);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        return selector != null ? selector.mouseReleased(x, y, button) : super.mouseReleased(x, y, button);
    }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return selector != null ? selector.mouseDragged(x, y, button, dx, dy) : super.mouseDragged(x, y, button, dx, dy);
    }
    @Override public boolean mouseScrolled(double x, double y, double delta) {
        return selector != null ? selector.mouseScrolled(x, y, delta) : super.mouseScrolled(x, y, delta);
    }
    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        return selector != null ? selector.keyPressed(key, scan, modifiers) : super.keyPressed(key, scan, modifiers);
    }
    @Override public boolean charTyped(char character, int modifiers) {
        return selector != null ? selector.charTyped(character, modifiers) : super.charTyped(character, modifiers);
    }

    @Override protected void containerTick() {
        super.containerTick();
        if (selector != null) selector.tick();
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        var mill = menu.mill();
        int energy = (int) (mill.getPower() * 71 / mill.getMaxPower());
        graphics.blit(TEXTURE, leftPos + 152, topPos + 89 - energy, 176, 71 - energy, 16, energy);
        var recipe = mill.recipe();
        if (recipe != null) {
            graphics.blit(TEXTURE, leftPos + 51, topPos + 85, mill.isRunning() ? 195 : 192, 0, 3, 6);
            if (mill.isRunning() || mill.getPower() >= recipe.power) {
                graphics.blit(TEXTURE, leftPos + 56, topPos + 85, mill.isRunning() ? 195 : 192, 0, 3, 6);
            }
            graphics.blit(TEXTURE, leftPos + 62, topPos + 90, 176, 71,
                    Math.min(70, 70 * mill.progress() / recipe.duration), 16);
            ChemicalPlantRecipeSelector.renderRecipeIcon(graphics, recipe, leftPos + 8, topPos + 90);
        }
        if (recipe == null) graphics.renderFakeItem(
                new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()),
                leftPos + 8, topPos + 90);
        mill.input().renderTank(graphics, leftPos + 8, topPos + 79, 52, 16, 1);
        mill.output().renderTank(graphics, leftPos + 80, topPos + 79, 52, 16, 1);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (selector != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 400);
            selector.render(graphics, mouseX, mouseY, partialTick);
            graphics.pose().popPose();
            return;
        }
        renderTooltip(graphics, mouseX, mouseY);
        var mill = menu.mill();
        mill.input().renderTankInfo(graphics, mouseX, mouseY, leftPos + 8, topPos + 63, 52, 16);
        mill.output().renderTankInfo(graphics, mouseX, mouseY, leftPos + 80, topPos + 63, 52, 16);
        if (isHovering(7, 89, 18, 18, mouseX, mouseY)) {
            var recipe = mill.recipe();
            if (recipe == null) graphics.renderTooltip(font, Component.translatable("gui.hbm.recipe_selector.title"), mouseX, mouseY);
            else graphics.renderTooltip(font, recipe.print(), Optional.empty(), mouseX, mouseY);
        }
    }
}
