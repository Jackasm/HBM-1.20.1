package com.hbm.tileentity.network;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * Input/output orientation of a crane. Matches the original BlockCraneBase /
 * TileEntityCraneBase semantics: the output is opposite the input unless
 * overridden, and input and output must never coincide.
 *
 * This state belongs to the block entity rather than the block state so that
 * screwdriver changes and copy/paste settings survive chunk reloads.
 */
public final class CraneDirectionState {
    private Direction input = Direction.NORTH;
    @Nullable private Direction outputOverride;

    public Direction input() { return input; }
    public Direction output() { return outputOverride == null ? input.getOpposite() : outputOverride; }
    @Nullable public Direction outputOverride() { return outputOverride; }

    /** Select an input side while preserving the previous output when possible. */
    public void setInput(Direction requested) {
        Direction oldOutput = output();
        if (requested == input) requested = requested.getOpposite();
        boolean collision = requested == oldOutput;
        input = requested;
        outputOverride = collision ? oldOutput.getOpposite() : oldOutput;
        if (outputOverride == input) outputOverride = input.getOpposite();
    }

    /** Select an output side while preserving the previous input when possible. */
    public void setOutput(Direction requested) {
        Direction oldOutput = output();
        if (requested == oldOutput) requested = requested.getOpposite();
        outputOverride = requested;
        if (outputOverride == input) input = oldOutput;
        if (outputOverride == input) outputOverride = input.getOpposite();
    }

    /** True when this crane accepts an item arriving from the given adjacent side. */
    public boolean acceptsFrom(Direction side) { return input == side; }

    /** True when this crane sends an item toward the given adjacent side. */
    public boolean sendsTo(Direction side) { return output() == side; }

    /** Copy the original crane's direction settings without sharing mutable state. */
    public void copyFrom(CraneDirectionState other) {
        input = other.input;
        outputOverride = other.outputOverride;
    }

    public void setPlacementFacing(Direction facing) {
        input = facing;
        outputOverride = null;
    }

    public void save(CompoundTag tag) {
        tag.putInt("CraneInput", input.get3DDataValue());
        tag.putInt("CraneOutputOverride", outputOverride == null ? -1 : outputOverride.get3DDataValue());
    }

    public void load(CompoundTag tag) {
        if (tag.contains("CraneInput", 3))
            input = Direction.from3DDataValue(tag.getInt("CraneInput"));
        int override = tag.contains("CraneOutputOverride", 3) ? tag.getInt("CraneOutputOverride") : -1;
        outputOverride = override >= 0 && override < 6 ? Direction.from3DDataValue(override) : null;
        if (outputOverride == input) outputOverride = input.getOpposite();
    }
}
