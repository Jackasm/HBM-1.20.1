package com.hbm.inventory.gui;

import com.hbm.inventory.recipes.ChemicalPlantRecipeSelection;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
import java.util.Optional;
import java.util.function.Consumer;
import static com.hbm.util.ResLocation.ResLocation;

/** Модальная панель внутри контейнера: исходные текстура, сетка, поиск и управление. */
public final class ChemicalPlantRecipeSelector extends Screen {
    private static final ResourceLocation TEXTURE = ResLocation("textures/gui/processing/gui_recipe_selector.png");
    private final ChemicalPlantRecipeSelection selection;
    private final Consumer<String> finished;
    private EditBox search;
    private int left, top;
    private boolean closed;

    public ChemicalPlantRecipeSelector(String selected, String pool, Consumer<String> finished) {
        this(ChemicalPlantRecipes.INSTANCE.recipeOrderedList, selected, pool, finished);
    }
    /** Общая панель для машин с каталогом GenericRecipes. */
    public ChemicalPlantRecipeSelector(java.util.List<GenericRecipe> catalog, String selected, String pool, Consumer<String> finished) {
        this(catalog, selected, pool, false, finished);
    }
    public ChemicalPlantRecipeSelector(java.util.List<GenericRecipe> catalog, String selected, String pool,
                                       boolean showLocked, Consumer<String> finished) {
        super(Component.translatable("gui.hbm.recipe_selector.title"));
        selection = new ChemicalPlantRecipeSelection(catalog, pool, selected, showLocked);
        this.finished = finished;
    }
    @Override protected void init() {
        left = (width - 176) / 2;
        top = (height - 132) / 2;
        String query = search == null ? "" : search.getValue();
        search = new EditBox(font, left + 28, top + 111, 102, 12, Component.translatable("gui.hbm.recipe_selector.search"));
        search.setBordered(false);
        search.setMaxLength(64);
        search.setTextColor(0xFFFFFF);
        search.setResponder(selection::search);
        search.setValue(query);
        addRenderableWidget(search);
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() { search.tick(); }
    @Override public void onClose() {
        if (!closed) { closed = true; finished.accept(selection.selected()); }
    }
    private boolean inside(double x, double y, int rx, int ry, int w, int h) {
        return x >= left + rx && x < left + rx + w && y >= top + ry && y < top + ry + h;
    }
    private GenericRecipe hovered(double x, double y) {
        if (!inside(x, y, 7, 17, 144, 90)) return null;
        int index = ((int)y - top - 17) / 18 * 8 + ((int)x - left - 7) / 18;
        var visible = selection.visible();
        return index < visible.size() ? visible.get(index) : null;
    }
    @Override public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        graphics.blit(TEXTURE, left, top, 0, 0, 176, 132);
        graphics.drawString(font, title, left + 8, top + 5, 0x404040, false);
        if (search.isFocused()) graphics.blit(TEXTURE, left + 26, top + 108, 0, 132, 106, 16);
        int[][] buttons = {{152,18,0}, {152,36,16}, {152,90,32}, {134,108,48}, {8,108,64}};
        for (int[] b : buttons) if (inside(mouseX, mouseY, b[0], b[1], 16, 16))
            graphics.blit(TEXTURE, left + b[0], top + b[1], 176, b[2], 16, 16);
        var visible = selection.visible();
        if (visible.isEmpty()) graphics.drawCenteredString(font,
                Component.translatable("gui.hbm.recipe_selector.empty"), left + 79, top + 57, 0xFFFFFF);
        for (int i = 0; i < visible.size(); i++) {
            int x = left + 7 + 18 * (i % 8), y = top + 17 + 18 * (i / 8);
            var recipe = visible.get(i);
            if (recipe.getInternalName().equals(selection.selected())) graphics.blit(TEXTURE, x, y, 192, 0, 18, 18);
            if (hovered(mouseX, mouseY) == recipe) graphics.fill(x, y, x + 18, y + 18, 0x40FFFFFF);
            renderRecipeIcon(graphics, recipe, x + 1, y + 1);
            if (!selection.canSelect(recipe)) graphics.fill(x, y, x + 18, y + 18, 0x88000000);
        }
        var chosen = selection.selectedRecipe();
        if (chosen != null) renderRecipeIcon(graphics, chosen, left + 152, top + 72);
        super.render(graphics, mouseX, mouseY, partial);
        GenericRecipe hovered = hovered(mouseX, mouseY);
        if (hovered == null && inside(mouseX, mouseY, 151, 71, 18, 18)) hovered = chosen;
        if (hovered != null) {
            var lines = new java.util.ArrayList<Component>(hovered.print());
            if (!selection.canSelect(hovered)) {
                lines.add(Component.translatable("gui.hbm.recipe_selector.blueprint_required",
                        String.join(", ", hovered.getPools())));
                if (java.util.Arrays.stream(hovered.getPools()).anyMatch(pool ->
                        pool.startsWith(com.hbm.inventory.recipes.loader.GenericRecipes.POOL_PREFIX_ALT))) {
                    lines.add(Component.translatable("gui.hbm.recipe_selector.alternate_blueprint_hint"));
                }
            }
            graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
        }
        else if (inside(mouseX, mouseY, 152, 90, 16, 16)) tooltip(graphics, "close", mouseX, mouseY);
        else if (inside(mouseX, mouseY, 134, 108, 16, 16)) tooltip(graphics, "clear_search", mouseX, mouseY);
        else if (inside(mouseX, mouseY, 8, 108, 16, 16)) tooltip(graphics, "focus", mouseX, mouseY);
        else if (inside(mouseX, mouseY, 152, 18, 16, 34)) graphics.renderTooltip(font,
                Component.literal((selection.row() + 1) + " / " + (selection.maxRow() + 1)), mouseX, mouseY);
        else if (selection.size() == 0 && inside(mouseX, mouseY, 7, 17, 144, 90)) tooltip(graphics, "empty", mouseX, mouseY);
    }
    private void tooltip(GuiGraphics graphics, String key, int x, int y) {
        graphics.renderTooltip(font, Component.translatable("gui.hbm.recipe_selector." + key), x, y);
    }
    /** Цвет жидкостного результата не зависит от неподдерживаемого legacy metadata предмета. */
    public static void renderRecipeIcon(GuiGraphics graphics, GenericRecipe recipe, int x, int y) {
        if (!recipe.writeIcon && recipe.displaysFluidOutput()) {
            renderFluidIcon(graphics, recipe.outputFluid[0].type.getColor(), x, y);
        } else graphics.renderFakeItem(recipe.getIcon(), x, y);
    }

    static void renderFluidIcon(GuiGraphics graphics, int color, int x, int y) {
        graphics.setColor(((color >> 16) & 255) / 255F, ((color >> 8) & 255) / 255F, (color & 255) / 255F, 1F);
        graphics.blit(ResLocation("textures/item/fluid_icon.png"), x, y, 0, 0, 16, 16, 16, 16);
        graphics.setColor(1F, 1F, 1F, 1F);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        if (button != 0) return true;
        if (inside(x, y, 152, 18, 16, 16)) selection.scroll(-1);
        else if (inside(x, y, 152, 36, 16, 16)) selection.scroll(1);
        else if (inside(x, y, 152, 90, 16, 16)) onClose();
        else if (inside(x, y, 134, 108, 16, 16)) { search.setValue(""); setFocused(search); search.setFocused(true); }
        else if (inside(x, y, 8, 108, 16, 16)) { boolean focused = !search.isFocused(); setFocused(search); search.setFocused(focused); }
        else if (inside(x, y, 151, 71, 18, 18)) selection.clear();
        else { var recipe = hovered(x, y); if (recipe != null && selection.canSelect(recipe)) selection.toggle(recipe); else return true; }
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
        return true;
    }
    @Override public boolean mouseScrolled(double x, double y, double delta) {
        if (inside(x, y, 0, 0, 176, 132)) selection.scroll(delta > 0 ? -1 : delta < 0 ? 1 : 0);
        return true;
    }
    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            boolean focused = !search.isFocused(); setFocused(search); search.setFocused(focused); return true;
        }
        if (super.keyPressed(key, scan, modifiers)) return true;
        if (search.isFocused()) return true;
        if (minecraft.options.keyInventory.matches(key, scan)) { onClose(); return true; }
        switch (key) {
            case GLFW.GLFW_KEY_UP -> selection.scroll(-1);
            case GLFW.GLFW_KEY_DOWN -> selection.scroll(1);
            case GLFW.GLFW_KEY_PAGE_UP -> selection.scroll(-5);
            case GLFW.GLFW_KEY_PAGE_DOWN -> selection.scroll(5);
            case GLFW.GLFW_KEY_HOME -> selection.scroll(-selection.maxRow());
            case GLFW.GLFW_KEY_END -> selection.scroll(selection.maxRow());
            default -> { return false; }
        }
        return true;
    }
}
