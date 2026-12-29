package com.hbm.items.weapon.sedna.mags;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.B92Charge;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import com.hbm.particle.SpentCasing;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The internal capacitor generates charges. The external cell only draws from it. */
public final class MagazineB92 implements IMagazine<BulletConfig> {
    @Override public BulletConfig getType(ItemStack stack, Container inventory) { return BulletConfigRegistry.b92_beam; }
    @Override public void setType(ItemStack stack, BulletConfig type) {}
    @Override public int getCapacity(ItemStack stack) { return B92Charge.BLASTER_CAPACITY; }
    @Override public int getAmount(ItemStack stack, Container inventory) {
        return B92Charge.get(stack, getCapacity(stack));
    }
    @Override public void setAmount(ItemStack stack, int amount) {
        B92Charge.set(stack, amount, getCapacity(stack));
    }
    @Override public void useUpAmmo(ItemStack stack, Container inventory, int amount) {
        B92Charge.consume(stack, amount);
    }
    @Override public boolean canReload(ItemStack stack, Container inventory) { return true; }
    @Override public void initNewType(ItemStack stack, Container inventory) {}
    @Override public void reloadAction(ItemStack stack, Container inventory) {
        setAmount(stack, getAmount(stack, inventory) + 1);
    }
    @Override public ItemStack getIconForHUD(ItemStack stack, Player player) {
        return new ItemStack(ModItems.GUN_B92_AMMO.get());
    }
    @Override public String reportAmmoStateForHUD(ItemStack stack, Player player) {
        return getAmount(stack, null) + " / " + getCapacity(stack);
    }
    @Override public SpentCasing getCasing(ItemStack stack, Container inventory) { return null; }
    @Override public void setAmountBeforeReload(ItemStack stack, int amount) {}
    @Override public int getAmountBeforeReload(ItemStack stack) { return getAmount(stack, null); }
    @Override public void setAmountAfterReload(ItemStack stack, int amount) {}
    @Override public int getAmountAfterReload(ItemStack stack) { return getAmount(stack, null); }
}
