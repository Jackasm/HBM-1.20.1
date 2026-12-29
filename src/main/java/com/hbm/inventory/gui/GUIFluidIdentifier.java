package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFluidIdentifier;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.network.PacketHandler;
import com.hbm.network.server.FluidIdentifierSelectionPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static com.hbm.util.ResLocation.ResLocation;

public final class GUIFluidIdentifier extends AbstractContainerScreen<ContainerFluidIdentifier> {
    private static final ResourceLocation TEXTURE = ResLocation("textures/gui/processing/gui_recipe_selector.png");
    private static final int COLUMNS = 8;
    private static final int ROWS = 5;
    private static final int CELL = 18;
    private static final int GRID_X = 7;
    private static final int GRID_Y = 17;
    private final List<FluidTypeHBM> catalog = Arrays.asList(Fluids.getAllFluids());
    private List<FluidTypeHBM> results = catalog;
    private EditBox search;
    private int row;

    public GUIFluidIdentifier(ContainerFluidIdentifier menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 132;
    }

    @Override
    protected void init() {
        super.init();
        String query = search == null ? "" : search.getValue();
        search = new EditBox(font, leftPos + 28, topPos + 111, 102, 12,
                Component.translatable("gui.hbm.fluid_identifier.search"));
        search.setBordered(false);
        search.setMaxLength(64);
        search.setHint(Component.translatable("gui.hbm.fluid_identifier.search"));
        search.setResponder(this::filter);
        search.setValue(query);
        addRenderableWidget(search);
    }

    private void filter(String text) {
        String query = text.strip().toLowerCase(Locale.ROOT);
        results = catalog.stream().filter(fluid ->
                label(fluid).getString().toLowerCase(Locale.ROOT).contains(query)
                        || fluid.getName().toLowerCase(Locale.ROOT).contains(query)).toList();
        row = 0;
    }

    private static Component label(FluidTypeHBM fluid) {
        return fluid == Fluids.NONE.get() ? Component.translatable("gui.hbm.fluid_identifier.clear")
                : Component.literal(fluid.getLocalizedName());
    }

    private boolean inside(double x, double y, int rx, int ry, int w, int h) {
        return x >= leftPos + rx && x < leftPos + rx + w && y >= topPos + ry && y < topPos + ry + h;
    }

    private FluidTypeHBM hovered(double x, double y) {
        if (!inside(x, y, GRID_X, GRID_Y, COLUMNS * CELL, ROWS * CELL)) return null;
        int index = (row + ((int) y - topPos - GRID_Y) / CELL) * COLUMNS + ((int) x - leftPos - GRID_X) / CELL;
        return index < results.size() ? results.get(index) : null;
    }

    private void scroll(int delta) {
        row = Mth.clamp(row + delta, 0, Math.max(0, (results.size() + COLUMNS - 1) / COLUMNS - ROWS));
    }

    @Override
    protected void containerTick() {
        search.tick();
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (search.isFocused()) graphics.blit(TEXTURE, leftPos + 26, topPos + 108, 0, 132, 106, 16);
        renderButton(graphics, mouseX, mouseY, 152, 18, 0);
        renderButton(graphics, mouseX, mouseY, 152, 36, 16);
        renderButton(graphics, mouseX, mouseY, 152, 90, 32);
        renderButton(graphics, mouseX, mouseY, 134, 108, 48);
        renderButton(graphics, mouseX, mouseY, 8, 108, 64);

        FluidTypeHBM current = ItemFluidID.getFluidType(menu.getIdentifier());
        FluidTypeHBM hovered = hovered(mouseX, mouseY);
        int offset = row * COLUMNS;
        for (int i = 0; i < ROWS * COLUMNS && offset + i < results.size(); i++) {
            FluidTypeHBM fluid = results.get(offset + i);
            int x = leftPos + GRID_X + (i % COLUMNS) * CELL;
            int y = topPos + GRID_Y + (i / COLUMNS) * CELL;
            if (fluid == current) graphics.blit(TEXTURE, x, y, 192, 0, CELL, CELL);
            if (fluid == hovered) graphics.fill(x, y, x + CELL, y + CELL, 0x40FFFFFF);
            ChemicalPlantRecipeSelector.renderFluidIcon(graphics, fluid.getColor(), x + 1, y + 1);
        }
        ChemicalPlantRecipeSelector.renderFluidIcon(graphics, current.getColor(), leftPos + 152, topPos + 72);
        if (results.isEmpty()) graphics.drawCenteredString(font,
                Component.translatable("gui.hbm.fluid_identifier.no_results"), leftPos + 79, topPos + 57, 0xFFFFFF);
    }

    private void renderButton(GuiGraphics graphics, int mouseX, int mouseY, int x, int y, int v) {
        if (inside(mouseX, mouseY, x, y, 16, 16)) graphics.blit(TEXTURE, leftPos + x, topPos + y, 176, v, 16, 16);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 5, 0x404040, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        FluidTypeHBM fluid = hovered(mouseX, mouseY);
        if (fluid != null) graphics.renderTooltip(font, label(fluid), mouseX, mouseY);
        else if (inside(mouseX, mouseY, 152, 72, 16, 16))
            graphics.renderTooltip(font, label(ItemFluidID.getFluidType(menu.getIdentifier())), mouseX, mouseY);
        else if (inside(mouseX, mouseY, 152, 90, 16, 16))
            graphics.renderTooltip(font, Component.translatable("gui.hbm.recipe_selector.close"), mouseX, mouseY);
        else if (inside(mouseX, mouseY, 8, 108, 16, 16))
            graphics.renderTooltip(font, Component.translatable("gui.hbm.fluid_identifier.search"), mouseX, mouseY);
        else if (inside(mouseX, mouseY, 134, 108, 16, 16))
            graphics.renderTooltip(font, Component.translatable("gui.hbm.recipe_selector.clear_search"), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) {
            FluidTypeHBM fluid = hovered(x, y);
            if (fluid != null) {
                PacketHandler.sendToServer(new FluidIdentifierSelectionPacket(menu.containerId, Fluids.getID(fluid)));
                return true;
            }
            if (inside(x, y, 152, 18, 16, 16)) { scroll(-1); return true; }
            if (inside(x, y, 152, 36, 16, 16)) { scroll(1); return true; }
            if (inside(x, y, 152, 90, 16, 16)) { onClose(); return true; }
            if (inside(x, y, 134, 108, 16, 16)) search.setValue("");
            if (inside(x, y, 8, 108, 16, 16) || inside(x, y, 134, 108, 16, 16)) {
                setFocused(search);
                search.setFocused(true);
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        if (!inside(x, y, 0, 0, imageWidth, imageHeight)) return false;
        scroll((int) -Math.signum(delta));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (search.isFocused() && key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            search.keyPressed(key, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }
}
