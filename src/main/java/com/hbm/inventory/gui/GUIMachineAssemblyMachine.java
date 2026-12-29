package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineAssemblyMachine;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine;
import com.hbm.util.ResLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/** Панель сборочной машины: выбор, входы и прогресс серверного цикла. */
public class GUIMachineAssemblyMachine extends AbstractContainerScreen<ContainerMachineAssemblyMachine> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/gui/processing/gui_assembler.png");
    private final TileEntityMachineAssemblyMachine machine;
    private final GhostIngredientHints ghostHints = new GhostIngredientHints();

    public GhostIngredientHints.Hint getGhostIngredientAt(double mouseX, double mouseY) {
        return menu.getCarried().isEmpty()
                ? ghostHints.getAt(mouseX, mouseY) : null;
    }
    public GUIMachineAssemblyMachine(ContainerMachineAssemblyMachine menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        machine = menu.getMachine(); imageWidth = 176; imageHeight = 256;
        inventoryLabelY = 162;
    }
    private void openSelector() {
        String pool = com.hbm.items.machine.ItemBlueprints.grabPool(machine.getItem(1));
        minecraft.setScreen(new ChemicalPlantRecipeSelector(
                com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.recipeOrderedList,
                machine.selectedRecipe, pool, true, chosen -> {
            if (minecraft.player == null || minecraft.player.containerMenu != menu) {
                minecraft.setScreen(null);
                return;
            }
            if (!chosen.equals(machine.selectedRecipe)) {
                var data = new net.minecraft.nbt.CompoundTag(); data.putString("recipe", chosen);
                com.hbm.network.PacketHandler.sendToServer(new com.hbm.network.server.NBTControlPacket(data, machine.getBlockPos()));
            }
            minecraft.setScreen(this);
        }));
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && isHovering(7, 125, 18, 18, x, y)) { openSelector(); return true; }
        return super.mouseClicked(x, y, button);
    }
    @Override protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ghostHints.clear();
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int power = (int) (61D * machine.getPower() / machine.getMaxPower());
        if (power > 0) graphics.blit(TEXTURE, leftPos + 152, topPos + 79 - power, 176, 61 - power, 16, power);
        machine.inputTank.renderTank(graphics, leftPos + 8, topPos + 115, 52, 16, 1);
        machine.outputTank.renderTank(graphics, leftPos + 80, topPos + 115, 52, 16, 1);
        renderIndicator(graphics, 51, machine.getActivityIndicator());
        renderIndicator(graphics, 56, machine.getEnergyIndicator());
        var recipe = machine.getRecipe();
        if (recipe != null && machine.progress > 0) {
            int width = (int) Math.min(70, Math.ceil(70D * machine.progress / recipe.duration));
            graphics.blit(TEXTURE, leftPos + 62, topPos + 126, 176, 61, width, 16);
        }
        if (recipe == null) graphics.renderFakeItem(new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()), leftPos + 8, topPos + 126);
        else {
            ChemicalPlantRecipeSelector.renderRecipeIcon(graphics, recipe, leftPos + 8, topPos + 126);
            if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++)
                renderGhost(graphics, menu.getSlot(4 + i), recipe.inputItem[i].extractForCyclingDisplay(20));
            if (recipe.outputItem != null && recipe.outputItem.length > 0) {
                var possibilities = recipe.outputItem[0].getAllPossibilities();
                if (possibilities.length > 0) renderGhost(graphics, menu.getSlot(16),
                        possibilities[(int)((System.currentTimeMillis() / 1000) % possibilities.length)]);
            }
        }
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
    private void renderIndicator(GuiGraphics graphics, int x, int state) {
        if (state != 0) graphics.blit(TEXTURE, leftPos + x, topPos + 121, state == 2 ? 195 : 192, 0, 3, 6);
    }
    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int x, int y) {
        graphics.drawString(font, title, 70 - font.width(title) / 2, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
        var recipe = machine.getRecipe();
        String label = recipe == null ? Component.translatable("gui.hbm.assembly_machine.empty").getString() : recipe.getLocalizedName();
        graphics.drawString(font, font.plainSubstrByWidth(label, 66), 64, 130, 0xE0DCCA, false);
    }
    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        var ghost = getGhostIngredientAt(mouseX, mouseY);
        if (ghost != null) {
            graphics.renderTooltip(font, ghost.stack(), mouseX, mouseY);
            return;
        }
        renderTooltip(graphics, mouseX, mouseY);
        machine.inputTank.renderTankInfo(graphics, mouseX, mouseY, leftPos + 8, topPos + 99, 52, 16);
        machine.outputTank.renderTankInfo(graphics, mouseX, mouseY, leftPos + 80, topPos + 99, 52, 16);
        if (isHovering(152, 18, 16, 61, mouseX, mouseY))
            graphics.renderTooltip(font, Component.literal(machine.getPower() + " / " + machine.getMaxPower() + " HE" + (machine.getRecipe() == null ? "" : "; " + machine.powerRequirement + " HE/t")), mouseX, mouseY);
        if (isHovering(7, 125, 18, 18, mouseX, mouseY) || isHovering(62, 126, 70, 16, mouseX, mouseY)) {
            var recipe = machine.getRecipe();
            if (recipe == null) graphics.renderTooltip(font, Component.translatable("gui.hbm.assembly_machine.select"), mouseX, mouseY);
            else graphics.renderTooltip(font, recipe.print(), java.util.Optional.empty(), mouseX, mouseY);
        }
        if (isHovering(49, 119, 12, 10, mouseX, mouseY))
            graphics.renderTooltip(font, Component.translatable(machine.getStatusKey()), mouseX, mouseY);
    }
}
