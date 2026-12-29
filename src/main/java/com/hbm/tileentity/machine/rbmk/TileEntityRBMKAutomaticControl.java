package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.container.ContainerRBMKControl;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public final class TileEntityRBMKAutomaticControl extends TileEntityRBMKColumn implements MenuProvider {
    public static final int MAX_TEMPERATURE = 10_000;
    private int heatLower;
    private int heatUpper;
    private int levelLower;
    private int levelUpper;
    private Curve curve = Curve.LINEAR;

    TileEntityRBMKAutomaticControl(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void tickChannel(Level level, BlockPos pos, RBMKColumn.Kind kind) {
        setControlGoal(openingAt(temperature()) / 100);
        super.tickChannel(level, pos, kind);
    }

    public double openingAt(double temperature) {
        if (heatLower == heatUpper) {
            return temperature <= heatLower ? levelLower : levelUpper;
        }
        double t = Mth.clamp((temperature - heatLower) / (heatUpper - heatLower), 0, 1);
        double fraction = switch (curve) {
            case LINEAR -> t;
            case QUAD_UP -> t * t;
            case QUAD_DOWN -> 1 - (1 - t) * (1 - t);
        };
        return Mth.lerp(fraction, levelLower, levelUpper);
    }

    public int setting(int field) {
        return switch (field) {
            case 0 -> heatLower;
            case 1 -> heatUpper;
            case 2 -> levelLower;
            case 3 -> levelUpper;
            case 4 -> curve.ordinal();
            default -> 0;
        };
    }

    public boolean configure(int field, int value) {
        if (field < 0 || field > 4 || value < 0) {
            return false;
        }
        int limit = field < 2 ? MAX_TEMPERATURE : field < 4 ? 100 : Curve.values().length - 1;
        if (value > limit) {
            return false;
        }
        switch (field) {
            case 0 -> heatLower = value;
            case 1 -> heatUpper = value;
            case 2 -> levelLower = value;
            case 3 -> levelUpper = value;
            case 4 -> curve = Curve.values()[value];
        }
        setChanged();
        return true;
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int window, Inventory inventory, Player player) {
        return new ContainerRBMKControl(window, inventory, this);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        heatLower = Mth.clamp(tag.getInt("heatLower"), 0, MAX_TEMPERATURE);
        heatUpper = Mth.clamp(tag.getInt("heatUpper"), 0, MAX_TEMPERATURE);
        levelLower = Mth.clamp(tag.getInt("levelLower"), 0, 100);
        levelUpper = Mth.clamp(tag.getInt("levelUpper"), 0, 100);
        curve = Curve.values()[Mth.clamp(tag.getInt("function"), 0, Curve.values().length - 1)];
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("heatLower", heatLower);
        tag.putInt("heatUpper", heatUpper);
        tag.putInt("levelLower", levelLower);
        tag.putInt("levelUpper", levelUpper);
        tag.putInt("function", curve.ordinal());
    }

    public enum Curve {
        LINEAR, QUAD_UP, QUAD_DOWN
    }
}
