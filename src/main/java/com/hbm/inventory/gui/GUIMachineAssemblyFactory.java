package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineAssemblyFactory;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/** Панель сборочной машины: выбор, входы и прогресс серверного цикла. */
public class GUIMachineAssemblyFactory extends AbstractContainerScreen<ContainerMachineAssemblyFactory> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_assembly_factory.png");
    private final TileEntityMachineAssemblyFactory machine;
    private ChemicalPlantRecipeSelector selector;
    private final GhostIngredientHints ghostHints = new GhostIngredientHints();

    public GhostIngredientHints.Hint getGhostIngredientAt(double mouseX, double mouseY) {
        return selector == null && menu.getCarried().isEmpty()
                ? ghostHints.getAt(mouseX, mouseY) : null;
    }
    public GUIMachineAssemblyFactory(ContainerMachineAssemblyFactory menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        machine = menu.getMachine(); imageWidth = 256; imageHeight = 240;
        inventoryLabelY = 146;
    }
    @Override protected void init() {
        super.init();
        if (selector != null) selector.init(minecraft, width, height);
    }
    private void openSelector(int index) {
        String pool = com.hbm.items.machine.ItemBlueprints.grabPool(machine.getItem(4 + index * 14));
        selector = new ChemicalPlantRecipeSelector(
                com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.recipeOrderedList,
                machine.core.lines[index].selectedRecipe, pool, true, chosen -> {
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
        if (button == 0) for (int i = 0; i < 4; i++) if (isHovering(6 + i % 2 * 109, 53 + i / 2 * 56, 18, 18, x, y)) { openSelector(i); return true; }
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
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, 256, 140);
        graphics.blit(TEXTURE, leftPos + 25, topPos + 140, 25, 140, 231, 100);
        int power = (int) (92D * machine.getPower() / Math.max(1, machine.getMaxPower()));
        if (power > 0) graphics.blit(TEXTURE, leftPos + 234, topPos + 110 - power, 0, 232 - power, 16, power);
        for (int i = 0; i < 4; i++) {
            int x = i % 2 * 109, y = i / 2 * 56;
            var line = machine.core.lines[i];
            var recipe = line.getRecipe();
            if (recipe != null) {
                int progress = (int)Math.min(37, Math.ceil(37D * line.progress / Math.max(1, recipe.duration)));
                if (progress > 0) graphics.blit(TEXTURE, leftPos + 45 + x, topPos + 63 + y, 0, 240, progress, 6);
                graphics.blit(TEXTURE, leftPos + 45 + x, topPos + 55 + y, line.didProcess ? 4 : 0, 236, 4, 4);
                if (line.didProcess || machine.getPower() >= recipe.power && machine.core.canCool())
                    graphics.blit(TEXTURE, leftPos + 53 + x, topPos + 55 + y, line.didProcess ? 4 : 0, 236, 4, 4);
                ChemicalPlantRecipeSelector.renderRecipeIcon(graphics, recipe, leftPos + 7 + x, topPos + 54 + y);
                if (recipe.inputItem != null) for (int j = 0; j < Math.min(12, recipe.inputItem.length); j++)
                    renderGhost(graphics, menu.getSlot(5 + i * 14 + j), recipe.inputItem[j].extractForCyclingDisplay(20));
            } else graphics.renderFakeItem(new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()), leftPos + 7 + x, topPos + 54 + y);
            line.inputTank.renderTank(graphics, leftPos + 105 + x, topPos + 52 + y, 5, 32, 0);
            line.outputTank.renderTank(graphics, leftPos + 105 + x, topPos + 70 + y, 5, 16, 0);
        }
        machine.core.water.renderTank(graphics, leftPos + 232, topPos + 201, 7, 52, 0);
        machine.core.lps.renderTank(graphics, leftPos + 241, topPos + 201, 7, 52, 0);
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
        graphics.drawString(font, title, 113 - font.width(title) / 2, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 33, inventoryLabelY, 0x404040, false);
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
            int x = i % 2 * 109, y = i / 2 * 56;
            var line = machine.core.lines[i];
            line.inputTank.renderTankInfo(graphics, mouseX, mouseY, leftPos + 105 + x, topPos + 20 + y, 5, 32);
            line.outputTank.renderTankInfo(graphics, mouseX, mouseY, leftPos + 105 + x, topPos + 54 + y, 5, 16);
            if (isHovering(6 + x, 53 + y, 18, 18, mouseX, mouseY)) {
                var recipe = line.getRecipe();
                if (recipe == null) graphics.renderTooltip(font, Component.translatable("gui.hbm.assembly_machine.select"), mouseX, mouseY);
                else graphics.renderTooltip(font, recipe.print(), java.util.Optional.empty(), mouseX, mouseY);
            }
        }
        machine.core.water.renderTankInfo(graphics, mouseX, mouseY, leftPos + 232, topPos + 149, 7, 52);
        machine.core.lps.renderTankInfo(graphics, mouseX, mouseY, leftPos + 241, topPos + 149, 7, 52);
        if (isHovering(234, 18, 16, 92, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(machine.getPower() + " / " + machine.getMaxPower() + " HE"), mouseX, mouseY);
    }
}
