package com.hbm.tileentity.machine.albion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Server-owned particle state; not a Minecraft entity. */
public final class PAParticle {
    public static final int MAX_DEFOCUS = 1000;
    public BlockPos pos;
    public Direction dir;
    public int momentum, defocus, distanceTraveled;
    public final ItemStack input1, input2;
    public boolean invalid;
    public PAState state = PAState.RUNNING;

    public PAParticle(BlockPos pos, Direction dir, ItemStack input1, ItemStack input2) {
        this.pos = pos.immutable();
        this.dir = dir;
        this.input1 = input1.copy();
        this.input2 = input2.copy();
    }

    public void crash(PAState reason) {
        invalid = true;
        state = reason;
    }

    public void move(BlockPos next) { pos = next.immutable(); }
    public void addDistance(int distance) { distanceTraveled += distance; }
    public void resetDistance() { distanceTraveled = 0; }
    public void defocus(int amount) {
        defocus += amount;
        if (defocus > MAX_DEFOCUS) crash(PAState.CRASH_DEFOCUS);
    }
    public void focus(int amount) { defocus = Math.max(0, defocus - amount); }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("x", pos.getX());
        tag.putInt("y", pos.getY());
        tag.putInt("z", pos.getZ());
        tag.putByte("dir", (byte) dir.get3DDataValue());
        tag.putInt("momentum", momentum);
        tag.putInt("defocus", defocus);
        tag.putInt("dist", distanceTraveled);
        tag.put("input1", input1.save(new CompoundTag()));
        tag.put("input2", input2.save(new CompoundTag()));
        return tag;
    }

    public static PAParticle load(CompoundTag tag) {
        Direction dir = Direction.from3DDataValue(tag.getByte("dir"));
        ItemStack first = ItemStack.of(tag.getCompound("input1"));
        ItemStack second = ItemStack.of(tag.getCompound("input2"));
        if (dir.getAxis().isVertical() || first.isEmpty() || second.isEmpty()) return null;
        PAParticle p = new PAParticle(new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")),
                dir, first, second);
        p.momentum = tag.getInt("momentum");
        p.defocus = tag.getInt("defocus");
        p.distanceTraveled = tag.getInt("dist");
        return p;
    }
}
