package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCrucible;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.NTMMaterial.SmeltingBehavior;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.CrucibleRecipes.CrucibleRecipe;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityCrucible;
import com.hbm.util.RefStrings;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.*;
import java.util.List;

import static com.hbm.util.ResLocation.ResLocation;

@OnlyIn(Dist.CLIENT)
public class GUICrucible extends AbstractContainerScreen<ContainerCrucible> {

    private static final ResourceLocation TEXTURE = ResLocation(RefStrings.MODID, "textures/gui/machine/gui_crucible.png");
    private static final int RECIPE_X = 106;
    private static final int RECIPE_Y = 80;
    private final TileEntityCrucible crucible;
    private ChemicalPlantRecipeSelector selector;

    public GUICrucible(ContainerCrucible container, Inventory playerInv, Component title) {
        super(container, playerInv, title);
        this.crucible = container.getCrucible();
        this.imageWidth = 176;
        this.imageHeight = 214;
    }

    @Override
    protected void init() {
        super.init();
        if (selector != null) selector.init(minecraft, width, height);
    }

    private void openSelector() {
        CrucibleRecipe current = menu.getSelectedRecipe();
        String selected = current == null ? "" : current.getInternalName();
        selector = new ChemicalPlantRecipeSelector(new ArrayList<>(CrucibleRecipes.recipes), selected, null, chosen -> {
            selector = null;
            if (!chosen.equals(selected)) {
                CrucibleRecipe recipe = CrucibleRecipes.byName(chosen);
                int button = CrucibleRecipes.recipes.indexOf(recipe) + 1;
                if (minecraft != null && minecraft.gameMode != null) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
                }
            }
        });
        selector.init(minecraft, width, height);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (selector != null) selector.tick();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (selector != null) return selector.mouseClicked(x, y, button);
        if (button == 0 && isInside(RECIPE_X, RECIPE_Y, 18, 18, x, y)) {
            openSelector();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return selector != null ? selector.mouseReleased(x, y, button) : super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return selector != null ? selector.mouseDragged(x, y, button, dx, dy) : super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        return selector != null ? selector.mouseScrolled(x, y, delta) : super.mouseScrolled(x, y, delta);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        return selector != null ? selector.keyPressed(key, scan, modifiers) : super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return selector != null ? selector.charTyped(character, modifiers) : super.charTyped(character, modifiers);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        if (selector != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 400);
            selector.render(graphics, mouseX, mouseY, partialTicks);
            graphics.pose().popPose();
            return;
        }
        this.renderTooltip(graphics, mouseX, mouseY);
        if (isInside(RECIPE_X, RECIPE_Y, 18, 18, mouseX, mouseY)) {
            CrucibleRecipe recipe = menu.getSelectedRecipe();
            if (recipe == null) {
                graphics.renderTooltip(font, Component.translatable("gui.hbm.assembly_machine.select")
                        .withStyle(ChatFormatting.YELLOW), mouseX, mouseY);
            } else {
                graphics.renderTooltip(font, recipe.print(), Optional.empty(), mouseX, mouseY);
            }
        }

        // Waste stack tooltip
        drawStackInfo(graphics, crucible.wasteStack, mouseX, mouseY, 16, 17);
        // Recipe stack tooltip
        drawStackInfo(graphics, crucible.recipeStack, mouseX, mouseY, 61, 17);

        // Progress tooltip
        if (isInside(125, 81, 34, 7, mouseX, mouseY)) {
            String text = String.format(Locale.US, "%,d", crucible.progress) + " / " + String.format(Locale.US, "%,d", TileEntityCrucible.processTime) + "TU";
            graphics.renderTooltip(font, Component.literal(text), mouseX, mouseY);
        }

        // Heat tooltip
        if (isInside(125, 90, 34, 7, mouseX, mouseY)) {
            String text = String.format(Locale.US, "%,d", crucible.heat) + " / " + String.format(Locale.US, "%,d", TileEntityCrucible.maxHeat) + "TU";
            graphics.renderTooltip(font, Component.literal(text), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        String name = Component.translatable(crucible.getBlockState().getBlock().getDescriptionId()).getString();
        graphics.drawString(font, name, imageWidth / 2 - font.width(name) / 2, 6, 0xffffff, false);
        graphics.drawString(font, Component.translatable("container.inventory"), 8, imageHeight - 96 + 2, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // Progress gauge
        int pGauge = crucible.progress * 33 / TileEntityCrucible.processTime;
        if (pGauge > 0) graphics.blit(TEXTURE, leftPos + 126, topPos + 82, 176, 0, pGauge, 5);

        // Heat gauge
        int hGauge = crucible.heat * 33 / TileEntityCrucible.maxHeat;
        if (hGauge > 0) graphics.blit(TEXTURE, leftPos + 126, topPos + 91, 176, 5, hGauge, 5);

        // Recipe stack
        if (!crucible.recipeStack.isEmpty()) drawStack(graphics, crucible.recipeStack, TileEntityCrucible.recipeZCapacity, 62, 97);
        // Waste stack
        if (!crucible.wasteStack.isEmpty()) drawStack(graphics, crucible.wasteStack, TileEntityCrucible.wasteZCapacity, 17, 97);

        int recipeX = leftPos + RECIPE_X + 1;
        int recipeY = topPos + RECIPE_Y + 1;
        CrucibleRecipe recipe = menu.getSelectedRecipe();
        if (recipe == null) {
            graphics.renderFakeItem(ModItems.TEMPLATE_FOLDER.get().getDefaultInstance(), recipeX, recipeY);
        } else {
            ChemicalPlantRecipeSelector.renderRecipeIcon(graphics, recipe, recipeX, recipeY);
        }
    }

    private void drawStackInfo(GuiGraphics graphics, List<MaterialStack> stack, int mouseX, int mouseY, int x, int y) {
        List<Component> list = new ArrayList<>();
        boolean shiftDown = GLFW.glfwGetKey(Objects.requireNonNull(minecraft).getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS;

        if (stack.isEmpty()) {
            list.add(Component.translatable("hbm.text.empty").withStyle(net.minecraft.ChatFormatting.RED));
        }

        List<MaterialStack> reversed = new ArrayList<>(stack);
        Collections.reverse(reversed);
        for (MaterialStack sta : reversed) {
            list.add(Component.literal(
                    Component.translatable(sta.material.getUnlocalizedName()).getString() + ": " + Mats.formatAmount(sta.amount, shiftDown)
            ).withStyle(net.minecraft.ChatFormatting.YELLOW));
        }

        if (isInside(x, y, 36, 81, mouseX, mouseY)) {
            graphics.renderTooltip(font, list, java.util.Optional.empty(), mouseX, mouseY);
        }
    }

    private void drawStack(GuiGraphics graphics, List<MaterialStack> stack, int capacity, int x, int y) {
        if (stack.isEmpty()) return;

        int lastHeight = 0;
        int lastQuant = 0;

        for (MaterialStack sta : stack) {
            int targetHeight = (lastQuant + sta.amount) * 79 / capacity;
            if (lastHeight == targetHeight) continue;

            int offset = sta.material.smeltable == SmeltingBehavior.ADDITIVE ? 34 : 0;
            int hex = sta.material.moltenColor;
            Color color = new Color(hex);

            // Solid color
            graphics.setColor(color.getRed() / 255F, color.getGreen() / 255F, color.getBlue() / 255F, 1F);
            graphics.blit(TEXTURE, leftPos + x, topPos + y - targetHeight, 176 + offset, 89 - targetHeight, 34, targetHeight - lastHeight);
            // Overlay
            graphics.setColor(1F, 1F, 1F, 0.3F);
            graphics.blit(TEXTURE, leftPos + x, topPos + y - targetHeight, 176 + offset, 89 - targetHeight, 34, targetHeight - lastHeight);
            graphics.setColor(1F, 1F, 1F, 1F);

            lastQuant += sta.amount;
            lastHeight = targetHeight;
        }
    }

    private boolean isInside(int x, int y, int w, int h, double mouseX, double mouseY) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + w && mouseY >= topPos + y && mouseY < topPos + y + h;
    }
}