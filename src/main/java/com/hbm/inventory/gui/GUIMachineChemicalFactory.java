package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineChemicalFactory;
import com.hbm.tileentity.machine.TileEntityMachineChemicalFactory;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/** Панель химической фабрики: выбор, входы и прогресс серверного цикла. */
public class GUIMachineChemicalFactory extends AbstractContainerScreen<ContainerMachineChemicalFactory> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_chemical_factory.png");
    private final TileEntityMachineChemicalFactory machine;
    private ChemicalPlantRecipeSelector selector;
    private final GhostIngredientHints ghostHints = new GhostIngredientHints();

    public GhostIngredientHints.Hint getGhostIngredientAt(double mouseX, double mouseY) {
        return selector == null && menu.getCarried().isEmpty()
                ? ghostHints.getAt(mouseX, mouseY) : null;
    }
    public GUIMachineChemicalFactory(ContainerMachineChemicalFactory menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        machine = menu.getMachine(); imageWidth = 248; imageHeight = 216;
        inventoryLabelY = 122;
    }
    @Override protected void init() {
        super.init();
        if (selector != null) selector.init(minecraft, width, height);
    }
    private void openSelector(int index) {
        String pool = com.hbm.items.machine.ItemBlueprints.grabPool(machine.getItem(4 + index * 7));
        selector = new ChemicalPlantRecipeSelector(
                com.hbm.inventory.recipes.ChemicalPlantRecipes.INSTANCE.recipeOrderedList,
                machine.core.lines[index].selectedRecipe, pool, chosen -> {
            selector = null;
            if (!chosen.equals(machine.core.lines[index].selectedRecipe)) {
                var data = new net.minecraft.nbt.CompoundTag(); data.putInt("index", index); data.putString("selection", chosen);
                com.hbm.network.PacketHandler.sendToServer(new com.hbm.network.server.NBTControlPacket(data, machine.getBlockPos()));
            }
        });
        selector.init(minecraft, width, height);
    }
    @Override protected void containerTick() { super.containerTick(); if (selector != null) selector.tick(); }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (selector != null) return selector.mouseClicked(x, y, button);
        if (button == 0) for (int i = 0; i < 4; i++) if (isHovering(74, 19 + i * 22, 18, 18, x, y)) { openSelector(i); return true; }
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
    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ghostHints.clear();
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, 248, 116);
        graphics.blit(TEXTURE, leftPos + 18, topPos + 116, 18, 116, 230, 100);
        int power = (int) (68D * machine.getPower() / Math.max(1, machine.getMaxPower()));
        if (power > 0) graphics.blit(TEXTURE, leftPos + 224, topPos + 86 - power, 0, 184 - power, 16, power);
        for (int i = 0; i < 4; i++) {
            int y = i * 22;
            var line = machine.core.lines[i];
            var recipe = line.getRecipe();
            if (recipe != null) {
                int progress = (int)Math.min(22, Math.ceil(22D * line.progress / Math.max(1, recipe.duration)));
                if (progress > 0) graphics.blit(TEXTURE, leftPos + 113, topPos + 29 + y, 0, 216, progress, 6);
                graphics.blit(TEXTURE, leftPos + 113, topPos + 21 + y, line.didProcess ? 4 : 0, 222, 4, 4);
                if (line.didProcess || machine.getPower() >= recipe.power && machine.core.canCool())
                    graphics.blit(TEXTURE, leftPos + 121, topPos + 21 + y, line.didProcess ? 4 : 0, 222, 4, 4);
                ChemicalPlantRecipeSelector.renderRecipeIcon(graphics, recipe, leftPos + 75, topPos + 20 + y);
                if (recipe.inputItem != null) for (int j = 0; j < Math.min(3, recipe.inputItem.length); j++)
                    renderGhost(graphics, menu.getSlot(5 + i * 7 + j), recipe.inputItem[j].extractForCyclingDisplay(20));
            } else graphics.renderFakeItem(new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()), leftPos + 75, topPos + 20 + y);
            for (int j = 0; j < 3; j++) {
                line.inputTanks[j].renderTank(graphics, leftPos + 60 + j * 5, topPos + 36 + y, 3, 16, 0);
                line.outputTanks[j].renderTank(graphics, leftPos + 189 + j * 5, topPos + 36 + y, 3, 16, 0);
            }
        }
        machine.core.water.renderTank(graphics, leftPos + 224, topPos + 177, 7, 52, 0);
        machine.core.lps.renderTank(graphics, leftPos + 233, topPos + 177, 7, 52, 0);
    }
    private void renderGhost(GuiGraphics graphics, net.minecraft.world.inventory.Slot slot, net.minecraft.world.item.ItemStack stack) {
        if (slot.hasItem()) return;
        ghostHints.add(slot, stack, leftPos, topPos);
        graphics.renderFakeItem(stack, leftPos + slot.x, topPos + slot.y);
        graphics.renderItemDecorations(font, stack, leftPos + slot.x, topPos + slot.y);
        // Плашка поверх модели предмета и числа, а не под ними.
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 300);
        graphics.fill(leftPos + slot.x, topPos + slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, 0xB0C6C6C6);
        graphics.pose().popPose();
    }
    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int x, int y) {
        graphics.drawString(font, title, 106 - font.width(title) / 2, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 26, inventoryLabelY, 0x404040, false);
    }
    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (selector != null) {
            graphics.pose().pushPose(); graphics.pose().translate(0, 0, 400);
            selector.render(graphics, mouseX, mouseY, partialTick); graphics.pose().popPose(); return;
        }
        var ghost = getGhostIngredientAt(mouseX, mouseY);
        if (ghost != null) {
            graphics.renderTooltip(font, ghost.stack(), mouseX, mouseY);
            return;
        }
        renderTooltip(graphics, mouseX, mouseY);
        for (int i = 0; i < 4; i++) {
            int y = i * 22;
            var line = machine.core.lines[i];
            for (int j = 0; j < 3; j++) {
                line.inputTanks[j].renderTankInfo(graphics, mouseX, mouseY, leftPos + 60 + j * 5, topPos + 20 + y, 3, 16);
                line.outputTanks[j].renderTankInfo(graphics, mouseX, mouseY, leftPos + 189 + j * 5, topPos + 20 + y, 3, 16);
            }
            if (isHovering(74, 19 + y, 18, 18, mouseX, mouseY)) {
                var recipe = line.getRecipe();
                if (recipe == null) graphics.renderTooltip(font, Component.translatable("gui.hbm.chemical_plant.select"), mouseX, mouseY);
                else graphics.renderTooltip(font, recipe.print(), java.util.Optional.empty(), mouseX, mouseY);
            }
        }
        machine.core.water.renderTankInfo(graphics, mouseX, mouseY, leftPos + 224, topPos + 125, 7, 52);
        machine.core.lps.renderTankInfo(graphics, mouseX, mouseY, leftPos + 233, topPos + 125, 7, 52);
        if (isHovering(224, 18, 16, 68, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(machine.getPower() + " / " + machine.getMaxPower() + " HE"), mouseX, mouseY);
    }
}
