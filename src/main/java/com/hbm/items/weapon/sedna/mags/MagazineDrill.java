package com.hbm.items.weapon.sedna.mags;

import com.hbm.items.weapon.sedna.impl.DrillPower;
import com.hbm.items.weapon.sedna.impl.ItemGunDrill;
import com.hbm.particle.SpentCasing;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Read-only view of the drill reservoirs for Sedna's state machine and HUD.
 * Actual consumption is performed only after successful excavation.
 */
public final class MagazineDrill implements IMagazine<ItemGunDrill.Motor> {
    @Override public ItemGunDrill.Motor getType(ItemStack stack, Container inventory) {
        return stack.getItem() instanceof ItemGunDrill drill ? drill.motor(stack) : null;
    }
    private static int operations(long amount, long cost) {
        return cost <= 0 ? 0 : (int) Math.min(Integer.MAX_VALUE, Math.max(0L, amount) / cost);
    }
    @Override public int getCapacity(ItemStack stack) {
        var motor = getType(stack, null);
        return motor == null ? 0 : operations(motor.electric() ? motor.battery() : motor.tank(), motor.cost());
    }
    @Override public int getAmount(ItemStack stack, Container inventory) {
        var motor = getType(stack, inventory);
        if (motor == null) return 0;
        long stored = motor.electric() ? DrillPower.energy(stack)
                : motor.accepts(DrillPower.fuelType(stack)) ? DrillPower.fuel(stack) : 0;
        return Math.min(getCapacity(stack), operations(stored, motor.cost()));
    }
    @Override public void setType(ItemStack stack, ItemGunDrill.Motor type) {}
    @Override public void setAmount(ItemStack stack, int amount) {}
    @Override public void useUpAmmo(ItemStack stack, Container inventory, int amount) {}
    @Override public boolean canReload(ItemStack stack, Container inventory) { return false; }
    @Override public void initNewType(ItemStack stack, Container inventory) {}
    @Override public void reloadAction(ItemStack stack, Container inventory) {}
    @Override public ItemStack getIconForHUD(ItemStack stack, Player player) { return ItemStack.EMPTY; }
    @Override public String reportAmmoStateForHUD(ItemStack stack, Player player) {
        return getAmount(stack, player == null ? null : player.getInventory()) + " / " + getCapacity(stack);
    }
    @Override public SpentCasing getCasing(ItemStack stack, Container inventory) { return null; }
    @Override public void setAmountBeforeReload(ItemStack stack, int amount) {}
    @Override public int getAmountBeforeReload(ItemStack stack) { return getAmount(stack, null); }
    @Override public void setAmountAfterReload(ItemStack stack, int amount) {}
    @Override public int getAmountAfterReload(ItemStack stack) { return getAmount(stack, null); }
}
