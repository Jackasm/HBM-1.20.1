package com.hbm.items.armor;

import com.hbm.items.weapon.sedna.GunItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IPAWeaponsProvider {
    interface Melee {
        void primary(ItemStack stack, GunItem.LambdaContext ctx);
        void secondary(ItemStack stack, GunItem.LambdaContext ctx);
        void tick(ItemStack stack, GunItem.LambdaContext ctx);
    }
    interface Ranged {
        void primary(ItemStack stack, GunItem.LambdaContext ctx);
        void secondary(ItemStack stack, GunItem.LambdaContext ctx);
    }
    Melee melee(Player player);
    default Ranged ranged(Player player) { return null; }

    static IPAWeaponsProvider equipped(Player player) {
        if (player == null) return null;
        return player.getInventory().armor.get(2).getItem() instanceof IPAWeaponsProvider provider ? provider : null;
    }
}
