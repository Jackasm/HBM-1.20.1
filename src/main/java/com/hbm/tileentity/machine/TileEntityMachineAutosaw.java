package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardReceiver;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.AuxParticlePacketNT;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.ModDamageSource;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class TileEntityMachineAutosaw extends TileEntityFieldHarvester implements IBufPacketReceiver, IFluidStandardReceiver, IFluidCopiable {

    public static final Set<FluidTypeHBM> acceptedFuels = new HashSet<>();

    static {
        acceptedFuels.add(Fluids.WOODOIL.get());
        acceptedFuels.add(Fluids.ETHANOL.get());
        acceptedFuels.add(Fluids.FISHOIL.get());
        acceptedFuels.add(Fluids.HEAVYOIL.get());
        acceptedFuels.add(Fluids.COALCREOSOTE.get());
    }

    public FluidTankHBM tank;

    public boolean isOn;
    public boolean isSuspended;
    // После холостого взмаха выходим из всего сектора поиска ±5°.
    private static final int MISSED_SWEEP_SKIP = 10;
    private int forceSkip;
    private boolean cutDuringSweep;
    public float syncYaw;
    public float rotationYaw;
    public Direction rear = Direction.SOUTH;
    public float prevRotationYaw;
    public float syncPitch;
    public float rotationPitch;
    public float prevRotationPitch;

    // 0: searching, 1: extending, 2: retracting
    private int state = 0;

    private int turnProgress;

    public float spin;
    public float lastSpin;

    public TileEntityMachineAutosaw(BlockPos pos, BlockState state) {
        super(ModTileEntity.AUTOSAW.get(), pos, state);
        this.tank = new FluidTankHBM(Fluids.WOODOIL.get(), FUEL_CAPACITY);
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return acceptedFuels.contains(type);
    }

    public void tick() {
        if (level == null) return;

        if (!level.isClientSide) {
            if (level.getGameTime() % 20 == 0) loadFuel();
            if (!isSuspended && level.getGameTime() % 20 == 0) {
                if (tank.getFill() > 0) {
                    tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
                    this.isOn = true;
                } else {
                    this.isOn = false;
                }

                this.subscribeToAllAround(tank.getTankType(), this);
            }

            if (isOn && !isSuspended) {
                Vec3 pivot = new Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 1.75, worldPosition.getZ() + 0.5);
                Vec3 upperArm = new Vec3(0, 0, -4);
                upperArm = upperArm.xRot((float) Math.toRadians(80 - rotationPitch));
                upperArm = upperArm.yRot(-(float) Math.toRadians(rotationYaw));
                Vec3 lowerArm = new Vec3(0, 0, -4);
                lowerArm = lowerArm.xRot((float) -Math.toRadians(80 - rotationPitch));
                lowerArm = lowerArm.yRot(-(float) Math.toRadians(rotationYaw));
                Vec3 armTip = new Vec3(0, 0, -2);
                armTip = armTip.yRot(-(float) Math.toRadians(rotationYaw));

                double cX = pivot.x + upperArm.x + lowerArm.x + armTip.x;
                double cY = pivot.y;
                double cZ = pivot.z + upperArm.z + lowerArm.z + armTip.z;

                List<LivingEntity> affected = level.getEntitiesOfClass(LivingEntity.class,
                        new AABB(cX - 1, cY - 0.25, cZ - 1, cX + 1, cY + 0.25, cZ + 1));

                for (LivingEntity e : affected) {
                    if (e.isAlive() && e.hurt(ModDamageSource.createDamageSource(
                            ModDamageSource.TURBOFAN, null, null, level), 100)) {
                        level.playSound(null, e.getX(), e.getY(), e.getZ(),
                                SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.BLOCKS, 2.0F,
                                0.95F + level.random.nextFloat() * 0.2F);
                        int count = Math.min((int) Math.ceil(e.getMaxHealth() / 4), 250);
                        CompoundTag data = new CompoundTag();
                        data.putString("type", "vanillaburst");
                        data.putInt("count", count * 4);
                        data.putDouble("motion", 0.1D);
                        data.putString("mode", "blockdust");
                        data.putString("block", Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(Blocks.REDSTONE_BLOCK)).toString());
                        PacketDispatcher.sendToAllAround(new AuxParticlePacketNT(data,
                                        e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ()),
                                level, e.blockPosition(), 50);
                    }
                }

                if (state == 0) {
                    this.rotationYaw += 1;

                    if (this.rotationYaw >= 360) {
                        this.rotationYaw -= 360;
                    }

                    if (forceSkip > 0) {
                        forceSkip--;
                    } else {
                        final double CUT_ANGLE = Math.toRadians(5);
                        double rotationYawRads = Math.toRadians((rotationYaw + 270) % 360);

                        outer:
                        for (int dx = -9; dx <= 9; dx++) {
                            for (int dz = -9; dz <= 9; dz++) {
                                int sqrDst = dx * dx + dz * dz;

                                if (sqrDst <= 4 || sqrDst > 81)
                                    continue;

                                double angle = Math.atan2(dz, dx);
                                double relAngle = Math.abs(angle - rotationYawRads);
                                relAngle = Math.abs((relAngle + Math.PI) % (2 * Math.PI) - Math.PI);

                                if (relAngle > CUT_ANGLE)
                                    continue;

                                int x = worldPosition.getX() + dx;
                                int y = worldPosition.getY() + 1;
                                int z = worldPosition.getZ() + dz;

                                BlockPos target = new BlockPos(x, y, z);
                                if (!level.hasChunkAt(target)) continue;
                                BlockState candidate = level.getBlockState(target);
                                if (!canSaw(candidate)) continue;

                                cutDuringSweep = false;
                                state = 1;
                                break outer;
                            }
                        }
                    }
                }

                int hitY = (int) Math.floor(cY);
                int hitX0 = (int) Math.floor(cX - 0.5);
                int hitZ0 = (int) Math.floor(cZ - 0.5);
                int hitX1 = (int) Math.floor(cX + 0.5);
                int hitZ1 = (int) Math.floor(cZ + 0.5);

                this.tryInteract(hitX0, hitY, hitZ0);
                this.tryInteract(hitX1, hitY, hitZ0);
                this.tryInteract(hitX0, hitY, hitZ1);
                this.tryInteract(hitX1, hitY, hitZ1);

                if (state == 1) {
                    this.rotationPitch += 2;

                    if (this.rotationPitch > 80) {
                        this.rotationPitch = 80;
                        state = 2;
                        if (!cutDuringSweep) forceSkip = MISSED_SWEEP_SKIP;
                    }
                }

                if (state == 2) {
                    this.rotationPitch -= 2;

                    if (this.rotationPitch <= 0) {
                        this.rotationPitch = 0;
                        state = 0;
                    }
                }
            }

            this.networkPackNT(100);
        } else {
            this.lastSpin = this.spin;

            if (isOn && !isSuspended) {
                this.spin += 15F;

                Vec3 vec = new Vec3(0.625, 0, 1.625);
                vec = vec.yRot(-(float) Math.toRadians(rotationYaw));

                level.addParticle(ParticleTypes.SMOKE,
                        worldPosition.getX() + 0.5 + vec.x,
                        worldPosition.getY() + 2.0625,
                        worldPosition.getZ() + 0.5 + vec.z,
                        0, 0, 0);
            }

            if (this.spin >= 360F) {
                this.spin -= 360F;
                this.lastSpin -= 360F;
            }

            this.prevRotationYaw = this.rotationYaw;
            this.prevRotationPitch = this.rotationPitch;

            if (this.turnProgress > 0) {
                double d0 = Mth.wrapDegrees(this.syncYaw - (double) this.rotationYaw);
                double d1 = Mth.wrapDegrees(this.syncPitch - (double) this.rotationPitch);
                this.rotationYaw = (float) ((double) this.rotationYaw + d0 / (double) this.turnProgress);
                this.rotationPitch = (float) ((double) this.rotationPitch + d1 / (double) this.turnProgress);
                --this.turnProgress;
            } else {
                this.rotationYaw = this.syncYaw;
                this.rotationPitch = this.syncPitch;
            }
        }
    }

    public static boolean canSaw(BlockState state) {
        if (state.is(Blocks.BAMBOO) || state.is(Blocks.BAMBOO_SAPLING)) return false;
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)
                || state.is(Blocks.MANGROVE_ROOTS) || state.is(Blocks.MUDDY_MANGROVE_ROOTS);
    }

    protected void tryInteract(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.hasChunkAt(pos)) return;
        BlockState target = level.getBlockState(pos);
        if (canSaw(target) && target.is(BlockTags.LOGS)) {
            fellTree(pos);
            state = 2;
        } else if (canSaw(target)) {
            collectBlock(pos);
            cutDuringSweep = true;
        } else if (state == 1 && !target.getCollisionShape(level, pos).isEmpty()) {
            state = 2;
            forceSkip = MISSED_SWEEP_SKIP;
        }
    }

    protected void fellTree(BlockPos start) {
        Block trunk = level.getBlockState(start).getBlock();
        Set<BlockPos> logs = new HashSet<>();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        logs.add(start);
        pending.add(start);
        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            for (BlockPos candidate : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                int distance = candidate.distManhattan(pos);
                if (distance == 0 || distance > 2 || Math.abs(candidate.getY() - start.getY()) > 32
                        || Math.abs(candidate.getX() - start.getX()) > 10 || Math.abs(candidate.getZ() - start.getZ()) > 10
                        || !level.hasChunkAt(candidate) || !level.getBlockState(candidate).is(trunk)) continue;
                BlockPos log = candidate.immutable();
                if (logs.add(log)) pending.add(log);
            }
        }
        var roots = logs.stream().filter(pos -> !logs.contains(pos.below()))
                .toList();
        Set<BlockPos> canopy = findCanopy(logs);
        for (BlockPos log : logs) collectBlock(log);
        for (BlockPos leaf : canopy) collectBlock(leaf);
        Block sapling = getSaplingFromLog(trunk);
        if (sapling != null) {
            BlockState replacement = sapling.defaultBlockState();
            for (BlockPos root : roots) {
                if (level.isEmptyBlock(root) && replacement.canSurvive(level, root)) level.setBlockAndUpdate(root, replacement);
            }
        }
    }

    private Set<BlockPos> findCanopy(Set<BlockPos> felledLogs) {
        Set<BlockPos> canopy = adjacentLeaves(felledLogs, 6);
        Set<BlockPos> nearbyLeaves = adjacentLeaves(canopy, 5);
        nearbyLeaves.addAll(canopy);
        Set<BlockPos> standingLogs = new HashSet<>();
        for (BlockPos leaf : nearbyLeaves) {
            for (Direction side : Direction.values()) {
                BlockPos neighbor = leaf.relative(side);
                if (level.hasChunkAt(neighbor) && !felledLogs.contains(neighbor)
                        && level.getBlockState(neighbor).is(BlockTags.LOGS)) {
                    standingLogs.add(neighbor);
                }
            }
        }
        canopy.removeAll(adjacentLeaves(standingLogs, 6));
        canopy.removeIf(pos -> level.getBlockState(pos).getOptionalValue(LeavesBlock.PERSISTENT).orElse(false));
        return canopy;
    }

    private Set<BlockPos> adjacentLeaves(Set<BlockPos> start, int reach) {
        Set<BlockPos> seen = new HashSet<>(start);
        Set<BlockPos> leaves = new HashSet<>();
        var ring = start;
        for (int step = 0; step < reach && !ring.isEmpty(); step++) {
            Set<BlockPos> next = new HashSet<>();
            for (BlockPos pos : ring) {
                for (Direction side : Direction.values()) {
                    BlockPos neighbor = pos.relative(side);
                    if (level.hasChunkAt(neighbor) && level.getBlockState(neighbor).is(BlockTags.LEAVES)
                            && seen.add(neighbor)) {
                        next.add(neighbor);
                    }
                }
            }
            leaves.addAll(next);
            ring = next;
        }
        return leaves;
    }

    @Override protected int overflowPickupDelay() { return 0; }

    @Override protected Direction outputDirection() {
        return rear;
    }

    private void collectBlock(BlockPos pos) {
        if (!(level instanceof ServerLevel server)) return;
        BlockState state = server.getBlockState(pos);
        var drops = Block.getDrops(state, server, pos, server.getBlockEntity(pos));
        if (server.destroyBlock(pos, false)) drops.forEach(stack -> eject(server, stack));
    }

    private Block getSaplingFromLog(Block log) {
        if (log == Blocks.OAK_LOG) return Blocks.OAK_SAPLING;
        if (log == Blocks.SPRUCE_LOG) return Blocks.SPRUCE_SAPLING;
        if (log == Blocks.BIRCH_LOG) return Blocks.BIRCH_SAPLING;
        if (log == Blocks.JUNGLE_LOG) return Blocks.JUNGLE_SAPLING;
        if (log == Blocks.ACACIA_LOG) return Blocks.ACACIA_SAPLING;
        if (log == Blocks.DARK_OAK_LOG) return Blocks.DARK_OAK_SAPLING;
        if (log == Blocks.MANGROVE_LOG) return Blocks.MANGROVE_PROPAGULE;
        if (log == Blocks.CHERRY_LOG) return Blocks.CHERRY_SAPLING;
        if (log == Blocks.CRIMSON_STEM) return Blocks.CRIMSON_FUNGUS;
        if (log == Blocks.WARPED_STEM) return Blocks.WARPED_FUNGUS;
        return null;
    }

    @Override
    public void serialize(ByteBuf buf) {
        buf.writeBoolean(this.isOn);
        buf.writeBoolean(this.isSuspended);
        buf.writeFloat(this.rotationYaw);
        buf.writeFloat(this.rotationPitch);
        this.tank.serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        this.isOn = buf.readBoolean();
        this.isSuspended = buf.readBoolean();
        this.syncYaw = buf.readFloat();
        this.syncPitch = buf.readFloat();
        this.turnProgress = 3;
        this.tank.deserialize(buf);
    }

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        if (nbt.contains("rear")) rear = Direction.from3DDataValue(nbt.getInt("rear"));
        this.isOn = nbt.getBoolean("isOn");
        this.isSuspended = nbt.getBoolean("isSuspended");
        this.forceSkip = nbt.getInt("skip");
        this.rotationYaw = nbt.getFloat("yaw");
        this.rotationPitch = nbt.getFloat("pitch");
        this.state = nbt.getInt("state");
        this.tank.readFromNBT(nbt, "t");
        this.tank.changeTankSize(FUEL_CAPACITY);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.putInt("rear", rear.get3DDataValue());
        nbt.putBoolean("isOn", this.isOn);
        nbt.putBoolean("isSuspended", this.isSuspended);
        nbt.putInt("skip", this.forceSkip);
        nbt.putFloat("yaw", this.rotationYaw);
        nbt.putFloat("pitch", this.rotationPitch);
        nbt.putInt("state", this.state);
        this.tank.writeToNBT(nbt, "t");
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return new FluidTankHBM[]{tank};
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{tank};
    }

    private AABB renderBB = null;

    @Override
    public AABB getRenderBoundingBox() {
        if (renderBB == null) {
            renderBB = new AABB(
                    worldPosition.getX() - 12,
                    worldPosition.getY(),
                    worldPosition.getZ() - 12,
                    worldPosition.getX() + 13,
                    worldPosition.getY() + 10,
                    worldPosition.getZ() + 13
            );
        }
        return renderBB;
    }

    @Override
    public FluidTankHBM getTankToPaste() {
        return tank;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return LazyOptional.of(() -> tank).cast();
        }
        return super.getCapability(cap, side);
    }
}