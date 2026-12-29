package com.hbm_addons.test;

import com.hbm.items.ModArmorItems;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.armor.ArmorFSBPowered;
import com.hbm.items.armor.IPAWeaponsProvider;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import java.util.UUID;

public final class SednaPATestRunner extends TestRunner {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public SednaPATestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    private static void equip(FakePlayer player, Item... items) {
        for (int i = 0; i < SLOTS.length; i++) player.setItemSlot(SLOTS[i], new ItemStack(items[i]));
    }

    private static void charge(FakePlayer player, boolean full) {
        for (ItemStack stack : player.getArmorSlots()) {
            if (stack.getItem() instanceof ArmorFSBPowered powered)
                powered.setCharge(stack, full ? powered.getMaxCharge(stack) : 0);
        }
    }

    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount != 1) return true;
        FakePlayer player = new FakePlayer(server.overworld(),
                new GameProfile(UUID.randomUUID(), "SednaPATest"));
        try {
            check("no_armor", IPAWeaponsProvider.equipped(player) == null);
            equip(player, ModArmorItems.NCRPA_HELMET.get(), ModArmorItems.NCRPA_CHESTPLATE.get(),
                    ModArmorItems.NCRPA_LEGGINGS.get(), ModArmorItems.NCRPA_BOOTS.get());
            charge(player, true);
            var ncr = IPAWeaponsProvider.equipped(player);
            check("ncr_provider", ncr != null);
            check("ncr_powered", ArmorFSB.hasFSBArmor(player));
            check("ncr_melee", ncr != null && ncr.melee(player) != null);
            check("ncr_ranged", ncr != null && ncr.ranged(player) != null);
            charge(player, false);
            check("ncr_unpowered", !ArmorFSB.hasFSBArmor(player));
            check("ncr_empty_melee", ncr != null && ncr.melee(player) != null);
            check("ncr_empty_ranged", ncr != null && ncr.ranged(player) != null);
            for (EquipmentSlot slot : SLOTS) {
                ItemStack original = player.getItemBySlot(slot);
                player.setItemSlot(slot, ItemStack.EMPTY);
                var provider = IPAWeaponsProvider.equipped(player);
                check("ncr_missing_" + slot.getName(), provider == null ||
                        (provider.melee(player) == null && provider.ranged(player) == null));
                player.setItemSlot(slot, original);
            }
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModArmorItems.RPA_HELMET.get()));
            check("mixed_ncr", ncr != null && ncr.melee(player) == null && ncr.ranged(player) == null);
            equip(player, ModArmorItems.RPA_HELMET.get(), ModArmorItems.RPA_CHESTPLATE.get(),
                    ModArmorItems.RPA_LEGGINGS.get(), ModArmorItems.RPA_BOOTS.get());
            charge(player, true);
            var rpa = IPAWeaponsProvider.equipped(player);
            check("rpa_provider", rpa != null);
            check("rpa_powered", ArmorFSB.hasFSBArmor(player));
            check("rpa_melee", rpa != null && rpa.melee(player) != null);
            check("rpa_no_ranged", rpa != null && rpa.ranged(player) == null);
            charge(player, false);
            check("rpa_unpowered", !ArmorFSB.hasFSBArmor(player));
            check("rpa_empty_melee", rpa != null && rpa.melee(player) != null);
            for (EquipmentSlot slot : SLOTS) {
                ItemStack original = player.getItemBySlot(slot);
                player.setItemSlot(slot, ItemStack.EMPTY);
                var provider = IPAWeaponsProvider.equipped(player);
                check("rpa_missing_" + slot.getName(), provider == null || provider.melee(player) == null);
                player.setItemSlot(slot, original);
            }
            player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModArmorItems.NCRPA_BOOTS.get()));
            check("mixed_rpa", rpa != null && rpa.melee(player) == null);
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
