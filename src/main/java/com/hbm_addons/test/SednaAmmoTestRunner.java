package com.hbm_addons.test;

import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModGunItems;
import com.hbm.items.weapon.sedna.*;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Сверка с исходным каталогом: связи, числовые ID текущего реестра и сохранение магазина в текущей версии. */
public final class SednaAmmoTestRunner extends TestRunner {
    public SednaAmmoTestRunner(ServerLevel level, String scenario) { super(level, scenario); }
    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount != 1) return true;
        try {
            var resource = SednaAmmoTestRunner.class.getResourceAsStream("/hbm-tests/sedna-ammo-bindings.tsv");
            if (resource == null) throw new IllegalStateException("Нет исходного каталога патронов");
            List<String[]> expected;
            try (resource) {
                expected = new String(resource.readAllBytes(), StandardCharsets.UTF_8).lines()
                        .filter(s -> !s.isBlank() && !s.startsWith("#")).map(s -> s.split("\t")).toList();
            }
            check("baseline_147_bindings", expected.size() == 147);
            StringBuilder snapshot = new StringBuilder("# Каталог исходного сервера: имя, registry ID, количество, ID BulletConfig\n");
            for (String[] row : expected) {
                var cfg = (BulletConfig) BulletConfigRegistry.class.getField(row[0]).get(null);
                String id = cfg.ammo == null ? "null" : ForgeRegistries.ITEMS.getKey(cfg.ammo.getItem()).toString();
                check(row[0] + "_item", id.equals(row[1]) && !cfg.ammo.isEmpty());
                check(row[0] + "_count", cfg.ammo.getCount() == Integer.parseInt(row[2]));
                check(row[0] + "_registered_config", cfg.id >= 0 && cfg.id < BulletConfig.configs.size() && BulletConfig.configs.get(cfg.id) == cfg);
                check(row[0] + "_unique_runtime_id", BulletConfig.configs.stream().filter(entry -> entry.id == cfg.id).count() == 1);
                snapshot.append(row[0]).append('\t').append(id).append('\t').append(cfg.ammo.getCount()).append('\t').append(cfg.id).append('\n');
            }
            Path output = Path.of("test-results", "sedna-ammo-runtime.tsv");
            Files.createDirectories(output.getParent()); Files.writeString(output, snapshot.toString());
            check("same_item_distinct_ballistics", BulletConfigRegistry.g12 != BulletConfigRegistry.g12_shredder
                    && BulletConfigRegistry.g12.id != BulletConfigRegistry.g12_shredder.id
                    && BulletConfigRegistry.g12.ammo.is(BulletConfigRegistry.g12_shredder.ammo.getItem()));
            ItemStack gun = new ItemStack(ModGunItems.GUN_PEPPERBOX.get());
            GunConfig cfg = ((GunItem) gun.getItem()).getConfig(gun, 0);
            var mag = cfg.getReceivers(gun)[0].getMagazine(gun);
            SimpleContainer inventory = new SimpleContainer(1);
            inventory.setItem(0, new ItemStack(ModAmmoItems.AMMO_STONE_AP.get(), 32));
            mag.reloadAction(gun, inventory);
            check("pepperbox_reload_6_from_32", mag.getAmount(gun, inventory) == 6 && inventory.getItem(0).getCount() == 26);
            check("pepperbox_selects_flint", mag.getType(gun, inventory) == BulletConfigRegistry.FLINT);
            CompoundTag saved = gun.save(new CompoundTag());
            ItemStack loaded = ItemStack.of(saved);
            check("magazine_nbt_roundtrip", mag.getType(loaded, inventory) == BulletConfigRegistry.FLINT && mag.getAmount(loaded, inventory) == 6);
            mag.useUpAmmo(loaded, inventory, 1);
            check("magazine_consumes_one", mag.getAmount(loaded, inventory) == 5 && inventory.getItem(0).getCount() == 26);
            var shooter = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
            shooter.setPos(8.5, 110, 8.5);
            shooter.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,
                    new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            var fireSound = cfg.getReceivers(loaded)[0].getFireSound(loaded);
            var soundCount = new java.util.concurrent.atomic.AtomicInteger();
            java.util.function.Consumer<net.minecraftforge.event.PlayLevelSoundEvent.AtPosition> listen = event -> {
                if (event.getLevel() == level && event.getSound() != null
                        && event.getSound().value() == fireSound) soundCount.incrementAndGet();
            };
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(listen);
            try {
                GunItem.setState(loaded, 0, GunItem.GunState.IDLE);
                var ctx = new GunItem.LambdaContext(cfg, shooter, shooter.getInventory(), 0);
                com.hbm.items.weapon.sedna.factory.Lego.clickReceiver(loaded, ctx, 0);
                check("shot_with_unmodified_helmet_consumes_round", mag.getAmount(loaded, shooter.getInventory()) == 4);
                check("shot_with_unmodified_helmet_plays_sound", soundCount.get() == 1);
            } finally {
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(listen);
                shooter.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY);
            }
            var beforeIds = new HashMap<String, Integer>();
            for (String[] row : expected) {
                var entry = (BulletConfig) BulletConfigRegistry.class.getField(row[0]).get(null);
                beforeIds.put(row[0], entry.id);
            }
            int beforeSize = BulletConfig.configs.size();
            BulletConfigRegistry.linkAllItems();
            check("relink_keeps_config_count", BulletConfig.configs.size() == beforeSize);
            boolean relinkUnchanged = true;
            for (String[] row : expected) {
                var linked = (BulletConfig) BulletConfigRegistry.class.getField(row[0]).get(null);
                relinkUnchanged &= linked.id == beforeIds.get(row[0])
                        && ForgeRegistries.ITEMS.getKey(linked.ammo.getItem()).toString().equals(row[1]);
            }
            check("relink_keeps_ids_and_items", relinkUnchanged);
            itemDefinitions();
            supplyDrops();
            var groups = new HashSet<String>();
            for (String[] row : expected) groups.add(row[1]);
            metric("bindings", expected.size()); metric("bound_item_ids", groups.size()); metric("checks", checks.size());
            finish(checks.stream().allMatch(c -> c.pass));
        } catch (Exception ex) {
            ex.printStackTrace(); check("exception_" + ex.getClass().getSimpleName(), false); finish(false);
        }
        return true;
    }
    private List<String[]> table(String name) throws Exception {
        try (var stream = getClass().getResourceAsStream("/hbm-tests/" + name)) {
            if (stream == null) throw new IllegalStateException(name);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .filter(line -> !line.isBlank() && !line.startsWith("#")).map(line -> line.split("\t")).toList();
        }
    }
    private void itemDefinitions() throws Exception {
        var entries = table("sedna-ammo-items.tsv");
        check("all_121_ammo_items", entries.size() == 121);
        for (String[] row : entries) {
            var registered = (net.minecraftforge.registries.RegistryObject<?>) ModAmmoItems.class.getField(row[0]).get(null);
            var item = (net.minecraft.world.item.Item) registered.get();
            ItemStack stack = new ItemStack(item);
            check(row[0] + "_registry_id", ForgeRegistries.ITEMS.getKey(item).toString().equals(row[1]));
            check(row[0] + "_legacy_translation", item.getDescriptionId(stack).equals(row[2]));
            check(row[0] + "_stack_limit", stack.getMaxStackSize() == Integer.parseInt(row[3]));
            int legacy = Integer.parseInt(row[4]);
            stack.getOrCreateTag().putInt("ammo_type", legacy);
            stack.getOrCreateTag().putInt("CustomModelData", legacy);
            var restored = ItemStack.of(stack.save(new CompoundTag()));
            check(row[0] + "_legacy_tags_load", restored.is(item) && restored.getTag().getInt("ammo_type") == legacy
                    && restored.getTag().getInt("CustomModelData") == legacy && item.getDescriptionId(restored).equals(row[2]));
            if (item == ModAmmoItems.AMMO_STONE_AP.get()) {
                restored.setCount(32);
                SimpleContainer inventory = new SimpleContainer(1); inventory.setItem(0, restored);
                ItemStack gun = new ItemStack(ModGunItems.GUN_PEPPERBOX.get());
                var mag = ((GunItem) gun.getItem()).getConfig(gun, 0).getReceivers(gun)[0].getMagazine(gun);
                mag.reloadAction(gun, inventory);
                check("legacy_tagged_ammo_reloads", mag.getAmount(gun, inventory) == 6
                        && mag.getType(gun, inventory) == BulletConfigRegistry.FLINT && inventory.getItem(0).getCount() == 26);
                check("remaining_legacy_tag_retained", inventory.getItem(0).getTag().getInt("CustomModelData") == legacy);
            }
        }
        metric("ammo_items", entries.size());
    }
    @SuppressWarnings("unchecked")
    private void supplyDrops() throws Exception {
        var rows = table("sedna-c130-ammo.tsv");
        var pool = com.hbm.itempool.ItemPool.getPool(com.hbm.itempool.ItemPoolsC130.POOL_AMMO);
        var field = com.hbm.itempool.ItemPool.class.getDeclaredField("entries"); field.setAccessible(true);
        var actual = (java.util.List<com.hbm.itempool.ItemPool.PoolEntry>) field.get(pool);
        check("c130_nine_ammo_entries", actual.size() == 9 && rows.size() == 9);
        for (int i = 0; i < Math.min(rows.size(), actual.size()); i++) {
            var entry = actual.get(i); var row = rows.get(i);
            check("c130_" + i + "_unchanged_item_and_weights", ForgeRegistries.ITEMS.getKey(entry.stack.getItem()).toString().equals(row[0])
                    && entry.minCount == Integer.parseInt(row[1]) && entry.maxCount == Integer.parseInt(row[2]) && entry.weight == Integer.parseInt(row[3]));
            check("c130_" + i + "_plain_item", !entry.stack.hasTag());
        }
        var pos = new net.minecraft.core.BlockPos(8, 120, 8);
        var box = new net.minecraft.world.phys.AABB(pos).inflate(4);
        for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) item.discard();
        var creeper = com.hbm.entity.ModEntities.CREEPER_NUCLEAR.get().create(level);
        var skeleton = net.minecraft.world.entity.EntityType.SKELETON.create(level);
        creeper.setPos(8.5, 120, 8.5); creeper.setHealth(0);
        creeper.die(level.damageSources().mobAttack(skeleton));
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box).stream()
                .map(net.minecraft.world.entity.item.ItemEntity::getItem).filter(item -> item.is(ModAmmoItems.AMMO_NUKE_STANDARD.get())).toList();
        check("nuclear_creeper_same_single_ammo_drop", drops.size() == 1 && drops.get(0).getCount() == 1);
        check("nuclear_creeper_no_legacy_model_tag", drops.size() == 1 && !drops.get(0).hasTag());
    }

}
