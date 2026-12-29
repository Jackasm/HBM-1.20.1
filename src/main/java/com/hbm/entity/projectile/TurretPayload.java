package com.hbm.entity.projectile;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.effect.EntityMist;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.pollution.PollutionType;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.core.BlockPos;
import com.hbm.explosion.ExplosionNukeSmall;
import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;
import java.util.Arrays;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public enum TurretPayload {
    SHELL(ModAmmoItems.AMMO_ARTY_STANDARD, 10, false),
    SHELL_HE(ModAmmoItems.AMMO_ARTY_HE, 15, false),
    SHELL_HE2(ModAmmoItems.AMMO_ARTY_HE2, 15, false),
    SHELL_WP(ModAmmoItems.AMMO_ARTY_WP, 10, true),
    SHELL_WP_ENHANCED(ModAmmoItems.AMMO_ARTY_WP_ENHANCED, 10, true),
    SHELL_NUKE(ModAmmoItems.AMMO_ARTY_NUKE, 0, false),
    SHELL_NUKE_ENHANCED(ModAmmoItems.AMMO_ARTY_NUKE_ENHANCED, 0, false),
    SHELL_SINKER(ModAmmoItems.AMMO_ARTY_SINKER, 0, false),
    SHELL_MIRV(ModAmmoItems.AMMO_ARTY_MIRV, 0, false),
    ROCKET(ModItems.AMMO_HIMARS_STANDARD, 20, false),
    ROCKET_HE(ModItems.AMMO_HIMARS_STANDARD_HE, 20, false),
    ROCKET_WP(ModItems.AMMO_HIMARS_STANDARD_WP, 20, true),
    ROCKET_TB(ModItems.AMMO_HIMARS_STANDARD_TB, 20, false),
    ROCKET_NUKE(ModItems.AMMO_HIMARS_STANDARD_MINI_NUKE, 0, false),
    ROCKET_LAVA(ModItems.AMMO_HIMARS_STANDARD_LAVA, 20, true),
    LARGE_ROCKET(ModItems.AMMO_HIMARS_SINGLE, 50, false),
    LARGE_ROCKET_TB(ModItems.AMMO_HIMARS_SINGLE_TB, 50, false),
    SHELL_CHLORINE(ModAmmoItems.AMMO_ARTY_CHLORINE, 5, false,
            new GasCloud(Fluids.CHLORINE, 1, 3, 15F, 7.5F, 0, 5F, 0F)),
    SHELL_PHOSGENE(ModAmmoItems.AMMO_ARTY_PHOSGENE, 5, false,
            new GasCloud(Fluids.PHOSGENE, 3, 5, 15F, 10F, 15, 10F, 15F)),
    SHELL_MUSTARD(ModAmmoItems.AMMO_ARTY_MUSTARD, 5, false,
            new GasCloud(Fluids.MUSTARDGAS, 5, 5, 20F, 10F, 25, 15F, 30F));

    private final Supplier<Item> item;
    private final float blast;
    private final boolean incendiary;

    private final GasCloud gasCloud;

    TurretPayload(Supplier<Item> item, float blast, boolean incendiary) {
        this(item, blast, incendiary, null);
    }

    TurretPayload(Supplier<Item> item, float blast, boolean incendiary, GasCloud gasCloud) {
        this.gasCloud = gasCloud;
        this.item = item;
        this.blast = blast;
        this.incendiary = incendiary;
    }

    public static List<Item> ammo(boolean launcher) {
        return Arrays.stream(values()).filter(payload -> payload.isRocket() == launcher).map(payload -> payload.item.get()).toList();
    }

    public static TurretPayload from(ItemStack stack) {
        for (TurretPayload payload : values()) {
            if (stack.is(payload.item.get())) return payload;
        }
        return SHELL;
    }

    private boolean isRocket() {
        return ordinal() >= ROCKET.ordinal() && ordinal() <= LARGE_ROCKET_TB.ordinal();
    }

    boolean split(EntityTurretOrdnance projectile) {
        int count = switch (this) {
            case SHELL_WP_ENHANCED -> 10;
            case SHELL_MIRV -> 5;
            default -> 0;
        };
        if (count == 0) return false;
        var level = projectile.level();
        var childItem = this == SHELL_MIRV ? ModAmmoItems.AMMO_ARTY_NUKE.get() : ModAmmoItems.AMMO_ARTY_WP.get();
        var velocity = projectile.getDeltaMovement();
        for (int i = 0; i < count; i++) {
            var child = new EntityTurretOrdnance(com.hbm.entity.ModEntities.TURRET_ORDNANCE.get(), level);
            child.setItem(new ItemStack(childItem));
            child.setPos(projectile.getX(), projectile.getY(), projectile.getZ());
            child.setDeltaMovement(i == 0 ? velocity : velocity.add(level.random.nextGaussian() * 5, 0, level.random.nextGaussian() * 5));
            level.addFreshEntity(child);
        }
        return true;
    }
    public boolean singlePod() {
        return this == LARGE_ROCKET || this == LARGE_ROCKET_TB;
    }

    Vec3 impactPosition(EntityTurretOrdnance projectile, Vec3 pos) {
        return this == SHELL_SINKER ? pos.add(0, -2, 0) : pos;
    }

    void detonate(EntityTurretOrdnance projectile, Vec3 hit) {
        Level level = projectile.level();
        Vec3 pos = impactPosition(projectile, hit);
        if (gasCloud != null) {
            Vec3 burst = pos.subtract(projectile.getDeltaMovement().normalize());
            level.explode(projectile, burst.x, burst.y, burst.z, blast, false, Level.ExplosionInteraction.TNT);
            gasCloud.spawn(level, pos, burst);
            return;
        }
        switch (this) {
            case SHELL_NUKE, SHELL_NUKE_ENHANCED, SHELL_SINKER, SHELL_MIRV, ROCKET_NUKE -> {
                var settings = this == SHELL_NUKE_ENHANCED ? ExplosionNukeSmall.PARAMS_HIGH : ExplosionNukeSmall.PARAMS_MEDIUM;
                ExplosionNukeSmall.explode(level, pos.x, pos.y, pos.z, settings);
            }
            default -> {
                level.explode(projectile, pos.x, pos.y, pos.z, blast, incendiary, Level.ExplosionInteraction.TNT);
                switch (this) {
                    case SHELL_WP, SHELL_WP_ENHANCED, ROCKET_WP -> level.addFreshEntity(EntityFireLingering.create(
                            level, pos, this == SHELL_WP_ENHANCED ? 18F : 12F, 4F, 600, EntityFireLingering.TYPE_PHOSPHORUS));
                    case ROCKET_TB, LARGE_ROCKET_TB -> level.addFreshEntity(EntityFireLingering.create(
                            level, pos, this == LARGE_ROCKET_TB ? 20F : 12F, 5F, 160, EntityFireLingering.TYPE_DIESEL));
                    case ROCKET_LAVA -> {
                        var block = net.minecraft.core.BlockPos.containing(pos);
                        if (level.getBlockState(block).canBeReplaced()) {
                            level.setBlockAndUpdate(block, ModBlocks.VOLCANIC_LAVA_BLOCK.get().defaultBlockState());
                        }
                    }
                    default -> {}
                }
            }
        }
    }

    private record GasCloud(Supplier<FluidTypeHBM> fluid, int count, int depth, float width, float height,
                            double spread, float heavyMetal, float poison) {
        void spawn(Level level, Vec3 impact, Vec3 burst) {
            for (int i = 0; i < count; i++) {
                double x = i == 0 ? burst.x : burst.x + level.random.nextGaussian() * spread;
                double z = i == 0 ? burst.z : burst.z + level.random.nextGaussian() * spread;
                var cloud = new EntityMist(level).setFluidType(fluid.get()).setArea(width, height);
                cloud.setPos(x, burst.y - depth, z);
                level.addFreshEntity(cloud);
            }
            BlockPos pos = BlockPos.containing(impact);
            PollutionHandler.incrementPollution(level, pos, PollutionType.HEAVYMETAL, heavyMetal);
            if (poison > 0) PollutionHandler.incrementPollution(level, pos, PollutionType.POISON, poison);
        }
    }

}
