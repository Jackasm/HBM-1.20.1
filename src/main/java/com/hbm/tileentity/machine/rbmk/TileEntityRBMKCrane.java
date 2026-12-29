package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.HbmKeybinds.EnumKeybind;
import com.hbm.items.machine.ItemRBMKFuel;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

public final class TileEntityRBMKCrane extends BlockEntity {
    public static final int MAX_SPAN = 16;
    public static final int LIFT_TICKS = 25;
    public static final int GIRDER_HEIGHT = 6;
    private static final double SPEED = 0.05;

    @Nullable private BlockPos target;
    private int frontSpan, backSpan, leftSpan, rightSpan;
    private int girderRotation;
    private int deckHeight = RBMKColumn.COLUMN_HEIGHT + 1;
    private double front, left;
    private int lift = LIFT_TICKS;
    private boolean lowering;
    private boolean loadKey;
    private float frontTilt, leftTilt;
    private boolean targetAvailable;
    private ItemStack cargo = ItemStack.EMPTY;

    public TileEntityRBMKCrane(BlockPos pos, BlockState state) {
        super(ModTileEntity.RBMK_CRANE.get(), pos, state);
    }

    public Direction direction() { return getBlockState().getValue(BlockDummyable.FACING); }
    public Direction forward() { return direction().getOpposite(); }
    public Direction leftward() { return forward().getCounterClockWise(); }
    public @Nullable BlockPos target() { return target; }
    public int frontSpan() { return frontSpan; }
    public int backSpan() { return backSpan; }
    public int leftSpan() { return leftSpan; }
    public int rightSpan() { return rightSpan; }
    public int girderRotation() { return girderRotation; }
    public int deckHeight() { return deckHeight; }
    public double front() { return front; }
    public double left() { return left; }
    public float frontTilt() { return frontTilt; }
    public float leftTilt() { return leftTilt; }
    public float liftFraction() { return lift / (float) LIFT_TICKS; }
    public boolean busy() { return lowering || lift != LIFT_TICKS; }
    public boolean targetAvailable() { return targetAvailable; }
    public boolean loaded() { return !cargo.isEmpty(); }
    public double cargoHeat() { return ItemRBMKFuel.hullHeat(cargo); }
    public double cargoEnrichment() { return cargo.getItem() instanceof ItemRBMKFuel rod ? rod.enrichment(cargo) : 0; }

    public boolean link(BlockPos core) {
        if (level == null || level.isClientSide || busy() || !level.hasChunkAt(core)
                || !(level.getBlockEntity(core) instanceof TileEntityRBMKColumn column) || column.kind().isStandalone()) {
            return false;
        }
        int height = column.columnHeight() + 1;
        BlockPos beam = core.above(height + GIRDER_HEIGHT);
        if (level.isOutsideBuildHeight(beam) || !level.isEmptyBlock(beam)) return false;
        target = core.immutable();
        deckHeight = height;
        frontSpan = extent(beam, forward());
        backSpan = extent(beam, forward().getOpposite());
        leftSpan = extent(beam, leftward());
        rightSpan = extent(beam, leftward().getOpposite());
        front = 0;
        left = 0;
        sync();
        return true;
    }

    private int extent(BlockPos beam, Direction direction) {
        for (int step = 1; step <= MAX_SPAN; step++) {
            BlockPos pos = beam.relative(direction, step);
            if (!level.hasChunkAt(pos) || !level.isEmptyBlock(pos)) return step - 1;
        }
        return MAX_SPAN;
    }

    public void rotateGirder() {
        girderRotation = (girderRotation + 90) % 360;
        sync();
    }

    public @Nullable BlockPos currentColumnPos() {
        return target == null ? null : target.relative(forward(), Mth.floor(front + 0.5))
                .relative(leftward(), Mth.floor(left + 0.5));
    }

    private @Nullable TileEntityRBMKColumn currentColumn() {
        BlockPos pos = currentColumnPos();
        if (pos == null || level == null || !level.hasChunkAt(pos)
                || !(level.getBlockEntity(pos) instanceof TileEntityRBMKColumn column) || column.kind().isStandalone()) {
            return null;
        }
        if (column.columnHeight() + 1 != deckHeight) return null;
        BlockPos top = pos.above(column.columnHeight());
        return level.getBlockState(top).is(column.getBlockState().getBlock()) ? column : null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityRBMKCrane crane) {
        if (crane.target == null) return;
        Player player = level.getEntitiesOfClass(Player.class, crane.operatorArea(), Player::isAlive).stream()
                .filter(candidate -> !candidate.isSpectator())
                .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(pos.getX() + 0.5,
                        pos.getY() + 0.5, pos.getZ() + 0.5))).orElse(null);
        var keys = player == null ? null : HbmPlayerProps.getData(player);
        int along = keys == null ? 0 : axis(keys.getKeyPressed(EnumKeybind.CRANE_UP), keys.getKeyPressed(EnumKeybind.CRANE_DOWN));
        int across = keys == null ? 0 : axis(keys.getKeyPressed(EnumKeybind.CRANE_LEFT), keys.getKeyPressed(EnumKeybind.CRANE_RIGHT));
        boolean pressed = keys != null && keys.getKeyPressed(EnumKeybind.CRANE_LOAD);
        crane.tickControls(along, across, pressed && !crane.loadKey);
        crane.loadKey = pressed;
    }

    private static int axis(boolean positive, boolean negative) {
        return (positive ? 1 : 0) - (negative ? 1 : 0);
    }

    private AABB operatorArea() {
        Direction side = forward().getClockWise();
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY();
        double z = worldPosition.getZ() + 0.5;
        return new AABB(x - side.getStepX() * 1.5, y, z - side.getStepZ() * 1.5,
                x + side.getStepX() * 1.5 + forward().getStepX() * 2, y + 2,
                z + side.getStepZ() * 1.5 + forward().getStepZ() * 2);
    }

    public void tickControls(int along, int across, boolean start) {
        if (target == null || level == null || level.isClientSide) return;
        double oldFront = front, oldLeft = left;
        int oldLift = lift;
        float oldFrontTilt = frontTilt, oldLeftTilt = leftTilt;
        boolean oldAvailable = targetAvailable;
        if (busy()) {
            along = 0;
            across = 0;
        } else {
            front = Mth.clamp(front + Integer.signum(along) * SPEED, -backSpan, frontSpan);
            left = Mth.clamp(left + Integer.signum(across) * SPEED, -rightSpan, leftSpan);
            lowering = start;
        }
        frontTilt = 30F * Integer.signum(along);
        leftTilt = 30F * Integer.signum(across);
        TileEntityRBMKColumn column = currentColumn();
        targetAvailable = column != null && (column.kind().isFuelChannel() || column.kind() == RBMKColumn.Kind.STORAGE);
        if (column != null) column.markCraneTarget();
        if (lowering && --lift == 0) {
            lowering = false;
            if (targetAvailable) {
                if (cargo.isEmpty()) {
                    cargo = column.takeCraneFuel();
                } else if (column.insertCraneFuel(cargo)) {
                    cargo = ItemStack.EMPTY;
                }
            }
        } else if (!lowering && lift < LIFT_TICKS) {
            lift++;
        }
        if (front != oldFront || left != oldLeft || lift != oldLift || targetAvailable != oldAvailable
                || frontTilt != oldFrontTilt || leftTilt != oldLeftTilt) sync();
    }

    public ItemStack releaseCargo() {
        ItemStack result = cargo;
        cargo = ItemStack.EMPTY;
        return result;
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        target = tag.contains("target", Tag.TAG_LONG) ? BlockPos.of(tag.getLong("target")) : null;
        deckHeight = tag.contains("deckHeight", Tag.TAG_INT)
                ? Mth.clamp(tag.getInt("deckHeight"), 2, RBMKColumn.MAX_COLUMN_HEIGHT + 1)
                : RBMKColumn.COLUMN_HEIGHT + 1;
        frontSpan = Mth.clamp(tag.getInt("frontSpan"), 0, MAX_SPAN);
        backSpan = Mth.clamp(tag.getInt("backSpan"), 0, MAX_SPAN);
        leftSpan = Mth.clamp(tag.getInt("leftSpan"), 0, MAX_SPAN);
        rightSpan = Mth.clamp(tag.getInt("rightSpan"), 0, MAX_SPAN);
        front = Mth.clamp(tag.getDouble("front"), -backSpan, frontSpan);
        left = Mth.clamp(tag.getDouble("left"), -rightSpan, leftSpan);
        girderRotation = Math.floorMod(tag.getInt("rotation") / 90, 4) * 90;
        lift = tag.contains("lift", Tag.TAG_INT) ? Mth.clamp(tag.getInt("lift"), 0, LIFT_TICKS) : LIFT_TICKS;
        lowering = lift > 0 && tag.getBoolean("lowering");
        cargo = ItemStack.of(tag.getCompound("cargo"));
        if (!(cargo.getItem() instanceof ItemRBMKFuel)) cargo = ItemStack.EMPTY;
        frontTilt = tag.getFloat("frontTilt");
        leftTilt = tag.getFloat("leftTilt");
        targetAvailable = tag.getBoolean("available");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (target != null) tag.putLong("target", target.asLong());
        tag.putInt("deckHeight", deckHeight);
        tag.putInt("frontSpan", frontSpan);
        tag.putInt("backSpan", backSpan);
        tag.putInt("leftSpan", leftSpan);
        tag.putInt("rightSpan", rightSpan);
        tag.putDouble("front", front);
        tag.putDouble("left", left);
        tag.putInt("rotation", girderRotation);
        tag.putInt("lift", lift);
        tag.putBoolean("lowering", lowering);
        if (!cargo.isEmpty()) tag.put("cargo", cargo.save(new CompoundTag()));
    }

    @Override
    public CompoundTag getUpdateTag() {
        var tag = saveWithoutMetadata();
        tag.putFloat("frontTilt", frontTilt);
        tag.putFloat("leftTilt", leftTilt);
        tag.putBoolean("available", targetAvailable);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public AABB getRenderBoundingBox() {
        return target == null ? new AABB(worldPosition).inflate(3)
                : new AABB(worldPosition).minmax(new AABB(target).inflate(MAX_SPAN + 2));
    }
}