package com.hbm.inventory;

import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Слот с подсказкой о рабочих улучшениях. Правила установки задаёт контейнер или обработчик инвентаря. */
public class UpgradeTooltipSlot extends SlotItemHandler {
    private static final int MAX_ITEM_TIER = 3;

    @Nullable
    private final IUpgradeInfoProvider machine;
    private final Map<UpgradeType, String> effects;
    private final List<Component> specialUpgrades;

    public UpgradeTooltipSlot(IItemHandler handler, int index, int x, int y, IUpgradeInfoProvider machine) {
        this(handler, index, x, y, machine, Map.of());
    }

    public UpgradeTooltipSlot(IItemHandler handler, int index, int x, int y, Component... specialUpgrades) {
        this(handler, index, x, y, null, Map.of(), specialUpgrades);
    }

    public UpgradeTooltipSlot(IItemHandler handler, int index, int x, int y, @Nullable IUpgradeInfoProvider machine,
                              Map<UpgradeType, String> effects, Component... specialUpgrades) {
        super(handler, index, x, y);
        this.machine = machine;
        this.effects = Map.copyOf(effects);
        this.specialUpgrades = List.of(specialUpgrades);
    }

    public List<Component> getEmptyTooltip(List<Slot> menuSlots) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("hbm.upgrade_slot.title").withStyle(ChatFormatting.GOLD));
        if (machine != null) {
            var limits = machine.getValidUpgrades();
            int capacity = MAX_ITEM_TIER * (int) menuSlots.stream()
                    .filter(slot -> slot instanceof UpgradeTooltipSlot upgrade && upgrade.machine == machine)
                    .count();
            for (UpgradeType type : UpgradeType.values()) {
                Integer limit = limits == null ? null : limits.get(type);
                if (limit == null || limit <= 0) continue;
                String defaultEffect = "hbm.upgrade_slot.effect." + type.name().toLowerCase(Locale.ROOT);
                lines.add(levelledUpgrade(type, Math.min(capacity, limit), effects.getOrDefault(type, defaultEffect)));
            }
        }
        lines.addAll(specialUpgrades);
        return lines;
    }

    public static Component levelledUpgrade(UpgradeType type, int maxLevel, String effectKey) {
        return Component.translatable("hbm.upgrade_slot.levels",
                Component.translatable("hbm.upgrade_slot.type." + type.name().toLowerCase(Locale.ROOT)),
                maxLevel, Component.translatable(effectKey));
    }
}
