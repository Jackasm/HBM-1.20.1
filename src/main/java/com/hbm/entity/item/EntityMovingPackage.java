package com.hbm.entity.item;

import com.hbm.blocks.network.BlockConveyor;
import com.hbm.entity.ModEntities;
import com.hbm.tileentity.network.TileEntityCraneUnboxer;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/** Persistent multi-stack conveyor package, matching the original 21-stack capacity. */
public class EntityMovingPackage extends Entity {
    private final List<ItemStack> contents = new ArrayList<>();

    public EntityMovingPackage(EntityType<? extends EntityMovingPackage> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public EntityMovingPackage(Level level, Vec3 position, List<ItemStack> stacks) {
        this(ModEntities.MOVING_PACKAGE.get(), level);
        setPos(position);
        setContents(stacks);
    }

    public void setContents(List<ItemStack> stacks) {
        contents.clear();
        for (ItemStack stack : stacks) {
            if (contents.size() == 21) break;
            if (!stack.isEmpty()) contents.add(stack.copy());
        }
    }

    public List<ItemStack> getContents() {
        return contents.stream().map(ItemStack::copy).toList();
    }

    @Override protected void defineSynchedData() {}

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        BlockPos pos = blockPosition();
        if (!(level().getBlockState(pos).getBlock() instanceof BlockConveyor belt)) {
            releaseContents();
            return;
        }
        // Packages share the same conveyor pathing as individual stacks.
        // Keep their lifetime independent of ordinary ItemEntity despawn.
        Vec3 next = belt.nextPosition(level(), pos, level().getBlockState(pos), position());
        BlockPos destination = BlockPos.containing(next);
        if (!level().hasChunkAt(destination)) return;
        if (!destination.equals(pos)
                && !(level().getBlockState(destination).getBlock() instanceof BlockConveyor)) {
            if (level().getBlockEntity(destination) instanceof TileEntityCraneUnboxer unboxer) {
                Direction incoming = Direction.getNearest(next.x - getX(),
                        next.y - getY(), next.z - getZ()).getOpposite();
                if (unboxer.directions().acceptsFrom(incoming)) {
                    if (unboxer.acceptPackage(getContents())) discard();
                    // Full receiver: remain on the conveyor rather than dropping contents.
                    return;
                }
            }
            // The package must not disappear when it reaches an unimplemented receiver.
            releaseContents();
            return;
        }
        setPos(next);
        hasImpulse = true;
    }

    public void releaseContents() {
        if (level().isClientSide || !isAlive()) return;
        for (ItemStack stack : contents) {
            ItemEntity item = new ItemEntity(level(), getX(), getY() + 0.125, getZ(), stack.copy());
            level().addFreshEntity(item);
        }
        contents.clear();
        discard();
    }

    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide && isAlive()) {
            for (ItemStack stack : contents) {
                ItemStack remaining = stack.copy();
                player.getInventory().add(remaining);
                if (!remaining.isEmpty()) player.drop(remaining, false);
            }
            contents.clear();
            discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public boolean hurt(@NotNull DamageSource source, float amount) {
        if (!level().isClientSide) releaseContents();
        return true;
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        contents.clear();
        ListTag list = tag.getList("contents", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && contents.size() < 21; i++) {
            ItemStack stack = ItemStack.of(list.getCompound(i));
            if (!stack.isEmpty()) contents.add(stack);
        }
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        ListTag list = new ListTag();
        for (ItemStack stack : contents) list.add(stack.save(new CompoundTag()));
        tag.put("contents", list);
    }
}
