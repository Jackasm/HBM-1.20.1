package com.hbm_addons.quests;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** Один обязательный пункт. Предметы внутри пункта взаимозаменяемы. */
public record QuestObjective(String id, Kind kind, int count, List<Supplier<ItemStack>> alternatives) {
    public enum Kind { CRAFT, DELIVERY }

    public QuestObjective {
        Objects.requireNonNull(id);
        Objects.requireNonNull(kind);
        alternatives = List.copyOf(alternatives);
        if (id.isBlank() || count < 1 || alternatives.isEmpty()) throw new IllegalArgumentException("Invalid quest objective");
    }

    public List<ItemStack> targets() {
        return alternatives.stream().map(Supplier::get).map(ItemStack::copy).toList();
    }

    int apply(QuestInstance quest, Kind event, ItemStack stack, int available,
              java.util.function.IntUnaryOperator consume) {
        if (event != kind || available <= 0 || quest.progress(id) >= count) return 0;
        if (alternatives.stream().noneMatch(target -> stack.is(target.get().getItem()))) return 0;
        int accepted = Math.min(available, count - quest.progress(id));
        int taken = Math.max(0, Math.min(accepted, consume.applyAsInt(accepted)));
        quest.setProgress(id, quest.progress(id) + taken);
        return taken;
    }

    public Component label(int progress) {
        var items = Component.empty();
        for (var target : targets()) {
            if (!items.getSiblings().isEmpty()) items.append(Component.translatable("hbm.quest.or"));
            items.append(target.getHoverName());
        }
        return Component.translatable(kind == Kind.CRAFT ? "hbm.quest.craft_progress" : "hbm.quest.delivery_progress",
                items, Math.min(progress, count), count);
    }
}
