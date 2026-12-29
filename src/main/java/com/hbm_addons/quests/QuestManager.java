package com.hbm_addons.quests;

import com.hbm_addons.network.AddonNetwork;
import com.hbm_addons.config.AddonConfig;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemGuideBook;
import com.hbm.network.PacketDispatcher;
import com.hbm_addons.saveddata.QuestWorldData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber
public class QuestManager {



    private static final Map<String, QuestInstance> CLIENT_ACTIVE_QUESTS = new ConcurrentHashMap<>();
    private static final Set<String> CLIENT_COMPLETED_QUESTS = ConcurrentHashMap.newKeySet();

    public static void init() {
        HBMQuests.registerQuests();
    }

    // Получение мировых данных
    private static QuestWorldData getWorldData(Level level) {
        return level instanceof net.minecraft.server.level.ServerLevel server
                ? com.hbm_addons.intro.IntroSoyuzData.get(server).quests(server) : null;
    }

    // Клиентские методы
    public static void addLocalActiveQuest(String questId) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.level().isClientSide()) {
            CLIENT_ACTIVE_QUESTS.put(questId, new QuestInstance(questId));
        }
    }

    public static void removeLocalActiveQuest(String questId) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.level().isClientSide()) {
            CLIENT_ACTIVE_QUESTS.remove(questId);
        }
    }

    public static void completeLocalQuest(String questId) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.level().isClientSide()) {
            QuestDefinition def = HBMQuests.getQuest(questId);
            if (def != null && def.isOneTimeOnly()) {
                CLIENT_COMPLETED_QUESTS.add(questId);
            }
            CLIENT_ACTIVE_QUESTS.remove(questId);
        }
    }

    public static void syncQuestsForClient(Map<String, QuestInstance> activeQuests, Set<String> completedQuests) {
        CLIENT_ACTIVE_QUESTS.clear();
        CLIENT_ACTIVE_QUESTS.putAll(activeQuests);
        CLIENT_COMPLETED_QUESTS.clear();
        CLIENT_COMPLETED_QUESTS.addAll(completedQuests);
    }

    public static Map<String, QuestInstance> getClientPlayerQuests() {
        return new HashMap<>(CLIENT_ACTIVE_QUESTS);
    }

    public static Set<String> getCompletedQuestsClient() {
        return Set.copyOf(CLIENT_COMPLETED_QUESTS);
    }

    public static List<QuestDefinition> getAvailableQuestsClient() {
        List<QuestDefinition> available = new ArrayList<>();
        for (QuestDefinition quest : HBMQuests.getAllQuests()) {
            if (quest.isOneTimeOnly()) {
                if (!CLIENT_COMPLETED_QUESTS.contains(quest.getId()) && !CLIENT_ACTIVE_QUESTS.containsKey(quest.getId())) {
                    available.add(quest);
                }
            } else {
                QuestInstance inst = CLIENT_ACTIVE_QUESTS.get(quest.getId());
                if (inst == null || inst.isCompleted()) {
                    available.add(quest);
                }
            }
        }
        return available;
    }

    public static List<QuestInstance> getActiveQuestsClient() {
        List<QuestInstance> active = new ArrayList<>();
        for (QuestInstance inst : CLIENT_ACTIVE_QUESTS.values()) {
            if (!inst.isCompleted()) {
                QuestDefinition def = HBMQuests.getQuest(inst.getQuestId());
                if (def != null && !inst.isExpired(def.getTimeLimit())) active.add(inst);
            }
        }
        return active;
    }

    public static void assignQuest(Player player, String questId) {
        if (HBMQuests.isStory(questId)) return;
        if (!AddonConfig.enableQuests) return;
        if (player.level().isClientSide()) return;

        QuestDefinition def = HBMQuests.getQuest(questId);
        if (def == null) return;

        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return;

        UUID pid = player.getUUID();

        if (def.isOneTimeOnly()) {
            Set<String> completed = worldData.getCompletedOneTimeQuests(pid);
            if (completed.contains(questId)) return;
        }

        Map<String, QuestInstance> playerQuests = worldData.getPlayerQuests(pid);
        long activeCount = playerQuests.values().stream().filter(i -> !i.isCompleted()).count();
        if (activeCount >= AddonConfig.maxActiveQuests) return;

        QuestInstance existing = playerQuests.get(questId);
        if (existing != null && (!existing.isCompleted() || existing.isOnCooldown(def.getCooldown()))) return;

        playerQuests.put(questId, new QuestInstance(questId));
        if (player instanceof ServerPlayer serverPlayer) QuestRecipeUnlocks.grant(serverPlayer, def);
        worldData.setDirty();
        syncToClient(player);
        if (player instanceof ServerPlayer serverPlayer) com.hbm_addons.terminal.TerminalService.send(serverPlayer, true);

        Component message = Component.translatable("hbm.text.quest")
                .append(Component.translatable(def.getTitleKey()).withStyle(ChatFormatting.YELLOW))
                .append(Component.translatable("hbm.text.quest_accepted"));
        player.sendSystemMessage(message);

        player.playSound(SoundEvents.NOTE_BLOCK_BELL.get(), 1.0F, 1.0F);
    }

    public static void completeQuest(Player player, String questId) {
        if (HBMQuests.isStory(questId)) return;
        if (!AddonConfig.enableQuests) return;
        if (player.level().isClientSide()) return;

        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return;

        UUID pid = player.getUUID();
        Map<String, QuestInstance> playerQuests = worldData.getPlayerQuests(pid);
        if (playerQuests == null) return;

        QuestInstance instance = playerQuests.get(questId);
        if (instance == null || instance.isCompleted()) return;

        QuestDefinition def = HBMQuests.getQuest(questId);
        if (def == null) return;

        if (instance.isExpired(def.getTimeLimit())) {
            playerQuests.remove(questId);
            worldData.setDirty();
            syncToClient(player);
            return;
        }

        if (def.checkCompletion(player, instance)) {
            var intro = com.hbm_addons.intro.IntroSoyuzData.get((net.minecraft.server.level.ServerLevel) player.level());
            if (player.getUUID().equals(intro.owner) && intro.cargo != null) {
                intro.cargo.enqueue(def.getRewards());
                intro.cargo.refillReceiving();
                def.notifyReward(player);
            } else {
                def.giveRewards(player);
            }
            instance.setCompleted(true);

            if (def.isOneTimeOnly()) {
                worldData.getCompletedOneTimeQuests(pid).add(questId);
                playerQuests.remove(questId);
            } else {
                instance.setLastCompletionTime(System.currentTimeMillis());
            }
            worldData.setDirty();
            syncToClient(player);
        }
    }

    public static void recordCraft(ServerPlayer player, ItemStack crafted) {
        if (!AddonConfig.enableQuests || player.isCreative() || player.isSpectator() || crafted.isEmpty()) return;
        var intro = com.hbm_addons.intro.IntroSoyuzData.get(player.serverLevel());
        var changed = new ArrayList<QuestInstance>();
        for (var instance : getActiveQuests(player)) {
            if (HBMQuests.isStory(instance.getQuestId())
                    && (!player.getUUID().equals(intro.owner) || intro.phase != com.hbm_addons.intro.IntroSoyuzData.CLAIMED
                    || intro.cargo == null)) continue;
            var def = HBMQuests.getQuest(instance.getQuestId());
            if (def.advance(instance, QuestObjective.Kind.CRAFT, crafted, amount -> amount) > 0) changed.add(instance);
        }
        finishObjectives(player, changed);
    }

    public static int submitDelivery(ServerPlayer player, com.hbm_addons.supply.SupplyCargo cargo) {
        if (!AddonConfig.enableQuests || player.isSpectator() || player.isCreative()) return 0;
        var intro = com.hbm_addons.intro.IntroSoyuzData.get(player.serverLevel());
        if (!player.getUUID().equals(intro.owner) || cargo == null || intro.cargo != cargo) return 0;

        var active = getActiveQuests(player);
        active.sort(Comparator.comparingLong(QuestInstance::getStartTime).thenComparing(QuestInstance::getQuestId));
        var changed = new LinkedHashSet<QuestInstance>();
        var chamber = cargo.sending();
        int submitted = 0;
        for (int slot = 0; slot < chamber.getContainerSize(); slot++) {
            final int source = slot;
            for (var instance : active) {
                var stack = chamber.getItem(slot);
                if (stack.isEmpty()) break;
                var def = HBMQuests.getQuest(instance.getQuestId());
                int removed = def.advance(instance, QuestObjective.Kind.DELIVERY, stack,
                        amount -> chamber.removeItem(source, amount).getCount());
                if (removed > 0) {
                    submitted += removed;
                    changed.add(instance);
                }
            }
        }
        finishObjectives(player, changed);
        return submitted;
    }

    private static void finishObjectives(ServerPlayer player, Collection<QuestInstance> changed) {
        if (changed.isEmpty()) return;
        getWorldData(player.level()).setDirty();
        for (var instance : changed) {
            String id = instance.getQuestId();
            if (!HBMQuests.getQuest(id).objectivesMet(instance)) continue;
            if (HBMQuests.isStory(id)) {
                if (finishStory(player, id)) com.hbm_addons.intro.IntroSoyuzController.storyObjectivesComplete(player, id);
            } else {
                completeQuest(player, id);
            }
        }
        syncToClient(player);
    }

    public static void abandonQuest(Player player, String questId) {
        if (HBMQuests.isStory(questId)) return;
        if (!AddonConfig.enableQuests) return;
        if (player.level().isClientSide()) return;

        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return;

        UUID pid = player.getUUID();
        Map<String, QuestInstance> playerQuests = worldData.getPlayerQuests(pid);
        if (playerQuests == null) return;

        QuestInstance instance = playerQuests.get(questId);
        if (instance == null) return;

        QuestDefinition def = HBMQuests.getQuest(questId);
        if (def == null) return;

        playerQuests.remove(questId);
        worldData.setDirty();
        syncToClient(player);
    }

    public static List<QuestDefinition> getAvailableQuests(Player player) {
        if (player.level().isClientSide()) {
            return getAvailableQuestsClient();
        }

        UUID pid = player.getUUID();
        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return new ArrayList<>();

        Set<String> completedOneTime = worldData.getCompletedOneTimeQuests(pid);
        Map<String, QuestInstance> activeQuests = worldData.getPlayerQuests(pid);

        List<QuestDefinition> available = new ArrayList<>();
        for (QuestDefinition quest : HBMQuests.getAllQuests()) {
            if (quest.isOneTimeOnly()) {
                if (!completedOneTime.contains(quest.getId()) && !activeQuests.containsKey(quest.getId())) {
                    available.add(quest);
                }
            } else {
                QuestInstance inst = activeQuests.get(quest.getId());
                if (inst == null || inst.isCompleted()) {
                    available.add(quest);
                }
            }
        }
        return available;
    }

    public static List<QuestInstance> getActiveQuests(Player player) {
        if (player.level().isClientSide()) {
            return getActiveQuestsClient();
        }

        UUID pid = player.getUUID();
        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return new ArrayList<>();

        Map<String, QuestInstance> playerQuests = worldData.getPlayerQuests(pid);
        List<QuestInstance> active = new ArrayList<>();
        for (QuestInstance inst : playerQuests.values()) {
            if (!inst.isCompleted()) {
                QuestDefinition def = HBMQuests.getQuest(inst.getQuestId());
                if (def != null && !inst.isExpired(def.getTimeLimit())) active.add(inst);
            }
        }
        return active;
    }

    public static boolean hasActiveQuest(Player player, String questId) {
        if (player.level().isClientSide()) {
            return CLIENT_ACTIVE_QUESTS.containsKey(questId);
        }

        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return false;

        Map<String, QuestInstance> playerQuests = worldData.getPlayerQuests(player.getUUID());
        if (playerQuests == null) return false;
        QuestInstance inst = playerQuests.get(questId);
        return inst != null && !inst.isCompleted();
    }

    public static boolean hasCompletedQuest(Player player, String questId) {
        if (player.level().isClientSide()) {
            return CLIENT_COMPLETED_QUESTS.contains(questId);
        }

        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return false;

        UUID pid = player.getUUID();
        QuestDefinition def = HBMQuests.getQuest(questId);
        if (def == null) return false;

        if (def.isOneTimeOnly()) {
            return worldData.getCompletedOneTimeQuests(pid).contains(questId);
        } else {
            Map<String, QuestInstance> playerQuests = worldData.getPlayerQuests(pid);
            QuestInstance inst = playerQuests != null ? playerQuests.get(questId) : null;
            return inst != null && inst.isCompleted();
        }
    }

    /** Идемпотентная серверная активация без наград и сброса существующего прогресса. */
    public static void activateStory(ServerPlayer player, String id) {
        if (!AddonConfig.enableQuests || !HBMQuests.isStory(id)) return;
        QuestWorldData data = getWorldData(player.level());
        if (data.getCompletedOneTimeQuests(player.getUUID()).contains(id)) return;
        data.getPlayerQuests(player.getUUID()).computeIfAbsent(id, QuestInstance::new);
        QuestRecipeUnlocks.grant(player, HBMQuests.getQuest(id));
        data.setDirty();
        syncToClient(player);
    }

    /** Вызывается контроллером после проверки события; не использует выдачу наград API. */
    public static boolean finishStory(ServerPlayer player, String id) {
        if (!AddonConfig.enableQuests || !HBMQuests.isStory(id) || !hasActiveQuest(player, id)) return false;
        QuestWorldData data = getWorldData(player.level());
        if (!data.getCompletedOneTimeQuests(player.getUUID()).add(id)) return false;
        data.getPlayerQuests(player.getUUID()).remove(id);
        data.setDirty();
        syncToClient(player);
        return true;
    }

    public static void syncToClient(Player player) {
        if (!player.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            QuestWorldData worldData = getWorldData(player.level());
            if (worldData != null) {
                Map<String, QuestInstance> active = worldData.getPlayerQuests(player.getUUID());
                Set<String> completed = worldData.getCompletedOneTimeQuests(player.getUUID());
                active.values().stream().filter(instance -> !instance.isCompleted()).map(instance -> HBMQuests.getQuest(instance.getQuestId()))
                        .filter(Objects::nonNull).forEach(def -> QuestRecipeUnlocks.grant(serverPlayer, def));
                AddonNetwork.sendQuestSync(serverPlayer, active, completed);
            }
        }
    }



    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!AddonConfig.enableQuests) return;
        Player player = event.player;
        if (player.level().isClientSide()) return;

        for (QuestInstance inst : getActiveQuests(player)) {
            QuestDefinition def = HBMQuests.getQuest(inst.getQuestId());
            if (def != null && !inst.isCompleted()) {
                if (inst.isExpired(def.getTimeLimit())) {
                    QuestWorldData worldData = getWorldData(player.level());
                    if (worldData != null) {
                        worldData.getPlayerQuests(player.getUUID()).remove(inst.getQuestId());
                        worldData.setDirty();
                    }
                } else {
                    completeQuest(player, inst.getQuestId());
                }
            }
        }
    }

    public static Map<String, QuestInstance> getPlayerQuests(Player player) {
        if (player.level().isClientSide()) {
            return CLIENT_ACTIVE_QUESTS;
        }

        QuestWorldData worldData = getWorldData(player.level());
        if (worldData == null) return new HashMap<>();

        return worldData.getPlayerQuests(player.getUUID());
    }
}