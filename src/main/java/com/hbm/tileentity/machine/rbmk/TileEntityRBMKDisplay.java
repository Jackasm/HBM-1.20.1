package com.hbm.tileentity.machine.rbmk;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public final class TileEntityRBMKDisplay extends BlockEntity {
    public static final int GRID_SIZE = 7;
    public static final int CELL_COUNT = GRID_SIZE * GRID_SIZE;
    private static final int[] GROUP_COLORS = {0xFF0000, 0xFFFF00, 0x008000, 0x0000FF, 0x8000FF};

    @Nullable private BlockPos target;
    private int rotation;
    private int[] cells = new int[CELL_COUNT * 2];

    public TileEntityRBMKDisplay(BlockPos pos, BlockState state) {
        super(ModTileEntity.RBMK_DISPLAY.get(), pos, state);
    }

    public boolean link(BlockPos position) {
        if (TileEntityRBMKConsole.columnAt(level, position, 0, 1, 0) == null) return false;
        target = position.immutable();
        setChanged();
        refresh();
        return true;
    }

    public void rotateGrid() {
        rotation = (rotation + 1) % 4;
        setChanged();
        refresh();
    }

    public int background(int cell) {
        return cells[cell * 2];
    }

    public int indicator(int cell) {
        return cells[cell * 2 + 1];
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityRBMKDisplay display) {
        if (display.target != null && level.getGameTime() % 10 == 0) display.refresh();
    }

    private void refresh() {
        int[] next = new int[cells.length];
        for (int i = 0; i < CELL_COUNT; i++) {
            var column = TileEntityRBMKConsole.columnAt(level, target, rotation, GRID_SIZE, i);
            writeMapCell(next, i, column);
        }

        if (!Arrays.equals(cells, next)) {
            cells = next;
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    static void writeMapCell(int[] next, int i, @Nullable TileEntityRBMKColumn column) {
        if (column == null) return;
        int shade = i % 2 == 0 ? 166 : 179;
        int red = Mth.lerpInt((float) Mth.clamp(column.temperature() / 1500, 0, 1), shade, 255);
        int group = column.kind().isControlChannel() ? column.controlGroup() : -1;
        next[i * 2] = group >= 0 && group < GROUP_COLORS.length ? GROUP_COLORS[group]
                : red << 16 | shade << 8 | shade;

        if (column.isCraneTarget()) next[i * 2] = 0xFFFF00;

        int opening = (int) (Mth.clamp(column.controlOpening(), 0, 1) * 255);
        if (column.kind().isFuelChannel()) {
            next[i * 2 + 1] = (64 + (int) (Mth.clamp(column.fuelEnrichment(), 0, 1) * 191)) << 8;
        } else if (column.kind().isAutomaticControl()) {
            next[i * 2 + 1] = opening << 16 | opening;
        } else if (column.kind().isManualControl()) {
            next[i * 2 + 1] = opening << 16 | opening << 8;
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        target = tag.contains("target", Tag.TAG_LONG) ? BlockPos.of(tag.getLong("target")) : null;
        rotation = Math.floorMod(tag.getInt("rotation"), 4);
        int[] synced = tag.getIntArray("cells");
        if (synced.length == cells.length) cells = synced;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (target != null) tag.putLong("target", target.asLong());
        tag.putInt("rotation", rotation);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = saveWithoutMetadata();
        tag.putIntArray("cells", cells);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}