package com.hbm_addons.intro;

import com.hbm.util.RefStrings;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.main.AddonRegistry;
import com.hbm_addons.network.AddonNetwork;
import com.hbm.tileentity.storage.TileEntitySoyuzCapsule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.hbm.entity.ModEntities;
import com.hbm.entity.mob.EntityPigeon;
import com.hbm_addons.supply.SupplyCargo;
import com.hbm_addons.quests.HBMQuests;
import com.hbm_addons.quests.QuestManager;
import com.hbm.blocks.ModBlocks;

/** Первая и единственная доставка терминала в одиночном мире. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID)
public final class IntroSoyuzController {
    private IntroSoyuzController() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && AddonConfig.enableQuests) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && AddonConfig.enableQuests) sync(player);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && AddonConfig.enableQuests) sync(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !AddonConfig.enableQuests) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level) || !level.dimension().equals(Level.OVERWORLD)) return;
        // Параллельные сюжетные капсулы в SMP не проектируем до отдельного решения владельца.
        if (!level.getServer().isSingleplayer() || player.isCreative() || player.isSpectator()) return;

        IntroSoyuzData data = IntroSoyuzData.get(level);
        if (data.phase == IntroSoyuzData.NONE) {
            data.phase = IntroSoyuzData.PENDING;
            data.owner = player.getUUID();
            data.delivery = UUID.randomUUID();
            data.requestedAt = level.getGameTime() + 5;
            data.setDirty();
            sync(player);
            return;
        }
        if (!player.getUUID().equals(data.owner)) return;

        if (data.phase == IntroSoyuzData.CLAIMED && level.getGameTime() % 20 == 0
                && !data.birdsCompleted && HBMQuests.INDUSTRIAL_START.stream()
                .anyMatch(id -> QuestManager.hasCompletedQuest(player, id))) {
            if (tryBirds(player, data)) sync(player);
        }

        if (data.phase == IntroSoyuzData.PENDING && level.getGameTime() >= data.requestedAt) {
            if (data.origin == null) {
                // Снимок первого валидного игрового направления, дальнейшие повороты не влияют.
                data.origin = player.blockPosition().immutable();
                data.initialYaw = player.getYRot();
                data.requestedAt = level.getGameTime() + 15;
                data.setDirty();
                return;
            }
            if (player.distanceToSqr(data.origin.getX() + 0.5D,
                    data.origin.getY() + 0.5D, data.origin.getZ() + 0.5D) > 128.0D * 128.0D) {
                data.requestedAt = level.getGameTime() + 40;
                data.setDirty();
                return;
            }
            BlockPos pos = findLanding(level, data);
            if (pos == null) {
                data.requestedAt = level.getGameTime() + 40;
                data.setDirty();
                return;
            }
            IntroSoyuzEntity entity = new IntroSoyuzEntity(AddonRegistry.INTRO_SOYUZ.get(), level);
            entity.configure(pos, data.delivery);
            entity.setPos(pos.getX() + 0.5D, pos.getY() + 19.0D, pos.getZ() + 0.5D);
            if (!level.addFreshEntity(entity)) return;

            data.phase = IntroSoyuzData.DESCENDING;
            data.landing = pos;
            data.fallingEntity = entity.getUUID();
            data.setDirty();
            if (!data.hintSent) {
                player.sendSystemMessage(Component.translatable("hbm.intro.hint"));
                data.hintSent = true;
                data.setDirty();
            }
            sync(player);
        } else if (data.phase == IntroSoyuzData.DESCENDING
                && data.fallingEntity != null && level.getGameTime() % 80 == 0
                && data.landing != null && level.hasChunkAt(data.landing)
                && level.getEntity(data.fallingEntity) == null) {
            // Техническая потеря entity после рестарта: тот же deliveryId, не второй терминал.
            if (level.getBlockEntity(data.landing) instanceof com.hbm_addons.supply.TileEntityCorporateSoyuzCapsule capsule
                    && data.delivery.equals(capsule.delivery())) {
                data.phase = IntroSoyuzData.LANDED;
            } else {
                data.phase = IntroSoyuzData.PENDING;
                data.landing = null;
                data.requestedAt = level.getGameTime() + 40;
            }
            data.fallingEntity = null;
            data.setDirty();
            sync(player);
        }
    }

    /** Поиск ничего не строит: сначала суша, затем свободная водная площадка под плот. */
    public static BlockPos findLanding(ServerLevel level, IntroSoyuzData data) {
        double radians = Math.toRadians(data.initialYaw);
        double forwardX = -Math.sin(radians);
        double forwardZ = Math.cos(radians);
        double rightX = forwardZ;
        double rightZ = -forwardX;
        for (boolean water : new boolean[]{false, true}) {
            for (int distance : new int[]{30, 26, 35, 22, 40}) {
                for (int side : new int[]{5, -5, 0, 9, -9}) {
                    int x = (int) Math.floor(data.origin.getX() + 0.5D + forwardX * distance + rightX * side);
                    int z = (int) Math.floor(data.origin.getZ() + 0.5D + forwardZ * distance + rightZ * side);
                    BlockPos column = new BlockPos(x, data.origin.getY(), z);
                    if (!level.hasChunkAt(column)) continue;
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + (water ? 1 : 0);
                    if (y + 19 > level.getMaxBuildHeight() - 2) continue;
                    BlockPos target = new BlockPos(x, y, z);
                    if (!(water ? canCreateRaft(level, target) : canLand(level, target))) continue;
                    return target;
                }
            }
        }
        return null;
    }

    /** Суша/готовый плот либо вода, над которой можно создать настил без разрушений. */
    public static boolean canLand(ServerLevel level, BlockPos target) {
        if (!level.hasChunkAt(target) || !level.getBlockState(target).isAir()
                || !level.getBlockState(target.above()).isAir()) return false;
        BlockPos below = target.below();
        BlockState support = level.getBlockState(below);
        return (support.getFluidState().isEmpty()
                && (support.is(BlockTags.LEAVES) || support.is(ModBlocks.WOOD_STRUCTURE_ROOF.get())
                || support.isFaceSturdy(level, below, Direction.UP))) || canCreateRaft(level, target);
    }

    private static boolean canCreateRaft(ServerLevel level, BlockPos target) {
        if (target.getY() < level.getMinBuildHeight() + 2 || target.getY() + 1 >= level.getMaxBuildHeight()) return false;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            BlockPos deck = target.offset(x, -1, z);
            // Проверяем всю площадку до первой записи; не подгружаем соседние чанки.
            if (!level.hasChunkAt(deck) || !level.getBlockState(deck).isAir()
                    || !level.getBlockState(deck.above()).isAir()
                    || !level.getFluidState(deck.below()).is(FluidTags.WATER)) return false;
        }
        return level.getBlockState(target.above()).isAir();
    }

    /** Строится только после проверки deliveryId непосредственно перед установкой капсулы. */
    public static boolean prepareLanding(ServerLevel level, BlockPos target) {
        if (!canLand(level, target)) return false;
        if (!canCreateRaft(level, target)) return true;
        java.util.List<BlockPos> placed = new java.util.ArrayList<>();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            BlockPos deck = target.offset(x, -1, z);
            if (!level.setBlock(deck, ModBlocks.WOOD_STRUCTURE_ROOF.get().defaultBlockState(), 2)) {
                // До установки тут был воздух: отменяем только созданные этим вызовом части.
                for (BlockPos rollback : placed) level.removeBlock(rollback, false);
                return false;
            }
            placed.add(deck);
        }
        for (BlockPos deck : placed) level.blockUpdated(deck, ModBlocks.WOOD_STRUCTURE_ROOF.get());
        return true;
    }

    /** WOOD_STRUCTURE_ROOF имеет высоту 3/16: модель и коллизия стоят на настиле. */
    public static double capsuleOffset(BlockGetter level, BlockPos target) {
        return level.getBlockState(target.below()).is(ModBlocks.WOOD_STRUCTURE_ROOF.get()) ? -13D / 16D : 0;
    }

    public static double landingHeight(ServerLevel level, BlockPos target) {
        return target.getY() + (canCreateRaft(level, target) ? -13D / 16D : capsuleOffset(level, target));
    }

    public static void onCorporateCapsuleOpened(ServerPlayer player, com.hbm_addons.supply.TileEntityCorporateSoyuzCapsule capsule) {
        if (!AddonConfig.enableQuests || !(player.level() instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD) || capsule.getLevel() != level) return;
        IntroSoyuzData data = IntroSoyuzData.get(level);
        if (data.phase != IntroSoyuzData.LANDED || data.delivery == null
                || !data.delivery.equals(capsule.delivery())
                || !capsule.getBlockPos().equals(data.landing)
                || !player.getUUID().equals(data.owner) || !capsule.owns(player)) return;

        installTerminal(player);
    }

    /** Триггер установки можно заменить получением предмета без изменения квестов. */
    public static boolean installTerminal(ServerPlayer player) {
        if (!AddonConfig.enableQuests) return false;
        IntroSoyuzData data = IntroSoyuzData.get(player.serverLevel());
        if (!player.getUUID().equals(data.owner) || data.terminal != TerminalState.NOT_INSTALLED) return false;
        data.terminal = TerminalState.ACTIVE;
        data.phase = IntroSoyuzData.CLAIMED;
        data.setDirty();
        QuestManager.activateStory(player, HBMQuests.FIND);
        QuestManager.finishStory(player, HBMQuests.FIND);
        refreshIndustry(player, data);
        player.sendSystemMessage(Component.translatable("hbm.intro.terminal.installed"));
        sync(player);
        return true;
    }

    @SubscribeEvent
    public static void onCraft(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) QuestManager.recordCraft(player, event.getCrafting());
    }

    /** Сюжетные события следуют за выполнением серверных целей задания. */
    public static void storyObjectivesComplete(ServerPlayer player, String id) {
        if (!AddonConfig.enableQuests) return;
        IntroSoyuzData data = IntroSoyuzData.get(player.serverLevel());
        if (!player.getUUID().equals(data.owner)) return;
        if (HBMQuests.FURNACE.equals(id)) {
            player.sendSystemMessage(Component.translatable("hbm.intro.furnace.completed"));
        } else if (HBMQuests.PRESS.equals(id)) {
            player.sendSystemMessage(Component.translatable("hbm.intro.press.completed"));
        } else if (HBMQuests.ANVIL.equals(id)) {
            player.sendSystemMessage(Component.translatable("hbm.intro.anvil.sleeping_bag"));
        } else if (HBMQuests.AMMO_PRESS.equals(id)) {
            player.sendSystemMessage(Component.translatable("hbm.intro.ammo_press.casing_bag"));
        }
        if (HBMQuests.INDUSTRIAL_START.contains(id)) tryBirds(player, data);
        data.setDirty();
        sync(player);
    }

    private static void refreshIndustry(ServerPlayer player, IntroSoyuzData data) {
        for (String id : HBMQuests.INDUSTRIAL_START) {
            if (!QuestManager.hasActiveQuest(player, id)) QuestManager.activateStory(player, id);
        }
        if (data.cargo != null) {
            var cargo = data.cargo;
            boolean issued = false;
            for (String id : List.of(HBMQuests.FIND, HBMQuests.FURNACE, HBMQuests.PRESS, HBMQuests.ANVIL,
                    HBMQuests.AMMO_PRESS, HBMQuests.CRUCIBLE)) {
                if (QuestManager.hasCompletedQuest(player, id))
                    issued |= HBMQuests.storyShipment(id).map(cargo::issue).orElse(false);
            }
            if (data.birdsCompleted) {
                issued |= cargo.issue(SupplyCargo.Shipment.WEAPON);
                issued |= cargo.issue(SupplyCargo.Shipment.AMMO);
            }
            if (issued) {
                cargo.refillReceiving();
                data.setDirty();
            }
        }
        if (HBMQuests.INDUSTRIAL_START.stream().allMatch(id -> QuestManager.hasCompletedQuest(player, id))) {
            QuestManager.activateStory(player, HBMQuests.BLAST_FURNACE);
        }
        if (QuestManager.hasCompletedQuest(player, HBMQuests.BLAST_FURNACE)) {
            QuestManager.activateStory(player, HBMQuests.ANVIL_TIER_2);
        }
        if (QuestManager.hasCompletedQuest(player, HBMQuests.ANVIL_TIER_2)) {
            for (String id : HBMQuests.TIER_TWO) {
                if (!QuestManager.hasActiveQuest(player, id) && !QuestManager.hasCompletedQuest(player, id)) {
                    QuestManager.activateStory(player, id);
                }
            }
        }
        if (data.birdsCompleted) QuestManager.activateStory(player, HBMQuests.AMMO_PRESS);
    }

    private static boolean tryBirds(ServerPlayer player, IntroSoyuzData data) {
        if (data.birdsCompleted || data.cargo == null || data.landing == null || data.delivery == null) return false;
        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(Level.OVERWORLD) || !level.hasChunkAt(data.landing)
                || !(level.getBlockEntity(data.landing) instanceof com.hbm_addons.supply.TileEntityCorporateSoyuzCapsule capsule)
                || !data.delivery.equals(capsule.delivery())) return false;

        int count = 15 + level.random.nextInt(6);
        var flock = new ArrayList<EntityPigeon>(count);
        for (BlockPos pos : BlockPos.spiralAround(data.landing, 8, Direction.EAST, Direction.SOUTH)) {
            if (pos.distSqr(data.landing) < 9 || !level.hasChunkAt(pos)) continue;
            BlockPos spawn = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
            if (Math.abs(spawn.getY() - data.landing.getY()) > 5) continue;
            boolean aboveWater = level.getFluidState(spawn.below()).is(FluidTags.WATER);
            if (aboveWater) spawn = spawn.above(3);
            else if (!level.getBlockState(spawn.below()).isFaceSturdy(level, spawn.below(), Direction.UP)) continue;
            if (level.isOutsideBuildHeight(spawn) || !level.getWorldBorder().isWithinBounds(spawn)
                    || !level.getFluidState(spawn).isEmpty()) continue;
            EntityPigeon pigeon = ModEntities.PIGEON.get().create(level);
            if (pigeon == null) return false;
            pigeon.moveTo(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, level.random.nextFloat() * 360, 0);
            if (!level.noCollision(pigeon)) continue;
            if (aboveWater) pigeon.setFlyingState(com.hbm.entity.mob.IFlyingCreature.STATE_FLYING);
            flock.add(pigeon);
            if (flock.size() == count) break;
        }
        if (flock.size() != count) return false;
        for (int i = 0; i < flock.size(); i++) {
            if (level.addFreshEntity(flock.get(i))) continue;
            for (int spawned = 0; spawned < i; spawned++) flock.get(spawned).discard();
            return false;
        }
        data.birdsCompleted = true;
        data.cargo.issue(SupplyCargo.Shipment.WEAPON);
        data.cargo.issue(SupplyCargo.Shipment.AMMO);
        data.cargo.refillReceiving();
        data.setDirty();
        player.sendSystemMessage(Component.translatable("hbm.intro.birds.announcement"));
        return true;
    }

    public static void markIntroSeen(ServerPlayer player) {
        if (!AddonConfig.enableQuests) return;
        IntroSoyuzData data = IntroSoyuzData.get(player.serverLevel());
        if (!player.getUUID().equals(data.owner) || data.terminal != TerminalState.ACTIVE || data.introSeen) return;
        data.introSeen = true;
        data.setDirty();
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        if (!AddonConfig.enableQuests) return;
        IntroSoyuzData data = IntroSoyuzData.get(player.serverLevel());
        if (!player.getUUID().equals(data.owner)) {
            AddonNetwork.sendIntroSync(player, new com.hbm_addons.network.client.IntroSyncPacket());
            return;
        }
        // Восстанавливаем запись старого среза #306, не повторяя одноразовые сообщения.
        if (data.phase != IntroSoyuzData.NONE) {
            QuestManager.activateStory(player, HBMQuests.FIND);
            if (data.phase == IntroSoyuzData.CLAIMED) {
                QuestManager.finishStory(player, HBMQuests.FIND);
                refreshIndustry(player, data);
            }
        }
        QuestManager.syncToClient(player);
        AddonNetwork.sendIntroSync(player, new com.hbm_addons.network.client.IntroSyncPacket(data.phase,
                data.landing, data.terminal, data.introSeen,
                QuestManager.hasCompletedQuest(player, HBMQuests.FIND),
                QuestManager.hasCompletedQuest(player, HBMQuests.FURNACE),
                QuestManager.hasCompletedQuest(player, HBMQuests.ANVIL)));
        com.hbm_addons.terminal.TerminalService.send(player, true);
    }

    public static void syncOwner(ServerLevel level, IntroSoyuzData data) {
        if (data.owner == null || !AddonConfig.enableQuests) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(data.owner);
        if (player != null) sync(player);
    }
}
