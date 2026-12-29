package com.hbm_addons.test;

import com.hbm.items.ModGunItems;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.GunItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayerFactory;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public final class SednaRepairTestRunner extends TestRunner {
    public SednaRepairTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount != 1) return true;
        var player = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("6d9101a9-7dc5-42ef-81d0-ad3dfb2fe1b3"), "HBMRepairTest"));
        try {
            player.getInventory().clearContent();
            player.getInventory().selected = 0;
            player.getAbilities().instabuild = false;
            for (var item : new net.minecraft.world.item.Item[]{ModItems.GUN_KIT_1.get(), ModItems.GUN_KIT_2.get()}) {
                int capacity = item == ModItems.GUN_KIT_1.get() ? 10 : 100;
                String prefix = "kit_" + capacity;
                ItemStack kit = new ItemStack(item);
                player.getInventory().setItem(0, kit);
                ItemStack first = new ItemStack(ModGunItems.GUN_PEPPERBOX.get());
                ItemStack last = first.copy();
                ItemStack outside = first.copy();
                var gun = (GunItem) first.getItem();
                float max = gun.getConfig(first, 0).getDurability(first);
                player.getInventory().setItem(1, first);
                player.getInventory().setItem(8, last);
                player.getInventory().setItem(9, outside);
                check(prefix + "_capacity", kit.getMaxDamage() == capacity);
                item.use(level, player, InteractionHand.MAIN_HAND);
                check(prefix + "_no_wear_no_cost", kit.getDamageValue() == 0);
                GunItem.setWear(first, 0, max * .5F);
                GunItem.setWear(last, 0, max * .1F);
                GunItem.setWear(outside, 0, max * .5F);
                item.use(level, player, InteractionHand.MAIN_HAND);
                check(prefix + "_quarter_repair", Math.abs(GunItem.getWear(first, 0) - max * .25F) < .001F);
                check(prefix + "_last_hotbar_slot", GunItem.getWear(last, 0) == 0F);
                check(prefix + "_outside_unchanged", Math.abs(GunItem.getWear(outside, 0) - max * .5F) < .001F);
                check(prefix + "_one_use_for_multiple", kit.getDamageValue() == 1);
                for (int i = 1; i < capacity; i++) {
                    GunItem.setWear(first, 0, max);
                    item.use(level, player, InteractionHand.MAIN_HAND);
                }
                check(prefix + "_breaks_at_capacity", kit.isEmpty());
                player.getInventory().clearContent();
            }
            metric("checks", checks.size());
            finish(checks.stream().allMatch(c -> c.pass));
        } catch (Exception ex) {
            ex.printStackTrace();
            check("exception_" + ex.getClass().getSimpleName(), false);
            finish(false);
        } finally {
            player.getInventory().clearContent();
        }
        return true;
    }
}
