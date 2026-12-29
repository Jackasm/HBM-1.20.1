package com.hbm_addons.test;

import com.hbm.items.ModGunItems;
import com.hbm.items.weapon.sedna.impl.ItemGunCounter;
import com.hbm.items.weapon.sedna.impl.ItemGunStinger;
import com.hbm.items.weapon.sedna.factory.XFactoryRocket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

public final class SednaSpecialTestRunner extends TestRunner {
    public SednaSpecialTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount != 1) return true;
        try {
            ItemStack counter = new ItemStack(ModGunItems.GUN_HENRY_COUNTER.get());
            ItemStack other = new ItemStack(ModGunItems.GUN_HENRY_COUNTER.get());
            check("counter_type", counter.getItem() instanceof ItemGunCounter);
            check("counter_initial", ItemGunCounter.getScore(counter) == 0);
            var id = ItemGunCounter.identity(counter);
            check("identity_stable", id.equals(ItemGunCounter.identity(counter)));
            check("identity_distinct", !id.equals(ItemGunCounter.identity(other)));
            check("identity_matches", ItemGunCounter.matches(counter, id));
            check("identity_rejects_other", !ItemGunCounter.matches(other, id));
            for (int i = 0; i < 10; i++) ItemGunCounter.recordKill(counter);
            check("score_increment", ItemGunCounter.getScore(counter) == 10);
            check("score_isolated", ItemGunCounter.getScore(other) == 0);
            check("score_name", counter.getHoverName().getString().equals("10"));
            ItemStack restored = ItemStack.of(counter.save(new CompoundTag()));
            check("counter_nbt", ItemGunCounter.getScore(restored) == 10 && ItemGunCounter.matches(restored, id));
            restored.getOrCreateTag().putInt("stattrack", Integer.MAX_VALUE);
            ItemGunCounter.recordKill(restored);
            check("score_saturation", ItemGunCounter.getScore(restored) == Integer.MAX_VALUE);
            restored.getOrCreateTag().putInt("stattrack", -1);
            check("negative_score", ItemGunCounter.getScore(restored) == 0);
            ItemStack ordinary = new ItemStack(ModGunItems.GUN_HENRY.get());
            ItemGunCounter.recordKill(ordinary);
            check("ordinary_no_score", ItemGunCounter.getScore(ordinary) == 0);
            ItemStack missile = new ItemStack(ModGunItems.GUN_STINGER.get());
            var stinger = (ItemGunStinger) missile.getItem();
            check("lock_initial", !ItemGunStinger.getIsLockedOn(missile)
                    && !ItemGunStinger.getIsLockingOn(missile) && ItemGunStinger.getLockonProgress(missile) == 0);
            XFactoryRocket.LAMBDA_STINGER_SECONDARY_PRESS.accept(missile, null);
            check("lock_press", ItemGunStinger.getIsLockingOn(missile));
            ItemGunStinger.setLockonTarget(missile, 123);
            for (int i = 0; i < 60; i++) stinger.progressLockon(missile);
            check("lock_progress", ItemGunStinger.getLockonProgress(missile) == 60);
            ItemGunStinger.setIsLockedOn(missile, true);
            ItemStack saved = ItemStack.of(missile.save(new CompoundTag()));
            check("lock_nbt", ItemGunStinger.getIsLockedOn(saved)
                    && ItemGunStinger.getLockonTarget(saved) == 123 && ItemGunStinger.getLockonProgress(saved) == 60);
            XFactoryRocket.LAMBDA_STINGER_SECONDARY_RELEASE.accept(missile, null);
            check("lock_release", !ItemGunStinger.getIsLockingOn(missile));
            stinger.resetLockon(missile);
            check("lock_reset", !ItemGunStinger.getIsLockedOn(missile) && ItemGunStinger.getLockonProgress(missile) == 0);
            check("null_target", ItemGunStinger.getLockonTarget(null, 150D, 10D) == -1);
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
