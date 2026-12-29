package com.hbm.tileentity.turret;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.turret.StandardTurret;
import com.hbm.blocks.turret.StandardTurretBlock;
import com.hbm.entity.ModEntities;
import com.hbm.entity.projectile.EntityTurretOrdnance;
import com.hbm.handler.CasingEjector;
import com.hbm.inventory.container.ContainerTurretSentry;
import com.hbm.entity.projectile.TurretPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import com.hbm.tileentity.ModTileEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TileEntityArtilleryTurret extends TileEntityTurretBaseArtillery implements MenuProvider {
    public final StandardTurret variant;
    public int mode;
    public int loaded;
    public ItemStack displayedPod = ItemStack.EMPTY;
    public float crane, previousCrane;
    private int fireTicks;
    private int reloadTicks;
    private ItemStack payload = ItemStack.EMPTY;

    public TileEntityArtilleryTurret(BlockPos pos, BlockState state) {
        super(ModTileEntity.TURRET_ARTILLERY.get(), pos, state);
        variant = ((StandardTurretBlock) state.getBlock()).turret;
    }

    private boolean launcher() { return variant == StandardTurret.HIMARS; }
    private boolean manual() { return mode == (launcher() ? 1 : 2); }
    @Override public List<Integer> getAmmoList() { return List.of(); }
    @Override public String getName() { return variant.nameKey; }
    @Override public double getHeightOffset() { return launcher() ? 5 : 3; }
    @Override public double getBarrelLength() { return launcher() ? 0.5 : 9; }
    @Override public boolean usesCasings() { return false; }
    @Override public CasingEjector getEjector() { return null; }
    @Override public int casingDelay() { return 0; }
    @Override public Vec3 getCasingSpawnPos() { return getTurretPos(); }
    @Override public long getMaxPower() { return launcher() ? 1000000 : 100000; }
    @Override public long getConsumption() { return 20; }
    @Override public int getDecetorInterval() { return doLOSCheck() ? 20 : 200; }
    @Override public double getDetectorRange() { return launcher() ? 5000 : doLOSCheck() ? 250 : 3000; }
    @Override public double getDetectorGrace() { return launcher() ? 250 : doLOSCheck() ? 32 : 250; }
    @Override public double getDecetorRange() { return getDetectorRange(); }
    @Override public double getDecetorGrace() { return getDetectorGrace(); }
    @Override public double getTurretYawSpeed() { return 1; }
    @Override public double getTurretPitchSpeed() { return 0.5; }
    @Override public double getTurretDepression() { return 30; }
    @Override public double getTurretElevation() { return 90; }
    @Override public double getAcceptableInaccuracy() { return launcher() ? 5 : 0; }
    @Override public boolean hasThermalVision() { return true; }
    @Override public boolean hasPower() { return power >= getConsumption(); }
    @Override public boolean isOn() { return isOn; }
    @Override public boolean doLOSCheck() { return !launcher() && mode == 1; }

    @Override public boolean entityAcceptableTarget(Entity entity) {
        return entity instanceof LivingEntity && (!(entity instanceof Player player) || !player.isCreative());
    }

    @Override public Vec3 getHorizontalOffset() {
        BlockState state = getBlockState();
        return ((com.hbm.blocks.turret.StandardTurretBlock) state.getBlock()).getModelOffset(state.getValue(BlockDummyable.FACING));
    }

    @Override public Vec3 getTurretPos() {
        return Vec3.atLowerCornerOf(worldPosition).add(getHorizontalOffset()).add(0, getHeightOffset(), 0);
    }

    @Override protected void updateConnections() {
        var block = (BlockDummyable) getBlockState().getBlock();
        for (var port : block.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
            trySubscribe(level, port.pos(), port.dir());
        }
    }

    @Override public void enqueueTarget(double x, double y, double z) {
        if (!manual() || targetQueue.size() >= 64) return;
        super.enqueueTarget(x, y, z);
    }

    @Override protected void seekNewTarget() {
        if (!manual()) super.seekNewTarget();
    }

    @Override public void tick() {
        if (level == null) return;
        if (!level.isClientSide) {
            if (!isOn()) targetQueue.clear();
            if (manual()) {
                target = null;
                tPos = targetQueue.isEmpty() ? null : targetQueue.get(0);
            }
            if (launcher() && isOn() && hasPower()) reloadLauncher();
        } else {
            previousCrane += (crane - previousCrane) * 0.2F;
        }
        aligned = false;
        super.tick();
    }

    public List<net.minecraft.world.item.Item> getAmmoItems() {
        return TurretPayload.ammo(launcher());
    }

    private int findAmmo() {
        var items = getAmmoItems();
        for (int i = 1; i <= 9; i++) {
            if (items.contains(inventory.getStackInSlot(i).getItem())) return i;
        }
        return -1;
    }
    private void reloadLauncher() {
        if (loaded > 0) {
            crane = Math.max(0F, crane - 0.0125F);
            return;
        }
        int slot = findAmmo();
        if (slot < 0) {
            crane = Math.max(0F, crane - 0.0125F);
            reloadTicks = 0;
            return;
        }
        turnTowardsAngle(0, rotationYaw);
        if (!aligned) return;
        crane = Math.min(1F, ++reloadTicks / 80F);
        if (reloadTicks >= 80) {
            payload = inventory.extractItem(slot, 1, false);
            loaded = TurretPayload.from(payload).singlePod() ? 1 : 6;
            reloadTicks = 0;
            setChanged();
        }
    }

    @Override protected void alignTurret() {
        if (launcher() && (loaded <= 0 || crane > 0)) return;
        Vec3 delta = tPos.subtract(getTurretPos().add(barrelDirection().scale(getBarrelLength())));
        double yaw = -Math.atan2(delta.x, delta.z);
        if (launcher()) {
            turnTowardsAngle(Math.PI / 4, yaw);
            return;
        }
        double horizontal = delta.horizontalDistance();
        double speedSquared = launchSpeed() * launchSpeed();
        double gravity = EntityTurretOrdnance.GRAVITY;
        double discriminant = speedSquared * speedSquared - gravity * (gravity * horizontal * horizontal + 2 * delta.y * speedSquared);
        if (horizontal < 0.001 || discriminant < 0) return;
        double pitch = Math.atan((speedSquared + (doLOSCheck() ? -1 : 1) * Math.sqrt(discriminant)) / (gravity * horizontal));
        turnTowardsAngle(pitch, yaw);
    }

    private double launchSpeed() { return launcher() ? 2.5 : doLOSCheck() ? 20 : 50; }

    @Override public void updateFiringTick() {
        if (!isOn() || tPos == null || !aligned || (launcher() && (loaded <= 0 || crane > 0))) return;
        int delay = launcher() || mode != 0 ? 40 : 300;
        if (++fireTicks < delay) return;
        fireTicks = 0;
        int slot = launcher() ? -1 : findAmmo();
        if (!launcher() && slot < 0) return;
        ItemStack ammo = launcher() ? payload : inventory.getStackInSlot(slot);
        var projectile = new EntityTurretOrdnance(ModEntities.TURRET_ORDNANCE.get(), level);
        Vec3 direction = barrelDirection();
        Vec3 muzzle = getTurretPos().add(direction.scale(getBarrelLength()));
        projectile.setPos(muzzle.x, muzzle.y, muzzle.z);
        projectile.setDeltaMovement(direction.scale(launchSpeed()));
        projectile.setItem(ammo.copyWithCount(1));
        projectile.configure(launcher() ? tPos : null);
        if (launcher() && target != null) projectile.follow(target);
        if (!launcher() && !doLOSCheck()) projectile.armCluster(tPos.y);
        if (!level.addFreshEntity(projectile)) return;
        if (launcher()) {
            if (--loaded == 0) payload = ItemStack.EMPTY;
        } else {
            inventory.extractItem(slot, 1, false);
        }
        level.playSound(null, worldPosition, variant.fireSound.get(), SoundSource.BLOCKS, 25F, 1F);
        if (manual() && !targetQueue.isEmpty()) {
            targetQueue.remove(0);
            tPos = null;
        }
        setChanged();
    }

    @Override public void handleButtonPacket(int button) {
        if (button != 5) {
            super.handleButtonPacket(button);
            return;
        }
        mode = (mode + 1) % (launcher() ? 2 : 3);
        targetQueue.clear();
        target = null;
        tPos = null;
        fireTicks = 0;
        setChanged();
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerTurretSentry(id, inv, this);
    }

    @Override public void serialize(ByteBuf buffer) {
        super.serialize(buffer);
        buffer.writeByte(mode).writeByte(loaded).writeFloat(crane).writeInt(BuiltInRegistries.ITEM.getId(payload.getItem()));
    }

    @Override public void deserialize(ByteBuf buffer) {
        super.deserialize(buffer);
        mode = buffer.readUnsignedByte();
        loaded = buffer.readUnsignedByte();
        crane = buffer.readFloat();
        displayedPod = new ItemStack(BuiltInRegistries.ITEM.byId(buffer.readInt()));
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Mode", mode);
        tag.putInt("Loaded", loaded);
        tag.put("Payload", payload.save(new CompoundTag()));
        tag.putFloat("Crane", crane);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        mode = tag.getInt("Mode");
        loaded = tag.getInt("Loaded");
        payload = ItemStack.of(tag.getCompound("Payload"));
        if (payload.isEmpty()) loaded = 0;
        crane = tag.getFloat("Crane");
    }
}
