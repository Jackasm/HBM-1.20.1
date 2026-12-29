package com.hbm.tileentity.machine;

import com.hbm.blocks.machine.BlockSealController;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntitySealHatch extends BlockEntity {
    private BlockPos controller;
    private int radius;

    public TileEntitySealHatch(BlockPos pos, BlockState state) {
        super(ModTileEntity.SEAL_HATCH.get(), pos, state);
    }

    public void bind(BlockPos controller, int radius) {
        this.controller = controller.immutable();
        this.radius = radius;
        setChanged();
    }

    public boolean belongsTo(BlockPos position) { return position.equals(controller); }

    public boolean shouldRemove(Level level) {
        return controller == null || radius < 1 || radius > 6
                || (BlockSealController.frameAreaLoaded(level, controller, radius)
                && !BlockSealController.validatesHatch(level, controller, worldPosition, radius));
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (controller != null) tag.putLong("controller", controller.asLong());
        tag.putInt("radius", radius);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        controller = tag.contains("controller") ? BlockPos.of(tag.getLong("controller")) : null;
        radius = tag.getInt("radius");
    }
}
