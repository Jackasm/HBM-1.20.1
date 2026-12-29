package com.hbm.tileentity.machine;

import com.hbm.blocks.machine.BlockCargoElevator;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TileEntityCargoElevator extends BlockEntity {
    private int height, target, progress;
    private double previous;

    public TileEntityCargoElevator(BlockPos pos, BlockState state) {
        super(ModTileEntity.CARGO_ELEVATOR.get(), pos, state);
    }

    public int height() { return height; }
    public double extension() { return progress / 10.0; }
    public double interpolated(float partial) { return Mth.lerp(partial, previous, extension()); }

    public boolean extend(BlockCargoElevator block) {
        var next = worldPosition.above(height + 1);
        if (level.isOutsideBuildHeight(next)) return false;
        var layer = BlockPos.betweenClosed(next.offset(-1, 0, -1), next.offset(1, 0, 1));
        for (var p : layer) {
            if (!level.getWorldBorder().isWithinBounds(p) || !level.getBlockState(p).canBeReplaced()) return false;
        }
        for (var p : layer) level.setBlockAndUpdate(p, block.getExtraState(Direction.UP));
        height++;
        sync();
        return true;
    }

    public void toggle() {
        target = target == 0 ? height : 0;
        sync();
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileEntityCargoElevator lift) {
        if (!level.isClientSide && level.getBlockState(pos.below()).is(state.getBlock())) {
            var block = (BlockCargoElevator) state.getBlock();
            var core = block.findCore(level, pos.below());
            if (core != null && core.getX() == pos.getX() && core.getZ() == pos.getZ()
                    && level.getBlockEntity(core) instanceof TileEntityCargoElevator lower
                    && core.getY() + lower.height + 1 == pos.getY()) {
                lower.height += lift.height + 1;
                for (var p : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
                    level.setBlockAndUpdate(p, block.getExtraState(Direction.UP));
                }
                level.removeBlockEntity(pos);
                lower.sync();
                return;
            }
        }
        lift.previous = lift.extension();
        int step = Integer.compare(lift.target * 10, lift.progress);
        if (step == 0) return;
        double oldTop = pos.getY() + 1 + lift.previous;
        lift.progress += step;
        double top = pos.getY() + 1 + lift.extension();
        var area = new AABB(pos.getX() - 0.99, Math.min(top, oldTop) - 0.001, pos.getZ() - 0.99,
                pos.getX() + 1.99, Math.max(top, oldTop) + 0.001, pos.getZ() + 1.99);
        for (var entity : level.getEntities(null, area)) {
            double feet = entity.getBoundingBox().minY;
            if (feet < area.minY || feet > area.maxY || entity.isPassenger() || entity.noPhysics) continue;
            entity.move(MoverType.SELF, new Vec3(0, top - feet, 0));
            entity.setOnGround(true);
            entity.fallDistance = 0;
        }
        if (!level.isClientSide) {
            lift.setChanged();
            if (lift.progress == lift.target * 10) lift.sync();
        }
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("height", height);
        tag.putInt("targetExtension", target);
        tag.putDouble("extension", extension());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        height = Math.max(0, tag.getInt("height"));
        target = Mth.clamp(tag.getInt("targetExtension"), 0, height);
        progress = (int) Math.round(Mth.clamp(tag.getDouble("extension"), 0, height) * 10);
        previous = extension();
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(1, 0, 1).expandTowards(0, height, 0); }
}
