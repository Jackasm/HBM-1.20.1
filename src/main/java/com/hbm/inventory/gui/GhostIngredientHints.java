package com.hbm.inventory.gui;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

/** Снимок подсказок текущего кадра, включая выбранный вариант циклического ингредиента. */
public final class GhostIngredientHints {
    public record Hint(Slot slot, ItemStack stack, int x, int y) {}

    private final List<Hint> hints = new ArrayList<>();

    public void clear() {
        hints.clear();
    }

    public void add(Slot slot, ItemStack stack, int left, int top) {
        if (!stack.isEmpty() && !slot.hasItem()) {
            hints.add(new Hint(slot, stack.copy(), left + slot.x, top + slot.y));
        }
    }

    public Hint getAt(double mouseX, double mouseY) {
        for (Hint hint : hints) {
            if (!hint.slot().hasItem() && hint.slot().isActive()
                    && mouseX >= hint.x() && mouseX < hint.x() + 16
                    && mouseY >= hint.y() && mouseY < hint.y() + 16) {
                return hint;
            }
        }
        return null;
    }
}
