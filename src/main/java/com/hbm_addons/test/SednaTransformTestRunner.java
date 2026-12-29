package com.hbm_addons.test;

import com.hbm.items.ModGunItems;
import com.hbm.items.weapon.sedna.GunItem;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayer;
import java.util.UUID;

/** Проверяет причину ложной экипировки на настоящих зарегистрированных пушках. */
public final class SednaTransformTestRunner extends TestRunner {
    public SednaTransformTestRunner(ServerLevel level, String name) { super(level, name); }
    @Override public boolean tick(MinecraftServer server) {
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "sedna_transform"));
        int guns = 0;
        for (var entry : ModGunItems.ITEMS.getEntries()) {
            if (!(entry.get() instanceof GunItem gun)) continue;
            guns++;
            var old = new ItemStack(gun);
            GunItem.setIsEquipped(old, true);
            for (int i = 0; i < gun.getConfigCount(); i++) {
                GunItem.setTimer(old, i, 5); GunItem.setAnimTimer(old, i, 9);
            }
            var changed = old.copy();
            gun.inventoryTick(changed, level, player, 0, true);
            String key = entry.getId().getPath();
            check(key + "_server_tick_changes_nbt", !ItemStack.matches(old, changed));
            check(key + "_timer_not_equip", !gun.shouldCauseReequipAnimation(old, changed, false));
            changed.getOrCreateTag().putInt("magazine0", 1);
            check(key + "_ammo_not_equip", !gun.shouldCauseReequipAnimation(old, changed, false));
            changed.setDamageValue(4);
            check(key + "_damage_not_equip", !gun.shouldCauseReequipAnimation(old, changed, false));
            check(key + "_slot_change_equips", gun.shouldCauseReequipAnimation(old, changed, true));
            check(key + "_item_change_equips", gun.shouldCauseReequipAnimation(old, new ItemStack(Items.STICK), false));
            check(key + "_empty_equips", gun.shouldCauseReequipAnimation(old, ItemStack.EMPTY, false));
        }
        check("guns_present", guns > 30);
        metric("guns", guns); metric("checks", checks.size());
        finish(checks.stream().allMatch(check -> check.pass)); return true;
    }
}
