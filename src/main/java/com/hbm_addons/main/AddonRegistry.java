package com.hbm_addons.main;

import com.hbm.api.quest.QuestHooks;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModToolItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.List;
import com.hbm.datagen.models.ItemModelFormat;
import com.hbm.datagen.models.ItemModelType;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.entity.mob.EntityEncounterVillager;
import com.hbm_addons.intro.IntroSoyuzEntity;
import com.hbm_addons.items.ItemCorporateKit;
import com.hbm_addons.items.ItemQuestBook;
import com.hbm_addons.network.AddonNetwork;
import com.hbm_addons.quests.AddonQuestHooks;
import com.hbm_addons.quests.QuestManager;
import com.hbm_addons.util.EncounterPools;
import com.hbm.util.RefStrings;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class AddonRegistry {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, RefStrings.MODID);

    /** Предметы аддона: книга квестов. */
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RefStrings.MODID);

    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, RefStrings.MODID);
    public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> TILES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, RefStrings.MODID);
    public static final RegistryObject<net.minecraft.world.level.block.Block> CORPORATE_SOYUZ =
            BLOCKS.register("corporate_soyuz_capsule", com.hbm_addons.supply.BlockCorporateSoyuzCapsule::new);
    public static final RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<com.hbm_addons.supply.TileEntityCorporateSoyuzCapsule>> CORPORATE_SOYUZ_TILE =
            TILES.register("corporate_soyuz_capsule", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder
                    .of(com.hbm_addons.supply.TileEntityCorporateSoyuzCapsule::new, CORPORATE_SOYUZ.get()).build(null));
    public static final RegistryObject<Item> EMPLOYMENT_FORMS =
            ITEMS.register("employment_forms_stack", com.hbm_addons.items.ItemEmploymentForms::new);

    public static final RegistryObject<net.minecraft.world.level.block.Block> SLEEPING_BAG_BLOCK =
            BLOCKS.register("sleeping_bag", () -> new com.hbm_addons.supply.BlockSleepingBag(
                    net.minecraft.world.level.block.state.BlockBehaviour.Properties
                            .copy(net.minecraft.world.level.block.Blocks.GREEN_BED)));
    public static final RegistryObject<Item> SLEEPING_BAG =
            ITEMS.register("sleeping_bag", () -> new net.minecraft.world.item.BedItem(
                    SLEEPING_BAG_BLOCK.get(), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CORPORATE_TOOLS_KIT =
            ITEMS.register("corporate_tools_kit", () -> new ItemCorporateKit(() -> List.of(
                    new ItemStack(ModToolItems.COPPER_PICKAXE.get()), new ItemStack(ModToolItems.COPPER_AXE.get()),
                    new ItemStack(ModToolItems.COPPER_SHOVEL.get()), new ItemStack(ModToolItems.COPPER_SWORD.get()))));

    public static final RegistryObject<Item> CORPORATE_ROBES_KIT =
            ITEMS.register("corporate_robes_kit", () -> new ItemCorporateKit(() -> List.of(
                    new ItemStack(ModArmorItems.ROBES_HELMET.get()), new ItemStack(ModArmorItems.ROBES_CHESTPLATE.get()),
                    new ItemStack(ModArmorItems.ROBES_LEGGINGS.get()), new ItemStack(ModArmorItems.ROBES_BOOTS.get()))));

    public static final RegistryObject<Item> CORPORATE_PRODUCE_BAG =
            ITEMS.register("corporate_produce_bag", () -> new ItemCorporateKit(() -> List.of(
                    new ItemStack(Items.POTATO, 16), new ItemStack(Items.BEETROOT, 16),
                    new ItemStack(Items.CARROT, 16), new ItemStack(Items.BREAD, 16))));
    public static final Map<RegistryObject<Item>, ItemModelType> ADDON_MODELS = new LinkedHashMap<>();
    public static final Map<RegistryObject<Item>, Object[]> ADDON_MODEL_DATA = new LinkedHashMap<>();

    public static final RegistryObject<Item> QUEST_BOOK =
            registerItem("quest_book", ItemQuestBook::new, ItemModelType.GENERATED, ItemModelFormat.LEGACY_EXACT);

    private static RegistryObject<Item> registerItem(String name, java.util.function.Supplier<Item> supplier,
                                                     ItemModelType modelType, Object... modelData) {
        RegistryObject<Item> item = ITEMS.register(name, supplier);
        ADDON_MODELS.put(item, modelType);
        if (modelData.length > 0) {
            ADDON_MODEL_DATA.put(item, modelData);
        }
        return item;
    }

    public static final RegistryObject<EntityType<EntityEncounterVillager>> ENCOUNTER_VILLAGER =
            ENTITIES.register("encounter_villager",
                    () -> EntityType.Builder
                            .of(EntityEncounterVillager::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(10)
                            .build("encounter_villager"));

    /** Единственная сюжетная капсула. Не заменяет обычные Soyuz worldgen-капсулы. */
    public static final RegistryObject<EntityType<IntroSoyuzEntity>> INTRO_SOYUZ =
            ENTITIES.register("intro_soyuz_capsule",
                    () -> EntityType.Builder.<IntroSoyuzEntity>of(IntroSoyuzEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(128)
                            .updateInterval(1)
                            .build("intro_soyuz_capsule"));

    private AddonRegistry() {}

    /** Единственная точка входа для MainRegistry: остальное аддон подписывает сам. */
    public static void init(IEventBus modEventBus) {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                AddonConfig.register(),
                "hbm-addons.toml");

        BLOCKS.register(modEventBus);
        TILES.register(modEventBus);
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        AddonMenus.MENUS.register(modEventBus);
        modEventBus.addListener(AddonRegistry::onAttributes);
        modEventBus.addListener(AddonRegistry::onCommonSetup);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            AddonConfig.load();

            // Регистрация пакетов одинакова на обеих сторонах, даже если аддоны отключены.
            AddonNetwork.registerPackets();

            // Инициализируем определения и шов независимо от флагов: удалённый
            // сервер может иметь другие настройки, а старые миры содержать NPC.
            // Игровые события по-прежнему проверяют эффективные выключатели.
            EncounterPools.init();
            QuestHooks.set(new AddonQuestHooks());
            QuestManager.init();
        });
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ENCOUNTER_VILLAGER.get(),
                EntityEncounterVillager.createAttributes().build());
    }
}
