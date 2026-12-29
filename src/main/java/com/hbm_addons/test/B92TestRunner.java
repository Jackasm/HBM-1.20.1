package com.hbm_addons.test;

import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.B92Charge;
import com.hbm.items.weapon.GunB92;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

public final class B92TestRunner extends TestRunner {
    private FakePlayer shooter;
    private ItemStack pistol;
    private GunB92 gun;

    public B92TestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            shooter = FakePlayerFactory.getMinecraft(level);
            shooter.setPos(8.5, 270, 8.5);
            shooter.setXRot(0);
            shooter.setYRot(0);
            pistol = new ItemStack(ModItems.GUN_B92.get());
            gun = (GunB92) pistol.getItem();
            shooter.setItemInHand(InteractionHand.MAIN_HAND, pistol);
            GunItem.setIsEquipped(pistol, true);
            var magazine = gun.getConfig(pistol, 0).getReceivers(pistol)[0].getMagazine(pistol);
            check("sedna_capacitor", magazine.getCapacity(pistol) == 10 && magazine.getAmount(pistol, null) == 0);
            key(GunItem.KeybindType.RELOAD, true);
            key(GunItem.KeybindType.RELOAD, false);
        }
        gun.inventoryTick(pistol, level, shooter, 0, true);
        if (tickCount == 14) check("charge_waits_for_midpoint", charge() == 0);
        if (tickCount == 15) check("one_charge_at_midpoint", charge() == 1 && GunB92.cycle(pistol) > 0);
        if (tickCount == 31) {
            check("charge_cycle_ends", GunB92.cycle(pistol) == 0);
            B92Charge.set(pistol, 4, B92Charge.BLASTER_CAPACITY);
            ItemStack cell = new ItemStack(ModItems.GUN_B92_AMMO.get());
            cell.getItem().inventoryTick(cell, level, shooter, 1, false);
            check("cell_draws_one", charge() == 3 && B92Charge.get(cell, B92Charge.CELL_CAPACITY) == 1);
            check("charge_round_trip", B92Charge.get(ItemStack.of(pistol.save(new CompoundTag())),
                    B92Charge.BLASTER_CAPACITY) == 3);
            key(GunItem.KeybindType.GUN_PRIMARY, true);
        }
        if (tickCount == 36) {
            key(GunItem.KeybindType.GUN_PRIMARY, false);
            check("early_release_keeps_charge", charge() == 3 && GunB92.cycle(pistol) == 0);
            key(GunItem.KeybindType.GUN_PRIMARY, true);
        }
        if (tickCount == 47) {
            key(GunItem.KeybindType.GUN_PRIMARY, false);
            var beams = level.getEntitiesOfClass(EntityBulletBaseMK4.class, shooter.getBoundingBox().inflate(4),
                    beam -> beam.getOwner() == shooter && beam.getConfig() == BulletConfigRegistry.b92_beam);
            check("charged_release_spawns_one_beam_per_charge", beams.size() == 3);
            check("firing_consumes_bank", charge() == 0 && GunB92.cycle(pistol) == 1);
            if (!beams.isEmpty()) {
                var beam = beams.get(0);
                BulletConfigRegistry.b92_beam.onImpact.accept(beam, new EntityHitResult(shooter));
                var box = shooter.getBoundingBox().inflate(4);
                var blasts = level.getEntitiesOfClass(EntityNukeExplosionMK3.class, box);
                var clouds = level.getEntitiesOfClass(EntityCloudFleijaRainbow.class, box);
                check("beam_impact_fleija_radius_and_cloud", beam.isRemoved()
                        && blasts.stream().anyMatch(blast -> blast.destructionRange == 10) && !clouds.isEmpty());
                blasts.forEach(EntityNukeExplosionMK3::discard);
                clouds.forEach(EntityCloudFleijaRainbow::discard);
            }
            beams.forEach(EntityBulletBaseMK4::discard);
        }
        if (tickCount == 78) {
            B92Charge.set(pistol, B92Charge.BLASTER_CAPACITY, B92Charge.BLASTER_CAPACITY);
            key(GunItem.KeybindType.RELOAD, true);
            key(GunItem.KeybindType.RELOAD, false);
        }
        if (tickCount == 93) {
            var box = shooter.getBoundingBox().inflate(4);
            var blasts = level.getEntitiesOfClass(EntityNukeExplosionMK3.class, box);
            var clouds = level.getEntitiesOfClass(EntityCloudFleijaRainbow.class, box);
            check("overcharge_resets_bank_and_creates_overload", charge() == 0
                    && blasts.stream().anyMatch(blast -> blast.destructionRange == 50) && !clouds.isEmpty());
            blasts.forEach(EntityNukeExplosionMK3::discard);
            clouds.forEach(EntityCloudFleijaRainbow::discard);
            shooter.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            finish(checks.stream().allMatch(result -> result.pass));
            return true;
        }
        return false;
    }

    private int charge() {
        return B92Charge.get(pistol, B92Charge.BLASTER_CAPACITY);
    }

    private void key(GunItem.KeybindType key, boolean pressed) {
        gun.handleKeybind(shooter, pistol, key, pressed);
    }
}
