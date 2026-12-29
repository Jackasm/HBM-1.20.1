package com.hbm.tileentity.network;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class PaintableCableEntity extends TileEntityCableBaseNT {
    private BlockState cover = Blocks.AIR.defaultBlockState();

    public PaintableCableEntity(BlockPos pos, BlockState state) {
        super(ModTileEntity.PAINTABLE_CABLE.get(), pos, state);
    }

    public BlockState getCover() {
        return cover;
    }

    public void setCover(BlockState cover) {
        this.cover = cover;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!cover.isAir()) tag.put("Cover", NbtUtils.writeBlockState(cover));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        cover = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("Cover"));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
}
