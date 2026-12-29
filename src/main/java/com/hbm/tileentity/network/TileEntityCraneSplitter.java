package com.hbm.tileentity.network;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.network.CraneSplitter;
import com.hbm.entity.item.EntityConveyorItem;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Exact weighted alternation state of the original HBM two-lane splitter. */
public class TileEntityCraneSplitter extends BlockEntity {
    private boolean right;
    private int remaining;
    private int leftRatio = 1;
    private int rightRatio = 1;

    public TileEntityCraneSplitter(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_SPLITTER.get(), pos, state);
    }

    public int leftRatio() { return leftRatio; }
    public int rightRatio() { return rightRatio; }

    public void adjustRatio(boolean left, int delta) {
        if (left) leftRatio = Math.max(1, Math.min(16, leftRatio + delta));
        else rightRatio = Math.max(1, Math.min(16, rightRatio + delta));
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /**
     * Split by individual item counts, retaining phase across input stacks.
     * Only call after both output lanes have accepted the transfer.
     */
    public ItemStack[] splitStack(ItemStack input) {
        if (input.isEmpty()) return new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
        int leftCount = 0, rightCount = 0, count = input.getCount();
        if (remaining <= 0) remaining = right ? rightRatio : leftRatio;
        while (count > 0) {
            int extracted = Math.min(remaining, count);
            remaining -= extracted;
            count -= extracted;
            if (right) rightCount += extracted;
            else leftCount += extracted;
            if (remaining <= 0) {
                right = !right;
                remaining = right ? rightRatio : leftRatio;
            }
        }
        setChanged();
        return new ItemStack[]{
                leftCount == 0 ? ItemStack.EMPTY : input.copyWithCount(leftCount),
                rightCount == 0 ? ItemStack.EMPTY : input.copyWithCount(rightCount)
        };
    }

    /**
     * Non-mutating weighted split preview. Entity spawn failure must not change
     * the persisted round-robin phase or dirty the block entity.
     */
    private ItemStack[] previewSplit(ItemStack input) {
        int count = input.getCount();
        int leftCount = 0;
        int rightCount = 0;
        boolean nextRight = right;
        int quota = remaining > 0 ? remaining : (nextRight ? rightRatio : leftRatio);
        while (count > 0) {
            int taken = Math.min(quota, count);
            count -= taken;
            quota -= taken;
            if (nextRight) rightCount += taken;
            else leftCount += taken;
            if (quota == 0) {
                nextRight = !nextRight;
                quota = nextRight ? rightRatio : leftRatio;
            }
        }
        return new ItemStack[]{
                leftCount == 0 ? ItemStack.EMPTY : input.copyWithCount(leftCount),
                rightCount == 0 ? ItemStack.EMPTY : input.copyWithCount(rightCount)
        };
    }

    /**
     * Accept an incoming conveyor stack only when both output lanes are clear.
     * Keep the weighted alternation phase unchanged if a transfer cannot finish.
     * The right lane is offset by one block, matching the original splitter layout.
     */
    public ItemStack receiveFromConveyor(Direction incomingFace, ItemStack offered) {
        if (level == null || level.isClientSide || offered.isEmpty()) return offered;
        if (!(getBlockState().getBlock() instanceof CraneSplitter)) return offered;
        Direction forward = getBlockState().getValue(CraneSplitter.FACING);
        if (incomingFace != forward.getOpposite()) return offered;
        Direction rightSide = forward.getClockWise();
        BlockPos rightHalf = worldPosition.relative(rightSide);
        if (!level.hasChunkAt(rightHalf)) return offered;
        BlockState rightState = level.getBlockState(rightHalf);
        if (!(rightState.getBlock() instanceof CraneSplitter)
                || !rightState.getValue(CraneSplitter.RIGHT_HALF)
                || rightState.getValue(CraneSplitter.FACING) != forward) return offered;
        BlockPos leftOutput = worldPosition.relative(forward);
        BlockPos rightOutput = worldPosition.relative(rightSide).relative(forward);
        // A weighted split may send the entire stack to one lane. Do not
        // block that transfer just because the unused lane is occupied.
        ItemStack[] split = previewSplit(offered);
        if ((!split[0].isEmpty() && !canOutput(leftOutput))
                || (!split[1].isEmpty() && !canOutput(rightOutput))) return offered;

        net.minecraft.world.entity.Entity leftItem = createOutput(leftOutput, split[0], forward);
        net.minecraft.world.entity.Entity rightItem = createOutput(rightOutput, split[1], forward);
        if (leftItem != null && !level.addFreshEntity(leftItem)) return offered;
        if (rightItem != null && !level.addFreshEntity(rightItem)) {
            if (leftItem != null) leftItem.discard();
            return offered;
        }
        // Commit the phase only after both output entities have spawned.
        splitStack(offered);
        return ItemStack.EMPTY;
    }

    private net.minecraft.world.entity.Entity createOutput(BlockPos destination, ItemStack stack, Direction forward) {
        if (stack.isEmpty()) return null;
        BlockState state = level.getBlockState(destination);
        if (state.getBlock() instanceof BlockConveyor) {
            return new EntityConveyorItem(level, Vec3.atCenterOf(destination), stack);
        }
        // A disconnected output must release its share on its own lane.
        ItemEntity dropped = new ItemEntity(level,
                destination.getX() + 0.5, destination.getY() + 0.5,
                destination.getZ() + 0.5, stack);
        dropped.setDeltaMovement(forward.getStepX() * 0.12, 0.04,
                forward.getStepZ() * 0.12);
        dropped.setPickUpDelay(10);
        return dropped;
    }

    private boolean canOutput(BlockPos destination) {
        if (!level.hasChunkAt(destination)) return false;
        BlockState outputState = level.getBlockState(destination);
        if (!(outputState.getBlock() instanceof BlockConveyor conveyor)) {
            return outputState.getCollisionShape(level, destination).isEmpty();
        }
        // Refuse belts that would carry the newly spawned item back into the splitter.
        Direction forward = getBlockState().getValue(CraneSplitter.FACING);
        if (conveyor.input(outputState) != forward.getOpposite()) return false;
        return level.getEntitiesOfClass(EntityConveyorItem.class,
                new AABB(destination).inflate(-0.1875)).isEmpty();
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) load(tag);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("pos", right);
        tag.putInt("count", remaining);
        tag.putInt("left", leftRatio);
        tag.putInt("right", rightRatio);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        right = tag.getBoolean("pos");
        remaining = Math.max(0, tag.getInt("count"));
        leftRatio = Math.max(1, Math.min(16, tag.getInt("left")));
        rightRatio = Math.max(1, Math.min(16, tag.getInt("right")));
    }
}
