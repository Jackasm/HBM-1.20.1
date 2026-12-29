package com.hbm.tileentity.storage;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.Library.PosDir;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.util.List;

public class TileEntityMachineBigAssTank extends TileEntityBarrel implements com.hbm.tileentity.IPersistentNBT {
    public TileEntityMachineBigAssTank(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_BIGASSTANK.get(), pos, state, 16_000_000);
    }

    @Override public Component getDisplayName() {
        return Component.translatable("container.bigAssTank");
    }

    @Override public long getReceiverSpeed(FluidTypeHBM type, int pressure) {
        return mode == 0 || mode == 1 ? Math.max(50_000, (tank.getMaxFill() - tank.getFill()) / 100) : 0;
    }

    @Override public long getProviderSpeed(FluidTypeHBM type, int pressure) {
        return mode == 1 || mode == 2 ? Math.max(50_000, tank.getFill() / 100) : 0;
    }

    @Override public void tick() {
        checkTilt(TiltType.UNAVOIDABLE, true);
        super.tick();
    }

    @Override public int getFloorCount() { return 16; }
    @Override public BlockPos getFloorPosFromIndex(int index) { return standardFloor7x7(index); }

    @Override public void checkFluidInteraction() {
        if (level != null && !level.isClientSide && tank.getTankType().isAntimatter()) {
            level.removeBlock(worldPosition, false);
            level.explode(null, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 10, true, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        }
    }

    @Override protected List<PosDir> getConPos() {
        BlockState state = getBlockState();
        if (state.getBlock() instanceof BlockDummyable block) {
            return block.getPortConnections(worldPosition, state.getValue(BlockDummyable.FACING));
        }
        return List.of();
    }

    @Override public void writeNBT(net.minecraft.nbt.CompoundTag nbt) {
        tank.writeToNBT(nbt, "tank");
    }

    @Override public void readNBT(net.minecraft.nbt.CompoundTag nbt) {
        if (nbt.contains("tank_fill")) tank.readFromNBT(nbt, "tank");
        setChanged();
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-6, 0, -6), worldPosition.offset(7, 6, 7));
    }
}
