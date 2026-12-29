package com.hbm.inventory.recipes;

import com.hbm.inventory.recipes.loader.GenericRecipe;
import java.util.List;

/** Поиск, доступность по чертежу и прокрутка сетки 8×5, как в исходном селекторе. */
public final class ChemicalPlantRecipeSelection {
    public static final int COLUMNS = 8;
    public static final int VISIBLE = 40;
    private final List<GenericRecipe> catalog;
    private final String pool;
    private final boolean showLocked;
    private List<GenericRecipe> filtered;
    private int row;
    private String selected;

    public ChemicalPlantRecipeSelection(List<GenericRecipe> catalog, String pool, String selected) {
        this(catalog, pool, selected, false);
    }
    public ChemicalPlantRecipeSelection(List<GenericRecipe> catalog, String pool, String selected, boolean showLocked) {
        this.catalog = List.copyOf(catalog);
        this.pool = pool;
        this.showLocked = showLocked;
        this.selected = selected == null ? "" : selected;
        search("");
    }
    public void search(String query) {
        String text = query.strip();
        filtered = catalog.stream().filter(r -> showLocked || canSelect(r))
                .filter(r -> text.isEmpty() || r.matchesSearch(text)).toList();
        row = 0;
    }
    public List<GenericRecipe> visible() {
        int start = row * COLUMNS;
        return filtered.subList(start, Math.min(start + VISIBLE, filtered.size()));
    }
    public int maxRow() { return Math.max(0, (filtered.size() - VISIBLE + COLUMNS - 1) / COLUMNS); }
    public int row() { return row; }
    public int size() { return filtered.size(); }
    public void scroll(int rows) { row = Math.max(0, Math.min(maxRow(), row + rows)); }
    public String selected() { return selected; }
    public void clear() { selected = ""; }
    public void toggle(GenericRecipe recipe) {
        if (filtered.contains(recipe) && canSelect(recipe)) selected = selected.equals(recipe.getInternalName()) ? "" : recipe.getInternalName();
    }
    public boolean canSelect(GenericRecipe recipe) { return !recipe.isPooled() || recipe.isPartOfPool(pool); }
    public GenericRecipe selectedRecipe() {
        return catalog.stream().filter(r -> r.getInternalName().equals(selected)).findFirst().orElse(null);
    }
}
