package com.hbm_addons.quests;

import com.hbm.blocks.ModBlocks;
import net.minecraft.world.item.ItemStack;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Первая технологическая ветка; условия подтверждаются только серверными событиями. */
public final class HBMQuests {
    public static final String FIND = "hbm.intro.find";
    public static final String FURNACE = "hbm.intro.furnace";
    public static final String ANVIL = "hbm.intro.anvil";
    public static final String PRESS = "hbm.intro.press";
    public static final String AMMO_PRESS = "hbm.intro.ammo_press";
    public static final String BLAST_FURNACE = "hbm.intro.blast_furnace";
    public static final String ANVIL_TIER_2 = "hbm.intro.anvil_tier_2";
    public static final String HEATER = "hbm.intro.heater";
    public static final String CRUCIBLE = "hbm.intro.crucible";
    public static final String FIELD_MACHINES = "hbm.intro.field_machines";
    public static final String ASSEMBLY_LINE = "hbm.intro.assembly_line";
    public static final List<String> TIER_TWO = List.of(HEATER, CRUCIBLE, FIELD_MACHINES, ASSEMBLY_LINE);
    public static final List<String> INDUSTRIAL_START = List.of(FURNACE, PRESS, ANVIL);
    private static final Map<String, QuestDefinition> QUESTS = Map.ofEntries(
            Map.entry(FIND, story(FIND, "hbm.intro.quest.title", "hbm.intro.quest.desc")),
            Map.entry(FURNACE, craftStory(FURNACE, "hbm.intro.furnace.title", "hbm.intro.furnace.objective", () -> new net.minecraft.world.item.ItemStack(com.hbm.blocks.ModBlocks.FURNACE_IRON.get()))),
            Map.entry(ANVIL, craftStory(ANVIL, "hbm.intro.anvil.title", "hbm.intro.anvil.objective", () -> new ItemStack(ModBlocks.ANVIL_IRON.get()), () -> new ItemStack(ModBlocks.ANVIL_LEAD.get()))),
            Map.entry(PRESS, craftStory(PRESS, "hbm.intro.press.title", "hbm.intro.press.objective", () -> new ItemStack(ModBlocks.MACHINE_PRESS.get()))),
            Map.entry(AMMO_PRESS, craftStory(AMMO_PRESS, "hbm.intro.ammo_press.title", "hbm.intro.ammo_press.objective", () -> new ItemStack(ModBlocks.MACHINE_AMMO_PRESS.get()))),
            Map.entry(BLAST_FURNACE, craftStory(BLAST_FURNACE, "hbm.intro.blast_furnace.title", "hbm.intro.blast_furnace.objective", () -> new ItemStack(ModBlocks.MACHINE_BLAST_FURNACE.get()))),
            Map.entry(ANVIL_TIER_2, craftStory(ANVIL_TIER_2, "hbm.intro.anvil_tier_2.title", "hbm.intro.anvil_tier_2.objective", () -> new ItemStack(ModBlocks.ANVIL_STEEL.get()))),
            Map.entry(HEATER, craftStory(HEATER, HEATER + ".title", HEATER + ".objective",
                    () -> new ItemStack(ModBlocks.HEATER_FIREBOX.get()), () -> new ItemStack(ModBlocks.HEATER_OVEN.get()))),
            Map.entry(CRUCIBLE, craftStory(CRUCIBLE, CRUCIBLE + ".title", CRUCIBLE + ".objective",
                    () -> new ItemStack(ModBlocks.MACHINE_CRUCIBLE.get()))),
            Map.entry(FIELD_MACHINES, craftStory(FIELD_MACHINES, FIELD_MACHINES + ".title", FIELD_MACHINES + ".objective",
                    () -> new ItemStack(ModBlocks.MACHINE_AUTOSAW.get()), () -> new ItemStack(ModBlocks.MACHINE_THRESHER.get()))),
            Map.entry(ASSEMBLY_LINE, craftStory(ASSEMBLY_LINE, ASSEMBLY_LINE + ".title", ASSEMBLY_LINE + ".objective",
                    () -> new ItemStack(ModBlocks.MACHINE_ASSEMBLY_MACHINE.get()), () -> new ItemStack(ModBlocks.MACHINE_WOOD_BURNER.get()))));

    private static final Map<String, QuestDefinition> extraQuests = new java.util.LinkedHashMap<>();

    private HBMQuests() {}

    public static void register(QuestDefinition definition) {
        String id = definition.getId();
        if (QUESTS.containsKey(id) || extraQuests.putIfAbsent(id, definition) != null)
            throw new IllegalArgumentException("Duplicate quest " + id);
    }
    private static QuestDefinition story(String id, String title, String description) {
        return new QuestDefinition.Builder(id).titleKey(title).descriptionKey(description)
                .type(QuestType.CUSTOM).customCondition(player -> false).oneTimeOnly(true).build();
    }
    @SafeVarargs
    private static QuestDefinition craftStory(String id, String title, String description, Supplier<ItemStack>... targets) {
        var builder = new QuestDefinition.Builder(id).titleKey(title).descriptionKey(description)
                .type(QuestType.CUSTOM).customCondition(player -> false).oneTimeOnly(true);
        if (id.equals(FIELD_MACHINES) || id.equals(ASSEMBLY_LINE)) {
            for (int i = 0; i < targets.length; i++) {
                builder.objective(new QuestObjective("machine_" + i, QuestObjective.Kind.CRAFT, 1, List.of(targets[i])));
            }
        } else {
            builder.objective(new QuestObjective("machine", QuestObjective.Kind.CRAFT, 1, List.of(targets)));
        }
        if (id.equals(CRUCIBLE)) {
            builder.objective(new QuestObjective("steel_plates", QuestObjective.Kind.DELIVERY, 16,
                    List.of(() -> new ItemStack(com.hbm.items.ModItems.PLATE_STEEL.get()))));
        }
        return builder.build();
    }
    public static java.util.Optional<com.hbm_addons.supply.SupplyCargo.Shipment> storyShipment(String quest) {
        return java.util.Optional.ofNullable(switch (quest) {
            case FIND -> com.hbm_addons.supply.SupplyCargo.Shipment.FORMS;
            case FURNACE -> com.hbm_addons.supply.SupplyCargo.Shipment.PRODUCE;
            case PRESS -> com.hbm_addons.supply.SupplyCargo.Shipment.RATION;
            case ANVIL -> com.hbm_addons.supply.SupplyCargo.Shipment.SLEEPING_BAG;
            case AMMO_PRESS -> com.hbm_addons.supply.SupplyCargo.Shipment.CASING_BAG;
            case CRUCIBLE -> com.hbm_addons.supply.SupplyCargo.Shipment.CROWBAR;
            default -> null;
        });
    }

    public static List<ItemStack> storyRewards(String quest) {
        return storyShipment(quest).map(shipment -> List.of(shipment.preview())).orElseGet(List::of);
    }

    public static boolean isStory(String id) { return QUESTS.containsKey(id); }
    public static void registerQuests() { }
    public static QuestDefinition getQuest(String id) {
        var story = QUESTS.get(id);
        return story == null ? extraQuests.get(id) : story;
    }

    public static Collection<QuestDefinition> getAllQuests() {
        var definitions = new java.util.ArrayList<>(QUESTS.values());
        definitions.addAll(extraQuests.values());
        return definitions;
    }
}
