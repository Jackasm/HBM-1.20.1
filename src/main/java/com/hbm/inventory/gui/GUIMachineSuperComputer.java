package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineSuperComputer;
import com.hbm.tileentity.machine.TileEntityMachineSuperComputer;
import com.hbm.util.RefStrings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

/** SuperComputer screen; uses the original SuperComputer 176x211 layout and slot positions. */
public class GUIMachineSuperComputer extends AbstractContainerScreen<ContainerMachineSuperComputer> {
    private static final ResourceLocation TEXTURE =
            ResLocation(RefStrings.MODID, "textures/gui/processing/gui_supercomputer.png");
    private final TileEntityMachineSuperComputer machine;
    private ChemicalPlantRecipeSelector selector;

    public GUIMachineSuperComputer(ContainerMachineSuperComputer menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        machine = menu.machine;
        imageWidth = 176;
        imageHeight = 211;
    }

    @Override protected void init() {
        super.init();
        if (selector != null) selector.init(minecraft, width, height);
    }
    private void openSelector() {
        String pool = com.hbm.items.machine.ItemBlueprints.grabPool(machine.inventory.getStackInSlot(1));
        selector = new ChemicalPlantRecipeSelector(
                com.hbm.inventory.recipes.SuperComputerRecipes.INSTANCE.recipeOrderedList,
                machine.selectedRecipe, pool, chosen -> {
            selector = null;
            if (!chosen.equals(machine.selectedRecipe)) {
                var data = new net.minecraft.nbt.CompoundTag(); data.putString("recipe", chosen);
                com.hbm.network.PacketHandler.sendToServer(new com.hbm.network.server.NBTControlPacket(data, machine.getBlockPos()));
            }
        });
        selector.init(minecraft, width, height);
    }
    @Override protected void containerTick() { super.containerTick(); if (selector != null) selector.tick(); }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (selector != null) return selector.mouseClicked(x, y, button);
        if (button == 0 && isHovering(7, 80, 18, 18, x, y)) { openSelector(); return true; }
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
    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (selector != null) {
            graphics.pose().pushPose(); graphics.pose().translate(0, 0, 400);
            selector.render(graphics, mouseX, mouseY, partialTick); graphics.pose().popPose(); return;
        }
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(7, 80, 18, 18, mouseX, mouseY)) {
            var recipe = machine.getRecipe();
            if (recipe == null) graphics.renderTooltip(font, Component.translatable("gui.hbm.assembly_machine.select"), mouseX, mouseY);
            else graphics.renderTooltip(font, recipe.print(), java.util.Optional.empty(), mouseX, mouseY);
        }
        machine.inputTanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + 8, topPos + 54, 52, 16);
        machine.outputTanks[0].renderTankInfo(graphics, mouseX, mouseY, leftPos + 80, topPos + 54, 52, 16);
        if (mouseX >= leftPos + 152 && mouseX < leftPos + 168 &&
                mouseY >= topPos + 18 && mouseY < topPos + 79) {
            graphics.renderTooltip(font, Component.literal(menu.getSyncedPower() + " / " + menu.getSyncedMaxPower() + " HE"), mouseX, mouseY);
        }
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 70 - font.width(title) / 2, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 8, 117, 0x404040, false);
    }

    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        long capacity = menu.getSyncedMaxPower();
        int energy = capacity > 0 ? (int) Math.min(61, (double) menu.getSyncedPower() * 61 / capacity) : 0;
        if (energy > 0) graphics.blit(TEXTURE, leftPos + 152, topPos + 79 - energy, 176, 61 - energy, 16, energy);
        machine.inputTanks[0].renderTank(graphics, leftPos + 8, topPos + 70, 52, 16, 1);
        machine.outputTanks[0].renderTank(graphics, leftPos + 80, topPos + 70, 52, 16, 1);
        int progress = (int) Math.ceil(70D * menu.getProgressPermille() / 1000D);
        if (progress > 0) graphics.blit(TEXTURE, leftPos + 62, topPos + 81, 176, 61, progress, 16);
        var recipe = machine.getRecipe();
        if (menu.isProcessing() || recipe != null)
            graphics.blit(TEXTURE, leftPos + 51, topPos + 76, menu.isProcessing() ? 195 : 192, 0, 3, 6);
        if (menu.isProcessing() || (recipe != null && menu.getSyncedPower() >= recipe.power))
            graphics.blit(TEXTURE, leftPos + 56, topPos + 76, menu.isProcessing() ? 195 : 192, 0, 3, 6);
        if (recipe == null)
            graphics.renderFakeItem(new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()), leftPos + 8, topPos + 81);
        else {
            ChemicalPlantRecipeSelector.renderRecipeIcon(graphics, recipe, leftPos + 8, topPos + 81);
            if (recipe.inputItem != null) for (int i = 0; i < Math.min(3, recipe.inputItem.length); i++) {
                var slot = menu.getSlot(2 + i);
                if (slot.hasItem() || recipe.inputItem[i] == null) continue;
                var stack = recipe.inputItem[i].extractForCyclingDisplay(20);
                graphics.renderFakeItem(stack, leftPos + slot.x, topPos + slot.y);
                graphics.renderItemDecorations(font, stack, leftPos + slot.x, topPos + slot.y);
                graphics.fill(leftPos + slot.x, topPos + slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, 0x88C6C6C6);
            }
        }
    }
}
