package com.hbm.tileentity.turret;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.turret.StandardTurret;
import com.hbm.blocks.turret.StandardTurretBlock;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.handler.CasingEjector;
import com.hbm.inventory.container.ContainerTurretSentry;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.ModDamageSource;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TileEntityStandardTurret extends TileEntityTurretBaseNT implements MenuProvider {
    private static final CasingEjector EJECTOR = new CasingEjector().setMotion(-0.8, 0.8, 0).setAngleRange(0.1F, 0.1F);
    public final StandardTurret variant;
    private int firingTicks;
    private int reload;
    public int loaded;
    public float spin, lastSpin;
    private float spinSpeed;

    public static TileEntityStandardTurret create(BlockPos pos, BlockState state) {
        return switch (((StandardTurretBlock) state.getBlock()).turret) {
            case FRITZ -> new TileEntityTurretFritz(pos, state);
            case MAXWELL -> new TileEntityTurretMaxwell(pos, state);
            default -> new TileEntityStandardTurret(pos, state);
        };
    }

    public TileEntityStandardTurret(BlockPos pos, BlockState state) {
        super(ModTileEntity.TURRET_STANDARD.get(), pos, state);
        variant = ((StandardTurretBlock) state.getBlock()).turret;
    }

    @Override public List<Integer> getAmmoList() { return variant.ammo; }
    @Override public String getName() { return variant.nameKey; }
    @Override public double getHeightOffset() { return 1.5D; }
    @Override public double getBarrelLength() { return variant.barrel; }
    @Override public boolean usesCasings() { return variant.casingDelay >= 0; }
    @Override public CasingEjector getEjector() { return EJECTOR; }
    @Override public int casingDelay() { return variant.casingDelay; }
    @Override public long getMaxPower() { return variant.capacity; }
    @Override public long getConsumption() { return variant.consumption; }
    @Override public int getDecetorInterval() { return 10; }
    @Override public double getDecetorRange() { return variant.range; }
    @Override public double getDecetorGrace() { return variant.grace; }
    @Override public double getTurretYawSpeed() { return variant.yawSpeed; }
    @Override public double getTurretPitchSpeed() { return variant.pitchSpeed; }
    @Override public double getTurretDepression() { return variant.depression; }
    @Override public double getTurretElevation() { return variant.elevation; }
    @Override public double getAcceptableInaccuracy() { return variant.accuracy; }
    @Override public boolean hasThermalVision() { return true; }
    @Override public boolean hasPower() { return power >= getConsumption(); }
    @Override public boolean isOn() { return isOn; }

    @Override
    public boolean entityAcceptableTarget(Entity entity) {
        return entity instanceof LivingEntity && (!(entity instanceof Player player) || !player.isCreative());
    }

    @Override
    public Vec3 getHorizontalOffset() {
        BlockState state = getBlockState();
        return ((com.hbm.blocks.turret.StandardTurretBlock) state.getBlock()).getModelOffset(state.getValue(BlockDummyable.FACING));
    }

    @Override
    protected Vec3 getCasingSpawnPos() {
        return getTurretPos().add(new Vec3(-1.125, 0.125, 0.25)
                .zRot((float) -rotationPitch).yRot((float) -(rotationYaw + Math.PI * 0.5D)));
    }

    @Override
    protected void updateConnections() {
        var block = (StandardTurretBlock) getBlockState().getBlock();
        for (var port : block.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
            trySubscribe(level, port.pos(), port.dir());
        }
    }

    @Override
    public void tick() {
        if (level == null) return;
        if (!level.isClientSide && variant == StandardTurret.RICHARD) {
            if (getFirstConfigLoaded() == null) {
                loaded = 0;
                reload = 0;
            } else if (reload > 0) {
                if (--reload == 0) loaded = 17;
            } else if (loaded == 0) {
                reload = 100;
            }
        }
        if (!level.isClientSide && variant == StandardTurret.JEREMY && reload > 0 && --reload == 0) {
            level.playSound(null, worldPosition, com.hbm.sound.ModSounds.TURRET_JEREMY_RELOAD.get(), SoundSource.BLOCKS, 2F, 1F);
        }
        super.tick();
        if (level.isClientSide) {
            float step = variant == StandardTurret.TAUON ? 4 : 2;
            spinSpeed = tPos != null ? Math.min(45, spinSpeed + step) : Math.max(0, spinSpeed - step);
            lastSpin = spin;
            spin += spinSpeed;
            if (spin >= 360) {
                spin -= 360;
                lastSpin -= 360;
            }
        } else if (tPos == null) {
            firingTicks = Math.max(0, Math.min(variant.spinUp, firingTicks - 1));
        }
    }

    @Override
    public void updateFiringTick() {
        if (level == null || level.isClientSide || !isOn() || tPos == null) return;
        if (variant == StandardTurret.RICHARD && loaded == 0) return;
        if (++firingTicks <= variant.spinUp || firingTicks % variant.shotInterval != 0) return;
        BulletConfig config = getFirstConfigLoaded();
        if (config == null) return;

        if (variant == StandardTurret.TAUON) {
            if (target == null) return;
            target.hurt(ModDamageSource.createDamageSource(ModDamageSource.SUBATOMIC, null, null, level),
                    variant.damage * (1 + level.random.nextFloat() / 3F));
        } else if (variant == StandardTurret.RICHARD) {
            Vec3 offset = barrelDirection().scale(variant.barrel);
            EntityBulletBaseMK4 projectile = new EntityBulletBaseMK4(level, config, variant.damage, config.spread,
                    (float) rotationYaw, (float) rotationPitch);
            Vec3 muzzle = getTurretPos().add(offset);
            projectile.setPos(muzzle.x, muzzle.y, muzzle.z);
            projectile.setLockonTarget(target);
            level.addFreshEntity(projectile);
            loaded--;
        } else {
            spawnBullet(config, variant.damage);
            if (variant == StandardTurret.JEREMY) reload = 20;
        }
        consumeAmmo(config);
        float volume = variant == StandardTurret.JEREMY || variant == StandardTurret.TAUON ? 4F : 2F;
        level.playSound(null, worldPosition, variant.fireSound.get(), SoundSource.BLOCKS, volume, 1F);
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ContainerTurretSentry(id, inventory, this);
    }

    @Override public void serialize(ByteBuf buffer) {
        super.serialize(buffer);
        buffer.writeInt(loaded);
    }

    @Override public void deserialize(ByteBuf buffer) {
        super.deserialize(buffer);
        loaded = buffer.readInt();
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Loaded", loaded);
        tag.putInt("Reload", reload);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        loaded = tag.getInt("Loaded");
        reload = tag.getInt("Reload");
    }
}
