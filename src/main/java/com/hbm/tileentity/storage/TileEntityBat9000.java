package com.hbm.tileentity.storage;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.Library.PosDir;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class TileEntityBat9000 extends TileEntityBarrel implements IPersistentNBT {

    public TileEntityBat9000(BlockPos pos, BlockState state) {
        super(ModTileEntity.BAT9000.get(), pos, state, 2_048_000);
    }

    @Override public Component getDisplayName() { return Component.translatable("container.bat9000"); }

    @Override
    protected List<PosDir> getConPos() {
        BlockState state = getBlockState();
        return ((BlockDummyable) state.getBlock()).getPortConnections(worldPosition, state.getValue(BlockDummyable.FACING));
    }

    @Override
    public void checkFluidInteraction() {
        if (level != null && !level.isClientSide && tank.getTankType().isAntimatter()) {
            level.removeBlock(worldPosition, false);
            level.explode(null, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, 10, true, Level.ExplosionInteraction.TNT);
        }
    }

    @Override public void writeNBT(CompoundTag nbt) { tank.writeToNBT(nbt, "tank"); }

    @Override
    public void readNBT(CompoundTag nbt) {
        if (nbt.contains("tank_fill")) tank.readFromNBT(nbt, "tank");
        setChanged();
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-2, 0, -2), worldPosition.offset(3, 5, 3));
    }
}
