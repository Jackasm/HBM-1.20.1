package com.hbm.tileentity.turret;

import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.util.EntityDamageUtil;
import com.hbm.util.ModDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityTurretMaxwell extends TileEntityStandardTurret {
    public TileEntityTurretMaxwell(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    private int upgradeLevel(UpgradeType type) {
        int sum = 0;
        for (int slot = 1; slot <= 9; slot++) {
            if (inventory.getStackInSlot(slot).getItem() instanceof ItemMachineUpgrade upgrade && upgrade.type == type) {
                sum += upgrade.tier;
            }
        }
        return sum;
    }

    @Override public double getHeightOffset() { return 2D; }
    @Override public double getDecetorRange() { return variant.range + upgradeLevel(UpgradeType.EFFECT) * 3D; }
    @Override public long getConsumption() { return Math.max(1, variant.consumption - upgradeLevel(UpgradeType.POWER) * 300L); }

    @Override
    public void updateFiringTick() {
        long demand = getConsumption() * 10;
        if (!isOn() || target == null || getPower() < demand) return;
        float damage = variant.damage * (1F + upgradeLevel(UpgradeType.SPEED) + 10F * upgradeLevel(UpgradeType.OVERDRIVE));
        EntityDamageUtil.attackEntityFromIgnoreIFrame(target,
                ModDamageSource.createDamageSource(ModDamageSource.MICROWAVE, null, null, level), damage);
        setPower(getPower() - demand);
        setChanged();
    }
}
