package com.hbm.tileentity.machine;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityFloodlightBeam extends BlockEntity {

    public TileEntityFloodlight cache;
    public BlockPos sourcePos;
    public int index;

    public TileEntityFloodlightBeam(BlockPos pos, BlockState state) {
        super(ModTileEntity.FLOODLIGHT_BEAM.get(), pos, state);
    }

    public void setSource(TileEntityFloodlight floodlight, BlockPos sourcePos, int index) {
        this.cache = floodlight;
        this.sourcePos = floodlight.getBlockPos();
        this.index = index;
        setChanged();
    }

    public boolean belongsTo(TileEntityFloodlight floodlight) {
        return (cache == floodlight || (sourcePos != null && sourcePos.equals(floodlight.getBlockPos())))
                && index >= 0 && index < floodlight.lightPos.size()
                && getBlockPos().equals(floodlight.lightPos.get(index));
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        if (sourcePos != null) {
            tag.putLong("sourcePos", sourcePos.asLong());
            tag.putInt("beamIndex", index);
        }
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        sourcePos = tag.contains("sourcePos") ? BlockPos.of(tag.getLong("sourcePos")) : null;
        index = tag.getInt("beamIndex");
        cache = null;
    }
}
