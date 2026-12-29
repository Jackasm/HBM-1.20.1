package com.hbm_addons.test;

import com.hbm.items.ModGunItems;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mods.WeaponModManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SednaModsTestRunner extends TestRunner {
    public SednaModsTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount != 1) return true;
        try {
            ItemStack gun = new ItemStack(ModGunItems.GUN_UZI.get());
            ItemStack damage = new ItemStack(ModItems.WEAPON_MOD_GENERIC_DESH_DAMAGE.get());
            ItemStack dura = new ItemStack(ModItems.WEAPON_MOD_GENERIC_DESH_DURA.get());
            ItemStack silencer = new ItemStack(ModItems.WEAPON_MOD_SPECIAL_SILENCER.get());
            ItemStack wrong = new ItemStack(ModItems.WEAPON_MOD_GENERIC_IRON_DAMAGE.get());
            Object parent = new Object();
            check("initial_empty", WeaponModManager.getInstalledMods(gun, 0).isEmpty());
            check("damage_compatible", WeaponModManager.isApplicable(gun, damage, 0, true));
            check("wrong_tier_rejected", !WeaponModManager.isApplicable(gun, wrong, 0, true));
            check("non_mod_rejected", !WeaponModManager.isApplicable(gun, new ItemStack(Items.STICK), 0, true));
            check("negative_index_rejected", !WeaponModManager.isApplicable(gun, damage, -1, true));
            WeaponModManager.install(gun, 0, wrong, damage, damage, dura, silencer);
            check("three_unique_mods", WeaponModManager.getInstalledMods(gun, 0).size() == 3);
            check("duplicate_mutex", !WeaponModManager.isApplicable(gun, damage, 0, true));
            check("duplicate_without_mutex", WeaponModManager.isApplicable(gun, damage, 0, false));
            check("silencer_installed", WeaponModManager.hasUpgrade(gun, 0, WeaponModManager.SILENCER));
            check("damage_multiplier", Math.abs(WeaponModManager.eval(100F, gun, Receiver.F_BASEDAMAGE, parent, 0) - 115F) < 0.001F);
            check("durability_multiplier", WeaponModManager.eval(100F, gun, GunConfig.F_DURABILITY, parent, 0) == 200F);
            check("unrelated_value", WeaponModManager.eval(7, gun, "test_unused", parent, 0) == 7);
            var items = WeaponModManager.getUpgradeItems(gun, 0);
            check("upgrade_item_count", items.length == 3);
            check("upgrade_items_match", java.util.Arrays.stream(items).anyMatch(s -> s.is(damage.getItem()))
                    && java.util.Arrays.stream(items).anyMatch(s -> s.is(dura.getItem()))
                    && java.util.Arrays.stream(items).anyMatch(s -> s.is(silencer.getItem())));
            for (ItemStack item : items) item.setCount(0);
            check("returned_items_are_copies", java.util.Arrays.stream(WeaponModManager.getUpgradeItems(gun, 0)).noneMatch(ItemStack::isEmpty));
            ItemStack saved = ItemStack.of(gun.save(new CompoundTag()));
            check("nbt_roundtrip", WeaponModManager.getInstalledMods(saved, 0).equals(WeaponModManager.getInstalledMods(gun, 0)));
            WeaponModManager.removeMod(saved, 0, WeaponModManager.SILENCER);
            check("remove_one", WeaponModManager.getInstalledMods(saved, 0).size() == 2 && !WeaponModManager.hasUpgrade(saved, 0, WeaponModManager.SILENCER));
            check("original_unchanged", WeaponModManager.hasUpgrade(gun, 0, WeaponModManager.SILENCER));
            WeaponModManager.uninstall(saved, 0);
            check("uninstall_all", WeaponModManager.getInstalledMods(saved, 0).isEmpty());
            check("restore_damage", WeaponModManager.eval(100F, saved, Receiver.F_BASEDAMAGE, parent, 0) == 100F);
            check("restore_durability", WeaponModManager.eval(100F, saved, GunConfig.F_DURABILITY, parent, 0) == 100F);
            ItemStack g3 = new ItemStack(ModGunItems.GUN_G3.get());
            ItemStack green = new ItemStack(ModItems.WEAPON_MOD_SPECIAL_FURNITURE_GREEN.get());
            ItemStack black = new ItemStack(ModItems.WEAPON_MOD_SPECIAL_FURNITURE_BLACK.get());
            WeaponModManager.install(g3, 0, green, black);
            check("slot_conflict_first_wins", WeaponModManager.getInstalledMods(g3, 0).size() == 1
                    && WeaponModManager.hasUpgrade(g3, 0, WeaponModManager.FURNITURE_GREEN));
            check("conflicting_mod_rejected", !WeaponModManager.isApplicable(g3, black, 0, true));
            WeaponModManager.install(g3, 0, black);
            check("replace_slot", WeaponModManager.getInstalledMods(g3, 0).size() == 1
                    && WeaponModManager.hasUpgrade(g3, 0, WeaponModManager.FURNITURE_BLACK));
            metric("checks", checks.size());
            finish(checks.stream().allMatch(c -> c.pass));
        } catch (Exception ex) {
            ex.printStackTrace();
            check("exception_" + ex.getClass().getSimpleName(), false);
            finish(false);
        }
        return true;
    }
}
