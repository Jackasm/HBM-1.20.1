package com.hbm_addons.intro;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/** Состояние единственной сюжетной доставки в одиночном мире. */
public final class IntroSoyuzData extends SavedData {
    public static final int NONE = 0;
    public static final int PENDING = 1;
    public static final int DESCENDING = 2;
    public static final int LANDED = 3;
    public static final int CLAIMED = 4;
    public static final int LOST = 5;

    public com.hbm_addons.supply.SupplyCargo cargo;
    public TerminalState terminal = TerminalState.NOT_INSTALLED;
    public boolean introSeen;
    public boolean completionNoticeSent;
    public boolean furnaceNoticeSent;
    public boolean birdsCompleted;
    private final Set<String> craftedMachines = new TreeSet<>();
    private com.hbm_addons.saveddata.QuestWorldData quests;
    public int phase = NONE;
    public UUID owner;
    public UUID delivery;
    public UUID fallingEntity;
    public BlockPos landing;
    public long requestedAt;
    public BlockPos origin;
    public float initialYaw;
    public boolean hintSent;

    public static IntroSoyuzData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(IntroSoyuzData::load, IntroSoyuzData::new, "hbm_intro_soyuz");
    }

    public com.hbm_addons.saveddata.QuestWorldData quests(ServerLevel level) {
        if (quests == null) {
            var storage = level.getServer().overworld().getDataStorage();
            var legacy = storage.get(com.hbm_addons.saveddata.QuestWorldData::load, "hbm_quests");
            quests = legacy == null ? new com.hbm_addons.saveddata.QuestWorldData()
                    : com.hbm_addons.saveddata.QuestWorldData.load(legacy.save(new CompoundTag()));
            quests.onChange(this::setDirty);
            setDirty();
        }
        if (owner != null && !craftedMachines.isEmpty()) {
            var active = quests.getPlayerQuests(owner);
            for (var instance : active.values()) {
                var definition = com.hbm_addons.quests.HBMQuests.getQuest(instance.getQuestId());
                if (definition == null) continue;
                for (var target : definition.getCraftTargets()) {
                    String item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(target.getItem()).toString();
                    if (craftedMachines.contains(item)) {
                        definition.advance(instance, com.hbm_addons.quests.QuestObjective.Kind.CRAFT, target, amount -> amount);
                    }
                }
            }
            craftedMachines.clear();
            setDirty();
        }
        return quests;
    }

    public static IntroSoyuzData load(CompoundTag tag) {
        IntroSoyuzData result = new IntroSoyuzData();
        result.phase = tag.getInt("phase");
        if (tag.contains("quests", Tag.TAG_COMPOUND)) {
            result.quests = com.hbm_addons.saveddata.QuestWorldData.load(tag.getCompound("quests"));
            result.quests.onChange(result::setDirty);
        }
        if (tag.contains("cargo")) result.cargo = com.hbm_addons.supply.SupplyCargo.load(tag.getCompound("cargo"));
        // Миграция прежнего CLAIMED без повторной установки и уведомления.
        result.terminal = tag.contains("terminal") ? TerminalState.fromName(tag.getString("terminal"))
                : result.phase == CLAIMED ? TerminalState.ACTIVE : TerminalState.NOT_INSTALLED;
        result.furnaceNoticeSent = tag.getBoolean("furnaceNoticeSent");
        result.birdsCompleted = tag.getBoolean("birdsCompleted");
        result.introSeen = tag.getBoolean("introSeen");
        result.completionNoticeSent = tag.getBoolean("completionNoticeSent");
        if (tag.hasUUID("owner")) result.owner = tag.getUUID("owner");
        if (tag.hasUUID("delivery")) result.delivery = tag.getUUID("delivery");
        if (tag.hasUUID("fallingEntity")) result.fallingEntity = tag.getUUID("fallingEntity");
        if (tag.contains("landing")) result.landing = BlockPos.of(tag.getLong("landing"));
        result.requestedAt = tag.getLong("requestedAt");
        if (tag.contains("origin")) result.origin = BlockPos.of(tag.getLong("origin"));
        result.initialYaw = tag.getFloat("initialYaw");
        result.hintSent = tag.getBoolean("hintSent");
        for (Tag item : tag.getList("craftedMachines", Tag.TAG_STRING)) {
            result.craftedMachines.add(item.getAsString());
        }
        return result;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("phase", phase);
        if (cargo != null) tag.put("cargo", cargo.save());
        if (quests != null) tag.put("quests", quests.save(new CompoundTag()));
        tag.putString("terminal", terminal.name());
        tag.putBoolean("furnaceNoticeSent", furnaceNoticeSent);
        tag.putBoolean("birdsCompleted", birdsCompleted);
        tag.putBoolean("introSeen", introSeen);
        tag.putBoolean("completionNoticeSent", completionNoticeSent);
        if (owner != null) tag.putUUID("owner", owner);
        if (delivery != null) tag.putUUID("delivery", delivery);
        if (fallingEntity != null) tag.putUUID("fallingEntity", fallingEntity);
        if (landing != null) tag.putLong("landing", landing.asLong());
        tag.putLong("requestedAt", requestedAt);
        if (origin != null) tag.putLong("origin", origin.asLong());
        tag.putFloat("initialYaw", initialYaw);
        tag.putBoolean("hintSent", hintSent);
        ListTag crafted = new ListTag();
        craftedMachines.forEach(item -> crafted.add(StringTag.valueOf(item)));
        tag.put("craftedMachines", crafted);
        return tag;
    }
}
