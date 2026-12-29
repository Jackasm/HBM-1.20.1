package com.hbm.handler;

import com.google.common.collect.Multimap;
import com.hbm.advancements.ModCriteriaTriggers;
import com.hbm.api.quest.QuestHooks;
import com.hbm.blocks.IStepTickReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.bomb.BlockTaint;
import com.hbm.config.GeneralConfig;
import com.hbm.config.MobConfig;
import com.hbm.config.RadiationConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.ModEntities;
import com.hbm.entity.mob.CustomSkeleton;
import com.hbm.entity.mob.EntityCreeperTainted;
import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.entity.mob.util.MobUtil;
import com.hbm.entity.projectile.EntityBurningFOEQ;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.pollution.PollutionType;
import com.hbm.hazard.HazardSystem;
import com.hbm.itempool.ItemPool;
import com.hbm.itempool.ItemPoolHelper;
import com.hbm.items.IEquipReceiver;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModGunItems;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.armor.ArmorNo9;
import com.hbm.items.armor.ItemArmorMod;
import com.hbm.items.tool.ItemGuideBook;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.PlayerInformPacket;
import com.hbm.potion.HbmPotion;
import com.hbm.sound.ModSounds;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ModDamageSource;

import com.hbm.world.generator.TimedGenerator;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.util.*;

import static com.hbm.util.RefStrings.MODID;
import static com.hbm.util.ResLocation.ResLocation;

@Mod.EventBusSubscriber
public class ModEventHandler {

    private static final Random rand = new Random();
    // Transient attribute modifiers must be rebuilt whenever a living entity is loaded.
    private static final Map<LivingEntity, EnumMap<EquipmentSlot, ItemStack>> PREVIOUS_ARMOR = Collections.synchronizedMap(new WeakHashMap<>());


    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.level == null) return;
        if (event.level.isClientSide) return;

        Level level = event.level;
        long gameTime = level.getGameTime();

        // ===== PHASE START =====
        if (event.phase == TickEvent.Phase.START) {
            BossSpawnHandler.rollTheDice(level);
            TimedGenerator.automaton(level, 100);
        }

        // ===== PHASE END =====
        if (event.phase == TickEvent.Phase.END) {
            // Опасности предметов
            int tickrate = Math.max(1, ServerConfig.ITEM_HAZARD_DROP_TICKRATE);

            if (gameTime % tickrate == 0) {
                // Пересекающиеся области игроков не должны умножать опасность предмета.
                Set<Integer> processed = level.players().size() > 1 ? new HashSet<>() : null;
                for (Player player : level.players()) {
                    AABB area = player.getBoundingBox().inflate(64);
                    List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, area);
                    for (ItemEntity item : items) {
                        if (processed == null || processed.add(item.getId()))
                            HazardSystem.updateDroppedItem(item);
                    }
                }
            }

            // Обновление вагонов (если есть)
            // EntityRailCarBase.updateMotion(level);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.level == null) return;
        if (event.level.isClientSide) return;

        Level level = event.level;
        ArmorNo9.updateWorldHook(level);
    }

    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        ItemStack stack = event.getItem();

        if (!event.getEntity().level().isClientSide && event.getEntity() instanceof Player player) {
            var nbt = stack.getTag();
            if (nbt == null || !stack.getItem().isEdible()) return;

            if (nbt.getBoolean("ntmRedPill")) {
                player.addEffect(new MobEffectInstance(HbmPotion.DEATH.get(), 60 * 60 * 20, 0));
            }

            if (nbt.getBoolean("ntmCyanide")) {
                for (int i = 0; i < 10; i++) {
                    if (rand.nextBoolean()) {
                        player.hurt(ModDamageSource.euthanizedSelf(player), 1000);
                    } else {
                        player.hurt(ModDamageSource.euthanizedSelf2(player), 1000);
                    }
                }
            }

        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide) return;

        if (entity instanceof ItemEntity item && ArmorModHandler.pryMod(item.getItem(), ArmorModHandler.CLADDING).is(ModItems.CLADDING_OBSIDIAN.get())) {
            item.setInvulnerable(true);
        }

        // Обработка зомби
        if (entity instanceof Zombie zombie && !zombie.isBaby()) {
            decorateZombie(zombie);
        }

        // Обработка скелетов
        if (entity instanceof Skeleton skeleton) {
            // Проверяем тип сущности напрямую
            if (skeleton instanceof CustomSkeleton) {
                return;
            }
            if (skeleton.getType() == EntityType.SKELETON) {
                // Это обычный скелет, заменяем на кастомного
                replaceWithCustomSkeleton(skeleton, event);
            } else {
                // Stray или wither skeleton - просто декорируем
                decorateSkeleton(skeleton);
            }
        }
    }

    /**
     * Стартовый набор: медные инструменты порта (в 1.7.10 их не было — это
     * добавление автора порта). Раньше здесь выдавались ванильные каменные,
     * хотя медные уже были в игре.
     */
    private static void giveStarterKit(Player player) {
        int freeSlots = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).isEmpty()) {
                freeSlots++;
            }
        }

        ItemStack pickaxe = new ItemStack(ModToolItems.COPPER_PICKAXE.get());
        ItemStack axe = new ItemStack(ModToolItems.COPPER_AXE.get());
        ItemStack shovel = new ItemStack(ModToolItems.COPPER_SHOVEL.get());

        if (freeSlots >= 3) {
            player.getInventory().add(pickaxe);
            player.getInventory().add(axe);
            player.getInventory().add(shovel);
        } else {
            player.drop(pickaxe, false);
            player.drop(axe, false);
            player.drop(shovel, false);
        }
    }

    @SubscribeEvent
    public static void onIronSmelted(PlayerEvent.ItemSmeltedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !event.getSmelting().is(Items.IRON_INGOT)) return;

        // The original rolls once per smelting event, regardless of stack size.
        if (player.getRandom().nextInt(64) != 0) return;

        ItemStack lodestone = new ItemStack(ModItems.LODESTONE.get());
        if (!player.getInventory().add(lodestone)) {
            player.drop(lodestone, false);
        } else {
            player.inventoryMenu.broadcastChanges();
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        CompoundTag data = player.getPersistentData();

        if (player instanceof ServerPlayer serverPlayer) {
            Advancement rootAdvancement = serverPlayer.server.getAdvancements()
                    .getAdvancement(ResLocation(MODID, "root"));

            if (rootAdvancement != null) {
                AdvancementProgress progress = serverPlayer.getAdvancements()
                        .getOrStartProgress(rootAdvancement);
                if (!progress.isDone()) {
                    for (String criterion : progress.getRemainingCriteria()) {
                        progress.grantProgress(criterion);
                    }
                }
            }
        }

        // === СТАРТЕР-ПАК ===
        if (!data.getBoolean("hasReceivedStarterKit")) {
            giveStarterItems(player); // Книга
            // В одиночном мире с квестовым аддоном инструменты ждут в сюжетной капсуле.
            // Ядро использует существующий QuestHooks, не зависит от реализации аддона.
            if (!(player instanceof ServerPlayer starterPlayer)
                    || !starterPlayer.server.isSingleplayer()
                    || !QuestHooks.get().isAvailable()) {
                giveStarterKit(player);
            }
            data.putBoolean("hasReceivedStarterKit", true);
        }

        // === DUCK-СООБЩЕНИЕ ===
        if (!data.getBoolean("hasDucked") && MobConfig.enableDucks && player instanceof ServerPlayer serverPlayer) {
            PacketDispatcher.sendTo(new PlayerInformPacket("Press O to Duck!", 0, 30000), serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        CompoundTag oldData = event.getOriginal().getPersistentData();
        CompoundTag newData = event.getEntity().getPersistentData();

        newData.putBoolean("hasReceivedStarterKit", oldData.getBoolean("hasReceivedStarterKit"));
        newData.putBoolean("hasDucked", oldData.getBoolean("hasDucked"));
    }

    /**
     * Книга-гайд при первом входе — как задумано в 1.7.10 (там выдача была
     * закомментирована, но висел ровно этот код): стартовая книга под флагом
     * {@code enableGuideBook}. Раньше здесь выдавалась отладочная TEST через
     * damage — теперь тип задаёт сам предмет.
     */
    private static void giveStarterItems(Player player) {
        if (!GeneralConfig.enableGuideBookValue) return;
        ItemStack guideBook = new ItemStack(ModItems.BOOK_GUIDE.get());
        if (!player.getInventory().add(guideBook)) {
            player.drop(guideBook, false);
        }
    }

    private static void replaceWithCustomSkeleton(Skeleton old, EntityJoinLevelEvent event) {
        Level level = old.level();

        // Сохраняем данные старого скелета
        double x = old.getX();
        double y = old.getY();
        double z = old.getZ();
        float yRot = old.getYRot();
        float xRot = old.getXRot();
        float yHeadRot = old.getYHeadRot();
        float yBodyRot = old.yBodyRot;
        float health = old.getHealth();

        ItemStack mainHand = old.getMainHandItem().copy();
        ItemStack head = old.getItemBySlot(EquipmentSlot.HEAD).copy();
        ItemStack chest = old.getItemBySlot(EquipmentSlot.CHEST).copy();
        ItemStack legs = old.getItemBySlot(EquipmentSlot.LEGS).copy();
        ItemStack feet = old.getItemBySlot(EquipmentSlot.FEET).copy();

        // Отменяем добавление старого скелета
        event.setCanceled(true);

        // Создаём нового кастомного скелета
        CustomSkeleton newSkeleton = new CustomSkeleton(ModEntities.CUSTOM_SKELETON.get(), level);
        newSkeleton.setPos(x, y, z);
        newSkeleton.setYRot(yRot);
        newSkeleton.setXRot(xRot);
        newSkeleton.setYHeadRot(yHeadRot);
        newSkeleton.yBodyRot = yBodyRot;
        newSkeleton.setHealth(health);

        newSkeleton.setItemSlot(EquipmentSlot.MAINHAND, mainHand);
        newSkeleton.setItemSlot(EquipmentSlot.HEAD, head);
        newSkeleton.setItemSlot(EquipmentSlot.CHEST, chest);
        newSkeleton.setItemSlot(EquipmentSlot.LEGS, legs);
        newSkeleton.setItemSlot(EquipmentSlot.FEET, feet);

        level.addFreshEntity(newSkeleton);
        decorateSkeleton(newSkeleton);
    }

    private static void decorateZombie(Zombie zombie) {
        if (!MobConfig.enableMobGear) return;

        float soot = PollutionHandler.getPollution(zombie.level(), zombie.blockPosition(), PollutionType.SOOT);
        RandomSource rand = zombie.getRandom();

        // Шанс 0.5% при уровне сажи >2 надеть полный химзащитный костюм
        if (rand.nextFloat() < 0.005F && soot > 2) {
            MobUtil.equipFullSet(zombie,
                    ModArmorItems.HAZMAT_HELMET.get(),
                    ModArmorItems.HAZMAT_CHESTPLATE.get(),
                    ModArmorItems.HAZMAT_LEGGINGS.get(),
                    ModArmorItems.HAZMAT_BOOTS.get());
            return;
        }
        // Обычная экипировка
        MobUtil.assignItemsToEntity(zombie, MobUtil.COMMON_ARMOR_POOLS_SOOT, rand);
    }

    public static void decorateSkeleton(AbstractSkeleton skeleton) {
        if (!MobConfig.enableMobGear) return;

        float soot = PollutionHandler.getPollution(skeleton.level(), skeleton.blockPosition(), PollutionType.SOOT);
        RandomSource rand = skeleton.getRandom();

        // Сначала назначаем броню из ranged пулов
        MobUtil.assignItemsToEntity(skeleton, MobUtil.RANGED_ARMOR_POOLS_SOOT, rand);

        // Затем оружие
        ItemStack gun = getSkelegun(soot, rand);
        if (gun != null && !gun.isEmpty()) {
            skeleton.setItemSlot(EquipmentSlot.MAINHAND, gun);
        } else {
            skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        }
    }

    public static ItemStack getSkelegun(float soot, RandomSource rand) {
        if (!MobConfig.enableMobWeapons) return null;

        soot -= MobConfig.mobWeaponSootReduction;

        // Шанс получить оружие зависит от логарифма сажи
        if (rand.nextDouble() > Math.log(soot) * 0.25) return null;

        ItemPool gunPool;
        if (soot < 0.3) {
            // Особый пул для очень низкой сажи
            gunPool = new ItemPool()
                    .add(ItemPoolHelper.weighted(ModGunItems.GUN_PEPPERBOX.get(), 1, 5))
                    .add(ItemPoolHelper.empty(20));
        } else if (soot > 0.3 && soot < 1) {
            gunPool = MobUtil.GUN_POOLS.get(0.3);
        } else if (soot < 3) {
            gunPool = MobUtil.GUN_POOLS.get(1.0);
        } else if (soot < 5) {
            gunPool = MobUtil.GUN_POOLS.get(3.0);
        } else {
            gunPool = MobUtil.GUN_POOLS.get(5.0);
        }

        if (gunPool == null) return null;
        return gunPool.generateOne(rand);
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel level) {
            UniNodespace.unload(level);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        UniNodespace.stop();
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            // Redstone over Radio: очередь рассылки переезжает в читаемую карту
            // до тика мира — как в эталоне (ref:main/ModEventHandler.java:1054).
            com.hbm.tileentity.network.RTTYSystem.updateBroadcastQueue();
        }
        if (event.phase == TickEvent.Phase.END) {
            UniNodespace.tick();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {

        Player player = event.player;

        ArmorNo9.onPlayerTick(event);

        if (event.phase == TickEvent.Phase.END && !player.isSleeping() && (!player.level().isClientSide || player.isLocalPlayer())) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            ItemStack pack = ArmorModHandler.pryMod(chest, ArmorModHandler.PLATE_ONLY);
            if (pack.getItem() instanceof com.hbm.items.armor.JetpackBase jetpack) {
                ItemStack before = pack.copy();
                jetpack.onJetpackTick(pack, player.level(), player);
                if (!player.level().isClientSide && !ItemStack.matches(before, pack))
                    ArmorModHandler.applyMod(chest, pack);
            }
        }

        // One owner for the shared sprint modifier; also removes it when armor is unequipped.
        if (event.phase == TickEvent.Phase.END && !player.level().isClientSide) {
            com.hbm.items.armor.ItemModNightVision.tickPlayer(player);
            var stepHeight = player.getAttribute(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get());
            if (stepHeight != null) {
                UUID stepId = UUID.fromString("749b42dc-a500-4c36-b322-b7ce882cd21e");
                ItemStack wornChest = player.getItemBySlot(EquipmentSlot.CHEST);
                double extraStep = wornChest.getItem() instanceof ArmorFSB armor && ArmorFSB.hasFSBArmor(player)
                        ? armor.getStepSize() : 0;
                AttributeModifier previous = stepHeight.getModifier(stepId);
                if (previous != null && (extraStep == 0 || previous.getAmount() != extraStep)) {
                    stepHeight.removeModifier(stepId);
                    previous = null;
                }
                if (extraStep > 0 && previous == null) {
                    stepHeight.addTransientModifier(new AttributeModifier(stepId, "HBM armor step", extraStep, AttributeModifier.Operation.ADDITION));
                }
            }

            var speed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                UUID sprintId = UUID.fromString("6ab858ba-d712-485c-bae9-e5e765fc555a");
                ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
                double bonus = 0;
                if (player.isSprinting()) {
                    if (chest.is(ModArmorItems.DNS_CHESTPLATE.get()) && ArmorFSB.hasFSBArmor(player)) bonus = 0.25;
                    else if (chest.is(ModArmorItems.ENVSUIT_CHESTPLATE.get()) && ArmorFSB.hasFSBArmor(player)) bonus = 0.1;
                }
                AttributeModifier current = speed.getModifier(sprintId);
                if (current != null && (bonus == 0 || current.getAmount() != bonus)) {
                    speed.removeModifier(sprintId);
                    current = null;
                }
                if (bonus > 0 && current == null) {
                    speed.addTransientModifier(new AttributeModifier(sprintId, "HBM armor sprint", bonus, AttributeModifier.Operation.ADDITION));
                }
            }
        }

        if (event.phase == TickEvent.Phase.END && !player.getInventory().armor.get(2).isEmpty() &&
                player.getInventory().armor.get(2).getItem() instanceof ArmorFSB armorFSB) {
            armorFSB.handleTick(event);
        }

        if (event.phase == TickEvent.Phase.START) {
            int x = Mth.floor(player.getX());
            int y = Mth.floor(player.getY() - player.getMyRidingOffset() - 0.01); // yOffset заменён
            int z = Mth.floor(player.getZ());
            BlockState state = player.level().getBlockState(new BlockPos(x, y, z));
            Block b = state.getBlock();

            if (b instanceof IStepTickReceiver step && !player.getAbilities().flying) {
                step.onPlayerStep(player.level(), new BlockPos(x, y, z), player);
            }
        }

        if (!player.level().isClientSide && event.phase == TickEvent.Phase.START) {

            /// GHOST FIX START ///
            if (!Float.isFinite(player.getHealth()) || !Float.isFinite(player.getAbsorptionAmount())) {
                player.sendSystemMessage(Component.translatable("hbm.text.your_health_has_been_restored"));
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SYRINGE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                player.setHealth(player.getMaxHealth());
                player.setAbsorptionAmount(0);
            }
            /// GHOST FIX END ///

            /// BETA HEALTH START ///
            if (player.getInventory().hasAnyMatching(stack -> stack.is(ModItems.BETA.get()))) {

                if (player.getFoodData().getFoodLevel() > 10) {
                    player.heal(player.getFoodData().getFoodLevel() - 10);
                }

                if (player.getFoodData().getFoodLevel() != 10) {
                    // Устанавливаем уровень еды через отражение или через сеттер, если есть
                    // В 1.20.1 нет прямого сеттера, но можно использовать отражение
                    try {
                        Field food = FoodData.class.getDeclaredField("foodLevel");
                        food.setAccessible(true);
                        food.setInt(player.getFoodData(), 10);
                    } catch (Exception e) { }
                }
            }
            /// BETA HEALTH END ///


            /// NEW ITEM SYS START ///
            HazardSystem.updatePlayerInventory(player);
            /// NEW ITEM SYS END ///

            /// SYNC START ///
            if (player instanceof ServerPlayer serverPlayer) {
                PacketDispatcher.sendPermaSync(serverPlayer);
            }
            /// SYNC END ///
        }
    }

    @SubscribeEvent
    public static void onArmorLanding(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide
                || !ArmorFSB.hasFSBArmor(player)) return;
        if (!(player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorFSB armor)) return;

        if (event.getDistance() > 0.5F && armor.getFallSound() != null) {
            player.level().playSound(null, player.blockPosition(), armor.getFallSound(),
                    SoundSource.PLAYERS, 0.5F, 1.0F);
        }
        if (!armor.hasHardLanding() || event.getDistance() <= 10F) return;

        for (Entity target : player.level().getEntities(player, player.getBoundingBox().inflate(3, 0, 3),
                entity -> !(entity instanceof ItemEntity))) {
            double dx = target.getX() - player.getX();
            double dz = target.getZ() - player.getZ();
            double strength = 3.0 - Math.hypot(dx, dz);
            if (strength <= 0) continue;
            target.push(dx * strength * 2.0, strength * 0.1, dz * strength * 2.0);
            target.hurt(player.damageSources().playerAttack(player), (float) (strength * 10));
        }
    }

    @SubscribeEvent
    public static void onArmorModDamage(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide || event.getAmount() <= 0
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        for (ItemStack armor : event.getEntity().getArmorSlots()) {
            if (armor.isEmpty()) continue;
            for (ItemStack mod : ArmorModHandler.pryMods(armor)) {
                if (mod != null && !mod.isEmpty() && mod.getItem() instanceof ItemArmorMod armorMod) {
                    armorMod.modDamage(event, armor);
                    if (event.isCanceled() || event.getAmount() <= 0) return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        com.hbm.blocks.network.BlockConveyor.moveRider(entity);
        // Intentional port feature: equipped mobs emit light as well as players.
        if (!entity.level().isClientSide && !(entity instanceof Player)) {
            ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
            if (helmet.getItem() instanceof ArmorNo9) {
                ArmorNo9.handleMobLight(entity.level(), entity, helmet, entity.level().getGameTime());
            }
        }

        // Для получения предыдущего слота руки используем LastActionTracker или храним в NBT
        // В 1.20.1 нет прямого аналога previousEquipment, поэтому упростим
        ItemStack heldItem = entity.getMainHandItem();

        if (entity instanceof Player player) {
            // Проверяем, изменился ли предмет в руке (упрощённо)
            ItemStack prevHeld = player.getPersistentData().contains("prevHeld") ?
                    ItemStack.of(player.getPersistentData().getCompound("prevHeld")) : ItemStack.EMPTY;

            if (!ItemStack.isSameItem(prevHeld, heldItem) && heldItem.getItem() instanceof IEquipReceiver receiver) {
                receiver.onEquip(player, heldItem);
            }

            // Сохраняем текущий предмет для следующего тика
            CompoundTag tag = new CompoundTag();
            heldItem.save(tag);
            player.getPersistentData().put("prevHeld", tag);
        }

        // Обработка брони (слоты 1-4: ноги, грудь, голова, ноги? в 1.20.1 порядок другой)
        EquipmentSlot[] armorSlots = {
                EquipmentSlot.FEET,
                EquipmentSlot.LEGS,
                EquipmentSlot.CHEST,
                EquipmentSlot.HEAD
        };

        EnumMap<EquipmentSlot, ItemStack> previousArmor = PREVIOUS_ARMOR.computeIfAbsent(entity, ignored -> new EnumMap<>(EquipmentSlot.class));
        for (EquipmentSlot slot : armorSlots) {
            ItemStack prev = previousArmor.getOrDefault(slot, ItemStack.EMPTY);
            ItemStack armor = entity.getItemBySlot(slot);

            boolean reapply = !ItemStack.isSameItem(prev, armor) || !Arrays.equals(
                    Arrays.stream(ArmorModHandler.pryMods(prev)).map(mod -> mod == null ? null : mod.getItem()).toArray(),
                    Arrays.stream(ArmorModHandler.pryMods(armor)).map(mod -> mod == null ? null : mod.getItem()).toArray());

            if (!entity.level().isClientSide && reapply) {
                if (!prev.isEmpty() && ArmorModHandler.hasMods(prev)) {
                    for (ItemStack mod : ArmorModHandler.pryMods(prev)) {
                        if (mod != null && mod.getItem() instanceof ItemArmorMod armorMod) {
                            // Используем текущий слот (не создаём новую переменную)
                            if (slot != null) {
                                Multimap<Attribute, AttributeModifier> map = armorMod.getModifiers(slot, prev);
                                if (map != null && !map.isEmpty() && entity.getAttributes() != null) {
                                    entity.getAttributes().removeAttributeModifiers(map);
                                }
                            }
                        }
                    }
                }
            }

            if (!armor.isEmpty() && ArmorModHandler.hasMods(armor)) {
                for (ItemStack mod : ArmorModHandler.pryMods(armor)) {
                    if (mod != null && mod.getItem() instanceof ItemArmorMod armorMod) {
                        armorMod.modUpdate(entity, armor);
                        HazardSystem.applyHazards(mod, entity);

                        if (!entity.level().isClientSide && (reapply || armorMod instanceof com.hbm.items.armor.ItemModHealth)) {
                            // Reconcile missing health modifiers even if equipment has not changed.
                            Multimap<Attribute, AttributeModifier> map = armorMod.getModifiers(slot, armor);
                            if (map != null && !map.isEmpty() && entity.getAttributes() != null) {
                                if (reapply) {
                                    entity.getAttributes().addTransientAttributeModifiers(map);
                                } else {
                                    // Do not remove/re-add an existing modifier every tick.
                                    for (var entry : map.entries()) {
                                        var attribute = entity.getAttribute(entry.getKey());
                                        if (attribute != null && attribute.getModifier(entry.getValue().getId()) == null) {
                                            attribute.addTransientModifier(entry.getValue());
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Сохраняем текущий слот брони для следующего тика
            previousArmor.put(slot, armor.copy());
        }

        // Вызываем обработчик эффектов
        EntityEffectHandler.onUpdate(entity);

        // Для не-игроков обновляем опасности инвентаря
        if (!entity.level().isClientSide && !(entity instanceof Player)) {
            HazardSystem.updateLivingInventory(entity);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        // Проверяем, что умерший — это наш заражённый крипер
        if (entity instanceof EntityCreeperTainted creeper && !entity.level().isClientSide) {
            // Проверяем правило моб-грифинга
            boolean griefing = entity.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
            if (griefing) {
                spreadTaint(creeper);
            }
        }
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
    public void onArmorRevive(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        for (ItemStack armor : entity.getArmorSlots()) {
            ItemStack mod = ArmorModHandler.pryMod(armor, ArmorModHandler.EXTRA);
            if (mod.getItem() instanceof com.hbm.items.armor.ItemModRevive) {
                int uses = mod.getDamageValue() + 1;
                if (uses >= mod.getMaxDamage()) {
                    ArmorModHandler.removeMod(armor, ArmorModHandler.EXTRA);
                } else {
                    mod.setDamageValue(uses);
                    ArmorModHandler.applyMod(armor, mod);
                }
                entity.setHealth(entity.getMaxHealth());
                entity.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 60, 99));
                event.setCanceled(true);
                return;
            }
            if (mod.getItem() instanceof com.hbm.items.armor.ItemModShackles
                    && HbmLivingProps.getRadiation(entity) < 1000F) {
                // Shackles are not damageable items; store their use counter separately.
                int uses = Math.min(1000, Math.max(0, mod.getOrCreateTag().getInt("ntm_revives")) + 1);
                mod.getOrCreateTag().putInt("ntm_revives", uses);
                ArmorModHandler.applyMod(armor, mod);
                entity.setHealth(entity.getMaxHealth());
                HbmLivingProps.incrementRadiation(entity, (float) uses * uses);
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public void onEntityDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getSource();
        Level level = entity.level();

        // Сброс радиации
        HbmLivingProps.setRadiation(entity, 0);

        if (level.isClientSide) return;

        // Катаклизм
        if (GeneralConfig.enableCataclysmValue) {
            EntityBurningFOEQ foeq = new EntityBurningFOEQ(ModEntities.BURNING_FOEQ.get(), level);
            foeq.setPos(entity.getX(), 500, entity.getZ());
            level.addFreshEntity(foeq);
        }

        // Заражённый крипер убитый Boxcar
        if (entity instanceof EntityCreeperTainted && source.is(ModDamageSource.BOXCAR)) {
            AABB box = entity.getBoundingBox().inflate(50, 50, 50);
            List<Player> players = level.getEntitiesOfClass(Player.class, box);
            for (Player player : players) {
                if (player instanceof ServerPlayer sp) {
                    ModCriteriaTriggers.BOB_HIDDEN.trigger(sp);
                }
            }
        }

        // Дроп с мобов от игрока (не фейкового)
        if (source.getEntity() instanceof Player killer && !(killer instanceof FakePlayer)) {

            RandomSource rand = entity.getRandom();

            if (entity instanceof Spider && rand.nextInt(500) == 0) {
                entity.spawnAtLocation(ModItems.SPIDER_MILK.get());
            }

            if (entity instanceof CaveSpider && rand.nextInt(100) == 0) {
                entity.spawnAtLocation(ModItems.SERUM.get());
            }

            if (entity instanceof Animal && rand.nextInt(500) == 0) {
                entity.spawnAtLocation(ModItems.BANDAID.get());
            }

            if (entity instanceof Enemy) {
                if (rand.nextInt(1000) == 0) {
                    entity.spawnAtLocation(ModItems.HEART_PIECE.get());
                }
                if (rand.nextInt(250) == 0) {
                    entity.spawnAtLocation(ModItems.KEY_RED_CRACKED.get());
                }
                if (rand.nextInt(250) == 0) {
                    entity.spawnAtLocation(ModItems.LAUNCH_CODE_PIECE.get());
                }
            }

            if (entity instanceof EntityCyberCrab && rand.nextInt(500) == 0) {
                entity.spawnAtLocation(ModItems.WD40.get());
            }
        }
    }

    private static void spreadTaint(EntityCreeperTainted creeper) {
        RandomSource rand = creeper.getRandom();
        boolean trails = ServerConfig.TAINT_TRAILS; // используйте свой конфиг

        Level level = creeper.level();
        double x = creeper.getX();
        double y = creeper.getY();
        double z = creeper.getZ();

        if (creeper.isPowered()) {
            for (int i = 0; i < 255; i++) {
                int a = rand.nextInt(15) + (int) x - 7;
                int b = rand.nextInt(15) + (int) y - 7;
                int c = rand.nextInt(15) + (int) z - 7;
                BlockPos pos = new BlockPos(a, b, c);
                BlockState state = level.getBlockState(pos);

                if (!state.isAir() && state.isSolidRender(level, pos)) {
                    int meta = trails ? rand.nextInt(3) : rand.nextInt(3) + 5;
                    level.setBlock(pos, ModBlocks.TAINT.get().defaultBlockState().setValue(BlockTaint.META, meta), 2);
                }
            }
        } else {
            for (int i = 0; i < 85; i++) {
                int a = rand.nextInt(7) + (int) x - 3;
                int b = rand.nextInt(7) + (int) y - 3;
                int c = rand.nextInt(7) + (int) z - 3;
                BlockPos pos = new BlockPos(a, b, c);
                BlockState state = level.getBlockState(pos);

                if (!state.isAir() && state.isSolidRender(level, pos)) {
                    int meta = trails ? rand.nextInt(3) + 4 : rand.nextInt(6) + 10;
                    level.setBlock(pos, ModBlocks.TAINT.get().defaultBlockState().setValue(BlockTaint.META, meta), 2);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {

        Player player = event.getPlayer();

        if (!(player instanceof ServerPlayer serverPlayer))
            return;

        Level level = player.level();
        BlockPos pos = event.getPos();
        BlockState state = event.getState();
        Block block = state.getBlock();

        if (block == ModBlocks.STONE_GNEISS.get()) {
            Advancement advancement = serverPlayer.server.getAdvancements()
                    .getAdvancement(ResLocation(MODID, "stratum"));
            if (advancement != null) {
                AdvancementProgress progress = serverPlayer.getAdvancements()
                        .getOrStartProgress(advancement);
                if (!progress.isDone()) {
                    ModCriteriaTriggers.STRATUM.trigger(serverPlayer);
                    event.setExpToDrop(500);
                }
            }
        }

        if (block == Blocks.COAL_ORE || block == Blocks.COAL_BLOCK ||
                block == ModBlocks.ORE_LIGNITE.get() || block == Blocks.DEEPSLATE_COAL_ORE ||
                block == ModBlocks.ORE_LIGNITE_DEEPSLATE.get()) {

            RandomSource rand = level.random;

            for (Direction dir : Direction.values()) {
                BlockPos offPos = pos.relative(dir);

                if (rand.nextInt(2) == 0 && level.getBlockState(offPos).isAir()) {
                    level.setBlock(offPos, ModBlocks.GAS_COAL.get().defaultBlockState(), 3);
                }
            }
        }

        if (RadiationConfig.ENABLE_POLLUTION && RadiationConfig.ENABLE_LEAD_FROM_BLOCKS) {
            if (!ArmorRegistry.hasProtection(player, 3, ArmorRegistry.HazardClass.PARTICLE_FINE)) {

                float metal = PollutionHandler.getPollution(level, pos, PollutionType.HEAVYMETAL);

                if (metal < 5) return;

                if (metal < 10) {
                    player.addEffect(new MobEffectInstance(HbmPotion.LEAD.get(), 100, 0));
                } else if (metal < 25) {
                    player.addEffect(new MobEffectInstance(HbmPotion.LEAD.get(), 100, 1));
                } else {
                    player.addEffect(new MobEffectInstance(HbmPotion.LEAD.get(), 100, 2));
                }
            }
        }
    }

}
