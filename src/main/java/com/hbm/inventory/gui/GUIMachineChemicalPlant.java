package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineChemicalPlant;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import com.hbm.util.RefStrings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import static com.hbm.util.ResLocation.ResLocation;

/** Экран химического завода: исходная раскладка, выбор рецепта и шесть танков. */
public class GUIMachineChemicalPlant extends AbstractContainerScreen<ContainerMachineChemicalPlant> {
    private static final ResourceLocation TEXTURE = ResLocation(RefStrings.MODID,
            "textures/gui/processing/gui_chemplant.png");
    private final TileEntityMachineChemicalPlant machine;
    private final GhostIngredientHints ghostHints = new GhostIngredientHints();

    public GhostIngredientHints.Hint getGhostIngredientAt(double mouseX, double mouseY) {
        return menu.getCarried().isEmpty()
                ? ghostHints.getAt(mouseX, mouseY) : null;
    }

    public GUIMachineChemicalPlant(ContainerMachineChemicalPlant menu, Inventory player, Component title) {
        super(menu, player, title);
        machine = menu.getMachine();
        imageWidth = 176;
        imageHeight = 256;
        inventoryLabelY = 162;
    }

    private void openSelector() {
        String pool = ItemBlueprints.grabPool(machine.getItemHandler().getStackInSlot(1));
        minecraft.setScreen(new ChemicalPlantRecipeSelector(machine.selectedRecipe, pool, chosen -> {
            if (minecraft.player == null || minecraft.player.containerMenu != menu) {
                minecraft.setScreen(null);
                return;
            }
            if (!chosen.equals(machine.selectedRecipe)) {
                CompoundTag data = new CompoundTag();
                data.putString("recipe", chosen);
                PacketHandler.sendToServer(new NBTControlPacket(data, machine.getBlockPos()));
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
        for (int i = 0; i < 3; i++) {
            machine.inputTanks[i].renderTank(graphics, leftPos + 8 + i * 18, topPos + 52, 16, 34);
            machine.outputTanks[i].renderTank(graphics, leftPos + 80 + i * 18, topPos + 52, 16, 34);
        }
        int energy = (int) (61D * machine.power / Math.max(1, machine.maxPower));
        graphics.blit(TEXTURE, leftPos + 152, topPos + 79 - energy, 176, 61 - energy, 16, energy);
        renderProcessIndicator(graphics, 51, machine.getActivityIndicator());
        renderProcessIndicator(graphics, 56, machine.getEnergyIndicator());
        GenericRecipe recipe = machine.getRecipe();
        if (recipe != null) {
            int progress = (int) Math.min(70, Math.ceil(70D * machine.progress / recipe.duration));
            graphics.blit(TEXTURE, leftPos + 62, topPos + 126, 176, 61, progress, 16);
        }
        if (recipe == null) graphics.renderFakeItem(new net.minecraft.world.item.ItemStack(com.hbm.items.ModItems.BLUEPRINT_FOLDER.get()),
                leftPos + 8, topPos + 126);
        else ChemicalPlantRecipeSelector.renderRecipeIcon(graphics, recipe, leftPos + 8, topPos + 126);
        if (recipe != null && recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++) {
            var slot = menu.getSlot(4 + i);
            if (!slot.hasItem()) {
                var ghost = recipe.inputItem[i].extractForCyclingDisplay(20);
                ghostHints.add(slot, ghost, leftPos, topPos);
                graphics.renderFakeItem(ghost, leftPos + slot.x, topPos + slot.y);
                graphics.renderItemDecorations(font, ghost, leftPos + slot.x, topPos + slot.y);
                // Плашка поверх модели предмета и числа, а не под ними.
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 300);
                graphics.fill(leftPos + slot.x, topPos + slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, 0xB0C6C6C6);
                graphics.pose().popPose();
            }
        }
    }

    private void renderProcessIndicator(GuiGraphics graphics, int x, int state) {
        // Красный уже есть на фоне; оранжевый и зелёный — исходные UV renderStandardLEDs.
        if (state != 0) graphics.blit(TEXTURE, leftPos + x, topPos + 121, state == 2 ? 195 : 192, 0, 3, 6);
    }

    @Override protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
        GenericRecipe recipe = machine.getRecipe();
        Component label = recipe == null ? Component.translatable("gui.hbm.chemical_plant.select")
                : Component.literal(recipe.getLocalizedName());
        graphics.drawString(font, font.plainSubstrByWidth(label.getString(), 158), 8, 147, 0x404040, false);
    }

    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        var ghost = getGhostIngredientAt(mouseX, mouseY);
        if (ghost != null) {
            graphics.renderTooltip(font, ghost.stack(), mouseX, mouseY);
            return;
        }
        if (isHovering(49, 119, 12, 10, mouseX, mouseY))
            graphics.renderTooltip(font, Component.translatable(machine.getStatusKey()), mouseX, mouseY);
        if (isHovering(7, 125, 18, 18, mouseX, mouseY)) {
            var recipe = machine.getRecipe();
            if (recipe != null) graphics.renderTooltip(font, recipe.print(), java.util.Optional.empty(), mouseX, mouseY);
            else graphics.renderTooltip(font, Component.translatable("gui.hbm.chemical_plant.select"), mouseX, mouseY);
        }
        for (int i = 0; i < 3; i++) {
            machine.inputTanks[i].renderTankInfo(graphics, mouseX, mouseY, leftPos + 8 + i * 18, topPos + 18, 16, 34);
            machine.outputTanks[i].renderTankInfo(graphics, mouseX, mouseY, leftPos + 80 + i * 18, topPos + 18, 16, 34);
        }
        if (mouseX >= leftPos + 152 && mouseX < leftPos + 168 && mouseY >= topPos + 18 && mouseY < topPos + 79)
            graphics.renderTooltip(font, Component.literal(machine.power + " / " + machine.maxPower + " HE; " + machine.powerRequirement + " HE/t"), mouseX, mouseY);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
