package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.impl.ItemGunDrill;
import net.minecraft.world.item.ItemStack;

/** Independent drill bit and motor slots. Balance values can be tuned after Dev testing. */
final class DrillModules {
    private DrillModules() {}

    static IWeaponMod accessory(String slot, String property, boolean multiplier) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() { return new String[]{slot}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack stack, String key, Object parent) {
                if (!(parent instanceof ItemGunDrill) || !(property.equals(key) || ItemGunDrill.BATTERY.equals(key))) return base;
                if (multiplier && base instanceof Integer value) return (T) Integer.valueOf(value * 3);
                if (multiplier && base instanceof Long value) return (T) Long.valueOf(value * 3);
                if (!multiplier && base instanceof Boolean) return (T) Boolean.TRUE;
                return base;
            }
        };
    }

    static IWeaponMod fortune(String slot, int levels) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() { return new String[]{slot}; }
            @Override public <T> T eval(T base, ItemStack stack, String key, Object parent) { return base; }
            @Override public void onInstall(ItemStack gun, ItemStack mod, int index) { adjustFortune(gun, levels); }
            @Override public void onUninstall(ItemStack gun, ItemStack mod, int index) { adjustFortune(gun, -levels); }
        };
    }

    private static void adjustFortune(ItemStack gun, int delta) {
        var enchantments = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(gun);
        var fortune = net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE;
        int level = Math.max(0, enchantments.getOrDefault(fortune, 0) + delta);
        if (level == 0) enchantments.remove(fortune);
        else enchantments.put(fortune, level);
        net.minecraft.world.item.enchantment.EnchantmentHelper.setEnchantments(enchantments, gun);
    }

    static IWeaponMod bit(int harvest, int radius, double reach, float damage, float dt, float dr) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 50; }
            @Override public String[] getSlots() { return new String[]{"drill_bit"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack stack, String key, Object parent) {
                if (parent instanceof Receiver && Receiver.F_BASEDAMAGE.equals(key) && base instanceof Float value)
                    return (T) Float.valueOf(value * damage);
                if (!(parent instanceof ItemGunDrill)) return base;
                if (ItemGunDrill.DT.equals(key)) return (T) Float.valueOf(dt);
                if (ItemGunDrill.DR.equals(key)) return (T) Float.valueOf(dr);
                if (ItemGunDrill.HARVEST.equals(key)) return (T) Integer.valueOf(harvest);
                if (ItemGunDrill.RADIUS.equals(key)) return (T) Integer.valueOf(radius);
                if (ItemGunDrill.REACH.equals(key)) return (T) Double.valueOf(reach);
                return base;
            }
        };
    }

    static IWeaponMod motor(ItemGunDrill.Motor motor, int delay) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 50; }
            @Override public String[] getSlots() { return new String[]{"drill_motor"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack stack, String key, Object parent) {
                if (parent instanceof ItemGunDrill && ItemGunDrill.MOTOR.equals(key)) return (T) motor;
                if (parent instanceof Receiver && Receiver.I_DELAYAFTERFIRE.equals(key))
                    return (T) Integer.valueOf(delay);
                return base;
            }
        };
    }
}
